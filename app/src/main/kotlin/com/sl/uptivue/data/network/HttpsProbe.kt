package com.sl.uptivue.data.network

import com.sl.uptivue.core.availability.CoverageGap
import com.sl.uptivue.core.availability.ProbeFailure
import com.sl.uptivue.core.availability.ProbeOutcome
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import javax.net.ssl.SSLException
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Authenticator
import okhttp3.Call
import okhttp3.Callback
import okhttp3.ConnectionPool
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response

class HttpsEndpoint private constructor(internal val url: HttpUrl) {
    companion object {
        fun parse(input: String): HttpsEndpoint? {
            if (input.length !in 1..2048 || input.any { it.isWhitespace() || it.isISOControl() }) return null
            if (!input.startsWith("https://", ignoreCase = true) || '\\' in input) return null
            val parsed = input.toHttpUrlOrNull() ?: return null
            if (!parsed.isHttps || parsed.encodedUsername.isNotEmpty() ||
                parsed.encodedPassword.isNotEmpty() || parsed.encodedQuery != null ||
                parsed.encodedFragment != null
            ) return null
            val authority = input.substringAfter("://").substringBefore('/')
            if (authority.isEmpty() || '@' in authority) return null
            return HttpsEndpoint(parsed)
        }
    }

    override fun toString(): String = "HttpsEndpoint(redacted)"
}

private const val HTTP_SERVICE_UNAVAILABLE = 503

private class ExchangeBudget {
    val attempted = AtomicBoolean(false)
    @Volatile var observedStatus: Int? = null
}

@Singleton
class HttpsProbe internal constructor(private val client: OkHttpClient) {
    @Inject constructor() : this(secureBuilder().build())

    suspend fun check(endpoint: HttpsEndpoint): ProbeOutcome =
        suspendCancellableCoroutine { continuation ->
            val budget = ExchangeBudget()
            val request = Request.Builder().url(endpoint.url).head()
                .tag(ExchangeBudget::class.java, budget).build()
            val call = client.newCall(request)
            continuation.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    continuation.resume(budget.observedStatus?.let(::responseOutcome) ?: ProbeOutcome.Failed(classify(e)))
                }

                override fun onResponse(call: Call, response: Response) {
                    val result = responseOutcome(budget.observedStatus ?: response.code)
                    try {
                        response.close()
                    } catch (_: IOException) {
                        // The HEAD response status was already observed.
                    }
                    continuation.resume(result)
                }
            })
        }

    companion object {
        internal fun secureBuilder(): OkHttpClient.Builder = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .writeTimeout(5, TimeUnit.SECONDS)
            .callTimeout(10, TimeUnit.SECONDS)
            .followRedirects(false)
            .followSslRedirects(false)
            .retryOnConnectionFailure(false)
            .cookieJar(CookieJar.NO_COOKIES)
            .authenticator(Authenticator.NONE)
            .proxyAuthenticator(Authenticator.NONE)
            .cache(null)
            .connectionPool(ConnectionPool(0, 1, TimeUnit.SECONDS))
            .addNetworkInterceptor { chain ->
                val budget = chain.request().tag(ExchangeBudget::class.java)
                    ?: throw IOException("Missing probe exchange budget")
                if (!budget.attempted.compareAndSet(false, true)) {
                    throw IOException("Additional HTTP exchange refused")
                }
                val response = chain.proceed(chain.request())
                budget.observedStatus = response.code
                if (response.code == HTTP_SERVICE_UNAVAILABLE) {
                    // The client must not initiate a new connection for a 503 Retry-After.
                    response.newBuilder().removeHeader("Retry-After").build()
                } else {
                    response
                }
            }

        private fun responseOutcome(code: Int): ProbeOutcome =
            if (code in 100..599) ProbeOutcome.HttpResponse(code)
            else ProbeOutcome.Unobserved(CoverageGap.UNAVAILABLE)

        internal fun classify(error: IOException): ProbeFailure = when (error) {
            is UnknownHostException -> ProbeFailure.DNS
            is SSLException -> ProbeFailure.TLS
            is SocketTimeoutException -> ProbeFailure.TIMEOUT
            is ConnectException, is NoRouteToHostException -> ProbeFailure.CONNECTION
            else -> ProbeFailure.IO
        }
    }
}

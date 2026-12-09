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
            if ('@' in authority) return null
            return HttpsEndpoint(parsed)
        }
    }

    override fun toString(): String = "HttpsEndpoint(redacted)"
}

@Singleton
class HttpsProbe internal constructor(private val client: OkHttpClient) {
    @Inject constructor() : this(secureBuilder().build())

    suspend fun check(endpoint: HttpsEndpoint): ProbeOutcome =
        suspendCancellableCoroutine { continuation ->
            val request = Request.Builder().url(endpoint.url).head().build()
            val call = client.newCall(request)
            continuation.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    continuation.resume(ProbeOutcome.Failed(classify(e)))
                }

                override fun onResponse(call: Call, response: Response) {
                    val result = response.use {
                        if (it.code in 100..599) ProbeOutcome.HttpResponse(it.code)
                        else ProbeOutcome.Unobserved(CoverageGap.UNAVAILABLE)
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

        internal fun classify(error: IOException): ProbeFailure = when (error) {
            is UnknownHostException -> ProbeFailure.DNS
            is SSLException -> ProbeFailure.TLS
            is SocketTimeoutException -> ProbeFailure.TIMEOUT
            is ConnectException, is NoRouteToHostException -> ProbeFailure.CONNECTION
            else -> ProbeFailure.IO
        }
    }
}

package com.sl.uptivue

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sl.uptivue.core.availability.ContractOutcome
import com.sl.uptivue.core.availability.ProbeOutcome
import com.sl.uptivue.data.EvidenceDatabase
import com.sl.uptivue.data.network.AVAILABILITY_MIGRATION
import com.sl.uptivue.data.network.AvailabilityStore
import com.sl.uptivue.data.network.DefaultNetworkObserver
import com.sl.uptivue.data.network.EndpointCipher
import com.sl.uptivue.data.network.HttpsEndpoint
import com.sl.uptivue.data.network.HttpsProbe
import com.sl.uptivue.data.network.ManualAvailabilityCheck
import com.sl.uptivue.data.network.ManualCheckResult
import java.io.ByteArrayInputStream
import java.security.KeyStore
import java.security.cert.CertificateFactory
import java.util.Base64
import java.util.UUID
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AvailabilityRecoveryTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun fixtureProbe(encoded: String): HttpsProbe {
        val cert = CertificateFactory.getInstance("X.509")
            .generateCertificate(ByteArrayInputStream(Base64.getDecoder().decode(encoded)))
        val store = KeyStore.getInstance(KeyStore.getDefaultType()).apply {
            load(null, null)
            setCertificateEntry("fixture", cert)
        }
        val factory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
        factory.init(store)
        val trust = factory.trustManagers.filterIsInstance<X509TrustManager>().single()
        val tls = SSLContext.getInstance("TLS").apply { init(null, arrayOf(trust), null) }
        return HttpsProbe(HttpsProbe.secureBuilder().sslSocketFactory(tls.socketFactory, trust).build())
    }

    @Test
    fun observedHttpFailureAndRecoveryAreLinkedToRealChecks() = runBlocking {
        val args = InstrumentationRegistry.getArguments()
        val port = requireNotNull(args.getString("fixturePort")).toInt()
        require(port == 18443)
        val probe = fixtureProbe(requireNotNull(args.getString("fixtureCertificate")))
        val endpoint = requireNotNull(HttpsEndpoint.parse("https://127.0.0.1:$port/health"))
        val name = "recovery-fixture-${UUID.randomUUID()}.db"
        val database = Room.databaseBuilder(context, EvidenceDatabase::class.java, name)
            .addMigrations(AVAILABILITY_MIGRATION)
            .build()
        val observer = DefaultNetworkObserver(context)
        val store = AvailabilityStore(database.availability(), EndpointCipher())
        val checks = ManualAvailabilityCheck(store, observer, probe)
        try {
            val id = requireNotNull(store.create(endpoint, 0))
            assertTrue(requireNotNull(store.history(id)).records.isEmpty())

            assertEquals(ManualCheckResult.RECORDED, checks.run(id))
            val first = requireNotNull(store.history(id))
            assertEquals(ContractOutcome.OBSERVED_SUCCESS, first.timeline.latest?.outcome)
            assertEquals(ProbeOutcome.HttpResponse(204), first.timeline.latest?.latest?.outcome)
            assertTrue(first.timeline.incidents.isEmpty())

            assertEquals(ManualCheckResult.RECORDED, checks.run(id))
            val failed = requireNotNull(store.history(id))
            assertEquals(ContractOutcome.CONFIRMED_VIOLATION, failed.timeline.latest?.outcome)
            assertEquals(ProbeOutcome.HttpResponse(503), failed.timeline.latest?.latest?.outcome)
            val incident = failed.timeline.incidents.single()
            assertNull(incident.recovery)
            assertEquals(incident.confirmation.latest.id, incident.firstFailureId)

            assertEquals(ManualCheckResult.RECORDED, checks.run(id))
            val recovered = requireNotNull(store.history(id))
            assertEquals(ContractOutcome.OBSERVED_SUCCESS, recovered.timeline.latest?.outcome)
            assertEquals(ProbeOutcome.HttpResponse(204), recovered.timeline.latest?.latest?.outcome)
            val resolved = recovered.timeline.incidents.single()
            assertEquals(incident.confirmation.latest.id, resolved.confirmation.latest.id)
            assertEquals(recovered.timeline.latest?.latest?.id, resolved.recovery?.id)
            assertEquals(
                listOf(ProbeOutcome.HttpResponse(204), ProbeOutcome.HttpResponse(503), ProbeOutcome.HttpResponse(204)),
                recovered.records.map { it.evidence().outcome },
            )
            assertTrue(recovered.records.all { it.scopeGap == null && it.pathToken != null })
            assertEquals(1, recovered.records.map { it.pathToken }.toSet().size)
            assertEquals(1, recovered.records.map { it.sessionId }.toSet().size)
            assertEquals(0, recovered.timeline.ignoredObservations)
        } finally {
            checks.stopObservation()
            database.close()
            context.deleteDatabase(name)
        }
        Unit
    }
}

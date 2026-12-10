package com.sl.uptivue.data.network

import com.sl.uptivue.core.availability.*
import java.util.UUID
import org.junit.Assert.*
import org.junit.Test

class AvailabilityObservationTest {
    private val rule = AvailabilityContract(UUID(1, 1), 1, 0)
    private val context = ProbeContext(UUID(2, 1), UUID(3, 1))

    private fun evidence(outcome: ProbeOutcome, gap: CoverageGap? = null) =
        ProbeEvidence(UUID(4, 1), rule.id, rule.revision, 9, 123, 100, 110, context, outcome, gap)

    @Test fun allOutcomeKindsRoundTripWithoutEndpointOrPayload() {
        for (outcome in listOf(
            ProbeOutcome.HttpResponse(204),
            ProbeOutcome.HttpResponse(503),
        ) + ProbeFailure.entries.map { ProbeOutcome.Failed(it) } +
            CoverageGap.entries.map { ProbeOutcome.Unobserved(it) }) {
            val expected = evidence(outcome)
            assertEquals(expected, AvailabilityObservationRow.from(expected, null).copy(sequence = 9).evidence())
        }
    }

    @Test fun observedStatusWithPathGapRemainsEvidenceButCannotConfirm() {
        val expected = evidence(ProbeOutcome.HttpResponse(204), CoverageGap.PATH_CHANGED)
        val decoded = AvailabilityObservationRow.from(expected, null).copy(sequence = 9).evidence()
        assertEquals(expected, decoded)
        val assessment = AvailabilityEvaluator.evaluate(rule, null, decoded) as AssessmentResult.Accepted
        assertEquals(ContractOutcome.UNKNOWN, assessment.assessment.outcome)
    }

    @Test fun pathContextRoundTripAndIncompleteContextRemainsUnknown() {
        val capabilities = PathCapabilities(setOf(NetworkTransport.WIFI, NetworkTransport.VPN), true, false, true)
        val row = AvailabilityObservationRow.from(evidence(ProbeOutcome.HttpResponse(200)), capabilities)
        assertEquals(capabilities, row.pathCapabilities())
        assertNull(row.copy(platformValidated = null).pathCapabilities())
        assertNull(row.copy(transports = "UNKNOWN_FUTURE_TRANSPORT").pathCapabilities())
        assertNull(row.copy(transports = null).pathCapabilities())
    }

    @Test fun displayedContextBelongsToAcceptedEvidenceRatherThanNewestStoredRow() {
        val accepted = evidence(ProbeOutcome.HttpResponse(503))
        val older = accepted.copy(
            id = UUID(4, 2), sequence = 10, startedElapsedMillis = 80, completedElapsedMillis = 90,
            outcome = ProbeOutcome.HttpResponse(204),
        )
        val wifi = PathCapabilities(setOf(NetworkTransport.WIFI), true, true, false)
        val mobile = PathCapabilities(setOf(NetworkTransport.CELLULAR), true, false, true)
        val rows = listOf(
            AvailabilityObservationRow.from(accepted, wifi).copy(sequence = accepted.sequence),
            AvailabilityObservationRow.from(older, mobile).copy(sequence = older.sequence),
        )
        val history = ContractHistory(rows, AvailabilityReplay.replay(rule, rows.map { it.evidence() }))
        assertEquals(1, history.timeline.ignoredObservations)
        assertEquals(ContractOutcome.CONFIRMED_VIOLATION, history.timeline.latest?.outcome)
        assertEquals(rows.first(), history.latestRecord())
        assertEquals(wifi, history.latestRecord()?.pathCapabilities())
        assertNull(history.copy(records = rows.drop(1)).latestRecord())
        assertNull(ContractHistory(emptyList(), AvailabilityReplay.replay(rule, emptyList())).latestRecord())
    }

    @Test fun invalidPersistedDataFailsClosed() {
        val row = AvailabilityObservationRow.from(evidence(ProbeOutcome.HttpResponse(200)), null).copy(sequence = 9)
        for (invalid in listOf(row.copy(outcomeKind = "OTHER"), row.copy(httpStatus = 600), row.copy(detail = "DNS"))) {
            assertTrue(runCatching { invalid.evidence() }.isFailure)
        }
    }
}

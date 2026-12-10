package com.sl.uptivue.core.availability

import java.util.UUID

data class AvailabilityContract(val id: UUID, val revision: Int, val graceMillis: Long) {
    init {
        require(revision > 0)
        require(graceMillis >= 0)
    }
}

data class ProbeContext(val sessionId: UUID, val pathToken: UUID?) {
    fun comparableTo(other: ProbeContext): Boolean =
        pathToken != null && this == other
}

enum class ProbeFailure { DNS, CONNECTION, TLS, TIMEOUT, IO }
enum class CoverageGap { NO_DEFAULT_NETWORK, PATH_CHANGED, CANCELLED, RESTRICTED, UNAVAILABLE }

sealed interface ProbeOutcome {
    data class HttpResponse(val statusCode: Int) : ProbeOutcome {
        init { require(statusCode in 100..599) }
    }
    data class Failed(val failure: ProbeFailure) : ProbeOutcome
    data class Unobserved(val gap: CoverageGap) : ProbeOutcome
}

data class ProbeEvidence(
    val id: UUID,
    val contractId: UUID,
    val contractRevision: Int,
    val sequence: Long,
    val completedWallMillis: Long,
    val startedElapsedMillis: Long,
    val completedElapsedMillis: Long,
    val context: ProbeContext,
    val outcome: ProbeOutcome,
    val scopeGap: CoverageGap? = null,
) {
    init {
        require(contractRevision > 0)
        require(sequence > 0)
        require(startedElapsedMillis >= 0)
        require(completedElapsedMillis >= startedElapsedMillis)
    }
}

enum class ContractOutcome {
    UNKNOWN, OBSERVED_SUCCESS, GRACE_PENDING, CONFIRMED_VIOLATION
}

data class FailureAnchor internal constructor(
    val evidenceId: UUID,
    val completedElapsedMillis: Long,
    val context: ProbeContext,
)

enum class AssessmentLimitation { OVERLAPPING_OBSERVATIONS }

data class AvailabilityAssessment internal constructor(
    val latest: ProbeEvidence,
    val outcome: ContractOutcome,
    val anchor: FailureAnchor?,
    val limitation: AssessmentLimitation? = null,
)

enum class IgnoreReason { DUPLICATE, OUT_OF_ORDER }

sealed interface AssessmentResult {
    data class Accepted(val assessment: AvailabilityAssessment) : AssessmentResult
    data class Ignored(val reason: IgnoreReason) : AssessmentResult
}

object AvailabilityEvaluator {
    const val RULE_VERSION = 2

    fun evaluate(
        contract: AvailabilityContract,
        previous: AvailabilityAssessment?,
        current: ProbeEvidence,
    ): AssessmentResult {
        require(matches(contract, current))
        if (previous != null) {
            val last = previous.latest
            require(matches(contract, last))
            if (current.id == last.id) return AssessmentResult.Ignored(IgnoreReason.DUPLICATE)
            if (current.sequence <= last.sequence ||
                (current.context.sessionId == last.context.sessionId &&
                    current.completedElapsedMillis < last.completedElapsedMillis)
            ) {
                return AssessmentResult.Ignored(IgnoreReason.OUT_OF_ORDER)
            }
        }
        fun accepted(
            outcome: ContractOutcome,
            anchor: FailureAnchor? = null,
            limitation: AssessmentLimitation? = null,
        ) = AssessmentResult.Accepted(AvailabilityAssessment(current, outcome, anchor, limitation))

        if (previous != null &&
            current.context.sessionId == previous.latest.context.sessionId &&
            current.startedElapsedMillis < previous.latest.completedElapsedMillis
        ) {
            return accepted(ContractOutcome.UNKNOWN, limitation = AssessmentLimitation.OVERLAPPING_OBSERVATIONS)
        }

        if (current.scopeGap != null || current.outcome is ProbeOutcome.Unobserved || current.context.pathToken == null) {
            return accepted(ContractOutcome.UNKNOWN)
        }
        if (current.outcome is ProbeOutcome.HttpResponse && current.outcome.statusCode in 200..299) {
            return accepted(ContractOutcome.OBSERVED_SUCCESS)
        }
        val anchor = previous?.anchor?.takeIf { it.context.comparableTo(current.context) }
            ?: FailureAnchor(current.id, current.completedElapsedMillis, current.context)
        val elapsed = current.completedElapsedMillis - anchor.completedElapsedMillis
        return accepted(
            if (elapsed >= contract.graceMillis) ContractOutcome.CONFIRMED_VIOLATION
            else ContractOutcome.GRACE_PENDING,
            anchor,
        )
    }

    fun verifiesRecovery(
        contract: AvailabilityContract,
        violation: AvailabilityAssessment,
        retest: AvailabilityAssessment,
    ): Boolean =
        matches(contract, violation.latest) &&
            matches(contract, retest.latest) &&
            violation.outcome == ContractOutcome.CONFIRMED_VIOLATION &&
            retest.outcome == ContractOutcome.OBSERVED_SUCCESS &&
            violation.latest.context.comparableTo(retest.latest.context) &&
            retest.latest.id != violation.latest.id &&
            retest.latest.sequence > violation.latest.sequence &&
            retest.latest.startedElapsedMillis >= violation.latest.completedElapsedMillis

    private fun matches(contract: AvailabilityContract, evidence: ProbeEvidence): Boolean =
        evidence.contractId == contract.id && evidence.contractRevision == contract.revision
}

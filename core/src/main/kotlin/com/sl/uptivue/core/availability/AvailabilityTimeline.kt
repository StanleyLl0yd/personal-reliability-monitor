package com.sl.uptivue.core.availability

import java.util.UUID

data class AvailabilityIncident internal constructor(
    val firstFailureId: UUID,
    val confirmation: AvailabilityAssessment,
    val recovery: ProbeEvidence? = null,
)

data class AvailabilityTimeline internal constructor(
    val latest: AvailabilityAssessment?,
    val incidents: List<AvailabilityIncident>,
    val ignoredObservations: Int,
)

object AvailabilityReplay {
    fun replay(contract: AvailabilityContract, records: Iterable<ProbeEvidence>): AvailabilityTimeline {
        val seen = HashSet<UUID>()
        val incidents = mutableListOf<AvailabilityIncident>()
        val open = mutableMapOf<ProbeContext, Int>()
        var latest: AvailabilityAssessment? = null
        var ignored = 0
        for (record in records) {
            require(record.contractId == contract.id && record.contractRevision == contract.revision)
            if (!seen.add(record.id)) {
                ignored++
                continue
            }
            when (val result = AvailabilityEvaluator.evaluate(contract, latest, record)) {
                is AssessmentResult.Ignored -> ignored++
                is AssessmentResult.Accepted -> {
                    val assessment = result.assessment
                    latest = assessment
                    when (assessment.outcome) {
                        ContractOutcome.CONFIRMED_VIOLATION -> {
                            if (record.context !in open) {
                                open[record.context] = incidents.size
                                incidents += AvailabilityIncident(
                                    requireNotNull(assessment.anchor).evidenceId,
                                    assessment,
                                )
                            }
                        }
                        ContractOutcome.OBSERVED_SUCCESS -> {
                            open[record.context]?.let { index ->
                                val incident = incidents[index]
                                if (AvailabilityEvaluator.verifiesRecovery(contract, incident.confirmation, assessment)) {
                                    incidents[index] = incident.copy(recovery = record)
                                    open.remove(record.context)
                                }
                            }
                        }
                        ContractOutcome.GRACE_PENDING, ContractOutcome.UNKNOWN -> Unit
                    }
                }
            }
        }
        return AvailabilityTimeline(latest, incidents.toList(), ignored)
    }
}

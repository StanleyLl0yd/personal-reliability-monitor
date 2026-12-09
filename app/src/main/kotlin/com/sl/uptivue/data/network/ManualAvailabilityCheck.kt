package com.sl.uptivue.data.network

import android.os.SystemClock
import com.sl.uptivue.core.availability.*
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

enum class ManualCheckResult { RECORDED, FULL, CONTRACT_UNAVAILABLE }

@Singleton
class ManualAvailabilityCheck @Inject constructor(
    private val store: AvailabilityStore,
    private val observer: DefaultNetworkObserver,
    private val probe: HttpsProbe,
) {
    fun stopObservation() = observer.stop()

    suspend fun run(id: UUID): ManualCheckResult {
        if (!store.canRecord()) return ManualCheckResult.FULL
        val contract = store.load(id) ?: return ManualCheckResult.CONTRACT_UNAVAILABLE
        val started = SystemClock.elapsedRealtime()
        val before = if (observer.start()) observer.awaitSnapshot() else observer.snapshot()
        val evidenceId = UUID.randomUUID()

        suspend fun persist(outcome: ProbeOutcome, scopeGap: CoverageGap? = null): ManualCheckResult {
            val evidence = ProbeEvidence(
                evidenceId, contract.rule.id, contract.rule.revision, 1,
                System.currentTimeMillis(), started, SystemClock.elapsedRealtime(),
                before.context, outcome, scopeGap,
            )
            return when (store.record(evidence, before.capabilities)) {
                AppendResult.RECORDED -> ManualCheckResult.RECORDED
                AppendResult.FULL -> ManualCheckResult.FULL
                AppendResult.CONTRACT_CHANGED -> ManualCheckResult.CONTRACT_UNAVAILABLE
            }
        }

        val noProbe = when (before.status) {
            DefaultPathStatus.NO_DEFAULT_NETWORK -> CoverageGap.NO_DEFAULT_NETWORK
            DefaultPathStatus.RESTRICTED -> CoverageGap.RESTRICTED
            DefaultPathStatus.UNKNOWN -> CoverageGap.UNAVAILABLE
            DefaultPathStatus.OBSERVED -> null
        }
        if (noProbe != null) return persist(ProbeOutcome.Unobserved(noProbe))

        val outcome = try {
            probe.check(contract.endpoint)
        } catch (cancelled: CancellationException) {
            withContext(NonCancellable) {
                persist(ProbeOutcome.Unobserved(CoverageGap.CANCELLED))
            }
            throw cancelled
        }
        val after = observer.snapshot()
        val gap = when {
            after.status == DefaultPathStatus.RESTRICTED -> CoverageGap.RESTRICTED
            after.status != DefaultPathStatus.OBSERVED ||
                !before.context.comparableTo(after.context) -> CoverageGap.PATH_CHANGED
            else -> null
        }
        return withContext(NonCancellable) { persist(outcome, gap) }
    }
}

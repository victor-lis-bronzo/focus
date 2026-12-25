package dev.focus.core

import java.time.Instant

/** What the rules need to remember. The app keeps it in Room; tests keep it in memory. */
interface FocusStore {
    fun <T> transaction(block: () -> T): T

    fun rules(): RuleSet
    fun saveRules(rules: RuleSet)

    fun requests(): List<ChangeRequest>
    fun addRequest(request: ChangeRequest): Long
    fun setRequestStatus(id: Long, status: RequestStatus)

    fun attempts(from: Instant, to: Instant): List<Attempt>
    fun addAttempt(attempt: Attempt): Long
    fun resolveAttempt(id: Long, outcome: AttemptOutcome, waitedSeconds: Int)

    /** Every segment that touches the interval. */
    fun usage(from: Instant, to: Instant): List<UsageSegment>
    fun addUsage(segment: UsageSegment): Long
    fun setUsageSeconds(id: Long, seconds: Long)

    fun wakeState(): WakeState
    fun saveWakeState(state: WakeState)
}

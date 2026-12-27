package dev.focus.core

import java.time.Duration
import java.time.Instant
import java.time.LocalDate

enum class RequestStatus { WAITING, CONFIRMED, CANCELLED, EXPIRED }

data class ChangeRequest(
    val key: Rule,
    val oldValue: Int,
    val newValue: Int,
    val requestedAt: Instant,
    val status: RequestStatus = RequestStatus.WAITING,
    val id: Long = 0,
) {
    val confirmableAt: Instant get() = requestedAt.plus(WAIT)
    val expiresAt: Instant get() = confirmableAt.plus(CONFIRMATION_WINDOW)

    fun canConfirm(now: Instant) = status == RequestStatus.WAITING && now >= confirmableAt && now < expiresAt

    companion object {
        val WAIT: Duration = Duration.ofHours(24)

        /** Without an answer for a day after it becomes possible, the request lapses and nothing changes. */
        val CONFIRMATION_WINDOW: Duration = Duration.ofHours(24)
    }
}

sealed interface ChangeResult {
    data object Unchanged : ChangeResult
    data object Applied : ChangeResult
    data class Waiting(val request: ChangeRequest) : ChangeResult
}

/** The only way to change a rule. Tightening applies now; loosening waits 24 h and a second confirmation. */
class RuleBook(private val store: FocusStore) {

    fun change(key: Rule, newValue: Int, now: Instant, today: LocalDate): ChangeResult = store.transaction {
        require(newValue in key.choices) { "$newValue is not a choice for $key" }
        val rules = store.rules()
        val current = rules.effective(key, today)
        if (newValue == current) return@transaction ChangeResult.Unchanged
        // A new decision about the same rule replaces the old one, so the wait starts again.
        cancelFor(now, key)
        if (key.isLooser(newValue, than = current)) {
            val request = ChangeRequest(key, current, newValue, now)
            ChangeResult.Waiting(request.copy(id = store.addRequest(request)))
        } else {
            store.saveRules(rules.with(key, newValue, today))
            ChangeResult.Applied
        }
    }

    /** Starts limiting an app that had no limit. That only tightens, so the sleep option can be chosen freely here. */
    fun limit(app: ChosenApp, minutes: Int, sleeps: Boolean, now: Instant, today: LocalDate) = store.transaction {
        val limit = AppLimit(app)
        require(minutes in limit.choices && minutes != AppLimit.NONE) { "$minutes is not a limit" }
        val rules = store.rules()
        if (rules[limit] != AppLimit.NONE) return@transaction
        cancelFor(now, limit, AppSleep(app))
        store.saveRules(rules.with(limit, minutes, today).with(AppSleep(app), if (sleeps) 1 else 0, today))
    }

    private fun cancelFor(now: Instant, vararg keys: Rule) =
        waiting(now).filter { it.key in keys }.forEach { store.setRequestStatus(it.id, RequestStatus.CANCELLED) }

    fun waiting(now: Instant): List<ChangeRequest> {
        val open = store.requests().filter { it.status == RequestStatus.WAITING }
        val (lapsed, alive) = open.partition { now >= it.expiresAt }
        lapsed.forEach { store.setRequestStatus(it.id, RequestStatus.EXPIRED) }
        return alive.sortedBy { it.confirmableAt }
    }

    fun cancel(id: Long) = store.transaction {
        if (store.requests().any { it.id == id && it.status == RequestStatus.WAITING }) {
            store.setRequestStatus(id, RequestStatus.CANCELLED)
        }
    }

    /** False when it is too early, too late or the request is no longer open. */
    fun confirm(id: Long, now: Instant, today: LocalDate): Boolean = store.transaction {
        val request = waiting(now).firstOrNull { it.id == id && it.canConfirm(now) } ?: return@transaction false
        store.saveRules(store.rules().with(request.key, request.newValue, today))
        store.setRequestStatus(id, RequestStatus.CONFIRMED)
        val key = request.key
        if (key is AppLimit && request.newValue == AppLimit.NONE) cancelFor(now, AppSleep(key.app))
        true
    }
}

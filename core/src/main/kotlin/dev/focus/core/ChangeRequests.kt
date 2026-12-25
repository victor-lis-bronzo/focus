package dev.focus.core

import java.time.Duration
import java.time.Instant
import java.time.LocalDate

enum class RequestStatus { WAITING, CONFIRMED, CANCELLED, EXPIRED }

data class ChangeRequest(
    val key: RuleKey,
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

    fun change(key: RuleKey, newValue: Int, now: Instant, today: LocalDate): ChangeResult = store.transaction {
        require(newValue in key.choices) { "$newValue is not a choice for $key" }
        val rules = store.rules()
        val current = rules.effective(key, today)
        if (newValue == current) return@transaction ChangeResult.Unchanged
        // A new decision about the same rule replaces the old one, so the wait starts again.
        waiting(now).filter { it.key == key }.forEach { store.setRequestStatus(it.id, RequestStatus.CANCELLED) }
        if (key.isLooser(newValue, than = current)) {
            val request = ChangeRequest(key, current, newValue, now)
            ChangeResult.Waiting(request.copy(id = store.addRequest(request)))
        } else {
            store.saveRules(rules.with(key, newValue, today))
            ChangeResult.Applied
        }
    }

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
        true
    }
}

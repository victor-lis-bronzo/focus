package dev.focus.core

import java.time.Instant
import java.time.LocalDate

data class Backup(
    val rules: RuleSet,
    val requests: List<ChangeRequest>,
    val attempts: List<Attempt>,
    val usage: List<UsageSegment>,
)

/** Brings history back without becoming a way around the rules. */
object BackupRules {
    fun export(store: FocusStore, now: Instant) = Backup(
        rules = store.rules(),
        requests = store.requests(),
        attempts = store.attempts(Instant.EPOCH, now.plusSeconds(1)),
        usage = store.usage(Instant.EPOCH, now.plusSeconds(1)),
    )

    /**
     * - A rule changes only if the backup is stricter.
     * - Records are added, never replaced, so time spent today cannot shrink.
     * - Open requests start their 24 h again.
     */
    fun restore(store: FocusStore, backup: Backup, now: Instant, today: LocalDate) = store.transaction {
        // Also apps already removed, so that their history keeps its name.
        val names = backup.rules.values.keys.filterIsInstance<AppLimit>().filter { it !in store.rules().values }
        store.saveRules(names.fold(store.rules()) { rules, key -> rules.with(key, AppLimit.NONE, today) })
        // Without a limit here, the sleep option has nothing to loosen yet.
        val chosen = backup.rules.chosenApps().values.filter { store.rules()[AppLimit(it)] == AppLimit.NONE }
        for (app in chosen) store.saveRules(store.rules().with(AppSleep(app), backup.rules[AppSleep(app)], today))
        for (key in RuleKey.entries + backup.rules.values.keys.filter { it !is RuleKey }) {
            val current = store.rules()
            val saved = backup.rules.effective(key, today)
            if (key.isLooser(current.effective(key, today), than = saved)) store.saveRules(current.with(key, saved, today))
        }

        val known = store.usage(Instant.EPOCH, now).mapTo(HashSet()) { it.kind to it.start }
        backup.usage.filter { it.end <= now && (it.kind to it.start) !in known }.forEach { store.addUsage(it.copy(id = 0)) }

        val attempts = store.attempts(Instant.EPOCH, now).mapTo(HashSet()) { it.screen to it.at }
        backup.attempts.filter { it.at <= now && (it.screen to it.at) !in attempts }.forEach {
            val outcome = if (it.outcome == AttemptOutcome.PENDING) AttemptOutcome.LEFT else it.outcome
            store.addAttempt(it.copy(id = 0, outcome = outcome))
        }

        val book = RuleBook(store)
        val waiting = book.waiting(now).map { it.key }
        backup.requests.filter { it.status == RequestStatus.WAITING && it.key !in waiting }
            .filter { it.key.isLooser(it.newValue, than = store.rules().effective(it.key, today)) }
            .forEach { book.change(it.key, it.newValue, now, today) }
    }
}

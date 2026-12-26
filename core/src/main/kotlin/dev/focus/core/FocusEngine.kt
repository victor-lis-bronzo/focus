package dev.focus.core

import java.time.Duration
import java.time.Instant
import java.time.ZoneId

/** What is in front of the user. */
sealed interface Foreground {
    data class Target(val screen: Place) : Foreground

    /** Focus's own blocking screen. */
    data object Cover : Foreground

    /** A call, an alarm, a permission question, the notification shade: the user did not go anywhere. */
    data object Interruption : Foreground
    data object Launcher : Foreground
    data object Other : Foreground
}

/** What has to cover the app. */
sealed interface Cover {
    val screen: Place

    data class Attempt(
        override val screen: Place,
        val number: Int,
        val appSecondsToday: Long,
        val leftToday: Int,
        val waitSeconds: Int,
        val waitEnds: Instant,
    ) : Cover

    data class Never(override val screen: Place, val number: Int) : Cover
    data class Asleep(override val screen: Place, val until: Instant) : Cover
    data class Limit(
        override val screen: Place,
        val reason: LimitReason,
        val nextAt: Instant?,
        /** Minutes per day of a chosen app. */
        val dayMinutes: Int? = null,
    ) : Cover
}

/** Time in an app since "Entrar mesmo assim", and in the whole day. */
data class Visit(val app: TargetApp, val seconds: Long, val todaySeconds: Long)

sealed interface Effect {
    data class Warn(val screen: Place, val secondsLeft: Long) : Effect

    /** Leave the blocked screen the app opened on, for direct or search. */
    data class SkipLanding(val app: TargetApp) : Effect
    data object PauseMedia : Effect
    data object GoHome : Effect
    data class UnknownScreen(val app: TargetApp) : Effect
}

/**
 * Joins the rules: receives what is on screen and the time, answers what covers it. Not thread-safe; the app
 * calls it from one thread. It never reads a clock.
 */
class FocusEngine(private val store: FocusStore) {
    var cover: Cover? = null
        private set

    private class Session(val attemptId: Long, val screen: Place, val startedAt: Instant, val cover: Cover.Attempt) {
        var enteredAt: Instant? = null
        var lastSeen: Instant = startedAt
        var landingSkipped = false
    }

    private class OpenUsage(val id: Long, val start: Instant)

    private val sessions = mutableMapOf<App, Session>()
    private val openUsage = mutableMapOf<Usage, OpenUsage>()
    private var front: Foreground = Foreground.Other
    /** The last notice given, and in which app. */
    private var warned: Pair<App, Long>? = null
    private var interruptedAt: Instant? = null
    private var leftAt: Pair<App, Instant>? = null

    /** Whether the time has to be checked again soon even if nothing changes on screen. */
    val needsTicks: Boolean get() = front is Foreground.Target || cover != null

    /**
     * The visit going on in front of the user; none while something covers the app. Reads what [show] just saved.
     * Chosen apps have none: a strip that never leaves would be in the way of a film or a game.
     */
    fun visit(now: Instant, zone: ZoneId): Visit? {
        val app = (front as? Foreground.Target)?.screen?.app as? TargetApp ?: return null
        val entered = sessions[app]?.enteredAt ?: return null
        val kind = appUsage(app)
        if (cover != null || kind !in openUsage) return null
        val today = dayOf(now, zone).first
        val usage = store.usage(minOf(today, entered), now).filter { it.kind == kind }
        return Visit(app, usage.sumOf { it.secondsWithin(entered, now) }, usage.sumOf { it.secondsWithin(today, now) })
    }

    fun tick(now: Instant, zone: ZoneId): List<Effect> = show(front, now, zone)

    fun show(foreground: Foreground, now: Instant, zone: ZoneId): List<Effect> {
        val previous = front
        front = foreground
        extendUsage(now)
        trackInterruption(previous, foreground, now)
        // It was in front until now, however long ago the last event was.
        if (previous is Foreground.Target) sessions[previous.screen.app]?.lastSeen = now
        val effects = mutableListOf<Effect>()
        when (foreground) {
            is Foreground.Target -> onTarget(foreground.screen, now, zone, effects)
            Foreground.Cover -> {
                stopUsage()
                refreshCover(now, zone)
            }
            Foreground.Interruption -> stopUsage()
            Foreground.Launcher, Foreground.Other -> {
                stopUsage()
                giveUpPending(now)
                if (foreground == Foreground.Launcher) {
                    sessions.clear()
                    leftAt = null
                }
                cover = null
                if (previous is Foreground.Target && previous.screen == Screen.YOUTUBE_VIDEO) effects += Effect.PauseMedia
            }
        }
        return effects
    }

    fun screenOff(now: Instant, zone: ZoneId): List<Effect> = show(Foreground.Other, now, zone)

    /** "Entrar mesmo assim". Ignored while the wait runs. */
    fun enter(now: Instant): List<Effect> {
        val attempt = cover as? Cover.Attempt ?: return emptyList()
        val session = sessions[attempt.screen.app] ?: return emptyList()
        if (now < attempt.waitEnds) return emptyList()
        store.resolveAttempt(session.attemptId, AttemptOutcome.ENTERED, secondsBetween(session.startedAt, now))
        session.enteredAt = now
        session.lastSeen = now
        cover = null
        // The apps reopen where they were, even on Reels or Shorts. Entering always leads somewhere allowed.
        if (session.screen.access != Screen.Access.NEVER) return emptyList()
        val app = attempt.screen.app as? TargetApp ?: return emptyList()
        session.landingSkipped = true
        return listOf(Effect.SkipLanding(app))
    }

    /** "Sair". Not offered during the wait, so it is ignored then. */
    fun leave(now: Instant): List<Effect> {
        val current = cover ?: return emptyList()
        if (current is Cover.Attempt && now < current.waitEnds) return emptyList()
        giveUpPending(now)
        sessions.remove(current.screen.app)
        leftAt = current.screen.app to now
        cover = null
        return listOf(Effect.GoHome)
    }

    /** A long call must not use up the time the user has to come back. */
    private fun trackInterruption(previous: Foreground, current: Foreground, now: Instant) {
        if (current == Foreground.Interruption) {
            if (previous != Foreground.Interruption) interruptedAt = now
            return
        }
        val since = interruptedAt ?: return
        sessions.values.forEach { it.lastSeen = it.lastSeen.plus(Duration.between(since, now)) }
        interruptedAt = null
    }

    private fun onTarget(screen: Place, now: Instant, zone: ZoneId, effects: MutableList<Effect>) {
        val app = screen.app
        // The app may still report itself for an instant while the phone goes home.
        leftAt?.let { (leftApp, at) -> if (leftApp == app && Duration.between(at, now) < LEAVING) return }
        // Going straight from one target to another gives up on the first.
        sessions.filter { (other, session) -> other != app && session.enteredAt == null }
            .forEach { (other, session) -> giveUp(other, session, now) }

        val rules = store.rules()
        val asleepUntil = asleepUntil(app, rules, now, zone)
        if (asleepUntil != null) {
            giveUpPending(now)
            sessions.remove(app)
            return block(Cover.Asleep(screen, asleepUntil), now, effects)
        }
        if (isOff(app, rules)) {
            stopUsage()
            cover = null
            return
        }
        if (isBlockedWhole(screen, rules)) return blockAlways(screen, now, zone, effects)

        val session = enteredSession(app, now)
        if (session == null) {
            stopUsage()
            val limited = if (app == TargetApp.YOUTUBE) Screen.YOUTUBE_VIDEO else screen as? ChosenPlace
            if (limited != null && pendingSession(app) == null) {
                val status = budget(limited, rules, now, zone)
                if (status.reason != null) {
                    return block(Cover.Limit(limited, status.reason, status.nextAt, dayMinutes(limited, rules)), now, effects)
                }
            }
            cover = pendingSession(app)?.cover ?: startAttempt(screen, now, zone)
            return
        }

        session.lastSeen = now
        when (screen.access) {
            Screen.Access.NEVER -> {
                val justEntered = Duration.between(session.enteredAt, now) < LANDING_GRACE
                if (justEntered && screen == session.screen && app is TargetApp) {
                    if (!session.landingSkipped) effects += Effect.SkipLanding(app)
                    session.landingSkipped = true
                    count(setOf(appUsage(app)), now)
                } else {
                    blockAlways(screen, now, zone, effects)
                }
            }
            Screen.Access.LIMITED -> {
                val status = budget(screen, rules, now, zone)
                if (status.reason != null) {
                    block(Cover.Limit(screen, status.reason, status.nextAt, dayMinutes(screen, rules)), now, effects)
                } else {
                    cover = null
                    count(setOf(appUsage(app), limitedUsage(screen)), now)
                    warnNearTheEnd(screen, status, effects)
                }
            }
            Screen.Access.FREE -> {
                cover = null
                count(setOf(appUsage(app)), now)
                if (screen is Screen && screen.isUnknown) effects += Effect.UnknownScreen(screen.app)
            }
        }
    }

    /** Once for each mark passed, so a match can still be finished after the first notice. */
    private fun warnNearTheEnd(screen: Place, status: BudgetStatus, effects: MutableList<Effect>) {
        val marks = if (screen is ChosenPlace) CHOSEN_WARNINGS else WARNINGS
        val passed = marks.filter { status.availableSeconds <= it }.minOrNull()
        val last = warned?.takeIf { it.first == screen.app }?.second
        warned = passed?.let { screen.app to it }
        if (passed != null && (last == null || passed < last)) effects += Effect.Warn(screen, status.availableSeconds)
    }

    private fun asleepUntil(app: App, rules: RuleSet, now: Instant, zone: ZoneId): Instant? =
        if (app is ChosenApp && (rules[AppLimit(app)] == AppLimit.NONE || rules[AppSleep(app)] == 0)) null
        else SleepWindow(rules, zone).blockedUntil(now, store.wakeState().wokeAt)

    private fun isBlockedWhole(screen: Place, rules: RuleSet) = when (screen) {
        is ChosenPlace -> rules[AppLimit(screen.app)] == 0
        is Screen -> screen.isWeb || screen.app == TargetApp.TIKTOK || screen.app == TargetApp.THREADS
    }

    private fun refreshCover(now: Instant, zone: ZoneId) {
        when (val current = cover) {
            is Cover.Asleep -> if (now >= current.until) cover = null
            is Cover.Limit -> if (current.nextAt != null && now >= current.nextAt) cover = null
            // The night can begin while the attempt screen is up.
            is Cover.Attempt -> asleepUntil(current.screen.app, store.rules(), now, zone)?.let {
                giveUpPending(now)
                sessions.remove(current.screen.app)
                cover = Cover.Asleep(current.screen, it)
            }
            is Cover.Never, null -> Unit
        }
    }

    private fun startAttempt(screen: Place, now: Instant, zone: ZoneId): Cover.Attempt {
        val attempts = attemptsToday(now, zone).filter {
            it.screen.app == screen.app && it.outcome != AttemptOutcome.BLOCKED
        }
        val number = attempts.size + 1
        val wait = waitSeconds(number)
        val (from, to) = dayOf(now, zone)
        val cover = Cover.Attempt(
            screen = screen,
            number = number,
            appSecondsToday = store.usage(from, to).filter { it.kind == appUsage(screen.app) }.sumOf { it.secondsWithin(from, to) },
            leftToday = attempts.count { it.outcome == AttemptOutcome.LEFT },
            waitSeconds = wait,
            waitEnds = now.plusSeconds(wait.toLong()),
        )
        val id = store.addAttempt(Attempt(now, screen, AttemptOutcome.PENDING))
        sessions[screen.app] = Session(id, screen, now, cover)
        return cover
    }

    private fun blockAlways(screen: Place, now: Instant, zone: ZoneId, effects: MutableList<Effect>) {
        val number = attemptsToday(now, zone).count { it.screen == screen && it.outcome == AttemptOutcome.BLOCKED } + 1
        block(Cover.Never(screen, number), now, effects)
    }

    /** Counts once per appearance: the same block still standing is not a new attempt. */
    private fun block(next: Cover, now: Instant, effects: MutableList<Effect>) {
        stopUsage()
        val current = cover
        if (current != null && current::class == next::class && current.screen == next.screen) return
        store.addAttempt(Attempt(now, next.screen, AttemptOutcome.BLOCKED))
        cover = next
        effects += Effect.PauseMedia
    }

    private fun pendingSession(app: App) = sessions[app]?.takeIf { it.enteredAt == null }

    private fun enteredSession(app: App, now: Instant): Session? {
        val session = sessions[app]?.takeIf { it.enteredAt != null } ?: return null
        if (Duration.between(session.lastSeen, now) <= RETURN_GRACE) return session
        sessions.remove(app)
        return null
    }

    private fun giveUpPending(now: Instant) {
        sessions.filterValues { it.enteredAt == null }.forEach { (app, session) -> giveUp(app, session, now) }
    }

    private fun giveUp(app: App, session: Session, now: Instant) {
        store.resolveAttempt(session.attemptId, AttemptOutcome.LEFT, secondsBetween(session.startedAt, now))
        sessions.remove(app)
    }

    private fun dayMinutes(screen: Place, rules: RuleSet) = (screen as? ChosenPlace)?.let { rules[AppLimit(it.app)] }

    private fun isOff(app: App, rules: RuleSet) =
        (app is ChosenApp && rules[AppLimit(app)] == AppLimit.NONE) ||
            (app == TargetApp.TIKTOK && rules[RuleKey.BLOCK_TIKTOK] == 0) ||
            (app == TargetApp.THREADS && rules[RuleKey.BLOCK_THREADS] == 0)

    private fun budget(screen: Place, rules: RuleSet, now: Instant, zone: ZoneId): BudgetStatus {
        val kind = limitedUsage(screen)
        val budget = Budget(zone) { day ->
            when (kind) {
                is ChosenUsage -> BudgetLimits.chosen(rules, kind.app)
                UsageKind.YOUTUBE_VIDEO -> BudgetLimits.youtube(rules, day)
                else -> BudgetLimits.friends(rules)
            }
        }
        return budget.status(store.usage(now.minus(LOOK_BACK), now).filter { it.kind == kind }, now)
    }

    private fun count(kinds: Set<Usage>, now: Instant) {
        openUsage.keys.retainAll(kinds)
        for (kind in kinds) {
            if (kind !in openUsage) openUsage[kind] = OpenUsage(store.addUsage(UsageSegment(kind, now, 0)), now)
        }
    }

    private fun extendUsage(now: Instant) {
        for (usage in openUsage.values) {
            store.setUsageSeconds(usage.id, Duration.between(usage.start, now).seconds.coerceAtLeast(0))
        }
    }

    private fun stopUsage() = openUsage.clear()

    private fun attemptsToday(now: Instant, zone: ZoneId): List<Attempt> {
        val (from, to) = dayOf(now, zone)
        return store.attempts(from, to)
    }

    private fun secondsBetween(from: Instant, to: Instant) = Duration.between(from, to).seconds.toInt()

    companion object {
        /** Coming back this soon from another app is still the same entry. The launcher always ends it. */
        val RETURN_GRACE: Duration = Duration.ofSeconds(60)

        /** Time for the app to leave the blocked screen it opened on. */
        val LANDING_GRACE: Duration = Duration.ofSeconds(5)
        private val LEAVING: Duration = Duration.ofMillis(1500)
        const val WARNING_SECONDS = 120L
        private val WARNINGS = listOf(WARNING_SECONDS)
        private val CHOSEN_WARNINGS = listOf(WARNING_SECONDS, 600L)

        /** Enough for the longest day, time and pause. */
        private val LOOK_BACK: Duration = Duration.ofHours(48)

        fun appUsage(app: App): Usage = when (app) {
            is ChosenApp -> ChosenUsage(app)
            TargetApp.YOUTUBE -> UsageKind.APP_YOUTUBE
            else -> UsageKind.APP_INSTAGRAM
        }

        fun limitedUsage(screen: Place): Usage = when (val app = screen.app) {
            is ChosenApp -> ChosenUsage(app)
            TargetApp.YOUTUBE -> UsageKind.YOUTUBE_VIDEO
            else -> UsageKind.FRIENDS_MEDIA
        }
    }
}

/** Start and end of the day that contains [now]. */
fun dayOf(now: Instant, zone: ZoneId): Pair<Instant, Instant> {
    val day = now.atZone(zone).toLocalDate()
    return day.atStartOfDay(zone).toInstant() to day.plusDays(1).atStartOfDay(zone).toInstant()
}

package dev.focus.app.ui

import dev.focus.core.AppLimit
import dev.focus.core.ChangeRequest
import dev.focus.core.ChosenApp
import dev.focus.core.ElementNames
import dev.focus.core.DayStats
import dev.focus.core.RuleKey
import dev.focus.core.RuleSet
import dev.focus.core.TodayStats
import dev.focus.core.blockedBy
import dev.focus.core.chosenApps
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Rules and records turned into what the screens draw. */
object Presenters {
    fun today(stats: TodayStats, incomplete: Set<LocalDate>, now: Instant, zone: ZoneId, warning: String?) = TodayUi(
        total = Texts.duration(stats.today.totalSeconds),
        comparison = Texts.comparison(
            stats.today.comparableSeconds,
            hasHistory = stats.week.any { it.comparableSeconds > 0 },
            others = stats.today.totalSeconds > stats.today.comparableSeconds,
        ),
        limitMinutes = (stats.youtube.dayLimitSeconds / 60).toInt(),
        spentMinutes = stats.youtube.usedTodaySeconds / 60f,
        reservedMinutes = stats.youtube.reservedSeconds / 60f,
        youtubeSpent = "${stats.youtube.usedTodaySeconds / 60} de ${stats.youtube.dayLimitSeconds / 60} min",
        nextBlock = Texts.nextBlock(stats.youtubeNextAt, now, zone),
        reserved = stats.youtube.reservedSeconds.takeIf { it > 0 }?.let { "${it / 60} min" },
        friendsLeft = "${(stats.friends.dayLimitSeconds - stats.friends.usedTodaySeconds).coerceAtLeast(0) / 60} min",
        gaveUp = stats.today.attempts.left,
        attempts = stats.today.attempts.total,
        week = bars(stats.week, incomplete),
        warning = warning,
        apps = stats.apps.map { app ->
            TodayUi.AppUse(
                app.app.label,
                Texts.appUse(app.usedSeconds, app.limitSeconds),
                if (app.limitSeconds == 0L) 1f else (app.usedSeconds / app.limitSeconds.toFloat()).coerceAtMost(1f),
            )
        },
    )

    fun bars(days: List<DayStats>, incomplete: Set<LocalDate>) = days.mapIndexed { index, day ->
        TodayUi.Bar(
            label = if (index == days.lastIndex) "Hoje" else Texts.weekday(day.day),
            left = day.attempts.left,
            entered = day.attempts.entered,
            incomplete = day.day in incomplete,
        )
    }

    /** Every installed app, with what can be done with it. */
    fun choices(installed: List<ChosenApp>, rules: RuleSet): List<AppChoice> {
        val chosen = rules.chosenApps()
        val repeated = installed.groupingBy { it.label }.eachCount().filterValues { it > 1 }.keys
        return installed.map { app ->
            val blocked = rules.blockedBy(app.packageName)
            AppChoice(
                app,
                // Two apps can have the same name; the package tells them apart.
                detail = app.packageName.takeIf { app.label in repeated },
                status = when {
                    app.packageName == ElementNames.Packages.INSTAGRAM || app.packageName == ElementNames.Packages.YOUTUBE -> AppChoice.Status.OwnRules
                    blocked != null -> AppChoice.Status.Blocked(blocked)
                    app.packageName in chosen -> AppChoice.Status.Limited(Texts.limit(rules[AppLimit(app)]))
                    else -> AppChoice.Status.Free
                },
            )
        }
    }

    fun rules(rules: RuleSet, requests: List<ChangeRequest>, now: Instant, zone: ZoneId): RulesUi {
        val today = now.atZone(zone).toLocalDate()
        fun value(key: RuleKey) = Texts.value(key, rules.effective(key, today))
        val blocked = listOf("Reels", "Shorts", "Explorar") +
            listOfNotNull("TikTok".takeIf { rules[RuleKey.BLOCK_TIKTOK] == 1 }, "Threads".takeIf { rules[RuleKey.BLOCK_THREADS] == 1 })
        return RulesUi(
            requests = requests.map { request ->
                RulesUi.Request(
                    id = request.id,
                    lead = when {
                        request.canConfirm(now) -> "Pedido pronto para confirmar."
                        requests.size == 1 -> "1 pedido esperando."
                        else -> "Pedido esperando."
                    },
                    detail = Texts.requestLine(request, now, zone),
                )
            },
            alwaysBlocked = blocked.dropLast(1).joinToString(", ") + " e ${blocked.last()}. Vale também nos navegadores.",
            limits = listOf(
                RulesUi.Rule("YouTube por dia", value(RuleKey.YOUTUBE_DAILY), listOf(RuleKey.YOUTUBE_DAILY)),
                RulesUi.Rule("YouTube por vez", value(RuleKey.YOUTUBE_PER_TIME), listOf(RuleKey.YOUTUBE_PER_TIME, RuleKey.YOUTUBE_PAUSE)),
                RulesUi.Rule("Redução por semana", value(RuleKey.YOUTUBE_WEEKLY_CUT), listOf(RuleKey.YOUTUBE_WEEKLY_CUT)),
                RulesUi.Rule(
                    "Stories e Reels de amigos",
                    value(RuleKey.FRIENDS_DAILY),
                    listOf(RuleKey.FRIENDS_DAILY, RuleKey.FRIENDS_PER_TIME, RuleKey.FRIENDS_PAUSE),
                ),
            ),
            apps = rules.chosenApps().values.map { app ->
                val limit = rules[AppLimit(app)]
                RulesUi.AppRule(app, if (limit == 0) Texts.limit(limit) else "${Texts.limit(limit)} por dia")
            },
            sleep = listOf(
                RulesUi.Rule(
                    "Bloqueio",
                    "${value(RuleKey.SLEEP_START)} às ${value(RuleKey.SLEEP_END)}",
                    listOf(RuleKey.SLEEP_START, RuleKey.SLEEP_END),
                ),
                RulesUi.Rule("Depois de acordar", value(RuleKey.WAKE_BLOCK), listOf(RuleKey.WAKE_BLOCK)),
            ),
        )
    }
}

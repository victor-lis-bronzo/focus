package dev.focus.app.data

import dev.focus.core.AppLimit
import dev.focus.core.Attempt
import dev.focus.core.AttemptOutcome
import dev.focus.core.ChangeRequest
import dev.focus.core.ChosenApp
import dev.focus.core.ClockState
import dev.focus.core.FocusStore
import dev.focus.core.RequestStatus
import dev.focus.core.RuleSet
import dev.focus.core.StoredKeys
import dev.focus.core.TargetApp
import dev.focus.core.UsageSegment
import dev.focus.core.WakeState
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Call from the Focus thread only; every method touches the disk. */
class RoomStore(private val db: FocusDatabase) : FocusStore {
    private val dao = db.dao()

    /** Names of the chosen apps, kept so that the history still has them after the app is uninstalled. */
    private val labels by lazy {
        dao.metaBetween(LABEL, LABEL_END).associateTo(HashMap()) { it.key.removePrefix(LABEL) to it.value }
    }

    private fun chosen(packageName: String) = ChosenApp(packageName, labels[packageName] ?: packageName)

    override fun <T> transaction(block: () -> T): T = db.runInTransaction<T> { block() }

    /** Must run once before anything else, with the trusted date. */
    fun start(today: LocalDate) {
        if (dao.meta(PROGRAM_START) == null) dao.upsert(MetaRow(PROGRAM_START, today.toString()))
    }

    override fun rules() = RuleSet(
        programStart = LocalDate.parse(checkNotNull(dao.meta(PROGRAM_START)) { "start() was not called" }),
        youtubeSetWeek = dao.meta(YOUTUBE_SET_WEEK)?.toInt() ?: 0,
        values = dao.rules().mapNotNull { row -> StoredKeys.rule(row.key, ::chosen)?.let { it to row.value } }.toMap(),
    )

    override fun saveRules(rules: RuleSet) = transaction {
        dao.upsert(rules.values.map { (key, value) -> RuleRow(key.key, value) })
        rules.values.keys.filterIsInstance<AppLimit>().map { it.app }.filter { labels[it.packageName] != it.label }.forEach {
            dao.upsert(MetaRow(LABEL + it.packageName, it.label))
            labels[it.packageName] = it.label
        }
        dao.upsert(MetaRow(PROGRAM_START, rules.programStart.toString()))
        dao.upsert(MetaRow(YOUTUBE_SET_WEEK, rules.youtubeSetWeek.toString()))
    }

    override fun requests() = dao.requests().mapNotNull { row ->
        val key = StoredKeys.rule(row.ruleKey, ::chosen) ?: return@mapNotNull null
        ChangeRequest(key, row.oldValue, row.newValue, Instant.ofEpochMilli(row.requestedAt), RequestStatus.valueOf(row.status), row.id)
    }

    override fun addRequest(request: ChangeRequest) = dao.insert(
        RequestRow(0, request.key.key, request.oldValue, request.newValue, request.requestedAt.toEpochMilli(), request.status.name),
    )

    override fun setRequestStatus(id: Long, status: RequestStatus) = dao.setRequestStatus(id, status.name)

    override fun attempts(from: Instant, to: Instant) = dao.attempts(from.toEpochMilli(), to.toEpochMilli()).mapNotNull { row ->
        val screen = StoredKeys.place(row.screen, ::chosen) ?: return@mapNotNull null
        Attempt(Instant.ofEpochMilli(row.at), screen, AttemptOutcome.valueOf(row.outcome), row.waitedSeconds, row.id)
    }

    override fun addAttempt(attempt: Attempt) =
        dao.insert(AttemptRow(0, attempt.at.toEpochMilli(), attempt.screen.key, attempt.outcome.name, attempt.waitedSeconds))

    override fun resolveAttempt(id: Long, outcome: AttemptOutcome, waitedSeconds: Int) =
        dao.resolveAttempt(id, outcome.name, waitedSeconds)

    override fun usage(from: Instant, to: Instant) = dao.usage(from.toEpochMilli(), to.toEpochMilli()).mapNotNull { row ->
        StoredKeys.usage(row.kind, ::chosen)?.let { UsageSegment(it, Instant.ofEpochMilli(row.startedAt), row.seconds, row.id) }
    }

    override fun addUsage(segment: UsageSegment) =
        dao.insert(UsageRow(0, segment.kind.key, segment.start.toEpochMilli(), segment.seconds))

    override fun setUsageSeconds(id: Long, seconds: Long) = dao.setUsageSeconds(id, seconds)

    override fun wakeState() = WakeState(instant(LAST_USE), instant(WOKE_AT))

    override fun saveWakeState(state: WakeState) {
        state.lastUse?.let { dao.upsert(MetaRow(LAST_USE, it.toEpochMilli().toString())) }
        state.wokeAt?.let { dao.upsert(MetaRow(WOKE_AT, it.toEpochMilli().toString())) }
    }

    fun clock(): ClockState? {
        val parts = dao.meta(CLOCK)?.split('|') ?: return null
        return ClockState(
            trustedMillis = parts[0].toLong(),
            elapsedMillis = parts[1].toLong(),
            bootCount = parts[2].toInt(),
            wallOffsetMillis = parts[3].toLong(),
            zone = ZoneId.of(parts[4]),
            candidateZone = parts[5].takeIf(String::isNotEmpty)?.let(ZoneId::of),
            candidateSinceMillis = parts[6].toLong(),
        )
    }

    fun saveClock(state: ClockState) = dao.upsert(
        MetaRow(
            CLOCK,
            with(state) {
                listOf(trustedMillis, elapsedMillis, bootCount, wallOffsetMillis, zone.id, candidateZone?.id.orEmpty(), candidateSinceMillis)
            }.joinToString("|"),
        ),
    )

    fun incompleteDays(): Set<LocalDate> = dao.incompleteDays().mapTo(HashSet()) { LocalDate.ofEpochDay(it.epochDay) }
    fun markIncomplete(day: LocalDate) = dao.upsert(IncompleteDayRow(day.toEpochDay()))

    /** True the first time this app version shows a screen Focus does not know. */
    fun recordUnknown(app: TargetApp, version: String, now: Instant): Boolean {
        if (dao.unknownScreens().any { it.app == app.name && it.version == version }) return false
        dao.upsert(UnknownScreenRow(app.name, version, now.toEpochMilli()))
        return true
    }

    fun unknownScreens(): List<UnknownScreenRow> = dao.unknownScreens()

    var captureEnabled: Boolean
        get() = dao.meta(CAPTURE) == "1"
        set(value) = dao.upsert(MetaRow(CAPTURE, if (value) "1" else "0"))

    private fun instant(key: String) = dao.meta(key)?.toLong()?.let(Instant::ofEpochMilli)

    private companion object {
        const val PROGRAM_START = "program_start"
        const val YOUTUBE_SET_WEEK = "youtube_set_week"
        const val LAST_USE = "last_use"
        const val WOKE_AT = "woke_at"
        const val CLOCK = "clock"
        const val CAPTURE = "capture_enabled"
        const val LABEL = "app_label:"

        /** The first key after every label. */
        const val LABEL_END = "app_label;"
    }
}

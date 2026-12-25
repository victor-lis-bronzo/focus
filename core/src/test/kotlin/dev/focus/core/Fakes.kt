package dev.focus.core

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

val ZONE: ZoneId = ZoneId.of("America/Sao_Paulo")
val DAY: LocalDate = LocalDate.of(2027, 1, 4)

fun at(time: String, day: LocalDate = DAY): Instant = LocalDateTime.parse("${day}T$time").atZone(ZONE).toInstant()
fun minutes(value: Long): Duration = Duration.ofMinutes(value)
fun seconds(value: Long): Duration = Duration.ofSeconds(value)

class MemoryStore(private var rules: RuleSet = RuleSet(programStart = DAY)) : FocusStore {
    private val requests = mutableListOf<ChangeRequest>()
    private val attempts = mutableListOf<Attempt>()
    private val usage = mutableListOf<UsageSegment>()
    private var wake = WakeState()
    private var nextId = 1L

    override fun <T> transaction(block: () -> T) = block()
    override fun rules() = rules
    override fun saveRules(rules: RuleSet) { this.rules = rules }
    override fun requests() = requests.toList()
    override fun addRequest(request: ChangeRequest) = nextId++.also { requests += request.copy(id = it) }
    override fun setRequestStatus(id: Long, status: RequestStatus) = requests.replaceAll { if (it.id == id) it.copy(status = status) else it }
    override fun attempts(from: Instant, to: Instant) = attempts.filter { it.at >= from && it.at < to }
    override fun addAttempt(attempt: Attempt) = nextId++.also { attempts += attempt.copy(id = it) }
    override fun resolveAttempt(id: Long, outcome: AttemptOutcome, waitedSeconds: Int) =
        attempts.replaceAll { if (it.id == id) it.copy(outcome = outcome, waitedSeconds = waitedSeconds) else it }
    override fun usage(from: Instant, to: Instant) = usage.filter { it.end >= from && it.start < to }
    override fun addUsage(segment: UsageSegment) = nextId++.also { usage += segment.copy(id = it) }
    override fun setUsageSeconds(id: Long, seconds: Long) = usage.replaceAll { if (it.id == id) it.copy(seconds = seconds) else it }
    override fun wakeState() = wake
    override fun saveWakeState(state: WakeState) { wake = state }

    fun allAttempts() = attempts.toList()
    fun allUsage() = usage.toList()
}

/** Time that moves only when the test says so. */
class FakeClock(var now: Instant) {
    fun pass(duration: Duration) { now = now.plus(duration) }
}

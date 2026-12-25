package dev.focus.app

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import dev.focus.app.data.RoomStore
import dev.focus.core.ClockReading
import dev.focus.core.ClockState
import dev.focus.core.TrustedClock
import java.time.DateTimeException
import java.time.ZoneId

/** Feeds the trusted clock with the phone's clocks and remembers it. Focus thread only. */
class PhoneClock(private val store: RoomStore, private val read: () -> ClockReading) {
    private var state: ClockState? = store.clock()
    private var savedAtMillis = 0L

    fun now(): ClockState {
        val previous = state
        val next = TrustedClock.advance(previous, read())
        state = next
        // Saved now and then, and at once when something other than the passing of time changed.
        val jumped = previous == null || previous.bootCount != next.bootCount || previous.zone != next.zone ||
            previous.candidateZone != next.candidateZone ||
            kotlin.math.abs(previous.wallOffsetMillis - next.wallOffsetMillis) > 1_000
        if (jumped || next.trustedMillis - savedAtMillis > SAVE_EVERY_MILLIS) {
            store.saveClock(next)
            savedAtMillis = next.trustedMillis
        }
        return next
    }

    companion object {
        private const val SAVE_EVERY_MILLIS = 30_000L

        fun readPhone(context: Context) = ClockReading(
            wallMillis = System.currentTimeMillis(),
            elapsedMillis = SystemClock.elapsedRealtime(),
            bootCount = Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, 0),
            zone = ZoneId.systemDefault(),
            networkMillis = try {
                SystemClock.currentNetworkTimeClock().millis()
            } catch (_: DateTimeException) {
                null
            },
        )
    }
}

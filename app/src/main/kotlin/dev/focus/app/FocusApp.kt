package dev.focus.app

import android.app.Application
import android.content.Context
import android.os.Handler
import android.os.HandlerThread
import androidx.room.Room
import dev.focus.app.capture.CaptureMode
import dev.focus.app.data.FocusDatabase
import dev.focus.app.data.RoomStore
import dev.focus.core.ClockReading
import dev.focus.core.ClockState
import dev.focus.core.Cover
import dev.focus.core.FocusEngine
import dev.focus.core.RuleBook
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.android.asCoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File

open class FocusApp : Application() {
    val focus: Focus by lazy { createFocus() }

    /** Tests replace it to control the clock. */
    protected open fun createFocus() = Focus.create(this)
}

val Context.focus: Focus get() = (applicationContext as FocusApp).focus

/** The parts shared by the service and the screens. Everything that decides or stores runs on one thread. */
class Focus(
    db: Lazy<FocusDatabase>,
    val handler: Handler,
    private val readClock: () -> ClockReading,
    captureDir: File,
) {
    val dispatcher: CoroutineDispatcher = handler.asCoroutineDispatcher("focus")

    // Opened on first use, always on the Focus thread.
    val store: RoomStore by lazy { RoomStore(db.value) }
    private val clock by lazy { PhoneClock(store, readClock).also { store.start(it.now().run { now.atZone(zone).toLocalDate() }) } }
    val engine by lazy { clock; FocusEngine(store) }
    val ruleBook by lazy { clock; RuleBook(store) }
    val capture = CaptureMode(captureDir)

    private val _cover = MutableStateFlow<Cover?>(null)
    val cover: StateFlow<Cover?> = _cover.asStateFlow()

    /** Whether the accessibility service is really running, not only switched on. */
    val serviceRunning = MutableStateFlow(false)

    /** Set by the service, so a button on the blocking screen reaches it. */
    @Volatile var onUserChoice: ((Choice) -> Unit)? = null

    enum class Choice { LEAVE, ENTER }

    fun time(): ClockState = clock.now()

    fun publishCover() { _cover.value = engine.cover }

    /** Runs [block] on the Focus thread, with the trusted time. */
    suspend fun <T> withStore(block: Focus.(ClockState) -> T): T = withContext(dispatcher) { block(time()) }

    companion object {
        fun create(context: Context): Focus {
            val thread = HandlerThread("focus").apply { start() }
            return Focus(
                db = lazy { Room.databaseBuilder(context, FocusDatabase::class.java, "focus.db").build() },
                handler = Handler(thread.looper),
                readClock = { PhoneClock.readPhone(context) },
                captureDir = File(context.getExternalFilesDir(null) ?: context.filesDir, "captures"),
            )
        }
    }
}

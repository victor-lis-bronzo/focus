package dev.focus.app

import android.app.Application
import android.os.Handler
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import dev.focus.app.data.FocusDatabase
import dev.focus.app.data.RoomStore
import java.time.LocalDate
import java.time.ZoneId

val ZONE: ZoneId = ZoneId.of("America/Sao_Paulo")
val DAY: LocalDate = LocalDate.of(2027, 1, 4)
fun at(time: String, day: LocalDate = DAY) = java.time.LocalDateTime.parse("${day}T$time").atZone(ZONE).toInstant()!!

fun openDatabase(name: String? = null): FocusDatabase {
    val context = ApplicationProvider.getApplicationContext<Application>()
    val builder = if (name == null) Room.inMemoryDatabaseBuilder(context, FocusDatabase::class.java) else Room.databaseBuilder(context, FocusDatabase::class.java, name)
    return builder.allowMainThreadQueries().build()
}

fun roomStore(db: FocusDatabase = openDatabase()) = RoomStore(db).apply { start(DAY) }

val mainHandler get() = Handler(Looper.getMainLooper())

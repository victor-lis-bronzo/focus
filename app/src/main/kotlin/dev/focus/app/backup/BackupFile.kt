package dev.focus.app.backup

import dev.focus.core.Attempt
import dev.focus.core.AttemptOutcome
import dev.focus.core.Backup
import dev.focus.core.ChangeRequest
import dev.focus.core.RequestStatus
import dev.focus.core.RuleKey
import dev.focus.core.RuleSet
import dev.focus.core.Screen
import dev.focus.core.UsageKind
import dev.focus.core.UsageSegment
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDate

class BackupException(message: String) : Exception(message)

/** The backup as one readable JSON file. Reading it changes nothing; a bad file fails before any change. */
object BackupFile {
    const val FORMAT = 1

    fun write(backup: Backup, now: Instant): String = JSONObject()
        .put("app", "focus")
        .put("format", FORMAT)
        .put("exported_at", now.toString())
        .put(
            "rules",
            JSONObject()
                .put("program_start", backup.rules.programStart.toString())
                .put("youtube_set_week", backup.rules.youtubeSetWeek)
                .put("values", JSONObject(backup.rules.values.mapKeys { it.key.name })),
        )
        .put("requests", array(backup.requests) {
            put("rule", it.key.name).put("old", it.oldValue).put("new", it.newValue)
                .put("at", it.requestedAt.toEpochMilli()).put("status", it.status.name)
        })
        .put("attempts", array(backup.attempts) {
            put("at", it.at.toEpochMilli()).put("screen", it.screen.name).put("outcome", it.outcome.name).put("waited", it.waitedSeconds)
        })
        .put("usage", array(backup.usage) {
            put("kind", it.kind.name).put("at", it.start.toEpochMilli()).put("seconds", it.seconds)
        })
        .toString(1)

    fun read(text: String): Backup {
        try {
            val json = JSONObject(text)
            if (json.getString("app") != "focus") throw BackupException("Este arquivo não é um backup do Focus.")
            if (json.getInt("format") > FORMAT) throw BackupException("Este backup é de uma versão mais nova do Focus.")
            val rules = json.getJSONObject("rules")
            val values = rules.getJSONObject("values")
            return Backup(
                rules = RuleSet(
                    programStart = LocalDate.parse(rules.getString("program_start")),
                    youtubeSetWeek = rules.getInt("youtube_set_week"),
                    values = values.keys().asSequence().associate { name ->
                        val key = RuleKey.valueOf(name)
                        key to values.getInt(name).also { require(it in 0 until 24 * 60) }
                    },
                ),
                requests = list(json.getJSONArray("requests")) {
                    val key = RuleKey.valueOf(getString("rule"))
                    val new = getInt("new").also { require(it in key.choices) }
                    ChangeRequest(key, getInt("old"), new, Instant.ofEpochMilli(getLong("at")), RequestStatus.valueOf(getString("status")))
                },
                attempts = list(json.getJSONArray("attempts")) {
                    Attempt(
                        Instant.ofEpochMilli(getLong("at")), Screen.valueOf(getString("screen")),
                        AttemptOutcome.valueOf(getString("outcome")), getInt("waited"),
                    )
                },
                usage = list(json.getJSONArray("usage")) {
                    val seconds = getLong("seconds").also { require(it >= 0) }
                    UsageSegment(UsageKind.valueOf(getString("kind")), Instant.ofEpochMilli(getLong("at")), seconds)
                },
            )
        } catch (e: JSONException) {
            throw damaged(e)
        } catch (e: IllegalArgumentException) {
            throw damaged(e)
        } catch (e: DateTimeException) {
            throw damaged(e)
        }
    }

    private fun damaged(cause: Exception) = BackupException("O arquivo está danificado. Nada foi alterado.").apply { initCause(cause) }

    private fun <T> array(items: List<T>, fill: JSONObject.(T) -> Unit) =
        JSONArray().apply { items.forEach { item -> put(JSONObject().apply { fill(item) }) } }

    private fun <T> list(array: JSONArray, read: JSONObject.() -> T): List<T> =
        (0 until array.length()).map { array.getJSONObject(it).read() }
}

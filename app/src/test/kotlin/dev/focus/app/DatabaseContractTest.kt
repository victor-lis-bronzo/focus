package dev.focus.app

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * The stored data is a contract: a new column needs a new version and a migration, and none may hold a message,
 * a title, a web address or a contact.
 */
@RunWith(RobolectricTestRunner::class)
class DatabaseContractTest {
    private val schema = File(System.getProperty("focus.repo"), "app/schemas/dev.focus.app.data.FocusDatabase/1.json")

    // Expected test: local-database/T1
    @Test fun `version 1 stores only these columns`() {
        assertEquals("a new version needs its own contract here", listOf(schema.name), schema.parentFile!!.list()!!.toList())
        val entities = JSONObject(schema.readText()).getJSONObject("database").getJSONArray("entities")
        val columns = (0 until entities.length()).map(entities::getJSONObject).associate { table ->
            val fields = table.getJSONArray("fields")
            table.getString("tableName") to (0 until fields.length()).map { fields.getJSONObject(it).getString("columnName") }
        }
        assertEquals(
            mapOf(
                "attempt" to listOf("id", "at", "screen", "outcome", "waited_seconds"),
                "usage_block" to listOf("id", "kind", "started_at", "seconds"),
                "rule" to listOf("key", "value"),
                "change_request" to listOf("id", "rule_key", "old_value", "new_value", "requested_at", "status"),
                "incomplete_day" to listOf("epoch_day"),
                "unknown_screen" to listOf("app", "version", "at"),
                "meta" to listOf("key", "value"),
            ),
            columns,
        )
    }
}

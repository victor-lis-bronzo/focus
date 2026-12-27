package dev.focus.app

import android.app.Application
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.test.core.app.ApplicationProvider
import dev.focus.app.capture.CaptureMode
import dev.focus.app.capture.CaptureTarget
import dev.focus.app.service.NodeReader
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.time.Instant

@RunWith(RobolectricTestRunner::class)
class CaptureModeTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val dir = File(context.cacheDir, "captures")

    @Suppress("DEPRECATION")
    private fun node(id: String?, className: String, secret: String) = AccessibilityNodeInfo.obtain().apply {
        viewIdResourceName = id
        this.className = className
        isVisibleToUser = true
        text = secret
        contentDescription = "$secret descricao"
        hintText = "$secret dica"
        error = "$secret erro"
        paneTitle = "$secret painel"
        stateDescription = "$secret estado"
        tooltipText = "$secret balao"
        extras.putString("extra", "$secret extra")
    }

    /** Every place where Android can put text carries a secret, names included. */
    // Expected test: screen-detection/T7
    @Test fun `no text of any kind reaches the file`() {
        val root = node("com.instagram.android:id/message_list", "androidx.recyclerview.widget.RecyclerView", "SEGREDO1")
        val tree = NodeReader.read(root).let { read ->
            read.copy(
                children = listOf(
                    NodeReader.read(node("com.instagram.android:id/row", "android.widget.TextView", "SEGREDO2")),
                    // A name or class made of content, as some interfaces do.
                    NodeReader.read(node("SEGREDO3 fulano de tal", "SEGREDO4 oi tudo bem", "SEGREDO5")),
                    NodeReader.read(node("com.instagram.android:id/SEGREDO6 com espaco", "SEGREDO7", "SEGREDO8")),
                ),
            )
        }
        val file = CaptureMode(dir).save(CaptureTarget.INSTAGRAM_THREAD, "459.1", "INSTAGRAM_DIRECT", tree)
        val saved = file.readText()
        assertFalse(saved, saved.contains("SEGREDO"))
        assertFalse(saved, Regex("descricao|dica|erro|painel|estado|balao|extra|fulano|oi tudo").containsMatchIn(saved))
        assertTrue("the structure is there", saved.contains("message_list") && saved.contains("android.widget.TextView"))
        assertEquals(setOf("format", "screen", "app_version", "recognised_as", "tree"), JSONObject(saved).keys().asSequence().toSet())
    }

    // Expected test: screen-detection/T7
    @Test fun `texts of a real layout stay out`() {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val layout = FrameLayout(activity)
        layout.addView(TextView(activity).apply { text = "SEGREDO visivel"; contentDescription = "SEGREDO falado" })
        layout.addView(EditText(activity).apply { setText("SEGREDO digitado"); hint = "SEGREDO dica" })
        activity.setContentView(layout)
        val tree = NodeReader.read(layout.createAccessibilityNodeInfo())
        val saved = CaptureMode(dir).save(CaptureTarget.INSTAGRAM_DIRECT, "1", "X", tree).readText()
        assertFalse(saved, saved.contains("SEGREDO"))
    }

    @Test fun `only layout names are accepted as names`() {
        assertEquals("feed_tab", NodeReader.elementName("com.instagram.android:id/feed_tab"))
        listOf(null, "", "feed_tab", "Maria Silva", "a:id/b c", "com.x:id/").forEach { assertNull(it, NodeReader.elementName(it)) }
    }

    @Test fun `nothing is captured unless the user asks`() {
        val capture = CaptureMode(dir)
        assertNull(capture.armed)
        capture.arm(CaptureTarget.YOUTUBE_HOME, Instant.EPOCH)
        assertEquals(Instant.EPOCH.plusSeconds(20), capture.armed!!.at)
        capture.disarm()
        assertNull(capture.armed)
    }
}

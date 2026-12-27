package dev.focus.app

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Path
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import androidx.test.core.app.ApplicationProvider
import java.io.File
import kotlin.math.hypot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class IconTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val icon = context.getDrawable(R.mipmap.ic_launcher) as AdaptiveIconDrawable
    private val size = 432 // 4 px per dp of the 108 dp layer

    private fun draw(size: Int, paint: (Canvas) -> Unit) =
        Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).also { paint(Canvas(it)) }

    private fun Drawable.layer() = draw(size) { setBounds(0, 0, size, size); draw(it) }

    private fun Bitmap.save(name: String) {
        val file = File("build/outputs/icon/$name.png").apply { parentFile!!.mkdirs() }
        file.outputStream().use { compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Launchers may cut everything outside the 66 dp circle. */
    private fun assertInsideSafeCircle(layer: Bitmap) {
        var painted = 0
        for (y in 0 until size) for (x in 0 until size) {
            if (Color.alpha(layer.getPixel(x, y)) < 128) continue
            painted++
            val distance = hypot(x + 0.5 - size / 2, y + 0.5 - size / 2) / 4
            assertTrue("painted at $distance dp from the centre", distance <= 33.0)
        }
        assertTrue(painted > 0)
    }

    // Expected test: focus-screens/T7
    @Test fun `no launcher shape cuts the eye`() {
        assertInsideSafeCircle(icon.foreground.layer().also { it.save("foreground") })
        assertInsideSafeCircle(icon.monochrome!!.layer().also { it.save("monochrome") })
    }

    // Expected test: focus-screens/T7
    @Test fun `one colour still shows the pupil`() {
        val eye = icon.monochrome!!.layer()
        fun alpha(x: Int, y: Int) = Color.alpha(eye.getPixel(x * 4, y * 4))
        assertEquals("pupil", 0, alpha(54, 53))
        assertEquals("white of the eye", 255, alpha(54, 65))
        assertEquals("lid", 255, alpha(54, 41))
    }

    @Test fun `images for review`() {
        for (px in listOf(48, 96, 288)) draw(px) { canvas ->
            canvas.clipPath(Path().apply { addCircle(px / 2f, px / 2f, px / 2f, Path.Direction.CW) })
            for (layer in listOf(icon.background, icon.foreground)) {
                layer.setBounds(-px / 4, -px / 4, px + px / 4, px + px / 4)
                layer.draw(canvas)
            }
        }.save("round-$px")
    }
}

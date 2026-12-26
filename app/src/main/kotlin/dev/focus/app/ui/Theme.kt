@file:OptIn(ExperimentalTextApi::class)

package dev.focus.app.ui

import androidx.compose.ui.unit.Density
import androidx.compose.ui.platform.LocalConfiguration
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.focus.app.R

/** Colours of the Brasa theme, from the table in wiki/ui-specs/focus-screens.md. */
object Brasa {
    val ground = Color(0xFF100E0E)
    val surface = Color(0xFF292323)
    val line = Color(0xFF4A4040)
    val ink = Color(0xFFF6F1EF)
    val muted = Color(0xFFC4B8B4)
    val accent = Color(0xFFE2402F)
    val accentText = Color(0xFFF27A5C)
    val givenUp = Color(0xFF7A6D6A)

    /** One colour per app in the charts, told apart by colour-blind people too. */
    val instagram = accent
    val youtube = Color(0xFF4F8FD9)
    val chosen = listOf(Color(0xFFF0C04A), Color(0xFFD9EFE4), Color(0xFF9C7BE0))

    /** Text on the full-screen interruptions. */
    val white = Color.White
}

private val weights = listOf(400, 500, 600, 700, 800, 900)

private fun archivo(width: Float) = FontFamily(
    weights.map {
        Font(
            resId = R.font.archivo,
            weight = FontWeight(it),
            variationSettings = FontVariation.Settings(FontVariation.weight(it), FontVariation.width(width)),
        )
    },
)

private val families = listOf(100, 88, 85, 80).associateWith { archivo(it.toFloat()) }

private val webLineHeight = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)

/** Same parameters as the approved HTML: size, line height as a multiple, weight and width of the letters. */
fun archivo(
    size: TextUnit,
    weight: Int,
    lineHeight: Float,
    width: Int = 100,
    spacing: TextUnit = TextUnit.Unspecified,
    color: Color = Color.Unspecified,
    tabular: Boolean = false,
) = TextStyle(
    fontFamily = families.getValue(width),
    fontWeight = FontWeight(weight),
    fontSize = size,
    lineHeight = lineHeight.em,
    letterSpacing = spacing,
    color = color,
    lineHeightStyle = webLineHeight,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    fontFeatureSettings = if (tabular) "tnum" else null,
)

/** Large numbers keep their size when the system font grows; everything else follows it. */
@Composable
fun Dp.fixedSp(): TextUnit = with(LocalDensity.current) { this@fixedSp.toSp() }

val LocalInk = staticCompositionLocalOf { Brasa.ink }

/** Width of the approved images. */
private const val DESIGN_WIDTH = 390f

/**
 * The theme is always dark; the phone's light mode changes nothing. On a phone narrower than the approved images,
 * everything shrinks together, so the proportions stay as approved. The font size of the system still counts.
 */
@Composable
fun BrasaTheme(content: @Composable () -> Unit) {
    val base = LocalDensity.current
    val scale = (LocalConfiguration.current.screenWidthDp / DESIGN_WIDTH).coerceIn(0.85f, 1f)
    CompositionLocalProvider(
        LocalInk provides Brasa.ink,
        LocalDensity provides Density(base.density * scale, base.fontScale),
        content = content,
    )
}

object Type {
    val heading = archivo(20.sp, 600, 1.3f)
    val body = archivo(20.sp, 500, 1.4f)
    val section = archivo(20.sp, 800, 1.09f)
    val row = archivo(17.sp, 400, 1.3f)
    val rowValue = archivo(17.sp, 800, 1.3f)
    val text = archivo(17.sp, 400, 1.4f)
    val note = archivo(15.sp, 400, 1.4f)
}

internal val cardShape = 16.dp
internal val cardPadding = 18.dp
internal val buttonShape = 12.dp

/** Light icons in the status bar even when the phone is in light mode. */
fun ComponentActivity.darkEdgeToEdge() {
    val style = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
    enableEdgeToEdge(style, style)
}

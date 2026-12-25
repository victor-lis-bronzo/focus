package dev.focus.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp

/**
 * The logo: half an eye under a heavy lid, or the closed lid with its lashes. Drawn on the 76 x 45 grid of the
 * approved design. Only decoration, so the screen reader skips it.
 */
@Composable
fun BoredEye(width: Dp, modifier: Modifier = Modifier, open: Boolean = true) =
    Canvas(modifier.size(width, width * (45f / 76f))) {
        scale(size.width / 76f, pivot = Offset.Zero) {
            fun half(radius: Float, color: Color) = drawArc(
                color, 0f, 180f, useCenter = true, Offset(38f - radius, 13f - radius), Size(2 * radius, 2 * radius),
            )
            if (open) {
                half(32f, Brasa.ink)
                half(14f, Brasa.ground)
            } else {
                lashes.forEach { (from, to) -> drawLine(Brasa.ink, from, to, strokeWidth = 5f, cap = StrokeCap.Round) }
            }
            drawRoundRect(Brasa.accent, Offset(0f, if (open) 0f else 4f), Size(76f, 13f), CornerRadius(3f))
        }
    }

private val lashes = listOf(
    Offset(18f, 24f) to Offset(14f, 32f),
    Offset(38f, 26f) to Offset(38f, 35f),
    Offset(58f, 24f) to Offset(62f, 32f),
)

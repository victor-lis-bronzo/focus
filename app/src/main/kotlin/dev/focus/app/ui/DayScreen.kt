package dev.focus.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.focus.core.DayStats
import kotlin.math.cos
import kotlin.math.sin

private class Part(val name: String, val seconds: Long, val percent: Int, val color: Color)

/** How one day was split between the apps. */
@Composable
fun AppsCard(day: DayStats) = FocusCard(gap = 16.dp) {
    Heading("Tempo por aplicativo", Type.section)
    if (day.totalSeconds == 0L) {
        Label("Nenhum tempo no Instagram ou no YouTube.", Type.text, color = Brasa.muted)
        return@FocusCard
    }
    val (instagram, youtube) = Texts.percents(day.instagramSeconds, day.youtubeSeconds)
    // Always in the same order and colour, whichever is larger.
    val parts = listOf(
        Part("Instagram", day.instagramSeconds, instagram, Brasa.instagram),
        Part("YouTube", day.youtubeSeconds, youtube, Brasa.youtube),
    )
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(20.dp), Alignment.CenterVertically) {
        // The numbers beside it say the same, so a screen reader skips the drawing.
        Pie(parts, Modifier.size(116.dp))
        Column(Modifier.weight(1f), Arrangement.spacedBy(14.dp)) {
            parts.forEach { part ->
                Row(Modifier.semantics(mergeDescendants = true) {}, Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.lineOf(22.dp)) { Box(Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(part.color)) }
                    Column {
                        Label(part.name, Type.row)
                        Label(if (part.seconds == 0L) "não usado" else "${Texts.appTime(part.seconds)} · ${part.percent}%", Type.rowValue)
                    }
                }
            }
        }
    }
}

@Composable
private fun Pie(parts: List<Part>, modifier: Modifier) = Canvas(modifier) {
    val used = parts.filter { it.seconds > 0 }
    val total = used.sumOf { it.seconds }.toFloat()
    // Even a minute in a whole day must be seen; the exact number is beside the pie.
    val sweeps = used.map { it.seconds / total * 360f }.let { real ->
        val thin = real.indexOfFirst { it < THINNEST }
        if (used.size < 2 || thin < 0) real else real.mapIndexed { index, _ -> if (index == thin) THINNEST else 360f - THINNEST }
    }
    var start = -90f
    val cuts = mutableListOf<Float>()
    used.forEachIndexed { index, part ->
        drawArc(part.color, start, sweeps[index], useCenter = true)
        cuts += start
        start += sweeps[index]
    }
    if (used.size > 1) cuts.forEach { angle ->
        val radians = Math.toRadians(angle.toDouble())
        val edge = Offset(center.x + size.width / 2 * cos(radians).toFloat(), center.y + size.height / 2 * sin(radians).toFloat())
        drawLine(Brasa.surface, center, edge, 2.dp.toPx())
    }
}

private const val THINNEST = 6f

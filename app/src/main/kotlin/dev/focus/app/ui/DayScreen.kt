package dev.focus.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.focus.core.DayStats
import kotlin.math.cos
import kotlin.math.sin

private class Part(val name: String, val seconds: Long, val percent: Int, val color: Color)

/** How one day was split between the apps. */
@Composable
fun AppsCard(day: DayStats) = FocusCard(gap = 16.dp) {
    Heading("Tempo por app", Type.section)
    if (day.totalSeconds == 0L) {
        Label("Nenhum tempo nos apps com regra.", Type.text, color = Brasa.muted)
        return@FocusCard
    }
    val parts = parts(day)
    // The numbers below say the same, so a screen reader skips the drawing.
    Pie(parts, Modifier.align(Alignment.CenterHorizontally).size(180.dp))
    Column {
        parts.forEach { part ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 40.dp).semantics(mergeDescendants = true) {},
                Arrangement.spacedBy(10.dp), Alignment.CenterVertically,
            ) {
                Box(Modifier.size(14.dp).clip(RoundedCornerShape(4.dp)).background(part.color))
                Label(part.name, Type.row, Modifier.weight(1f))
                if (part.seconds > 0) Label("${part.percent}%", Type.row, color = Brasa.muted)
                Label(
                    if (part.seconds == 0L) "não usado" else Texts.appTime(part.seconds),
                    Type.rowValue.copy(textAlign = TextAlign.End), Modifier.widthIn(min = 62.dp),
                )
            }
        }
    }
}

/** The most used first. Instagram and YouTube always have the same colour; the least used of many chosen apps become one part. */
private fun parts(day: DayStats): List<Part> {
    val used = day.chosen.filter { it.seconds > 0 }
    val alone = if (used.size > Brasa.chosen.size) used.take(Brasa.chosen.size - 1) else used
    val rest = used.drop(alone.size).sumOf { it.seconds }
    val named = listOf(
        Triple("Instagram", day.instagramSeconds, Brasa.instagram),
        Triple("YouTube", day.youtubeSeconds, Brasa.youtube),
    ) + alone.mapIndexed { index, app -> Triple(app.app.label, app.seconds, Brasa.chosen[index]) } +
        listOfNotNull(Triple("Outros", rest, Brasa.givenUp).takeIf { rest > 0 })
    val percents = Texts.percents(named.map { it.second })
    return named.mapIndexed { index, (name, seconds, color) -> Part(name, seconds, percents[index], color) }
        .sortedByDescending { it.seconds }
}

@Composable
private fun Pie(parts: List<Part>, modifier: Modifier) = Canvas(modifier) {
    val used = parts.filter { it.seconds > 0 }
    val total = used.sumOf { it.seconds }.toFloat()
    // Even a minute in a whole day must be seen; the exact number is beside the pie.
    val sweeps = used.map { maxOf(it.seconds / total * 360f, THINNEST) }.toMutableList()
    val widest = sweeps.indices.maxBy { sweeps[it] }
    sweeps[widest] -= sweeps.sum() - 360f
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

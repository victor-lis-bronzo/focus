package dev.focus.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.ceil

@Composable
fun Label(text: String, style: TextStyle, modifier: Modifier = Modifier, color: Color = LocalInk.current) =
    BasicText(text, modifier, style.copy(color = if (style.color == Color.Unspecified) color else style.color))

@Composable
fun Heading(text: String, style: TextStyle, modifier: Modifier = Modifier, color: Color = LocalInk.current) =
    Label(text, style, modifier.semantics { heading() }, color)

/**
 * Gives one line of text the height it would have in the browser. Compose does not go below the natural height
 * of the letters; the approved design does.
 */
fun Modifier.lineOf(height: Dp) = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
    val line = height.roundToPx()
    layout(placeable.width, line) { placeable.place(0, (line - placeable.height) / 2) }
}

/**
 * One line of very large text. It shrinks to the space it has, so three digits or a small window still fit.
 * [size] is in dp because the system font setting must not push it off the screen.
 */
@Composable
fun GiantText(
    text: String,
    size: Dp,
    lineHeight: Float,
    width: Int,
    spacing: Dp,
    color: Color,
    modifier: Modifier = Modifier,
    weight: Int = 900,
    /** Room the letters may take beyond the column, as in the approved design. */
    overhang: Dp = 0.dp,
) = BoxWithConstraints(modifier.fillMaxWidth()) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val limit = with(density) { (maxWidth + overhang).toPx() }
    fun style(scale: Float) = with(density) {
        archivo((size * scale).toSp(), weight, lineHeight, width, (spacing * scale).toSp(), color)
    }
    val scale = remember(text, size, limit, density) {
        val wide = measurer.measure(AnnotatedString(text), style(1f), softWrap = false, maxLines = 1).size.width
        if (wide <= limit) 1f else limit / wide
    }
    BasicText(text, Modifier.lineOf(size * scale * lineHeight).wrapContentWidth(Alignment.Start, unbounded = true), style(scale), softWrap = false, maxLines = 1)
}

@Composable
fun MainButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, small: Boolean = false) = Box(
    modifier
        .fillMaxWidth()
        .heightIn(min = 88.dp)
        .clip(RoundedCornerShape(buttonShape))
        .background(Brasa.accent)
        .clickable(role = Role.Button, onClick = onClick)
        .padding(horizontal = 16.dp),
    contentAlignment = Alignment.Center,
) {
    Label(text, archivo(if (small) 26.sp else 32.sp, 900, 1.2f).copy(textAlign = TextAlign.Center), color = Brasa.ground)
}

/** The main action of a page with much to read. */
@Composable
fun PageButton(text: String, onClick: () -> Unit) = Box(
    Modifier.fillMaxWidth().heightIn(min = 64.dp).clip(RoundedCornerShape(buttonShape)).background(Brasa.accent)
        .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp),
    contentAlignment = Alignment.Center,
) {
    Label(text, archivo(20.sp, 900, 1.2f).copy(textAlign = TextAlign.Center), color = Brasa.ground)
}

@Composable
fun QuietButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) = Box(
    modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onClick),
    contentAlignment = Alignment.Center,
) {
    Label(text, archivo(16.sp, 500, 1.2f).copy(textDecoration = TextDecoration.Underline, textAlign = TextAlign.Center))
}

@Composable
fun FocusCard(
    modifier: Modifier = Modifier,
    gap: Dp = 12.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) = Column(
    modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(cardShape))
        .background(Brasa.surface)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .padding(cardPadding),
    verticalArrangement = Arrangement.spacedBy(gap),
    content = content,
)

/** A name, its value and a line below. */
@Composable
fun ValueRow(name: String, value: String, onClick: (() -> Unit)? = null, valueColor: Color = LocalInk.current) = Row(
    Modifier
        .fillMaxWidth()
        .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
        .heightIn(min = 46.dp)
        .drawBehind {
            val y = size.height - 0.5.dp.toPx()
            drawLine(Brasa.line, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
        }
        // Room for a value of two lines; one line is centred in the height above.
        .padding(top = 8.dp, bottom = 9.dp),
    horizontalArrangement = Arrangement.spacedBy(16.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    Label(name, Type.row, Modifier.weight(1f))
    // A long value goes to a second line before it breaks the name in pieces.
    val part = Modifier.layout { measurable, constraints ->
        val placeable = measurable.measure(constraints.copy(maxWidth = (constraints.maxWidth * 0.62f).toInt()))
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }
    Label(value, Type.rowValue.copy(textAlign = TextAlign.End), part, valueColor)
}

enum class Tab(val label: String) { TODAY("Hoje"), RULES("Regras") }

@Composable
fun BottomTabs(selected: Tab, onSelect: (Tab) -> Unit, modifier: Modifier = Modifier) =
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Tab.entries.forEach { tab -> Choice(tab.label, tab == selected, Modifier.weight(1f)) { onSelect(tab) } }
    }

@Composable
fun Choice(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) = Box(
    modifier
        .heightIn(min = 56.dp)
        .clip(RoundedCornerShape(buttonShape))
        .background(if (selected) Brasa.surface else Color.Transparent)
        .selectable(selected, role = Role.Tab, onClick = onClick),
    contentAlignment = Alignment.Center,
) { Label(label, archivo(17.sp, 700, 1.2f)) }

/**
 * One token per ten minutes: red is spent, grey is free, outlined is reserved for the evening. A day that is
 * not a multiple of ten ends in a narrower token.
 */
@Composable
fun TokenRow(limitMinutes: Int, spentMinutes: Float, reservedMinutes: Float, modifier: Modifier = Modifier) {
    val description = Texts.tokens(limitMinutes, spentMinutes, reservedMinutes)
    Canvas(modifier.fillMaxWidth().height(32.dp).semantics { contentDescription = description }) {
        if (limitMinutes <= 0) return@Canvas
        val count = ceil(limitMinutes / 10f).toInt()
        val gap = 5.dp.toPx()
        val perMinute = (size.width - gap * (count - 1)) / limitMinutes
        val reserveFrom = (limitMinutes - reservedMinutes).coerceAtLeast(spentMinutes)
        val radius = CornerRadius(6.dp.toPx())
        val stroke = 2.dp.toPx()
        repeat(count) { index ->
            val from = index * 10f
            val to = minOf(from + 10f, limitMinutes.toFloat())
            val left = from * perMinute + index * gap
            fun x(minute: Float) = left + (minute.coerceIn(from, to) - from) * perMinute
            val shape = Path().apply { addRoundRect(RoundRect(left, 0f, x(to), size.height, radius)) }
            clipPath(shape) {
                drawRect(Brasa.accent, Offset(left, 0f), Size(x(spentMinutes) - left, size.height))
                drawRect(Brasa.line, Offset(x(spentMinutes), 0f), Size(x(reserveFrom) - x(spentMinutes), size.height))
            }
            if (reserveFrom < to) {
                val start = x(reserveFrom)
                clipRect(start, 0f, x(to), size.height) {
                    drawRoundRect(
                        Brasa.muted,
                        Offset(start + stroke / 2, stroke / 2),
                        Size(x(to) - start - stroke, size.height - stroke),
                        CornerRadius(radius.x - stroke / 2),
                        Stroke(stroke),
                    )
                }
            }
        }
    }
}

@Composable
private fun Sample(content: @Composable ColumnScope.() -> Unit) = BrasaTheme {
    Column(Modifier.background(Brasa.ground).padding(16.dp), Arrangement.spacedBy(12.dp), content = content)
}

@Preview @Composable private fun ButtonsPreview() = Sample {
    MainButton("Sair", {})
    MainButton("Cancelar o pedido", {}, small = true)
    QuietButton("Entrar mesmo assim", {})
}

@Preview @Composable private fun GiantPreview() = Sample {
    GiantText("15ª", 248.dp, 0.84f, 85, (-14).dp, Brasa.accent)
    GiantText("128ª", 248.dp, 0.84f, 85, (-14).dp, Brasa.accent)
}

@Preview @Composable private fun CardPreview() = Sample { FocusCard { Label("YouTube", Type.section) } }

@Preview @Composable private fun RowsPreview() = Sample { ValueRow("YouTube por dia", "90 min") }

@Preview @Composable private fun TabsPreview() = Sample { BottomTabs(Tab.TODAY, {}) }

@Preview @Composable private fun TokensPreview() = Sample {
    TokenRow(90, 38f, 30f)
    TokenRow(75, 42f, 25f)
    TokenRow(45, 0f, 15f)
    TokenRow(30, 30f, 0f)
    Spacer(Modifier.height(1.dp))
}

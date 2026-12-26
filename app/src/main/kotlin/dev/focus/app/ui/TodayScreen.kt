package dev.focus.app.ui

import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class TodayUi(
    val total: String,
    val comparison: String,
    val limitMinutes: Int,
    val spentMinutes: Float,
    val reservedMinutes: Float,
    val youtubeSpent: String,
    val nextBlock: String,
    /** Null after 18:00, when nothing is reserved any more. */
    val reserved: String?,
    val friendsLeft: String,
    val gaveUp: Int,
    val attempts: Int,
    val week: List<Bar>,
    /** Something that needs the user, such as a missing permission. */
    val warning: String? = null,
    val apps: List<AppUse> = emptyList(),
) {
    /** [part] of the limit already used, from 0 to 1. */
    data class AppUse(val name: String, val use: String, val part: Float)

    data class Bar(val label: String, val left: Int, val entered: Int, val incomplete: Boolean = false)
}

/** Scrolling content with the tabs fixed below. */
@Composable
internal fun TabbedPage(
    tab: Tab,
    onTab: (Tab) -> Unit,
    side: Dp,
    top: Dp,
    gap: Dp,
    tabsPadding: PaddingValues,
    lineAboveTabs: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    Column(Modifier.fillMaxSize().background(Brasa.ground), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(
            // The status bar stays outside the scroll, so nothing passes behind the clock.
            Modifier.weight(1f).padding(top = insets.calculateTopPadding()).verticalScroll(rememberScrollState())
                .widthIn(max = 640.dp).fillMaxWidth()
                .padding(start = side, end = side, top = maxOf(top - insets.calculateTopPadding(), 8.dp), bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(gap),
            content = content,
        )
        Box(
            Modifier.fillMaxWidth()
                .drawBehind { if (lineAboveTabs) drawLine(Brasa.line, Offset(0f, 0.5.dp.toPx()), Offset(size.width, 0.5.dp.toPx()), 1.dp.toPx()) }
                .padding(tabsPadding)
                .padding(bottom = (insets.calculateBottomPadding() - 8.dp).coerceAtLeast(0.dp)),
            contentAlignment = Alignment.Center,
        ) { BottomTabs(tab, onTab, Modifier.widthIn(max = 640.dp)) }
    }
}

@Composable
fun TodayScreen(ui: TodayUi, onTab: (Tab) -> Unit, onWarning: () -> Unit = {}, onHistory: () -> Unit = {}) = TabbedPage(
    tab = Tab.TODAY,
    onTab = onTab,
    side = 16.dp,
    top = 32.dp,
    gap = 12.dp,
    tabsPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 16.dp),
    lineAboveTabs = false,
) {
    Column(Modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp)) {
        Box(Modifier.clearAndSetSemantics { contentDescription = "${ui.total} hoje"; heading() }) {
            GiantText("${ui.total} hoje", 72.dp, 0.95f, 88, (-3).dp, Brasa.ink)
        }
        Label(ui.comparison, Type.text, Modifier.padding(top = 8.dp), color = Brasa.muted)
    }
    ui.warning?.let {
        FocusCard(onClick = onWarning) { Label(it, Type.text, color = Brasa.accentText) }
    }
    YouTubeCard(ui)
    if (ui.apps.isNotEmpty()) ChosenAppsCard(ui.apps)
    BoxWithConstraints {
        val inside = (maxWidth - 12.dp) / 2 - cardPadding * 2
        val size = numberSize(listOf(ui.friendsLeft, "${ui.gaveUp}"), inside)
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), Arrangement.spacedBy(12.dp)) {
            NumberCard(ui.friendsLeft, size, "restam para stories e Reels de amigos", Modifier.weight(1f))
            NumberCard("${ui.gaveUp}", size, Texts.gaveUpOf(ui.gaveUp, ui.attempts), Modifier.weight(1f))
        }
    }
    AttemptsCard(ui.week, onHistory)
}

@Composable
private fun YouTubeCard(ui: TodayUi) = FocusCard(gap = 14.dp) {
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
        Heading("YouTube", Type.section, Modifier.alignByBaseline().weight(1f))
        Label(ui.youtubeSpent, archivo(17.sp, 700, 1.09f), Modifier.alignByBaseline())
    }
    TokenRow(ui.limitMinutes, ui.spentMinutes, ui.reservedMinutes)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Fact("Próximo bloco", ui.nextBlock)
        ui.reserved?.let { Fact("Guardado para depois das 18h", it) }
    }
}

@Composable
private fun ChosenAppsCard(apps: List<TodayUi.AppUse>) = FocusCard(gap = 16.dp) {
    Heading("Seus apps", Type.section)
    apps.forEach { app ->
        Column(Modifier.semantics(mergeDescendants = true) { }, Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
                Label(app.name, Type.row, Modifier.alignByBaseline().weight(1f))
                Label(app.use, archivo(17.sp, 700, 1.3f), Modifier.alignByBaseline())
            }
            Box(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(4.dp)).background(Brasa.line)) {
                if (app.part > 0f) Box(Modifier.fillMaxWidth(app.part).height(12.dp).background(Brasa.accent))
            }
        }
    }
}

@Composable
private fun Fact(name: String, value: String) = Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
    Label(name, archivo(16.sp, 400, 1.35f), Modifier.weight(1f), color = Brasa.muted)
    Label(value, archivo(16.sp, 700, 1.35f))
}

@Composable
private fun numberStyle(size: Dp) = archivo(size.fixedSp(), 900, 1f, spacing = (-1).sp)

/** The largest size, up to the approved one, in which every number fits in one line of its card. */
@Composable
private fun numberSize(numbers: List<String>, width: Dp): Dp {
    val measurer = rememberTextMeasurer()
    val style = numberStyle(40.dp)
    val widest = numbers.maxOf { measurer.measure(it, style, softWrap = false, maxLines = 1).size.width }
    val space = with(LocalDensity.current) { width.toPx() }
    // A little less than the exact size, because letters do not shrink in a perfectly even way.
    return if (widest <= space) 40.dp else 40.dp * (space / widest * 0.98f)
}

@Composable
private fun NumberCard(number: String, size: Dp, caption: String, modifier: Modifier) =
    FocusCard(modifier.fillMaxHeight().semantics(mergeDescendants = true) { }, gap = 6.dp) {
        Label(number, numberStyle(size), Modifier.lineOf(40.dp))
        Label(caption, archivo(15.sp, 500, 1.35f), color = Brasa.muted)
    }

@Composable
fun AttemptsCard(bars: List<TodayUi.Bar>, onClick: (() -> Unit)? = null) = FocusCard(onClick = onClick) {
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
        Heading("Tentativas", Type.section, Modifier.alignByBaseline().weight(1f))
        Row(Modifier.alignByBaseline(), Arrangement.spacedBy(14.dp)) {
            Legend(Brasa.givenUp, "Desistiu")
            Legend(Brasa.accent, "Entrou")
        }
    }
    val most = maxOf(bars.maxOfOrNull { it.left + it.entered } ?: 0, 10)
    val perAttempt = 106.6.dp / most
    // Seven names share the width, so with a very large system font they stop growing before breaking in two lines.
    val labelSize = with(LocalDensity.current) { minOf(14.sp.toDp(), 16.dp) }.fixedSp()
    val small = archivo(labelSize, 400, 1.25f).copy(textAlign = TextAlign.Center)
    Row(
        Modifier.fillMaxWidth().heightIn(min = if (bars.all { it.left + it.entered == 0 }) 0.dp else 156.dp).clearAndSetSemantics { contentDescription = Texts.chart(bars) },
        Arrangement.spacedBy(if (bars.size > 7) 2.dp else 8.dp),
        Alignment.Bottom,
    ) {
        bars.forEach { bar ->
            Column(Modifier.weight(1f), Arrangement.spacedBy(3.dp, Alignment.Bottom)) {
                Label(if (bar.incomplete) "${bar.left + bar.entered}*" else "${bar.left + bar.entered}", small.copy(fontWeight = androidx.compose.ui.text.font.FontWeight(700)), Modifier.fillMaxWidth())
                Segment(perAttempt * bar.left, Brasa.givenUp)
                Segment(perAttempt * bar.entered, Brasa.accent)
                BasicText(bar.label, Modifier.fillMaxWidth(), small.copy(color = LocalInk.current), softWrap = false, maxLines = 1)
            }
        }
    }
    if (bars.any { it.incomplete }) Label("* Dia incompleto: o Focus ficou desligado.", Type.note, color = Brasa.muted)
}


@Composable
private fun Segment(height: Dp, color: Color) {
    if (height > 0.dp) Box(Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(4.dp)).background(color))
}

@Composable
private fun Legend(color: Color, name: String) = Row(verticalAlignment = Alignment.CenterVertically) {
    Box(Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(color))
    Label(name, archivo(14.sp, 400, 1.09f), Modifier.padding(start = 6.dp))
}

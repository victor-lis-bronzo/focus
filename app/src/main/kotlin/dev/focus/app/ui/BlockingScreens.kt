package dev.focus.app.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val sides = 28.dp

private enum class Eye { OPEN, CLOSED }

/**
 * Frame of the full-screen interruptions: a line at the top, the message in the middle, the way out fixed at the
 * bottom. When the window is small or the font is large, only the message scrolls. With the [eye], the message
 * stays right below the line at the top, or beside the eye when the phone lies on its side.
 */
@Composable
private fun Interruption(
    heading: String,
    level: Float = 0f,
    eye: Eye? = null,
    bottom: @Composable ColumnScope.() -> Unit,
    message: @Composable ColumnScope.(scale: Float) -> Unit,
) = CompositionLocalProvider(LocalInk provides Brasa.white) {
    BoxWithConstraints(Modifier.fillMaxSize().background(Brasa.ground)) {
        val scale = (maxHeight / 844.dp).coerceIn(0.35f, 1f)
        val beside = eye != null && maxHeight < 480.dp
        if (level > 0f) {
            Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().fillMaxHeight(level).background(Brasa.surface))
        }
        val insets = WindowInsets.safeDrawing.asPaddingValues()
        val top = maxOf(64.dp * scale, insets.calculateTopPadding() + 16.dp)
        val end = maxOf((if (eye == null) 36.dp else 40.dp) * scale, insets.calculateBottomPadding() + 12.dp)
        Column(
            Modifier.align(Alignment.TopCenter).widthIn(max = 560.dp).fillMaxSize()
                .padding(start = sides, end = sides, top = top, bottom = end),
        ) {
            BoxWithConstraints(Modifier.weight(1f)) {
                Column(
                    Modifier.verticalScroll(rememberScrollState()).fillMaxWidth().heightIn(min = maxHeight),
                    verticalArrangement = if (eye == null) Arrangement.SpaceBetween else Arrangement.Top,
                ) {
                    Label(heading, if (eye == null) Type.heading else archivo(20.sp, 600, 1.09f))
                    if (eye != null && beside) {
                        Row(Modifier.padding(top = 16.dp), Arrangement.spacedBy(28.dp)) {
                            BoredEye(200.dp * scale, Modifier.padding(top = 8.dp), eye == Eye.OPEN)
                            Column(Modifier.weight(1f), content = { message(scale) })
                        }
                        return@Column
                    }
                    if (eye != null) {
                        BoredEye(200.dp * scale, Modifier.padding(top = 56.dp * scale, bottom = 44.dp * scale), eye == Eye.OPEN)
                    }
                    Column(content = { message(scale) })
                    if (eye == null) Box(Modifier)
                }
            }
            bottom()
        }
    }
}

@Composable
fun AttemptScreen(
    appName: String,
    number: Int,
    detail: String,
    secondsLeft: Int,
    waitSeconds: Int,
    onLeave: () -> Unit,
    onEnter: () -> Unit,
) {
    // Compose applies the change at once when the phone has animations turned off.
    val level by animateFloatAsState(
        targetValue = if (waitSeconds == 0) 0f else secondsLeft.toFloat() / waitSeconds,
        animationSpec = tween(1_000, easing = LinearEasing),
        label = "level",
    )
    Interruption(
        heading = "Você está tentando abrir $appName",
        level = level,
        eye = Eye.OPEN,
        bottom = {
            Column(
                Modifier.heightIn(min = if (secondsLeft > 0) 156.dp else 0.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Bottom),
            ) {
                if (secondsLeft > 0) {
                    Row(
                        Modifier.fillMaxWidth().semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Label(
                            "Espere. Não dá para fechar esta tela.",
                            Type.heading,
                            Modifier.alignByBaseline().widthIn(max = 200.dp).weight(1f, fill = false)
                                .semantics { contentDescription = "Espere $waitSeconds segundos. Não dá para fechar esta tela." },
                        )
                        // Changes every second; reading it aloud would drown everything else.
                        Label(
                            "${secondsLeft}s",
                            archivo(72.dp.fixedSp(), 900, 1f, tabular = true),
                            Modifier.alignByBaseline().padding(start = 16.dp).clearAndSetSemantics { },
                        )
                    }
                } else {
                    MainButton("Sair", onLeave)
                    QuietButton("Entrar mesmo assim", onEnter)
                }
            }
        },
    ) { scale ->
        Column(Modifier.clearAndSetSemantics { contentDescription = "${number}ª vez hoje"; heading() }) {
            GiantText("${number}ª", 104.dp * scale, 0.95f, 88, (-2).dp * scale, Brasa.accent)
            GiantText("vez hoje", 52.dp * scale, 0.95f, 88, (-1).dp * scale, LocalInk.current)
        }
        Label(detail, Type.body, Modifier.padding(top = 24.dp * scale, bottom = 16.dp * scale))
    }
}

@Composable
fun BlockedScreen(heading: String, title: String, detail: String, onLeave: () -> Unit) = Interruption(
    heading = heading,
    bottom = { MainButton("Sair", onLeave) },
) { scale ->
    Heading(title, archivo((84.dp * scale).fixedSp(), 900, 0.92f, 85, (-3).sp * scale))
    // The last line keeps its natural height, 8 dp more than in the browser.
    Label(detail, Type.body, Modifier.padding(top = 12.dp * scale, bottom = 8.dp * scale))
}

@Composable
fun SleepScreen(heading: String, opensAt: String, onLeave: () -> Unit) = Interruption(
    heading = heading,
    eye = Eye.CLOSED,
    bottom = { MainButton("Sair", onLeave) },
) { scale ->
    Column(Modifier.clearAndSetSemantics { contentDescription = "Só depois das $opensAt"; heading() }) {
        GiantText("Só depois", 72.dp * scale, 0.95f, 88, (-1.44).dp * scale, LocalInk.current)
        GiantText("das $opensAt", 72.dp * scale, 0.95f, 88, (-1.44).dp * scale, LocalInk.current)
    }
    Label("Nem o logo está acordado.", Type.body, Modifier.padding(top = 24.dp * scale))
    Divided(20.dp * scale) {
        Label(
            "Continuam funcionando: alarme, ligações, WhatsApp, mapas, música e banco. " +
                "Se você acordar mais tarde, conta uma hora a partir do primeiro desbloqueio.",
            archivo(16.sp, 400, 1.5f), Modifier.padding(bottom = 16.dp * scale), color = Brasa.muted,
        )
    }
}

@Composable
private fun Divided(gap: Dp, content: @Composable () -> Unit) = Box(
    Modifier.padding(top = gap).fillMaxWidth()
        .drawBehind { drawLine(Brasa.line, Offset(0f, 0.5.dp.toPx()), Offset(size.width, 0.5.dp.toPx()), 1.dp.toPx()) }
        .padding(top = gap + 1.dp),
) { content() }

/** The pending loosening request. Same frame, but it belongs to the app and can be left with back. */
@Composable
fun RequestScreen(
    summary: String,
    day: String,
    time: String,
    ready: Boolean,
    unchanged: String,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    onBack: () -> Unit,
) = Interruption(
    heading = summary,
    bottom = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MainButton("Cancelar o pedido", onCancel, small = true)
            if (ready) QuietButton("Confirmar a mudança", onConfirm) else QuietButton("Continuar esperando", onBack)
        }
    },
) { scale ->
    CompositionLocalProvider(LocalInk provides Brasa.ink) {
        Column(Modifier.clearAndSetSemantics { contentDescription = "$day $time"; heading() }) {
            Label(day, archivo((52.dp * scale).fixedSp(), 900, 1f, spacing = (-1).sp), Modifier.lineOf(52.dp * scale))
            GiantText(time, 148.dp * scale, 0.95f, 80, (-7).dp * scale, Brasa.accent, Modifier.offset(x = (-4).dp))
        }
        Label(
            if (ready) {
                "O prazo passou. Se ainda quiser, confirme. Se você não confirmar, $unchanged"
            } else {
                "Nessa hora o Focus pergunta de novo. Se você não confirmar, $unchanged"
            },
            Type.body, Modifier.padding(top = 20.dp * scale),
        )
    }
}

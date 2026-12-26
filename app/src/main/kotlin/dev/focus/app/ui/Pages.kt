package dev.focus.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.focus.app.capture.CaptureMode
import dev.focus.app.capture.CaptureTarget
import dev.focus.core.AppLimit
import dev.focus.core.AttemptCount
import dev.focus.core.Baseline
import dev.focus.core.DayStats
import dev.focus.core.ChosenApp
import dev.focus.core.Rule
import java.time.LocalDate

/** Pages reached from Rules. */
@Composable
internal fun Page(title: String, onBack: () -> Unit, bottom: @Composable ColumnScope.() -> Unit = {}, scroll: ScrollState = rememberScrollState(), content: @Composable ColumnScope.() -> Unit) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    Column(Modifier.fillMaxSize().background(Brasa.ground), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(
            Modifier.weight(1f).padding(top = insets.calculateTopPadding()).verticalScroll(scroll)
                .widthIn(max = 640.dp).fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = maxOf(36.dp - insets.calculateTopPadding(), 8.dp), bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Heading(title, archivo(40.sp, 900, 1f, 88, (-1.5).sp))
            content()
        }
        Column(
            Modifier.widthIn(max = 640.dp).padding(start = 20.dp, end = 20.dp, bottom = maxOf(insets.calculateBottomPadding() + 8.dp, 16.dp)),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            bottom()
            QuietButton("Voltar", onBack)
        }
    }
}

data class RuleEditorUi(val rules: List<Item>, val title: String = "Mudar regra") {
    data class Item(val key: Rule, val current: Int)
}

@Composable
fun RuleEditorScreen(ui: RuleEditorUi, onChange: (Rule, Int) -> Unit, onBack: () -> Unit) {
    var chosen by remember { mutableStateOf<Pair<Rule, Int>?>(null) }
    Page(
        title = ui.title,
        onBack = onBack,
        bottom = {
            chosen?.let { (key, value) ->
                val current = ui.rules.first { it.key == key }.current
                val looser = key.isLooser(value, than = current)
                Label(
                    if (looser) "Afrouxar leva 24h e precisa de uma segunda confirmação." else "Apertar vale na hora. Para voltar atrás, são 24h.",
                    Type.note, Modifier.padding(top = 12.dp),
                )
                PageButton(if (looser) "Pedir a mudança" else "Apertar agora") { onChange(key, value) }
            }
        },
    ) {
        ui.rules.forEach { item ->
            Column {
                Heading(Texts.editorHeading(item.key), Type.section)
                Label("Agora: ${Texts.value(item.key, item.current)}", Type.text, Modifier.padding(vertical = 4.dp), color = Brasa.muted)
                item.key.choices.filter { it != item.current && it != AppLimit.NONE }.forEach { value ->
                    ChangeRow(item, value, chosen == item.key to value) { chosen = item.key to value }
                }
            }
        }
        ui.rules.filter { it.key is AppLimit }.forEach { item ->
            Column {
                Heading("Lista", Type.section)
                ChangeRow(item, AppLimit.NONE, chosen == item.key to AppLimit.NONE) { chosen = item.key to AppLimit.NONE }
            }
        }
    }
}

@Composable
private fun ChangeRow(item: RuleEditorUi.Item, value: Int, selected: Boolean, onClick: () -> Unit) = ValueRow(
    Texts.option(item.key, value),
    when {
        selected -> "escolhido"
        item.key.isLooser(value, than = item.current) -> "24h"
        else -> "na hora"
    },
    onClick = onClick,
    valueColor = if (selected) Brasa.accentText else Brasa.muted,
)

data class SettingsUi(
    val serviceOn: Boolean,
    val serviceRunning: Boolean,
    val batteryFree: Boolean,
    val unknown: List<String>,
    val captureAvailable: Boolean,
    val version: String,
) {
    val ready get() = serviceOn && serviceRunning && batteryFree
}

@Composable
fun SettingsScreen(
    ui: SettingsUi,
    onAccessibility: () -> Unit,
    onAppInfo: () -> Unit,
    onBattery: () -> Unit,
    onHistory: () -> Unit,
    onBackup: () -> Unit,
    onCapture: () -> Unit,
    onBack: () -> Unit,
) = Page(
    "Ajustes", onBack,
    bottom = { Label(ui.version, Type.note.copy(textAlign = TextAlign.Center), Modifier.fillMaxWidth().padding(top = 8.dp), color = Brasa.muted) },
) {
    Column {
        Heading("Permissões", Type.section)
        ValueRow(
            "Acessibilidade",
            when {
                !ui.serviceOn -> "falta ligar"
                !ui.serviceRunning -> "parou"
                else -> "ligada"
            },
            onAccessibility,
            if (ui.serviceOn && ui.serviceRunning) Brasa.ink else Brasa.accentText,
        )
        ValueRow("Bateria sem restrição", if (ui.batteryFree) "ligada" else "falta ligar", onBattery, if (ui.batteryFree) Brasa.ink else Brasa.accentText)
        Label(
            when {
                !ui.serviceOn -> "Toque em Acessibilidade, abra Apps instalados, escolha Focus e ligue. Sem isso, nada é bloqueado."
                !ui.serviceRunning -> "O Android parou o Focus. Desligue e ligue de novo em Acessibilidade, e confira a bateria."
                !ui.batteryFree -> "Toque em Bateria, procure o Focus e escolha não otimizar. No Samsung, tire o Focus também dos apps em suspensão."
                else -> "Tudo ligado. Para desligar o Focus, use a mesma tela de Acessibilidade."
            },
            Type.note, Modifier.padding(top = 12.dp), color = Brasa.muted,
        )
    }
    if (!ui.serviceOn) {
        FocusCard(gap = 6.dp) {
            Label("O acesso foi negado?", Type.section, color = Brasa.accentText)
            Label(
                "O Android trava apps instalados por arquivo. Depois de ver o aviso de acesso negado, abra as informações do app, " +
                    "toque nos três pontos no alto e escolha Permitir configurações restritas. Então ligue a Acessibilidade.",
                Type.note,
            )
            QuietButton("Abrir informações do app", onAppInfo)
        }
    }
    if (ui.unknown.isNotEmpty()) {
        FocusCard(gap = 6.dp) {
            Label("Telas não reconhecidas", Type.section, color = Brasa.accentText)
            ui.unknown.forEach { Label(it, Type.text) }
            Label("O acesso foi liberado nelas. O Focus precisa ser atualizado.", Type.note, color = Brasa.muted)
        }
    }
    Column {
        Heading("Dados", Type.section)
        ValueRow("Histórico", "abrir", onHistory, Brasa.muted)
        ValueRow("Backup", "abrir", onBackup, Brasa.muted)
        if (ui.captureAvailable) ValueRow("Modo de captura", "abrir", onCapture, Brasa.muted)
    }
}

@Composable
fun BackupScreen(message: String?, onExport: () -> Unit, onRestore: () -> Unit, onBack: () -> Unit) = Page("Backup", onBack) {
    Label("O arquivo guarda suas regras, pedidos, tentativas e tempo de uso. São dados pessoais: escolha bem onde salvar.", Type.text)
    Column {
        ValueRow("Salvar em um arquivo", "salvar", onExport, Brasa.muted)
        ValueRow("Trazer de um arquivo", "abrir", onRestore, Brasa.muted)
    }
    Label("Trazer um backup nunca afrouxa uma regra, não apaga o tempo de hoje e recomeça a espera de 24h dos pedidos.", Type.note, color = Brasa.muted)
    message?.let { FocusCard { Label(it, Type.text) } }
}

@Composable
fun CaptureScreen(
    enabled: Boolean,
    saved: Set<CaptureTarget>,
    onEnabled: (Boolean) -> Unit,
    onCapture: (CaptureTarget) -> Unit,
    onBack: () -> Unit,
) = Page("Captura", onBack) {
    Label(
        "Salva só a estrutura da tela, sem textos, descrições nem imagens. Serve para o Focus aprender a reconhecer cada tela.",
        Type.text,
    )
    ValueRow("Modo de captura", if (enabled) "ligado" else "desligado", { onEnabled(!enabled) }, if (enabled) Brasa.accentText else Brasa.muted)
    if (enabled) {
        Label(
            "Toque em um nome, abra a tela no app e espere. O Focus captura em ${CaptureMode.COUNTDOWN_SECONDS} segundos e não bloqueia nada nesse tempo.",
            Type.note, color = Brasa.muted,
        )
        Column {
            CaptureTarget.entries.forEach { target ->
                ValueRow(target.label, if (target in saved) "salva" else "capturar", { onCapture(target) }, if (target in saved) Brasa.ink else Brasa.muted)
            }
        }
    }
}

enum class Period(val label: String, val days: Int) { TODAY("Hoje", 1), WEEK("7 dias", 7), MONTH("30 dias", 30) }

@Composable
fun HistoryScreen(days: List<DayStats>, incomplete: Set<LocalDate>, onBack: () -> Unit) {
    var period by rememberSaveable { mutableStateOf(Period.WEEK) }
    var opened by rememberSaveable { mutableStateOf<Long?>(null) }
    // Kept here, so that coming back from a day finds the same place.
    val scroll = rememberScrollState()
    val shown = days.takeLast(period.days)
    days.firstOrNull { it.day.toEpochDay() == opened }?.let { day ->
        BackHandler { opened = null }
        return DayScreen(day, day.day in incomplete) { opened = null }
    }
    Page("Histórico", onBack, scroll = scroll) {
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
            Period.entries.forEach { Choice(it.label, it == period, Modifier.weight(1f)) { period = it } }
        }
        // Days before Focus have no record and would lower the average.
        val used = shown.dropWhile { it.totalSeconds == 0L && it.attempts.total == 0 && it.blocked == 0 }
        if (used.isEmpty()) {
            FocusCard { Label("Ainda não há registros. Eles aparecem quando você abrir um app com regra.", Type.text) }
            return@Page
        }
        val count = used.size
        val chosen = used.flatMap { it.chosen }.groupBy { it.app }.entries.sortedByDescending { (_, days) -> days.sumOf { it.seconds } }.map { it.key }
        Column {
            Heading(if (count == 1) "Tempo" else "Tempo, média de $count dias", Type.section)
            TimeRow("Instagram", used.sumOf { it.instagramSeconds } / count, Baseline.instagram.seconds)
            TimeRow("YouTube", used.sumOf { it.youtubeSeconds } / count, Baseline.youtube.seconds)
            chosen.forEach { app -> ValueRow(app.label, Texts.duration(used.sumOf { it.of(app)?.seconds ?: 0 } / count)) }
            // With other apps in it, the total has nothing to be compared with.
            if (chosen.isEmpty()) TimeRow("Total", used.sumOf { it.totalSeconds } / count, Baseline.total.seconds)
            else ValueRow("Total", Texts.duration(used.sumOf { it.totalSeconds } / count))
        }
        Column {
            Heading("Tentativas no período", Type.section)
            AttemptsRow("Instagram", used.map { it.instagram }.reduce { a, b -> a + b })
            AttemptsRow("YouTube", used.map { it.youtube }.reduce { a, b -> a + b })
            chosen.forEach { app -> AttemptsRow(app.label, used.mapNotNull { it.of(app)?.attempts }.reduce { a, b -> a + b }) }
            ValueRow("Sem entrada", "${used.sumOf { it.blocked }}")
        }
        if (period == Period.TODAY) {
            AppsCard(used.last())
        } else {
            AttemptsCard(if (period == Period.WEEK) Presenters.bars(shown, incomplete) else weeks(shown, incomplete))
            Column {
                Heading("Tempo por dia", Type.section)
                used.asReversed().forEach { day ->
                    val mark = if (day.day in incomplete) " (incompleto)" else ""
                    ValueRow("${Texts.day(day.day)}$mark", "${Texts.duration(day.totalSeconds)}  ›", { opened = day.day.toEpochDay() })
                }
            }
        }
    }
}

@Composable
fun DayScreen(day: DayStats, incomplete: Boolean, onBack: () -> Unit) = Page(Texts.day(day.day), onBack) {
    Column {
        ValueRow("Total", Texts.duration(day.totalSeconds))
        if (incomplete) Label("Dia incompleto: o Focus ficou desligado.", Type.note, Modifier.padding(top = 8.dp), color = Brasa.muted)
    }
    AppsCard(day)
    Column {
        Heading("Tentativas", Type.section)
        val own = listOf(Triple("Instagram", day.instagramSeconds, day.instagram), Triple("YouTube", day.youtubeSeconds, day.youtube))
        // In the same order as the times above.
        (own + day.chosen.map { Triple(it.app.label, it.seconds, it.attempts) }).sortedByDescending { it.second }
            .forEach { (name, _, attempts) -> AttemptsRow(name, attempts) }
        ValueRow("Sem entrada", "${day.blocked}")
    }
}

private fun DayStats.of(app: ChosenApp) = chosen.firstOrNull { it.app == app }

/** Thirty columns do not fit on a phone, so the month is drawn by week, named by its first day. */
private fun weeks(days: List<DayStats>, incomplete: Set<LocalDate>) =
    days.asReversed().chunked(7).asReversed().map { week ->
        val first = week.last().day
        TodayUi.Bar(
            label = "${first.dayOfMonth}/${first.monthValue}",
            left = week.sumOf { it.attempts.left },
            entered = week.sumOf { it.attempts.entered },
            incomplete = week.any { it.day in incomplete },
        )
    }

/** Each count has its own line, so large numbers never break in the middle. */
@Composable
private fun AttemptsRow(name: String, count: AttemptCount) = ValueRow(name, Texts.attempts(count).replace(", ", "\n"))

@Composable
private fun TimeRow(name: String, seconds: Long, before: Long) =
    ValueRow(name, "${Texts.duration(seconds)} (antes, ${Texts.duration(before)})")

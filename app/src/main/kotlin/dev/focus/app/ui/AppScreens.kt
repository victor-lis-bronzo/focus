package dev.focus.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.focus.core.AppLimit
import dev.focus.core.ChosenApp
import dev.focus.core.RuleKey
import java.text.Normalizer

data class AppChoice(val app: ChosenApp, val detail: String?, val status: Status) {
    sealed interface Status {
        data object Free : Status
        data class Limited(val limit: String) : Status
        data class Blocked(val rule: RuleKey) : Status

        /** Instagram and YouTube. */
        data object OwnRules : Status
    }
}

@Composable
fun ChooseAppScreen(
    /** Null while the names are being read. */
    apps: List<AppChoice>?,
    onAdd: (ChosenApp) -> Unit,
    onChange: (ChosenApp) -> Unit,
    onBlocked: (RuleKey) -> Unit,
    onBack: () -> Unit,
) = Page("Escolher app", onBack) {
    var search by rememberSaveable { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Label("Procurar nos instalados", Type.note, Modifier.clearAndSetSemantics { }, color = Brasa.muted)
        BasicTextField(
            search, { search = it },
            Modifier.fillMaxWidth().semantics { contentDescription = "Procurar nos instalados" },
            textStyle = archivo(17.sp, 500, 1.3f, color = Brasa.ink),
            singleLine = true,
            cursorBrush = SolidColor(Brasa.accent),
            decorationBox = { field ->
                Box(
                    Modifier.heightIn(min = 52.dp).clip(RoundedCornerShape(buttonShape)).background(Brasa.surface)
                        .border(2.dp, Brasa.line, RoundedCornerShape(buttonShape)).padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (search.isEmpty()) Label("Nome do app", archivo(17.sp, 500, 1.3f), Modifier.clearAndSetSemantics { }, color = Brasa.muted)
                    field()
                }
            },
        )
    }
    if (apps == null) {
        Label("Lendo os apps instalados…", Type.text, color = Brasa.muted)
        return@Page
    }
    val found = apps.filter { plain(search.trim()) in plain(it.app.label) }
    if (found.isEmpty()) Label("Nenhum app com esse nome.", Type.text, color = Brasa.muted)
    val (free, ruled) = found.partition { it.status == AppChoice.Status.Free }
    if (free.isNotEmpty()) Column {
        Heading("Sem regra", Type.section)
        free.forEach { AppRow(it, "adicionar") { onAdd(it.app) } }
    }
    if (ruled.isNotEmpty()) Column {
        Heading("Já têm regra", Type.section)
        ruled.forEach { choice ->
            when (val status = choice.status) {
                is AppChoice.Status.Limited -> AppRow(choice, status.limit) { onChange(choice.app) }
                is AppChoice.Status.Blocked -> AppRow(choice, "sempre bloqueado") { onBlocked(status.rule) }
                else -> AppRow(choice, "regras próprias", null)
            }
        }
    }
    Label("Telefone, Configurações, relógio e o próprio Focus não podem ser limitados.", Type.note, color = Brasa.muted)
}

/** Without accents and capitals, so that "video" finds "Vídeo". */
private fun plain(text: String) = Normalizer.normalize(text, Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "").lowercase()

@Composable
private fun AppRow(choice: AppChoice, value: String, onClick: (() -> Unit)?) {
    val free = choice.status == AppChoice.Status.Free
    Row(
        Modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier.semantics(mergeDescendants = true) { })
            .heightIn(min = 57.dp)
            .drawBehind {
                val y = size.height - 0.5.dp.toPx()
                drawLine(Brasa.line, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
            }
            .padding(vertical = 10.dp),
        Arrangement.spacedBy(14.dp), Alignment.CenterVertically,
    ) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(9.dp)).background(Brasa.line).clearAndSetSemantics { }, Alignment.Center) {
            Label(choice.app.label.take(1).uppercase(), archivo(17.dp.fixedSp(), 800, 1f))
        }
        Column(Modifier.weight(1f)) {
            Label(choice.app.label, Type.row, color = if (free) Brasa.ink else Brasa.muted)
            choice.detail?.let { Label(it, Type.note, color = Brasa.muted) }
        }
        Label(value, archivo(15.sp, 700, 1.3f).copy(textAlign = TextAlign.End), color = if (free) Brasa.accentText else Brasa.muted)
    }
}

/** The first limit of an app. Later changes go through the same page as every other rule. */
@Composable
fun NewLimitScreen(name: String, sleepTimes: String, onLimit: (minutes: Int, sleeps: Boolean) -> Unit, onBack: () -> Unit) {
    var minutes by rememberSaveable { mutableIntStateOf(45) }
    var sleeps by rememberSaveable { mutableStateOf(true) }
    Page(
        name, onBack,
        bottom = {
            Label("Vale a partir de agora. Para afrouxar depois, são 24h.", Type.note, Modifier.padding(top = 12.dp))
            PageButton(if (minutes == 0) "Bloquear agora" else "Limitar a ${Texts.hours(minutes)}") { onLimit(minutes, sleeps) }
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Heading("Quanto por dia?", Type.section, Modifier.padding(bottom = 4.dp))
            AppLimit.MINUTES.chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
                    row.forEach { Amount(Texts.hours(it), it == minutes, Modifier.weight(1f).heightIn(min = 72.dp)) { minutes = it } }
                }
            }
            Amount("Sempre bloqueado", minutes == 0, Modifier.fillMaxWidth().heightIn(min = 56.dp), wide = true) { minutes = 0 }
        }
        if (minutes > 0) {
            Column {
                Heading("Sono", Type.section)
                Row(
                    Modifier.fillMaxWidth().toggleable(sleeps, role = Role.Switch) { sleeps = it }.heightIn(min = 72.dp)
                        .drawBehind {
                            val y = size.height - 0.5.dp.toPx()
                            drawLine(Brasa.line, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                        }
                        .padding(vertical = 10.dp),
                    Arrangement.spacedBy(16.dp), Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f), Arrangement.spacedBy(4.dp)) {
                        Label("Fechar junto no sono", Type.row)
                        Label(if (sleeps) sleepTimes else "Abre a qualquer hora, dentro do limite", Type.note, color = Brasa.muted)
                    }
                    Box(
                        Modifier.width(52.dp).height(32.dp).clip(CircleShape).background(if (sleeps) Brasa.accent else Brasa.line).padding(4.dp),
                        if (sleeps) Alignment.CenterEnd else Alignment.CenterStart,
                    ) { Box(Modifier.size(24.dp).clip(CircleShape).background(Brasa.ink)) }
                }
            }
            Label(
                "O Focus pede uma espera antes de abrir e avisa quando faltarem 10 e 2 minutos. Quando acaba, fecha, mesmo no meio de uma partida.",
                Type.note, color = Brasa.muted,
            )
        }
    }
}

@Composable
private fun Amount(label: String, selected: Boolean, modifier: Modifier, wide: Boolean = false, onClick: () -> Unit) = Box(
    modifier.clip(RoundedCornerShape(buttonShape)).background(if (selected) Brasa.accent else Brasa.surface)
        .border(2.dp, if (selected) Brasa.accent else Brasa.line, RoundedCornerShape(buttonShape))
        .selectable(selected, role = Role.RadioButton, onClick = onClick).padding(4.dp),
    Alignment.Center,
) { Label(label, archivo(if (wide) 17.sp else 19.sp, 800, 1.2f).copy(textAlign = TextAlign.Center), color = if (selected) Brasa.ground else Brasa.ink) }

package dev.focus.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.focus.core.ChosenApp
import dev.focus.core.RuleKey

data class RulesUi(
    val requests: List<Request>,
    val alwaysBlocked: String,
    val limits: List<Rule>,
    val sleep: List<Rule>,
    val apps: List<AppRule> = emptyList(),
) {
    data class AppRule(val app: ChosenApp, val value: String)

    data class Request(val id: Long, val lead: String, val detail: String)

    /** A row can stand for two rules, such as when sleep starts and ends. */
    data class Rule(val name: String, val value: String, val keys: List<RuleKey>)
}

@Composable
fun RulesScreen(
    ui: RulesUi,
    onTab: (Tab) -> Unit,
    onRequest: (Long) -> Unit,
    onRule: (List<RuleKey>) -> Unit,
    onSettings: () -> Unit,
    onApp: (ChosenApp) -> Unit,
    onAddApp: () -> Unit,
) = TabbedPage(
    tab = Tab.RULES,
    onTab = onTab,
    side = 20.dp,
    top = 36.dp,
    gap = 20.dp,
    tabsPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 13.dp, bottom = 20.dp),
    lineAboveTabs = true,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        Heading("Regras", archivo(52.sp, 900, 1f, 88, (-2).sp), Modifier.weight(1f).lineOf(with(LocalDensity.current) { 52.sp.toDp() }))
        Label(
            "Ajustes",
            archivo(16.sp, 500, 1.2f).copy(textDecoration = TextDecoration.Underline),
            Modifier.clickable(role = Role.Button, onClick = onSettings).padding(vertical = 14.dp, horizontal = 4.dp),
            color = Brasa.muted,
        )
    }
    ui.requests.forEach { request ->
        BasicText(
            buildAnnotatedString {
                withStyle(SpanStyle(color = Brasa.accentText, fontWeight = FontWeight(700))) { append(request.lead) }
                append(" ${request.detail}")
            },
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Brasa.surface)
                .clickable(role = Role.Button) { onRequest(request.id) }.padding(16.dp),
            Type.text.copy(color = Brasa.ink),
        )
    }
    Column(Modifier.clickable(role = Role.Button) { onRule(listOf(RuleKey.BLOCK_TIKTOK, RuleKey.BLOCK_THREADS)) }) {
        Heading("Sempre bloqueado", Type.section, Modifier.padding(bottom = 4.dp))
        Label(ui.alwaysBlocked, archivo(17.sp, 400, 1.5f))
    }
    RuleSection("Com limite", ui.limits, onRule)
    Column {
        Heading("Seus apps", Type.section)
        ui.apps.forEach { rule -> ValueRow(rule.app.label, rule.value, onClick = { onApp(rule.app) }) }
        Box(
            Modifier.padding(top = 12.dp).fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
                .background(Brasa.surface).clickable(role = Role.Button, onClick = onAddApp),
            contentAlignment = Alignment.Center,
        ) { Label("+ Adicionar app", archivo(17.sp, 700, 1.2f)) }
    }
    RuleSection("Sono", ui.sleep, onRule)
    Label("Apertar uma regra vale na hora. Afrouxar leva 24h.", Type.note, Modifier.heightIn(min = 21.dp))
}

@Composable
private fun RuleSection(title: String, rules: List<RulesUi.Rule>, onRule: (List<RuleKey>) -> Unit) = Column {
    Heading(title, Type.section)
    rules.forEach { rule -> ValueRow(rule.name, rule.value, onClick = { onRule(rule.keys) }) }
}

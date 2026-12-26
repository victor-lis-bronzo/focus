package dev.focus.app.ui

import dev.focus.core.App
import dev.focus.core.AppLimit
import dev.focus.core.AppSleep
import dev.focus.core.AttemptCount
import dev.focus.core.Baseline
import dev.focus.core.ChangeRequest
import dev.focus.core.ChosenApp
import dev.focus.core.Cover
import dev.focus.core.LimitReason
import dev.focus.core.Place
import dev.focus.core.Rule
import dev.focus.core.RuleKey
import dev.focus.core.Screen
import dev.focus.core.TargetApp
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/** Every sentence that depends on data. Dry on purpose: no jokes, no blame. */
object Texts {
    fun duration(seconds: Long): String {
        val minutes = seconds / 60
        return if (minutes < 60) "$minutes min" else "%dh%02d".format(minutes / 60, minutes % 60)
    }

    /** Running time of a visit: 0:42, 12:05, 1:02:03. */
    fun timer(seconds: Long): String {
        val (hours, minutes, rest) = Triple(seconds / 3600, seconds / 60 % 60, seconds % 60)
        return if (hours == 0L) "%d:%02d".format(minutes, rest) else "%d:%02d:%02d".format(hours, minutes, rest)
    }

    fun version(name: String, code: Int) = "Versão $name ($code)"

    fun today(seconds: Long) = "hoje ${duration(seconds)}"

    fun hour(at: Instant, zone: ZoneId): String = at.atZone(zone).let { clock(it.hour * 60 + it.minute) }

    /** Minutes after midnight, as people say them: 8h, 15h40. */
    fun clock(minutes: Int): String = if (minutes % 60 == 0) "${minutes / 60}h" else "%dh%02d".format(minutes / 60, minutes % 60)

    fun nowIs(now: Instant, zone: ZoneId): String =
        if (now.atZone(zone).hour in 0..1) "Agora é ${hour(now, zone)}" else "Agora são ${hour(now, zone)}"

    fun appWithArticle(app: App) = "o ${name(app)}"

    fun name(app: App) = when (app) {
        is ChosenApp -> app.label
        TargetApp.INSTAGRAM -> "Instagram"
        TargetApp.YOUTUBE -> "YouTube"
        TargetApp.TIKTOK -> "TikTok"
        TargetApp.THREADS -> "Threads"
    }

    fun attemptDetail(cover: Cover.Attempt): String {
        val minutes = cover.appSecondsToday / 60
        val spent = when (minutes) {
            0L -> "Você ainda não ficou nele hoje."
            1L -> "Já foi 1 minuto nele."
            else -> "Já foram $minutes minutos nele."
        }
        return if (cover.leftToday == 0) spent else "$spent Em ${cover.leftToday} das outras vezes, você desistiu aqui."
    }

    fun blockedHeading(screen: Place) = when (screen) {
        Screen.INSTAGRAM_REELS -> "Isso é Reels"
        Screen.INSTAGRAM_EXPLORE -> "Isso é o Explorar"
        Screen.YOUTUBE_SHORTS -> "Isso é Shorts"
        else -> if (screen is Screen && screen.isWeb) "Isso é o ${name(screen.app)} no navegador" else "Isso é o ${name(screen.app)}"
    }

    fun blockedDetail(cover: Cover.Never): String {
        val count = "${cover.number}ª tentativa hoje."
        return when (cover.screen) {
            Screen.INSTAGRAM_REELS, Screen.INSTAGRAM_EXPLORE ->
                "$count O direct continua aberto, e um Reel que um amigo mandar também abre."
            Screen.YOUTUBE_SHORTS -> "$count Os vídeos longos continuam abertos."
            else -> count
        }
    }

    fun limitHeading(screen: Place) = when (val app = screen.app) {
        TargetApp.INSTAGRAM -> "Limite de stories e Reels de amigos"
        else -> "Limite do ${name(app)}"
    }

    fun limitTitle(reason: LimitReason) = when (reason) {
        LimitReason.PAUSE -> "Agora é pausa."
        LimitReason.RESERVED -> "O resto é da noite."
        LimitReason.DAY -> "Acabou por hoje."
    }

    fun limitDetail(cover: Cover.Limit, now: Instant, zone: ZoneId): String {
        val next = cover.nextAt?.let { if (sameDay(it, now, zone)) "às ${hour(it, zone)}" else "amanhã" }
        return when (cover.reason) {
            LimitReason.PAUSE -> "Você usou um bloco inteiro. O próximo abre $next."
            LimitReason.RESERVED -> "Um terço do dia fica guardado para depois das 18h."
            LimitReason.DAY -> if (next == null) "O limite por dia é zero." else "${usedUp(cover.dayMinutes)} Abre de novo $next."
        }
    }

    private fun usedUp(minutes: Int?) = when {
        minutes == null -> "O tempo de hoje foi todo usado."
        minutes < 60 -> "Os $minutes minutos de hoje foram todos usados."
        minutes < 120 -> "A ${hours(minutes)} de hoje foi toda usada."
        else -> "As ${hours(minutes)} de hoje foram todas usadas."
    }

    /** What happens when the request is not confirmed. */
    fun unchanged(request: ChangeRequest) =
        if (request.key is AppLimit) "continua ${if (request.oldValue > 0) "em " else ""}${limit(request.oldValue)}." else "nada muda."

    fun warning(screen: Place, seconds: Long): String {
        val chosen = screen.app as? ChosenApp
        val what = if (screen.app == TargetApp.YOUTUBE) "de YouTube" else "de stories e Reels"
        val minutes = (seconds + 59) / 60
        val left = if (minutes == 1L) "Falta 1 min" else "Faltam $minutes min"
        if (chosen != null) return "$left de ${chosen.label} hoje."
        return "$left $what neste bloco."
    }

    /** Whole numbers that add up to 100. A part that exists never shows as 0%, nor as 100% beside another. */
    fun percents(parts: List<Long>): List<Int> {
        val total = parts.sum()
        if (total == 0L) return parts.map { 0 }
        val shares = parts.map { if (it == 0L) 0 else maxOf(1, (it * 100 / total).toInt()) }.toMutableList()
        // What rounding took goes to the parts that lost the most; what the small ones gained comes from the largest.
        val byLoss = parts.indices.filter { parts[it] > 0 }.sortedByDescending { parts[it] * 100.0 / total - shares[it] }
        var missing = 100 - shares.sum()
        for (index in byLoss) if (missing > 0) { shares[index]++; missing-- }
        while (missing < 0) { shares[shares.indices.maxBy { shares[it] }]--; missing++ }
        return shares
    }

    /** Short uses must not look like none. */
    fun appTime(seconds: Long) = if (seconds in 1..59) "< 1 min" else duration(seconds)

    fun day(day: LocalDate) = "${weekday(day)}, ${day.dayOfMonth}/${day.monthValue}"

    const val COVER_REFUSED = "O Android não deixou o Focus abrir a tela dele. Desligue e ligue o Focus na acessibilidade."

    const val FEED_ENDS = "O feed acaba aqui.\n\nOs stories e o direct continuam abertos."

    fun unknownScreen(app: TargetApp) = "O Focus não reconheceu esta tela do ${name(app)} e liberou o acesso."
    fun captureSaved(label: String) = "Capturado: $label."
    fun captureMissed(app: TargetApp) = "Nada foi salvo: o ${name(app)} não estava aberto."

    /** [totalSeconds] of Instagram and YouTube, the only apps with a known past. [others] says that there is more in the total. */
    fun comparison(totalSeconds: Long, hasHistory: Boolean, others: Boolean = false): String {
        val difference = difference(totalSeconds, hasHistory)
        return if (others) "Instagram e YouTube: ${duration(totalSeconds)}, ${difference.replaceFirstChar(Char::lowercase)}" else difference
    }

    private fun difference(totalSeconds: Long, hasHistory: Boolean): String {
        if (totalSeconds == 0L && !hasHistory) return "Antes do Focus, eram ${duration(Baseline.total.seconds)} por dia"
        val difference = totalSeconds / 60 * 60 - Baseline.total.seconds
        return when {
            difference == 0L -> "Igual a antes do Focus"
            difference < 0 -> "${duration(abs(difference))} a menos que antes do Focus"
            else -> "${duration(difference)} a mais que antes do Focus"
        }
    }

    fun gaveUpOf(gaveUp: Int, attempts: Int): String {
        if (attempts == 0) return "tentativas hoje"
        val first = if (gaveUp == 1) "desistência" else "desistências"
        return if (attempts == 1) "$first na única tentativa de hoje" else "$first nas $attempts tentativas de hoje"
    }

    fun nextBlock(nextAt: Instant?, now: Instant, zone: ZoneId) = when {
        nextAt == null -> "agora"
        sameDay(nextAt, now, zone) -> hour(nextAt, zone)
        else -> "amanhã, ${hour(nextAt, zone)}"
    }

    fun tokens(limit: Int, spent: Float, reserved: Float): String {
        val free = (limit - spent - reserved).coerceAtLeast(0f).toInt()
        val base = "$limit minutos por dia: ${spent.toInt()} gastos, $free livres"
        return if (reserved > 0) "$base e ${reserved.toInt()} guardados para depois das 18h" else base
    }

    fun chart(bars: List<TodayUi.Bar>) = "Tentativas: " + bars.joinToString("; ") {
        "${it.label}, ${it.left + it.entered}, das quais ${it.left} desistências" + if (it.incomplete) ", dia incompleto" else ""
    }

    fun weekday(day: LocalDate) = when (day.dayOfWeek!!) {
        DayOfWeek.MONDAY -> "Seg"
        DayOfWeek.TUESDAY -> "Ter"
        DayOfWeek.WEDNESDAY -> "Qua"
        DayOfWeek.THURSDAY -> "Qui"
        DayOfWeek.FRIDAY -> "Sex"
        DayOfWeek.SATURDAY -> "Sáb"
        DayOfWeek.SUNDAY -> "Dom"
    }

    fun attempts(count: AttemptCount) = 
        "${count.left} ${if (count.left == 1) "desistência" else "desistências"}, ${count.entered} ${if (count.entered == 1) "entrada" else "entradas"}"

    fun rule(key: Rule) = when (key) {
        is AppLimit -> "${key.app.label} por dia"
        is AppSleep -> "${key.app.label} no sono"
        RuleKey.YOUTUBE_DAILY -> "YouTube por dia"
        RuleKey.YOUTUBE_PER_TIME -> "YouTube por vez"
        RuleKey.YOUTUBE_PAUSE -> "Pausa depois de um bloco de YouTube"
        RuleKey.YOUTUBE_WEEKLY_CUT -> "Redução por semana"
        RuleKey.FRIENDS_DAILY -> "Stories e Reels de amigos"
        RuleKey.FRIENDS_PER_TIME -> "Stories e Reels por vez"
        RuleKey.FRIENDS_PAUSE -> "Pausa depois de um bloco de stories"
        RuleKey.SLEEP_START -> "Começo do sono"
        RuleKey.SLEEP_END -> "Fim do sono"
        RuleKey.WAKE_BLOCK -> "Depois de acordar"
        RuleKey.BLOCK_TIKTOK -> "TikTok"
        RuleKey.BLOCK_THREADS -> "Threads"
    }

    fun value(key: Rule, value: Int): String = when (key) {
        is AppLimit -> limit(value)
        is AppSleep -> if (value == 1) "fecha junto" else "não fecha"
        RuleKey.SLEEP_START, RuleKey.SLEEP_END -> clock(value)
        RuleKey.BLOCK_TIKTOK, RuleKey.BLOCK_THREADS -> if (value == 1) "bloqueado" else "liberado"
        RuleKey.WAKE_BLOCK -> if (value == 60) "1 hora" else if (value > 60) duration(value * 60L) else "$value min"
        else -> "$value min"
    }

    /** Heading of a rule and names of its options, on the page that changes it. */
    fun editorHeading(key: Rule) = when (key) {
        is AppLimit -> "Limite por dia"
        is AppSleep -> "Sono"
        is RuleKey -> rule(key)
    }

    fun option(key: Rule, value: Int) = when {
        key is AppLimit && value == AppLimit.NONE -> "Tirar o ${key.app.label}"
        key is AppLimit -> limit(value).replaceFirstChar(Char::uppercase)
        key is AppSleep -> if (value == 1) "Fechar junto no sono" else "Não fechar no sono"
        else -> value(key, value)
    }

    fun limit(minutes: Int) = when (minutes) {
        AppLimit.NONE -> "sem limite"
        0 -> "sempre bloqueado"
        else -> hours(minutes)
    }

    /** 45 min, 1 hora, 1h30, 2 horas. */
    fun hours(minutes: Int) = when {
        minutes < 60 -> "$minutes min"
        minutes % 60 > 0 -> duration(minutes * 60L)
        minutes == 60 -> "1 hora"
        else -> "${minutes / 60} horas"
    }

    /** "Das 23h às 8h e 1 hora depois de acordar" */
    fun sleepTimes(start: Int, end: Int, wake: Int) =
        "Das ${clock(start)} às ${clock(end)}" + if (wake > 0) " e ${value(RuleKey.WAKE_BLOCK, wake)} depois de acordar" else ""

    fun appUse(usedSeconds: Long, limitSeconds: Long) = when {
        limitSeconds == 0L -> "sempre bloqueado"
        usedSeconds >= limitSeconds -> "acabou por hoje"
        else -> "${usedSeconds / 60} de ${limitSeconds / 60} min"
    }

    /** "Você pediu 120 min de YouTube por dia, em vez de 90." */
    fun requestSummary(request: ChangeRequest): String {
        if (request.key == RuleKey.YOUTUBE_DAILY) {
            return "Você pediu ${request.newValue} min de YouTube por dia, em vez de ${request.oldValue}."
        }
        val key = request.key
        if (key is AppLimit) {
            if (request.newValue == AppLimit.NONE) return "Você pediu para tirar o ${key.app.label} da lista."
            return "Você pediu ${limit(request.newValue)} de ${key.app.label} por dia, em vez de ${limit(request.oldValue)}."
        }
        if (key is AppSleep) return "Você pediu para o ${key.app.label} não fechar no sono."
        return "Você pediu ${rule(request.key).replaceFirstChar(Char::lowercase)}: ${value(request.key, request.newValue)}, " +
            "em vez de ${value(request.key, request.oldValue)}."
    }

    fun requestLine(request: ChangeRequest, now: Instant, zone: ZoneId): String {
        val key = request.key
        val change = when {
            key == RuleKey.YOUTUBE_DAILY -> "YouTube de ${request.oldValue} para ${request.newValue} min"
            key is AppLimit && request.newValue == AppLimit.NONE -> "Tirar o ${key.app.label} da lista"
            key is AppLimit -> "${key.app.label} de ${limit(request.oldValue)} para ${limit(request.newValue)}"
            key is AppSleep -> "${key.app.label} aberto no sono"
            else -> "${rule(key)} de ${value(key, request.oldValue)} para ${value(key, request.newValue)}"
        }
        return if (request.canConfirm(now)) "$change." else "$change, só ${requestDay(request, now, zone).lowercase()} ${hour(request.confirmableAt, zone)}."
    }

    fun requestDay(request: ChangeRequest, now: Instant, zone: ZoneId): String {
        val at = request.confirmableAt.atZone(zone)
        val article = if (at.hour in 0..1) "à" else "às"
        return when (ChronoUnit.DAYS.between(now.atZone(zone).toLocalDate(), at.toLocalDate())) {
            0L -> "Hoje $article"
            1L -> "Amanhã $article"
            else -> "Ontem $article"
        }
    }

    private fun sameDay(a: Instant, b: Instant, zone: ZoneId) = a.atZone(zone).toLocalDate() == b.atZone(zone).toLocalDate()
}

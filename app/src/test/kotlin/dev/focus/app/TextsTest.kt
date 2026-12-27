package dev.focus.app

import dev.focus.app.ui.Texts
import dev.focus.core.AppLimit
import dev.focus.core.AppSleep
import dev.focus.core.AttemptCount
import dev.focus.core.ChangeRequest
import dev.focus.core.ChosenApp
import dev.focus.core.ChosenPlace
import dev.focus.core.Cover
import dev.focus.core.LimitReason
import dev.focus.core.Rule
import org.junit.Assert.assertEquals
import org.junit.Test

class TextsTest {
    @Test fun `one is singular`() {
        assertEquals("1 desistência, 0 entradas", Texts.attempts(AttemptCount(1, 0)))
        assertEquals("2 desistências, 1 entrada", Texts.attempts(AttemptCount(2, 1)))
    }

    @Test fun `the day begins without attempts`() {
        assertEquals("tentativas hoje", Texts.gaveUpOf(0, 0))
        assertEquals("desistência na única tentativa de hoje", Texts.gaveUpOf(1, 1))
        assertEquals("desistências nas 3 tentativas de hoje", Texts.gaveUpOf(2, 3))
    }

    @Test fun `shares of the day add up to a hundred and never hide an app`() {
        assertEquals(listOf(50, 50), Texts.percents(listOf(60, 60)))
        assertEquals(listOf(33, 67), Texts.percents(listOf(1, 2)))
        assertEquals(listOf(1, 99), Texts.percents(listOf(1, 100_000)))
        assertEquals(listOf(99, 1), Texts.percents(listOf(100_000, 1)))
        assertEquals(listOf(100, 0), Texts.percents(listOf(5, 0)))
        assertEquals(listOf(0, 0), Texts.percents(listOf(0, 0)))
        assertEquals(listOf(34, 33, 33), Texts.percents(listOf(1, 1, 1)))
        assertEquals(listOf(97, 1, 1, 1), Texts.percents(listOf(100_000, 1, 1, 1)))
        for (parts in listOf(listOf<Long>(3600, 2700, 1500, 1200), listOf<Long>(7, 11, 13, 1, 999), listOf<Long>(1, 1, 1, 1, 1, 1))) {
            assertEquals(100, Texts.percents(parts).sum())
        }
        assertEquals(listOf("0 min", "< 1 min", "1 min"), listOf(0L, 59, 60).map(Texts::appTime))
    }

    @Test fun `the timer reads like a clock`() {
        assertEquals(listOf("0:00", "0:42", "12:05", "59:59", "1:02:03"), listOf(0L, 42, 725, 3599, 3723).map(Texts::timer))
        assertEquals("hoje 48 min", Texts.today(48 * 60 + 59))
    }

    @Test fun `limits of chosen apps are said the same way everywhere`() {
        val films = ChosenApp("com.films", "Filmes")
        assertEquals(
            listOf("sem limite", "sempre bloqueado", "45 min", "1 hora", "1h30", "2 horas"), listOf(-1, 0, 45, 60, 90, 120).map(Texts::limit),
        )
        fun request(key: Rule, old: Int, new: Int) = ChangeRequest(key, old, new, at("09:00"), id = 1)
        assertEquals("Você pediu 1 hora de Filmes por dia, em vez de 30 min.", Texts.requestSummary(request(AppLimit(films), 30, 60)))
        assertEquals("Você pediu para tirar o Filmes da lista.", Texts.requestSummary(request(AppLimit(films), 30, AppLimit.NONE)))
        assertEquals("Você pediu para o Filmes não fechar no sono.", Texts.requestSummary(request(AppSleep(films), 1, 0)))
        assertEquals("continua em 30 min.", Texts.unchanged(request(AppLimit(films), 30, 60)))
        assertEquals("continua sempre bloqueado.", Texts.unchanged(request(AppLimit(films), 0, 60)))
        fun over(minutes: Int) = Texts.limitDetail(Cover.Limit(ChosenPlace(films), LimitReason.DAY, at("00:00", DAY.plusDays(1)), minutes), at("09:00"), ZONE)
        assertEquals("Os 45 minutos de hoje foram todos usados. Abre de novo amanhã.", over(45))
        assertEquals("A 1h30 de hoje foi toda usada. Abre de novo amanhã.", over(90))
        assertEquals("As 2 horas de hoje foram todas usadas. Abre de novo amanhã.", over(120))
        assertEquals("Faltam 10 min de Filmes hoje.", Texts.warning(ChosenPlace(films), 600))
        assertEquals("Das 23h às 8h e 1 hora depois de acordar", Texts.sleepTimes(23 * 60, 8 * 60, 60))
        assertEquals("Das 23h às 8h", Texts.sleepTimes(23 * 60, 8 * 60, 0))
    }

    // Expected test: focus-screens/T15
    @Test fun `the version says the name and the build`() = assertEquals("Versão 0.6.1 (9)", Texts.version("0.6.1", 9))
}

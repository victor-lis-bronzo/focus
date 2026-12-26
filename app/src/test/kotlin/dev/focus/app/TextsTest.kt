package dev.focus.app

import dev.focus.app.ui.Texts
import dev.focus.core.AttemptCount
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
        assertEquals(50 to 50, Texts.percents(60, 60))
        assertEquals(33 to 67, Texts.percents(1, 2))
        assertEquals(1 to 99, Texts.percents(1, 100_000))
        assertEquals(99 to 1, Texts.percents(100_000, 1))
        assertEquals(100 to 0, Texts.percents(5, 0))
        assertEquals(0 to 0, Texts.percents(0, 0))
        assertEquals(listOf("0 min", "< 1 min", "1 min"), listOf(0L, 59, 60).map(Texts::appTime))
    }

    @Test fun `the timer reads like a clock`() {
        assertEquals(listOf("0:00", "0:42", "12:05", "59:59", "1:02:03"), listOf(0L, 42, 725, 3599, 3723).map(Texts::timer))
        assertEquals("hoje 48 min", Texts.today(48 * 60 + 59))
    }

    @Test fun `the version says the name and the build`() = assertEquals("Versão 0.6.1 (9)", Texts.version("0.6.1", 9))
}

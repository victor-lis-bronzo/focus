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
}

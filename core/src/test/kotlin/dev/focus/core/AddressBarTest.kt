package dev.focus.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AddressBarTest {
    // Expected test: blocking-rules/T16
    @Test fun `a screen without an address bar is not judged`() {
        assertNull(SiteMatcher.shown(emptyList()))
    }

    // Expected test: blocking-rules/T16
    @Test fun `an address being typed is not judged`() {
        assertNull(SiteMatcher.shown(listOf(AddressBar("instagram.com", focused = true))))
        val bars = listOf(AddressBar("youtube.com", focused = true), AddressBar("instagram.com", focused = false))
        assertEquals(Screen.WEB_INSTAGRAM, SiteMatcher.shown(bars))
    }
}

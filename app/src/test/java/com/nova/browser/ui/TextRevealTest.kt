package com.nova.browser.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class TextRevealTest {
    @Test
    fun keepsEmojiCodePointsWhole() {
        assertEquals("A😀", codePointPrefix("A😀Б", 2))
    }

    @Test
    fun clampsRequestedVisibleLength() {
        assertEquals("", codePointPrefix("NOVA", -3))
        assertEquals("NOVA", codePointPrefix("NOVA", 99))
    }
}

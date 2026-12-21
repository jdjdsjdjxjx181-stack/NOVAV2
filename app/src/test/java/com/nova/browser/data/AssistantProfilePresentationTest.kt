package com.nova.browser.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AssistantProfilePresentationTest {
    @Test
    fun yukiHasPerAssistantAnimationDefaults() {
        assertEquals(22, DefaultYuki.typingSpeedMs)
        assertTrue(DefaultYuki.mouthAnimationEnabled)
        assertEquals(0.53125f, DefaultYuki.mouthX)
        assertEquals(0.4375f, DefaultYuki.mouthY)
        assertEquals("#F5F1FF", DefaultYuki.replyTextHex)
        assertFalse(DefaultYuki.apiEnabled)
    }

    @Test
    fun customAgentCanKeepIndependentPresentationSettings() {
        val custom = AssistantProfile(
            id = "agent-a",
            name = "Киро",
            personality = "Спокойный",
            style = "Коротко и ясно",
            typingSpeedMs = 48,
            mouthAnimationEnabled = false,
            mouthX = 0.34f,
            mouthY = 0.62f,
            replyTextHex = "#8AE7FF",
            apiEnabled = true
        )
        assertEquals(48, custom.typingSpeedMs)
        assertFalse(custom.mouthAnimationEnabled)
        assertEquals(0.34f, custom.mouthX)
        assertEquals(0.62f, custom.mouthY)
        assertEquals("#8AE7FF", custom.replyTextHex)
        assertTrue(custom.apiEnabled)
        assertFalse(DefaultYuki.apiEnabled)
        assertTrue(DefaultYuki.mouthAnimationEnabled)
    }
}

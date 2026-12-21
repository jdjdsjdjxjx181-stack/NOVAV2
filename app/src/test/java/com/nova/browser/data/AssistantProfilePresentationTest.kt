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
        assertEquals(0.502f, DefaultYuki.mouthX)
        assertEquals(0.43f, DefaultYuki.mouthY)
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
            mouthY = 0.62f
        )
        assertEquals(48, custom.typingSpeedMs)
        assertFalse(custom.mouthAnimationEnabled)
        assertEquals(0.34f, custom.mouthX)
        assertEquals(0.62f, custom.mouthY)
        assertTrue(DefaultYuki.mouthAnimationEnabled)
    }
}

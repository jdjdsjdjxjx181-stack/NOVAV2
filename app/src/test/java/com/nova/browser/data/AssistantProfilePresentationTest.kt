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
    }

    @Test
    fun customAgentCanKeepIndependentPresentationSettings() {
        val custom = AssistantProfile(
            id = "agent-a",
            name = "Киро",
            personality = "Спокойный",
            style = "Коротко и ясно",
            typingSpeedMs = 48,
            mouthAnimationEnabled = false
        )
        assertEquals(48, custom.typingSpeedMs)
        assertFalse(custom.mouthAnimationEnabled)
        assertTrue(DefaultYuki.mouthAnimationEnabled)
    }
}

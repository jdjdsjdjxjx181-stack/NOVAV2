package com.nova.browser.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AssistantApiModeTest {
    @Test
    fun validatedApiConnectionChangesOnlyProviderModelAndMode() {
        val original = DefaultYuki.copy(
            personality = "Юки остаётся резкой цундере.",
            replyTextHex = "#D9D0FF",
            mouthX = 0.53125f,
            mouthY = 0.4375f,
            apiEnabled = false
        )

        val updated = original.withValidatedApiConnection(
            provider = "Groq",
            availableModels = listOf("openai/gpt-oss-120b", "llama-3.3-70b")
        )

        assertEquals("Groq", updated.provider)
        assertEquals("openai/gpt-oss-120b", updated.model)
        assertTrue(updated.apiEnabled)
        assertEquals(original.id, updated.id)
        assertEquals(original.personality, updated.personality)
        assertEquals(original.style, updated.style)
        assertEquals(original.avatarUri, updated.avatarUri)
        assertEquals(original.replyTextHex, updated.replyTextHex)
        assertEquals(original.mouthX, updated.mouthX)
        assertEquals(original.mouthY, updated.mouthY)
        assertFalse(original.apiEnabled)
    }

    @Test
    fun currentModelIsKeptWhenProviderReturnsIt() {
        val profile = DefaultYuki.copy(model = "model-b")
        val updated = profile.withValidatedApiConnection(
            provider = "DeepSeek",
            availableModels = listOf("model-a", "model-b")
        )
        assertEquals("model-b", updated.model)
    }

    @Test(expected = IllegalArgumentException::class)
    fun emptyModelListCannotEnableApiMode() {
        DefaultYuki.withValidatedApiConnection("DeepSeek", emptyList())
    }
}

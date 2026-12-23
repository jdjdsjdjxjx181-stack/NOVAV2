package com.nova.browser.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class AssistantChatStorageKeyTest {
    @Test
    fun eachAssistantGetsAnIndependentChatNamespace() {
        assertNotEquals(
            assistantChatStorageKey("yuki"),
            assistantChatStorageKey("custom-assistant")
        )
    }

    @Test
    fun chatNamespaceIsStableAcrossRestarts() {
        assertEquals(
            assistantChatStorageKey("assistant-42"),
            assistantChatStorageKey("assistant-42")
        )
    }

    @Test
    fun blankAssistantIdFallsBackToYukiNamespace() {
        assertEquals(assistantChatStorageKey("yuki"), assistantChatStorageKey("   "))
    }
}

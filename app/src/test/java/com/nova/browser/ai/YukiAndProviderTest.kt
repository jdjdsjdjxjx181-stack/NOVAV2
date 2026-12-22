package com.nova.browser.ai

import com.nova.browser.data.DefaultYuki
import org.junit.Assert.*
import org.junit.Test

class YukiAndProviderTest {
    @Test fun noRetryForAuthOrQuota() {
        for (code in listOf(401, 403, 429, 503)) {
            assertFalse(providerFailure(code, true) is StreamUnavailable)
            assertTrue(providerFailure(code).message!!.contains(code.toString()))
        }
        assertTrue(providerFailure(405, true) is StreamUnavailable)
        assertFalse(providerFailure(405) is StreamUnavailable)
    }

    @Test fun independentPersonalities() {
        val other = DefaultYuki.copy(id = "new", name = "Рин", isBuiltIn = false)
        assertTrue(OfflineAssistantReplies.reply(other, "Ты милая!").startsWith("Рин"))
        assertTrue(OfflineAssistantReplies.reply(DefaultYuki, "Ты милая!").contains("наушников"))
    }

    @Test fun careComesBeforeGreeting() {
        assertTrue(OfflineAssistantReplies.reply(DefaultYuki, "Привет, я устала").contains("рядом"))
    }

    @Test fun riddleHasAnAnswer() {
        assertTrue(OfflineAssistantReplies.reply(DefaultYuki, "Ответ на загадку").startsWith("Яма"))
    }
}

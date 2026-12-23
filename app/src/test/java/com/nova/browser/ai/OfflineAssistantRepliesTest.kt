package com.nova.browser.ai

import com.nova.browser.data.AssistantProfile
import com.nova.browser.data.DefaultYuki
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineAssistantRepliesTest {
    @Test
    fun yukiRespondsToGreetingWithoutAnApiKey() {
        val reply = OfflineAssistantReplies.reply(DefaultYuki, "ПРИВЕТ!!!")
        assertTrue(reply.contains("Привет", ignoreCase = true))
        assertTrue(reply.contains("Хмпф") || reply.contains("объявился"))
    }

    @Test
    fun customAssistantUsesItsOwnNameAndNeutralTone() {
        val assistant = AssistantProfile(
            id = "helper-2",
            name = "Астра",
            personality = "Спокойная и внимательная",
            style = "Мягкий и понятный стиль"
        )
        val reply = OfflineAssistantReplies.reply(assistant, "привет")
        assertTrue(reply.contains("Астра"))
        assertTrue(!reply.contains("Хмпф"))
    }

    @Test
    fun unsupportedQuestionExplainsOfflineLimitations() {
        val reply = OfflineAssistantReplies.reply(DefaultYuki, "Расскажи подробно про квантовую физику")
        assertTrue(reply.contains("без API", ignoreCase = true))
    }

    @Test
    fun wordStartingWithPokaIsNotMistakenForGoodbye() {
        val reply = OfflineAssistantReplies.reply(DefaultYuki, "Покажи список возможностей")
        assertTrue(reply.contains("без API", ignoreCase = true))
    }

    @Test
    fun thanksGetsALocalReply() {
        val reply = OfflineAssistantReplies.reply(DefaultYuki, "Спасибо большое!")
        assertTrue(reply.contains("пожалуйста", ignoreCase = true) || reply.contains("не за что", ignoreCase = true))
    }

    @Test
    fun yukiHasLocalRepliesForEverydayPrompts() {
        val doing = OfflineAssistantReplies.reply(DefaultYuki, "Чем занимаешься?")
        val bored = OfflineAssistantReplies.reply(DefaultYuki, "Мне скучно")
        assertTrue(doing.contains("Хмпф") || doing.contains("Проверяю"))
        assertTrue(bored.contains("загадку") || bored.contains("занятие"))
    }

    @Test
    fun quickLocalPhrasesAreAvailableWithoutCallingAnApi() {
        val yukiPhrase = OfflineAssistantReplies.quickPhrase(DefaultYuki)
        val customPhrase = OfflineAssistantReplies.quickPhrase(
            AssistantProfile(
                id = "helper-4",
                name = "Астра",
                personality = "Спокойная",
                style = "Дружелюбный"
            )
        )
        assertTrue(yukiPhrase.isNotBlank())
        assertTrue(customPhrase.isNotBlank())
        assertTrue(!customPhrase.contains("Хмпф"))
    }

    @Test
    fun customAssistantGetsIndependentOfflinePhrases() {
        val assistant = AssistantProfile(
            id = "helper-3",
            name = "Астра",
            personality = "Спокойная",
            style = "Дружелюбный"
        )
        val reply = OfflineAssistantReplies.reply(assistant, "Чем занимаешься?")
        assertTrue(reply.contains("Астра"))
        assertTrue(!reply.contains("Хмпф"))
    }
}

package com.nova.browser.ui

import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class SearchPrivacyTest {
    private val grant = SearchGrant("Groq","model","Groq",true,true,true)

    @Test fun permissionIsProviderSpecificAndOffWithoutHistory() {
        val phrase = "почему небо голубое"
        for (blocked in listOf(grant.copy(allowedProvider=null), grant.copy(provider="OpenAI"),
            grant.copy(hasKey=false),grant.copy(apiEnabled=false), grant.copy(saveHistory=false),
            grant.copy(model=""))) assertNull(blocked.eligible(phrase))
        assertEquals(phrase, grant.eligible("  $phrase  "))
    }

    @Test fun skipAddressesAndSensitiveLookingInput() {
        for (input in listOf("localhost:9000","https://example.org","test.ru","127.0.0.1",
            "пример.рф","staging-.example","foo.-bar","foo.-bar#part","my@mail.com","где example.org","token=12345","мой пароль xyz","токен abc","Секрет QWE","мой token xxx",
            "api key abc","sk-abcdefghijk","123456789 телефон","file:///tmp/hello","about:blank"))
            assertNull(input,grant.eligible(input))
    }

    @Test fun onlyLatestSubmissionCanDisplayAnAnswer() = runBlocking {
        val helper=YukiSearch(this)
        val sent = mutableListOf<String>()
        helper.submit("a","site.ru",grant) { sent.add(it); "should never run" }
        helper.submit("a","мой запрос",grant.copy(allowedProvider=null)) { sent.add(it); "blocked" }
        helper.submit("a","первый запрос",grant) { sent.add(it); delay(1000); "late" }
        yield()
        helper.submit("b","новый запрос",grant) { sent.add(it); "готово" }
        yield()
        assertEquals(listOf("первый запрос","новый запрос"),sent)
        assertEquals(SearchNote("b","готово"),helper.note)
        helper.clear()
        assertNull(helper.note)
    }

    @Test fun errorsDoNotRevealProviderDetails() = runBlocking {
        val helper=YukiSearch(this)
        helper.submit("a","игры зимой",grant) { error("sensitive provider message") }
        yield()
        assertEquals(SearchNote("a",failed=true),helper.note)
    }

    @Test fun emotionCues() {
        assertEquals(Expression.ATTENTIVE,chatExpression("Мне грустно"))
        assertEquals(Expression.WARM,chatExpression("Спасибо!"))
        assertEquals(Expression.CURIOUS,chatExpression("Как работает браузер?"))
    }
}

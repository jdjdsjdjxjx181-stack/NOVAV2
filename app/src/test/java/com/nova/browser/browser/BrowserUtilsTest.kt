package com.nova.browser.browser

import org.junit.Assert.assertEquals
import org.junit.Test

class BrowserUtilsTest {
    @Test
    fun keepsExplicitHttpsAddress() {
        assertEquals(
            "https://example.com/path",
            BrowserUtils.resolveAddress("https://example.com/path", "Google")
        )
    }

    @Test
    fun keepsExplicitHttpAddress() {
        assertEquals(
            "http://example.com:8080/path",
            BrowserUtils.resolveAddress("http://example.com:8080/path", "Bing")
        )
    }

    @Test
    fun addsHttpsToDomain() {
        assertEquals("https://example.com", BrowserUtils.resolveAddress("example.com", "Bing"))
    }

    @Test
    fun addsHttpsToDomainWithPath() {
        assertEquals(
            "https://docs.example.com/guide/start",
            BrowserUtils.resolveAddress("docs.example.com/guide/start", "Google")
        )
    }

    @Test
    fun recognizesLocalhostAndPortsAsAddresses() {
        assertEquals("https://localhost", BrowserUtils.resolveAddress("localhost", "Google"))
        assertEquals("https://localhost:8080/app", BrowserUtils.resolveAddress("localhost:8080/app", "Google"))
    }

    @Test
    fun recognizesIpv4AndIpv6AddressesWithPorts() {
        assertEquals("https://192.168.1.25:3000", BrowserUtils.resolveAddress("192.168.1.25:3000", "Bing"))
        assertEquals("https://[::1]:8080", BrowserUtils.resolveAddress("[::1]:8080", "DuckDuckGo"))
    }

    @Test
    fun usesSelectedSearchEngine() {
        assertEquals(
            "https://www.google.com/search?q=hello+world",
            BrowserUtils.resolveAddress("hello world", "Google")
        )
        assertEquals(
            "https://www.bing.com/search?q=nova",
            BrowserUtils.resolveAddress("nova", "Bing")
        )
        assertEquals(
            "https://duckduckgo.com/?q=nova",
            BrowserUtils.resolveAddress("nova", "DuckDuckGo")
        )
    }

    @Test
    fun encodesCyrillicAndSpecialCharactersInSearchTerms() {
        assertEquals(
            "https://www.google.com/search?q=%D0%BF%D0%BE%D0%B8%D1%81%D0%BA+%26+NOVA%3F",
            BrowserUtils.resolveAddress("поиск & NOVA?", "Google")
        )
    }

    @Test
    fun emptySearchOpensSelectedEngineHome() {
        assertEquals("https://www.google.com", BrowserUtils.resolveAddress("   ", "Google"))
        assertEquals("https://www.bing.com", BrowserUtils.resolveAddress("", "Bing"))
        assertEquals("https://duckduckgo.com", BrowserUtils.resolveAddress("\t", "DuckDuckGo"))
    }

    @Test
    fun unknownSearchEngineFallsBackToDuckDuckGo() {
        assertEquals(
            "https://duckduckgo.com/?q=test",
            BrowserUtils.resolveAddress("test", "Unknown")
        )
    }
}

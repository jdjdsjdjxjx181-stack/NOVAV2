package com.nova.browser.briefing

import org.junit.Assert.*
import org.junit.Test

class BriefingTest {
    private val now = 1_800_000_000_000L
    private val a = Story("Открылась выставка современной живописи", "https://tass.ru/a", "Описание", "ТАСС", "Культура", now)

    @Test fun rollingWindowExcludesFutureAndExpired() {
        val expired = a.copy(published = now - 86400000L)
        assertTrue(selectNews(listOf(expired, a.copy(published = now+1)),now,Topic.ALL).isEmpty())
        assertEquals(1, selectNews(listOf(expired.copy(published = expired.published+1)),now,Topic.ALL).size)
    }
    @Test fun mergesHeadlinesAndTrackingLinks() {
        assertEquals(1,selectNews(listOf(a,a.copy(url="https://tass.ru/b",title=a.title.uppercase()+"!"),
            a.copy(url=a.url+"?utm=abc",title="Другая редакция")),now,Topic.ALL).size)
    }
    @Test fun filtersTopics() {
        assertTrue(selectNews(listOf(a),now,Topic.SPORT).isEmpty())
        assertEquals(Topic.SCIENCE,topic("Космос"))
    }
    @Test fun rssRejectsInvalidLinksAndDates() {
        fun rss(url:String, date:String) = "<rss><channel><item><title>A</title><link>$url</link><description>Summary.</description><pubDate>$date</pubDate></item></channel></rss>"
        val date = "Tue, 22 Dec 2026 08:06:19 +0300"
        assertEquals(1,parseFeed(rss(a.url,date),Feed.TASS).size)
        assertTrue(parseFeed(rss("https://tass.ru.invalid/a",date),Feed.TASS).isEmpty())
        assertTrue(parseFeed(rss(a.url,""),Feed.TASS).isEmpty())
    }
    @Test(expected = IllegalArgumentException::class)
    fun noDtd() { parseFeed("<!DOCTYPE rss><rss/>",Feed.TASS) }
    @Test fun onlyStableReleases() {
        assertNull(releaseVersion("[]"))
        assertEquals("v1.10.0",releaseVersion("""[{"tag_name":"v3","prerelease":true},{"tag_name":"v1.10.0"}]"""))
        assertEquals(true,isNewer("v1.10.0","1.9.9"))
        assertEquals(false,isNewer("1.0","1.0.0"))
        assertNull(isNewer("nightly","1.0.0"))
    }
}

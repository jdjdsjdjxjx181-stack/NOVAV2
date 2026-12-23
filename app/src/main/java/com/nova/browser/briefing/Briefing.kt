package com.nova.browser.briefing

import java.net.HttpURLConnection
import java.net.URI
import java.net.URLEncoder
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.xml.parsers.SAXParserFactory
import org.json.JSONObject
import org.xml.sax.Attributes
import org.xml.sax.helpers.DefaultHandler
import kotlin.math.roundToInt

data class Place(val name: String, val lat: Double, val lon: Double)
data class Hour(val time: LocalDateTime, val degrees: Int, val rain: Int?)
data class Day(val date: LocalDate, val min: Int, val max: Int, val code: Int, val rain: Int?)
data class Forecast(val time: LocalDateTime, val degrees: Int, val feels: Int, val code: Int,
                    val daylight: Boolean, val hours: List<Hour>, val days: List<Day>)
data class Story(val title: String, val url: String, val summary: String, val source: String,
                 val category: String, val published: Long)

enum class Feed(val label: String, val url: String, val domain: String) {
    TASS("ТАСС","https://tass.ru/rss/v2.xml","tass.ru"),
    INTERFAX("Интерфакс","https://www.interfax.ru/rss.asp","interfax.ru")
}

internal fun getText(url: String): String {
    val connection = URI(url).toURL().openConnection() as HttpURLConnection
    return try {
        connection.connectTimeout = 7000
        connection.readTimeout = 9000
        connection.setRequestProperty("User-Agent", "NOVA-Android/1.1")
        connection.useCaches = false
        check(connection.responseCode in 200..299)
        connection.inputStream.bufferedReader(Charsets.UTF_8).use { r ->
            val buf = CharArray(8192)
            buildString {
                while (true) {
                    val count = r.read(buf)
                    if (count < 0) break
                    check(length + count <= 2_000_000)
                    append(buf, 0, count)
                }
            }
        }
    } finally { connection.disconnect() }
}

internal fun findCities(query: String, language: String): List<Place> {
    val name = URLEncoder.encode(query.trim(), "UTF-8")
    val rows = JSONObject(getText("https://geocoding-api.open-meteo.com/v1/search?name=$name&count=6&language=$language")).optJSONArray("results") ?: return emptyList()
    return (0 until rows.length()).map {
        val row = rows.getJSONObject(it)
        Place(listOf(row.getString("name"), row.optString("admin1"), row.optString("country"))
            .filter(String::isNotBlank).distinct().joinToString(", "), row.getDouble("latitude"), row.getDouble("longitude"))
    }
}

internal fun forecastUrl(place: Place) =
    "https://api.open-meteo.com/v1/forecast?latitude=${place.lat}&longitude=${place.lon}" +
    "&current=temperature_2m,apparent_temperature,weather_code,is_day" +
    "&hourly=temperature_2m,precipitation_probability,weather_code" +
    "&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max,weather_code&timezone=auto&forecast_days=5"

internal fun parseForecast(raw: String): Forecast {
    val json = JSONObject(raw)
    val c = json.getJSONObject("current")
    val time = LocalDateTime.parse(c.getString("time"))
    val h = json.getJSONObject("hourly")
    val d = json.getJSONObject("daily")
    fun JSONObject.rain(field: String, index: Int) = optJSONArray(field)?.optInt(index, -1)?.takeIf { it in 0..100 }
    val start = time.withMinute(0).withSecond(0)
    val hours = (0 until h.getJSONArray("time").length()).asSequence().mapNotNull { i ->
        val at = LocalDateTime.parse(h.getJSONArray("time").getString(i))
        if (at < start || h.getJSONArray("temperature_2m").isNull(i)) null
        else Hour(at, h.getJSONArray("temperature_2m").getDouble(i).roundToInt(), h.rain("precipitation_probability", i))
    }.take(6).toList()
    val days = (0 until d.getJSONArray("time").length()).take(5).map { i ->
        Day(LocalDate.parse(d.getJSONArray("time").getString(i)),
            d.getJSONArray("temperature_2m_min").getDouble(i).roundToInt(),
            d.getJSONArray("temperature_2m_max").getDouble(i).roundToInt(),
            d.getJSONArray("weather_code").getInt(i), d.rain("precipitation_probability_max", i))
    }
    check(hours.isNotEmpty() && days.isNotEmpty())
    return Forecast(time, c.getDouble("temperature_2m").roundToInt(), c.getDouble("apparent_temperature").roundToInt(),
        c.getInt("weather_code"), c.getInt("is_day") == 1, hours, days)
}

internal enum class Topic(val ru: String, val en: String) {
    ALL("Все","All"), WORLD("Мир","World"), MONEY("Экономика","Business"),
    SCIENCE("Наука","Science"), SPORT("Спорт","Sport"), SOCIETY("Общество","Society")
}

internal fun topic(name: String): Topic = when {
    name.contains("мире",true) || name.contains("политик",true) -> Topic.WORLD
    name.contains("эконом",true) || name.contains("бизнес",true) -> Topic.MONEY
    name.contains("наук",true) || name.contains("космос",true) || name.contains("техн",true) -> Topic.SCIENCE
    name.contains("спорт",true) -> Topic.SPORT
    else -> Topic.SOCIETY
}

private val tags = Regex("<[^>]+>")
private val spaces = Regex("\\s+")
private fun clean(s: String) = s.replace(tags," ").replace("&nbsp;", " ").replace("&quot;","\"")
    .replace("&amp;","&").replace(spaces," ").trim()

internal fun parseFeed(xml: String, feed: Feed): List<Story> {
    require(!xml.contains("<!DOCTYPE", true) && !xml.contains("<!ENTITY",true))
    val stories = mutableListOf<Story>()
    var channel = false
    val parser = SAXParserFactory.newInstance().newSAXParser()
    parser.parse(xml.byteInputStream(), object : DefaultHandler() {
        var item: MutableMap<String,String>? = null
        val buffer = StringBuilder()
        override fun startElement(uri: String, local: String, q: String, attrs: Attributes) {
            if (q == "channel") channel = true
            if (q == "item") item = mutableMapOf()
            buffer.setLength(0)
        }
        override fun characters(ch: CharArray, start: Int, length: Int) { buffer.append(ch,start,length) }
        override fun endElement(uri: String, local: String, q: String) {
            val fields = item ?: return
            if (q != "item") {
                if (q !in fields) fields[q] = clean(buffer.toString())
                return
            }
            item = null
            val title = fields["title"]?.takeIf(String::isNotBlank) ?: return
            val url = fields["link"] ?: return
            val link = runCatching { URI(url) }.getOrNull() ?: return
            val host = link.host?.lowercase() ?: return
            if (link.scheme != "https" || (host != feed.domain && !host.endsWith("." + feed.domain))) return
            val date = runCatching {
                ZonedDateTime.parse(fields["pubDate"], DateTimeFormatter.RFC_1123_DATE_TIME).toInstant().toEpochMilli()
            }.getOrNull() ?: return
            val description = fields["description"].orEmpty().split(Regex("(?<=[.!?]) +"), limit = 3)
                .take(2).joinToString(" ")
            if (description.isNotBlank()) stories.add(Story(title,url,description,feed.label,fields["category"].orEmpty(),date))
        }
    })
    check(channel)
    return stories
}

private val token = Regex("[\\p{L}\\p{N}]+")
internal fun selectNews(rows: List<Story>, now: Long, filter: Topic): List<Story> {
    val seen = mutableSetOf<String>()
    val groups = mutableListOf<Pair<Story, Set<String>>>()
    val covered = mutableSetOf<Story>()
    rows.filter { it.published in (now - 86_400_000L + 1)..now && (filter == Topic.ALL || topic(it.category) == filter) }
        .sortedByDescending { it.published }.forEach { story ->
            if (!seen.add(story.url.substringBefore('?').substringBefore('#'))) return@forEach
            val words = token.findAll(story.title.lowercase(Locale.ROOT).replace('ё','е'))
                .map { it.value }.filter { it.length > 2 || it.first().isDigit() }.toSet()
            val match = groups.firstOrNull { (_, old) ->
                words.isNotEmpty() && words.intersect(old).size * 4 >= maxOf(words.size,old.size) * 3
            }
            if (match == null) groups.add(story to words)
            else if (match.first.source != story.source) covered.add(match.first)
        }
    // Prefer multi-source stories, then interleave topics, keeping the newest first within each tier.
    val topics = mutableSetOf<Topic>()
    return groups.map { it.first }.sortedByDescending { it in covered }
        .partition { topics.add(topic(it.category)) }.let { it.first + it.second }
}

internal fun releaseVersion(json: String): String? {
    val rows = org.json.JSONArray(json)
    for (i in 0 until rows.length()) {
        val row = rows.getJSONObject(i)
        if (!row.optBoolean("draft") && !row.optBoolean("prerelease")) return row.getString("tag_name")
    }
    return null
}

internal fun isNewer(remote: String, local: String): Boolean? {
    fun parts(value: String): List<Int>? {
        val pieces = value.trim().removePrefix("v").split('.')
        if (pieces.size !in 2..3) return null
        return pieces.map { it.toIntOrNull()?.takeIf { n -> n >= 0 } ?: return null }
    }
    val a = parts(remote) ?: return null
    val b = parts(local) ?: return null
    for (i in 0..2) {
        val x = a.getOrElse(i) { 0 }
        val y = b.getOrElse(i) { 0 }
        if (x != y) return x > y
    }
    return false
}

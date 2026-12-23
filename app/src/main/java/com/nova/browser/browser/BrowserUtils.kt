package com.nova.browser.browser

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object BrowserUtils {
    /** Shared decision for navigation and opt-in search assistance. Null means a search, never a URL. */
    internal fun directAddress(input: String): String? {
        val value = input.trim()
        if (value.startsWith("https://", true) || value.startsWith("http://", true)) return value

        val isLocalAddress = value.matches(
            Regex("(?i)^localhost(?::[0-9]{1,5})?(?:[/?#].*)?$")
        ) || value.matches(
            Regex("^(?:[0-9]{1,3}\\.){3}[0-9]{1,3}(?::[0-9]{1,5})?(?:[/?#].*)?$")
        ) || value.matches(
            Regex("^\\[[0-9a-fA-F:]+\\](?::[0-9]{1,5})?(?:[/?#].*)?$")
        )
        if (isLocalAddress) return "http://$value"

        val looksLikeDomain = value.matches(
            Regex("(?i)^(?:[a-z0-9-]+\\.)+[a-z0-9-]+(?::[0-9]{1,5})?(?:[/?#].*)?$")
        )
        if (looksLikeDomain) return "https://$value"

        return null
    }

    fun resolveAddress(input: String, engine: String): String {
        val value = input.trim()
        if (value.isEmpty()) return homeUrl(engine)
        directAddress(value)?.let { return it }
        val query = URLEncoder.encode(value, StandardCharsets.UTF_8.name())
        return when (engine.lowercase()) {
            "google" -> "https://www.google.com/search?q=$query"
            "bing" -> "https://www.bing.com/search?q=$query"
            else -> "https://duckduckgo.com/?q=$query"
        }
    }

    fun homeUrl(engine: String): String = when (engine.lowercase()) {
        "google" -> "https://www.google.com"
        "bing" -> "https://www.bing.com"
        else -> "https://duckduckgo.com"
    }
}

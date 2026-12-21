package com.nova.browser.ui

/**
 * Returns a prefix by Unicode code points rather than UTF-16 code units,
 * so emoji and supplementary characters are never revealed as broken halves.
 */
internal fun codePointPrefix(text: String, visibleCodePoints: Int): String {
    val total = text.codePointCount(0, text.length)
    val safeCount = visibleCodePoints.coerceIn(0, total)
    return text.substring(0, text.offsetByCodePoints(0, safeCount))
}

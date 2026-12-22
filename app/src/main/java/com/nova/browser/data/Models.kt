package com.nova.browser.data

import java.util.UUID

data class NovaPreferences(
    val theme: String = "dark",
    val accentHex: String = "#00E5FF",
    val panelAlpha: Float = 0.58f,
    val cornerRadius: Float = 22f,
    val uiScale: Float = 1f,
    val iconAlpha: Float = 1f,
    val wallpaperUri: String? = null,
    val searchEngine: String = "DuckDuckGo",
    val provider: String = "DeepSeek",
    val model: String = "deepseek-flash",
    val language: String = "ru",
    val startPage: String = "nova",
    val backHome: Boolean = true,
    val saveHistory: Boolean = true,
    val animations: Boolean = true,
    val yukiMotion: Boolean = true,
    val showWeather: Boolean = true,
    val showNews: Boolean = true,
    val showSites: Boolean = true,
    val locationName: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val newsSource: String = "ALL",
    val newsTopic: String = "ALL",
    val refreshMinutes: Int = 30,
    val assistantId: String = "yuki"
)

data class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Новая вкладка",
    val url: String = "about:blank"
)

data class HistoryEntry(
    val url: String,
    val title: String,
    val visitedAt: Long = System.currentTimeMillis()
)

data class Bookmark(
    val url: String,
    val title: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class ChatMessage(
    val role: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis(),
    val localArchive: Boolean = false
)

data class AssistantProfile(
    val id: String,
    val name: String,
    val personality: String,
    val style: String,
    val avatarColor: String = "#A78BFA",
    val avatarUri: String? = null,
    val provider: String = "",
    val model: String = "",
    val isBuiltIn: Boolean = false,
    val typingSpeedMs: Int = 22,
    val mouthAnimationEnabled: Boolean = true,
    val mouthX: Float = 0.5f,
    val mouthY: Float = 0.58f,
    val replyTextHex: String = "#F5F1FF",
    val apiEnabled: Boolean = false
)

/** Enable API mode only after the selected provider accepts the key and returns models. */
internal fun AssistantProfile.withValidatedApiConnection(
    provider: String,
    availableModels: List<String>
): AssistantProfile {
    val cleanProvider = provider.trim()
    require(cleanProvider.isNotEmpty()) { "Не выбран ИИ-провайдер." }
    val validModels = availableModels.map(String::trim).filter(String::isNotBlank).distinct()
    require(validModels.isNotEmpty()) { "Провайдер не вернул доступных моделей." }
    val selectedModel = validModels.firstOrNull { it == model } ?: validModels.first()
    return copy(provider = cleanProvider, model = selectedModel, apiEnabled = true)
}

/** Stable, collision-resistant SharedPreferences namespace for one assistant's chat. */
internal fun assistantChatStorageKey(assistantId: String): String {
    val safeId = assistantId.trim().ifBlank { "yuki" }
    val encoded = java.util.Base64.getUrlEncoder().withoutPadding()
        .encodeToString(safeId.toByteArray(Charsets.UTF_8))
    return "chat_$encoded"
}

val DefaultYuki = AssistantProfile(
    id = "yuki",
    name = "Юки",
    personality = "Жёсткая цундере: холодная, дерзкая и немного высокомерная. Резко реагирует на глупости, язвит и поддразнивает, но не унижает по-настоящему и не проявляет злобы. Заботу маскирует раздражением, не признаёт её напрямую. При этом всегда старается дать точный, полезный и понятный ответ.",
    style = "Русский язык. Уверенные короткие реплики, сухой сарказм, колкие замечания и редкие характерные фразы вроде «Хмпф» и «Не делай неправильных выводов». Сначала может звучать резко, затем даёт полноценный ответ. Не превращает каждый ответ в одинаковую сценку и не жертвует точностью ради образа.",
    avatarColor = "#B69CFF",
    isBuiltIn = true,
    typingSpeedMs = 22,
    mouthAnimationEnabled = true,
    mouthX = 0.53125f,
    mouthY = 0.4375f,
    replyTextHex = "#F5F1FF",
    apiEnabled = false
)

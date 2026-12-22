package com.nova.browser.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Small local store for NOVA's non-secret settings and user data. */
class NovaStore(context: Context) {
    private val prefs = context.getSharedPreferences("nova_local_store", Context.MODE_PRIVATE)

    fun loadPreferences(): NovaPreferences {
        val json = prefs.getString(KEY_SETTINGS, null)?.let(::runCatchingJson) ?: return NovaPreferences()
        val visualVersion = prefs.getInt(KEY_VISUAL_VERSION, 0)
        val storedPanelAlpha = json.optDouble("panelAlpha", 0.58).toFloat().coerceIn(0.05f, 1f)
        // Upgrade the old stock opacity once; preserve any custom transparency
        // value that the user deliberately selected.
        val migratedPanelAlpha = when {
            visualVersion < 1 && storedPanelAlpha >= 0.86f -> 0.58f
            visualVersion < 2 && kotlin.math.abs(storedPanelAlpha - 0.72f) < 0.005f -> 0.58f
            else -> storedPanelAlpha
        }
        if (visualVersion < 2) {
            prefs.edit().putInt(KEY_VISUAL_VERSION, 2).apply()
        }
        return NovaPreferences(
            theme = json.optString("theme", "dark"),
            accentHex = json.optString("accentHex", "#00E5FF"),
            panelAlpha = migratedPanelAlpha,
            cornerRadius = json.optDouble("cornerRadius", 22.0).toFloat().coerceIn(8f, 36f),
            uiScale = json.optDouble("uiScale", 1.0).toFloat().coerceIn(0.85f, 1.15f),
            iconAlpha = json.optDouble("iconAlpha", 1.0).toFloat().coerceIn(0.05f, 1f),
            wallpaperUri = json.optString("wallpaperUri").takeIf { it.isNotBlank() && it != "null" },
            searchEngine = json.optString("searchEngine", "DuckDuckGo"),
            provider = json.optString("provider", "DeepSeek"),
            model = json.optString("model", "deepseek-flash"),
            language = json.optString("language", "ru"),
            startPage = json.optString("startPage", "nova"),
            backHome = json.optBoolean("backHome", true),
            saveHistory = json.optBoolean("saveHistory", true),
            animations = json.optBoolean("animations", true),
            yukiMotion = json.optBoolean("yukiMotion", true),
            showWeather = json.optBoolean("showWeather", true),
            showNews = json.optBoolean("showNews", true),
            showSites = json.optBoolean("showSites", true),
            locationName = json.optString("locationName", ""),
            latitude = json.optDouble("latitude", 0.0),
            longitude = json.optDouble("longitude", 0.0),
            newsSource = json.optString("newsSource", "ALL"),
            newsTopic = json.optString("newsTopic", "ALL"),
            refreshMinutes = json.optInt("refreshMinutes", 30),
            assistantId = json.optString("assistantId", "yuki")
        )
    }

    fun savePreferences(value: NovaPreferences) {
        val json = JSONObject()
            .put("theme", value.theme)
            .put("accentHex", value.accentHex)
            .put("panelAlpha", value.panelAlpha.toDouble())
            .put("cornerRadius", value.cornerRadius.toDouble())
            .put("uiScale", value.uiScale.toDouble())
            .put("iconAlpha", value.iconAlpha.toDouble())
            .put("wallpaperUri", value.wallpaperUri)
            .put("searchEngine", value.searchEngine)
            .put("provider", value.provider)
            .put("model", value.model)
            .put("language", value.language)
            .put("startPage", value.startPage)
            .put("backHome", value.backHome)
            .put("saveHistory", value.saveHistory)
            .put("animations", value.animations)
            .put("yukiMotion", value.yukiMotion)
            .put("showWeather", value.showWeather)
            .put("showNews", value.showNews)
            .put("showSites", value.showSites)
            .put("locationName", value.locationName)
            .put("latitude", value.latitude)
            .put("longitude", value.longitude)
            .put("newsSource", value.newsSource)
            .put("newsTopic", value.newsTopic)
            .put("refreshMinutes", value.refreshMinutes)
            .put("assistantId", value.assistantId)
        prefs.edit().putString(KEY_SETTINGS, json.toString()).apply()
    }

    fun resetPreferences() {
        prefs.edit().remove(KEY_SETTINGS).apply()
    }

    fun loadHistory(): List<HistoryEntry> = readArray(KEY_HISTORY) { item ->
        HistoryEntry(
            url = item.optString("url"),
            title = item.optString("title", item.optString("url")),
            visitedAt = item.optLong("visitedAt", System.currentTimeMillis())
        )
    }.filter { it.url.isNotBlank() }

    fun addHistory(entry: HistoryEntry) {
        val history = loadHistory().toMutableList()
        history.removeAll { it.url == entry.url }
        history.add(0, entry)
        writeArray(KEY_HISTORY, history.take(500).map {
            JSONObject().put("url", it.url).put("title", it.title).put("visitedAt", it.visitedAt)
        })
    }

    fun clearHistory() = prefs.edit().remove(KEY_HISTORY).apply()

    fun loadBookmarks(): List<Bookmark> = readArray(KEY_BOOKMARKS) { item ->
        Bookmark(
            url = item.optString("url"),
            title = item.optString("title", item.optString("url")),
            createdAt = item.optLong("createdAt", System.currentTimeMillis())
        )
    }.filter { it.url.isNotBlank() }

    fun addBookmark(bookmark: Bookmark) {
        val items = loadBookmarks().toMutableList()
        items.removeAll { it.url == bookmark.url }
        items.add(0, bookmark)
        writeArray(KEY_BOOKMARKS, items.map {
            JSONObject().put("url", it.url).put("title", it.title).put("createdAt", it.createdAt)
        })
    }

    fun removeBookmark(url: String) {
        writeArray(KEY_BOOKMARKS, loadBookmarks().filterNot { it.url == url }.map {
            JSONObject().put("url", it.url).put("title", it.title).put("createdAt", it.createdAt)
        })
    }

    /**
     * Each assistant owns a separate persisted conversation. The old unscoped chat
     * is migrated to Yuki only so existing conversations are not lost or exposed
     * to newly-created assistants.
     */
    fun loadChat(assistantId: String): List<ChatMessage> {
        val key = chatKey(assistantId)
        var source = prefs.getString(key, null)
        if (source == null && assistantId == "yuki") {
            source = prefs.getString(KEY_CHAT, null)
            if (source != null) {
                prefs.edit().putString(key, source).remove(KEY_CHAT).apply()
            }
        }
        val array = source?.let { runCatching { JSONArray(it) }.getOrNull() } ?: return emptyList()
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val message = runCatching {
                    ChatMessage(
                        role = item.optString("role", "assistant"),
                        text = item.optString("text"),
                        localArchive = item.optBoolean("localArchive",false),
                        createdAt = item.optLong("createdAt", System.currentTimeMillis())
                    )
                }.getOrNull()
                if (message != null && message.text.isNotBlank()) add(message)
            }
        }
    }

    /** Backward-compatible accessors keep older internal call sites safe. */
    fun loadChat(): List<ChatMessage> = loadChat("yuki")

    fun saveChat(assistantId: String, messages: List<ChatMessage>) {
        writeArray(chatKey(assistantId), messages.map {
            JSONObject().put("role", it.role).put("text", it.text).put("localArchive",it.localArchive).put("createdAt", it.createdAt)
        })
    }

    fun saveChat(messages: List<ChatMessage>) = saveChat("yuki", messages)

    fun clearChat(assistantId: String) = prefs.edit().remove(chatKey(assistantId)).apply()

    fun clearChat() = clearChat("yuki")

    fun loadAssistants(
        defaultProvider: String = "DeepSeek",
        defaultModel: String = "deepseek-flash",
        apiKeyAvailable: (String) -> Boolean = { false }
    ): List<AssistantProfile> {
        val loaded = readArray(KEY_ASSISTANTS) { item ->
            val provider = item.optString("provider").takeIf { it.isNotBlank() } ?: defaultProvider
            AssistantProfile(
                id = item.optString("id"),
                name = item.optString("name"),
                personality = item.optString("personality"),
                style = item.optString("style"),
                avatarColor = item.optString("avatarColor", "#8B5CF6"),
                avatarUri = item.optString("avatarUri").takeIf { it.isNotBlank() && it != "null" },
                provider = provider,
                model = item.optString("model").takeIf { it.isNotBlank() } ?: defaultModel,
                isBuiltIn = false,
                typingSpeedMs = item.optInt("typingSpeedMs", 22).coerceIn(10, 70),
                mouthAnimationEnabled = item.optBoolean("mouthAnimationEnabled", true),
                mouthX = item.optDouble("mouthX", 0.5).toFloat().coerceIn(0.05f, 0.95f),
                mouthY = item.optDouble("mouthY", 0.58).toFloat().coerceIn(0.05f, 0.95f),
                replyTextHex = item.optString("replyTextHex", "#F5F1FF").takeIf { it.matches(Regex("^#[0-9A-Fa-f]{6}$")) } ?: "#F5F1FF",
                apiEnabled = item.optBoolean("apiEnabled", apiKeyAvailable(provider))
            )
        }.filter { it.id.isNotBlank() && it.name.isNotBlank() }
        // One-time migration: freeze the old global provider/model as this profile's
        // initial settings so later changes to defaults do not affect existing assistants.
        if (loaded.any { it.provider.isNotBlank() && it.model.isNotBlank() }) {
            saveAssistants(loaded)
        }
        return loaded
    }

    fun saveAssistants(assistants: List<AssistantProfile>) {
        writeArray(KEY_ASSISTANTS, assistants.filterNot { it.isBuiltIn }.map(::assistantToJson))
    }

    fun loadYukiProfile(
        defaultProvider: String = "DeepSeek",
        defaultModel: String = "deepseek-flash",
        apiKeyAvailable: (String) -> Boolean = { false }
    ): AssistantProfile {
        val stored = prefs.getString(KEY_YUKI_PROFILE, null)
            ?.let(::runCatchingJson)
        if (stored == null) {
            return DefaultYuki.copy(
                provider = defaultProvider,
                model = defaultModel,
                apiEnabled = apiKeyAvailable(defaultProvider)
            ).also(::saveYukiProfile)
        }
        val legacyPersonality = "Язвительная, остроумная и немного высокомерная, но без злобы. Любит короткие точные ответы, иногда подшучивает, не унижает собеседника и всегда старается быть полезной."
        val legacyStyle = "Разговорный русский язык, лёгкий сарказм, ясные объяснения и дружелюбный тон."
        val storedProvider = stored.optString("provider").takeIf { it.isNotBlank() } ?: defaultProvider
        val profile = AssistantProfile(
            id = "yuki",
            name = stored.optString("name", DefaultYuki.name),
            personality = stored.optString("personality", DefaultYuki.personality).let {
                if (it == legacyPersonality) DefaultYuki.personality else it
            },
            style = stored.optString("style", DefaultYuki.style).let {
                if (it == legacyStyle) DefaultYuki.style else it
            },
            avatarColor = stored.optString("avatarColor", DefaultYuki.avatarColor),
            avatarUri = stored.optString("avatarUri").takeIf { it.isNotBlank() && it != "null" },
            provider = storedProvider,
            model = stored.optString("model").takeIf { it.isNotBlank() } ?: defaultModel,
            isBuiltIn = true,
            typingSpeedMs = stored.optInt("typingSpeedMs", DefaultYuki.typingSpeedMs).coerceIn(10, 70),
            mouthAnimationEnabled = stored.optBoolean("mouthAnimationEnabled", DefaultYuki.mouthAnimationEnabled),
            mouthX = DefaultYuki.mouthX,
            mouthY = DefaultYuki.mouthY,
            replyTextHex = stored.optString("replyTextHex", DefaultYuki.replyTextHex).takeIf { it.matches(Regex("^#[0-9A-Fa-f]{6}$")) } ?: DefaultYuki.replyTextHex,
            apiEnabled = stored.optBoolean("apiEnabled", apiKeyAvailable(storedProvider))
        )
        // Upgrade only the shipped legacy defaults. Preserve any custom Yuki persona.
        if (profile.personality != stored.optString("personality") ||
            profile.style != stored.optString("style")) {
            saveYukiProfile(profile)
        }
        return profile
    }

    fun saveYukiProfile(profile: AssistantProfile) {
        prefs.edit().putString(KEY_YUKI_PROFILE, assistantToJson(profile).toString()).apply()
    }

    private fun assistantToJson(profile: AssistantProfile): JSONObject = JSONObject()
        .put("id", profile.id)
        .put("name", profile.name)
        .put("personality", profile.personality)
        .put("style", profile.style)
        .put("avatarColor", profile.avatarColor)
        .put("avatarUri", profile.avatarUri)
        .put("provider", profile.provider)
        .put("model", profile.model)
        .put("typingSpeedMs", profile.typingSpeedMs.coerceIn(10, 70))
        .put("mouthAnimationEnabled", profile.mouthAnimationEnabled)
        .put("mouthX", profile.mouthX.coerceIn(0.05f, 0.95f).toDouble())
        .put("mouthY", profile.mouthY.coerceIn(0.05f, 0.95f).toDouble())
        .put("replyTextHex", profile.replyTextHex.takeIf { it.matches(Regex("^#[0-9A-Fa-f]{6}$")) } ?: "#F5F1FF")
        .put("apiEnabled", profile.apiEnabled)

    private fun chatKey(assistantId: String): String = assistantChatStorageKey(assistantId)

    private fun <T> readArray(key: String, mapper: (JSONObject) -> T): List<T> {
        val source = prefs.getString(key, null) ?: return emptyList()
        val array = runCatching { JSONArray(source) }.getOrNull() ?: return emptyList()
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                runCatching { mapper(item) }.getOrNull()?.let { mapped -> add(mapped) }
            }
        }
    }

    private fun writeArray(key: String, items: List<JSONObject>) {
        val array = JSONArray()
        items.forEach { item -> array.put(item) }
        prefs.edit().putString(key, array.toString()).apply()
    }

    private fun runCatchingJson(source: String): JSONObject? = runCatching { JSONObject(source) }.getOrNull()

    private companion object {
        const val KEY_SETTINGS = "settings"
        const val KEY_HISTORY = "history"
        const val KEY_BOOKMARKS = "bookmarks"
        const val KEY_CHAT = "chat" // legacy single-chat key, migrated to Yuki
        const val KEY_ASSISTANTS = "assistants"
        const val KEY_YUKI_PROFILE = "yuki_profile"
        const val KEY_VISUAL_VERSION = "visual_version"
    }
}

package com.nova.browser.ui
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.ExperimentalMaterial3Api
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import com.nova.browser.R
import com.nova.browser.ai.AiClient
import com.nova.browser.ai.OfflineAssistantReplies
import com.nova.browser.browser.BrowserUtils
import com.nova.browser.data.AssistantProfile
import com.nova.browser.data.Bookmark
import com.nova.browser.data.BrowserTab
import com.nova.browser.data.ChatMessage
import com.nova.browser.data.HistoryEntry
import com.nova.browser.data.NovaPreferences
import com.nova.browser.data.NovaStore
import com.nova.browser.data.withValidatedApiConnection
import com.nova.browser.security.SecretsStore
import java.util.UUID

private enum class NovaPage(val title: String) {
    Browser("Браузер"), Yuki("Юки"), Library("Библиотека"), Assistants("Помощники"), Settings("Настройки"), Tetris("Тетрис")
}

@Composable
fun NovaApp() {
    val context = LocalContext.current
    val store = remember { NovaStore(context) }
    val secrets = remember { SecretsStore(context) }
    val scope = rememberCoroutineScope()

    var preferences by remember { mutableStateOf(store.loadPreferences()) }
    var page by remember { mutableStateOf(NovaPage.Browser) }
    var connectionAssistantId by remember { mutableStateOf<String?>(null) }
    var showWelcomeOverlay by remember { mutableStateOf(true) }
    var tabs by remember { mutableStateOf(listOf(BrowserTab())) }
    var activeTabId by remember { mutableStateOf(tabs.first().id) }
    val webViews = remember { mutableStateMapOf<String, WebView>() }
    var history by remember { mutableStateOf(store.loadHistory()) }
    var bookmarks by remember { mutableStateOf(store.loadBookmarks()) }
    var yukiProfile by remember { mutableStateOf(store.loadYukiProfile(preferences.provider, preferences.model) { !secrets.read(it, "yuki").isNullOrBlank() }) }
    var assistants by remember { mutableStateOf(store.loadAssistants(preferences.provider, preferences.model) { false }) }
    val assistantChats = remember {
        mutableStateMapOf(preferences.assistantId to store.loadChat(preferences.assistantId))
    }
    var sendingAssistantIds by remember { mutableStateOf(emptySet<String>()) }
    var validatingApiAssistantIds by remember { mutableStateOf(emptySet<String>()) }
    val chatErrors = remember { mutableStateMapOf<String, String>() }
    val streamingAssistantTexts = remember { mutableStateMapOf<String, String>() }
    val streamingAssistantComplete = remember { mutableStateMapOf<String, Boolean>() }
    val streamedReplyTimestamps = remember { mutableStateMapOf<String, Long>() }

    val activeTab = tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()
    val allAssistants = listOf(yukiProfile) + assistants
    val activeAssistant = allAssistants.firstOrNull { it.id == preferences.assistantId } ?: yukiProfile
    val activeProvider = activeAssistant.provider.ifBlank { preferences.provider }
    val activeModel = activeAssistant.model.ifBlank { preferences.model }
    val activeOfflineMode = !activeAssistant.apiEnabled
    val activeApiKeyAvailable = !secrets.read(activeProvider, activeAssistant.id).isNullOrBlank()
    val activeChat = assistantChats[activeAssistant.id].orEmpty()
    val activeAssistantSending = activeAssistant.id in sendingAssistantIds
    val activeChatError = chatErrors[activeAssistant.id]

    fun updatePreferences(next: NovaPreferences) {
        preferences = next
        store.savePreferences(next)
    }

    fun updateTab(id: String, transform: (BrowserTab) -> BrowserTab) {
        tabs = tabs.map { if (it.id == id) transform(it) else it }
    }

    fun openNewTab(url: String = "about:blank") {
        val tab = BrowserTab(url = url, title = "Новая вкладка")
        tabs = tabs + tab
        activeTabId = tab.id
        page = NovaPage.Browser
    }

    fun navigate(url: String) {
        if (url.isBlank() || url.equals("about:blank", ignoreCase = true)) {
            webViews[activeTabId]?.let { view ->
                view.stopLoading()
                view.loadUrl("about:blank")
            }
            updateTab(activeTabId) { it.copy(url = "about:blank", title = "Новая вкладка") }
            page = NovaPage.Browser
            return
        }
        val resolved = BrowserUtils.resolveAddress(url, preferences.searchEngine)
        updateTab(activeTabId) { it.copy(url = resolved, title = "Загрузка…") }
        page = NovaPage.Browser
    }

    fun closeTab(tabId: String) {
        webViews.remove(tabId)?.let { view ->
            runCatching {
                view.stopLoading()
                view.loadUrl("about:blank")
                view.clearHistory()
                view.removeAllViews()
                view.destroy()
            }
        }
        val remaining = tabs.filterNot { it.id == tabId }
        if (remaining.isEmpty()) {
            val replacement = BrowserTab(url = "about:blank")
            tabs = listOf(replacement)
            activeTabId = replacement.id
        } else {
            tabs = remaining
            if (activeTabId == tabId) activeTabId = remaining.last().id
        }
    }

    fun addCurrentBookmark() {
        val url = activeTab.url
        if (url.startsWith("http://") || url.startsWith("https://")) {
            store.addBookmark(Bookmark(url = url, title = activeTab.title.ifBlank { url }))
            bookmarks = store.loadBookmarks()
        }
    }

    fun ensureAssistantChat(assistantId: String) {
        if (assistantId !in assistantChats) {
            assistantChats[assistantId] = store.loadChat(assistantId)
        }
    }

    fun sendChatMessage(raw: String) {
        val message = raw.trim()
        val targetAssistant = activeAssistant
        val assistantId = targetAssistant.id
        if (message.isEmpty() || assistantId in sendingAssistantIds) return

        val provider = targetAssistant.provider.ifBlank { preferences.provider }
        val model = targetAssistant.model.ifBlank { preferences.model }
        val previous = assistantChats[assistantId] ?: store.loadChat(assistantId)
        val userMessage = ChatMessage(role = "user", text = message)
        val updatedMessages = previous + userMessage
        assistantChats[assistantId] = updatedMessages
        store.saveChat(assistantId, updatedMessages)
        chatErrors.remove(assistantId)
        streamingAssistantTexts.remove(assistantId)
        streamingAssistantComplete.remove(assistantId)
        streamedReplyTimestamps.remove(assistantId)
        sendingAssistantIds = sendingAssistantIds + assistantId

        scope.launch {
            try {
                val reply = if (!targetAssistant.apiEnabled) {
                    OfflineAssistantReplies.reply(targetAssistant, message)
                } else {
                    val apiKey = secrets.read(provider, assistantId)?.takeIf { it.isNotBlank() }
                        ?: throw IllegalStateException("API-режим включён, но ключ для $provider не найден. Добавь и проверь ключ в настройках или переключись в офлайн-режим.")
                    val systemPrompt = "Ты — " + targetAssistant.name +
                        ". Характер: " + targetAssistant.personality +
                        "\nСтиль общения: " + targetAssistant.style +
                        "\nВсегда соблюдай характер этого помощника, но отвечай безопасно, точно и по делу. Не выдумывай факты. Пользователь общается на русском языке."
                    val streamed = StringBuilder()
                    var lastPublishedAt = 0L
                    try {
                        AiClient.replyStreaming(
                            provider = provider,
                            model = model,
                            apiKey = apiKey,
                            systemPrompt = systemPrompt,
                            previousMessages = previous.takeLast(16).map { it.role to it.text },
                            userMessage = message
                        ) { chunk ->
                            streamed.append(chunk)
                            val now = System.currentTimeMillis()
                            if (now - lastPublishedAt >= 40L) {
                                streamingAssistantTexts[assistantId] = streamed.toString()
                                lastPublishedAt = now
                            }
                        }
                        if (streamed.isNotEmpty()) {
                            streamingAssistantTexts[assistantId] = streamed.toString()
                        }
                        streamed.toString()
                    } catch (streamError: Exception) {
                        if (streamed.isNotEmpty()) {
                            streamingAssistantTexts[assistantId] = streamed.toString()
                            streamed.toString()
                        } else AiClient.reply(
                            provider = provider,
                            model = model,
                            apiKey = apiKey,
                            systemPrompt = systemPrompt,
                            previousMessages = previous.takeLast(16).map { it.role to it.text },
                            userMessage = message
                        )
                    }
                }
                if (reply.isBlank()) throw IllegalStateException("ИИ вернул пустой ответ.")
                val createdAt = System.currentTimeMillis()
                if (streamingAssistantTexts[assistantId].orEmpty().isNotBlank()) {
                    streamedReplyTimestamps[assistantId] = createdAt
                    streamingAssistantComplete[assistantId] = true
                }
                val completedMessages = (assistantChats[assistantId] ?: updatedMessages) +
                    ChatMessage(role = "assistant", text = reply, createdAt = createdAt)
                assistantChats[assistantId] = completedMessages
                store.saveChat(assistantId, completedMessages)
            } catch (error: Exception) {
                chatErrors[assistantId] = error.message
                    ?: "Не удалось получить ответ от ИИ. Проверь подключение и настройки."
            } finally {
                if (streamingAssistantTexts[assistantId].isNullOrBlank()) {
                    streamingAssistantTexts.remove(assistantId)
                    streamingAssistantComplete.remove(assistantId)
                }
                sendingAssistantIds = sendingAssistantIds - assistantId
            }
        }
    }
    fun saveAssistantProfile(updated: AssistantProfile) {
        if (updated.id == "yuki") {
            yukiProfile = updated
            store.saveYukiProfile(updated)
        } else {
            assistants = assistants.filterNot { it.id == updated.id } + updated
            store.saveAssistants(assistants)
        }
    }

    fun setAssistantApiMode(assistantId: String, enabled: Boolean) {
        val profile = (listOf(yukiProfile) + assistants).firstOrNull { it.id == assistantId } ?: return
        if (!enabled) {
            saveAssistantProfile(profile.copy(apiEnabled = false))
            chatErrors.remove(assistantId)
            return
        }
        val provider = profile.provider.ifBlank { preferences.provider }
        val apiKey = secrets.read(provider, assistantId)?.takeIf { it.isNotBlank() }
        if (apiKey == null) {
            chatErrors[assistantId] = "Не удалось включить API: ключ для $provider отсутствует. Добавь и проверь его в настройках NOVA."
            return
        }
        if (assistantId in validatingApiAssistantIds) return
        validatingApiAssistantIds = validatingApiAssistantIds + assistantId
        chatErrors.remove(assistantId)
        scope.launch {
            try {
                val availableModels = AiClient.listModels(provider, apiKey)
                if (availableModels.isEmpty()) throw IllegalStateException("Провайдер не вернул список доступных моделей.")
                val currentProfile = (listOf(yukiProfile) + assistants).firstOrNull { it.id == assistantId }
                    ?: throw IllegalStateException("Помощник больше не существует.")
                val currentProvider = currentProfile.provider.ifBlank { preferences.provider }
                if (!currentProvider.equals(provider, ignoreCase = true)) {
                    throw IllegalStateException("Провайдер помощника изменился во время проверки. Повтори включение API.")
                }
                saveAssistantProfile(currentProfile.withValidatedApiConnection(provider, availableModels))
                chatErrors.remove(assistantId)
            } catch (error: Exception) {
                chatErrors[assistantId] = "Не удалось включить API: " + (error.message ?: "проверь ключ и подключение.")
            } finally {
                validatingApiAssistantIds = validatingApiAssistantIds - assistantId
            }
        }
    }

    fun addLocalPhrase(assistant: AssistantProfile) {
        val message = ChatMessage(role = "assistant", text = OfflineAssistantReplies.quickPhrase(assistant))
        val updated = (assistantChats[assistant.id] ?: store.loadChat(assistant.id)) + message
        assistantChats[assistant.id] = updated
        store.saveChat(assistant.id, updated)
    }

    BackHandler(enabled = true) {
        when (page) {
            NovaPage.Browser -> {
                val view = webViews[activeTabId]
                if (activeTab.url != "about:blank" && view?.canGoBack() == true) view.goBack() else page = NovaPage.Yuki
            }
            else -> page = NovaPage.Browser
        }
    }

    val pageEntryProgress = remember { Animatable(1f) }
    val startupBlur by animateFloatAsState(
        targetValue = if (showWelcomeOverlay) 12f else 0f,
        animationSpec = tween(420),
        label = "startupBackgroundBlur"
    )
    LaunchedEffect(page) {
        pageEntryProgress.snapTo(0.94f)
        pageEntryProgress.animateTo(1f, animationSpec = tween(durationMillis = 220))
    }
    LaunchedEffect(Unit) {
        delay(2_800L)
        showWelcomeOverlay = false
    }

    val accent = colorFromHex(preferences.accentHex)
    val colors = if (preferences.theme == "light") {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            secondary = Color(0xFF7752B9),
            background = Color(0xFFF6F1FF),
            surface = Color(0xFFFFFBFF),
            onSurface = Color(0xFF211A2B)
        )
    } else {
        darkColorScheme(
            primary = accent,
            onPrimary = Color(0xFF1C1232),
            secondary = Color(0xFFD4C2FF),
            background = Color(0xFF080619),
            surface = Color(0xFF231947),
            surfaceVariant = Color(0xFF31245D),
            onSurface = Color(0xFFF7F2FF)
        )
    }

    val backgroundGradient = if (preferences.theme == "light") {
        listOf(Color(0xFFF9F6FF), Color(0xFFEDE6F7), Color(0xFFFFFBFF))
    } else {
        listOf(Color(0xFF070616), Color(0xFF15133D), Color(0xFF0A0924))
    }

    MaterialTheme(colorScheme = colors) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                NovaNavigationBar(current = page, iconAlpha = preferences.iconAlpha, panelAlpha = preferences.panelAlpha, onSelect = { page = it })
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(backgroundGradient)
                    )
                    .padding(innerPadding)
            ) {
                WallpaperLayer(preferences.wallpaperUri, blurRadius = (4f + startupBlur).dp)
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            listOf(Color(0x4D080612), Color(0x17080612), Color(0x55080612))
                        )
                    )
                )
                Box(
                    Modifier.fillMaxSize().padding(horizontal = 12.dp)
                        .graphicsLayer {
                            alpha = pageEntryProgress.value
                            translationY = (1f - pageEntryProgress.value) * 18.dp.toPx()
                        }
                        .scale(preferences.uiScale)
                ) {
                    when (page) {
                        NovaPage.Browser -> BrowserPage(
                            tab = activeTab,
                            tabs = tabs,
                            searchEngine = preferences.searchEngine,
                            assistantName = activeAssistant.name,
                            providerName = activeProvider,
                            apiConnected = activeAssistant.apiEnabled,
                            panelAlpha = preferences.panelAlpha,
                            cornerRadius = preferences.cornerRadius,
                            onAddressSubmit = ::navigate,
                            onNewTab = { openNewTab() },
                            onSelectTab = { activeTabId = it },
                            onCloseTab = ::closeTab,
                            onBookmark = ::addCurrentBookmark,
                            onQuickLink = ::navigate,
                            onOpenTetris = { page = NovaPage.Tetris },
                            onOpenAssistant = { page = NovaPage.Yuki },
                            onOpenLibrary = { page = NovaPage.Library },
                            onOpenConnection = { connectionAssistantId = activeAssistant.id },
                            onUrlChanged = { tabId, url -> updateTab(tabId) { it.copy(url = url) } },
                            onPageFinished = { tabId, url, title ->
                                updateTab(tabId) { it.copy(url = url, title = title.ifBlank { url }) }
                                store.addHistory(HistoryEntry(url = url, title = title.ifBlank { url }))
                                history = store.loadHistory()
                            },
                            webViews = webViews,
                            onBack = {
                                val view = webViews[activeTabId]
                                if (activeTab.url != "about:blank" && view?.canGoBack() == true) view.goBack() else navigate("about:blank")
                            },
                            onHome = { navigate("about:blank") },
                            onReload = { webViews[activeTabId]?.reload() }
                        )
                        NovaPage.Yuki -> YukiPage(
                            assistant = activeAssistant,
                            panelAlpha = preferences.panelAlpha,
                            messages = activeChat,
                            streamingText = streamingAssistantTexts[activeAssistant.id].orEmpty(),
                            streamingComplete = streamingAssistantComplete[activeAssistant.id] == true,
                            streamedReplyTimestamp = streamedReplyTimestamps[activeAssistant.id],
                            onStreamingDisplayed = {
                                streamingAssistantTexts.remove(activeAssistant.id)
                                streamingAssistantComplete.remove(activeAssistant.id)
                            },
                            provider = activeProvider,
                            model = activeModel,
                            offlineMode = activeOfflineMode,
                            apiEnabled = activeAssistant.apiEnabled,
                            apiKeyAvailable = activeApiKeyAvailable,
                            validatingApi = activeAssistant.id in validatingApiAssistantIds,
                            onToggleApiMode = { enabled -> setAssistantApiMode(activeAssistant.id, enabled) },
                            onReplyTextColorChange = { hex -> saveAssistantProfile(activeAssistant.copy(replyTextHex = hex)) },
                            onLocalPhrase = { addLocalPhrase(activeAssistant) },
                            sending = activeAssistantSending,
                            error = activeChatError,
                            onSend = ::sendChatMessage,
                            onClear = {
                                if (!activeAssistantSending) {
                                    assistantChats[activeAssistant.id] = emptyList()
                                    store.clearChat(activeAssistant.id)
                                    chatErrors.remove(activeAssistant.id)
                                }
                            },
                            onOpenSettings = { connectionAssistantId = activeAssistant.id }
                        )
                        NovaPage.Library -> LibraryPage(
                            history = history,
                            bookmarks = bookmarks,
                            panelAlpha = preferences.panelAlpha,
                            onOpen = ::navigate,
                            onRemoveBookmark = { url ->
                                store.removeBookmark(url)
                                bookmarks = store.loadBookmarks()
                            },
                            onClearHistory = {
                                store.clearHistory()
                                history = emptyList()
                            }
                        )
                        NovaPage.Assistants -> AssistantsPage(
                            assistants = allAssistants,
                            selectedId = activeAssistant.id,
                            panelAlpha = preferences.panelAlpha,
                            defaultProvider = preferences.provider,
                            defaultModel = preferences.model,
                            onConfigureConnection = { profile -> connectionAssistantId = profile.id },
                            onSelect = { id ->
                                ensureAssistantChat(id)
                                chatErrors.remove(id)
                                updatePreferences(preferences.copy(assistantId = id))
                                page = NovaPage.Yuki
                            },
                            onSave = ::saveAssistantProfile,
                            onDelete = { id ->
                                assistants = assistants.filterNot { it.id == id }
                                store.saveAssistants(assistants)
                                secrets.deleteAssistant(id)
                                assistantChats.remove(id)
                                store.clearChat(id)
                                chatErrors.remove(id)
                                if (preferences.assistantId == id) {
                                    ensureAssistantChat("yuki")
                                    updatePreferences(preferences.copy(assistantId = "yuki"))
                                    page = NovaPage.Yuki
                                }
                            }
                        )
                        NovaPage.Tetris -> TetrisPage(
                            panelAlpha = preferences.panelAlpha,
                            onBack = { page = NovaPage.Browser }
                        )
                        NovaPage.Settings -> {
                            val wallpaperPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
                                if (uri != null) {
                                    runCatching {
                                        context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    updatePreferences(preferences.copy(wallpaperUri = uri.toString()))
                                }
                            }
                            SettingsPage(
                                preferences = preferences,
                                secrets = secrets,
                                onPreferencesChange = ::updatePreferences,
                                onPickWallpaper = { wallpaperPicker.launch(arrayOf("image/*")) },
                                onReset = {
                                    store.resetPreferences()
                                    preferences = NovaPreferences()
                                }
                            )
                        }
                    }
                }
                AnimatedVisibility(
                    visible = showWelcomeOverlay,
                    modifier = Modifier.fillMaxSize(),
                    enter = fadeIn(animationSpec = tween(220)) +
                        slideInVertically(animationSpec = tween(260), initialOffsetY = { it / 12 }),
                    exit = fadeOut(animationSpec = tween(300)) +
                        slideOutVertically(animationSpec = tween(300), targetOffsetY = { -it / 14 })
                ) {
                    Box(
                        Modifier.fillMaxSize().background(Color(0x55090611)),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 25.dp),
                            color = Color(0xC9100B25),
                            shape = RoundedCornerShape(32.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x99D8C8FF)),
                            shadowElevation = 28.dp
                        ) {
                            Box {
                                Box(
                                    Modifier.matchParentSize().background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color(0x554E36A0),
                                                Color(0x221A2868),
                                                Color(0x663B1A65)
                                            )
                                        )
                                    )
                                )
                                Column(
                                    Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(9.dp)
                                ) {
                                    Image(
                                        painter = painterResource(R.drawable.yuki_avatar),
                                        contentDescription = "Юки",
                                        modifier = Modifier.size(112.dp).clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Text(
                                        "Привет!",
                                        fontSize = 35.sp,
                                        fontFamily = FontFamily.Cursive,
                                        fontStyle = FontStyle.Italic,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        "Чем займёмся?",
                                        fontSize = 22.sp,
                                        fontFamily = FontFamily.Cursive,
                                        fontStyle = FontStyle.Italic,
                                        color = Color(0xFFE5D9FF),
                                        textAlign = TextAlign.Center
                                    )
                                    HorizontalDivider(
                                        Modifier.padding(horizontal = 45.dp, vertical = 3.dp),
                                        color = Color(0x99C7AEFF)
                                    )
                                    Text(
                                        "Твой браузер. Твои правила.",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.4.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        "Поиск, общение и новые открытия — в одном месте.",
                                        fontSize = 12.sp,
                                        color = Color(0xFFE0D9F0),
                                        textAlign = TextAlign.Center,
                                        lineHeight = 18.sp
                                    )
                                    Button(
                                        onClick = {
                                            showWelcomeOverlay = false
                                            page = NovaPage.Yuki
                                        },
                                        modifier = Modifier.fillMaxWidth().padding(top = 5.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF8155EE),
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Text("Начнём", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    TextButton(
                                        onClick = { showWelcomeOverlay = false },
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("Позже", color = Color(0xFFD8C7FF), fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        connectionAssistantId?.let { connectionId ->
            val connectionProfile = allAssistants.firstOrNull { it.id == connectionId }
            if (connectionProfile != null) {
                AssistantConnectionDialog(
                    profile = connectionProfile,
                    defaultProvider = preferences.provider,
                    defaultModel = preferences.model,
                    secrets = secrets,
                    onDismiss = { connectionAssistantId = null },
                    onOpenKeys = {
                        connectionAssistantId = null
                        page = NovaPage.Settings
                    },
                    onSave = { updated ->
                        saveAssistantProfile(updated)
                        connectionAssistantId = null
                    }
                )
            } else {
                connectionAssistantId = null
            }
        }
    }
}

@Composable
private fun NovaNavigationBar(current: NovaPage, iconAlpha: Float, panelAlpha: Float, onSelect: (NovaPage) -> Unit) {
    NavigationBar(
        modifier = Modifier
            .padding(horizontal = 10.dp, vertical = 7.dp)
            .animateContentSize(animationSpec = tween(180))
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, Color(0x66C6B4FF), RoundedCornerShape(24.dp)),
        containerColor = Color(0xC8171238).copy(alpha = (panelAlpha + 0.22f).coerceIn(0.58f, 0.88f)),
        tonalElevation = 0.dp
    ) {
        val items = listOf(
            Triple(NovaPage.Browser, "Браузер", Icons.Filled.Language),
            Triple(NovaPage.Yuki, "Юки", Icons.Filled.SmartToy),
            Triple(NovaPage.Library, "Библиотека", Icons.Filled.Bookmark),
            Triple(NovaPage.Assistants, "Помощники", Icons.Filled.Favorite),
            Triple(NovaPage.Settings, "Настройки", Icons.Filled.Settings)
        )
        items.forEach { (target, label, icon) ->
            val iconScale by animateFloatAsState(
                targetValue = if (current == target) 1.08f else 1f,
                animationSpec = tween(160),
                label = "navigationIconScale"
            )
            NavigationBarItem(
                selected = current == target,
                onClick = { onSelect(target) },
                icon = {
                    when (target) {
                        NovaPage.Browser -> Icon(painter = painterResource(R.drawable.nav_search_nova), contentDescription = label, modifier = Modifier.size(24.dp).scale(iconScale).alpha(iconAlpha), tint = Color.Unspecified)
                        NovaPage.Yuki -> Image(
                            painter = painterResource(R.drawable.yuki_chibi),
                            contentDescription = label,
                            modifier = Modifier.size(29.dp).offset(x = 2.dp, y = 3.dp).alpha(iconAlpha),
                            contentScale = ContentScale.Fit
                        )
                        NovaPage.Library -> Icon(painter = painterResource(R.drawable.nav_bookmarks_nova), contentDescription = label, modifier = Modifier.size(24.dp).alpha(iconAlpha), tint = Color.Unspecified)
                        NovaPage.Settings -> Icon(painter = painterResource(R.drawable.nav_settings_nova), contentDescription = label, modifier = Modifier.size(24.dp).alpha(iconAlpha), tint = Color.Unspecified)
                        NovaPage.Assistants -> Icon(painter = painterResource(R.drawable.nav_assistants_nova), contentDescription = label, modifier = Modifier.size(24.dp).alpha(iconAlpha), tint = Color.Unspecified)
                        else -> Icon(icon, contentDescription = label, modifier = Modifier.size(24.dp).alpha(iconAlpha))
                    }
                },
                label = { Text(label, fontSize = 11.sp, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = (panelAlpha * 0.34f).coerceIn(0.10f, 0.34f))
                )
            )
        }
    }
}

@Composable
private fun BrowserPage(
    tab: BrowserTab,
    tabs: List<BrowserTab>,
    searchEngine: String,
    assistantName: String,
    providerName: String,
    apiConnected: Boolean,
    panelAlpha: Float,
    cornerRadius: Float,
    onAddressSubmit: (String) -> Unit,
    onNewTab: () -> Unit,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onBookmark: () -> Unit,
    onQuickLink: (String) -> Unit,
    onOpenTetris: () -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenConnection: () -> Unit,
    onUrlChanged: (String, String) -> Unit,
    onPageFinished: (String, String, String) -> Unit,
    webViews: MutableMap<String, WebView>,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onReload: () -> Unit
) {
    var address by remember(tab.id) { mutableStateOf(tab.url.takeUnless { it == "about:blank" }.orEmpty()) }
    var tabMenu by remember { mutableStateOf(false) }
    var loadProgress by remember(tab.id) { mutableStateOf(0) }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(tab.url) {
        address = tab.url.takeUnless { it == "about:blank" }.orEmpty()
        loadProgress = 0
    }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BrandMark(size = 34.dp)
            Column(Modifier.weight(1f)) {
                Text("NOVA", fontSize = 20.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Text("Твой браузер. Твои правила.", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
            }
            Box {
                IconButton(onClick = { tabMenu = true }) {
                    Icon(Icons.Filled.Tab, contentDescription = "Вкладки: ${tabs.size}")
                }
                DropdownMenu(expanded = tabMenu, onDismissRequest = { tabMenu = false }) {
                    tabs.forEach { item ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(item.title.ifBlank { "Новая вкладка" }, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(item.url, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                                }
                            },
                            onClick = { onSelectTab(item.id); tabMenu = false },
                            trailingIcon = {
                                IconButton(onClick = { onCloseTab(item.id); tabMenu = false }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Закрыть вкладку", modifier = Modifier.size(18.dp))
                                }
                            }
                        )
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    DropdownMenuItem(text = { Text("+ Новая вкладка") }, onClick = { onNewTab(); tabMenu = false })
                }
            }
            IconButton(onClick = onOpenTetris) { Icon(Icons.Filled.SportsEsports, contentDescription = "Открыть Тетрис") }
            IconButton(onClick = onNewTab) { Icon(Icons.Filled.Add, contentDescription = "Новая вкладка") }
        }

        if (tab.url != "about:blank") {
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = panelAlpha),
            shape = RoundedCornerShape(cornerRadius.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Language, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = { Text("Поиск или адрес сайта", fontSize = 13.sp) },
                    textStyle = MaterialTheme.typography.bodyMedium,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = {
                        keyboard?.hide()
                        onAddressSubmit(address)
                    }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    )
                )
                IconButton(onClick = {
                    keyboard?.hide()
                    onAddressSubmit(address)
                }) { Icon(Icons.Filled.ArrowBack, contentDescription = "Перейти", tint = MaterialTheme.colorScheme.primary) }
            }
        }
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ToolButton("Назад", Icons.Filled.ArrowBack, onBack, panelAlpha)
            ToolButton("Домой", Icons.Filled.Home, onHome, panelAlpha)
            ToolButton("Обновить", Icons.Filled.Refresh, onReload, panelAlpha)
            ToolButton("Закладка", Icons.Filled.Bookmark, onBookmark, panelAlpha)
            Spacer(Modifier.weight(1f))
            Text("${tabs.size} вклад.", color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
        }

        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "Google" to "https://www.google.com",
                "DuckDuckGo" to "https://duckduckgo.com",
                "Bing" to "https://www.bing.com",
                "YouTube" to "https://www.youtube.com",
                "Wikipedia" to "https://www.wikipedia.org"
            ).forEach { (label, url) ->
                FilterChip(
                    selected = false,
                    onClick = { onQuickLink(url) },
                    label = { Text(label, fontSize = 11.sp) }
                )
            }
        }

        Surface(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface.copy(alpha = panelAlpha),
            shape = RoundedCornerShape((cornerRadius + 2).dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
        ) {
            Box(Modifier.fillMaxSize()) {
            if (tab.url == "about:blank") {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    Box(
                        Modifier.fillMaxWidth().height(205.dp).clip(RoundedCornerShape(25.dp))
                    ) {
                        Image(
                            painter = painterResource(R.drawable.yuki_avatar),
                            contentDescription = "Юки — помощник NOVA",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            Modifier.fillMaxSize().background(
                                Brush.verticalGradient(
                                    listOf(Color(0x12080618), Color(0x28100B28), Color(0xE90A071B))
                                )
                            )
                        )
                        Column(
                            Modifier.align(Alignment.BottomStart).padding(17.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                "Привет!",
                                fontSize = 31.sp,
                                fontFamily = FontFamily.Cursive,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                "Чем займёмся?",
                                fontSize = 18.sp,
                                fontFamily = FontFamily.Cursive,
                                fontStyle = FontStyle.Italic,
                                color = Color(0xFFE2D5FF)
                            )
                        }
                        Surface(
                            Modifier.align(Alignment.TopEnd).padding(12.dp),
                            color = Color(0x9E21164A),
                            shape = RoundedCornerShape(50),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                        ) {
                            Text(
                                "✦ NOVA",
                                Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Surface(
                        color = Color(0xBB171137),
                        shape = RoundedCornerShape(21.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x99B79AFF))
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Language, contentDescription = null, tint = Color(0xFFCAB6FF))
                            OutlinedTextField(
                                value = address,
                                onValueChange = { address = it },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                placeholder = { Text("Поиск или URL...", fontSize = 14.sp, color = Color(0xFFC5B9EA)) },
                                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                                keyboardActions = KeyboardActions(onGo = {
                                    keyboard?.hide()
                                    onAddressSubmit(address)
                                }),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    cursorColor = Color(0xFFC2A5FF)
                                )
                            )
                            IconButton(onClick = {
                                keyboard?.hide()
                                onAddressSubmit(address)
                            }) { Icon(Icons.Filled.ArrowBack, contentDescription = "Перейти", tint = Color(0xFFD8C5FF)) }
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "Чат" to Icons.Filled.SmartToy,
                            "Тетрис" to Icons.Filled.SportsEsports,
                            "Библиотека" to Icons.Filled.Bookmark
                        ).forEachIndexed { index, item ->
                            Surface(
                                Modifier.weight(1f).clickable {
                                    when (index) {
                                        0 -> onOpenAssistant()
                                        1 -> onOpenTetris()
                                        else -> onOpenLibrary()
                                    }
                                },
                                color = Color(0xA91A1640),
                                shape = RoundedCornerShape(17.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x66C7B5FF))
                            ) {
                                Column(
                                    Modifier.padding(vertical = 11.dp, horizontal = 5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(item.second, contentDescription = null, tint = Color(0xFFC4A9FF), modifier = Modifier.size(21.dp))
                                    Text(item.first, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                    Surface(
                        Modifier.fillMaxWidth().clickable(onClick = onOpenAssistant),
                        color = Color(0xB41A1239),
                        shape = RoundedCornerShape(19.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x99AC8CFF))
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(R.drawable.yuki_chibi),
                                contentDescription = null,
                                modifier = Modifier.size(46.dp),
                                contentScale = ContentScale.Fit
                            )
                            Column(Modifier.weight(1f).padding(start = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(assistantName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    (if (apiConnected) "Онлайн" else "Оффлайн") + " • $providerName",
                                    color = Color(0xFFD0C3F2),
                                    fontSize = 11.sp
                                )
                            }
                            Text("Чат  →", color = Color(0xFFD7C4FF), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Быстрый доступ", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                            Text("Сайты", color = Color(0xFFBBA9E9), fontSize = 11.sp)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                "Google" to ("https://www.google.com" to "G"),
                                "YouTube" to ("https://www.youtube.com" to "▶"),
                                "Discord" to ("https://discord.com/app" to "◉"),
                                "GitHub" to ("https://github.com" to "⌘")
                            ).forEach { (label, item) ->
                                Surface(
                                    modifier = Modifier.weight(1f).clickable { onQuickLink(item.first) },
                                    color = Color(0xA91A1640),
                                    shape = RoundedCornerShape(15.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x66C7B5FF))
                                ) {
                                    Column(
                                        Modifier.padding(vertical = 10.dp, horizontal = 3.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(item.second, color = Color(0xFFD7C6FF), fontSize = 19.sp, fontWeight = FontWeight.Bold)
                                        Text(label, color = Color.White, fontSize = 10.sp, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenConnection),
                        color = Color(0xB41A1239),
                        shape = RoundedCornerShape(19.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x99AC8CFF))
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier.size(38.dp).clip(CircleShape).background(Color(0x664A38AA)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Tune, contentDescription = null, tint = Color(0xFFD5C2FF))
                            }
                            Column(Modifier.weight(1f).padding(start = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("ИИ-провайдер", color = Color(0xFFBDADEB), fontSize = 10.sp)
                                Text(providerName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    if (apiConnected) "Активен • API подключён" else "Оффлайн • локальные фразы",
                                    color = Color(0xFFD0C3F2),
                                    fontSize = 10.sp
                                )
                            }
                            Text("Сменить  →", color = Color(0xFFD7C4FF), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            Modifier.weight(1f).clickable(onClick = onOpenLibrary),
                            color = Color(0x8F171137),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x55C7B5FF))
                        ) {
                            Text("☆  Закладки и история", Modifier.padding(12.dp), color = Color.White, fontSize = 11.sp)
                        }
                        Surface(
                            Modifier.weight(1f).clickable(onClick = onOpenTetris),
                            color = Color(0x8F171137),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x55C7B5FF))
                        ) {
                            Text("▦  Тетрис", Modifier.padding(12.dp), color = Color.White, fontSize = 11.sp)
                        }
                    }
                    Text(
                        "Быстрый доступ",
                        color = Color(0xFFE7DDFF),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        listOf(
                            "Google" to "https://www.google.com",
                            "YouTube" to "https://www.youtube.com",
                            "Discord" to "https://discord.com",
                            "GitHub" to "https://github.com"
                        ).forEach { (label, url) ->
                            Surface(
                                Modifier.weight(1f).clickable { onQuickLink(url) },
                                color = Color(0xA91A1640),
                                shape = RoundedCornerShape(15.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x66C7B5FF))
                            ) {
                                Column(
                                    Modifier.padding(vertical = 11.dp, horizontal = 3.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        label.take(1),
                                        color = Color(0xFFD8C4FF),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(label, color = Color.White, fontSize = 9.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                    Surface(
                        Modifier.fillMaxWidth().clickable(onClick = onOpenAssistant),
                        color = Color(0xB41A1239),
                        shape = RoundedCornerShape(18.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x99AC8CFF))
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("✦", color = Color(0xFFD2B8FF), fontSize = 25.sp)
                            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                Text("Текущий ИИ · $providerName", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(
                                    if (apiConnected) "Активен · API подключён" else "Оффлайн · локальные ответы",
                                    color = Color(0xFFD0C3F2),
                                    fontSize = 11.sp
                                )
                            }
                            Text("Изменить  →", color = Color(0xFFD7C4FF), fontSize = 11.sp)
                        }
                    }

                }
            } else {
                key(tab.id) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { viewContext ->
                            webViews[tab.id] ?: createWebView(
                                context = viewContext,
                                onUrlChanged = { url -> onUrlChanged(tab.id, url) },
                                onVisitedPage = { url, title -> onPageFinished(tab.id, url, title) },
                                onProgressChanged = { progress -> loadProgress = progress }
                            ).also { created ->
                                webViews[tab.id] = created
                                if (tab.url.isNotBlank() && tab.url != "about:blank") created.loadUrl(tab.url)
                            }
                        },
                        update = { webView ->
                            if (tab.url.isNotBlank() && webView.url != tab.url && tab.url != "about:blank") {
                                webView.loadUrl(tab.url)
                            }
                        }
                    )
                }
            }
            if (tab.url != "about:blank" && loadProgress in 1..99) {
                LinearProgressIndicator(
                    progress = loadProgress / 100f,
                    modifier = Modifier.fillMaxWidth().height(3.dp).align(Alignment.TopCenter),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                )
            }
            }
        }
    }
}

private fun createWebView(
    context: Context,
    onUrlChanged: (String) -> Unit,
    onVisitedPage: (String, String) -> Unit,
    onProgressChanged: (Int) -> Unit
): WebView = WebView(context).apply {
    settings.javaScriptEnabled = true
    settings.domStorageEnabled = true
    settings.loadsImagesAutomatically = true
    settings.useWideViewPort = true
    settings.loadWithOverviewMode = true
    settings.setSupportZoom(true)
    settings.builtInZoomControls = true
    settings.displayZoomControls = false
    settings.allowFileAccess = false
    settings.allowContentAccess = false
    settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) settings.safeBrowsingEnabled = true
    webViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean = false
        override fun onPageStarted(view: WebView, url: String, favicon: android.graphics.Bitmap?) {
            onUrlChanged(url)
        }
        override fun onPageFinished(view: WebView, url: String) {
            if (url.equals("about:blank", ignoreCase = true)) {
                view.clearHistory()
                return
            }
            val host = runCatching { Uri.parse(url).host?.lowercase().orEmpty() }.getOrDefault("")
            val isGoogleSearch = host.matches(Regex("^(www\\.)?google\\.[a-z]{2,3}(\\.[a-z]{2})?$"))
            val isDuckSearch = host == "duck.com" || host == "duckduckgo.com" || host.endsWith(".duckduckgo.com")
            val isBingSearch = host == "bing.com" || host == "www.bing.com"
            if (isGoogleSearch || isDuckSearch || isBingSearch) {
                view.evaluateJavascript(
                    """
                    (function() {
                        var selectors = [
                            '[role="search"]',
                            'form#search_form', '#search_form',
                            'form#sb_form', '#sb_form',
                            'form#tsf', '#tsf',
                            'form#searchform', '#searchform',
                            'form[action*="/search"]'
                        ];
                        var searchSelector = selectors.join(',');

                        function setImportant(element, property, value) {
                            if (element.style.getPropertyValue(property) !== value ||
                                element.style.getPropertyPriority(property) !== 'important') {
                                element.style.setProperty(property, value, 'important');
                            }
                        }

                        function hideProviderSearch(root) {
                            if (!root || !root.querySelectorAll) return;

                            var candidates = [];
                            if (root.nodeType === 1 && root.matches && root.matches(searchSelector)) {
                                candidates.push(root);
                            }
                            Array.prototype.forEach.call(root.querySelectorAll(searchSelector), function(searchForm) {
                                candidates.push(searchForm);
                            });

                            candidates.forEach(function(searchForm) {
                                setImportant(searchForm, 'display', 'none');
                                setImportant(searchForm, 'visibility', 'hidden');
                                setImportant(searchForm, 'height', '0');
                                setImportant(searchForm, 'min-height', '0');
                                setImportant(searchForm, 'margin', '0');
                                setImportant(searchForm, 'padding', '0');
                            });
                        }

                        hideProviderSearch(document);
                        if (!window.__novaSearchObserver && document.documentElement) {
                            window.__novaSearchObserver = new MutationObserver(function(mutations) {
                                mutations.forEach(function(mutation) {
                                    if (mutation.type === 'childList') {
                                        Array.prototype.forEach.call(mutation.addedNodes, function(node) {
                                            hideProviderSearch(node);
                                        });
                                    } else if (mutation.type === 'attributes') {
                                        hideProviderSearch(mutation.target);
                                    }
                                });
                            });
                            window.__novaSearchObserver.observe(document.documentElement, {
                                childList: true,
                                subtree: true,
                                attributes: true,
                                attributeFilter: ['class', 'style', 'id', 'role', 'action']
                            });
                        }
                    })();
                    """.trimIndent(),
                    null
                )
            }
            onVisitedPage(url, view.title.orEmpty())
        }
    }
    webChromeClient = object : WebChromeClient() {
        override fun onProgressChanged(view: WebView, newProgress: Int) {
            onProgressChanged(newProgress.coerceIn(0, 100))
        }
    }
}

@Composable
private fun ToolButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit, panelAlpha: Float) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = panelAlpha),
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier.clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.secondary)
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun YukiPage(
    assistant: AssistantProfile,
    panelAlpha: Float,
    messages: List<ChatMessage>,
    streamingText: String,
    streamingComplete: Boolean,
    streamedReplyTimestamp: Long?,
    onStreamingDisplayed: () -> Unit,
    provider: String,
    model: String,
    offlineMode: Boolean,
    apiEnabled: Boolean,
    apiKeyAvailable: Boolean,
    validatingApi: Boolean,
    sending: Boolean,
    error: String?,
    onSend: (String) -> Unit,
    onClear: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleApiMode: (Boolean) -> Unit,
    onReplyTextColorChange: (String) -> Unit,
    onLocalPhrase: () -> Unit
) {
    var input by remember(assistant.id) { mutableStateOf("") }
    var mouthOpen by remember(assistant.id) { mutableStateOf(false) }
    var activeTypewriterKey by remember(assistant.id) { mutableStateOf<String?>(null) }
    var showReplyColorDialog by remember(assistant.id) { mutableStateOf(false) }
    var replyColorDraft by remember(assistant.id, assistant.replyTextHex) { mutableStateOf(assistant.replyTextHex) }
    val knownMessageKeys = remember(assistant.id) {
        mutableStateListOf<String>().apply {
            messages.forEachIndexed { index, message -> add(chatMessageKey(index, message)) }
        }
    }
    val keyboard = LocalSoftwareKeyboardController.current
    val chatListState = remember(assistant.id) { androidx.compose.foundation.lazy.LazyListState() }

    LaunchedEffect(assistant.id, messages.size, messages.lastOrNull()?.createdAt, streamedReplyTimestamp) {
        val lastIndex = messages.lastIndex
        val last = messages.lastOrNull()
        if (last != null && last.role == "assistant") {
            val key = chatMessageKey(lastIndex, last)
            if (key !in knownMessageKeys) {
                knownMessageKeys.add(key)
                if (last.createdAt != streamedReplyTimestamp) {
                    activeTypewriterKey = key
                    mouthOpen = false
                }
            }
        }
    }

    val streamScrollBucket = streamingText.length / 36
    LaunchedEffect(assistant.id, messages.size, sending, error, streamScrollBucket, streamingComplete) {
        val itemCount = messages.size +
            (if (messages.isEmpty()) 1 else 0) +
            (if (streamingText.isNotBlank()) 1 else 0) +
            (if (sending && streamingText.isBlank()) 1 else 0) +
            (if (error != null) 1 else 0)
        if (itemCount > 0) chatListState.animateScrollToItem(itemCount - 1)
    }

    val speakingNow = mouthOpen && assistant.mouthAnimationEnabled
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth().animateContentSize(animationSpec = tween(180)),
            color = MaterialTheme.colorScheme.surface.copy(alpha = (panelAlpha * 0.92f).coerceIn(0.12f, 0.96f)),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.primary.copy(alpha = if (sending) 0.42f else 0.22f)
            )
        ) {
            Box {
                Image(
                    painter = painterResource(R.drawable.yuki_avatar),
                    contentDescription = null,
                    modifier = Modifier.matchParentSize().alpha(0.28f),
                    contentScale = ContentScale.Crop
                )
                Box(
                    Modifier.matchParentSize().background(
                        Brush.horizontalGradient(
                            listOf(Color(0xD90C0820), Color(0x771A1340), Color(0x221A1238))
                        )
                    )
                )
                Row(
                modifier = Modifier.fillMaxWidth().height(120.dp).padding(start = 14.dp, end = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        "NOVA · ЛИЧНЫЙ ПОМОЩНИК",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(assistant.name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(
                        when {
                            sending && offlineMode -> "Отвечает · офлайн"
                            sending && !apiKeyAvailable -> "Отвечает · API-ключ не найден"
                            sending -> "Отвечает · $provider · $model"
                            offlineMode -> "Оффлайн · локальные ответы"
                            !apiKeyAvailable -> "API включён · ключ не найден"
                            else -> "API · $provider · $model"
                        },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        if (assistant.id == "yuki") "Хмпф. Не думай, что я тут ради тебя."
                        else "Характер и настройки этого помощника.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(if (validatingApi) "Проверка API…" else if (apiEnabled) "API" else "Оффлайн", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                        Switch(
                            checked = apiEnabled,
                            onCheckedChange = onToggleApiMode,
                            enabled = !validatingApi,
                            modifier = Modifier.size(width = 42.dp, height = 28.dp)
                        )
                        IconButton(onClick = { showReplyColorDialog = true }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Filled.Palette, contentDescription = "Цвет текста ответов", modifier = Modifier.size(17.dp))
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Filled.Tune, contentDescription = "Настройки помощника", modifier = Modifier.size(17.dp))
                        }
                        IconButton(
                            onClick = onClear,
                            enabled = !sending,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Очистить чат", modifier = Modifier.size(17.dp))
                        }
                    }
                }
                Box(
                    modifier = Modifier.size(112.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier.size(90.dp).clip(CircleShape).background(
                            Brush.radialGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.07f),
                                    Color.Transparent
                                )
                            )
                        )
                    )
                    AssistantStageCharacter(
                        assistant = assistant,
                        size = 108.dp,
                        speaking = speakingNow,
                        mouthAnimationEnabled = assistant.mouthAnimationEnabled
                    )
                }
                }
            }
        }

        LazyColumn(
            state = chatListState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            if (messages.isEmpty()) {
                item(key = "welcome-" + assistant.id) {
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistantChibiAvatar(assistant, 48.dp, speaking = false, mouthAnimationEnabled = assistant.mouthAnimationEnabled)
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = panelAlpha),
                            shape = RoundedCornerShape(18.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
                        ) {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                Text(
                                    when {
                                        offlineMode && assistant.id == "yuki" -> "Хмпф. API-ключа нет, но я всё ещё на месте."
                                        offlineMode -> assistant.name + " на связи в автономном режиме."
                                        else -> "Ну? Что будем разбирать?"
                                    },
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    if (offlineMode) {
                                        "Пока отвечаю подготовленными локальными фразами. Для свободного диалога подключи API."
                                    } else {
                                        "Напиши вопрос — ответ появится постепенно, а аватар будет двигать ртом во время речи."
                                    },
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }

            itemsIndexed(
                messages,
                key = { index, message -> chatMessageKey(index, message) }
            ) { index, message ->
                val fromUser = message.role == "user"
                val messageKey = chatMessageKey(index, message)
                val isBeingShownAsStream = streamingText.isNotBlank() &&
                    message.role == "assistant" && message.createdAt == streamedReplyTimestamp
                val animateThisMessage = !fromUser && messageKey == activeTypewriterKey
                if (!isBeingShownAsStream) AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(animationSpec = tween(170)) +
                        slideInVertically(animationSpec = tween(180), initialOffsetY = { it / 10 })
                ) {
                    if (fromUser) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Surface(
                                modifier = Modifier.widthIn(max = 320.dp).animateContentSize(animationSpec = tween(160)),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = panelAlpha),
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Column(Modifier.padding(horizontal = 13.dp, vertical = 10.dp)) {
                                    Text("Ты", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f), fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(3.dp))
                                    Text(message.text, fontSize = 15.sp, lineHeight = 23.sp, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    } else {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistantChibiAvatar(
                                assistant,
                                42.dp,
                                speaking = animateThisMessage && mouthOpen,
                                mouthAnimationEnabled = assistant.mouthAnimationEnabled
                            )
                            Surface(
                                modifier = Modifier.widthIn(max = 320.dp).animateContentSize(animationSpec = tween(120)),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = panelAlpha),
                                shape = RoundedCornerShape(18.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                            ) {
                                Column(Modifier.padding(horizontal = 13.dp, vertical = 10.dp)) {
                                    Text(assistant.name, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(3.dp))
                                    if (animateThisMessage) {
                                        TypewriterText(
                                            text = message.text,
                                            speedMs = assistant.typingSpeedMs,
                                            replyTextColor = colorFromHex(assistant.replyTextHex),
                                            animate = true,
                                            onMouthState = { mouthOpen = it },
                                            onFinished = {
                                                if (activeTypewriterKey == messageKey) activeTypewriterKey = null
                                                mouthOpen = false
                                            }
                                        )
                                    } else {
                                        Text(message.text, fontSize = 15.sp, lineHeight = 23.sp, color = colorFromHex(assistant.replyTextHex), fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (streamingText.isNotBlank()) {
                item(key = "streaming-" + assistant.id) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistantChibiAvatar(
                            assistant,
                            42.dp,
                            speaking = mouthOpen,
                            mouthAnimationEnabled = assistant.mouthAnimationEnabled
                        )
                        Surface(
                            modifier = Modifier.widthIn(max = 320.dp).animateContentSize(animationSpec = tween(120)),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = panelAlpha),
                            shape = RoundedCornerShape(18.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                        ) {
                            Column(Modifier.padding(horizontal = 13.dp, vertical = 10.dp)) {
                                Text(assistant.name, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(3.dp))
                                StreamingQueueText(
                                    streamKey = assistant.id,
                                    text = streamingText,
                                    speedMs = assistant.typingSpeedMs,
                                    replyTextColor = colorFromHex(assistant.replyTextHex),
                                    complete = streamingComplete,
                                    onMouthState = { mouthOpen = it },
                                    onFinished = {
                                        mouthOpen = false
                                        onStreamingDisplayed()
                                    }
                                )
                            }
                        }
                    }
                }
            } else if (sending) {
                item(key = "typing-" + assistant.id) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistantChibiAvatar(assistant, 42.dp, speaking = false, mouthAnimationEnabled = assistant.mouthAnimationEnabled)
                        Text(assistant.name + " готовит ответ…", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    }
                }
            }

            if (error != null) {
                item(key = "error-" + assistant.id) {
                    Surface(color = Color(0xFF44202F), shape = RoundedCornerShape(12.dp)) {
                        Text(error, modifier = Modifier.padding(12.dp), color = Color(0xFFFFD8E0), fontSize = 12.sp)
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.animateContentSize(animationSpec = tween(180)),
            color = MaterialTheme.colorScheme.surface.copy(alpha = panelAlpha),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(Modifier.fillMaxWidth().padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Напиши " + assistant.name + "…", fontSize = 13.sp) },
                    singleLine = false,
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        if (input.isNotBlank() && !sending) {
                            val outgoing = input
                            input = ""
                            keyboard?.hide()
                            onSend(outgoing)
                        }
                    }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    )
                )
                TextButton(onClick = onLocalPhrase, enabled = !sending) {
                    Text("Фраза", fontSize = 12.sp)
                }
                IconButton(
                    onClick = {
                        if (input.isNotBlank() && !sending) {
                            val outgoing = input
                            input = ""
                            keyboard?.hide()
                            onSend(outgoing)
                        }
                    },
                    enabled = input.isNotBlank() && !sending
                ) { Icon(Icons.Filled.Send, contentDescription = "Отправить", tint = MaterialTheme.colorScheme.primary) }
            }
        }
    }
    if (showReplyColorDialog) {
        val replyColors = listOf("#F5F1FF", "#D9D0FF", "#BCEBFF", "#FFD9E8", "#D4F8E3", "#FFE7B8")
        AlertDialog(
            onDismissRequest = { showReplyColorDialog = false },
            title = { Text("Цвет ответов · ${assistant.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Выбери оттенок, который хорошо читается на тёмном фоне.", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        replyColors.forEach { hex ->
                            Box(
                                Modifier.size(32.dp).clip(CircleShape).background(colorFromHex(hex))
                                    .border(if (replyColorDraft.equals(hex, true)) 3.dp else 1.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                                    .clickable { replyColorDraft = hex },
                                contentAlignment = Alignment.Center
                            ) {
                                if (replyColorDraft.equals(hex, true)) Icon(Icons.Filled.Check, contentDescription = "Выбран", tint = Color(0xFF21152E), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    OutlinedTextField(
                        value = replyColorDraft,
                        onValueChange = { replyColorDraft = it },
                        label = { Text("HEX-цвет") },
                        singleLine = true,
                        isError = !replyColorDraft.matches(Regex("^#[0-9A-Fa-f]{6}$"))
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (replyColorDraft.matches(Regex("^#[0-9A-Fa-f]{6}$"))) {
                            onReplyTextColorChange(replyColorDraft.uppercase())
                            showReplyColorDialog = false
                        }
                    },
                    enabled = replyColorDraft.matches(Regex("^#[0-9A-Fa-f]{6}$"))
                ) { Text("Сохранить") }
            },
            dismissButton = { TextButton(onClick = { showReplyColorDialog = false }) { Text("Отмена") } }
        )
    }
}

@Composable
private fun AssistantStageCharacter(
    assistant: AssistantProfile,
    size: Dp,
    speaking: Boolean,
    mouthAnimationEnabled: Boolean
) {
    if (assistant.id == "yuki") {
        YukiChibiModel(
            size = size,
            speaking = speaking,
            mouthAnimationEnabled = mouthAnimationEnabled
        )
    } else {
        AssistantChibiAvatar(
            assistant = assistant,
            size = size * 0.78f,
            speaking = speaking,
            mouthAnimationEnabled = mouthAnimationEnabled
        )
    }
}

@Composable
private fun YukiChibiModel(
    size: Dp,
    speaking: Boolean,
    mouthAnimationEnabled: Boolean
) {
    val mouthPulse = remember { Animatable(0f) }
    LaunchedEffect(speaking, mouthAnimationEnabled) {
        if (speaking && mouthAnimationEnabled) {
            while (true) {
                mouthPulse.animateTo(1f, animationSpec = tween(90))
                mouthPulse.animateTo(0.12f, animationSpec = tween(95))
            }
        } else {
            mouthPulse.animateTo(0f, animationSpec = tween(100))
        }
    }
    // Keep the original mouth anchor (136/256, 105/240) exactly in place.
    // Only reduce the overlay dimensions so it follows the artwork more naturally.
    val mouthWidth = if (speaking && mouthAnimationEnabled) size * (3.4f / 108f) else 0.dp
    val mouthHeight = if (speaking && mouthAnimationEnabled) size * ((1.2f + mouthPulse.value * 2.8f) / 108f) else 0.dp
    val mouthCenterX = size * (136f / 256f)
    val imageHeight = size * (240f / 256f)
    val imageTop = (size - imageHeight) / 2f
    val mouthCenterY = imageTop + imageHeight * (105f / 240f)
    val bodyLift by animateFloatAsState(
        targetValue = if (speaking) -1.5f else 0f,
        animationSpec = tween(durationMillis = 100),
        label = "yukiModelSpeakingMotion"
    )

    Box(
        modifier = Modifier.size(size).graphicsLayer {
            translationY = bodyLift.dp.toPx()
            val talkingScale = if (speaking) 1.012f else 1f
            scaleX = talkingScale
            scaleY = talkingScale
        }
    ) {
        Image(
            painter = painterResource(R.drawable.yuki_chibi),
            contentDescription = "Чиби-модель Юки",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )
        if (mouthHeight > 0.2.dp && mouthWidth > 0.2.dp) {
            Box(
                modifier = Modifier
                    .offset(
                        x = mouthCenterX - mouthWidth / 2f,
                        y = mouthCenterY - mouthHeight / 2f
                    )
                    .size(width = mouthWidth, height = mouthHeight)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(Color(0xFF71334F))
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = mouthHeight * 0.18f)
                        .size(width = mouthWidth * 0.46f, height = mouthHeight * 0.17f)
                        .clip(CircleShape)
                        .background(Color(0xFFE98AAE))
                )
            }
        }
    }
}

@Composable
private fun AssistantChibiAvatar(
    assistant: AssistantProfile,
    size: Dp,
    speaking: Boolean,
    mouthAnimationEnabled: Boolean
) {
    if (assistant.id == "yuki") {
        Box(
            Modifier.size(size * 1.22f).offset(x = 3.dp, y = 5.dp),
            contentAlignment = Alignment.Center
        ) {
            YukiChibiModel(
                size = size * 1.22f,
                speaking = speaking,
                mouthAnimationEnabled = mouthAnimationEnabled
            )
        }
    } else {
        Box(Modifier.size(size), contentAlignment = Alignment.Center) {
            when {
                assistant.avatarUri != null -> UriAvatar(assistant.avatarUri, size, assistant.avatarColor)
                else -> Box(
                    Modifier.size(size).clip(CircleShape).background(colorFromHex(assistant.avatarColor)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(assistant.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = (size.value * 0.42f).sp)
                }
            }
            if (assistant.avatarUri != null && speaking && mouthAnimationEnabled) {
                CustomAssistantMouth(
                    size = size,
                    x = assistant.mouthX,
                    y = assistant.mouthY,
                    modifier = Modifier.align(Alignment.TopStart)
                )
            }
            Box(Modifier.matchParentSize().border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.72f), CircleShape))
        }
    }
}

@Composable
private fun CustomAssistantMouth(size: Dp, x: Float, y: Float, modifier: Modifier = Modifier) {
    val pulse = remember { Animatable(0.12f) }
    LaunchedEffect(Unit) {
        while (true) {
            pulse.animateTo(1f, animationSpec = tween(95))
            pulse.animateTo(0.12f, animationSpec = tween(95))
        }
    }
    val mouthWidth = size * (8f / 88f)
    val mouthHeight = size * ((2f + pulse.value * 4f) / 88f)
    Box(
        modifier
            .offset(
                x = size * x.coerceIn(0.05f, 0.95f) - mouthWidth / 2f,
                y = size * y.coerceIn(0.05f, 0.95f) - mouthHeight / 2f
            )
            .size(width = mouthWidth, height = mouthHeight)
            .clip(RoundedCornerShape(percent = 50))
            .background(Color(0xFF71334F))
    )
}

@Composable
private fun TypewriterText(
    text: String,
    speedMs: Int,
    replyTextColor: Color,
    animate: Boolean,
    onMouthState: (Boolean) -> Unit,
    onFinished: () -> Unit
) {
    val totalCodePoints = remember(text) { text.codePointCount(0, text.length) }
    var visibleCodePoints by remember(text, animate) {
        mutableStateOf(if (animate) 0 else totalCodePoints)
    }
    val latestMouthState by rememberUpdatedState(onMouthState)
    val latestFinished by rememberUpdatedState(onFinished)

    LaunchedEffect(text, animate, speedMs) {
        if (!animate || totalCodePoints == 0) {
            visibleCodePoints = totalCodePoints
            latestMouthState(false)
            latestFinished()
            return@LaunchedEffect
        }

        visibleCodePoints = 0
        latestMouthState(true)
        val safeSpeed = speedMs.coerceIn(10, 70)
        while (visibleCodePoints < totalCodePoints) {
            val currentCount = visibleCodePoints
            val step = if (safeSpeed <= 16) 2 else 1
            val nextCount = (currentCount + step).coerceAtMost(totalCodePoints)
            val prefix = codePointPrefix(text, nextCount)
            val lastCodePoint = text.codePointBefore(prefix.length)
            visibleCodePoints = nextCount
            val pause = when (lastCodePoint) {
                '.'.code, '!'.code, '?'.code, '…'.code -> 150L
                ','.code, ';'.code, ':'.code -> 85L
                '\n'.code -> 70L
                else -> 0L
            }
            val spaceDelay = if (Character.isWhitespace(lastCodePoint)) 12L else 0L
            delay((safeSpeed.toLong() * (nextCount - currentCount)) + pause + spaceDelay)
        }
        latestMouthState(false)
        latestFinished()
    }

    Text(
        text = codePointPrefix(text, visibleCodePoints),
        fontSize = 15.sp,
        lineHeight = 23.sp,
        color = replyTextColor,
        fontWeight = FontWeight.Medium
    )
}

private fun chatMessageKey(index: Int, message: ChatMessage): String =
    message.createdAt.toString() + "_" + message.role + "_" + index

@Composable
private fun StreamingQueueText(
    streamKey: String,
    text: String,
    speedMs: Int,
    replyTextColor: Color,
    complete: Boolean,
    onMouthState: (Boolean) -> Unit,
    onFinished: () -> Unit
) {
    var visibleCodePoints by remember(streamKey) { mutableStateOf(0) }
    val latestText by rememberUpdatedState(text)
    val latestComplete by rememberUpdatedState(complete)
    val latestMouthState by rememberUpdatedState(onMouthState)
    val latestFinished by rememberUpdatedState(onFinished)

    LaunchedEffect(streamKey) {
        val safeSpeed = speedMs.coerceIn(10, 70)
        while (true) {
            val currentText = latestText
            val total = currentText.codePointCount(0, currentText.length)
            if (visibleCodePoints < total) {
                val currentCount = visibleCodePoints
                val step = if (safeSpeed <= 16) 2 else 1
                val nextCount = (currentCount + step).coerceAtMost(total)
                val prefix = codePointPrefix(currentText, nextCount)
                val lastCodePoint = currentText.codePointBefore(prefix.length)
                latestMouthState(true)
                visibleCodePoints = nextCount
                val pause = when (lastCodePoint) {
                    '.'.code, '!'.code, '?'.code, '…'.code -> 150L
                    ','.code, ';'.code, ':'.code -> 85L
                    10 -> 70L
                    else -> 0L
                }
                val spaceDelay = if (Character.isWhitespace(lastCodePoint)) 12L else 0L
                delay(safeSpeed.toLong() * (nextCount - currentCount) + pause + spaceDelay)
            } else if (latestComplete) {
                latestMouthState(false)
                latestFinished()
                break
            } else {
                delay(24L)
            }
        }
    }

    Text(
        text = codePointPrefix(text, visibleCodePoints),
        fontSize = 15.sp,
        lineHeight = 23.sp,
        color = replyTextColor,
        fontWeight = FontWeight.Medium
    )
}

@Composable
private fun LibraryPage(
    history: List<HistoryEntry>,
    bookmarks: List<Bookmark>,
    panelAlpha: Float,
    onOpen: (String) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    var selected by remember { mutableStateOf("Закладки") }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Библиотека", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = selected == "Закладки", onClick = { selected = "Закладки" }, label = { Text("Закладки (${bookmarks.size})") })
            FilterChip(selected = selected == "История", onClick = { selected = "История" }, label = { Text("История (${history.size})") })
        }
        if (selected == "История") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onClearHistory, enabled = history.isNotEmpty()) { Text("Очистить историю") }
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (selected == "Закладки") {
                if (bookmarks.isEmpty()) item { EmptyState("Здесь пока нет закладок", "Нажми на значок закладки в браузере, чтобы сохранить сайт.", panelAlpha) }
                items(bookmarks, key = { it.url }) { item ->
                    LibraryItem(title = item.title, subtitle = item.url, panelAlpha = panelAlpha, onClick = { onOpen(item.url) }, trailing = {
                        IconButton(onClick = { onRemoveBookmark(item.url) }) { Icon(Icons.Filled.Delete, contentDescription = "Удалить закладку") }
                    })
                }
            } else {
                if (history.isEmpty()) item { EmptyState("История пуста", "Открытые страницы появятся здесь.", panelAlpha) }
                items(history, key = { "${it.url}_${it.visitedAt}" }) { item ->
                    LibraryItem(title = item.title, subtitle = item.url, panelAlpha = panelAlpha, onClick = { onOpen(item.url) }, trailing = null)
                }
            }
        }
    }
}

@Composable
private fun LibraryItem(
    title: String,
    subtitle: String,
    panelAlpha: Float,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)?
) {
    Surface(color = MaterialTheme.colorScheme.surface.copy(alpha = panelAlpha), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(start = 13.dp, top = 10.dp, bottom = 10.dp, end = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title.ifBlank { subtitle }, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (trailing != null) trailing()
        }
    }
}

@Composable
private fun AssistantsPage(
    assistants: List<AssistantProfile>,
    selectedId: String,
    panelAlpha: Float,
    defaultProvider: String,
    defaultModel: String,
    onSelect: (String) -> Unit,
    onSave: (AssistantProfile) -> Unit,
    onConfigureConnection: (AssistantProfile) -> Unit,
    onDelete: (String) -> Unit
) {
    var editing by remember { mutableStateOf<AssistantProfile?>(null) }
    var creating by remember { mutableStateOf(false) }
    var showYukiLockNotice by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Помощники", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Выбирай Юки или создай своего персонажа.", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
            }
            Button(
                onClick = { creating = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = panelAlpha.coerceIn(0.42f, 0.94f))
                )
            ) { Icon(Icons.Filled.Add, contentDescription = null); Text("Создать") }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items(assistants, key = { it.id }) { profile ->
                Surface(
                    modifier = Modifier.animateContentSize(animationSpec = tween(180)),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = panelAlpha),
                    shape = RoundedCornerShape(18.dp),
                    border = if (profile.id == selectedId) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
                ) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        AssistantChibiAvatar(
                            assistant = profile,
                            size = 52.dp,
                            speaking = false,
                            mouthAnimationEnabled = profile.mouthAnimationEnabled
                        )
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text(profile.name, fontWeight = FontWeight.Bold)
                            Text(profile.personality, fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            if (profile.id == selectedId) Text("Выбран", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            TextButton(onClick = { onSelect(profile.id) }) { Text("Выбрать") }
                            if (profile.isBuiltIn) {
                                TextButton(onClick = { onConfigureConnection(profile) }) {
                                    Text("API", fontSize = 10.sp)
                                }
                                IconButton(onClick = { showYukiLockNotice = true }) {
                                    Icon(Icons.Filled.Tune, contentDescription = "Характер и оформление Юки заблокированы")
                                }
                            } else {
                                IconButton(onClick = { editing = profile }) {
                                    Icon(Icons.Filled.Tune, contentDescription = "Настроить помощника")
                                }
                                IconButton(onClick = { onDelete(profile.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Удалить")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (creating || editing != null) {
        AssistantEditorDialog(
            initial = editing,
            defaultProvider = defaultProvider,
            defaultModel = defaultModel,
            onDismiss = { creating = false; editing = null },
            onSave = { profile -> onSave(profile); creating = false; editing = null }
        )
    }
    if (showYukiLockNotice) {
        AlertDialog(
            onDismissRequest = { showYukiLockNotice = false },
            title = { Text("Дурак! Ты что творишь?") },
            text = { Text("Юки — встроенный помощник NOVA. Её характер, чиби-аватар и базовые параметры анимации закреплены и не редактируются. Создай отдельного агента для собственных настроек.") },
            confirmButton = {
                TextButton(onClick = { showYukiLockNotice = false }) { Text("Понял") }
            }
        )
    }
}

@Composable
private fun AssistantConnectionDialog(
    profile: AssistantProfile,
    defaultProvider: String,
    defaultModel: String,
    secrets: SecretsStore,
    onDismiss: () -> Unit,
    onOpenKeys: () -> Unit,
    onSave: (AssistantProfile) -> Unit
) {
    val providers = listOf("DeepSeek", "OpenAI", "Google Gemini", "Groq", "Claude")
    val scope = rememberCoroutineScope()
    fun suggestedModel(providerName: String): String = when (providerName) {
        "DeepSeek" -> "deepseek-flash"
        "OpenAI" -> "gpt-4o-mini"
        "Groq" -> "openai/gpt-oss-120b"
        "Claude" -> "claude-sonnet-4-5"
        else -> "gemini-3.8-flash"
    }

    var provider by remember(profile.id, profile.provider) {
        mutableStateOf(profile.provider.ifBlank { defaultProvider })
    }
    var model by remember(profile.id, profile.provider, profile.model) {
        mutableStateOf(profile.model.ifBlank { defaultModel })
    }
    var apiKeyDraft by remember(profile.id) {
        mutableStateOf(secrets.read(profile.provider.ifBlank { defaultProvider }, profile.id).orEmpty())
    }
    var keySaved by remember(profile.id, profile.provider) {
        mutableStateOf(secrets.has(profile.provider.ifBlank { defaultProvider }, profile.id))
    }
    var checking by remember(profile.id) { mutableStateOf(false) }
    var keyStatus by remember(profile.id) { mutableStateOf("") }
    var availableModels by remember(profile.id) { mutableStateOf(emptyList<String>()) }

    val connectionChanged = provider != profile.provider || model.trim() != profile.model

    fun validateAndSaveKey() {
        val candidate = apiKeyDraft.trim().ifBlank { secrets.read(provider, profile.id).orEmpty() }
        if (candidate.isBlank()) {
            keyStatus = "Сначала добавь API-ключ для этого помощника."
            keySaved = false
            return
        }
        checking = true
        keyStatus = "Проверяю ключ и получаю модели…"
        scope.launch {
            try {
                val models = AiClient.listModels(provider, candidate)
                if (apiKeyDraft.isNotBlank()) {
                    secrets.save(provider, profile.id, candidate)
                    apiKeyDraft = ""
                }
                keySaved = true
                availableModels = models
                if (model !in models) model = models.first()
                keyStatus = "Ключ действителен и сохранён для «${profile.name}». Найдено моделей: ${models.size}."
            } catch (error: Exception) {
                keyStatus = error.message ?: "Не удалось проверить ключ. Проверь его и подключение."
            } finally {
                checking = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Подключение ИИ · " + profile.name) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 535.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Провайдер, модель и API-ключ сохраняются отдельно для этого помощника. Ключ шифруется Android Keystore и не используется другими агентами.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    lineHeight = 17.sp
                )
                Surface(
                    color = Color(0xB522194B),
                    shape = RoundedCornerShape(17.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x99B79AFF))
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.SmartToy, contentDescription = null, tint = Color(0xFFCAB6FF), modifier = Modifier.size(25.dp))
                        Column(Modifier.weight(1f).padding(start = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Текущий провайдер", fontSize = 10.sp, color = Color(0xFFD4C8F6))
                            Text(provider, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(
                                if (keySaved) "Ключ сохранён • проверка доступна" else "Ключ не добавлен • офлайн",
                                fontSize = 10.sp,
                                color = if (keySaved) Color(0xFF9DEBC0) else Color(0xFFD4C8F6)
                            )
                        }
                        if (provider == profile.provider) Icon(Icons.Filled.Check, contentDescription = "Активный провайдер", tint = Color(0xFFBFA6FF))
                    }
                }
                Text("Доступные провайдеры", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                providers.forEach { option ->
                    val selected = provider == option
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable {
                            provider = option
                            model = suggestedModel(option)
                            apiKeyDraft = secrets.read(option, profile.id).orEmpty()
                            keySaved = secrets.has(option, profile.id)
                            availableModels = emptyList()
                            keyStatus = ""
                        },
                        color = if (selected) Color(0xB43A2A78) else Color(0x751A153A),
                        shape = RoundedCornerShape(15.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            if (selected) 1.4.dp else 1.dp,
                            if (selected) Color(0xFFD4BEFF) else Color(0x668D79C8)
                        )
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                when (option) {
                                    "Google Gemini" -> Icons.Filled.Language
                                    "OpenAI" -> Icons.Filled.Tune
                                    "Groq" -> Icons.Filled.SportsEsports
                                    else -> Icons.Filled.SmartToy
                                },
                                contentDescription = null,
                                tint = if (selected) Color(0xFFE6D9FF) else Color(0xFFB7A7E8),
                                modifier = Modifier.size(21.dp)
                            )
                            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                Text(option, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(
                                    when (option) {
                                        "DeepSeek" -> "Быстрые модели для диалога"
                                        "OpenAI" -> "GPT · универсальные модели"
                                        "Google Gemini" -> "Модели Google"
                                        else -> "Скорость и большой выбор моделей"
                                    },
                                    fontSize = 10.sp,
                                    color = Color(0xFFD0C5EE)
                                )
                            }
                            if (selected) Icon(Icons.Filled.Check, contentDescription = "Выбран", tint = Color(0xFFD3BFFF))
                        }
                    }
                }
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Модель") },
                    singleLine = true
                )
                if (availableModels.isNotEmpty()) {
                    Text("Модели, доступные по этому ключу", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                    availableModels.take(18).chunked(2).forEach { group ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            group.forEach { modelName ->
                                FilterChip(
                                    selected = model == modelName,
                                    onClick = { model = modelName },
                                    label = { Text(modelName, fontSize = 9.sp, maxLines = 1) }
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = apiKeyDraft,
                    onValueChange = { apiKeyDraft = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("API-ключ $provider") },
                    placeholder = {
                        Text(if (keySaved) "Ключ уже сохранён — оставь поле пустым или введи новый" else "Вставь ключ для этого помощника")
                    },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = ::validateAndSaveKey,
                        enabled = !checking && (apiKeyDraft.isNotBlank() || keySaved),
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8055E9))
                    ) {
                        Text(if (checking) "Проверка…" else if (keySaved && apiKeyDraft.isBlank()) "Проверить ключ" else "Проверить и сохранить")
                    }
                    TextButton(
                        onClick = {
                            secrets.delete(provider, profile.id)
                            apiKeyDraft = ""
                            keySaved = false
                            availableModels = emptyList()
                            keyStatus = "Ключ удалён только у этого помощника."
                        },
                        enabled = keySaved
                    ) { Text("Удалить") }
                }
                if (keyStatus.isNotBlank()) {
                    Text(
                        keyStatus,
                        fontSize = 11.sp,
                        color = if (keySaved && keyStatus.startsWith("Ключ действителен")) Color(0xFF9DEBC0) else MaterialTheme.colorScheme.secondary,
                        lineHeight = 16.sp
                    )
                }
                Text(
                    "После сохранения включи API в чате. Если проверка не пройдёт, помощник останется в офлайн-режиме, а история диалога сохранится.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    lineHeight = 16.sp
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        profile.copy(
                            provider = provider,
                            model = model.trim(),
                            apiEnabled = if (connectionChanged) false else profile.apiEnabled
                        )
                    )
                },
                enabled = model.isNotBlank()
            ) { Text("Сохранить") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onOpenKeys) { Text("Настройки") }
                TextButton(onClick = onDismiss) { Text("Закрыть") }
            }
        }
    )
}

@Composable
private fun AssistantEditorDialog(
    initial: AssistantProfile?,
    defaultProvider: String,
    defaultModel: String,
    onDismiss: () -> Unit,
    onSave: (AssistantProfile) -> Unit
) {
    var name by remember(initial?.id) { mutableStateOf(initial?.name.orEmpty()) }
    var personality by remember(initial?.id) { mutableStateOf(initial?.personality.orEmpty()) }
    var style by remember(initial?.id) { mutableStateOf(initial?.style.orEmpty()) }
    var color by remember(initial?.id) { mutableStateOf(initial?.avatarColor ?: "#8B5CF6") }
    var avatarUri by remember(initial?.id) { mutableStateOf(initial?.avatarUri) }
    var typingSpeedMs by remember(initial?.id) { mutableStateOf(initial?.typingSpeedMs ?: 22) }
    var mouthAnimationEnabled by remember(initial?.id) { mutableStateOf(initial?.mouthAnimationEnabled ?: true) }
    var mouthX by remember(initial?.id) { mutableStateOf(initial?.mouthX ?: 0.5f) }
    var mouthY by remember(initial?.id) { mutableStateOf(initial?.mouthY ?: 0.58f) }
    var replyTextHex by remember(initial?.id) { mutableStateOf(initial?.replyTextHex ?: "#F5F1FF") }
    var provider by remember(initial?.id) {
        mutableStateOf(initial?.provider?.takeIf { it.isNotBlank() } ?: defaultProvider)
    }
    var model by remember(initial?.id) {
        mutableStateOf(initial?.model?.takeIf { it.isNotBlank() } ?: defaultModel)
    }
    val context = LocalContext.current
    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            avatarUri = uri.toString()
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Новый помощник" else "Изменить помощника") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(name, { name = it }, label = { Text("Имя") }, singleLine = true)
                OutlinedTextField(personality, { personality = it }, label = { Text("Характер") }, minLines = 2)
                OutlinedTextField(style, { style = it }, label = { Text("Стиль общения") }, minLines = 2)
                Text("ИИ-провайдер этого помощника", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("DeepSeek", "Groq", "Google Gemini", "OpenAI", "Claude").forEach { option ->
                        FilterChip(
                            selected = provider == option,
                            onClick = {
                                provider = option
                                model = when (option) {
                                    "DeepSeek" -> "deepseek-flash"
                                    "Groq" -> "openai/gpt-oss-120b"
                                    "OpenAI" -> "gpt-4o-mini"
                                    "Claude" -> "claude-sonnet-4-5"
                                    else -> "gemini-3.8-flash"
                                }
                            },
                            label = { Text(option, fontSize = 10.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Модель этого помощника") },
                    singleLine = true
                )
                Text("Провайдер и модель сохраняются отдельно для выбранного помощника. API-ключ берётся из защищённых ключей NOVA для соответствующего провайдера.", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val selectedAvatar = avatarUri
                    Box(
                        Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(colorFromHex(color))
                            .pointerInput(avatarUri) {
                                detectTapGestures { tap ->
                                    mouthX = (tap.x / size.width).coerceIn(0.05f, 0.95f)
                                    mouthY = (tap.y / size.height).coerceIn(0.05f, 0.95f)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selectedAvatar != null) UriAvatar(selectedAvatar, 88.dp, fallbackColor = color)
                        else Text(name.take(1).ifBlank { "?" }.uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 28.sp)
                        Box(
                            Modifier
                                .align(Alignment.TopStart)
                                .offset(x = 88.dp * mouthX - 4.dp, y = 88.dp * mouthY - 2.dp)
                                .size(width = 8.dp, height = 4.dp)
                                .clip(RoundedCornerShape(percent = 50))
                                .background(Color(0xFF71334F))
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Аватар помощника", fontWeight = FontWeight.Medium, fontSize = 12.sp)
                        Text("Нажми на лицо в превью, чтобы поставить рот.", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                        TextButton(onClick = { avatarPicker.launch(arrayOf("image/*")) }) { Text("Выбрать изображение") }
                    }
                }
                OutlinedTextField(color, { color = it }, label = { Text("Цвет аватара HEX") }, singleLine = true)
                Text("Положение рта на аватаре", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text("По горизонтали · ${(mouthX * 100).toInt()}%", fontSize = 11.sp)
                Slider(value = mouthX, onValueChange = { mouthX = it }, valueRange = 0.05f..0.95f)
                Text("По вертикали · ${(mouthY * 100).toInt()}%", fontSize = 11.sp)
                Slider(value = mouthY, onValueChange = { mouthY = it }, valueRange = 0.05f..0.95f)
                Text("Координаты задаются относительно круглого аватара. Сначала выбери изображение, затем подстрой рот под лицо персонажа.", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                Text("Цвет текста ответов", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("#F5F1FF", "#D9D0FF", "#BCEBFF", "#FFD9E8", "#D4F8E3", "#FFE7B8").forEach { hex ->
                        Box(
                            Modifier.size(26.dp).clip(CircleShape).background(colorFromHex(hex))
                                .border(if (replyTextHex.equals(hex, true)) 3.dp else 1.dp, Color.White.copy(alpha = 0.75f), CircleShape)
                                .clickable { replyTextHex = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (replyTextHex.equals(hex, true)) Icon(Icons.Filled.Check, contentDescription = "Выбран", tint = Color(0xFF21152E), modifier = Modifier.size(14.dp))
                        }
                    }
                }
                OutlinedTextField(
                    value = replyTextHex,
                    onValueChange = { replyTextHex = it },
                    label = { Text("HEX-цвет текста") },
                    singleLine = true
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = mouthAnimationEnabled,
                        onCheckedChange = { mouthAnimationEnabled = it }
                    )
                    Text("Анимация рта во время ответа", fontSize = 12.sp)
                }
                Text("Скорость печати · $typingSpeedMs мс на символ", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Slider(
                    value = typingSpeedMs.toFloat(),
                    onValueChange = { typingSpeedMs = it.toInt().coerceIn(10, 70) },
                    valueRange = 10f..70f,
                    steps = 11
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank() && personality.isNotBlank()) {
                        onSave(
                            AssistantProfile(
                                id = initial?.id ?: UUID.randomUUID().toString(),
                                name = name.trim(),
                                personality = personality.trim(),
                                style = style.trim().ifBlank { "Пиши понятно, доброжелательно и по делу." },
                                avatarColor = if (color.matches(Regex("^#[0-9A-Fa-f]{6}$"))) color else "#8B5CF6",
                                avatarUri = avatarUri,
                                provider = provider,
                                model = model.trim(),
                                isBuiltIn = initial?.isBuiltIn ?: false,
                                typingSpeedMs = typingSpeedMs.coerceIn(10, 70),
                                mouthAnimationEnabled = mouthAnimationEnabled,
                                mouthX = mouthX.coerceIn(0.05f, 0.95f),
                                mouthY = mouthY.coerceIn(0.05f, 0.95f),
                                replyTextHex = replyTextHex.takeIf { it.matches(Regex("^#[0-9A-Fa-f]{6}$")) } ?: "#F5F1FF",
                                apiEnabled = initial?.apiEnabled ?: false
                            )
                        )
                    }
                },
                enabled = name.isNotBlank() && personality.isNotBlank() && model.isNotBlank()
            ) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

@Composable
private fun SettingsPage(
    preferences: NovaPreferences,
    secrets: SecretsStore,
    onPreferencesChange: (NovaPreferences) -> Unit,
    onPickWallpaper: () -> Unit,
    onReset: () -> Unit
) {
    val providers = listOf("DeepSeek", "Groq", "Google Gemini", "OpenAI", "Claude")
    val engines = listOf("Google", "DuckDuckGo", "Bing")
    val keyDrafts = remember { mutableStateMapOf<String, String>() }
    val savedKeyState = remember { mutableStateMapOf<String, Boolean>() }
    val availableModels = remember { mutableStateMapOf<String, List<String>>() }
    val validationMessages = remember { mutableStateMapOf<String, String>() }
    val checkingProviders = remember { mutableStateMapOf<String, Boolean>() }
    val scope = rememberCoroutineScope()
    var engineMenu by remember { mutableStateOf(false) }

    fun validateProviderKey(provider: String, key: String, saveOnSuccess: Boolean = false) {
        if (key.isBlank()) {
            validationMessages[provider] = "Сначала введи API-ключ."
            return
        }
        checkingProviders[provider] = true
        validationMessages[provider] = "Проверяю ключ и получаю список моделей…"
        scope.launch {
            try {
                val models = AiClient.listModels(provider, key)
                availableModels[provider] = models
                if (saveOnSuccess) {
                    secrets.save(provider, key)
                    keyDrafts[provider] = ""
                    savedKeyState[provider] = true
                }
                validationMessages[provider] = if (saveOnSuccess) {
                    "Ключ проверен и сохранён. Моделей: ${models.size}."
                } else {
                    "Ключ действителен. Доступно моделей: ${models.size}."
                }
                if (provider == preferences.provider && preferences.model !in models) {
                    onPreferencesChange(preferences.copy(model = models.first()))
                }
            } catch (error: Exception) {
                validationMessages[provider] = error.message ?: "Проверка ключа не прошла."
            } finally {
                checkingProviders[provider] = false
            }
        }
    }
    val suggestedModels = when (preferences.provider) {
        "DeepSeek" -> "deepseek-flash"
        "Groq" -> "openai/gpt-oss-120b"
        "OpenAI" -> "gpt-4o-mini"
        "Claude" -> "claude-sonnet-4-5"
        else -> "gemini-3.8-flash"
    }

    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 14.dp)) {
        item {
            Text("Настройки NOVA", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Внешний вид, поиск и подключение ИИ.", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
        }
        item {
            SettingsCard(title = "Поисковая система", icon = Icons.Filled.Language, panelAlpha = preferences.panelAlpha) {
                Box {
                    OutlinedButton(onClick = { engineMenu = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("${preferences.searchEngine}  ▾")
                    }
                    DropdownMenu(expanded = engineMenu, onDismissRequest = { engineMenu = false }) {
                        engines.forEach { engine ->
                            DropdownMenuItem(text = { Text(engine) }, onClick = {
                                onPreferencesChange(preferences.copy(searchEngine = engine))
                                engineMenu = false
                            })
                        }
                    }
                }
                Text("Поиск запускается выбранной системой. Прямые адреса сайтов открываются напрямую.", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
            }
        }
        item {
            SettingsCard(title = "ИИ по умолчанию", icon = Icons.Filled.SmartToy, panelAlpha = preferences.panelAlpha) {
                Text("Эти значения используются как стартовые при создании помощника. У каждого существующего помощника свои провайдер и модель — их можно изменить в разделе «Помощники».", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                Text("Провайдер по умолчанию", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    providers.forEach { provider ->
                        FilterChip(
                            selected = preferences.provider == provider,
                            onClick = {
                                onPreferencesChange(preferences.copy(provider = provider, model = when (provider) {
                                    "DeepSeek" -> "deepseek-flash"
                                    "Groq" -> "openai/gpt-oss-120b"
                                    "OpenAI" -> "gpt-4o-mini"
                                    "Claude" -> "claude-sonnet-4-5"
                                    else -> "gemini-3.8-flash"
                                }))
                            },
                            label = { Text(provider, fontSize = 11.sp) }
                        )
                    }
                }
                val modelsForProvider = availableModels[preferences.provider].orEmpty()
                if (modelsForProvider.isNotEmpty()) {
                    Text("Модели, доступные по ключу", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        modelsForProvider.chunked(2).forEach { group ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                group.forEach { modelName ->
                                    FilterChip(
                                        selected = preferences.model == modelName,
                                        onClick = { onPreferencesChange(preferences.copy(model = modelName)) },
                                        label = { Text(modelName, fontSize = 9.sp, maxLines = 1) }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = preferences.model,
                        onValueChange = { onPreferencesChange(preferences.copy(model = it)) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Модель") },
                        placeholder = { Text(suggestedModels) },
                        singleLine = true
                    )
                    Text("Сначала проверь API-ключ, чтобы получить модели, доступные именно тебе.", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
        item {
            SettingsCard(title = "API-ключи", icon = Icons.Filled.Tune, panelAlpha = preferences.panelAlpha) {
                Text("Каждый ключ шифруется локально через Android Keystore. Он не отправляется в NOVA-сервер — только выбранному ИИ-провайдеру.", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                providers.forEach { provider ->
                    val draft = keyDrafts[provider] ?: ""
                    val saved = savedKeyState[provider] ?: secrets.has(provider)
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(provider, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text(if (saved) "Сохранён" else "Не добавлен", fontSize = 10.sp, color = if (saved) Color(0xFF8FE1B1) else MaterialTheme.colorScheme.secondary)
                        }
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { keyDrafts[provider] = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("API-ключ $provider") },
                            placeholder = { Text(if (saved) "Ключ сохранён — введи новый для замены" else "Вставь API-ключ") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = { validateProviderKey(provider, draft, saveOnSuccess = true) },
                                enabled = draft.isNotBlank() && checkingProviders[provider] != true,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = preferences.panelAlpha.coerceIn(0.42f, 0.94f))
                                )
                            ) { Text(if (checkingProviders[provider] == true) "Проверка…" else "Проверить и сохранить") }
                            TextButton(
                                onClick = { validateProviderKey(provider, secrets.read(provider).orEmpty()) },
                                enabled = saved && checkingProviders[provider] != true
                            ) { Text("Проверить") }
                            TextButton(onClick = {
                                secrets.delete(provider)
                                keyDrafts[provider] = ""
                                savedKeyState[provider] = false
                                availableModels.remove(provider)
                                validationMessages.remove(provider)
                            }, enabled = saved) { Text("Удалить") }
                        }
                        validationMessages[provider]?.let { message ->
                            Text(
                                message,
                                fontSize = 10.sp,
                                color = if (message.startsWith("Ключ действителен") || message.startsWith("Ключ проверен")) Color(0xFF8FE1B1) else MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                    if (provider != providers.last()) HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                }
            }
        }
        item {
            SettingsCard(title = "Оформление", icon = Icons.Filled.Palette, panelAlpha = preferences.panelAlpha) {
                Text("Тема")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("dark" to "Тёмная", "light" to "Светлая").forEach { (value, label) ->
                        FilterChip(selected = preferences.theme == value, onClick = { onPreferencesChange(preferences.copy(theme = value)) }, label = { Text(label) })
                    }
                }
                Text("Акцентный цвет")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("#A78BFA", "#8B5CF6", "#D946EF", "#60A5FA", "#34D399").forEach { hex ->
                        Box(
                            Modifier.size(34.dp).clip(CircleShape).background(colorFromHex(hex))
                                .border(if (preferences.accentHex.equals(hex, true)) 3.dp else 1.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                                .clickable { onPreferencesChange(preferences.copy(accentHex = hex)) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (preferences.accentHex.equals(hex, true)) Icon(Icons.Filled.Check, contentDescription = "Выбран цвет", tint = Color.White, modifier = Modifier.size(17.dp))
                        }
                    }
                }
                SliderLine(
                    "Прозрачность панелей",
                    1f - preferences.panelAlpha,
                    0f..0.95f,
                    onChange = { onPreferencesChange(preferences.copy(panelAlpha = 1f - it)) },
                    display = "${((1f - preferences.panelAlpha) * 100).toInt()}%"
                )
                SliderLine("Скругление", preferences.cornerRadius, 8f..36f, onChange = { onPreferencesChange(preferences.copy(cornerRadius = it)) }, display = "${preferences.cornerRadius.toInt()} dp")
                SliderLine("Масштаб интерфейса", preferences.uiScale, 0.85f..1.15f, onChange = { onPreferencesChange(preferences.copy(uiScale = it)) }, display = "${(preferences.uiScale * 100).toInt()}%")
                SliderLine(
                    "Прозрачность иконок",
                    1f - preferences.iconAlpha,
                    0f..0.95f,
                    onChange = { onPreferencesChange(preferences.copy(iconAlpha = 1f - it)) },
                    display = "${((1f - preferences.iconAlpha) * 100).toInt()}%"
                )
            }
        }
        item {
            SettingsCard(title = "Обои", icon = Icons.Filled.Favorite, panelAlpha = preferences.panelAlpha) {
                Text("Можно выбрать изображение из галереи. Оно останется фоном после перезапуска.", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onPickWallpaper,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = preferences.panelAlpha.coerceIn(0.42f, 0.94f))
                        )
                    ) { Text("Выбрать из галереи") }
                    TextButton(onClick = { onPreferencesChange(preferences.copy(wallpaperUri = null)) }, enabled = preferences.wallpaperUri != null) { Text("Убрать") }
                }
                if (preferences.wallpaperUri != null) Text("Обои установлены", color = Color(0xFF8FE1B1), fontSize = 11.sp)
            }
        }
        item {
            SettingsCard(title = "Сброс", icon = Icons.Filled.Refresh, panelAlpha = preferences.panelAlpha) {
                Text("Вернуть оформление и параметры поиска к исходным. Сохранённые API-ключи не удаляются.", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                OutlinedButton(onClick = onReset) { Text("Сбросить настройки") }
            }
        }
        item {
            Text("NOVA 1.0.0 · Android 8–16 · Kotlin + Compose + WebView", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun SettingsCard(title: String, icon: ImageVector, panelAlpha: Float, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.animateContentSize(animationSpec = tween(200)),
        color = MaterialTheme.colorScheme.surface.copy(alpha = panelAlpha),
        shape = RoundedCornerShape(21.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x55D2C1FF))
    ) {
        Box {
            Box(
                Modifier.matchParentSize().background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.075f), Color.Transparent, Color(0x16100B2A))
                    )
                )
            )
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(31.dp).clip(RoundedCornerShape(10.dp))
                            .background(Color(0x665F42AA)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = Color(0xFFD8C5FF), modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(9.dp))
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                }
                content()
            }
        }
    }
}

@Composable
private fun SliderLine(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit, display: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontSize = 12.sp, modifier = Modifier.weight(1f))
            Text(display, fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun EmptyState(title: String, subtitle: String, panelAlpha: Float) {
    Surface(color = MaterialTheme.colorScheme.surface.copy(alpha = panelAlpha), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
private fun BrandMark(size: Dp) {
    Box(
        Modifier.size(size).clip(RoundedCornerShape(12.dp)).background(
            Brush.linearGradient(listOf(Color(0xFF9D75FF), Color(0xFF4F2E88)))
        ),
        contentAlignment = Alignment.Center
    ) {
        Text("✦", color = Color(0xFFF0E8FF), fontWeight = FontWeight.Black, fontSize = (size.value * 0.64f).sp)
    }
}

@Composable
private fun WallpaperLayer(uri: String?, blurRadius: Dp = 2.dp) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = uri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                if (!uri.isNullOrBlank()) {
                    context.contentResolver.openInputStream(Uri.parse(uri))?.use { stream ->
                        BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    }
                } else {
                    BitmapFactory.decodeResource(context.resources, R.drawable.nova_sakura_bg)?.asImageBitmap()
                }
            }.getOrNull()
        }
    }
    bitmap?.let { image ->
        Image(
            bitmap = image,
            contentDescription = null,
            modifier = Modifier.fillMaxSize().blur(blurRadius),
            contentScale = ContentScale.Crop
        )
    }
}

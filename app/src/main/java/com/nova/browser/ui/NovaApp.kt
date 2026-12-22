@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.nova.browser.ui
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize

import android.content.Context
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.horizontalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Info
import androidx.compose.ui.graphics.luminance
import com.nova.browser.briefing.Feed
import com.nova.browser.briefing.Topic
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
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.ArrowForward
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import androidx.compose.runtime.DisposableEffect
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
    Browser("Браузер"), Yuki("Юки"), Library("Библиотека"), Assistants("Помощники"), Settings("Настройки"), Tetris("Тетрис"), CompanionRoom("Юки"), Cups("Кружки")
}

@Composable
fun NovaApp() {
    val context = LocalContext.current
    val store = remember { NovaStore(context) }
    val secrets = remember { SecretsStore(context) }
    val scope = rememberCoroutineScope()

    var preferences by remember { mutableStateOf(store.loadPreferences()) }
    var page by remember { mutableStateOf(NovaPage.Browser) }
    var cupOrigin by remember { mutableStateOf(NovaPage.Library) }
    var connectionAssistantId by remember { mutableStateOf<String?>(null) }
    var tabs by remember { mutableStateOf(listOf(BrowserTab(url = if (preferences.startPage == "search") BrowserUtils.homeUrl(preferences.searchEngine) else "about:blank"))) }
    var activeTabId by remember { mutableStateOf(tabs.first().id) }
    val webViews = remember { mutableStateMapOf<String, WebView>() }
    val progressByTab = remember { mutableStateMapOf<String, Int>() }
    DisposableEffect(Unit) {
        onDispose {
            webViews.values.toList().forEach { view ->
                (view.parent as? android.view.ViewGroup)?.removeView(view)
                view.stopLoading()
                view.destroy()
            }
            webViews.clear()
        }
    }
    var history by remember { mutableStateOf(store.loadHistory()) }
    var bookmarks by remember { mutableStateOf(store.loadBookmarks()) }
    var yukiProfile by remember { mutableStateOf(store.loadYukiProfile(preferences.provider, preferences.model) { !secrets.read(it, "yuki").isNullOrBlank() }) }
    var assistants by remember { mutableStateOf(store.loadAssistants(preferences.provider, preferences.model) { false }) }
    val assistantChats = remember {
        mutableStateMapOf(preferences.assistantId to store.loadChat(preferences.assistantId))
    }
    val requests = remember { mutableMapOf<String, Job>() }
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
    val activeApiKeyAvailable = secrets.has(activeProvider, activeAssistant.id)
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
        progressByTab.remove(tabId)
        webViews.remove(tabId)?.let { view ->
            runCatching {
                view.stopLoading()
                (view.parent as? android.view.ViewGroup)?.removeView(view)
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

        requests[assistantId] = scope.launch(start = kotlinx.coroutines.CoroutineStart.LAZY) {
            try {
                val reply = if (!targetAssistant.apiEnabled || (assistantId=="yuki" && CompanionLines.isJoke(message))) {
                    delay(kotlin.random.Random.nextLong(500,1501))
                    CompanionLines.reply(targetAssistant,message,previous.lastOrNull { it.role=="assistant" }?.text)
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
                            previousMessages = previous.filterNot { it.localArchive }.takeLast(16).map { it.role to it.text },
                            userMessage = message
                        ) { chunk ->
                            coroutineContext.ensureActive()
                            streamed.append(chunk)
                            val now = System.currentTimeMillis()
                            if (now - lastPublishedAt >= 40L) {
                                val snapshot = streamed.toString()
                                launch(Dispatchers.Main.immediate) { streamingAssistantTexts[assistantId] = snapshot }
                                lastPublishedAt = now
                            }
                        }
                        if (streamed.isNotEmpty()) {
                            streamingAssistantTexts[assistantId] = streamed.toString()
                        }
                        streamed.toString()
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (streamError: Exception) {
                        coroutineContext.ensureActive()
                        if (streamed.isNotEmpty()) {
                            streamingAssistantTexts[assistantId] = streamed.toString()
                            chatErrors[assistantId] = "Связь прервалась. Сохранена только часть ответа."
                            streamed.toString()
                        } else if (streamError is com.nova.browser.ai.StreamUnavailable) AiClient.reply(
                            provider = provider,
                            model = model,
                            apiKey = apiKey,
                            systemPrompt = systemPrompt,
                            previousMessages = previous.filterNot { it.localArchive }.takeLast(16).map { it.role to it.text },
                            userMessage = message
                        ) else throw streamError
                    }
                }
                coroutineContext.ensureActive()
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
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                val reason = error.message ?: "Не удалось получить ответ от ИИ."
                if (assistantId=="yuki" && streamingAssistantTexts[assistantId].isNullOrBlank()) {
                    val local = CompanionLines.reply(targetAssistant,message,previous.lastOrNull { it.role=="assistant" }?.text)
                    val result = updatedMessages + ChatMessage("assistant",local)
                    assistantChats[assistantId] = result
                    store.saveChat(assistantId,result)
                    chatErrors[assistantId] = "Локальный ответ · $reason"
                } else chatErrors[assistantId] = reason
            } finally {
                if (streamingAssistantTexts[assistantId].isNullOrBlank()) {
                    streamingAssistantTexts.remove(assistantId)
                    streamingAssistantComplete.remove(assistantId)
                }
                sendingAssistantIds = sendingAssistantIds - assistantId
                requests.remove(assistantId)
            }
        }
        requests.getValue(assistantId).start()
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
                check(secrets.read(provider, assistantId) == apiKey) { "Ключ изменился. Повтори проверку." }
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
                if (activeTab.url != "about:blank" && view?.canGoBack() == true) view.goBack() else if (activeTab.url != "about:blank" && preferences.backHome) navigate("about:blank")
                else (context as? android.app.Activity)?.moveTaskToBack(true)
            }
            NovaPage.Cups -> page = cupOrigin
            else -> page = NovaPage.Browser
        }
    }

    val pageEntryProgress = remember { Animatable(1f) }
    LaunchedEffect(page, preferences.animations) {
        if (!preferences.animations || !android.animation.ValueAnimator.areAnimatorsEnabled()) { pageEntryProgress.snapTo(1f); return@LaunchedEffect }
        pageEntryProgress.snapTo(0.94f)
        pageEntryProgress.animateTo(1f, animationSpec = tween(durationMillis = 220))
    }
    val accent = colorFromHex(preferences.accentHex)
    val light = preferences.theme=="light" || (preferences.theme=="auto" && !androidx.compose.foundation.isSystemInDarkTheme())
    val colors = if (light) {
        lightColorScheme(
            primary = androidx.compose.ui.graphics.lerp(accent, Color.Black, 0.39f),
            onPrimary = Color.White,
            secondary = Color(0xFF7752B9),
            background = Color(0xFFF6F1FF),
            surface = Color(0xFFE8F6FF),
            onSurface = Color(0xFF211A2B)
        )
    } else {
        darkColorScheme(
            primary = accent,
            primaryContainer = Color(0xFF51368A), onPrimaryContainer = Color.White,
            onPrimary = Color(0xFF0F1220),
            secondary = Color(0xFFE1E2ED),
            background = Color(0xFF0F1220),
            surface = Color(0xFF0F1220),
            surfaceVariant = Color(0xFF232840),
            onSurface = Color(0xFFFFFFFF)
        )
    }

    val backgroundGradient = if (light) {
        listOf(Color(0xFFEEF2FF), Color(0xFFF7F0FF), Color(0xFFE8F6FF))
    } else {
        listOf(Color(0xFF0F1220), Color(0xFF171B30), Color(0xFF1A1D2E))
    }

    val density = LocalDensity.current
    val editing = WindowInsets.ime.getBottom(density) > 0
    CompositionLocalProvider(LocalOptions provides preferences.copy(animations = preferences.animations && android.animation.ValueAnimator.areAnimatorsEnabled()),
        LocalDensity provides Density(density.density * preferences.uiScale, density.fontScale)) {
    MaterialTheme(colorScheme = colors, shapes = androidx.compose.material3.Shapes(
        small = RoundedCornerShape(14.dp), medium = RoundedCornerShape(20.dp),
        large = RoundedCornerShape(24.dp), extraLarge = RoundedCornerShape(28.dp))) {
        NovaGreeting {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!editing) NovaNavigationBar(current = page, iconAlpha = preferences.iconAlpha, panelAlpha = preferences.panelAlpha, onSelect = { page = it })
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(backgroundGradient)
                        )
                        .padding(innerPadding).consumeWindowInsets(innerPadding)
                ) {
                    if (preferences.wallpaperUri != null) {
                    WallpaperLayer(preferences.wallpaperUri, blurRadius = 14.dp)
                    Box(
                        Modifier.fillMaxSize().background(
                            Brush.verticalGradient(
                                if (light) listOf(Color(0xEFFFFBFF), Color(0xDDF4F1FF))
                                else listOf(Color(0xB70C0D1C), Color(0xE00D0D1C), Color(0xF40B0C17))
                            )
                        )
                    )
                    }
                    Box(
                        Modifier.fillMaxSize().padding(horizontal = 12.dp)
                            .graphicsLayer {
                                alpha = pageEntryProgress.value
                                translationY = (1f - pageEntryProgress.value) * 18.dp.toPx()
                            }
                            .imePadding()
                    ) {
                        when (page) {
                            NovaPage.Browser -> BrowserPage(
                                tab = activeTab,
                                tabs = tabs,
                                searchEngine = preferences.searchEngine,
                                homeAssistant = activeAssistant,
                                recent = if (preferences.saveHistory) history else emptyList(),
                                update = ::updatePreferences,
                                loadProgress = progressByTab[activeTab.id] ?: 0,
                                reportProgress = { id, value -> if (id in webViews) progressByTab[id] = value },
                                providerName = activeProvider,
                                apiConnected = activeAssistant.apiEnabled && activeApiKeyAvailable,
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
                                    if (store.loadPreferences().saveHistory && tabs.any { it.id == tabId }) {
                                        store.addHistory(HistoryEntry(url = url, title = title.ifBlank { url }))
                                        history = store.loadHistory()
                                    }
                                },
                                webViews = webViews,
                                onBack = {
                                    val view = webViews[activeTabId]
                                    if (activeTab.url != "about:blank" && view?.canGoBack() == true) view.goBack() else navigate("about:blank")
                                },
                                onHome = { navigate("about:blank") },
                                onReload = { webViews[activeTabId]?.reload() }
                            )
                            NovaPage.CompanionRoom -> CompanionPage(chat={
                                ensureAssistantChat("yuki")
                                updatePreferences(preferences.copy(assistantId="yuki"))
                                page=NovaPage.Yuki
                            }, game={cupOrigin=NovaPage.CompanionRoom; page=NovaPage.Cups})
                            NovaPage.Cups -> CupsPage()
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
                                agents = { page = NovaPage.Assistants },
                                sending = activeAssistantSending,
                                error = activeChatError,
                                onSend = ::sendChatMessage,
                                onClear = {
                                    if (!activeAssistantSending) {
                                        assistantChats[activeAssistant.id] = emptyList()
                                        streamingAssistantTexts.remove(activeAssistant.id)
                                        streamingAssistantComplete.remove(activeAssistant.id)
                                        streamedReplyTimestamps.remove(activeAssistant.id)
                                        store.clearChat(activeAssistant.id)
                                        chatErrors.remove(activeAssistant.id)
                                    }
                                },
                                onOpenSettings = { connectionAssistantId = activeAssistant.id }
                            )
                            NovaPage.Library -> LibraryPage(
                                history = history,
                                games = { page = NovaPage.Tetris },
                                cups = { cupOrigin=NovaPage.Library; page = NovaPage.Cups },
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
                                    requests.remove(id)?.cancel()
                                    streamingAssistantTexts.remove(id)
                                    streamingAssistantComplete.remove(id)
                                    streamedReplyTimestamps.remove(id)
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
                                    importBackup = { backup, replace ->
                                        if ("yuki" in sendingAssistantIds) false else {
                                            val merged = backup.merge(assistantChats["yuki"] ?: store.loadChat("yuki"))
                                            store.saveChat("yuki",merged)
                                            assistantChats["yuki"] = merged
                                            val cp = context.companionPrefs()
                                            val edit = cp.edit()
                                            for ((key,value) in mapOf("pets" to backup.pets, "points" to backup.score.points,
                                                "streak" to backup.score.streak,"best" to backup.score.best))
                                                edit.putInt(key,maxOf(cp.getInt(key,0),value))
                                            if (replace) {
                                                edit.putString("name",backup.name).putBoolean("sound",backup.sound)
                                                    .putBoolean("vibrate",backup.vibrate).putInt("level",backup.level)
                                                updatePreferences(preferences.copy(theme=backup.theme))
                                            }
                                            edit.apply()
                                            true
                                        }
                                    },
                                    preferences = preferences,
                                    secrets = secrets,
                                    yuki = yukiProfile,
                                    saveYuki = ::saveAssistantProfile,
                                    openAgents = { page = NovaPage.Assistants },
                                    connect = { connectionAssistantId = it },
                                    library = { page = NovaPage.Library },
                                    open = ::navigate,
                                    tabs = tabs,
                                    closeTab = ::closeTab,
                                    selectTab = { activeTabId = it; page = NovaPage.Browser },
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
}

@Composable
private fun NovaNavigationBar(current: NovaPage, iconAlpha: Float, panelAlpha: Float, onSelect: (NovaPage) -> Unit) {
    NavigationBar(
        modifier = Modifier
            .padding(horizontal = 10.dp, vertical = 7.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha=.16f), RoundedCornerShape(24.dp)),
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = (panelAlpha + .22f).coerceIn(.82f,1f)),
        tonalElevation = 0.dp
    ) {
        val items = listOf(
            Triple(NovaPage.Browser,tr("Поиск","Search"),NovaIcons.Language),
            Triple(NovaPage.Yuki,tr("Чат","Chat"),NovaIcons.SmartToy),
            Triple(NovaPage.CompanionRoom,tr("Моя Юки","My Yuki"),NovaIcons.Favorite),
            Triple(NovaPage.Library,tr("Архив","Library"),NovaIcons.Bookmark),
            Triple(NovaPage.Settings,tr("Меню","Menu"),NovaIcons.Settings)
        )
        items.forEach { (target, label, icon) ->
            val iconScale by animateFloatAsState(
                targetValue = if (current == target) 1.08f else 1f,
                animationSpec = tween(if (LocalOptions.current.animations) 240 else 0),
                label = "navigationIconScale"
            )
            NavigationBarItem(
                selected = current == target,
                onClick = { onSelect(target) },
                icon = {
                    Icon(icon,label,Modifier.size(24.dp).scale(iconScale).alpha(iconAlpha),
                        tint = if (current == target) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha=.75f))
                },
                label = { Text(label, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                alwaysShowLabel = false,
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
    homeAssistant: AssistantProfile,
    recent: List<HistoryEntry>,
    update: (NovaPreferences) -> Unit,
    loadProgress: Int,
    reportProgress: (String, Int) -> Unit,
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
    var focused by remember { mutableStateOf(false) }
    var tabMenu by remember { mutableStateOf(false) }

    val latestVisit by rememberUpdatedState(onPageFinished)
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(tab.url) {
        address = tab.url.takeUnless { it == "about:blank" }.orEmpty()
    }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BrandMark(size = 34.dp)
            Column(Modifier.weight(1f)) {
                Text("NOVA", fontSize = 20.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Text("$searchEngine  ·  " + tr("Вкладок: ","Tabs: ") + tabs.size, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
            }
            Box {
                IconButton(onClick = { tabMenu = true }) {
                    Icon(NovaIcons.Tab, contentDescription = tr("Вкладки: ${tabs.size}","Tabs: ${tabs.size}"))
                }
                DropdownMenu(expanded = tabMenu, onDismissRequest = { tabMenu = false },
                    shape = RoundedCornerShape(22.dp), containerColor = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha=.16f))) {
                    tabs.forEach { item ->
                        DropdownMenuItem(
                            leadingIcon = { Icon(NovaIcons.Tab,null,tint=if(item.id==tab.id) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(.6f)) },
                            text = {
                                Column {
                                    Text(item.title.ifBlank { "Новая вкладка" }, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(item.url, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                                }
                            },
                            onClick = { onSelectTab(item.id); tabMenu = false },
                            trailingIcon = {
                                IconButton(onClick = { onCloseTab(item.id); tabMenu = false }) {
                                    Icon(NovaIcons.Close, contentDescription = tr("Закрыть вкладку","Close tab"), modifier = Modifier.size(18.dp))
                                }
                            }
                        )
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    DropdownMenuItem(text = { Text(tr("+ Новая вкладка","+ New tab")) }, onClick = { onNewTab(); tabMenu = false })
                }
            }
            IconButton(onClick = onOpenAssistant) { Icon(NovaIcons.SmartToy, contentDescription = tr("Чат с помощником","Assistant chat")) }
            IconButton(onClick = onNewTab) { Icon(NovaIcons.Add, contentDescription = tr("Новая вкладка","New tab")) }
        }

        if (tab.url != "about:blank") {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = panelAlpha.coerceIn(.60f,1f)),
                shape = CircleShape,
                shadowElevation = if (focused) 8.dp else 1.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, if (focused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha=.16f))
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(NovaIcons.Language, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        modifier = Modifier.weight(1f).onFocusChanged { focused = it.isFocused },
                        singleLine = true,
                        placeholder = { Text(tr("Поиск или адрес сайта","Search or type a URL"), fontSize = 13.sp) },
                        textStyle = MaterialTheme.typography.bodyLarge,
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
                    }) { Icon(NovaIcons.ArrowForward, contentDescription = tr("Перейти","Go"), tint = MaterialTheme.colorScheme.primary) }
                }
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToolButton(tr("Назад","Back"), NovaIcons.ArrowBack, onBack, panelAlpha)
                ToolButton(tr("Домой","Home"), NovaIcons.Home, onHome, panelAlpha)
                ToolButton(tr("Обновить","Reload"), NovaIcons.Refresh, onReload, panelAlpha)
                ToolButton(tr("Закладка","Bookmark"), NovaIcons.Bookmark, onBookmark, panelAlpha)
                ToolButton(tr("История","History"), NovaIcons.History, onOpenLibrary, panelAlpha)
            }
        }

        Surface(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            color = Color.Transparent,
            shape = RoundedCornerShape(if (tab.url == "about:blank") 0.dp else cornerRadius.dp)
        ) {
            Box(Modifier.fillMaxSize()) {
            if (tab.url == "about:blank") {
                StartPage(homeAssistant,recent,apiConnected,providerName,update,onQuickLink,
                    onOpenAssistant,onOpenLibrary,onOpenTetris,onOpenConnection)
            } else {
                key(tab.id) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { viewContext ->
                            webViews[tab.id] ?: createWebView(
                                context = viewContext,
                                onUrlChanged = { url -> onUrlChanged(tab.id, url) },
                                onVisitedPage = { url, title -> latestVisit(tab.id, url, title) },
                                onProgressChanged = { progress -> reportProgress(tab.id, progress) }
                            ).also { created ->
                                webViews[tab.id] = created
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
    installDownloads()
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
        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
            request.isForMainFrame && request.url.scheme?.lowercase() !in setOf("http", "https")
        override fun onPageStarted(view: WebView, url: String, favicon: android.graphics.Bitmap?) {
            onUrlChanged(url)
        }
        override fun onPageFinished(view: WebView, url: String) {
            if (view.url != url) return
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
            modifier = Modifier.size(48.dp).clickable(onClick = onClick),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(21.dp), tint = MaterialTheme.colorScheme.secondary)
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
    agents: () -> Unit,
    onLocalPhrase: () -> Unit
) {
    var input by androidx.compose.runtime.saveable.rememberSaveable(assistant.id) { mutableStateOf("") }
    val voiceContext = LocalContext.current
    val voice = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        result.data?.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let { input = it }
    }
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
    val ink = colorFromHex(assistant.replyTextHex)
    val paper = MaterialTheme.colorScheme.surface
    val contrast = (maxOf(ink.luminance(),paper.luminance()) + .05f) / (minOf(ink.luminance(),paper.luminance()) + .05f)
    val replyColor = if (contrast >= 4.5f) ink else MaterialTheme.colorScheme.onSurface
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

    val animateChat = LocalOptions.current.animations
    val streamScrollBucket = streamingText.length / 36
    LaunchedEffect(assistant.id, messages.size, sending, error, streamScrollBucket, streamingComplete) {
        val itemCount = messages.size +
            (if (messages.isEmpty()) 1 else 0) +
            (if (streamingText.isNotBlank()) 1 else 0) +
            (if (sending && streamingText.isBlank()) 1 else 0) +
            (if (error != null) 1 else 0)
        if (itemCount > 0) {
            if (animateChat) chatListState.animateScrollToItem(itemCount - 1)
            else chatListState.scrollToItem(itemCount - 1)
        }
    }

    val compactChat = WindowInsets.ime.getBottom(LocalDensity.current)>0 || androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 420
    val speakingNow = mouthOpen && assistant.mouthAnimationEnabled && LocalOptions.current.animations
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (!compactChat) Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface.copy(alpha = (panelAlpha * 0.92f).coerceIn(0.12f, 0.96f)),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.primary.copy(alpha = if (sending) 0.42f else 0.22f)
            )
        ) {
            Box {
                Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 112.dp).padding(start = 14.dp, end = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        tr("ЛИЧНЫЙ ПОМОЩНИК","PERSONAL ASSISTANT"),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(assistant.name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(
                        when {
                            sending && offlineMode -> tr("Отвечает · офлайн","Replying offline")
                            sending && !apiKeyAvailable -> tr("Отвечает · API-ключ не найден","Missing API key")
                            sending -> tr("Отвечает · $provider · $model","Replying · $provider · $model")
                            offlineMode -> tr("Офлайн · локальные ответы","Offline · local replies")
                            !apiKeyAvailable -> tr("API включён · ключ не найден","API enabled · missing key")
                            else -> "API · $provider · $model"
                        },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        if (assistant.id == "yuki") when {
                            error != null -> "Тц… Проверим настройки?"
                            sending -> "Секунду, я думаю!"
                            mouthOpen -> "Слушай внимательно…"
                            messages.isEmpty() -> "О, опять ты? Привет…"
                            else -> "Ну как, помогла?"
                        }
                        else assistant.style,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(Modifier.horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (validatingApi) LinearProgressIndicator(Modifier.width(20.dp))
                        Switch(
                            checked = apiEnabled,
                            onCheckedChange = onToggleApiMode,
                            enabled = !validatingApi && !sending,
                            modifier = Modifier.size(width = 52.dp, height = 48.dp)
                        )
                        IconButton(onClick = { showReplyColorDialog = true }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Filled.Palette, contentDescription = tr("Цвет текста ответов","Reply text color"), modifier = Modifier.size(17.dp))
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(NovaIcons.Tune, contentDescription = tr("Настройки помощника","Assistant settings"), modifier = Modifier.size(17.dp))
                        }
                        IconButton(
                            onClick = onClear,
                            enabled = !sending,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(NovaIcons.Delete, contentDescription = tr("Очистить чат","Clear chat"), modifier = Modifier.size(17.dp))
                        }
                    }
                }
                Box(
                    modifier = Modifier.size(94.dp),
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
                        size = 92.dp,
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
                                        offlineMode && assistant.id == "yuki" -> "Ну вот ты и здесь. Я, между прочим, не скучала…"
                                        offlineMode -> assistant.name + " на связи в автономном режиме."
                                        else -> "Ну? Что будем разбирать?"
                                    },
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    if (offlineMode) {
                                        tr("Пока отвечаю подготовленными локальными фразами. Для свободного диалога подключи API.","Offline replies use local phrases. Connect an API for full conversations.")
                                    } else {
                                        tr("Напиши вопрос — ответ появится постепенно, а аватар будет двигать ртом во время речи.","Ask a question to start a conversation.")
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
                val animateThisMessage = animateChat && !fromUser && messageKey == activeTypewriterKey
                if (!isBeingShownAsStream) AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(animationSpec = tween(if(animateChat) 200 else 0)) +
                        slideInVertically(animationSpec = tween(if(animateChat) 220 else 0), initialOffsetY = { it / 10 })
                ) {
                    if (fromUser) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Surface(
                                modifier = Modifier.widthIn(max = 320.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = panelAlpha),
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Column(Modifier.padding(horizontal = 13.dp, vertical = 10.dp)) {
                                    Text(tr("Ты","You"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f), fontWeight = FontWeight.Bold)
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
                                modifier = Modifier.widthIn(max = 320.dp),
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
                                            replyTextColor = replyColor,
                                            animate = true,
                                            onMouthState = { mouthOpen = it },
                                            onFinished = {
                                                if (activeTypewriterKey == messageKey) activeTypewriterKey = null
                                                mouthOpen = false
                                            }
                                        )
                                    } else {
                                        Text(message.text, fontSize = 15.sp, lineHeight = 23.sp, color = replyColor, fontWeight = FontWeight.Medium)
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
                            modifier = Modifier.widthIn(max = 320.dp),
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
                                    replyTextColor = replyColor,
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
                        TypingDots()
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

        if (!compactChat) Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            if (assistant.id=="yuki") {
                TextButton(onClick={onSend("Расскажи анекдот")},enabled=!sending,modifier=Modifier.height(48.dp)) {
                    Text(if (messages.lastOrNull { it.role=="user" }?.text=="Расскажи анекдот") tr("Ещё","Another") else tr("Анекдот","Joke"))
                }
                TextButton(onClick={onSend("Расскажи что-нибудь")},enabled=!sending,modifier=Modifier.height(48.dp)) { Text(tr("Расскажи","Story")) }
            }
            TextButton(onClick=agents,modifier=Modifier.height(48.dp)) { Text(tr("Помощники","Assistants")) }
            TextButton(onClick=onLocalPhrase,enabled=!sending,modifier=Modifier.height(48.dp)) { Text(tr("Фраза","Phrase")) }
        }
        Surface(
            modifier = Modifier,
            color = MaterialTheme.colorScheme.surface.copy(alpha = panelAlpha),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(Modifier.fillMaxWidth().padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick={
                    runCatching {
                        voice.launch(Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                            .putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL,android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM))
                    }.onFailure { android.widget.Toast.makeText(voiceContext,"Голосовой ввод недоступен",0).show() }
                }) { Icon(NovaIcons.Mic,tr("Голосовой ввод","Voice input")) }
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(tr("Напиши ","Message ") + assistant.name + "…", fontSize = 13.sp) },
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
                ) { Icon(NovaIcons.Send, contentDescription = tr("Отправить","Send"), tint = MaterialTheme.colorScheme.primary) }
            }
        }
    }
    if (showReplyColorDialog) {
        val replyColors = listOf("#F5F1FF", "#D9D0FF", "#BCEBFF", "#FFD9E8", "#D4F8E3", "#FFE7B8")
        AlertDialog(
            onDismissRequest = { showReplyColorDialog = false },
            title = { Text(tr("Цвет ответов · ${assistant.name}","Reply color · ${assistant.name}")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(tr("Выбери оттенок, который хорошо читается на тёмном фоне.","Choose a color with good contrast."), fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                    FlowRow(verticalArrangement=Arrangement.spacedBy(6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        replyColors.forEach { hex ->
                            Box(
                                Modifier.size(32.dp).clip(CircleShape).background(colorFromHex(hex))
                                    .border(if (replyColorDraft.equals(hex, true)) 3.dp else 1.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                                    .clickable { replyColorDraft = hex },
                                contentAlignment = Alignment.Center
                            ) {
                                if (replyColorDraft.equals(hex, true)) Icon(NovaIcons.Check, contentDescription = tr("Выбран","Selected"), tint = Color(0xFF21152E), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    OutlinedTextField(
                        value = replyColorDraft,
                        onValueChange = { replyColorDraft = it },
                        label = { Text(tr("HEX-цвет","HEX color")) },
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
                ) { Text(tr("Сохранить","Save")) }
            },
            dismissButton = { TextButton(onClick = { showReplyColorDialog = false }) { Text(tr("Отмена","Cancel")) } }
        )
    }
}

@Composable
internal fun AssistantStageCharacter(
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
        val safeSpeed = speedMs.coerceIn(10, 70)
        while (visibleCodePoints < totalCodePoints) {
            val currentCount = visibleCodePoints
            val step = maxOf(if (safeSpeed <= 16) 2 else 1, (totalCodePoints - currentCount) / 36)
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
            latestMouthState(pause == 0L && !Character.isWhitespace(lastCodePoint))
            val spaceDelay = if (Character.isWhitespace(lastCodePoint)) 12L else 0L
            delay(safeSpeed.toLong() + pause + spaceDelay)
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
                val step = maxOf(if (safeSpeed <= 16) 2 else 1, (total - currentCount) / 36)
                val nextCount = (currentCount + step).coerceAtMost(total)
                val prefix = codePointPrefix(currentText, nextCount)
                val lastCodePoint = currentText.codePointBefore(prefix.length)
                visibleCodePoints = nextCount
                val pause = when (lastCodePoint) {
                    '.'.code, '!'.code, '?'.code, '…'.code -> 150L
                    ','.code, ';'.code, ':'.code -> 85L
                    10 -> 70L
                    else -> 0L
                }
                latestMouthState(pause == 0L && !Character.isWhitespace(lastCodePoint))
                val spaceDelay = if (Character.isWhitespace(lastCodePoint)) 12L else 0L
                delay(safeSpeed.toLong() + pause + spaceDelay)
            } else if (latestComplete) {
                latestMouthState(false)
                latestFinished()
                break
            } else {
                latestMouthState(false)
                delay(60L)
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
    games: () -> Unit,
    cups: () -> Unit,
    history: List<HistoryEntry>,
    bookmarks: List<Bookmark>,
    panelAlpha: Float,
    onOpen: (String) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    var selected by remember { mutableStateOf("Закладки") }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(tr("Библиотека","Library"), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        val libraryContext = LocalContext.current
        Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick=cups,modifier=Modifier.height(48.dp)) { Text(tr("Кружки","Cups")) }
            OutlinedButton(onClick=games,modifier=Modifier.height(48.dp)) { Text(tr("Тетрис","Tetris")) }
            OutlinedButton(onClick={libraryContext.openDownloads()},modifier=Modifier.height(48.dp)) { Text(tr("Загрузки","Downloads")) }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = selected == "Закладки", onClick = { selected = "Закладки" }, label = { Text(tr("Закладки (${bookmarks.size})","Bookmarks (${bookmarks.size})")) })
            FilterChip(selected = selected == "История", onClick = { selected = "История" }, label = { Text(tr("История (${history.size})","History (${history.size})")) })
        }
        if (selected == "История") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onClearHistory, enabled = history.isNotEmpty()) { Text(tr("Очистить историю","Clear history")) }
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (selected == "Закладки") {
                if (bookmarks.isEmpty()) item { EmptyState(tr("Здесь пока нет закладок","No bookmarks yet"), tr("Нажми на значок закладки в браузере, чтобы сохранить сайт.","Tap the bookmark icon to save a page."), panelAlpha) }
                items(bookmarks, key = { it.url }) { item ->
                    LibraryItem(title = item.title, subtitle = item.url, panelAlpha = panelAlpha, onClick = { onOpen(item.url) }, trailing = {
                        IconButton(onClick = { onRemoveBookmark(item.url) }) { Icon(NovaIcons.Delete, contentDescription = tr("Удалить закладку","Remove bookmark")) }
                    })
                }
            } else {
                if (history.isEmpty()) item { EmptyState(tr("История пуста","No history"), tr("Открытые страницы появятся здесь.","Visited pages will appear here."), panelAlpha) }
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
                Text(tr("Помощники","Assistants"), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(tr("Выбирай Юки или создай своего персонажа.","Choose Yuki or create an assistant."), fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
            }
            Button(
                onClick = { creating = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = panelAlpha.coerceIn(0.42f, 0.94f))
                )
            ) { Icon(NovaIcons.Add, contentDescription = null); Text(tr("Создать","Create")) }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items(assistants, key = { it.id }) { profile ->
                Surface(
                    modifier = Modifier,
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
                            if (profile.id == selectedId) Text(tr("Выбран","Selected"), fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            TextButton(onClick = { onSelect(profile.id) }) { Text(tr("Выбрать","Select")) }
                            if (profile.isBuiltIn) {
                                TextButton(onClick = { onConfigureConnection(profile) }) {
                                    Text("API", fontSize = 10.sp)
                                }
                                IconButton(onClick = { showYukiLockNotice = true }) {
                                    Icon(NovaIcons.Tune, contentDescription = "Характер и оформление Юки заблокированы")
                                }
                            } else {
                                IconButton(onClick = { editing = profile }) {
                                    Icon(NovaIcons.Tune, contentDescription = tr("Настроить помощника","Edit assistant"))
                                }
                                IconButton(onClick = { onDelete(profile.id) }) {
                                    Icon(NovaIcons.Delete, contentDescription = tr("Удалить","Delete"))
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
            title = { Text(tr("Юки · встроенный помощник","Yuki · built-in assistant")) },
            text = { Text(tr("Характер Юки сохранён. Открой «Меню → Юки», чтобы изменить стиль ответов и анимацию.","Yuki keeps her personality. Open Menu → Yuki to change her style and motion.")) },
            confirmButton = {
                TextButton(onClick = { showYukiLockNotice = false }) { Text(tr("Понял","OK")) }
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


    var provider by remember(profile.id, profile.provider) {
        mutableStateOf(profile.provider.ifBlank { defaultProvider })
    }
    var model by remember(profile.id, profile.provider, profile.model) {
        mutableStateOf(profile.model.ifBlank { defaultModel })
    }
    var apiKeyDraft by remember(profile.id) {
        mutableStateOf("")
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
                val checkedProvider = provider
                val checkedDraft = apiKeyDraft
                val models = AiClient.listModels(checkedProvider, candidate)
                if (provider != checkedProvider || apiKeyDraft != checkedDraft) return@launch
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
        title = { Text(tr("Подключение ИИ · ","AI connection · ") + profile.name) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 535.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    tr("Провайдер, модель и API-ключ сохраняются отдельно для этого помощника. Ключ шифруется Android Keystore и не используется другими агентами.","Provider, model and encrypted API key are saved separately for this assistant."),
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
                        Icon(NovaIcons.SmartToy, contentDescription = null, tint = Color(0xFFCAB6FF), modifier = Modifier.size(25.dp))
                        Column(Modifier.weight(1f).padding(start = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(tr("Текущий провайдер","Current provider"), fontSize = 10.sp, color = Color(0xFFD4C8F6))
                            Text(provider, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(
                                if (keySaved) tr("Ключ сохранён • проверка доступна","Key saved · ready to verify") else tr("Ключ не добавлен • офлайн","No key · offline"),
                                fontSize = 10.sp,
                                color = if (keySaved) Color(0xFF9DEBC0) else Color(0xFFD4C8F6)
                            )
                        }
                        if (provider == profile.provider) Icon(NovaIcons.Check, contentDescription = tr("Активный провайдер","Active provider"), tint = Color(0xFFBFA6FF))
                    }
                }
                Text(tr("Доступные провайдеры","Available providers"), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                providers.forEach { option ->
                    val selected = provider == option
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable {
                            provider = option
                            model = suggestedModelName(option)
                            apiKeyDraft = ""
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
                                    "Google Gemini" -> NovaIcons.Language
                                    "OpenAI" -> NovaIcons.Tune
                                    "Groq" -> NovaIcons.SportsEsports
                                    else -> NovaIcons.SmartToy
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
                            if (selected) Icon(NovaIcons.Check, contentDescription = tr("Выбран","Selected"), tint = Color(0xFFD3BFFF))
                        }
                    }
                }
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(tr("Модель","Model")) },
                    singleLine = true
                )
                if (availableModels.isNotEmpty()) {
                    Choice(tr("Доступные модели","Available models"),model,availableModels.map { it to it }) {model=it}
                }
                OutlinedTextField(
                    value = apiKeyDraft,
                    onValueChange = { apiKeyDraft = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(tr("API-ключ $provider","$provider API key")) },
                    placeholder = {
                        Text(if (keySaved) tr("Ключ уже сохранён — оставь поле пустым или введи новый","Leave blank to keep your saved key") else tr("Вставь ключ для этого помощника","Enter a key for this assistant"))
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
                        Text(if (checking) tr("Проверка…","Checking…") else if (keySaved && apiKeyDraft.isBlank()) tr("Проверить ключ","Verify key") else tr("Проверить и сохранить","Verify and save"))
                    }
                    TextButton(
                        onClick = {
                            secrets.delete(provider, profile.id)
                            apiKeyDraft = ""
                            keySaved = false
                            availableModels = emptyList()
                            keyStatus = "Ключ удалён только у этого помощника."
                        },
                        enabled = keySaved && !checking
                    ) { Text(tr("Удалить","Delete")) }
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
                    tr("После сохранения включи API в чате. Если проверка не пройдёт, помощник останется в офлайн-режиме, а история диалога сохранится.","Enable the API in chat after saving. If verification fails, chat stays offline and history is kept."),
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
                            apiEnabled = if (connectionChanged || !keySaved) false else profile.apiEnabled
                        )
                    )
                },
                enabled = model.isNotBlank()
            ) { Text(tr("Сохранить","Save")) }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onOpenKeys) { Text(tr("Настройки","Settings")) }
                TextButton(onClick = onDismiss) { Text(tr("Закрыть","Close")) }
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
        title = { Text(if (initial == null) tr("Новый помощник","New assistant") else tr("Изменить помощника","Edit assistant")) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(name, { name = it }, label = { Text(tr("Имя","Name")) }, singleLine = true)
                OutlinedTextField(personality, { personality = it }, label = { Text(tr("Характер","Personality")) }, minLines = 2)
                OutlinedTextField(style, { style = it }, label = { Text(tr("Стиль общения","Conversation style")) }, minLines = 2)
                Choice(tr("Провайдер","Provider"),provider,listOf("DeepSeek","Groq","Google Gemini","OpenAI","Claude").map { it to it }) {
                    if (provider != it) { provider=it; model=suggestedModelName(it) }
                }
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(tr("Модель этого помощника","Assistant model")) },
                    singleLine = true
                )
                Text(tr("Провайдер и модель сохраняются отдельно для выбранного помощника. API-ключ берётся из защищённых ключей NOVA для соответствующего провайдера.","Provider and model are saved per assistant."), fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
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
                        Text(tr("Аватар помощника","Assistant avatar"), fontWeight = FontWeight.Medium, fontSize = 12.sp)
                        Text(tr("Нажми на лицо в превью, чтобы поставить рот.","Tap the preview to position the mouth."), fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                        TextButton(onClick = { avatarPicker.launch(arrayOf("image/*")) }) { Text(tr("Выбрать изображение","Choose image")) }
                    }
                }
                OutlinedTextField(color, { color = it }, label = { Text(tr("Цвет аватара HEX","Avatar HEX color")) }, singleLine = true)
                Text(tr("Положение рта на аватаре","Mouth position"), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(tr("По горизонтали · ${(mouthX * 100).toInt()}%","Horizontal · ${(mouthX * 100).toInt()}%"), fontSize = 11.sp)
                Slider(value = mouthX, onValueChange = { mouthX = it }, valueRange = 0.05f..0.95f)
                Text(tr("По вертикали · ${(mouthY * 100).toInt()}%","Vertical · ${(mouthY * 100).toInt()}%"), fontSize = 11.sp)
                Slider(value = mouthY, onValueChange = { mouthY = it }, valueRange = 0.05f..0.95f)
                Text(tr("Координаты задаются относительно круглого аватара. Сначала выбери изображение, затем подстрой рот под лицо персонажа.","Choose the image first, then adjust the mouth position."), fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                Text(tr("Цвет текста ответов","Reply text color"), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(verticalArrangement=Arrangement.spacedBy(6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("#F5F1FF", "#D9D0FF", "#BCEBFF", "#FFD9E8", "#D4F8E3", "#FFE7B8").forEach { hex ->
                        Box(
                            Modifier.size(26.dp).clip(CircleShape).background(colorFromHex(hex))
                                .border(if (replyTextHex.equals(hex, true)) 3.dp else 1.dp, Color.White.copy(alpha = 0.75f), CircleShape)
                                .clickable { replyTextHex = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (replyTextHex.equals(hex, true)) Icon(NovaIcons.Check, contentDescription = tr("Выбран","Selected"), tint = Color(0xFF21152E), modifier = Modifier.size(14.dp))
                        }
                    }
                }
                OutlinedTextField(
                    value = replyTextHex,
                    onValueChange = { replyTextHex = it },
                    label = { Text(tr("HEX-цвет текста","Text HEX color")) },
                    singleLine = true
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = mouthAnimationEnabled,
                        onCheckedChange = { mouthAnimationEnabled = it }
                    )
                    Text(tr("Анимация рта во время ответа","Animate speech"), fontSize = 12.sp)
                }
                Text(tr("Скорость печати · $typingSpeedMs мс на символ","Typing speed · $typingSpeedMs ms per character"), fontSize = 12.sp, fontWeight = FontWeight.Medium)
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
            ) { Text(tr("Сохранить","Save")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Отмена","Cancel")) } }
    )
}

@Composable
private fun SettingsPage(
    importBackup: (YukiBackup,Boolean)->Boolean,
    preferences: NovaPreferences,
    yuki: AssistantProfile,
    saveYuki: (AssistantProfile) -> Unit,
    openAgents: () -> Unit,
    connect: (String) -> Unit,
    library: () -> Unit,
    open: (String) -> Unit,
    tabs: List<BrowserTab>,
    closeTab: (String) -> Unit,
    selectTab: (String) -> Unit,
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
    val current by rememberUpdatedState(preferences)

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
                if (provider == current.provider && current.model !in models) {
                    onPreferencesChange(current.copy(model = models.first()))
                }
            } catch (error: Exception) {
                validationMessages[provider] = error.message ?: "Проверка ключа не прошла."
            } finally {
                checkingProviders[provider] = false
            }
        }
    }
    val suggestedModels = suggestedModelName(preferences.provider)
    val p = preferences
    val change = onPreferencesChange
    val context = LocalContext.current
    var section by remember { mutableStateOf(-1) }
    var chooseCity by remember { mutableStateOf(false) }
    var reset by remember { mutableStateOf(false) }
    val sections = listOf(
        tr("Основные","General") to NovaIcons.Tune,
        tr("Внешний вид","Appearance") to Icons.Filled.Palette,
        tr("ИИ и помощники","AI and assistants") to NovaIcons.SmartToy,
        tr("Юки","Yuki") to NovaIcons.Favorite,
        tr("Браузер","Browser") to NovaIcons.Language,
        tr("Погода и новости","Weather and news") to Icons.Filled.CloudQueue,
        tr("О приложении","About") to NovaIcons.Info
    )
    val hints = listOf(
        tr("Тема, язык и запуск","Theme, language and startup"),
        tr("Цвета, виджеты и обои","Colors, widgets and wallpaper"),
        tr("Профили, модели и ключи","Profiles, models and keys"),
        tr("Стиль общения и движения","Style and motion"),
        tr("Поиск, вкладки и приватность","Search, tabs and privacy"),
        tr("Город, источники и обновление","City, sources and refresh"),
        "NOVA · "+com.nova.browser.BuildConfig.VERSION_NAME
    )
    BackHandler(enabled=section>=0) { section=-1 }
    if (chooseCity) {
        CityPicker({chooseCity=false}) { change(p.withPlace(it)); chooseCity=false }
        return
    }
    if (reset) AlertDialog(onDismissRequest={reset=false},title={Text(tr("Сбросить настройки?","Reset preferences?"))},
        text={Text(tr("Ключи, история и профили сохранятся.","Keys, history and profiles will be kept."))},
        confirmButton={TextButton({onReset();reset=false}){Text(tr("Сбросить","Reset"))}},
        dismissButton={TextButton({reset=false}){Text(tr("Отмена","Cancel"))}})
    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.padding(vertical=8.dp)) {
            if(section>=0) IconButton({section=-1}) { Icon(NovaIcons.ArrowBack,tr("Назад","Back")) }
            Text(sections.getOrNull(section)?.first ?: tr("Настройки","Settings"),fontWeight=FontWeight.Bold,fontSize=24.sp)
        }
        key(section) {
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            when(section) {
                -1 -> item {
                    Pane {
                        sections.forEachIndexed { index, pair ->
                            if(index!=0) HorizontalDivider(color=MaterialTheme.colorScheme.onSurface.copy(alpha=.09f))
                            Line(pair.first,hints[index],pair.second,{section=index})
                        }
                    }
                }
                0 -> item {
                    Pane {
                        Choice(tr("Тема","Theme"),p.theme,listOf("dark" to tr("Тёмная","Dark"),"light" to tr("Светлая","Light"),"auto" to tr("Системная","System"))) {change(p.copy(theme=it))}
                        Choice(tr("Язык интерфейса","Interface language"),p.language,listOf("ru" to "Русский","en" to "English")) {change(p.copy(language=it))}
                        Choice(tr("Стартовая страница","Start page"),p.startPage,listOf("nova" to "NOVA","search" to p.searchEngine)) {change(p.copy(startPage=it))}
                        Toggle(tr("Возвращаться на главную после последней страницы","Return home after the last page"),p.backHome) {change(p.copy(backHome=it))}
                        Line(tr("Сбросить настройки","Reset preferences"),icon=NovaIcons.Refresh,onClick={reset=true})
                    }
                }
                1 -> {
                    item { Pane {
                        Toggle(tr("Приветствие и переходы","Greeting and transitions"),p.animations){change(p.copy(animations=it))}
                        Toggle(tr("Быстрые сайты","Quick sites"),p.showSites){change(p.copy(showSites=it))}
                        Toggle(tr("Показывать погоду","Show weather"),p.showWeather){change(p.copy(showWeather=it))}
                        Toggle(tr("Показывать новости","Show news"),p.showNews){change(p.copy(showNews=it))}
                    } }
        item {
            SettingsCard(title = tr("Оформление","Appearance"), icon = Icons.Filled.Palette, panelAlpha = preferences.panelAlpha) {
                Text(tr("Акцентный цвет","Accent color"))
                FlowRow(verticalArrangement=Arrangement.spacedBy(6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("#A78BFA", "#8B5CF6", "#D946EF", "#60A5FA", "#34D399").forEach { hex ->
                        Box(
                            Modifier.size(34.dp).clip(CircleShape).background(colorFromHex(hex))
                                .border(if (preferences.accentHex.equals(hex, true)) 3.dp else 1.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                                .clickable { onPreferencesChange(preferences.copy(accentHex = hex)) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (preferences.accentHex.equals(hex, true)) Icon(NovaIcons.Check, contentDescription = tr("Выбран цвет","Selected color"), tint = Color.White, modifier = Modifier.size(17.dp))
                        }
                    }
                }
                SliderLine(
                    tr("Прозрачность панелей","Panel transparency"),
                    1f - preferences.panelAlpha,
                    0f..0.95f,
                    onChange = { onPreferencesChange(preferences.copy(panelAlpha = 1f - it)) },
                    display = "${((1f - preferences.panelAlpha) * 100).toInt()}%"
                )
                SliderLine(tr("Скругление","Corner radius"), preferences.cornerRadius, 8f..36f, onChange = { onPreferencesChange(preferences.copy(cornerRadius = it)) }, display = "${preferences.cornerRadius.toInt()} dp")
                SliderLine(tr("Масштаб интерфейса","Interface scale"), preferences.uiScale, 0.85f..1.15f, onChange = { onPreferencesChange(preferences.copy(uiScale = it)) }, display = "${(preferences.uiScale * 100).toInt()}%")
                SliderLine(
                    tr("Прозрачность иконок","Icon transparency"),
                    1f - preferences.iconAlpha,
                    0f..0.95f,
                    onChange = { onPreferencesChange(preferences.copy(iconAlpha = 1f - it)) },
                    display = "${((1f - preferences.iconAlpha) * 100).toInt()}%"
                )
            }
        }
        item {
            SettingsCard(title = tr("Обои","Wallpaper"), icon = NovaIcons.Favorite, panelAlpha = preferences.panelAlpha) {
                Text(tr("Можно выбрать изображение из галереи. Оно останется фоном после перезапуска.","Choose a background image from the gallery."), fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                FlowRow(verticalArrangement=Arrangement.spacedBy(6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onPickWallpaper,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = preferences.panelAlpha.coerceIn(0.42f, 0.94f))
                        )
                    ) { Text(tr("Выбрать из галереи","Choose wallpaper")) }
                    TextButton(onClick = { onPreferencesChange(preferences.copy(wallpaperUri = null)) }, enabled = preferences.wallpaperUri != null) { Text(tr("Убрать","Remove")) }
                }
                if (preferences.wallpaperUri != null) Text(tr("Обои установлены","Wallpaper applied"), color = Color(0xFF8FE1B1), fontSize = 11.sp)
            }
        }

                }
                2 -> {
                    item { Pane {
                        Line(tr("Помощники","Assistants"),tr("Выбрать или создать профиль","Choose or create a profile"),NovaIcons.SmartToy,openAgents)
                        Line(tr("Подключение текущего помощника","Current assistant connection"),tr("Ключ, провайдер и модель","Key, provider and model"),NovaIcons.Tune,{connect(p.assistantId)})
                    } }
        item {
            SettingsCard(title = tr("ИИ по умолчанию","Default AI"), icon = NovaIcons.SmartToy, panelAlpha = preferences.panelAlpha) {
                Text(tr("Эти значения используются как стартовые при создании помощника. У каждого существующего помощника свои провайдер и модель — их можно изменить в разделе «Помощники».","Defaults apply to new assistants. Edit existing profiles in Assistants."), fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                Choice(tr("Провайдер по умолчанию","Default provider"),preferences.provider,providers.map { it to it }) { provider ->
                    onPreferencesChange(preferences.copy(provider=provider,model=suggestedModelName(provider)))
                }
                val modelsForProvider = availableModels[preferences.provider].orEmpty()
                if (modelsForProvider.isNotEmpty()) {
                    Choice(tr("Доступные модели","Available models"),preferences.model,modelsForProvider.map { it to it }) {
                        onPreferencesChange(preferences.copy(model=it))
                    }
                } else {
                    OutlinedTextField(
                        value = preferences.model,
                        onValueChange = { onPreferencesChange(preferences.copy(model = it)) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(tr("Модель","Model")) },
                        placeholder = { Text(suggestedModels) },
                        singleLine = true
                    )
                    Text(tr("Сначала проверь API-ключ, чтобы получить модели, доступные именно тебе.","Verify your API key to list available models."), fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
        item {
            SettingsCard(title = tr("API-ключи","API keys"), icon = NovaIcons.Tune, panelAlpha = preferences.panelAlpha) {
                Text(tr("Каждый ключ шифруется локально через Android Keystore. Он не отправляется в NOVA-сервер — только выбранному ИИ-провайдеру.","Keys are encrypted using Android Keystore and sent to the selected provider."), fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                providers.filter { it == preferences.provider }.forEach { provider ->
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
                            label = { Text(tr("API-ключ $provider","$provider API key")) },
                            placeholder = { Text(if (saved) tr("Ключ сохранён — введи новый для замены","Key saved. Enter a new one to replace it.") else tr("Вставь API-ключ","Enter API key")) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Button(
                                onClick = { validateProviderKey(provider, draft, saveOnSuccess = true) },
                                enabled = draft.isNotBlank() && checkingProviders[provider] != true,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = preferences.panelAlpha.coerceIn(0.42f, 0.94f))
                                )
                            ) { Text(if (checkingProviders[provider] == true) tr("Проверка…","Checking…") else tr("Проверить и сохранить","Verify and save")) }
                            TextButton(
                                onClick = { validateProviderKey(provider, secrets.read(provider).orEmpty()) },
                                enabled = saved && checkingProviders[provider] != true
                            ) { Text(tr("Проверить","Verify")) }
                            TextButton(onClick = {
                                secrets.delete(provider)
                                keyDrafts[provider] = ""
                                savedKeyState[provider] = false
                                availableModels.remove(provider)
                                validationMessages.remove(provider)
                            }, enabled = saved) { Text(tr("Удалить","Delete")) }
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

                }
                3 -> item { Pane {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        AssistantStageCharacter(yuki,96.dp,false,false)
                        Text(tr("Юки · цундере","Yuki · tsundere"),fontSize=19.sp,fontWeight=FontWeight.Bold)
                    }
                    Text(yuki.personality,style=MaterialTheme.typography.bodyMedium)
                    var draft by remember(yuki.style) { mutableStateOf(yuki.style) }
                    OutlinedTextField(draft,{ draft=it },Modifier.fillMaxWidth(),label={Text(tr("Стиль общения","Conversation style"))},maxLines=5)
                    TextButton({saveYuki(yuki.copy(style=draft.trim()))},enabled=draft.isNotBlank() && draft!=yuki.style) {Text(tr("Сохранить стиль","Save style"))}
                    ImportYuki(importBackup)
                    CompanionOptions()
                    Toggle(tr("Движения Юки","Yuki motion"),p.yukiMotion){change(p.copy(yukiMotion=it))}
                    Toggle(tr("Анимация речи","Speech animation"),yuki.mouthAnimationEnabled){saveYuki(yuki.copy(mouthAnimationEnabled=it))}
                    SliderLine(tr("Темп печати","Typing speed"),yuki.typingSpeedMs.toFloat(),10f..70f,{saveYuki(yuki.copy(typingSpeedMs=it.toInt()))},"${yuki.typingSpeedMs} ms")
                    Line(tr("Подключение Юки","Yuki connection"),yuki.provider,NovaIcons.Tune,{connect("yuki")})
                } }
                4 -> {
                    item { Pane {
                        Choice(tr("Поисковая система","Search engine"),p.searchEngine,engines.map { it to it }) {change(p.copy(searchEngine=it))}
                        Toggle(tr("Сохранять историю","Save browsing history"),p.saveHistory){change(p.copy(saveHistory=it))}
                        Line(tr("История и закладки","History and bookmarks"),icon=NovaIcons.History,onClick=library)
                        Line(tr("Загрузки","Downloads"),icon=NovaIcons.Download,onClick={context.openDownloads()})
                    } }
                    item { Text(tr("Открытые вкладки","Open tabs"),fontWeight=FontWeight.Bold) }
                    items(tabs,key={it.id}) { tab ->
                        Pane { Line(tab.title,icon=NovaIcons.Tab,onClick={selectTab(tab.id)}) {
                            IconButton({closeTab(tab.id)}) {Icon(NovaIcons.Close,tr("Закрыть вкладку","Close tab"))}
                        } }
                    }
                }
                5 -> item { Pane {
                    Line(tr("Город","City"),p.locationName.ifBlank {tr("Выбрать","Choose")},Icons.Filled.MyLocation,{chooseCity=true})
                    if(p.locationName.isNotBlank()) TextButton({change(p.copy(locationName="",latitude=0.0,longitude=0.0))}) {Text(tr("Забыть место","Forget location"))}
                    Line("Open-Meteo",tr("Источник прогноза","Weather source"),Icons.Filled.CloudQueue,{open("https://open-meteo.com/")})
                    Choice(tr("Источники новостей","News sources"),p.newsSource,listOf("ALL" to tr("Все","All"))+Feed.entries.map{it.name to it.label}) {change(p.copy(newsSource=it))}
                    Choice(tr("Категория","Topic"),p.newsTopic,Topic.entries.map { it.name to if(p.language=="en") it.en else it.ru }) {change(p.copy(newsTopic=it))}
                    Choice(tr("Обновлять на главной","Refresh on home"),p.refreshMinutes.toString(),listOf(15,30,60,180).map{it.toString() to "$it "+tr("мин","min")}) {change(p.copy(refreshMinutes=it.toInt()))}
                    Text(tr("Обновление идёт, пока главная открыта. Новости старше 24 часов скрываются.","Updates run while Home is open. Stories expire after 24 hours."),style=MaterialTheme.typography.bodySmall)
                } }
                6 -> item { Pane {
                    Text("NOVA "+com.nova.browser.BuildConfig.VERSION_NAME,style=MaterialTheme.typography.headlineSmall)
                    Text("Kotlin · Jetpack Compose · Android WebView")
                    UpdateCheck(open)
                    Line(tr("Сборки Android","Android builds"),"GitHub Actions",NovaIcons.OpenInNew,
                        {open("https://github.com/jdjdsjdjxjx181-stack/NOVAV2/actions")})
                } }
            }
        }
        }
    }
}

@Composable
private fun SettingsCard(title:String, icon:ImageVector, panelAlpha:Float, content:@Composable ColumnScope.()->Unit) {
    Surface(Modifier.fillMaxWidth(),color=MaterialTheme.colorScheme.surface.copy(alpha=panelAlpha.coerceIn(.75f,1f)),
        shape=RoundedCornerShape(LocalOptions.current.cornerRadius.dp)) {
        Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                Icon(icon,null,tint=MaterialTheme.colorScheme.primary)
                Text(title,fontWeight=FontWeight.Bold,fontSize=17.sp)
            }
            content()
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
                    decodeSampledImage(context, uri, 2048)
                        ?: BitmapFactory.decodeResource(context.resources, R.drawable.nova_sakura_bg)?.asImageBitmap()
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

private fun suggestedModelName(provider: String): String = when (provider) {
    "DeepSeek" -> "deepseek-flash"
    "Groq" -> "openai/gpt-oss-120b"
    "OpenAI" -> "gpt-4o-mini"
    "Claude" -> "claude-sonnet-4-5"
    else -> "gemini-3.8-flash"
}

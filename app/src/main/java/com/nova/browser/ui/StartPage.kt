package com.nova.browser.ui

import androidx.activity.ComponentActivity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.nova.browser.briefing.*
import com.nova.browser.data.*
import java.net.URI
import java.time.*
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.*

private class Section<T> {
    var data by mutableStateOf<T?>(null)
    var error by mutableStateOf(false)
    var loading by mutableStateOf(false)
    var request by mutableIntStateOf(0)
    var updated by mutableLongStateOf(0L)
    fun refresh() { request++ }
}

@Composable
private fun <T> section(key: Any, enabled: Boolean, active: Boolean, fetch: suspend () -> T): Section<T> {
    val state = remember(key) { Section<T>() }
    val minutes = LocalOptions.current.refreshMinutes.coerceIn(5,1440)
    LaunchedEffect(state, enabled, active, state.request, minutes) {
        if (!enabled || !active) return@LaunchedEffect
        while (true) {
            state.loading = true
            state.error = false
            try {
                state.data = withContext(Dispatchers.IO) { fetch() }
                state.updated = System.currentTimeMillis()
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { state.error = true; state.data = null }
            finally { state.loading = false }
            delay(minutes * 60000L)
        }
    }
    return state
}

private data class Bulletin(val rows: List<Story>, val failures: List<String>)

@Composable
internal fun StartPage(
    assistant: AssistantProfile, history: List<HistoryEntry>, api: Boolean, provider: String,
    update: (NovaPreferences) -> Unit, open: (String) -> Unit, chat: () -> Unit,
    library: () -> Unit, game: () -> Unit, connection: () -> Unit,
    search: (String) -> Unit, searchOptions: () -> Unit
) {
    val p = LocalOptions.current
    val keyboard = LocalSoftwareKeyboardController.current
    val owner = generateSequence(LocalContext.current) { (it as? android.content.ContextWrapper)?.baseContext }.filterIsInstance<ComponentActivity>().firstOrNull()
    var active by remember { mutableStateOf(true) }
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) active = false
            if (event == Lifecycle.Event.ON_START) active = true
        }
        owner?.lifecycle?.addObserver(observer)
        onDispose { owner?.lifecycle?.removeObserver(observer) }
    }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(active, p.showNews) {
        while (active && p.showNews) { now = System.currentTimeMillis(); delay(30000) }
    }
    var city by remember { mutableStateOf(false) }
    if (city) {
        CityPicker({ city = false }) { update(p.withPlace(it)); city = false }
        return
    }
    val place = Place(p.locationName,p.latitude,p.longitude)
    val weather = section(place,p.showWeather && place.name.isNotEmpty(),active) { parseForecast(getText(forecastUrl(place))) }
    val news = section(p.newsSource,p.showNews,active) {
        coroutineScope {
            val sources = Feed.entries.filter { p.newsSource == "ALL" || p.newsSource == it.name }
            val replies = sources.map { feed -> async {
                feed to try { parseFeed(getText(feed.url),feed) }
                catch (e: CancellationException) { throw e }
                catch (_: Exception) { null }
            } }.awaitAll()
            check(replies.any { it.second != null })
            Bulletin(replies.flatMap { it.second.orEmpty() },replies.filter { it.second == null }.map { it.first.label })
        }
    }
    val selected = remember(news.data, now, p.newsTopic) {
        selectNews(news.data?.rows.orEmpty(),now,Topic.entries.find { it.name == p.newsTopic } ?: Topic.ALL)
    }
    var all by remember(p.newsTopic,p.newsSource) { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    fun submit() { if (query.isNotBlank()) { keyboard?.hide(); search(query.trim()) } }
    val entry = remember { Animatable(if(p.animations) 0f else 1f) }
    LaunchedEffect(Unit) { if(p.animations) entry.animateTo(1f,tween(250)) }
    val time = remember { DateTimeFormatter.ofPattern("dd.MM · HH:mm").withZone(ZoneId.systemDefault()) }
    val status = when {
        api -> "API · $provider"
        assistant.apiEnabled -> tr("Нужен ключ","Key required")
        else -> tr("Офлайн","Offline")
    }
    val small = LocalConfiguration.current.screenHeightDp < 590 || WindowInsets.ime.getBottom(androidx.compose.ui.platform.LocalDensity.current)>0
    val friendly = when (java.time.LocalTime.now().hour) {
        in 5..10 -> tr("Доброе утро","Good morning")
        in 11..16 -> tr("Добрый день","Good afternoon")
        in 17..22 -> tr("Добрый вечер","Good evening")
        else -> tr("Привет","Hello")
    }
    LazyColumn(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(16.dp),
        contentPadding=PaddingValues(start=16.dp,end=16.dp,top=8.dp,bottom=20.dp)) {
        item("hello") {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                Text("NOVA",Modifier.weight(1f),fontWeight=FontWeight.Bold,fontSize=20.sp,letterSpacing=3.sp)
                GlassIcon(NovaIcons.SmartToy,tr("Чат с помощником","Assistant chat"),click=chat)
                GlassIcon(NovaIcons.Tune,tr("Настройки ИИ","AI connection"),click=connection)
            }
            if (!small) Column(Modifier.fillMaxWidth().pressable(onClick=chat).padding(top=8.dp,bottom=6.dp),
                horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)) {
                AssistantStageCharacter(assistant,112.dp,false,false)
                NovaHeading(friendly)
                Text("${assistant.name}  ·  $status",color=NovaSurface.muted(),fontSize=14.sp,maxLines=2,
                    textAlign=TextAlign.Center,overflow=TextOverflow.Ellipsis)
            }
        }
        item("search") {
            val shape=RoundedCornerShape(50)
            TextField(query,{query=it},Modifier.fillMaxWidth().heightIn(min=58.dp)
                .border(1.dp,if(query.isEmpty()) NovaSurface.label().copy(.10f) else NovaSurface.tint(),shape),
                singleLine=true,shape=shape,
                placeholder={ Text(tr("Поиск или адрес сайта","Search or type a URL"),fontSize=15.sp,maxLines=1,overflow=TextOverflow.Ellipsis) },
                leadingIcon={ IconButton(searchOptions) { Icon(NovaIcons.Sparkle,tr("Юки в поиске","Yuki in search"),tint=NovaSurface.tint()) } },
                trailingIcon={ IconButton(::submit,enabled=query.isNotBlank()) { Icon(NovaIcons.ArrowForward,tr("Перейти","Go")) } },
                keyboardOptions=KeyboardOptions(imeAction=ImeAction.Search),keyboardActions=KeyboardActions(onSearch={submit()}),
                colors=TextFieldDefaults.colors(unfocusedContainerColor=NovaSurface.raised(),
                    focusedContainerColor=NovaSurface.raised(),focusedIndicatorColor=Color.Transparent,
                    unfocusedIndicatorColor=Color.Transparent))
        }
        if(p.showSites) item("sites") { QuickSites(history,open) }
        if(p.showWeather) item("weather") {
            Box(Modifier.graphicsLayer { alpha=entry.value; translationY=(1-entry.value)*12.dp.toPx() }) {
                WeatherPanel(place,weather.data,weather.error,weather.loading,weather::refresh,{city=true},open)
            }
        }
        if(p.showNews) {
            item("news") {
                Column(Modifier.graphicsLayer { alpha=entry.value; translationY=(1-entry.value)*20.dp.toPx() }) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(tr("Новости дня","Top stories"),fontWeight=FontWeight.SemiBold,fontSize=20.sp)
                            Text(if(news.updated>0 && !news.error) tr("24 часа · обновлено ","24 hours · updated ")+time.format(Instant.ofEpochMilli(news.updated))
                                else tr("Последние 24 часа","Last 24 hours"),style=MaterialTheme.typography.bodySmall)
                        }
                        TextButton(news::refresh,enabled=!news.loading) { Text(tr("Обновить","Refresh")) }
                    }
                    if(news.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                    if(news.error) Text(tr("Источники недоступны. Проверь интернет и повтори.","Sources unavailable. Check your connection and retry."))
                    val failed = news.data?.failures.orEmpty()
                    if(failed.isNotEmpty()) Text(tr("Недоступно: ","Unavailable: ")+failed.joinToString())
                    if(!news.loading && !news.error && news.data!=null && selected.isEmpty())
                        Text(tr("За последние 24 часа нет свежих публикаций по выбранной теме.","No fresh stories for this topic in the last 24 hours."))
                }
            }
            val visible = if(all) selected else selected.take(3)
            items(visible.size,key={visible[it].url}) { index ->
                val row=visible[index]
                Column(Modifier.fillMaxWidth().clickable { open(row.url) }.padding(vertical=4.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    Text("${row.source}  ·  ${row.category}  ·  ${time.format(Instant.ofEpochMilli(row.published))}",
                        color=MaterialTheme.colorScheme.secondary,style=MaterialTheme.typography.labelMedium)
                    Text(row.title,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold)
                    Text(row.summary,fontSize=15.sp,color=NovaSurface.muted(),lineHeight=22.sp,maxLines=if(all) 8 else 3,overflow=TextOverflow.Ellipsis)
                    HorizontalDivider(Modifier.padding(top=6.dp),color=MaterialTheme.colorScheme.onSurface.copy(alpha=.12f))
                }
            }
            if(selected.size>3) item("more") {
                TextButton({all=!all},Modifier.fillMaxWidth()) { Text(if(all) tr("Свернуть","Show less") else tr("Все новости","All stories")+" · ${selected.size}") }
            }
        }
        item("tools") {
            Pane {
                Line(tr("Закладки и история","Bookmarks and history"),icon=NovaIcons.Bookmark,onClick=library)
                Line(tr("Тетрис","Tetris"),icon=NovaIcons.SportsEsports,onClick=game)
            }
        }
    }
}

@Composable private fun QuickSites(history: List<HistoryEntry>,open:(String)->Unit) {
    var more by remember { mutableStateOf(false) }
    val sites = remember(history) {
        val frequent = history.mapNotNull { runCatching { URI(it.url) }.getOrNull() }
            .filter { it.scheme=="https" && it.host!=null && it.port==-1 }
            .groupingBy { it.host.lowercase() }.eachCount().entries.sortedByDescending { it.value }
            .take(4).map { it.key.removePrefix("www.") to "https://${it.key}" }
        (frequent + listOf("Google" to "https://www.google.com","YouTube" to "https://www.youtube.com",
            "Wikipedia" to "https://www.wikipedia.org","GitHub" to "https://github.com","Bing" to "https://www.bing.com",
            "Discord" to "https://discord.com/app","DuckDuckGo" to "https://duckduckgo.com"))
            .distinctBy { URI(it.second).host.removePrefix("www.") }
    }
    Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth().heightIn(min=48.dp).pressable { more=!more },verticalAlignment=Alignment.CenterVertically) {
            Text(tr("Частые сайты","Quick access"),Modifier.weight(1f),fontSize=17.sp,fontWeight=FontWeight.Medium)
            Icon(if(more) NovaIcons.ExpandLess else NovaIcons.ExpandMore,tr("Сайты","Sites"),tint=NovaSurface.muted())
        }
        val count = if(androidx.compose.ui.platform.LocalDensity.current.fontScale>1.2f) 3 else 4
        (if(more) sites else sites.take(count)).chunked(count).forEach { group ->
            Row(Modifier.fillMaxWidth()) {
                group.forEach { (name,url) ->
                    Column(Modifier.weight(1f).pressable { open(url) }.padding(vertical=2.dp),
                        horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(54.dp).softPanel(18.dp),contentAlignment=Alignment.Center) {
                            when(name) {
                                "YouTube" -> Icon(NovaIcons.Play,null,Modifier.size(26.dp),tint=NovaSurface.label())
                                "GitHub" -> Icon(NovaIcons.Code,null,Modifier.size(26.dp),tint=NovaSurface.label())
                                else -> Text(name.take(1).uppercase(),fontWeight=FontWeight.SemiBold,fontSize=22.sp)
                            }
                        }
                        Text(name,fontSize=13.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                    }
                }
                repeat(count-group.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

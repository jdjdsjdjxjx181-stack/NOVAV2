package com.nova.browser.ui

import android.graphics.Bitmap
import android.net.Uri
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import com.nova.browser.data.BrowserTab
import com.nova.browser.data.HistoryEntry

/** Only capture after the user requests the switcher. Never serialize page images. */
internal class TabPreviews {
    private val cache = android.util.LruCache<String, ImageBitmap>(10)
    operator fun get(id: String): ImageBitmap? = cache.get(id)
    fun forget(id: String) { cache.remove(id) }
    fun capture(id: String, view: WebView?) {
        forget(id)
        if (view == null || view.width <= 0 || view.height <= 0 || !view.isAttachedToWindow) return
        val factor = minOf(1f, 280f / view.width, 440f / view.height)
        try {
            val bitmap = Bitmap.createBitmap((view.width * factor).toInt().coerceAtLeast(1),
                (view.height * factor).toInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bitmap)
            canvas.scale(factor, factor)
            canvas.translate(-view.scrollX.toFloat(), -view.scrollY.toFloat())
            view.draw(canvas)
            cache.put(id, bitmap.asImageBitmap())
        } catch (_: RuntimeException) {
            // A hardware-only surface may not support software snapshots. Show its domain instead.
            forget(id)
        }
    }
}

@Composable
internal fun GlassIcon(icon: ImageVector, label: String, tint: Color = Neon.label(), click: () -> Unit) {
    Box(Modifier.size(Neon.target).clip(CircleShape).pressable(onClick = click),
        contentAlignment = Alignment.Center) {
        Icon(icon, label, Modifier.size(22.dp), tint = tint)
    }
}

@Composable
internal fun BrowserAddress(url: String, count: Int, recent: List<HistoryEntry>,
    submit: (String) -> Unit, reload: () -> Unit, tabs: () -> Unit, newTab: () -> Unit) {
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    var editing by remember { mutableStateOf(false) }
    var value by remember { mutableStateOf(TextFieldValue(url)) }
    val color = Neon.label()
    val accent = Neon.accent()
    val origin = remember(url) {
        val uri = Uri.parse(url)
        val authority = uri.encodedAuthority?.substringAfterLast('@').orEmpty()
        when {
            authority.isEmpty() -> url
            uri.scheme == "https" -> authority
            else -> "${uri.scheme}://$authority"
        }
    }
    val hints = remember(editing, value.text, recent) {
        if (!editing) emptyList() else recent.filter { it.url != url &&
            (value.text == url || it.url.contains(value.text, true) || it.title.contains(value.text, true)) }.take(3)
    }
    fun leave() { focus.clearFocus(); keyboard?.hide() }
    fun go(input: String) { leave(); submit(input.trim()) }
    LaunchedEffect(url, editing) { if (!editing) value = TextFieldValue(url) }
    BackHandler(enabled = editing) { leave() }
    Column(Modifier.fillMaxWidth().padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.weight(1f).crystal(999.dp, Neon.overPage, if (editing) Neon.cyan else null)
                .padding(start = 16.dp, end = 2.dp).heightIn(min = 52.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(if (editing) NovaIcons.Search else NovaIcons.Language, null,
                    Modifier.size(19.dp), tint = accent)
                Spacer(Modifier.width(8.dp))
                BasicTextField(value, { value = it }, Modifier.weight(1f).heightIn(min = 48.dp)
                    .onFocusChanged {
                        if (it.isFocused && !editing) value = TextFieldValue(url, androidx.compose.ui.text.TextRange(0, url.length))
                        editing = it.isFocused
                    }, textStyle = MaterialTheme.typography.bodyLarge.copy(color = color),
                    singleLine = true, cursorBrush = SolidColor(accent),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { go(value.text) }),
                    decorationBox = { field ->
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                            if (!editing) {
                                Text(origin, Modifier.clearAndSetSemantics {}, maxLines = 1,
                                    fontSize = 16.sp, fontWeight = FontWeight.Medium, color = color,
                                    overflow = TextOverflow.StartEllipsis)
                            } else if (value.text.isEmpty()) Text(tr("Поиск или адрес сайта","Search or type a URL"),
                                color = color.copy(.75f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Box(Modifier.alpha(if (editing) 1f else 0f)) { field() }
                        }
                    })
                if (editing) GlassIcon(NovaIcons.ArrowForward, tr("Перейти","Go"), accent) { go(value.text) }
                else GlassIcon(NovaIcons.Refresh, tr("Обновить","Reload"), click = reload)
            }
            if (!editing) Row(Modifier.crystal(999.dp, Neon.overPage).height(52.dp),
                verticalAlignment = Alignment.CenterVertically) {
                val label = tr("Вкладки: $count","Tabs: $count")
                Box(Modifier.size(48.dp).semantics { contentDescription = label }.pressable(onClick = tabs),
                    contentAlignment = Alignment.Center) {
                    Box(Modifier.size(24.dp).border(1.7.dp, color, RoundedCornerShape(7.dp)),
                        contentAlignment = Alignment.Center) {
                        Text(if (count > 99) "99" else "$count", color = color, fontSize = 13.sp,
                            fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
                GlassIcon(NovaIcons.Add, tr("Новая вкладка","New tab"), click = newTab)
            } else GlassIcon(NovaIcons.Close, tr("Отмена","Cancel")) { leave() }
        }
        if (hints.isNotEmpty()) {
            Column(Modifier.fillMaxWidth().heightIn(max = 180.dp).crystal(Neon.sheet, Neon.modal, floating = true)
                .verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp)) {
                hints.forEach { entry ->
                    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).pressable { go(entry.url) },
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(NovaIcons.History, null, Modifier.size(20.dp), tint = accent)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(entry.title, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(entry.url, color = color.copy(.75f), maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun WebTools(back: () -> Unit, home: () -> Unit, mark: () -> Unit, archive: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(48.dp), horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically) {
        GlassIcon(NovaIcons.ArrowBack, tr("Назад","Back"), click = back)
        GlassIcon(NovaIcons.Home, tr("Домой","Home"), click = home)
        GlassIcon(NovaIcons.Bookmark, tr("Закладка","Bookmark"), click = mark)
        GlassIcon(NovaIcons.History, tr("История","History"), click = archive)
    }
}

@Composable
internal fun TabShelf(tabs: List<BrowserTab>, active: String, preview: (String) -> ImageBitmap?,
    select: (String) -> Unit, close: (String) -> Unit, newTab: () -> Unit, dismiss: () -> Unit) {
    BackHandler { dismiss() }
    val color = Neon.label()
    val accent = Neon.accent()
    val font = LocalDensity.current.fontScale
    val state = rememberLazyGridState(initialFirstVisibleItemIndex =
        tabs.indexOfFirst { it.id == active }.coerceAtLeast(0))
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassIcon(NovaIcons.ArrowBack, tr("Назад","Back"), click = dismiss)
            Text(tr("Вкладки","Tabs"), fontSize = 26.sp, color = color, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(12.dp))
            Text(tabs.size.toString(), fontSize = 16.sp, color = accent, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Box(Modifier.crystal(999.dp)) {
                GlassIcon(NovaIcons.Add, tr("Новая вкладка","New tab"), click = newTab)
            }
        }
        LazyVerticalGrid(columns = GridCells.Adaptive(if (font > 1.3f) 188.dp else 144.dp),
            state = state, modifier = Modifier.weight(1f), contentPadding = PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(tabs, key = { it.id }) { tab ->
                val selectedTab = tab.id == active
                val blank = tab.url == "about:blank"
                val title = if (blank) tr("Новая вкладка","New tab") else tab.title.ifBlank { tab.url }
                val domain = if (blank) "NOVA" else Uri.parse(tab.url).host.orEmpty().removePrefix("www.")
                val image = if (blank) null else preview(tab.id)
                Column(Modifier.fillMaxWidth().crystal(glow = if (selectedTab) Neon.cyan else null)
                    .semantics { selected = selectedTab }.pressable { select(tab.id) }) {
                    Row(Modifier.padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(title, Modifier.weight(1f), color = color, fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        GlassIcon(NovaIcons.Close, tr("Закрыть вкладку","Close tab")) { close(tab.id) }
                    }
                    Box(Modifier.padding(horizontal = 8.dp).fillMaxWidth().aspectRatio(.89f)
                        .clip(RoundedCornerShape(14.dp)).background(color.copy(.06f)), contentAlignment = Alignment.Center) {
                        if (image != null) Image(image, null, Modifier.fillMaxSize(),
                            alignment = Alignment.TopCenter, contentScale = ContentScale.Crop)
                        else Column(Modifier.fillMaxSize().neonSky(), horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center) {
                            Icon(if (blank) NovaIcons.Search else NovaIcons.Language, null, Modifier.size(32.dp), tint = color)
                            Spacer(Modifier.height(8.dp))
                            Text(domain, Modifier.padding(horizontal = 8.dp), color = color, fontWeight = FontWeight.Bold,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(7.dp).background(if (selectedTab) accent else color.copy(.36f), CircleShape))
                        Spacer(Modifier.width(8.dp))
                        Text(domain, color = if (selectedTab) accent else color.copy(.8f),
                            fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

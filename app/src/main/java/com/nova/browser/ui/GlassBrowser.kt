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
internal fun GlassIcon(icon: ImageVector, label: String, tint: Color = NovaSurface.label(), click: () -> Unit) {
    Box(Modifier.size(NovaSurface.target).clip(CircleShape).pressable(onClick = click),
        contentAlignment = Alignment.Center) {
        Icon(icon, label, Modifier.size(22.dp), tint = tint)
    }
}

@Composable
internal fun BrowserAddress(url: String, recent: List<HistoryEntry>, assisted: Boolean,
    submit: (String) -> Unit, visit: (String) -> Unit, reload: () -> Unit, help: () -> Unit) {
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    var editing by remember { mutableStateOf(false) }
    var value by remember { mutableStateOf(TextFieldValue(url)) }
    val color = NovaSurface.label()
    val accent = NovaSurface.tint()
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
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (hints.isNotEmpty()) {
            Column(Modifier.fillMaxWidth().heightIn(max = 180.dp).softPanel(20.dp)
                .verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp)) {
                hints.forEach { entry ->
                    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).pressable { leave(); visit(entry.url) },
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
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.weight(1f).softPanel(999.dp)
                .then(if (editing) Modifier.border(1.5.dp,accent,CircleShape) else Modifier)
                .padding(start = 2.dp, end = 2.dp).heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically) {
                if (editing) GlassIcon(NovaIcons.Close,tr("Отмена","Cancel")) { leave() }
                else GlassIcon(NovaIcons.Sparkle,tr("Юки в поиске","Yuki in search"),
                    if (assisted) accent else NovaSurface.muted(), help)
                BasicTextField(value, { value = it }, Modifier.weight(1f).heightIn(min = 48.dp)
                    .onFocusChanged {
                        if (it.isFocused && !editing) value = TextFieldValue(url, androidx.compose.ui.text.TextRange(0, url.length))
                        editing = it.isFocused
                    }, textStyle = MaterialTheme.typography.bodyLarge.copy(color = color),
                    singleLine = true, cursorBrush = SolidColor(accent),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { go(value.text) }),
                    decorationBox = { field ->
                        Box(Modifier.fillMaxWidth(), contentAlignment = if (editing) Alignment.CenterStart else Alignment.Center) {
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
        }
    }
}

@Composable
internal fun TabShelf(tabs: List<BrowserTab>, active: String, preview: (String) -> ImageBitmap?,
    select: (String) -> Unit, close: (String) -> Unit, newTab: () -> Unit, dismiss: () -> Unit,
    room: () -> Unit) {
    var query by remember { mutableStateOf("") }
    val context = LocalContext.current
    val options = remember { context.getSharedPreferences("nova_ui",android.content.Context.MODE_PRIVATE) }
    var list by remember { mutableStateOf(options.getBoolean("listTabs",false)) }
    val focus = LocalFocusManager.current
    val highlighting = NovaSurface.tint()
    val color = NovaSurface.label()
    val secondary = NovaSurface.muted()
    val single = list || LocalDensity.current.fontScale > 1.3f
    val shown = remember(tabs,query) { tabs.filter { it.title.contains(query,true) || it.url.contains(query,true) } }
    val keyboard = WindowInsets.ime.getBottom(LocalDensity.current)>0
    val state = rememberLazyGridState(initialFirstVisibleItemIndex =
        tabs.indexOfFirst { it.id == active }.coerceAtLeast(0))
    LaunchedEffect(query) { if (query.isNotBlank()) state.scrollToItem(0) }
    BackHandler { if (query.isNotBlank()) { query=""; focus.clearFocus() } else dismiss() }
    Column(Modifier.fillMaxSize().background(NovaSurface.base()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Вкладки","Tabs"), fontSize = 29.sp, color = color, fontWeight = FontWeight.SemiBold,
                letterSpacing = (-.8).sp)
            Spacer(Modifier.width(10.dp))
            Text(tabs.size.toString(), fontSize=20.sp, color=secondary)
            Spacer(Modifier.weight(1f))
            GlassIcon(if(list) NovaIcons.SwitchGrid else NovaIcons.ListRows,
                if(list) tr("Сетка","Grid") else tr("Список","List")) {
                list = !list
                options.edit().putBoolean("listTabs",list).apply()
            }
            GlassIcon(NovaIcons.Close,tr("Поиск","Search"),click=dismiss)
        }
        Row(Modifier.fillMaxWidth().softPanel(999.dp).heightIn(min=48.dp).padding(start=16.dp),
            verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            Icon(NovaIcons.Search,null,Modifier.size(19.dp),tint=secondary)
            BasicTextField(query,{query=it},Modifier.weight(1f).heightIn(min=48.dp),singleLine=true,
                textStyle=MaterialTheme.typography.bodyLarge.copy(color=color),
                cursorBrush=SolidColor(highlighting),keyboardOptions=KeyboardOptions(imeAction=ImeAction.Search),
                keyboardActions=KeyboardActions(onSearch={focus.clearFocus()}),
                decorationBox={ child ->
                    Box(contentAlignment=Alignment.CenterStart) {
                        if(query.isEmpty()) Text(tr("Найти вкладку","Find a tab"),color=secondary)
                        child()
                    }
                })
            if (query.isNotBlank()) GlassIcon(NovaIcons.Close,tr("Очистить","Clear")) { query="" }
        }
        if(shown.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.Center) {
                Text(tr("Таких вкладок нет","No matching tabs"),color=secondary)
            }
        } else LazyVerticalGrid(columns = if (single) GridCells.Fixed(1) else GridCells.Adaptive(140.dp),
            state = state, modifier = Modifier.weight(1f), contentPadding = PaddingValues(vertical=2.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(shown,key={it.id}) { tab ->
                val isActive = tab.id==active
                val blank = tab.url=="about:blank"
                val host = if (blank) "NOVA" else Uri.parse(tab.url).host.orEmpty().removePrefix("www.")
                val name = if (blank) tr("Новая вкладка","New tab") else tab.title.ifBlank { host }
                val shot = if (blank) null else preview(tab.id)
                val frame = RoundedCornerShape(if (single) 16.dp else 22.dp)
                val body = Modifier.fillMaxWidth().clip(frame).background(NovaSurface.raised())
                    .border(if(isActive) 2.dp else 1.dp, if(isActive) highlighting else color.copy(.08f), frame)
                    .semantics { selected=isActive }.pressable { select(tab.id) }
                @Composable fun cover(m:Modifier) {
                    Box(m.background(color.copy(.04f)), contentAlignment = Alignment.Center) {
                        if (shot != null) Image(shot,null,Modifier.fillMaxSize(),
                            alignment=Alignment.TopCenter,contentScale=ContentScale.Crop)
                        else Icon(if (blank) NovaIcons.Home else NovaIcons.Language,null,Modifier.size(28.dp),tint=secondary)
                    }
                }
                @Composable fun caption(m:Modifier) {
                    Column(m) {
                        Text(name,color=color,fontSize=15.sp,fontWeight=FontWeight.Medium,maxLines=1,overflow=TextOverflow.Ellipsis)
                        Text(host,color=secondary,fontSize=13.sp,maxLines=1,overflow=TextOverflow.StartEllipsis)
                    }
                }
                val remove=tr("Закрыть вкладку","Close tab")
                if(single) Row(body.padding(10.dp),verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                    cover(Modifier.size(60.dp).clip(RoundedCornerShape(10.dp)))
                    caption(Modifier.weight(1f))
                    GlassIcon(NovaIcons.Close,remove) { close(tab.id) }
                } else Column(body) {
                    Box {
                        cover(Modifier.fillMaxWidth().aspectRatio(.89f))
                        Box(Modifier.size(48.dp).align(Alignment.TopEnd).pressable { close(tab.id) },
                            contentAlignment=Alignment.Center) {
                            Icon(NovaIcons.Close,remove,Modifier.size(28.dp).background(Color(0xBC14151A),CircleShape)
                                .padding(6.dp),tint=Color.White)
                        }
                    }
                    caption(Modifier.padding(horizontal=14.dp,vertical=10.dp))
                }
            }
        }
        if (!keyboard) Row(Modifier.padding(bottom=12.dp),horizontalArrangement=Arrangement.spacedBy(12.dp),
            verticalAlignment=Alignment.CenterVertically) {
            Row(Modifier.weight(1f).heightIn(min=52.dp).clip(CircleShape).background(color)
                .pressable(onClick=newTab).padding(horizontal=16.dp,vertical=8.dp),
                horizontalArrangement=Arrangement.Center, verticalAlignment=Alignment.CenterVertically) {
                Icon(NovaIcons.Add,null,tint=NovaSurface.base())
                Spacer(Modifier.width(8.dp))
                Text(tr("Новая вкладка","New tab"),fontSize=16.sp,fontWeight=FontWeight.SemiBold,color=NovaSurface.base())
            }
            Box(Modifier.size(52.dp).softPanel(999.dp),contentAlignment=Alignment.Center) { YukiShortcut(room) }
        }
    }
}

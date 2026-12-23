package com.nova.browser.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.nova.browser.R

@Composable
internal fun YukiShortcut(open: () -> Unit) {
    Box(Modifier.size(48.dp).clip(CircleShape).pressable(onClick = open), contentAlignment = Alignment.Center) {
        Image(painterResource(R.drawable.yuki_avatar), tr("Моя Юки","My Yuki"),
            Modifier.size(39.dp).clip(CircleShape).background(Color(0xFFDEDCEF))
                .border(1.dp,Color.White.copy(.35f),CircleShape), contentScale = ContentScale.Crop)
    }
}

internal data class BrowserActions(
    val back: () -> Unit, val home: () -> Unit, val add: () -> Unit, val tabs: () -> Unit,
    val room: () -> Unit, val chat: () -> Unit, val bookmark: () -> Unit, val library: () -> Unit,
    val settings: () -> Unit, val searchHelp: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BrowseDock(count: Int, actions: BrowserActions, home: Boolean=false, internalPage: Boolean=false, canBookmark: Boolean=true) {
    val color = NovaSurface.label()
    var menu by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().background(NovaSurface.base()).padding(horizontal = 12.dp).height(54.dp).alpha(LocalOptions.current.iconAlpha.coerceAtLeast(.65f)),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        when {
            home -> GlassIcon(NovaIcons.Bookmark,tr("Архив","Library"),click=actions.library)
            internalPage -> GlassIcon(NovaIcons.Language,tr("Поиск","Search"),click=actions.back)
            else -> GlassIcon(NovaIcons.ArrowBack, tr("Назад","Back"),click = actions.back)
        }
        GlassIcon(NovaIcons.Add, tr("Новая вкладка","New tab"),click = actions.add)
        YukiShortcut(actions.room)
        val label = tr("Вкладки: $count","Tabs: $count")
        Box(Modifier.size(48.dp).semantics { contentDescription = label }.pressable(onClick = actions.tabs),
            contentAlignment = Alignment.Center) {
            Box(Modifier.size(23.dp).border(1.7.dp, color, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center) {
                Text(if (count > 99) "99" else "$count", color = color, fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold, maxLines = 1)
            }
        }
        GlassIcon(NovaIcons.More,tr("Меню","Menu")) { menu=true }
    }
    if (menu) ModalBottomSheet(onDismissRequest = { menu=false },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = NovaSurface.raised(), contentColor = color) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start=24.dp,end=24.dp,bottom=20.dp)) {
            @Composable fun entry(title: String, icon: ImageVector, action: () -> Unit) {
                Row(Modifier.fillMaxWidth().heightIn(min=54.dp).pressable { menu=false; action() },
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Icon(icon,null,Modifier.size(22.dp))
                    Text(title,fontSize=17.sp)
                }
            }
            if (!home) entry(tr("Домой","Home"),NovaIcons.Home,actions.home)
            if (canBookmark && !home) entry(tr("Добавить закладку","Add bookmark"),NovaIcons.Bookmark,actions.bookmark)
            entry(tr("История и закладки","History and bookmarks"),NovaIcons.History,actions.library)
            HorizontalDivider(color=color.copy(.1f))
            entry(tr("Чат","Chat"),NovaIcons.SmartToy,actions.chat)
            entry(tr("Юки в поиске","Yuki in search"),NovaIcons.Sparkle,actions.searchHelp)
            entry(tr("Настройки","Settings"),NovaIcons.Settings,actions.settings)
        }
    }
}

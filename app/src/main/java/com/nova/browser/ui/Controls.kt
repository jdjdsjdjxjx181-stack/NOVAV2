package com.nova.browser.ui
import kotlinx.coroutines.*

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nova.browser.data.NovaPreferences

internal val LocalOptions = compositionLocalOf { NovaPreferences() }
@Composable internal fun tr(ru: String, en: String) = if (LocalOptions.current.language == "en") en else ru

@Composable internal fun Pane(content: @Composable ColumnScope.() -> Unit) {
    val p = LocalOptions.current
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(p.cornerRadius.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = p.panelAlpha.coerceIn(0.55f, 1f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Brush.verticalGradient(
            listOf(MaterialTheme.colorScheme.onSurface.copy(alpha = .24f), MaterialTheme.colorScheme.onSurface.copy(alpha = .11f)))),
        shadowElevation = 5.dp) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), content = content)
    }
}

@Composable internal fun Line(title: String, subtitle: String = "", icon: ImageVector? = null,
    onClick: () -> Unit, end: @Composable () -> Unit = { Icon(Icons.Default.ChevronRight,null) }) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 52.dp).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (icon != null) Icon(icon,null,tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            if (subtitle.isNotBlank()) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .76f))
        }
        end()
    }
}

@Composable internal fun Toggle(title: String, value: Boolean, change: (Boolean) -> Unit) {
    Line(title, onClick = { change(!value) }) { Switch(value, onCheckedChange = change) }
}

@Composable internal fun Choice(title: String, value: String, options: List<Pair<String,String>>, change: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        Line(title, options.firstOrNull { it.first == value }?.second ?: value, onClick = { open = true }) {
            Icon(Icons.Default.ExpandMore, null)
        }
        DropdownMenu(open, onDismissRequest = { open = false }) {
            options.forEach { (key,label) ->
                DropdownMenuItem(text = { Text(label) }, onClick = { open = false; change(key) },
                    trailingIcon = { if (key == value) Icon(Icons.Default.Check,null) })
            }
        }
    }
}

@Composable
internal fun UpdateCheck(open: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    var checked by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    var tag by remember { mutableStateOf<String?>(null) }
    val version = com.nova.browser.BuildConfig.VERSION_NAME
    val status = when {
        checking -> tr("Проверяю GitHub…","Checking GitHub…")
        error -> tr("Проверка не удалась. Повторить","Check failed. Try again")
        !checked -> "GitHub Releases"
        tag == null -> tr("Стабильных выпусков пока нет","No stable releases yet")
        else -> when (com.nova.browser.briefing.isNewer(tag.orEmpty(),version)) {
            true -> tr("Доступна версия ","Update available: ") + tag
            false -> tr("Более свежих выпусков нет","No newer stable release")
            null -> tr("Последний выпуск: ","Latest release: ") + tag
        }
    }
    Line(tr("Проверить обновления","Check updates"),status,Icons.Default.Refresh,{
        if (!checking) {
            checking = true
            scope.launch {
                try {
                    tag = withContext(Dispatchers.IO) {
                        com.nova.browser.briefing.releaseVersion(com.nova.browser.briefing.getText(
                            "https://api.github.com/repos/jdjdsjdjxjx181-stack/NOVAV2/releases?per_page=30"))
                    }
                    checked = true
                    error = false
                } catch (e: CancellationException) { throw e }
                catch (_: Exception) { error = true } finally { checking = false }
            }
        }
    })
    if (tag != null || error) TextButton({ open("https://github.com/jdjdsjdjxjx181-stack/NOVAV2/releases") }) {
        Text(tr("Открыть выпуски","Open releases"))
    }
}

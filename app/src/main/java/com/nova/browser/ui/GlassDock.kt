package com.nova.browser.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp

@Composable
internal fun <T> GlassDock(current: T, items: List<Triple<T, String, ImageVector>>,
                           center: T, iconAlpha: Float, onSelect: (T) -> Unit) {
    val labelColor = Neon.label()
    val activeColor = Neon.accent()
    Row(Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing.only(
        WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
        .padding(horizontal = 16.dp, vertical = 8.dp)
        .crystal(999.dp, Neon.overPage, floating = true).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        items.forEach { (key, title, icon) ->
            val active = key == current
            val special = key == center
            val aura = if (special) Neon.pink else Neon.cyan
            Box(Modifier.weight(1f).height(52.dp).semantics { selected = active }
                .pressable { onSelect(key) }, contentAlignment = Alignment.Center) {
                if (active || special) {
                    Box(Modifier.size(52.dp).background(Brush.radialGradient(listOf(
                        aura.copy(if (active) .42f else .18f), aura.copy(0f)))))
                }
                val face = if (special) Modifier.size(48.dp)
                    .border(1.6.dp, Brush.linearGradient(listOf(Neon.cyan, Color(0xFFB78DFF), Neon.pink)), CircleShape)
                    .padding(4.dp).background(if (active) Neon.primary else Brush.linearGradient(
                        listOf(Neon.violet.copy(.34f), Neon.pink.copy(.24f))), CircleShape)
                else Modifier.size(44.dp)
                Box(face, contentAlignment = Alignment.Center) {
                    Icon(icon, title, Modifier.size(if (special) 26.dp else 24.dp)
                        .alpha(iconAlpha.coerceIn(.75f,1f)),
                        tint = if (active && special) Color.White else if (active) activeColor else labelColor)
                }
                if (active && !special) Box(Modifier.align(Alignment.BottomCenter)
                    .size(16.dp, 3.dp).background(activeColor, CircleShape))
            }
        }
    }
}

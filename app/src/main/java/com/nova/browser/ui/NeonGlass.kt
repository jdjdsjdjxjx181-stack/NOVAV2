package com.nova.browser.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.*

/** Shared optical values in dp. Content is never blurred, including WebView. */
internal object Neon {
    val cyan = Color(0xFF00E5FF)
    val violet = Color(0xFF8A5CFF)
    val pink = Color(0xFFFF2FD0)
    val ink = Color(0xFF0F1220)
    val dayInk = Color(0xFF182039)
    val primary = Brush.linearGradient(listOf(Color(0xFF6A3DF0), Color(0xFFB8158F)))
    val card = 22.dp
    val button = 14.dp
    val sheet = 28.dp
    val target = 48.dp
    const val transition = 240
    const val overPage = .78f
    const val panel = .62f
    const val modal = .86f
    @Composable fun light() = MaterialTheme.colorScheme.background.luminance() > .5f
    @Composable fun label() = if (light()) dayInk else Color.White
    @Composable fun accent() = if (light()) Color(0xFF005E73) else cyan
}

@Composable
internal fun Modifier.neonSky(): Modifier {
    val day = Neon.light()
    return drawWithCache {
        val backdrop = Brush.linearGradient(
            if (day) listOf(Color(0xFFF9FAFF), Color(0xFFE6EBFF))
            else listOf(Neon.ink, Color(0xFF1A1D2E)),
            start = Offset(size.width, 0f), end = Offset(0f, size.height))
        fun cloud(x: Float, y: Float, radius: Float, color: Color, strength: Float) =
            Brush.radialGradient(listOf(color.copy(alpha = strength), color.copy(alpha = 0f)),
                Offset(x * size.width, y * size.height), radius * size.maxDimension.coerceAtLeast(1f))
        val top = cloud(.04f, .14f, .54f, Neon.violet, .34f)
        val right = cloud(.98f, .48f, .43f, Neon.cyan, .21f)
        val low = cloud(.16f, .94f, .44f, Neon.pink, .24f)
        onDrawBehind {
            drawRect(backdrop)
            drawRect(top)
            drawRect(right)
            drawRect(low)
        }
    }
}

/** Draw the rim and inner specular line separately so both survive on older Android versions. */
@Composable
internal fun Modifier.crystal(
    radius: Dp = Neon.card,
    opacity: Float = Neon.panel,
    glow: Color? = null,
    floating: Boolean = false
): Modifier {
    val day = Neon.light()
    val shape = if (radius >= 999.dp) CircleShape else RoundedCornerShape(radius)
    val fill = if (day) Color(0xFFFAFCFF) else Neon.ink
    val border = if (day) Neon.dayInk else Color.White
    val edge = glow ?: Color.Transparent
    return shadow(if (floating) 16.dp else 8.dp, shape, clip = false,
        ambientColor = if (glow == null) Color.Black else edge,
        spotColor = if (glow == null) Color.Black else edge)
        .clip(shape)
        .drawWithCache {
            val r = minOf(radius.toPx(), size.minDimension / 2f)
            val h = size.height.coerceAtLeast(1f)
            val bevel = Brush.linearGradient(listOf(
                Color.White.copy(.65f), Neon.cyan.copy(.24f), border.copy(.16f),
                Neon.violet.copy(.34f), border.copy(.10f)))
            val flare = Brush.verticalGradient(listOf(Color.White.copy(if (day) .40f else .08f),
                Color.White.copy(0f)), endY = h * .35f)
            val shine = Brush.verticalGradient(listOf(Color.White.copy(.29f), Color.White.copy(0f)),
                endY = minOf(10.dp.toPx(), h / 3))
            // The light bends toward the two near corners, then fades along the far edge.
            val left = Offset(0f, h * .12f)
            val right = Offset(size.width, h * .92f)
            val falloff = minOf(size.width * .42f, h * 1.8f).coerceAtLeast(1f)
            val cool = Brush.radialGradient(listOf(Neon.cyan.copy(.13f), Neon.cyan.copy(0f)), left, falloff)
            val warm = Brush.radialGradient(listOf(Neon.violet.copy(.16f), Neon.violet.copy(0f)), right, falloff)
            val inner = Brush.linearGradient(listOf(Color.White.copy(.34f),Color.White.copy(0f),
                Neon.cyan.copy(.04f), Neon.violet.copy(.12f)), start = left, end = right)
            val line = 1.dp.toPx()
            val rect = Size((size.width - line).coerceAtLeast(0f), (h - line).coerceAtLeast(0f))
            val top = Offset(line / 2, line / 2)
            val corner = CornerRadius((r - line / 2).coerceAtLeast(0f))
            val reflection = Brush.radialGradient(listOf(edge.copy(alpha = if (glow == null) 0f else .21f),
                edge.copy(alpha = 0f)), Offset(size.width * .5f, h), h.coerceAtLeast(48.dp.toPx()))
            onDrawWithContent {
                drawRect(fill.copy(alpha = opacity))
                drawRect(cool)
                drawRect(warm)
                drawRect(flare)
                if (glow != null) drawRect(reflection)
                drawContent()
                if (rect.minDimension > 2 * line) {
                    drawRoundRect(inner, Offset(line*1.5f, line*1.5f),
                        Size(rect.width - 2*line, rect.height - 2*line),
                        CornerRadius((r - line*1.5f).coerceAtLeast(0f)), style = Stroke(line*.7f))
                }
                drawRoundRect(bevel, top, rect, corner, style = Stroke(line))
                drawRoundRect(shine, top, rect, corner, style = Stroke(line))
                if (glow != null) drawRoundRect(edge, top, rect, corner, style = Stroke(line * 1.4f))
            }
        }
}

@Composable
internal fun Modifier.pressable(
    enabled: Boolean = true,
    label: String? = null,
    onClick: () -> Unit
): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) .97f else 1f,
        tween(if (LocalOptions.current.animations) 200 else 0), label = "button")
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
        alpha = if (enabled) 1f else .48f
    }.clickable(interactionSource = source, indication = null, enabled = enabled,
        role = Role.Button, onClickLabel = label, onClick = onClick)
}

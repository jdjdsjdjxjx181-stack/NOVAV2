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

/** Calm, low-chroma surfaces for browser controls and the companion. */
internal object NovaSurface {
    val ink = Color(0xFF15161A)
    val cloud = Color(0xFFF6F6F8)
    val lavender = Color(0xFFD8D6FE)
    val target = 48.dp
    @Composable fun day() = MaterialTheme.colorScheme.background.luminance() > .5f
    @Composable fun label() = if (day()) ink else cloud
    @Composable fun muted() = if (day()) Color(0xFF585A62) else Color(0xFFB7B8C2)
    @Composable fun base() = if (day()) cloud else ink
    @Composable fun raised() = if (day()) Color.White else Color(0xFF25262C)
    @Composable fun tint() = if (day()) Color(0xFF504A96) else lavender
}

@Composable
internal fun Modifier.softPanel(radius: Dp = 22.dp, floating: Boolean = false): Modifier {
    val shape = if (radius > 100.dp) CircleShape else RoundedCornerShape(radius)
    val day = NovaSurface.day()
    val key = NovaSurface.label()
    val border = if (day) key.copy(.09f) else Color.White.copy(if (floating) .17f else .08f)
    val tone = NovaSurface.raised()
    return this.then(if (floating) Modifier.shadow(8.dp, shape, clip = false) else Modifier)
        .clip(shape).background(tone.copy(if (floating) .93f else 1f))
        .border(1.dp, border, shape)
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

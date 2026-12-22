package com.nova.browser.ui

import android.animation.ValueAnimator
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.PathParser
import com.nova.browser.R
import kotlinx.coroutines.delay

@Composable
internal fun YukiChibiModel(size: Dp, speaking: Boolean, mouthAnimationEnabled: Boolean) {
    val animate = LocalOptions.current.animations && LocalOptions.current.yukiMotion && ValueAnimator.areAnimatorsEnabled()
    val onStage = size >= 76.dp && animate
    val breath = remember { Animatable(0f) }
    val ear = remember { Animatable(0f) }
    val tail = remember { Animatable(0f) }
    val voice = remember { Animatable(0f) }
    var blink by remember { mutableStateOf(false) }
    val parts = remember { YukiParts() }
    if (onStage) {
        LaunchedEffect(Unit) {
            while (true) {
                breath.animateTo(1f, tween(1750))
                breath.animateTo(0f, tween(2050))
                delay(240)
            }
        }
        LaunchedEffect(Unit) {
            while (true) {
                tail.animateTo(2.6f, tween(1450))
                tail.animateTo(-2.2f, tween(1730))
                delay(130)
            }
        }
        LaunchedEffect(Unit) {
            delay(2400)
            while (true) {
                blink = true
                delay(115)
                blink = false
                delay(kotlin.random.Random.nextLong(2850, 5450))
            }
        }
        LaunchedEffect(speaking) {
            if (!speaking) delay(3100)
            while (true) {
                ear.animateTo(4.5f, tween(120))
                ear.animateTo(-1.4f, tween(105))
                ear.animateTo(0f, tween(155))
                delay(4900)
            }
        }
    }
    LaunchedEffect(speaking, mouthAnimationEnabled, animate) {
        if (animate && speaking && mouthAnimationEnabled) {
            while (true) {
                voice.animateTo(1f, tween(75))
                voice.animateTo(0.18f, tween(90))
                delay(20)
                voice.animateTo(0.65f, tween(70))
                voice.animateTo(0f, tween(65))
                delay(32)
            }
        } else voice.snapTo(0f)
    }

    Image(
        painter = painterResource(R.drawable.yuki_chibi),
        contentDescription = "Юки",
        contentScale = ContentScale.Fit,
        modifier = Modifier.size(size)
            .graphicsLayer {
                if (onStage) {
                    translationY = -this.size.height * (0.005f * breath.value + 0.006f * voice.value)
                    scaleY = 1f + 0.01f * breath.value
                }
            }
            .drawWithContent {
                val canvas = drawContext.canvas.nativeCanvas
                val unit = this.size.height / 512f
                if (onStage) {
                    val base = canvas.save()
                    canvas.scale(unit, unit)
                    canvas.translate(64f, 0f)
                    parts.cutouts.forEach { canvas.clipOutPath(it) }
                    canvas.translate(-64f, 0f)
                    canvas.scale(1f / unit, 1f / unit)
                    drawContent()
                    canvas.restoreToCount(base)
                    fun layer(path: Path, angle: Float, x: Float, y: Float) {
                        val save = canvas.save()
                        canvas.rotate(angle, (64f + x) * unit, y * unit)
                        canvas.scale(unit, unit)
                        canvas.translate(64f, 0f)
                        canvas.clipPath(path)
                        canvas.translate(-64f, 0f)
                        canvas.scale(1f / unit, 1f / unit)
                        this@drawWithContent.drawContent()
                        canvas.restoreToCount(save)
                    }
                    layer(parts.left, -ear.value, 91f, 42f)
                    layer(parts.right, ear.value * 0.8f, 239f, 37f)
                    layer(parts.tail, tail.value, 298f, 266f)
                } else drawContent()
                if ((onStage && blink) || voice.value > 0.05f) {
                    val save = canvas.save()
                    canvas.scale(unit, unit)
                    canvas.translate(64f, 0f)
                    parts.face(canvas, onStage && blink, voice.value)
                    canvas.restoreToCount(save)
                }
            }
    )
}

// Cut lines in the 384 × 512 artwork's coordinate space. Keep the roots fixed.
private class YukiParts {
    private fun path(d: String) = requireNotNull(PathParser.createPathFromPathData(d))
    val left = path("M52 -4 L116 -4 L118 25 Q99 36 83 63 L54 58 Z")
    val right = path("M205 -6 L280 -6 L277 53 L252 53 Q239 28 211 17 Z")
    val tail = path("M260 164 L288 152 L383 150 L383 278 L312 277 Q289 267 270 276 L257 247 L257 215 L271 186 Z")
    val cutouts = listOf(
        path("M52 -4 L116 -4 L116 22 Q97 33 80 61 L54 56 Z"),
        path("M205 -6 L280 -6 L277 51 L255 51 Q242 26 213 14 Z"),
        path("M260 164 L288 152 L383 150 L383 275 L312 274 Q289 264 270 273 L257 247 L257 215 L271 186 Z")
    )
    private val lids = path("M122 117 Q148 106 164 110 L169 117 L141 129 Z M192 103 L214 93 L237 86 L225 110 L198 112 Z")
    private val lashes = path("M126 119 Q145 129 167 115 M194 104 Q216 112 233 92")
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }

    fun face(canvas: Canvas, blink: Boolean, amount: Float) {
        paint.style = Paint.Style.FILL
        if (blink) {
            paint.color = 0xFFFFD6D5.toInt()
            canvas.drawPath(lids, paint)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2.7f
            paint.color = 0xFF36132B.toInt()
            canvas.drawPath(lashes, paint)
            paint.style = Paint.Style.FILL
        }
        if (amount > 0.05f) {
            val radius = 1.3f + 3.6f * amount
            paint.color = 0xFF661D3A.toInt()
            canvas.drawOval(182f, 133f - radius, 189f, 133f + radius, paint)
            paint.color = 0xFFFF8CA9.toInt()
            canvas.drawOval(183.5f, 133f, 188f, 133f + radius * 0.85f, paint)
        }
    }
}

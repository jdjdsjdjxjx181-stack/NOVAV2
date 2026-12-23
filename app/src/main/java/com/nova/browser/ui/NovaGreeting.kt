package com.nova.browser.ui

import android.animation.ValueAnimator
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.Shader
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.PathParser

@Composable
internal fun NovaGreeting(content: @Composable () -> Unit) {
    val enabled = LocalOptions.current.animations
    var visible by rememberSaveable { mutableStateOf(enabled && ValueAnimator.areAnimatorsEnabled()) }
    val ink = remember { Animatable(0f) }
    val reveal = remember { Animatable(0f) }
    // Keep the content at the same composition position throughout the entrance.
    Box(Modifier.fillMaxSize()) {
        val backdrop = if (!visible) Modifier else Modifier
            .clearAndSetSemantics { }
            .blur(14.dp)
        Box(Modifier.fillMaxSize().then(backdrop)) { content() }
        if (visible) {
            BackHandler { visible = false }
            LaunchedEffect(Unit) {
                ink.animateTo(1f, tween(860, easing = LinearEasing))
                reveal.animateTo(1f, tween(durationMillis = 260, delayMillis = 160))
                visible = false
            }
            val shade = if (Build.VERSION.SDK_INT >= 31) 0.62f else 0.93f
            Box(
                Modifier.fillMaxSize()
                    .graphicsLayer { alpha = 1f - reveal.value }
                    .background(Brush.radialGradient(listOf(
                        Color(0xFF272933).copy(alpha = shade), Color(0xFA15161A)
                    )))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null, onClickLabel = "Привет! Открыть браузер"
                    ) { visible = false },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    Modifier.widthIn(max = 480.dp).fillMaxWidth(0.82f)
                        .graphicsLayer { translationY = -20.dp.toPx() * reveal.value },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    YukiChibiModel(152.dp, speaking=ink.value in .17f.. .76f, mouthAnimationEnabled=true,
                        expression=Expression.WARM)
                    val lettering = remember { GreetingInk() }
                    Canvas(Modifier.fillMaxWidth(.65f).aspectRatio(340f / 134f)) {
                        val canvas = drawContext.canvas.nativeCanvas
                        val save = canvas.save()
                        canvas.scale(size.width / 340f, size.height / 134f)
                        lettering.draw(canvas, ink.value)
                        canvas.restoreToCount(save)
                    }
                    Text("NOVA", color = Color(0xFFE9DCFF), fontSize = 12.sp, letterSpacing = 6.sp,
                        modifier = Modifier.graphicsLayer {
                            alpha = ((ink.value - 0.55f) / 0.4f).coerceIn(0f, 1f)
                            translationY = (1f - alpha) * 8.dp.toPx()
                        })
                }
            }
        }
    }
}

// One contour per pen stroke. Measure distance so the pen moves at a steady speed.
private class GreetingInk {
    private val strokes = listOf(
        "M12 47 C7 15 65 34 100 19",
        "M48 27 C39 55 31 104 13 91",
        "M88 24 C77 57 53 119 95 69",
        "M104 51 L83 121",
        "M98 73 C118 37 139 48 124 78 C115 95 94 91 109 83 C120 80 132 81 146 54",
        "M146 54 C124 115 152 85 169 53 C151 105 177 92 197 49 C217 4 179 28 178 79 C178 101 211 81 204 66 C200 58 186 66 181 73 C197 80 229 72 231 58 C232 44 206 57 213 82 C217 98 239 82 250 54",
        "M250 54 L239 88 C259 46 274 38 257 88 C278 45 294 40 280 78 C274 97 293 89 302 74",
        "M323 27 Q315 47 309 68",
        "M304 87 L304.5 85"
    ).map { PathMeasure(PathParser.createPathFromPathData(it), false) }
    private val length = strokes.sumOf { it.length.toDouble() }.toFloat()
    private val line = Path()
    private val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 5.2f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        shader = LinearGradient(15f, 0f, 322f, 85f, intArrayOf(
            0xFFD8CCFF.toInt(), 0xFFFFFFFF.toInt(), 0xFFFFC5E7.toInt()
        ), null, Shader.TileMode.CLAMP)
    }

    fun draw(canvas: android.graphics.Canvas, fraction: Float) {
        line.rewind()
        var left = length * fraction
        for (stroke in strokes) {
            if (left <= 0f) break
            stroke.getSegment(0f, minOf(left, stroke.length), line, true)
            left -= stroke.length
        }
        canvas.drawPath(line, pen)
    }
}

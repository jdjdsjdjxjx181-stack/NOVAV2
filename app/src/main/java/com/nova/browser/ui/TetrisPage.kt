package com.nova.browser.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Icon
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val TETROMINO_COLORS = listOf(
    Color(0xFF94C9D7),
    Color(0xFF859ADC),
    Color(0xFFD59D75),
    Color(0xFFE1C28A),
    Color(0xFF89C7AF),
    Color(0xFFBAACE6),
    Color(0xFFD98FA7)
)

@Composable
fun TetrisPage(
    panelAlpha: Float,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val highScoreStore = remember { context.getSharedPreferences("nova_tetris", 0) }
    var game by remember { mutableStateOf(TetrisState.fresh()) }
    var bestScore by remember { mutableStateOf(highScoreStore.getInt("best_score", 0)) }

    LaunchedEffect(game.paused, game.gameOver, game.level) {
        if (!game.paused && !game.gameOver) {
            while (true) {
                val speed = (630L - game.level * 45L).coerceAtLeast(130L)
                delay(speed)
                game = game.move(0, 1)
            }
        }
    }
    LaunchedEffect(game.score) {
        if (game.score > bestScore) {
            bestScore = game.score
            highScoreStore.edit().putInt("best_score", bestScore).apply()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIcon(NovaIcons.ArrowBack,tr("Назад","Back"),click=onBack)
            NovaHeading(tr("Тетрис","Tetris"),Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                TetrisBoard(game = game, modifier = Modifier.fillMaxWidth().aspectRatio(0.5f))
                if (game.paused || game.gameOver) {
                    Surface(
                        color = NovaSurface.ink,
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
                    ) {
                        Text(
                            if (game.gameOver) "Игра окончена" else "Пауза",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.weight(0.82f),
                color = MaterialTheme.colorScheme.surface.copy(alpha = panelAlpha.coerceIn(0.35f, 0.92f)),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
            ) {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()).padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ScoreLine("Счёт", game.score.toString())
                    ScoreLine("Рекорд", bestScore.toString())
                    ScoreLine("Линии", game.lines.toString())
                    ScoreLine("Уровень", (game.level + 1).toString())
                    Button(
                        onClick = { game = game.copy(paused = !game.paused) },
                        enabled = !game.gameOver,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NovaSurface.tint()
                        )
                    ) { Text(if (game.paused) "Продолжить" else "Пауза") }
                    OutlinedButton(
                        onClick = { game = TetrisState.fresh() },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Заново") }
                    Text(
                        "Собирай полные ряды.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ControlButton("←", Modifier.weight(1f)) { game = game.move(-1, 0) }
            ControlButton("↻", Modifier.weight(1f)) { game = game.rotatePiece() }
            ControlButton("→", Modifier.weight(1f)) { game = game.move(1, 0) }
            ControlButton("↓", Modifier.weight(1f)) { game = game.move(0, 1, awardSoftDropPoint = true) }
            ControlButton("Сброс", Modifier.weight(1.35f)) { game = TetrisState.fresh() }
        }
        Button(
            onClick = { game = game.hardDrop() },
            modifier = Modifier.fillMaxWidth(),
            enabled = !game.paused && !game.gameOver,
            colors = ButtonDefaults.buttonColors(
                containerColor = NovaSurface.tint()
            )
        ) { Text("Быстро опустить фигуру") }
    }
}

@Composable
private fun ScoreLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(label, fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary)
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ControlButton(label: String, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick=onClick,modifier=modifier.height(48.dp),contentPadding=PaddingValues(0.dp)) {
        val action=when(label) {
            "←" -> NovaIcons.ArrowBack to tr("Влево","Left")
            "→" -> NovaIcons.ArrowForward to tr("Вправо","Right")
            "↻" -> NovaIcons.Rotate to tr("Повернуть","Rotate")
            "↓" -> NovaIcons.ArrowDown to tr("Вниз","Down")
            else -> NovaIcons.Refresh to tr("Заново","Restart")
        }
        Icon(action.first,action.second)
    }
}

@Composable
private fun TetrisBoard(game: TetrisState, modifier: Modifier = Modifier) {
    val visible = remember(game.board, game.active) {
        game.board.map { it.toList() }.map { it.toMutableList() }
    }
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF18191F))
            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
    ) {
        val cellWidth = size.width / BOARD_WIDTH
        val cellHeight = size.height / BOARD_HEIGHT

        for (row in 0 until BOARD_HEIGHT) {
            for (column in 0 until BOARD_WIDTH) {
                drawRect(
                    color = Color.White.copy(alpha = 0.045f),
                    topLeft = Offset(column * cellWidth, row * cellHeight),
                    size = Size(cellWidth - 1f, cellHeight - 1f)
                )
                val filled = visible[row][column]
                if (filled != 0) {
                    drawRoundRect(
                        color = TETROMINO_COLORS[filled - 1],
                        topLeft = Offset(column * cellWidth + 1f, row * cellHeight + 1f),
                        size = Size(cellWidth - 2f, cellHeight - 2f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }
        }

        cellsFor(game.active).forEach { cell ->
            if (cell.x in 0 until BOARD_WIDTH && cell.y in 0 until BOARD_HEIGHT) {
                drawRoundRect(
                    color = TETROMINO_COLORS[game.active.type].copy(alpha = 0.96f),
                    topLeft = Offset(cell.x * cellWidth + 1f, cell.y * cellHeight + 1f),
                    size = Size(cellWidth - 2f, cellHeight - 2f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }
    }
}

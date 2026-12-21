package com.nova.browser.ui

import androidx.compose.foundation.Canvas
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
import kotlin.random.Random

private const val BOARD_WIDTH = 10
private const val BOARD_HEIGHT = 20

private data class TetrisCell(val x: Int, val y: Int)
private data class FallingTetromino(
    val type: Int,
    val x: Int = 3,
    val y: Int = 0,
    val rotation: Int = 0
)

private data class TetrisState(
    val board: List<List<Int>>,
    val active: FallingTetromino,
    val score: Int = 0,
    val lines: Int = 0,
    val paused: Boolean = false,
    val gameOver: Boolean = false
) {
    val level: Int get() = lines / 10

    companion object {
        fun fresh(): TetrisState = TetrisState(
            board = List(BOARD_HEIGHT) { List(BOARD_WIDTH) { 0 } },
            active = FallingTetromino(Random.nextInt(TETROMINOES.size))
        )
    }
}

private val TETROMINOES = listOf(
    listOf(TetrisCell(0, 1), TetrisCell(1, 1), TetrisCell(2, 1), TetrisCell(3, 1)), // I
    listOf(TetrisCell(0, 0), TetrisCell(0, 1), TetrisCell(1, 1), TetrisCell(2, 1)), // J
    listOf(TetrisCell(2, 0), TetrisCell(0, 1), TetrisCell(1, 1), TetrisCell(2, 1)), // L
    listOf(TetrisCell(1, 0), TetrisCell(2, 0), TetrisCell(1, 1), TetrisCell(2, 1)), // O
    listOf(TetrisCell(1, 0), TetrisCell(2, 0), TetrisCell(0, 1), TetrisCell(1, 1)), // S
    listOf(TetrisCell(1, 0), TetrisCell(0, 1), TetrisCell(1, 1), TetrisCell(2, 1)), // T
    listOf(TetrisCell(0, 0), TetrisCell(1, 0), TetrisCell(1, 1), TetrisCell(2, 1))  // Z
)

private val TETROMINO_COLORS = listOf(
    Color(0xFF49D7F2),
    Color(0xFF6F8CFF),
    Color(0xFFFFA64D),
    Color(0xFFFFD65A),
    Color(0xFF61D99B),
    Color(0xFFBE83FF),
    Color(0xFFFF6E9A)
)

private fun cellsFor(piece: FallingTetromino): List<TetrisCell> {
    var cells = TETROMINOES[piece.type]
    repeat(piece.rotation % 4) {
        cells = cells.map { cell -> TetrisCell(3 - cell.y, cell.x) }
    }
    return cells.map { TetrisCell(it.x + piece.x, it.y + piece.y) }
}

private fun fits(board: List<List<Int>>, piece: FallingTetromino): Boolean =
    cellsFor(piece).all { cell ->
        cell.x in 0 until BOARD_WIDTH &&
            cell.y < BOARD_HEIGHT &&
            (cell.y < 0 || board[cell.y][cell.x] == 0)
    }

private fun TetrisState.move(dx: Int, dy: Int): TetrisState {
    if (paused || gameOver) return this
    val moved = active.copy(x = active.x + dx, y = active.y + dy)
    if (fits(board, moved)) {
        return copy(active = moved, score = if (dy > 0) score + dy else score)
    }
    return if (dy > 0) lockActive() else this
}

private fun TetrisState.rotatePiece(): TetrisState {
    if (paused || gameOver || active.type == 3) return this
    val candidates = listOf(0, -1, 1, -2, 2)
    val rotated = candidates
        .map { shift -> active.copy(x = active.x + shift, rotation = (active.rotation + 1) % 4) }
        .firstOrNull { fits(board, it) }
    return if (rotated == null) this else copy(active = rotated)
}

private fun TetrisState.hardDrop(): TetrisState {
    if (paused || gameOver) return this
    var falling = active
    var distance = 0
    while (fits(board, falling.copy(y = falling.y + 1))) {
        falling = falling.copy(y = falling.y + 1)
        distance++
    }
    return copy(active = falling, score = score + distance * 2).lockActive()
}

private fun TetrisState.lockActive(): TetrisState {
    val nextBoard = board.map { it.toMutableList() }
    for (cell in cellsFor(active)) {
        if (cell.y < 0) return copy(gameOver = true, paused = false)
        if (cell.x in 0 until BOARD_WIDTH && cell.y in 0 until BOARD_HEIGHT) {
            nextBoard[cell.y][cell.x] = active.type + 1
        }
    }

    val remaining = nextBoard.filterNot { row -> row.all { it != 0 } }
    val cleared = BOARD_HEIGHT - remaining.size
    val compacted = List(cleared) { MutableList(BOARD_WIDTH) { 0 } } + remaining
    val points = when (cleared) {
        1 -> 100
        2 -> 300
        3 -> 500
        4 -> 800
        else -> 0
    } * (level + 1)
    val nextPiece = FallingTetromino(Random.nextInt(TETROMINOES.size))
    val next = copy(
        board = compacted,
        active = nextPiece,
        score = score + points,
        lines = lines + cleared
    )
    return if (fits(next.board, next.active)) next else next.copy(gameOver = true)
}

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
            OutlinedButton(onClick = onBack) { Text("‹ Назад") }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Тетрис", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text("Небольшая игра внутри NOVA", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
            }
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
                        color = Color(0xE8171024),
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
                    modifier = Modifier.padding(12.dp),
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
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = panelAlpha.coerceIn(0.45f, 0.95f))
                        )
                    ) { Text(if (game.paused) "Продолжить" else "Пауза") }
                    OutlinedButton(
                        onClick = { game = TetrisState.fresh() },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Заново") }
                    Text(
                        "Цель: заполняй горизонтальные ряды без пустот.",
                        fontSize = 10.sp,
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
            ControlButton("↓", Modifier.weight(1f)) { game = game.move(0, 1) }
            ControlButton("Сброс", Modifier.weight(1.35f)) { game = TetrisState.fresh() }
        }
        Button(
            onClick = { game = game.hardDrop() },
            modifier = Modifier.fillMaxWidth(),
            enabled = !game.paused && !game.gameOver,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = panelAlpha.coerceIn(0.45f, 0.95f))
            )
        ) { Text("Быстро опустить фигуру") }
    }
}

@Composable
private fun ScoreLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ControlButton(label: String, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier.height(44.dp)) {
        Text(label, fontSize = 17.sp, fontWeight = FontWeight.Bold)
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
            .background(Color(0xF20B0815))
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

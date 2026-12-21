package com.nova.browser.ui

import kotlin.random.Random

internal const val BOARD_WIDTH = 10
internal const val BOARD_HEIGHT = 20

internal data class TetrisCell(val x: Int, val y: Int)

internal data class FallingTetromino(
    val type: Int,
    val x: Int = 3,
    val y: Int = 0,
    val rotation: Int = 0
)

internal data class TetrisState(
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

internal fun cellsFor(piece: FallingTetromino): List<TetrisCell> {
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

/** Automatic gravity is free; only a user-triggered soft drop awards points. */
internal fun TetrisState.move(
    dx: Int,
    dy: Int,
    awardSoftDropPoint: Boolean = false
): TetrisState {
    if (paused || gameOver) return this
    val moved = active.copy(x = active.x + dx, y = active.y + dy)
    if (fits(board, moved)) {
        val points = if (awardSoftDropPoint && dy > 0) dy else 0
        return copy(active = moved, score = score + points)
    }
    return if (dy > 0) lockActive() else this
}

internal fun TetrisState.rotatePiece(): TetrisState {
    if (paused || gameOver || active.type == 3) return this
    val candidates = listOf(0, -1, 1, -2, 2)
    val rotated = candidates
        .map { shift -> active.copy(x = active.x + shift, rotation = (active.rotation + 1) % 4) }
        .firstOrNull { fits(board, it) }
    return if (rotated == null) this else copy(active = rotated)
}

internal fun TetrisState.hardDrop(): TetrisState {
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

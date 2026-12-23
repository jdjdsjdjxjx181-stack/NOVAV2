package com.nova.browser.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TetrisEngineTest {
    private fun emptyState(piece: FallingTetromino = FallingTetromino(type = 0)) = TetrisState(
        board = List(BOARD_HEIGHT) { List(BOARD_WIDTH) { 0 } },
        active = piece
    )

    @Test
    fun automaticGravityDoesNotAwardSoftDropPoints() {
        val next = emptyState().move(dx = 0, dy = 1)
        assertEquals(0, next.score)
        assertEquals(1, next.active.y)
    }

    @Test
    fun manualSoftDropAwardsOnePointPerMovedCell() {
        val next = emptyState().move(dx = 0, dy = 1, awardSoftDropPoint = true)
        assertEquals(1, next.score)
        assertEquals(1, next.active.y)
    }

    @Test
    fun squarePieceDoesNotRotate() {
        val state = emptyState(FallingTetromino(type = 3, x = 3, y = 0, rotation = 0))
        val rotated = state.rotatePiece()
        assertEquals(state.active, rotated.active)
    }

    @Test
    fun hardDropAwardsTwoPointsPerCell() {
        val dropped = emptyState(FallingTetromino(type = 3, x = 3, y = 0)).hardDrop()
        assertEquals(36, dropped.score)
        assertTrue(dropped.board.flatten().any { it != 0 })
    }
}

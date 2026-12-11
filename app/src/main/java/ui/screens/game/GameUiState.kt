package ui.screens.game

import game.model.Player
import ui.components.BoardState
import ui.components.CellState

data class GameUiState(
    val turn: Player = Player.X,
    val moveCount: Int = 0,
    val cells: List<CellState> = List(9) { CellState.EMPTY },
    val winningLine: List<Int>? = null,
    val boardState: BoardState = BoardState.PLAYING,
    val isFinished: Boolean = false,
    val winner: Player? = null,
    val isDraw: Boolean = false,
    val humanMark: Player = Player.X,
    val isPvAi: Boolean = false,
) {
    val statusText: String
        get() = when {
            isDraw -> "Ничья"
            winner != null -> "Победил ${winner.name}"
            else -> "Ход ${turn.name}"
        }
}

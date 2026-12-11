package ui.screens.result

import game.model.Player
import ui.components.CellState

data class ResultUiState(
    val winner: Player?,
    val isDraw: Boolean,
    val cells: List<CellState>,
    val winningLine: List<Int>?,
) {
    val title: String
        get() = if (isDraw || winner == null) "Ничья" else "Победил ${winner.name}"
}

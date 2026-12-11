package game.engine

import game.model.Board
import game.model.Player

object WinDetector {
    fun winner(board: Board): Player? {
        val cells = board.cells

        val lines = listOf(
            // rows
            listOf(0, 1, 2),
            listOf(3, 4, 5),
            listOf(6, 7, 8),
            // columns
            listOf(0, 3, 6),
            listOf(1, 4, 7),
            listOf(2, 5, 8),
            // diagonals
            listOf(0, 4, 8),
            listOf(2, 4, 6)
        )

        for (line in lines) {
            val (a, b, c) = line
            val first = cells[a]
            if (first != null && cells[b] == first && cells[c] == first) {
                return first
            }
        }

        return null
    }
}

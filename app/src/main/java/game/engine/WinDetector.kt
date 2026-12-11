package game.engine

import game.model.Board
import game.model.Player

object WinDetector {

    /** Все выигрышные тройки индексов (0..8). */
    val lines: List<List<Int>> = listOf(
        listOf(0, 1, 2),
        listOf(3, 4, 5),
        listOf(6, 7, 8),
        listOf(0, 3, 6),
        listOf(1, 4, 7),
        listOf(2, 5, 8),
        listOf(0, 4, 8),
        listOf(2, 4, 6),
    )

    fun winner(board: Board): Player? {
        val cells = board.cells
        for (line in lines) {
            val (a, b, c) = line
            val first = cells[a]
            if (first != null && cells[b] == first && cells[c] == first) {
                return first
            }
        }
        return null
    }

    /** Индексы выигрышной тройки или null, если победителя нет. */
    fun winningLine(board: Board): List<Int>? {
        val cells = board.cells
        for (line in lines) {
            val (a, b, c) = line
            val first = cells[a]
            if (first != null && cells[b] == first && cells[c] == first) {
                return line
            }
        }
        return null
    }
}

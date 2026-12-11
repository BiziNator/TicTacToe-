package game.model

import game.engine.WinDetector

data class Board(val cells: List<Player?>) {
    init {
        require(cells.size == 9) { "Board must contain exactly 9 cells, got ${cells.size}" }
    }

    fun place(cell: Cell, player: Player): Board? {
        if (cells[cell.index] != null) return null
        return Board(cells.toMutableList().also { it[cell.index] = player })
    }

    fun isFull(): Boolean = cells.all { it != null }

    fun winner(): Player? = WinDetector.winner(this)

    fun reset(): Board = Board(List(9) { null })
}

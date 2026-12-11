package game.model

@JvmInline
value class Cell(val index: Int) {
    init {
        require(index in 0..8) { "Cell index must be in 0..8, got $index" }
    }

    val row: Int get() = index / 3
    val col: Int get() = index % 3

    companion object {
        val All: List<Cell> = (0..8).map { Cell(it) }
    }
}

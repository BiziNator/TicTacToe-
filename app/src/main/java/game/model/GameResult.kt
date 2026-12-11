package game.model

sealed class GameResult {
    data class Win(val player: Player) : GameResult()
    data object Draw : GameResult()
}

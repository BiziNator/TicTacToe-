package game.model

sealed class GameState {
    data class Idle(val mode: GameMode) : GameState()
    data class InProgress(
        val board: Board,
        val turn: Player,
        val moveCount: Int
    ) : GameState()

    data class Finished(
        val board: Board,
        val result: GameResult,
        val replay: List<Board>
    ) : GameState()
}

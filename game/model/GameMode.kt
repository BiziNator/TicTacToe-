package game.model

sealed class GameMode {
    data object PvP : GameMode()
    data class PvAI(val difficulty: Difficulty) : GameMode()
}

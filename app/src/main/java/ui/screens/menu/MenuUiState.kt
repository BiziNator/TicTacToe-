package ui.screens.menu

import game.model.Difficulty
import game.model.FirstMover
import game.model.GameMode
import game.model.Player

data class MenuUiState(
    val mode: GameMode = GameMode.PvP,
    val humanMark: Player = Player.X,
    val firstMover: FirstMover = FirstMover.Human,
) {
    val isPvAi: Boolean get() = mode is GameMode.PvAI
    val difficulty: Difficulty? get() = (mode as? GameMode.PvAI)?.difficulty
}

sealed interface MenuIntent {
    data class SelectMode(val mode: GameMode) : MenuIntent
    data class SelectDifficulty(val difficulty: Difficulty) : MenuIntent
    data class SelectMark(val mark: Player) : MenuIntent
    data class SelectFirstMover(val firstMover: FirstMover) : MenuIntent
    data object StartGame : MenuIntent
}

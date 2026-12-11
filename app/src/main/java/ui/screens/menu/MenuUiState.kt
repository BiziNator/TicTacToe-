package ui.screens.menu

import game.model.Difficulty
import game.model.GameMode

data class MenuUiState(
    val mode: GameMode = GameMode.PvP,
) {
    val isPvAi: Boolean get() = mode is GameMode.PvAI
    val difficulty: Difficulty? get() = (mode as? GameMode.PvAI)?.difficulty
}

sealed interface MenuIntent {
    data class SelectMode(val mode: GameMode) : MenuIntent
    data class SelectDifficulty(val difficulty: Difficulty) : MenuIntent
    data object StartGame : MenuIntent
}

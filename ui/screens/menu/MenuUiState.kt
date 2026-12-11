package ui.screens.menu

/**
 * UI state of the menu screen.
 *
 * State is owned exclusively by [MenuViewModel] and exposed as a [kotlinx.coroutines.flow.StateFlow];
 * the screen only observes it and never branches on system theme — all tokens come through
 * [core.ui.theme.LocalAppTokens] (see the screen composable, not this file).
 */
enum class GameMode { PvP, PvAI }

enum class Difficulty { Easy, Medium, Hard }

sealed class MenuUiState {
    /** No mode chosen yet; nothing to render but the segmented control. */
    data object Idle : MenuUiState()

    /** A mode is selected; [difficulty] is required only when [mode] is [GameMode.PvAI]. */
    data class Ready(val mode: GameMode, val difficulty: Difficulty?) : MenuUiState() {
        /** Difficulty selector is visible only for PvAI (AnimatedVisibility on the screen). */
        val isDifficultyVisible: Boolean = mode == GameMode.PvAI
        /** Start is enabled for PvP immediately, and for PvAI only after a difficulty is chosen. */
        val isStartEnabled: Boolean = mode == GameMode.PvP || difficulty != null
    }

    /** Preview-only state (disabled look), never reached through intents. */
    data object DisabledPreview : MenuUiState()
}

/** Intent contract from the screen to [MenuViewModel]. */
sealed class MenuIntent {
    data class SelectMode(val mode: GameMode) : MenuIntent()
    data class SelectDifficulty(val difficulty: Difficulty?) : MenuIntent()
    data object StartGame : MenuIntent()
}

/** One-shot events the screen consumes (navigation, toasts, etc.). */
sealed class UiEvent {
    data class Navigate(val route: String) : UiEvent()
}

/** Screen routes. Kept next to the state until a dedicated navigation module exists. */
object Routes {
    const val Game = "game"
}

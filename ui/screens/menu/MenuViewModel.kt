package ui.screens.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import game.engine.GameEngine
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Menu screen state owner.
 *
 * Hilt wiring:
 *  - [HiltViewModel] + [Inject] make Hilt create this VM per navigation entry and satisfy
 *    the [GameEngine] constructor parameter from the DI graph (a @Binds/@Module for the
 *    game.engine.GameEngine interface is required on the app side — see report).
 *  - [gameEngine] is used only at start time: [startGame] calls [GameEngine.start] with the
 *    selected mode, then emits [UiEvent.Navigate] to [Routes.Game].
 *
 * The screen observes:
 *  - [state] via collectAsStateWithLifecycle() (recomposition source);
 *  - [events] via LaunchedEffect { events.collect { ... } } (one-shot navigation side effect).
 */
@HiltViewModel
class MenuViewModel @Inject constructor(
    private val gameEngine: GameEngine
) : ViewModel() {

    private val _state = MutableStateFlow<MenuUiState>(MenuUiState.Idle)
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(
        replay = 0,
        extraBufferCapacity = 16,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private var selectedMode: GameMode = GameMode.PvP
    private var selectedDifficulty: Difficulty? = null

    fun onIntent(intent: MenuIntent) {
        when (intent) {
            is MenuIntent.SelectMode -> selectMode(intent.mode)
            is MenuIntent.SelectDifficulty -> selectDifficulty(intent.difficulty)
            MenuIntent.StartGame -> startGame()
        }
    }

    fun selectMode(mode: GameMode) {
        selectedMode = mode
        if (mode == GameMode.PvP) selectedDifficulty = null
        _state.value = MenuUiState.Ready(mode, selectedDifficulty)
    }

    fun selectDifficulty(diff: Difficulty?) {
        if (selectedMode != GameMode.PvAI) return // selector is hidden for PvP
        selectedDifficulty = diff
        _state.value = MenuUiState.Ready(selectedMode, diff)
    }

    fun startGame() {
        val state = _state.value as? MenuUiState.Ready ?: return
        if (!state.isStartEnabled) return
        viewModelScope.launch {
            // v1 engine contract (game.engine.GameMode) ships PvP only; PvAI is mapped
            // to PvP until the engine grows PvAI support. See report: known boundary gap.
            gameEngine.start(selectedMode.toEngineMode())
            _events.emit(UiEvent.Navigate(Routes.Game))
        }
    }

    private fun GameMode.toEngineMode(): game.engine.GameMode = game.engine.GameMode.PvP
}

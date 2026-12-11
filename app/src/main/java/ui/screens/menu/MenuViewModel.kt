package ui.screens.menu

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import game.engine.GameEngine
import game.model.FirstMover
import game.model.GameConfig
import game.model.GameMode
import game.model.Player
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import ui.event.UiEvent
import ui.navigation.Routes
import javax.inject.Inject
import kotlin.random.Random

@HiltViewModel
class MenuViewModel @Inject constructor(
    private val gameEngine: GameEngine,
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(
        replay = 0,
        extraBufferCapacity = 4,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    fun onIntent(intent: MenuIntent) {
        when (intent) {
            is MenuIntent.SelectMode -> _state.update { it.copy(mode = intent.mode) }
            is MenuIntent.SelectDifficulty ->
                _state.update { it.copy(mode = GameMode.PvAI(intent.difficulty)) }
            MenuIntent.StartGame -> startGame()
        }
    }

    private fun startGame() {
        val mode = _state.value.mode

        // Знак и первый ход выбираются случайно.
        val humanMark = if (Random.nextBoolean()) Player.X else Player.O
        val firstMover = if (Random.nextBoolean()) FirstMover.Human else FirstMover.Ai

        gameEngine.start(
            GameConfig(
                mode = mode,
                humanMark = humanMark,
                firstMover = firstMover,
            )
        )
        _events.tryEmit(UiEvent.Navigate(Routes.Game))
    }
}

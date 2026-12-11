package ui.screens.result

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import data.repository.GameRepository
import game.engine.GameEngine
import game.engine.WinDetector
import game.model.GameResult
import game.model.GameState
import game.model.Player
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import ui.components.CellState
import ui.event.UiEvent
import ui.navigation.Routes
import javax.inject.Inject

@HiltViewModel
class ResultViewModel @Inject constructor(
    private val gameEngine: GameEngine,
    private val gameRepository: GameRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(gameEngine.state.value.toResultUiState())
    val state: StateFlow<ResultUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(
        replay = 0,
        extraBufferCapacity = 4,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        val finished = gameEngine.state.value
        if (finished is GameState.Finished) {
            gameRepository.recordResult(finished.result)
        }
    }

    fun playAgain() {
        gameEngine.restart()
        _events.tryEmit(UiEvent.Navigate(Routes.Game))
    }

    fun goToMenu() {
        _events.tryEmit(UiEvent.Navigate(Routes.Menu))
    }
}

private fun GameState.toResultUiState(): ResultUiState = when (this) {
    is GameState.Finished -> {
        val isDraw = result is GameResult.Draw
        val winner = (result as? GameResult.Win)?.player
        ResultUiState(
            winner = winner,
            isDraw = isDraw,
            cells = board.cells.map { it.toCellState() },
            winningLine = if (isDraw) null else WinDetector.winningLine(board),
        )
    }
    else -> ResultUiState(
        winner = null,
        isDraw = true,
        cells = List(9) { CellState.EMPTY },
        winningLine = null,
    )
}

private fun Player?.toCellState(): CellState = when (this) {
    Player.X -> CellState.X
    Player.O -> CellState.O
    null -> CellState.EMPTY
}

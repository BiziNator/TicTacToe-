package ui.screens.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import game.engine.GameEngine
import game.engine.GameEvent
import game.engine.WinDetector
import game.model.Cell
import game.model.GameConfig
import game.model.GameMode
import game.model.GameResult
import game.model.GameState
import game.model.Player
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ui.components.BoardState
import ui.components.CellState
import ui.event.UiEvent
import ui.navigation.Routes
import javax.inject.Inject

@HiltViewModel
class GameViewModel @Inject constructor(
    private val gameEngine: GameEngine,
) : ViewModel() {

    val state: StateFlow<GameUiState> = gameEngine.state
        .map { it.toUiState(gameEngine.config) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = gameEngine.state.value.toUiState(gameEngine.config),
        )

    private val _events = MutableSharedFlow<UiEvent>(
        replay = 0,
        extraBufferCapacity = 4,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            gameEngine.events.collect { event ->
                if (event is GameEvent.GameEnded) {
                    _events.emit(UiEvent.Navigate(Routes.Result))
                }
            }
        }
    }

    fun onCellClick(index: Int) {
        gameEngine.placeMove(Cell(index))
    }

    fun restart() {
        gameEngine.restart()
    }

    fun backToMenu() {
        _events.tryEmit(UiEvent.Navigate(Routes.Menu))
    }
}

private fun GameState.toUiState(config: GameConfig): GameUiState {
    val base = when (this) {
        is GameState.Idle -> GameUiState()

        is GameState.InProgress -> GameUiState(
            turn = turn,
            moveCount = moveCount,
            cells = board.cells.map { it.toCellState() },
            boardState = BoardState.PLAYING,
        )

        is GameState.Finished -> {
            val winner = (result as? GameResult.Win)?.player
            val isDraw = result is GameResult.Draw
            GameUiState(
                turn = Player.X,
                moveCount = board.cells.count { it != null },
                cells = board.cells.map { it.toCellState() },
                winningLine = WinDetector.winningLine(board),
                boardState = if (isDraw) BoardState.DRAW else BoardState.WON,
                isFinished = true,
                winner = winner,
                isDraw = isDraw,
            )
        }
    }
    return base.copy(
        humanMark = config.humanMark,
        isPvAi = config.mode is GameMode.PvAI,
    )
}

private fun Player?.toCellState(): CellState = when (this) {
    Player.X -> CellState.X
    Player.O -> CellState.O
    null -> CellState.EMPTY
}

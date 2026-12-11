package game.engine

import game.model.Board
import game.model.Cell
import game.model.Difficulty
import game.model.GameMode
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
import javax.inject.Inject

/**
 * Чистая Kotlin-реализация движка (без Android-зависимостей).
 *
 * v1: один живой матч; PvP и PvAI (O — компьютер). PvAI считает ход минимаксом
 * для Hard; для Easy/Medium выбирает псевдослучайный свободный ход.
 */
class DefaultGameEngine @Inject constructor() : GameEngine {

    private val _state = MutableStateFlow<GameState>(GameState.Idle(GameMode.PvP))
    override val state: StateFlow<GameState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<GameEvent>(
        replay = 0,
        extraBufferCapacity = 16,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val events: SharedFlow<GameEvent> = _events.asSharedFlow()

    private var lastMode: GameMode = GameMode.PvP
    private val replay: MutableList<Board> = mutableListOf()

    override fun start(mode: GameMode) {
        lastMode = mode
        replay.clear()
        _state.value = GameState.InProgress(
            board = emptyBoard(),
            turn = Player.X,
            moveCount = 0,
        )
    }

    override fun placeMove(cell: Cell): PlaceMoveResult {
        val current = _state.value
        if (current is GameState.Idle) return PlaceMoveResult.WrongTurn
        if (current is GameState.Finished) return PlaceMoveResult.GameOver

        val progress = current as GameState.InProgress
        if (progress.board.cells[cell.index] != null) return PlaceMoveResult.Occupied

        var board = progress.board.place(cell, progress.turn) ?: return PlaceMoveResult.Occupied
        replay.add(board)
        _events.tryEmit(GameEvent.MovePlaced(cell, progress.turn))

        var finished = resolveFinished(board)
        if (finished != null) {
            _state.value = finished
            _events.tryEmit(GameEvent.GameEnded((finished as GameState.Finished).result))
            return PlaceMoveResult.Placed
        }

        var moveCount = progress.moveCount + 1
        var turn = progress.turn.opponent()

        // Ход компьютера в режиме PvAI.
        val mode = lastMode
        if (mode is GameMode.PvAI && turn == Player.O) {
            val aiIndex = chooseAiMove(board, mode.difficulty) ?: return PlaceMoveResult.Placed
            board = board.place(Cell(aiIndex), Player.O) ?: return PlaceMoveResult.Placed
            replay.add(board)
            _events.tryEmit(GameEvent.MovePlaced(Cell(aiIndex), Player.O))
            moveCount += 1

            finished = resolveFinished(board)
            if (finished != null) {
                _state.value = finished
                _events.tryEmit(GameEvent.GameEnded((finished as GameState.Finished).result))
                return PlaceMoveResult.Placed
            }
            turn = Player.X
        }

        _state.value = GameState.InProgress(board = board, turn = turn, moveCount = moveCount)
        return PlaceMoveResult.Placed
    }

    override fun restart() {
        start(lastMode)
    }

    override fun undo(): Boolean = false

    private fun resolveFinished(board: Board): GameState.Finished? {
        val winner = WinDetector.winner(board)
        val result = when {
            winner != null -> GameResult.Win(winner)
            board.isFull() -> GameResult.Draw
            else -> null
        } ?: return null
        return GameState.Finished(
            board = board,
            result = result,
            replay = replay.toList(),
        )
    }

    private fun emptyBoard(): Board = Board(List(9) { null })

    private fun chooseAiMove(board: Board, difficulty: Difficulty): Int? {
        val free = board.cells.indices.filter { board.cells[it] == null }
        if (free.isEmpty()) return null
        return when (difficulty) {
            Difficulty.Easy -> free.first()
            Difficulty.Medium -> free.random()
            Difficulty.Hard -> free.maxByOrNull { score(board, it, Player.O) } ?: free.first()
        }
    }

    /** Оценка хода AI через минимакс: выигрыш +10, проигрыш -10, ничья 0, глубина учитывается. */
    private fun score(board: Board, index: Int, ai: Player): Int {
        val next = board.place(Cell(index), ai) ?: return Int.MIN_VALUE
        return minimax(next, ai.opponent(), ai, depth = 1)
    }

    private fun minimax(board: Board, turn: Player, ai: Player, depth: Int): Int {
        WinDetector.winner(board)?.let { winner ->
            return when (winner) {
                ai -> 10 - depth
                else -> depth - 10
            }
        }
        if (board.isFull()) return 0

        val scores = board.cells.indices
            .filter { board.cells[it] == null }
            .map { index ->
                val next = board.place(Cell(index), turn) ?: board
                minimax(next, turn.opponent(), ai, depth + 1)
            }

        return if (turn == ai) scores.max() else scores.min()
    }
}

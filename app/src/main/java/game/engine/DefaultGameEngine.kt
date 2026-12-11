package game.engine

import game.model.Board
import game.model.Cell
import game.model.Difficulty
import game.model.FirstMover
import game.model.GameConfig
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
 * PvP: X всегда ходит первым (классические правила), выбор знака определяет,
 * за кого играет пользователь (и, соответственно, кто ходит первым).
 * PvAI: пользователь выбирает свой знак и кто начинает; ИИ играет противоположным знаком.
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

    private var lastConfig: GameConfig = GameConfig()
    override val config: GameConfig get() = lastConfig
    private val replay: MutableList<Board> = mutableListOf()

    override fun start(config: GameConfig) {
        lastConfig = config
        replay.clear()

        val aiMark = config.humanMark.opponent()
        var board = emptyBoard()
        var turn = when {
            config.mode is GameMode.PvP -> Player.X
            config.firstMover == FirstMover.Ai -> aiMark
            else -> config.humanMark
        }
        var moveCount = 0

        // Если в PvAI первым ходит ИИ — сразу делаем его ход.
        if (config.mode is GameMode.PvAI && turn == aiMark) {
            val aiIndex = chooseAiMove(board, (config.mode as GameMode.PvAI).difficulty, aiMark) ?: 0
            board = board.place(Cell(aiIndex), aiMark) ?: board
            replay.add(board)
            _events.tryEmit(GameEvent.MovePlaced(Cell(aiIndex), aiMark))
            moveCount = 1
            turn = config.humanMark
        }

        resolveFinished(board)?.let { finished ->
            _state.value = finished
            _events.tryEmit(GameEvent.GameEnded(finished.result))
            return
        }

        _state.value = GameState.InProgress(board = board, turn = turn, moveCount = moveCount)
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
            _events.tryEmit(GameEvent.GameEnded(finished.result))
            return PlaceMoveResult.Placed
        }

        var moveCount = progress.moveCount + 1
        var turn = progress.turn.opponent()

        val config = lastConfig
        val mode = config.mode
        val aiMark = config.humanMark.opponent()
        if (mode is GameMode.PvAI && turn == aiMark) {
            val aiIndex = chooseAiMove(board, mode.difficulty, aiMark) ?: return PlaceMoveResult.Placed
            board = board.place(Cell(aiIndex), aiMark) ?: return PlaceMoveResult.Placed
            replay.add(board)
            _events.tryEmit(GameEvent.MovePlaced(Cell(aiIndex), aiMark))
            moveCount += 1

            finished = resolveFinished(board)
            if (finished != null) {
                _state.value = finished
                _events.tryEmit(GameEvent.GameEnded(finished.result))
                return PlaceMoveResult.Placed
            }
            turn = config.humanMark
        }

        _state.value = GameState.InProgress(board = board, turn = turn, moveCount = moveCount)
        return PlaceMoveResult.Placed
    }

    override fun restart() {
        start(lastConfig)
    }

    override fun undo(): Boolean = false

    private fun resolveFinished(board: Board): GameState.Finished? {
        val winner = WinDetector.winner(board)
        val result = when {
            winner != null -> GameResult.Win(winner)
            board.isFull() -> GameResult.Draw
            else -> null
        } ?: return null
        return GameState.Finished(board = board, result = result, replay = replay.toList())
    }

    private fun emptyBoard(): Board = Board(List(9) { null })

    private fun chooseAiMove(board: Board, difficulty: Difficulty, aiMark: Player): Int? {
        val free = board.cells.indices.filter { board.cells[it] == null }
        if (free.isEmpty()) return null
        return when (difficulty) {
            Difficulty.Easy -> free.first()
            Difficulty.Medium -> free.random()
            Difficulty.Hard -> free.maxByOrNull { score(board, it, aiMark) } ?: free.first()
        }
    }

    private fun score(board: Board, index: Int, aiMark: Player): Int {
        val next = board.place(Cell(index), aiMark) ?: return Int.MIN_VALUE
        return minimax(next, aiMark.opponent(), aiMark, depth = 1)
    }

    private fun minimax(board: Board, turn: Player, aiMark: Player, depth: Int): Int {
        WinDetector.winner(board)?.let { winner ->
            return when (winner) {
                aiMark -> 10 - depth
                else -> depth - 10
            }
        }
        if (board.isFull()) return 0

        val scores = board.cells.indices
            .filter { board.cells[it] == null }
            .map { index ->
                val next = board.place(Cell(index), turn) ?: board
                minimax(next, turn.opponent(), aiMark, depth + 1)
            }

        return if (turn == aiMark) scores.max() else scores.min()
    }
}

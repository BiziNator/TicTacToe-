package game.engine

import game.model.Cell
import game.model.GameConfig
import game.model.GameResult
import game.model.GameState
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/** События движка для одноразовых side-effects (навигация, звук). */
sealed interface GameEvent {
    data class MovePlaced(val cell: Cell, val player: game.model.Player) : GameEvent
    data class GameEnded(val result: GameResult) : GameEvent
}

/** Результат попытки сделать ход. */
enum class PlaceMoveResult {
    Placed,
    Occupied,
    WrongTurn,
    GameOver,
}

/**
 * Доменный контракт игры. Реализации владеют мутабельным состоянием
 * и отдают его наружу только через Flow.
 */
interface GameEngine {
    /** Конфигурация текущей (или последней) партии. */
    val config: GameConfig
    val state: StateFlow<GameState>
    val events: SharedFlow<GameEvent>

    fun start(config: GameConfig)
    fun placeMove(cell: Cell): PlaceMoveResult
    fun restart()
    fun undo(): Boolean
}

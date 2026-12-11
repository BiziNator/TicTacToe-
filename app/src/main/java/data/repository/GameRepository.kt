package data.repository

import game.model.GameResult

data class GameRecord(
    val result: GameResult,
    val timestamp: Long,
)

/**
 * Хранение истории партий. v1 — in-memory; интерфейс позволяет позже
 * заменить реализацию на DataStore/Room без изменения UI.
 */
interface GameRepository {
    fun recordResult(result: GameResult)
    fun history(): List<GameRecord>
}

package data.repository

import game.model.GameResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryGameRepository @Inject constructor() : GameRepository {

    private val records = mutableListOf<GameRecord>()

    override fun recordResult(result: GameResult) {
        records.add(
            GameRecord(
                result = result,
                timestamp = System.currentTimeMillis(),
            )
        )
        if (records.size > MAX_RECORDS) {
            records.removeAt(0)
        }
    }

    override fun history(): List<GameRecord> = records.toList()

    private companion object {
        const val MAX_RECORDS = 50
    }
}

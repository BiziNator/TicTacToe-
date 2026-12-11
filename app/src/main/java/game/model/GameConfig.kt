package game.model

/** Кто делает первый ход в режиме PvAI. */
enum class FirstMover { Human, Ai }

/**
 * Конфигурация новой партии.
 * В PvP первый ход всегда у X (по классическим правилам), [humanMark] — за кого играет пользователь.
 * В PvAI [humanMark] — знак пользователя, ИИ получает противоположный.
 */
data class GameConfig(
    val mode: GameMode = GameMode.PvP,
    val humanMark: Player = Player.X,
    val firstMover: FirstMover = FirstMover.Human,
)

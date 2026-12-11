package game.model

enum class Player {
    X,
    O;

    fun opponent(): Player = when (this) {
        X -> O
        O -> X
    }
}

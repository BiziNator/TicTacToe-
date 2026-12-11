package ui.navigation

/**
 * Константы маршрутов для NavHost.
 * Строки маршрутов — плоские идентификаторы; аргументы передаются
 * через шаблон "route/{arg}" и объявляются в composable.
 */
sealed interface Routes {
    val route: String

    object Menu : Routes {
        override val route = "menu"
    }

    object Game : Routes {
        override val route = "game"
        const val gameIdArg = "gameId"

        /**
         * @param gameId nullable; при null маршрут без аргумента,
         * при наличии — "game/{gameId}".
         */
        fun createRoute(gameId: String? = null): String =
            if (gameId != null) "game/$gameId" else "game"
    }

    object Result : Routes {
        override val route = "result"
        const val gameIdArg = "gameId"

        fun createRoute(gameId: String): String = "result/$gameId"
    }
}

package ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.material3.LocalReduceMotion
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import ui.screens.game.GameScreen
import ui.screens.game.GameViewModel
import ui.screens.menu.MenuScreen
import ui.screens.menu.MenuViewModel
import ui.screens.result.ResultScreen
import ui.screens.result.ResultViewModel

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Routes.Menu.route,
) {
    val reduceMotion = LocalReduceMotion.current

    // Базовые спецификации: без stagger, только tween.
    val spec150 = tween<Float>(150)
    val spec200 = tween<Float>(200)
    val spec250 = tween<Float>(250)
    val spec300 = tween<Float>(300)

    // Анимации для menu -> game (enter на game, exit на menu).
    val menuToGameEnter: EnterTransition = if (reduceMotion) {
        fadeIn(spec150)
    } else {
        slideInVertically(spec300) { it } + fadeIn(spec300)
    }
    val menuToGameExit: ExitTransition = if (reduceMotion) {
        fadeOut(spec150)
    } else {
        slideOutVertically(spec300) { -it } + fadeOut(spec300)
    }

    // Анимации для game -> result (enter на result, exit на game).
    val gameToResultEnter: EnterTransition = if (reduceMotion) {
        fadeIn(spec150)
    } else {
        fadeIn(spec250) + scaleIn(spec250)
    }
    val gameToResultExit: ExitTransition = if (reduceMotion) {
        fadeOut(spec150)
    } else {
        fadeOut(spec250) + scaleOut(spec250)
    }

    // Анимации для result -> game (enter на game, exit на result).
    val resultToGameEnter: EnterTransition = if (reduceMotion) {
        fadeIn(spec150)
    } else {
        fadeIn(spec200)
    }
    val resultToGameExit: ExitTransition = if (reduceMotion) {
        fadeOut(spec150)
    } else {
        fadeOut(spec200)
    }

    // Reverse для menu (popEnter на menu, popExit на result/game при возврате в menu).
    val menuPopEnter: EnterTransition = if (reduceMotion) {
        fadeIn(spec150)
    } else {
        slideInVertically(spec300) { it } + fadeIn(spec300)
    }
    val menuPopExit: ExitTransition = if (reduceMotion) {
        fadeOut(spec150)
    } else {
        slideOutVertically(spec300) { -it } + fadeOut(spec300)
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(
            route = Routes.Menu.route,
            enterTransition = { menuPopEnter },
            exitTransition = { menuToGameExit },
            popEnterTransition = { menuPopEnter },
            popExitTransition = { menuPopExit },
        ) {
            val viewModel: MenuViewModel = hiltViewModel()
            MenuScreen(
                viewModel = viewModel,
                onNavigateToGame = { gameId ->
                    navController.navigate(Routes.Game.createRoute(gameId)) {
                        popUpTo(Routes.Menu.route) { inclusive = false }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(
            route = "game/{${Routes.Game.gameIdArg}}",
            arguments = listOf(
                navArgument(Routes.Game.gameIdArg) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
            enterTransition = { resultToGameEnter },
            exitTransition = { gameToResultExit },
            popEnterTransition = { menuToGameEnter },
            popExitTransition = { menuToGameExit },
        ) { backStackEntry ->
            val viewModel: GameViewModel = hiltViewModel(backStackEntry)
            GameScreen(
                viewModel = viewModel,
                onNavigateToResult = { gameId ->
                    navController.navigate(Routes.Result.createRoute(gameId)) {
                        popUpTo(Routes.Menu.route) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onBack = {
                    navController.popBackStack()
                },
            )
        }

        composable(
            route = "result/{${Routes.Result.gameIdArg}}",
            arguments = listOf(
                navArgument(Routes.Result.gameIdArg) {
                    type = NavType.StringType
                    nullable = false
                },
            ),
            enterTransition = { gameToResultEnter },
            exitTransition = { resultToGameExit },
            popEnterTransition = { menuToGameEnter },
            popExitTransition = { menuToGameExit },
        ) { backStackEntry ->
            val viewModel: ResultViewModel = hiltViewModel(backStackEntry)
            ResultScreen(
                viewModel = viewModel,
                onNavigateToGame = { newGameId ->
                    navController.navigate(Routes.Game.createRoute(newGameId)) {
                        popUpTo(Routes.Menu.route) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onNavigateToMenu = {
                    navController.popBackStack(
                        Routes.Menu.route,
                        inclusive = true,
                    )
                },
            )
        }
    }
}

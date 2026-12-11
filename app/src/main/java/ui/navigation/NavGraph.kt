package ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import core.ui.LocalReduceMotion
import ui.screens.game.GameScreen
import ui.screens.menu.MenuScreen
import ui.screens.result.ResultScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Routes.Menu,
) {
    val reduceMotion = LocalReduceMotion.current
    val duration = if (reduceMotion) 150 else 300

    val enter: EnterTransition =
        if (reduceMotion) fadeIn(tween(duration))
        else slideInVertically(animationSpec = tween(duration)) { it } + fadeIn(tween(duration))
    val exit: ExitTransition = fadeOut(tween(duration))
    val popEnter: EnterTransition =
        if (reduceMotion) fadeIn(tween(duration))
        else slideInVertically(animationSpec = tween(duration)) { -it / 3 } + fadeIn(tween(duration))
    val popExit: ExitTransition =
        if (reduceMotion) fadeOut(tween(duration))
        else slideOutVertically(animationSpec = tween(duration)) { it / 3 } + fadeOut(tween(duration))

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { enter },
        exitTransition = { exit },
        popEnterTransition = { popEnter },
        popExitTransition = { popExit },
    ) {
        composable(Routes.Menu) {
            MenuScreen(
                onNavigateToGame = {
                    navController.navigate(Routes.Game) { launchSingleTop = true }
                },
            )
        }

        composable(Routes.Game) {
            GameScreen(
                onNavigateToResult = {
                    navController.navigate(Routes.Result) {
                        popUpTo(Routes.Game) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToMenu = {
                    navController.popBackStack(Routes.Menu, false)
                },
            )
        }

        composable(Routes.Result) {
            ResultScreen(
                onNavigateToGame = {
                    navController.navigate(Routes.Game) {
                        popUpTo(Routes.Menu) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onNavigateToMenu = {
                    navController.popBackStack(Routes.Menu, false)
                },
            )
        }
    }
}

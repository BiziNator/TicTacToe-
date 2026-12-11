package ui.screens.menu

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import game.model.Difficulty
import game.model.GameMode
import ui.event.UiEvent
import ui.navigation.Routes

@Composable
fun MenuScreen(
    viewModel: MenuViewModel = hiltViewModel(),
    onNavigateToGame: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event is UiEvent.Navigate && event.route == Routes.Game) onNavigateToGame()
        }
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Крестики-нолики",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(32.dp))

            Text(
                text = "Режим игры",
                style = MaterialTheme.typography.labelLarge,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModeButton(
                    label = "PvP",
                    selected = state.mode is GameMode.PvP,
                    onClick = { viewModel.onIntent(MenuIntent.SelectMode(GameMode.PvP)) },
                )
                ModeButton(
                    label = "PvAI",
                    selected = state.isPvAi,
                    onClick = { viewModel.onIntent(MenuIntent.SelectMode(GameMode.PvAI(Difficulty.Medium))) },
                )
            }

            AnimatedVisibility(
                visible = state.isPvAi,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(24.dp))
                    Text(
                        text = "Сложность",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        DifficultyButton("Легко", Difficulty.Easy, state.difficulty) {
                            viewModel.onIntent(MenuIntent.SelectDifficulty(it))
                        }
                        DifficultyButton("Средне", Difficulty.Medium, state.difficulty) {
                            viewModel.onIntent(MenuIntent.SelectDifficulty(it))
                        }
                        DifficultyButton("Сложно", Difficulty.Hard, state.difficulty) {
                            viewModel.onIntent(MenuIntent.SelectDifficulty(it))
                        }
                    }
                }
            }

            Spacer(Modifier.height(40.dp))
            Button(
                onClick = { viewModel.onIntent(MenuIntent.StartGame) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text("Начать игру")
            }
        }
    }
}

@Composable
private fun ModeButton(label: String, selected: Boolean, onClick: () -> Unit) {
    if (selected) {
        Button(onClick = onClick, modifier = Modifier.height(48.dp)) { Text(label) }
    } else {
        OutlinedButton(onClick = onClick, modifier = Modifier.height(48.dp)) { Text(label) }
    }
}

@Composable
private fun DifficultyButton(
    label: String,
    value: Difficulty,
    selected: Difficulty?,
    onSelect: (Difficulty) -> Unit,
) {
    if (selected == value) {
        Button(onClick = { onSelect(value) }, modifier = Modifier.height(48.dp)) { Text(label) }
    } else {
        OutlinedButton(onClick = { onSelect(value) }, modifier = Modifier.height(48.dp)) { Text(label) }
    }
}

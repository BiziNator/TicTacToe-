package ui.screens.menu

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import game.model.FirstMover
import game.model.GameMode
import game.model.Player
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Крестики-нолики",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))

            SectionLabel("Режим игры")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ChoiceButton(
                    label = "PvP",
                    selected = state.mode is GameMode.PvP,
                    onClick = { viewModel.onIntent(MenuIntent.SelectMode(GameMode.PvP)) },
                )
                ChoiceButton(
                    label = "PvAI",
                    selected = state.isPvAi,
                    onClick = { viewModel.onIntent(MenuIntent.SelectMode(GameMode.PvAI(Difficulty.Medium))) },
                )
            }

            Spacer(Modifier.height(20.dp))
            SectionLabel("Вы играете за")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ChoiceButton(
                    label = "X",
                    selected = state.humanMark == Player.X,
                    onClick = { viewModel.onIntent(MenuIntent.SelectMark(Player.X)) },
                )
                ChoiceButton(
                    label = "O",
                    selected = state.humanMark == Player.O,
                    onClick = { viewModel.onIntent(MenuIntent.SelectMark(Player.O)) },
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (state.humanMark == Player.X) {
                    "X ходит первым"
                } else {
                    "Первым ходит соперник (X)"
                },
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )

            AnimatedVisibility(
                visible = state.isPvAi,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(20.dp))
                    SectionLabel("Сложность")
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ChoiceButton(
                            label = "Легко",
                            selected = state.difficulty == Difficulty.Easy,
                            onClick = { viewModel.onIntent(MenuIntent.SelectDifficulty(Difficulty.Easy)) },
                        )
                        ChoiceButton(
                            label = "Средне",
                            selected = state.difficulty == Difficulty.Medium,
                            onClick = { viewModel.onIntent(MenuIntent.SelectDifficulty(Difficulty.Medium)) },
                        )
                        ChoiceButton(
                            label = "Сложно",
                            selected = state.difficulty == Difficulty.Hard,
                            onClick = { viewModel.onIntent(MenuIntent.SelectDifficulty(Difficulty.Hard)) },
                        )
                    }

                    Spacer(Modifier.height(20.dp))
                    SectionLabel("Первый ход")
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ChoiceButton(
                            label = "Вы",
                            selected = state.firstMover == FirstMover.Human,
                            onClick = { viewModel.onIntent(MenuIntent.SelectFirstMover(FirstMover.Human)) },
                        )
                        ChoiceButton(
                            label = "ИИ",
                            selected = state.firstMover == FirstMover.Ai,
                            onClick = { viewModel.onIntent(MenuIntent.SelectFirstMover(FirstMover.Ai)) },
                        )
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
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
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
private fun ChoiceButton(label: String, selected: Boolean, onClick: () -> Unit) {
    if (selected) {
        Button(onClick = onClick, modifier = Modifier.height(48.dp)) { Text(label) }
    } else {
        OutlinedButton(onClick = onClick, modifier = Modifier.height(48.dp)) { Text(label) }
    }
}

package ui.screens.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ui.components.BoardView
import ui.components.GameTopBar
import ui.event.UiEvent
import ui.navigation.Routes

@Composable
fun GameScreen(
    viewModel: GameViewModel = hiltViewModel(),
    onNavigateToResult: () -> Unit,
    onNavigateToMenu: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when {
                event is UiEvent.Navigate && event.route == Routes.Result -> onNavigateToResult()
                event is UiEvent.Navigate && event.route == Routes.Menu -> onNavigateToMenu()
            }
        }
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            GameTopBar(
                status = state.statusText,
                moveCountLabel = if (state.isFinished) null else "${state.moveCount} / 9",
                onBack = onNavigateToMenu,
            )

            Text(
                text = if (state.isPvAi) {
                    "Вы: ${state.humanMark.name} · ИИ: ${state.humanMark.opponent().name}"
                } else {
                    "X · O"
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                BoardView(
                    cells = state.cells,
                    winningLine = state.winningLine,
                    boardState = state.boardState,
                    onCellClick = viewModel::onCellClick,
                )

                Spacer(Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                ) {
                    OutlinedButton(
                        onClick = viewModel::restart,
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text("Рестарт")
                    }
                    TextButton(
                        onClick = onNavigateToMenu,
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text("В меню")
                    }
                }

                if (state.isFinished) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = state.statusText,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

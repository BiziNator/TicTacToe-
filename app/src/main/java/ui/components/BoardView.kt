package ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import core.ui.LocalReduceMotion
import core.ui.theme.LocalAppTokens

enum class BoardState { PLAYING, WON, DRAW }

/**
 * Доска 3x3 с подсветкой выигрышной линии.
 * Не управляет навигацией/фокусом — это ответственность экрана.
 */
@Composable
fun BoardView(
    cells: List<CellState>,
    winningLine: List<Int>?,
    boardState: BoardState,
    onCellClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    require(cells.size == 9) { "BoardView expects exactly 9 cells, got ${cells.size}" }

    val tokens = LocalAppTokens.current
    val reduceMotion = LocalReduceMotion.current
    val gap = tokens.dimens.dimenGridGap.dp
    val boardShape = RoundedCornerShape(tokens.shapes.shapeBoard.dp)

    val filled = cells.count { it != CellState.EMPTY }
    val description = when (boardState) {
        BoardState.PLAYING -> {
            val turn = if (filled % 2 == 0) "X" else "O"
            "Доска крестики-нолики, ход $turn, ход номер ${filled + 1} из 9"
        }
        BoardState.WON -> {
            val winner = winningLine?.firstOrNull()?.let { cells.getOrNull(it) }
            val name = when (winner) {
                CellState.X -> "X"
                CellState.O -> "O"
                else -> ""
            }
            if (name.isNotEmpty()) "Доска крестики-нолики, победа $name" else "Доска крестики-нолики, победа"
        }
        BoardState.DRAW -> "Доска крестики-нолики, ничья"
    }

    val progress = remember { Animatable(0f) }
    val lineKey = winningLine?.joinToString(",") ?: ""

    LaunchedEffect(lineKey, boardState, reduceMotion) {
        if (boardState == BoardState.WON && winningLine != null) {
            if (reduceMotion) {
                progress.snapTo(1f)
            } else {
                progress.snapTo(0f)
                progress.animateTo(1f, animationSpec = tween(400, easing = EaseOutCubic))
            }
        } else {
            progress.snapTo(0f)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = tokens.dimens.dimenBoardMaxWidth.dp)
            .aspectRatio(1f)
            .clip(boardShape)
            .background(Color(tokens.colors.colorSurface))
            .border(
                width = 2.dp,
                color = Color(tokens.colors.colorOnSurfaceVariant).copy(alpha = 0.25f),
                shape = boardShape,
            )
            .semantics {
                contentDescription = description
                liveRegion = LiveRegionMode.Polite
            }
            .padding(gap),
    ) {
        // Полосы сетки между клетками (рисуются под клетками, видны в зазорах).
        Canvas(modifier = Modifier.matchParentSize()) {
            val g = gap.toPx()
            val cw = (size.width - 2 * g) / 3f
            val ch = (size.height - 2 * g) / 3f
            val lineColor = Color(tokens.colors.colorOnSurfaceVariant).copy(alpha = 0.35f)
            val stroke = 2.dp.toPx()
            for (i in 1..2) {
                val x = i * cw + (2f * i - 1f) * g / 2f
                val y = i * ch + (2f * i - 1f) * g / 2f
                drawLine(
                    color = lineColor,
                    start = androidx.compose.ui.geometry.Offset(x, 0f),
                    end = androidx.compose.ui.geometry.Offset(x, size.height),
                    strokeWidth = stroke,
                )
                drawLine(
                    color = lineColor,
                    start = androidx.compose.ui.geometry.Offset(0f, y),
                    end = androidx.compose.ui.geometry.Offset(size.width, y),
                    strokeWidth = stroke,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            for (row in 0 until 3) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap),
                ) {
                    for (col in 0 until 3) {
                        val index = row * 3 + col
                        val emphasis = when {
                            boardState == BoardState.PLAYING -> CellEmphasis.DEFAULT
                            boardState == BoardState.DRAW -> CellEmphasis.BLOCKED
                            winningLine?.contains(index) == true -> CellEmphasis.WINNING
                            else -> CellEmphasis.BLOCKED
                        }
                        CellView(
                            state = cells[index],
                            emphasis = emphasis,
                            index = index,
                            onClick = {
                                if (boardState == BoardState.PLAYING) onCellClick(index)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                }
            }
        }

        if (boardState == BoardState.WON && winningLine != null && winningLine.size >= 2) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val first = winningLine.first()
                val last = winningLine.last()
                val cellW = (size.width - 2 * gap.toPx()) / 3f
                val cellH = (size.height - 2 * gap.toPx()) / 3f
                fun centerX(index: Int) = (index % 3) * (cellW + gap.toPx()) + cellW / 2f
                fun centerY(index: Int) = (index / 3) * (cellH + gap.toPx()) + cellH / 2f

                val startX = centerX(first)
                val startY = centerY(first)
                val endX = centerX(last)
                val endY = centerY(last)

                val p = progress.value
                drawLine(
                    color = Color(tokens.colors.colorPrimary),
                    start = androidx.compose.ui.geometry.Offset(startX, startY),
                    end = androidx.compose.ui.geometry.Offset(
                        startX + (endX - startX) * p,
                        startY + (endY - startY) * p,
                    ),
                    strokeWidth = 8.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

private val EaseOutCubic = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)

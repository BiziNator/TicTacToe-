package ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import core.ui.LocalReduceMotion
import core.ui.theme.LocalAppTokens

enum class CellState { EMPTY, X, O }

enum class CellEmphasis { DEFAULT, WINNING, BLOCKED }

/**
 * Клетка доски. Все размеры/цвета — из токенов темы.
 * В состоянии BLOCKED клетка не кликабельна и помечена для TalkBack как disabled.
 */
@Composable
fun CellView(
    state: CellState,
    emphasis: CellEmphasis,
    index: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAppTokens.current
    val reduceMotion = LocalReduceMotion.current

    val targetBackground = Color(
        when (emphasis) {
            CellEmphasis.DEFAULT -> tokens.colors.colorSurface
            CellEmphasis.WINNING -> tokens.colors.colorPrimaryContainer
            CellEmphasis.BLOCKED -> tokens.colors.colorSurfaceVariant
        }
    )
    val background by animateColorAsState(
        targetValue = targetBackground,
        animationSpec = tween(durationMillis = if (reduceMotion) 150 else 300),
        label = "cellBackground",
    )

    val signAlpha = remember { Animatable(if (state == CellState.EMPTY) 0f else 1f) }
    val signScale = remember { Animatable(if (state == CellState.EMPTY) 0.4f else 1f) }

    LaunchedEffect(state, reduceMotion) {
        if (state != CellState.EMPTY) {
            if (reduceMotion) {
                signScale.snapTo(1f)
                signAlpha.animateTo(1f, animationSpec = tween(150))
            } else {
                signScale.snapTo(0.4f)
                signAlpha.snapTo(0f)
                signScale.animateTo(1f, animationSpec = tween(320, easing = LinearOutSlowInEasing))
                signAlpha.animateTo(1f, animationSpec = tween(320, easing = LinearOutSlowInEasing))
            }
        } else {
            signAlpha.snapTo(0f)
            signScale.snapTo(0.4f)
        }
    }

    val enabled = emphasis != CellEmphasis.BLOCKED
    val signColor = Color(
        if (state == CellState.O) tokens.colors.colorPrimary else tokens.colors.colorOnSurface
    )

    val description = buildString {
        append("Клетка ${index + 1}, ")
        append(
            when (state) {
                CellState.EMPTY -> "пусто"
                CellState.X -> "X"
                CellState.O -> "O"
            }
        )
        if (emphasis == CellEmphasis.WINNING) append(", выигрышная")
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(tokens.shapes.shapeCell.dp))
            .background(background)
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .semantics {
                contentDescription = description
                if (!enabled) disabled()
            },
        contentAlignment = Alignment.Center,
    ) {
        if (state != CellState.EMPTY) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = signAlpha.value
                        scaleX = signScale.value
                        scaleY = signScale.value
                    }
            ) {
                val stroke = 6.dp.toPx()
                val inset = size.minDimension * 0.26f
                if (state == CellState.X) {
                    drawLine(
                        color = signColor,
                        start = androidx.compose.ui.geometry.Offset(inset, inset),
                        end = androidx.compose.ui.geometry.Offset(size.width - inset, size.height - inset),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = signColor,
                        start = androidx.compose.ui.geometry.Offset(size.width - inset, inset),
                        end = androidx.compose.ui.geometry.Offset(inset, size.height - inset),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                } else {
                    drawCircle(
                        color = signColor,
                        radius = size.minDimension / 2f - inset,
                        style = Stroke(width = stroke),
                    )
                }
            }
        }
    }
}

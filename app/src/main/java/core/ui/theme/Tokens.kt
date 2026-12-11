package core.ui.theme

import androidx.compose.runtime.compositionLocalOf

/** Семантические цвета: ARGB Long, без androidx-зависимостей в самом наборе. */
data class ColorTokens(
    val colorPrimary: Int,
    val colorOnPrimary: Int,
    val colorSurface: Int,
    val colorOnSurface: Int,
    val colorError: Int,
    val colorPrimaryContainer: Int,
    val colorOnSurfaceVariant: Int,
    val colorSurfaceVariant: Int,
)

data class TypographyToken(
    val fontSizeSp: Int,
    val lineHeightSp: Int,
    val weight: Int,
    val letterSpacingSp: Int = 0,
)

object TypographyTokens {
    val typographyDisplay = TypographyToken(28, 36, 700, 0)
    val typographySmall = TypographyToken(12, 16, 500, 1)
    val typographyButton = TypographyToken(14, 20, 600, 1)
    val typographyMenuTitle = TypographyToken(24, 32, 700, 0)
}

data class ShapeTokens(
    val shapeBoard: Int = 16,
    val shapeCell: Int = 12,
    val shapeButton: Int = 12,
    val shapeSegmented: Int = 12,
    val shapeCard: Int = 16,
)

data class DimenTokens(
    val dimenGridGap: Int = 12,
    val dimenCellMin: Int = 64,
    val dimenBoardMaxWidth: Int = 480,
    val dimenScreenPadding: Int = 16,
    val dimenButtonHeight: Int = 48,
    val dimenTopBarHeight: Int = 64,
    val dimenIconSize: Int = 24,
)

data class AppTokens(
    val colors: ColorTokens,
    val typography: TypographyTokens = TypographyTokens,
    val shapes: ShapeTokens = ShapeTokens(),
    val dimens: DimenTokens = DimenTokens(),
)

val LocalAppTokens = compositionLocalOf<AppTokens> {
    error("LocalAppTokens not provided. Wrap your tree with AppTheme.")
}

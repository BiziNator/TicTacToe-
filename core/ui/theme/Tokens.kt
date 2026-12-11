package core.ui.theme

// Семантические цвета: ARGB Long, без androidx
data class ColorTokens(
    val colorPrimary: Long,
    val colorOnPrimary: Long,
    val colorSurface: Long,
    val colorOnSurface: Long,
    val colorError: Long,
    val colorPrimaryContainer: Long,
    val colorOnSurfaceVariant: Long,
    val colorSurfaceVariant: Long,
)

// Типографика: только числа/enum-подобные константы
enum class TypographyRole { Display, Small, Button, MenuTitle }

data class TypographyToken(
    val fontSizeSp: Int,
    val lineHeightSp: Int,
    val weight: Int,
    val letterSpacingSp: Int = 0,
)

object TypographyTokens {
    val typographyDisplay = TypographyToken(34, 44, 700, 0)
    val typographySmall = TypographyToken(12, 16, 400, 1)
    val typographyButton = TypographyToken(14, 20, 500, 1)
    val typographyMenuTitle = TypographyToken(16, 24, 500, 0)
}

// Форма: угловые размеры в dp (Int)
data class ShapeTokens(
    val shapeBoard: Int = 16,
    val shapeCell: Int = 12,
    val shapeButton: Int = 12,
    val shapeSegmented: Int = 12,
    val shapeCard: Int = 16,
)

// Размеры: dp (Int)
data class DimenTokens(
    val dimenGridGap: Int = 12,
    val dimenCellMin: Int = 64,
    val dimenBoardMaxWidth: Int = 480,
    val dimenScreenPadding: Int = 16,
    val dimenButtonHeight: Int = 48,
    val dimenTopBarHeight: Int = 64,
    val dimenIconSize: Int = 24,
)

// Корневой набор токенов
data class AppTokens(
    val colors: ColorTokens,
    val typography: TypographyTokens = TypographyTokens,
    val shapes: ShapeTokens = ShapeTokens(),
    val dimens: DimenTokens = DimenTokens(),
)

// CompositionLocal: единственный канал доставки до компонентов
import androidx.compose.runtime.compositionLocalOf

val LocalAppTokens = compositionLocalOf<AppTokens> {
    error("LocalAppTokens not provided. Wrap your tree with AppTheme.")
}

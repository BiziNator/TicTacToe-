package core.ui

import androidx.compose.runtime.compositionLocalOf

/**
 * true, если в системе отключены анимации (reduce motion).
 * Значение предоставляется AppTheme; по умолчанию false.
 */
val LocalReduceMotion = compositionLocalOf { false }

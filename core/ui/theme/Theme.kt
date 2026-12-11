package core.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = 0xFF6750A4L,
    onPrimary = 0xFFFFFFFFL,
    surface = 0xFFFFFBFEL,
    onSurface = 0xFF1C1B1FL,
    error = 0xFFB3261EL,
    primaryContainer = 0xFFEADDFFL,
    onSurfaceVariant = 0xFF49454FL,
    surfaceVariant = 0xFFE7E0ECL,
)

private val DarkColors = darkColorScheme(
    primary = 0xFFD0BCFFL,
    onPrimary = 0xFF381E72L,
    surface = 0xFF1C1B1FL,
    onSurface = 0xFFE6E1E5L,
    error = 0xFFF2B8B5L,
    primaryContainer = 0xFF4F37C9L,
    onSurfaceVariant = 0xFFCAC4D0L,
    surfaceVariant = 0xFF49454FL,
)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current

    val baseScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= 31 -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    val animatedSurface by animateColorAsState(
        targetValue = baseScheme.surface,
        animationSpec = tween(durationMillis = 300),
        label = "surfaceThemeCrossfade",
    )
    val animatedPrimaryContainer by animateColorAsState(
        targetValue = baseScheme.primaryContainer,
        animationSpec = tween(durationMillis = 300),
        label = "primaryContainerThemeCrossfade",
    )

    val tokens = AppTokens(
        colors = ColorTokens(
            colorPrimary = baseScheme.primary.toArgb(),
            colorOnPrimary = baseScheme.onPrimary.toArgb(),
            colorSurface = animatedSurface.toArgb(),
            colorOnSurface = baseScheme.onSurface.toArgb(),
            colorError = baseScheme.error.toArgb(),
            colorPrimaryContainer = animatedPrimaryContainer.toArgb(),
            colorOnSurfaceVariant = baseScheme.onSurfaceVariant.toArgb(),
            colorSurfaceVariant = baseScheme.surfaceVariant.toArgb(),
        ),
    )

    CompositionLocalProvider(LocalAppTokens provides tokens) {
        MaterialTheme(colorScheme = baseScheme, content = content)
    }
}

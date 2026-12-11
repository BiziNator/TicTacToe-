package core.ui.theme

import android.os.Build
import android.provider.Settings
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
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import core.ui.LocalReduceMotion

private val LightColors = lightColorScheme(
    primary = Color(0xFF6750A4),
    onPrimary = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFBFE),
    onSurface = Color(0xFF1C1B1F),
    error = Color(0xFFB3261E),
    primaryContainer = Color(0xFFEADDFF),
    onSurfaceVariant = Color(0xFF49454F),
    surfaceVariant = Color(0xFFE7E0EC),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFD0BCFF),
    onPrimary = Color(0xFF381E72),
    surface = Color(0xFF1C1B1F),
    onSurface = Color(0xFFE6E1E5),
    error = Color(0xFFF2B8B5),
    primaryContainer = Color(0xFF4F37C9),
    onSurfaceVariant = Color(0xFFCAC4D0),
    surfaceVariant = Color(0xFF49454F),
)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current

    val baseScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= 31 ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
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

    val reduceMotion = remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }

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

    CompositionLocalProvider(
        LocalAppTokens provides tokens,
        LocalReduceMotion provides reduceMotion,
    ) {
        MaterialTheme(colorScheme = baseScheme, content = content)
    }
}

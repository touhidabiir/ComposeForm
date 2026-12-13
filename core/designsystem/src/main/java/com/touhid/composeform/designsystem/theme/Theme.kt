package com.touhid.composeform.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

// Every Material3 color role comes from AppColorsNew, so Material components that pick their own
// colors (text fields, menus, switches, snackbars) match the rest of the app. Surfaces stay plain
// white rather than picking up a brand tint.
private val LightColorScheme = lightColorScheme(
    primary = AppColorsNew.Brand,
    onPrimary = AppColorsNew.OnBrand,
    primaryContainer = AppColorsNew.BrandContainer,
    onPrimaryContainer = AppColorsNew.Brand,
    secondary = AppColorsNew.TextSecondary,
    onSecondary = AppColorsNew.OnBrand,
    tertiary = AppColorsNew.Info,
    onTertiary = AppColorsNew.OnBrand,
    background = AppColorsNew.Background,
    onBackground = AppColorsNew.TextPrimary,
    surface = AppColorsNew.Surface,
    onSurface = AppColorsNew.TextPrimary,
    surfaceVariant = AppColorsNew.Background,
    onSurfaceVariant = AppColorsNew.TextSecondary,
    surfaceTint = AppColorsNew.Surface,
    surfaceContainerLowest = AppColorsNew.Surface,
    surfaceContainerLow = AppColorsNew.Surface,
    surfaceContainer = AppColorsNew.Surface,
    surfaceContainerHigh = AppColorsNew.Surface,
    surfaceContainerHighest = AppColorsNew.Background,
    outline = AppColorsNew.TextHint,
    outlineVariant = AppColorsNew.Divider,
    error = AppColorsNew.Error,
    onError = AppColorsNew.OnBrand,
    errorContainer = AppColorsNew.ErrorContainer,
    onErrorContainer = AppColorsNew.Error,
    scrim = AppColorsNew.Scrim,
)

@Composable
fun ComposeFormTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun AppLocalizedTypography(fontFamily: FontFamily, content: @Composable () -> Unit) {
    val base = MaterialTheme.typography
    val localized = remember(fontFamily, base) {
        base.copy(
            displayLarge = base.displayLarge.copy(fontFamily = fontFamily),
            displayMedium = base.displayMedium.copy(fontFamily = fontFamily),
            displaySmall = base.displaySmall.copy(fontFamily = fontFamily),
            headlineLarge = base.headlineLarge.copy(fontFamily = fontFamily),
            headlineMedium = base.headlineMedium.copy(fontFamily = fontFamily),
            headlineSmall = base.headlineSmall.copy(fontFamily = fontFamily),
            titleLarge = base.titleLarge.copy(fontFamily = fontFamily),
            titleMedium = base.titleMedium.copy(fontFamily = fontFamily),
            titleSmall = base.titleSmall.copy(fontFamily = fontFamily),
            bodyLarge = base.bodyLarge.copy(fontFamily = fontFamily),
            bodyMedium = base.bodyMedium.copy(fontFamily = fontFamily),
            bodySmall = base.bodySmall.copy(fontFamily = fontFamily),
            labelLarge = base.labelLarge.copy(fontFamily = fontFamily),
            labelMedium = base.labelMedium.copy(fontFamily = fontFamily),
            labelSmall = base.labelSmall.copy(fontFamily = fontFamily),
        )
    }
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = localized,
        shapes = MaterialTheme.shapes,
        content = content,
    )
}

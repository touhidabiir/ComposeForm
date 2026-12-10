package com.touhid.composeform.designsystem.theme

import androidx.compose.ui.graphics.Color

/**
 * The app's colors, named by what they are for, never by what they look like ("TextMuted", not
 * "Grey600"). Screens pick from these instead of writing a color, so changing, say, the muted
 * text color is one edit here. The raw values are private: [AppPalette] is the only place a hex
 * value appears.
 */
object AppColorsNew {
    // Brand
    val Brand = AppPalette.Pink600
    val OnBrand = AppPalette.White
    val BrandContainer = AppPalette.Pink50

    // Text
    val TextPrimary = AppPalette.Grey900
    val TextSecondary = AppPalette.Grey700
    val TextMuted = AppPalette.Grey500
    val TextDisabled = AppPalette.Grey400
    val TextOnBrand = AppPalette.White
    val TextLink = AppPalette.Pink600

    // Backgrounds and surfaces
    val Background = AppPalette.Lavender50
    val Surface = AppPalette.White
    val SurfaceVariant = AppPalette.Grey100

    // Lines
    val Divider = AppPalette.Grey200
    val Border = AppPalette.Grey300
    val BorderFocused = AppPalette.Pink600

    // Status: a strong tone for text and icons, a light container for its background
    val Success = AppPalette.Green700
    val SuccessContainer = AppPalette.Green50
    val Warning = AppPalette.Orange700
    val WarningContainer = AppPalette.Orange50
    val Error = AppPalette.Red700
    val ErrorContainer = AppPalette.Red50
    val Info = AppPalette.Pink700
    val InfoContainer = AppPalette.Pink50
    val Neutral = AppPalette.Grey700
    val NeutralContainer = AppPalette.Grey100

    // Overlays
    val Scrim = AppPalette.Black.copy(alpha = 0.32f)
}

/** The raw color values. Only [AppColorsNew] uses these; screens never do. */
internal object AppPalette {
    val White = Color(0xFFFFFFFF)
    val Black = Color(0xFF000000)

    val Grey100 = Color(0xFFF2F2F2)
    val Grey200 = Color(0xFFE6E6E6)
    val Grey300 = Color(0xFFD6D6D6)
    val Grey400 = Color(0xFFBDBDBD)
    val Grey500 = Color(0xFF8C8C8C)
    val Grey700 = Color(0xFF616161)
    val Grey900 = Color(0xFF1C1B1F)

    val Lavender50 = Color(0xFFF8F8FF)

    val Pink50 = Color(0xFFFCE4F2)
    val Pink600 = Color(0xFFE2136E)
    val Pink700 = Color(0xFFC2185B)

    val Green50 = Color(0xFFE3F6E8)
    val Green700 = Color(0xFF1E8E3E)

    val Orange50 = Color(0xFFFFF2E0)
    val Orange700 = Color(0xFFB4690E)

    val Red50 = Color(0xFFFCE4E4)
    val Red700 = Color(0xFFD32F2F)
}

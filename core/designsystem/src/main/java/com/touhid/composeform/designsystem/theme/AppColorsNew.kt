package com.touhid.composeform.designsystem.theme

import androidx.compose.ui.graphics.Color

/**
 * The app's colors, named by what they are for, never by what they look like or which screen
 * uses them: a rejection banner uses [ErrorContainer], not a "RejectionBanner" color. Screens pick
 * from these instead of writing a color, so changing one is one edit here. A color in a design
 * that isn't here is mapped to the nearest one; a new entry is added only for a new purpose.
 *
 * Self-contained (it needs only Compose's [Color]), so this file can be copied as-is into another
 * app to share the same palette. Hex values appear only in [AppPalette].
 *
 * Text colors: [Success] and [Warning] are too light to read as text on white (under the 4.5:1
 * minimum), so use them for icons, dots and badges, and [SuccessText]/[WarningText] for words.
 * [TextHint] is for placeholders and hints only, for the same reason.
 */
object AppColorsNew {
    // Brand
    val Brand = AppPalette.Pink500
    val OnBrand = AppPalette.White
    val BrandContainer = AppPalette.Pink100
    val BrandContainerLight = AppPalette.Pink50

    // Backgrounds and surfaces
    val Background = AppPalette.Grey50
    val Surface = AppPalette.White

    // Text
    val TextPrimary = AppPalette.Indigo700
    val TextStrong = AppPalette.Navy900
    val TextSecondary = AppPalette.Indigo500
    val TextHint = AppPalette.Slate400

    // Lines and placeholders
    val Divider = AppPalette.Indigo50
    val Placeholder = AppPalette.BlueGrey200

    // Status: the strong tone for icons, dots and badges, a light container behind it, and a
    // darker text tone where the strong one isn't readable as text
    val Success = AppPalette.Green500
    val SuccessText = AppPalette.Green700
    val SuccessContainer = AppPalette.Green50
    val Warning = AppPalette.Orange500
    val WarningText = AppPalette.Orange800
    val WarningContainer = AppPalette.Orange50
    val Error = AppPalette.Red600
    val ErrorContainer = AppPalette.Red50
    val Info = AppPalette.Blue500
    val InfoContainer = AppPalette.Blue50

    // Overlays
    val Scrim = AppPalette.Black.copy(alpha = 0.32f)
}

/**
 * The raw color values, all solid (no see-through colors, which look different on each
 * background). Only [AppColorsNew] uses these; screens never do.
 */
internal object AppPalette {
    val White = Color(0xFFFFFFFF)
    val Black = Color(0xFF000000)

    val Grey50 = Color(0xFFF8F8F8)
    val Slate400 = Color(0xFF94A3B8)
    val BlueGrey200 = Color(0xFFCFD8DC)

    val Pink50 = Color(0xFFFFF8FB)
    val Pink100 = Color(0xFFFFEFF6)
    val Pink500 = Color(0xFFE3106E)

    val Indigo50 = Color(0xFFEFEEF4)
    val Indigo500 = Color(0xFF675C92)
    val Indigo700 = Color(0xFF362B73)
    val Navy900 = Color(0xFF000E3D)

    val Green50 = Color(0xFFEBF9EF)
    val Green500 = Color(0xFF00B136)
    val Green700 = Color(0xFF007E26)

    val Orange50 = Color(0xFFFFF7EB)
    val Orange500 = Color(0xFFFF9800)
    val Orange800 = Color(0xFF9A5B00)

    val Red50 = Color(0xFFFEEFEF)
    val Red600 = Color(0xFFE5102E)

    val Blue50 = Color(0xFFF5F9FF)
    val Blue500 = Color(0xFF0066FF)
}

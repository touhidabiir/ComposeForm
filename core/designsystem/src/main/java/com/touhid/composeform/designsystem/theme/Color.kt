package com.touhid.composeform.designsystem.theme

import androidx.compose.ui.graphics.Color

// The old color names, kept only so current screens compile until they move to AppColorsNew.
// Each one now points at its AppColorsNew replacement. Use AppColorsNew in new code.

val BrandPrimary: Color = AppColorsNew.Brand

val StatusSuccess: Color = AppColorsNew.Success
val StatusSuccessContainer: Color = AppColorsNew.SuccessContainer
val StatusWarning: Color = AppColorsNew.Warning
val StatusWarningContainer: Color = AppColorsNew.WarningContainer
val StatusError: Color = AppColorsNew.Error
val StatusErrorContainer: Color = AppColorsNew.ErrorContainer
val StatusInfo: Color = AppColorsNew.Info
val StatusInfoContainer: Color = AppColorsNew.InfoContainer
val StatusNeutral: Color = AppColorsNew.TextSecondary
val StatusNeutralContainer: Color = AppColorsNew.Divider

// Dark scheme seeds: the app is light-only (ComposeFormAppTheme); these only feed the Dark previews.
internal val Purple80 = Color(0xFFD0BCFF)
internal val PurpleGrey80 = Color(0xFFCCC2DC)
internal val Pink80 = Color(0xFFEFB8C8)

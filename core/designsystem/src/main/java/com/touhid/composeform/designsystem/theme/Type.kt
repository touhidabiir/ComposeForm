package com.touhid.composeform.designsystem.theme

import androidx.compose.material3.Typography

// Material3's typography slots, filled from AppTextStyle, so the text Material components draw
// on their own (text field input, menu items, snackbars, dialogs) uses the same eight styles as
// everything else.
val Typography = Typography(
    displayLarge = AppTextStyle.HeadingLarge.toTextStyle(),
    displayMedium = AppTextStyle.HeadingLarge.toTextStyle(),
    displaySmall = AppTextStyle.HeadingLarge.toTextStyle(),
    headlineLarge = AppTextStyle.HeadingLarge.toTextStyle(),
    headlineMedium = AppTextStyle.Heading.toTextStyle(),
    headlineSmall = AppTextStyle.Heading.toTextStyle(),
    titleLarge = AppTextStyle.Heading.toTextStyle(),
    titleMedium = AppTextStyle.Title.toTextStyle(),
    titleSmall = AppTextStyle.BodyBold.toTextStyle(),
    bodyLarge = AppTextStyle.Body.toTextStyle(),
    bodyMedium = AppTextStyle.Body.toTextStyle(),
    bodySmall = AppTextStyle.Caption.toTextStyle(),
    labelLarge = AppTextStyle.BodyBold.toTextStyle(),
    labelMedium = AppTextStyle.CaptionBold.toTextStyle(),
    labelSmall = AppTextStyle.Caption.toTextStyle(),
)

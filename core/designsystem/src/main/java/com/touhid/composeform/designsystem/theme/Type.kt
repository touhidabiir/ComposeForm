package com.touhid.composeform.designsystem.theme

import androidx.compose.material3.Typography

// Material3's typography slots, filled from AppTextStyleNew, so the text Material components draw
// on their own (text field input, menu items, snackbars, dialogs) uses the same eight styles as
// everything else.
val Typography = Typography(
    displayLarge = AppTextStyleNew.HeadingLarge.toTextStyle(),
    displayMedium = AppTextStyleNew.HeadingLarge.toTextStyle(),
    displaySmall = AppTextStyleNew.HeadingLarge.toTextStyle(),
    headlineLarge = AppTextStyleNew.HeadingLarge.toTextStyle(),
    headlineMedium = AppTextStyleNew.Heading.toTextStyle(),
    headlineSmall = AppTextStyleNew.Heading.toTextStyle(),
    titleLarge = AppTextStyleNew.Heading.toTextStyle(),
    titleMedium = AppTextStyleNew.Title.toTextStyle(),
    titleSmall = AppTextStyleNew.BodyBold.toTextStyle(),
    bodyLarge = AppTextStyleNew.Body.toTextStyle(),
    bodyMedium = AppTextStyleNew.Body.toTextStyle(),
    bodySmall = AppTextStyleNew.Caption.toTextStyle(),
    labelLarge = AppTextStyleNew.BodyBold.toTextStyle(),
    labelMedium = AppTextStyleNew.CaptionBold.toTextStyle(),
    labelSmall = AppTextStyleNew.Caption.toTextStyle(),
)

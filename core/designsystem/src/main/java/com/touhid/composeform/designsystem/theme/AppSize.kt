package com.touhid.composeform.designsystem.theme

import androidx.compose.ui.unit.dp

/** Icon sizes. Every icon in the app is one of these. */
object AppIconSize {
    val S = 16.dp
    val M = 24.dp
    val L = 32.dp
    val XL = 40.dp

    /** Illustration-sized icons: empty states, the logo mark. */
    val XXL = 56.dp
}

/** Line widths for borders, dividers and outlines. */
object AppBorderWidth {
    val Thin = 1.dp
    val Thick = 2.dp
}

/** Fixed sizes of common elements, so the same kind of thing is the same size on every screen. */
object AppSize {
    /** The smallest tappable area Android's accessibility guidelines allow. */
    val MinTouchTarget = 48.dp
    val ButtonHeight = 48.dp
    val TextFieldHeight = 56.dp
    val AvatarS = 32.dp
    val AvatarM = 40.dp
    val AvatarL = 64.dp

    /** The dot in a status badge. */
    val StatusDot = 6.dp

    /** A radio or check circle drawn by the design system itself. */
    val SelectionIndicator = 20.dp
}

/** Shadow depths. Cards sit [Low]; bars pinned to a screen edge sit [Medium]. */
object AppElevation {
    val None = 0.dp
    val Low = 2.dp
    val Medium = 3.dp
}

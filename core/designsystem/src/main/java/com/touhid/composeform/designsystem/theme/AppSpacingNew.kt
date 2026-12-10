package com.touhid.composeform.designsystem.theme

import androidx.compose.ui.unit.dp

/**
 * The one spacing scale of the app: every padding, margin and gap between elements is one of
 * these steps. A value in a design that isn't on the scale (say 14dp) is rounded to the nearest
 * step (12 or 16) rather than added, which is what keeps every screen on the same rhythm.
 *
 * Padding and spacing deliberately share this scale instead of having a scale each.
 */
object AppSpacingNew {
    val None = 0.dp
    val XXS = 2.dp
    val XS = 4.dp
    val S = 8.dp
    val M = 12.dp
    val L = 16.dp
    val XL = 24.dp
    val XXL = 32.dp
    val XXXL = 48.dp
}

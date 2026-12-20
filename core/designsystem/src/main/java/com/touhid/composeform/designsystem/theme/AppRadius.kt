package com.touhid.composeform.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** Corner radii. Every rounded corner in the app is one of these. */
object AppRadius {
    val None = 0.dp
    val S = 4.dp
    val M = 8.dp
    val L = 12.dp
    val XL = 16.dp
}

/** Ready-made shapes for [AppRadius], for `clip`, `border` and `background`. */
object AppShape {
    val None: Shape = RoundedCornerShape(AppRadius.None)
    val S: Shape = RoundedCornerShape(AppRadius.S)
    val M: Shape = RoundedCornerShape(AppRadius.M)
    val L: Shape = RoundedCornerShape(AppRadius.L)
    val XL: Shape = RoundedCornerShape(AppRadius.XL)

    /** Fully rounded ends: chips, pills, search bars. */
    val Pill: Shape = RoundedCornerShape(percent = 50)
}

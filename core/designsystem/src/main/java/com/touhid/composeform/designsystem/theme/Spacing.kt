package com.touhid.composeform.designsystem.theme

import androidx.compose.ui.unit.Dp

/**
 * The old spacing names, kept only so current screens compile until they move to
 * [AppSpacingNew]. Each one is the [AppSpacingNew] step with the same value, so nothing moves.
 * Use [AppSpacingNew] in new code.
 */
object AppSpacing {
    val ExtraSmall: Dp = AppSpacingNew.XS
    val Small: Dp = AppSpacingNew.S
    val Medium: Dp = AppSpacingNew.L
    val Large: Dp = AppSpacingNew.XL
    val ExtraLarge: Dp = AppSpacingNew.XXL
}

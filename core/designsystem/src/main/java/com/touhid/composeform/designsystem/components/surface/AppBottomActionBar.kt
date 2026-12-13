package com.touhid.composeform.designsystem.components.surface

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.touhid.composeform.designsystem.theme.AppColorsNew
import com.touhid.composeform.designsystem.theme.AppElevation
import com.touhid.composeform.designsystem.theme.AppRadius
import com.touhid.composeform.designsystem.theme.AppSpacingNew

// A flat, elevated bar meant for a screen's pinned bottom actions (e.g. Approve/Reject) -
// distinct from AppCard, which is a rounded content container rather than a screen-edge bar.
// color/tonalElevation are set explicitly rather than left at Surface's defaults - a nonzero
// tonalElevation blends the primary color's tint into the surface, which would otherwise leave
// this pink-tinted instead of matching the screen's actual white bar. [cornerRadius] defaults to
// 0 (a flat screen-edge bar) - callers that want rounded top corners (e.g. a bottom-sheet-style
// bar) pass one explicitly, e.g. AppRadius.XL, rather than this component always rounding.
// The Row applies navigationBars insets before its own AppSpacingNew.L padding, not the Surface -
// since the app draws edge-to-edge (enableEdgeToEdge in MainActivity), the system nav bar/gesture
// pill would otherwise sit on top of the button row instead of below it. Applying the inset to the
// Row (which the Surface wraps and sizes to) grows the bar's own background to fill the space
// behind the nav bar too, so the bar's color still reaches the screen edge instead of leaving a
// gap.
@Composable
fun AppBottomActionBar(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = AppRadius.None,
    content: @Composable RowScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        color = AppColorsNew.Surface,
        shape = RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius),
        tonalElevation = AppElevation.None,
        shadowElevation = AppElevation.Medium,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(AppSpacingNew.L),
            horizontalArrangement = Arrangement.spacedBy(AppSpacingNew.L),
            content = content,
        )
    }
}

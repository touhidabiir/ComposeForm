package com.touhid.composeform.designsystem.components.surface

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.touhid.composeform.designsystem.components.text.AppText
import com.touhid.composeform.designsystem.theme.AppColors
import com.touhid.composeform.designsystem.theme.AppShape
import com.touhid.composeform.designsystem.theme.AppSpacing
import com.touhid.composeform.designsystem.theme.AppTextStyle

// A selectable pill - filled/accented when selected, neutral otherwise - for filter tabs and
// similar choice selections. Distinct from AppStatusBadge: that one always shows a status dot
// and communicates state (approved/pending/etc.), this one has no dot and communicates
// selection (this is the currently active choice among several). Text/icon color stays the same
// brand pink whether selected or not - only the pill's fill changes, and unselected is white
// (not transparent) so it reads as a pill of its own rather than blending into the page.
@Composable
fun AppChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = if (selected) AppColors.BrandContainer else AppColors.Surface
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = AppShape.Pill,
        color = containerColor,
        contentColor = AppColors.Brand,
    ) {
        Box(modifier = Modifier.padding(horizontal = AppSpacing.L, vertical = AppSpacing.S)) {
            AppText(text = text, style = AppTextStyle.BodyBold, color = AppColors.Brand)
        }
    }
}

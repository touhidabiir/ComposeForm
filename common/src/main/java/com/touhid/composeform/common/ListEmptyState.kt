package com.touhid.composeform.common

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.touhid.composeform.designsystem.components.icon.AppIcon
import com.touhid.composeform.designsystem.components.text.AppText
import com.touhid.composeform.designsystem.theme.AppColors
import com.touhid.composeform.designsystem.theme.AppIconSize
import com.touhid.composeform.designsystem.theme.AppSpacing
import com.touhid.composeform.designsystem.theme.AppTextStyle
import com.touhid.composeform.designsystem.theme.ComposeFormTheme

// Shared by Lead Dashboard and Acquisition Approval List's empty states (status-filtered,
// searched, or otherwise) - a single icon with a message below; only the message differs per
// caller/context. icon is a composable slot (not a fixed ImageVector param) so any eventual
// custom asset - vector, SVG-derived drawable, PNG via painterResource, whatever - can be dropped
// in directly, already carrying its own circle backdrop baked in rather than one drawn here.

@Composable
fun ListEmptyState(
    message: String,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit = {
        AppIcon(icon = Icons.Filled.FindInPage, contentDescription = null, modifier = Modifier.size(AppIconSize.XXL), tint = AppColors.TextSecondary)
    },
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(AppSpacing.L),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        icon()
        Spacer(modifier = Modifier.height(AppSpacing.L))
        AppText(
            text = message,
            style = AppTextStyle.Body,
            color = AppColors.TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

// :app's ComposeFormAppTheme forces light-only at runtime, but :common can't depend on :app (that
// dependency would run backwards - :app assembles modules like this one, not the other way
// around), so this preview uses :designsystem's own ComposeFormTheme directly instead, with both
// Light/Dark variants like every other :designsystem-adjacent preview.
@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun ListEmptyStatePreview() {
    ComposeFormTheme {
        ListEmptyState(message = "কোনো লিড পাওয়া যায়নি")
    }
}

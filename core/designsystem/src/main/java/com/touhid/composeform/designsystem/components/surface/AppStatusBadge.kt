package com.touhid.composeform.designsystem.components.surface

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.touhid.composeform.designsystem.components.text.AppTextNew
import com.touhid.composeform.designsystem.theme.AppColorsNew
import com.touhid.composeform.designsystem.theme.AppShape
import com.touhid.composeform.designsystem.theme.AppSize
import com.touhid.composeform.designsystem.theme.AppSpacingNew
import com.touhid.composeform.designsystem.theme.AppTextStyleNew

enum class AppStatusTone { Success, Warning, Error, Info, Neutral }

@Composable
fun AppStatusBadge(
    text: String,
    tone: AppStatusTone,
    modifier: Modifier = Modifier,
) {
    val (dotColor, containerColor, contentColor) = when (tone) {
        AppStatusTone.Success -> Triple(AppColorsNew.Success, AppColorsNew.SuccessContainer, AppColorsNew.SuccessText)
        AppStatusTone.Warning -> Triple(AppColorsNew.Warning, AppColorsNew.WarningContainer, AppColorsNew.WarningText)
        AppStatusTone.Error -> Triple(AppColorsNew.Error, AppColorsNew.ErrorContainer, AppColorsNew.Error)
        AppStatusTone.Info -> Triple(AppColorsNew.Info, AppColorsNew.InfoContainer, AppColorsNew.Info)
        AppStatusTone.Neutral -> Triple(AppColorsNew.TextSecondary, AppColorsNew.Divider, AppColorsNew.TextSecondary)
    }
    Surface(
        modifier = modifier,
        shape = AppShape.Pill,
        color = containerColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = AppSpacingNew.S, vertical = AppSpacingNew.XS),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacingNew.XS),
        ) {
            Box(modifier = Modifier.size(AppSize.StatusDot).background(color = dotColor, shape = AppShape.Pill))
            AppTextNew(text = text, style = AppTextStyleNew.CaptionBold, color = contentColor)
        }
    }
}

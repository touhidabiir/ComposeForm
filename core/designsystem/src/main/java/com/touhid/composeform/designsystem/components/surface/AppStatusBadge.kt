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
import com.touhid.composeform.designsystem.components.text.AppText
import com.touhid.composeform.designsystem.theme.AppColors
import com.touhid.composeform.designsystem.theme.AppShape
import com.touhid.composeform.designsystem.theme.AppSize
import com.touhid.composeform.designsystem.theme.AppSpacing
import com.touhid.composeform.designsystem.theme.AppTextStyle

enum class AppStatusTone { Success, Warning, Error, Info, Neutral }

@Composable
fun AppStatusBadge(
    text: String,
    tone: AppStatusTone,
    modifier: Modifier = Modifier,
) {
    val (dotColor, containerColor, contentColor) = when (tone) {
        AppStatusTone.Success -> Triple(AppColors.Success, AppColors.SuccessContainer, AppColors.SuccessText)
        AppStatusTone.Warning -> Triple(AppColors.Warning, AppColors.WarningContainer, AppColors.WarningText)
        AppStatusTone.Error -> Triple(AppColors.Error, AppColors.ErrorContainer, AppColors.Error)
        AppStatusTone.Info -> Triple(AppColors.Info, AppColors.InfoContainer, AppColors.Info)
        AppStatusTone.Neutral -> Triple(AppColors.TextSecondary, AppColors.Divider, AppColors.TextSecondary)
    }
    Surface(
        modifier = modifier,
        shape = AppShape.Pill,
        color = containerColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = AppSpacing.S, vertical = AppSpacing.XS),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.XS),
        ) {
            Box(modifier = Modifier.size(AppSize.StatusDot).background(color = dotColor, shape = AppShape.Pill))
            AppText(text = text, style = AppTextStyle.CaptionBold, color = contentColor)
        }
    }
}

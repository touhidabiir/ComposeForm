package com.touhid.composeform.designsystem.components.input

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.touhid.composeform.designsystem.components.text.AppText
import com.touhid.composeform.designsystem.theme.AppColors
import com.touhid.composeform.designsystem.theme.AppSpacing
import com.touhid.composeform.designsystem.theme.AppTextStyle

@Composable
fun AppSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true,
    labelStyle: AppTextStyle = AppTextStyle.Body,
    labelColor: Color = Color.Unspecified,
) {
    if (label == null) {
        Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = modifier, enabled = enabled, colors = appSwitchColors())
        return
    }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.S),
    ) {
        AppText(text = label, style = labelStyle, color = labelColor)
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled, colors = appSwitchColors())
    }
}

@Composable
private fun appSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = AppColors.OnBrand,
    checkedTrackColor = AppColors.Brand,
    uncheckedThumbColor = AppColors.TextHint,
    uncheckedTrackColor = AppColors.Surface,
    uncheckedBorderColor = AppColors.TextHint,
)

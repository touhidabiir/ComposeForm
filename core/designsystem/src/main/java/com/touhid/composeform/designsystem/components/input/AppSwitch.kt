package com.touhid.composeform.designsystem.components.input

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.touhid.composeform.designsystem.components.text.AppTextFontStyle
import com.touhid.composeform.designsystem.components.text.StyledText
import com.touhid.composeform.designsystem.theme.AppColorsNew
import com.touhid.composeform.designsystem.theme.AppSpacingNew
import com.touhid.composeform.designsystem.theme.AppTextStyleNew

@Composable
fun AppSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true,
    labelFontStyle: AppTextFontStyle = AppTextFontStyle(),
) {
    if (label == null) {
        Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = modifier, enabled = enabled, colors = appSwitchColors())
        return
    }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacingNew.S),
    ) {
        StyledText(text = label, style = AppTextStyleNew.Body, fontStyle = labelFontStyle)
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled, colors = appSwitchColors())
    }
}

@Composable
private fun appSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = AppColorsNew.OnBrand,
    checkedTrackColor = AppColorsNew.Brand,
    uncheckedThumbColor = AppColorsNew.TextHint,
    uncheckedTrackColor = AppColorsNew.Surface,
    uncheckedBorderColor = AppColorsNew.TextHint,
)

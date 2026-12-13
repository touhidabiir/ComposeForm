package com.touhid.composeform.designsystem.components.input

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.touhid.composeform.designsystem.components.text.AppTextFontStyle
import com.touhid.composeform.designsystem.components.text.StyledText
import com.touhid.composeform.designsystem.theme.AppColorsNew
import com.touhid.composeform.designsystem.theme.AppSpacingNew
import com.touhid.composeform.designsystem.theme.AppTextStyleNew

@Composable
fun AppRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    labelFontStyle: AppTextFontStyle = AppTextFontStyle(),
) {
    Row(
        modifier = modifier.selectable(
            selected = selected,
            enabled = enabled,
            onClick = onClick,
        ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacingNew.S),
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            enabled = enabled,
            colors = RadioButtonDefaults.colors(selectedColor = AppColorsNew.Brand, unselectedColor = AppColorsNew.TextHint),
        )
        StyledText(text = label, style = AppTextStyleNew.Body, fontStyle = labelFontStyle)
    }
}

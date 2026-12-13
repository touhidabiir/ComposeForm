package com.touhid.composeform.designsystem.components.input

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import com.touhid.composeform.designsystem.components.text.AppTextFontStyle
import com.touhid.composeform.designsystem.components.text.StyledText
import com.touhid.composeform.designsystem.theme.AppBorderWidth
import com.touhid.composeform.designsystem.theme.AppColorsNew
import com.touhid.composeform.designsystem.theme.AppShape
import com.touhid.composeform.designsystem.theme.AppSize
import com.touhid.composeform.designsystem.theme.AppTextStyleNew

private val ChipShape = AppShape.Pill
private val SelectionCircleSize = AppSize.SelectionIndicator

@Composable
fun AppRadioToggleChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    labelFontStyle: AppTextFontStyle = AppTextFontStyle(),
) {
    Surface(
        modifier = modifier.selectable(
            selected = selected,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = onClick,
        ),
        shape = ChipShape,
        color = Color.Transparent,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            StyledText(text = label, style = AppTextStyleNew.Body, fontStyle = labelFontStyle)
            SelectionCircle(selected = selected)
        }
    }
}

@Composable
private fun SelectionCircle(selected: Boolean) {
    val circleModifier = Modifier.size(SelectionCircleSize)
    if (selected) {
        Box(circleModifier.background(color = AppColorsNew.Brand, shape = AppShape.Pill))
    } else {
        Box(
            circleModifier.border(
                width = AppBorderWidth.Thin,
                color = AppColorsNew.TextHint,
                shape = AppShape.Pill,
            ),
        )
    }
}

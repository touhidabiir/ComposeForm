package com.touhid.composeform.designsystem.components.input

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import com.touhid.composeform.designsystem.components.text.AppTextFontStyle
import com.touhid.composeform.designsystem.components.text.StyledText
import com.touhid.composeform.designsystem.theme.AppColorsNew
import com.touhid.composeform.designsystem.theme.AppSize
import com.touhid.composeform.designsystem.theme.AppSpacingNew
import com.touhid.composeform.designsystem.theme.AppTextStyleNew

@Composable
fun AppRadioCheckCircle(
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
            role = Role.RadioButton,
            onClick = onClick,
        ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacingNew.S),
    ) {
        CheckCircleIndicator(selected = selected)
        StyledText(text = label, style = AppTextStyleNew.Body, fontStyle = labelFontStyle)
    }
}

@Composable
private fun CheckCircleIndicator(selected: Boolean) {
    val primary = AppColorsNew.Brand
    val onPrimary = AppColorsNew.OnBrand
    val outline = AppColorsNew.TextHint
    Canvas(modifier = Modifier.size(AppSize.SelectionIndicator)) {
        if (selected) {
            drawCircle(color = primary)
            val checkPath = Path().apply {
                moveTo(size.width * 0.28f, size.height * 0.52f)
                lineTo(size.width * 0.44f, size.height * 0.68f)
                lineTo(size.width * 0.74f, size.height * 0.34f)
            }
            drawPath(
                path = checkPath,
                color = onPrimary,
                style = Stroke(width = size.width * 0.12f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        } else {
            drawCircle(
                color = outline,
                style = Stroke(width = size.width * 0.08f),
                radius = (size.minDimension / 2f) - (size.width * 0.04f),
                center = Offset(size.width / 2f, size.height / 2f),
            )
        }
    }
}

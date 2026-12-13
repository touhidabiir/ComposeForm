package com.touhid.composeform.designsystem.components.surface

import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.touhid.composeform.designsystem.theme.AppBorderWidth
import com.touhid.composeform.designsystem.theme.AppColorsNew

@Composable
fun AppHorizontalDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = AppBorderWidth.Thin,
    color: Color = AppColorsNew.Divider,
) {
    HorizontalDivider(modifier = modifier, thickness = thickness, color = color)
}

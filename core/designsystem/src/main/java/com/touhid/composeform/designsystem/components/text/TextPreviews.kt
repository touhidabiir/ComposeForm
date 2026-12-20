package com.touhid.composeform.designsystem.components.text

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.touhid.composeform.designsystem.theme.AppColors
import com.touhid.composeform.designsystem.theme.AppIconSize
import com.touhid.composeform.designsystem.theme.AppSpacing
import com.touhid.composeform.designsystem.theme.AppTextStyle
import com.touhid.composeform.designsystem.theme.ComposeFormTheme
import com.touhid.composeform.designsystem.theme.toSpanStyle

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TextPreview() {
    // dynamicColor = false: pins these to the app's own Light/DarkColorScheme so the preview
    // renders deterministically - dynamic color samples the device wallpaper, which the preview
    // renderer has no real one for, and resolves inconsistently there.
    ComposeFormTheme(dynamicColor = false) {
        Surface {
            Column(
                modifier = Modifier.padding(AppSpacing.L),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.S),
            ) {
                AppTextStyle.entries.forEach { style -> AppText(style.name, style = style) }
                AppText(
                    text = buildAnnotatedString {
                        withStyle(AppTextStyle.BodyBold.toSpanStyle(AppColors.Brand)) { append("Note:") }
                        append(" only the prefix is colored, and a long line still wraps as one paragraph.")
                    },
                    color = AppColors.TextSecondary,
                )
                AppIconLabelValue(
                    value = "01208-567890",
                    icon = { Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(AppIconSize.S)) },
                )
                AppIconLabelValue(label = "Detailed address", value = "2 No Road, Block-B, Bakalia")
                AppIconLabelValue(
                    label = "Custom label color",
                    value = "2 No Road, Block-B, Bakalia",
                    labelColor = AppColors.Error,
                )
                AppIconLabelValue(
                    value = "Icon at the end",
                    icon = { Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(AppIconSize.S)) },
                    iconPosition = AppIconPosition.End,
                )
                AppIconLabelValue(
                    label = "Icon on top",
                    value = "Stacked above the label/value",
                    icon = { Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(AppIconSize.S)) },
                    iconPosition = AppIconPosition.Top,
                )
            }
        }
    }
}

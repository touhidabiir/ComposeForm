package com.touhid.composeform.designsystem.components.button

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import com.touhid.composeform.designsystem.components.text.AppTextFontStyle
import com.touhid.composeform.designsystem.components.text.StyledText
import com.touhid.composeform.designsystem.theme.AppBorderWidth
import com.touhid.composeform.designsystem.theme.AppColorsNew
import com.touhid.composeform.designsystem.theme.AppIconSize
import com.touhid.composeform.designsystem.theme.AppShape
import com.touhid.composeform.designsystem.theme.AppSpacingNew
import com.touhid.composeform.designsystem.theme.AppTextStyleNew

// Lets callers ask for a semantically-colored action (e.g. Approve/Reject) without leaking raw
// Material3 ButtonColors through the public signature.
enum class AppButtonStyle { Primary, Success, Danger }

// A disabled button's container is its own enabled container color at this alpha, not a fixed
// color - so a disabled Danger button still reads as a faint red, a disabled Success button a
// faint green, etc. Shared by AppButton, AppOutlinedButton and AppStepperButton below.
private const val DisabledContainerAlpha = 0.12f

// A disabled button's text, icon and border: its own color at this alpha.
private const val DisabledContentAlpha = 0.38f

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    buttonType: AppButtonStyle = AppButtonStyle.Primary,
    // Escape hatch for a one-off brand color that doesn't warrant its own AppButtonStyle case -
    // no-op (falls back to buttonType) when left unspecified, same convention as AppTextFontStyle.
    containerColor: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    leadingIcon: (@Composable () -> Unit)? = null,
    textFontStyle: AppTextFontStyle = AppTextFontStyle(),
) {
    val styleColors = when (buttonType) {
        AppButtonStyle.Primary -> ButtonDefaults.buttonColors(containerColor = AppColorsNew.Brand, contentColor = AppColorsNew.OnBrand)
        AppButtonStyle.Success -> ButtonDefaults.buttonColors(containerColor = AppColorsNew.Success, contentColor = AppColorsNew.OnBrand)
        AppButtonStyle.Danger -> ButtonDefaults.buttonColors(containerColor = AppColorsNew.Error, contentColor = AppColorsNew.OnBrand)
    }
    val resolvedContainerColor = containerColor.takeOrElse { styleColors.containerColor }
    // Defaults content to white when only a custom containerColor is given - a colored fill
    // almost always wants light text, and the caller can still pass contentColor to override that.
    val colors = ButtonDefaults.buttonColors(
        containerColor = resolvedContainerColor,
        contentColor = contentColor.takeOrElse { if (containerColor.isSpecified) AppColorsNew.OnBrand else styleColors.contentColor },
        disabledContainerColor = resolvedContainerColor.copy(alpha = DisabledContainerAlpha),
    )
    Button(onClick = onClick, modifier = modifier, enabled = enabled, colors = colors, shape = AppShape.Pill) {
        leadingIcon?.let {
            it()
            Spacer(modifier = Modifier.width(AppSpacingNew.S))
        }
        StyledText(text = text, style = AppTextStyleNew.BodyBold, fontStyle = textFontStyle)
    }
}

@Composable
fun AppOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    buttonType: AppButtonStyle = AppButtonStyle.Primary,
    // Same escape hatch as AppButton's containerColor/contentColor - no fill here, so one color
    // covers both the text and the border.
    contentColor: Color = Color.Unspecified,
    leadingIcon: (@Composable () -> Unit)? = null,
    textFontStyle: AppTextFontStyle = AppTextFontStyle(),
) {
    val styleColor = when (buttonType) {
        AppButtonStyle.Primary -> AppColorsNew.Brand
        AppButtonStyle.Success -> AppColorsNew.SuccessText
        AppButtonStyle.Danger -> AppColorsNew.Error
    }
    val resolvedColor = contentColor.takeOrElse { styleColor }
    val borderColor = if (enabled) resolvedColor else resolvedColor.copy(alpha = DisabledContentAlpha)
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = resolvedColor,
            // AppOutlinedButton has no fill when enabled - its "container color" for this formula
            // is its own brand color, same as its border/text, not literally its (transparent)
            // enabled container.
            disabledContainerColor = resolvedColor.copy(alpha = DisabledContainerAlpha),
        ),
        border = BorderStroke(width = AppBorderWidth.Thin, color = borderColor),
        shape = AppShape.Pill,
    ) {
        leadingIcon?.let {
            it()
            Spacer(modifier = Modifier.width(AppSpacingNew.S))
        }
        StyledText(text = text, style = AppTextStyleNew.BodyBold, fontStyle = textFontStyle)
    }
}

@Composable
fun AppStepperButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    progressText: String? = null,
    textFontStyle: AppTextFontStyle = AppTextFontStyle(),
) {
    val containerColor = AppColorsNew.Brand
    val contentColor = AppColorsNew.OnBrand
    val disabledColor = AppColorsNew.TextPrimary
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = AppShape.Pill,
        color = if (enabled) containerColor else containerColor.copy(alpha = DisabledContainerAlpha),
        contentColor = if (enabled) contentColor else disabledColor.copy(alpha = DisabledContentAlpha),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            // Centered against the button's full width via Box + align, not a weight(1f) Row
            // sharing space with the progress box - a weight(1f) row only centers within
            // whatever's left over, drifting the label right whenever progressText is shown.
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = AppSpacingNew.L, vertical = AppSpacingNew.S),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StyledText(text = label, style = AppTextStyleNew.BodyBold, fontStyle = textFontStyle)
                Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, modifier = Modifier.size(AppIconSize.M))
            }
            if (progressText != null) {
                Row(
                    modifier = Modifier.align(Alignment.CenterStart).fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.padding(horizontal = AppSpacingNew.L, vertical = AppSpacingNew.S)) {
                        StyledText(text = progressText, style = AppTextStyleNew.BodyBold)
                    }
                    VerticalDivider(modifier = Modifier.fillMaxHeight().padding(vertical = AppSpacingNew.S))
                }
            }
        }
    }
}

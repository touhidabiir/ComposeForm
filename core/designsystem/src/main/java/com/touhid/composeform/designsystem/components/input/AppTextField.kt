package com.touhid.composeform.designsystem.components.input

import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.touhid.composeform.designsystem.components.icon.AppIconButton
import com.touhid.composeform.designsystem.components.text.AppTextFontStyle
import com.touhid.composeform.designsystem.theme.AppColorsNew
import com.touhid.composeform.designsystem.theme.AppShape

enum class AppTextFieldType { Text, Number, Phone, Email, Password }

// flatWhenUnfocused's muted look: the page background as fill, a divider-colored border.
private val FlatUnfocusedContainerColor = AppColorsNew.Background
private val FlatUnfocusedBorderColor = AppColorsNew.Divider

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    isError: Boolean = false,
    supportingText: String? = null,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    type: AppTextFieldType = AppTextFieldType.Text,
    onTrailingActionClick: (() -> Unit)? = null,
    trailingIcon: @Composable (onClick: () -> Unit) -> Unit = { onClick ->
        AppIconButton(icon = Icons.Filled.Search, contentDescription = "Open picker", onClick = onClick, enabled = enabled)
    },
    // Muted/filled look (light fill + subtle border, TextSecondary text) while unfocused,
    // reverting to the normal outlined look on focus - false keeps every existing caller (e.g.
    // :formbuilder's inputBox fields) exactly as before.
    flatWhenUnfocused: Boolean = false,
    // Only takes effect when singleLine is false - matches OutlinedTextField's own implicit
    // default, so leaving this unset changes nothing.
    maxLines: Int = Int.MAX_VALUE,
    // null (default) means unlimited, same as today. When set, input beyond the limit is silently
    // truncated rather than shown as an error or counted.
    maxLength: Int? = null,
    // Applies only to color, for label/placeholder/supportingText - fontSize/fontWeight are
    // deliberately not threaded through, since Material3's OutlinedTextField manages the label's
    // own TextStyle internally to drive its floating/shrink animation, and forcing an explicit
    // style there risks breaking it. Color has no such interaction, so it's safe to change.
    textFontStyle: AppTextFontStyle = AppTextFontStyle(),
) {
    val fontStyleTextColor = if (textFontStyle.color.isSpecified) textFontStyle.color else Color.Unspecified
    val keyboardType = when (type) {
        AppTextFieldType.Text -> KeyboardType.Text
        AppTextFieldType.Number -> KeyboardType.Number
        AppTextFieldType.Phone -> KeyboardType.Phone
        AppTextFieldType.Email -> KeyboardType.Email
        AppTextFieldType.Password -> KeyboardType.Password
    }
    val visualTransformation = if (type == AppTextFieldType.Password) {
        PasswordVisualTransformation()
    } else {
        VisualTransformation.None
    }

    val wholeFieldTriggersAction = readOnly && enabled && onTrailingActionClick != null

    OutlinedTextField(
        value = value,
        onValueChange = { newValue ->
            onValueChange(if (maxLength != null) newValue.take(maxLength) else newValue)
        },
        modifier = if (wholeFieldTriggersAction) {
            modifier.clickable(onClick = onTrailingActionClick!!)
        } else {
            modifier
        },
        enabled = if (wholeFieldTriggersAction) false else enabled,
        readOnly = readOnly,
        label = label?.let { { Text(it, color = fontStyleTextColor) } },
        placeholder = placeholder?.let { { Text(it, color = fontStyleTextColor) } },
        isError = isError,
        supportingText = supportingText?.let { { Text(it, color = fontStyleTextColor) } },
        singleLine = singleLine,
        maxLines = if (singleLine) 1 else maxLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = visualTransformation,
        trailingIcon = onTrailingActionClick?.let { onClick ->
            { trailingIcon(onClick) }
        },
        shape = AppShape.M,
        colors = when {
            wholeFieldTriggersAction -> {
                // Material3 resolves disabled colors before error colors, so forcing enabled=false
                // above would otherwise silently hide error styling on a required, read-only field.
                val textColor = if (isError) AppColorsNew.Error else AppColorsNew.TextPrimary
                val accentColor = if (isError) AppColorsNew.Error else AppColorsNew.TextSecondary
                val borderColor = if (isError) AppColorsNew.Error else AppColorsNew.TextHint
                OutlinedTextFieldDefaults.colors(
                    disabledTextColor = textColor,
                    disabledContainerColor = Color.Transparent,
                    disabledBorderColor = borderColor,
                    disabledLabelColor = accentColor,
                    disabledTrailingIconColor = accentColor,
                    disabledPlaceholderColor = AppColorsNew.TextHint,
                    disabledSupportingTextColor = accentColor,
                )
            }
            flatWhenUnfocused -> OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = FlatUnfocusedContainerColor,
                unfocusedBorderColor = FlatUnfocusedBorderColor,
                unfocusedTextColor = AppColorsNew.TextSecondary,
                unfocusedPlaceholderColor = AppColorsNew.TextSecondary,
                unfocusedLabelColor = AppColorsNew.TextSecondary,
                unfocusedTrailingIconColor = AppColorsNew.TextSecondary,
                unfocusedSupportingTextColor = AppColorsNew.TextSecondary,
                focusedBorderColor = AppColorsNew.Brand,
                focusedLabelColor = AppColorsNew.Brand,
                cursorColor = AppColorsNew.Brand,
            )
            else -> OutlinedTextFieldDefaults.colors(
                focusedTextColor = AppColorsNew.TextPrimary,
                unfocusedTextColor = AppColorsNew.TextPrimary,
                focusedBorderColor = AppColorsNew.Brand,
                unfocusedBorderColor = AppColorsNew.TextHint,
                focusedLabelColor = AppColorsNew.Brand,
                unfocusedLabelColor = AppColorsNew.TextSecondary,
                unfocusedPlaceholderColor = AppColorsNew.TextHint,
                focusedPlaceholderColor = AppColorsNew.TextHint,
                cursorColor = AppColorsNew.Brand,
                errorBorderColor = AppColorsNew.Error,
                errorLabelColor = AppColorsNew.Error,
                errorSupportingTextColor = AppColorsNew.Error,
            )
        },
    )
}

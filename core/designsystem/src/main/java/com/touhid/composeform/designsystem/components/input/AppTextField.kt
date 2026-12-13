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
import com.touhid.composeform.designsystem.theme.AppColors
import com.touhid.composeform.designsystem.theme.AppShape

enum class AppTextFieldType { Text, Number, Phone, Email, Password }

// flatWhenUnfocused's muted look: the page background as fill, a divider-colored border.
private val FlatUnfocusedContainerColor = AppColors.Background
private val FlatUnfocusedBorderColor = AppColors.Divider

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
) {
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
        label = label?.let { { Text(it) } },
        placeholder = placeholder?.let { { Text(it) } },
        isError = isError,
        supportingText = supportingText?.let { { Text(it) } },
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
                val textColor = if (isError) AppColors.Error else AppColors.TextPrimary
                val accentColor = if (isError) AppColors.Error else AppColors.TextSecondary
                val borderColor = if (isError) AppColors.Error else AppColors.TextHint
                OutlinedTextFieldDefaults.colors(
                    disabledTextColor = textColor,
                    disabledContainerColor = Color.Transparent,
                    disabledBorderColor = borderColor,
                    disabledLabelColor = accentColor,
                    disabledTrailingIconColor = accentColor,
                    disabledPlaceholderColor = AppColors.TextHint,
                    disabledSupportingTextColor = accentColor,
                )
            }
            flatWhenUnfocused -> OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = FlatUnfocusedContainerColor,
                unfocusedBorderColor = FlatUnfocusedBorderColor,
                unfocusedTextColor = AppColors.TextSecondary,
                unfocusedPlaceholderColor = AppColors.TextSecondary,
                unfocusedLabelColor = AppColors.TextSecondary,
                unfocusedTrailingIconColor = AppColors.TextSecondary,
                unfocusedSupportingTextColor = AppColors.TextSecondary,
                focusedBorderColor = AppColors.Brand,
                focusedLabelColor = AppColors.Brand,
                cursorColor = AppColors.Brand,
            )
            else -> OutlinedTextFieldDefaults.colors(
                focusedTextColor = AppColors.TextPrimary,
                unfocusedTextColor = AppColors.TextPrimary,
                focusedBorderColor = AppColors.Brand,
                unfocusedBorderColor = AppColors.TextHint,
                focusedLabelColor = AppColors.Brand,
                unfocusedLabelColor = AppColors.TextSecondary,
                unfocusedPlaceholderColor = AppColors.TextHint,
                focusedPlaceholderColor = AppColors.TextHint,
                cursorColor = AppColors.Brand,
                errorBorderColor = AppColors.Error,
                errorLabelColor = AppColors.Error,
                errorSupportingTextColor = AppColors.Error,
            )
        },
    )
}

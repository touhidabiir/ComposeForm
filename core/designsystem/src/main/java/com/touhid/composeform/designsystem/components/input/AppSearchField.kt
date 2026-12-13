package com.touhid.composeform.designsystem.components.input

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import com.touhid.composeform.designsystem.components.text.AppTextNew
import com.touhid.composeform.designsystem.theme.AppColorsNew
import com.touhid.composeform.designsystem.theme.AppShape
import com.touhid.composeform.designsystem.theme.AppTextStyleNew

// A pill-shaped, filled search bar - the "search this list" affordance at the top of a list
// screen. Distinct from AppTextField, which is an outlined form-input field; sharing it here
// would mean every ordinary form field also picking up a pill shape. Neither icon slot has a
// default glyph - both are null unless the caller supplies one, so a plain icon-less field is
// the baseline rather than something to opt out of. keyboardOptions/keyboardActions are
// Foundation types (not Material3), so exposing them on the public signature doesn't violate the
// design system boundary - default to an IME search action with no handler, since most callers
// already submit via a trailing search icon and only need to opt in to wiring the IME action too.
@Composable
fun AppSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    keyboardActions: KeyboardActions = KeyboardActions(),
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder?.let { { AppTextNew(text = it, style = AppTextStyleNew.Body, color = AppColorsNew.TextHint) } },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        singleLine = true,
        shape = AppShape.Pill,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            focusedContainerColor = AppColorsNew.Surface,
            unfocusedContainerColor = AppColorsNew.Surface,
            focusedTextColor = AppColorsNew.TextPrimary,
            unfocusedTextColor = AppColorsNew.TextPrimary,
            cursorColor = AppColorsNew.Brand,
        ),
    )
}

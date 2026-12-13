package com.touhid.composeform.designsystem.components.input

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import com.touhid.composeform.designsystem.components.text.AppText
import com.touhid.composeform.designsystem.theme.AppTextStyle
import com.touhid.composeform.designsystem.theme.toTextStyle

data class AppDropdownOption(
    val label: String,
    val style: AppTextStyle = AppTextStyle.Body,
    val color: Color = Color.Unspecified,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDropdown(
    options: List<AppDropdownOption>,
    selectedOption: AppDropdownOption?,
    onOptionSelected: (AppDropdownOption) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    labelStyle: AppTextStyle = AppTextStyle.Body,
    labelColor: Color = Color.Unspecified,
) {
    var expanded by remember { mutableStateOf(false) }

    val baseTextStyle = LocalTextStyle.current
    val selectedStyle = selectedOption?.style ?: AppTextStyle.Body
    val selectedColor = selectedOption?.color ?: Color.Unspecified
    val resolvedTextStyle = selectedStyle.toTextStyle().copy(
        fontFamily = baseTextStyle.fontFamily,
        color = if (selectedColor.isSpecified) selectedColor else baseTextStyle.color,
    )

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier,
    ) {
        OutlinedTextField(
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
            value = selectedOption?.label.orEmpty(),
            onValueChange = {},
            readOnly = true,
            textStyle = resolvedTextStyle,
            label = label?.let { { AppText(text = it, style = labelStyle, color = labelColor) } },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { AppText(text = option.label, style = option.style, color = option.color) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

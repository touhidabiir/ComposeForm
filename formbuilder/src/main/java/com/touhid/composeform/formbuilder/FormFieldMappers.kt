package com.touhid.composeform.formbuilder

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.touhid.composeform.designsystem.components.input.AppTextFieldType
import com.touhid.composeform.designsystem.theme.AppTextStyle
import com.touhid.composeform.designsystem.theme.InterFontFamily
import com.touhid.composeform.designsystem.theme.NotoSansBengaliFontFamily
import com.touhid.composeform.formbuilder.schema.FormBorder
import com.touhid.composeform.formbuilder.schema.FormLanguage
import com.touhid.composeform.formbuilder.schema.FormSize
import com.touhid.composeform.formbuilder.schema.FormTextStyle

/**
 * The app's [AppTextStyle] nearest to the JSON's `size`/`weight`. The schema can't ask for a size
 * or weight the app doesn't have: 17sp renders as [AppTextStyle.Title] (16sp), so a form looks
 * like every other screen whatever its JSON says. `bold`/`semibold` picks the bold variant;
 * headings are always bold.
 */
internal fun FormTextStyle?.toAppTextStyle(): AppTextStyle {
    val bold = this?.weight?.lowercase() in setOf("bold", "semibold")
    val size = this?.size
    return when {
        size == null -> if (bold) AppTextStyle.BodyBold else AppTextStyle.Body
        size >= 22 -> AppTextStyle.HeadingLarge
        size >= 18 -> AppTextStyle.Heading
        size >= 15 -> if (bold) AppTextStyle.TitleBold else AppTextStyle.Title
        size >= 13 -> if (bold) AppTextStyle.BodyBold else AppTextStyle.Body
        else -> if (bold) AppTextStyle.CaptionBold else AppTextStyle.Caption
    }
}

/** The JSON's `color` (`#RRGGBB` or `#AARRGGBB`); unspecified when absent or unparseable. */
internal fun FormTextStyle?.toColor(): Color = this?.color?.let { parseHexColor(it) } ?: Color.Unspecified

private fun parseHexColor(hex: String): Color? {
    val cleaned = hex.removePrefix("#")
    val colorLong = cleaned.toLongOrNull(16) ?: return null
    return when (cleaned.length) {
        6 -> Color((0xFF000000L or colorLong).toInt())
        8 -> Color(colorLong.toInt())
        else -> null
    }
}

internal fun FormLanguage.toFontFamily(): FontFamily = when (this) {
    FormLanguage.En -> InterFontFamily
    FormLanguage.Bn -> NotoSansBengaliFontFamily
}

internal fun String.toAppTextFieldType(): AppTextFieldType = when (lowercase()) {
    "number" -> AppTextFieldType.Number
    "email" -> AppTextFieldType.Email
    "password" -> AppTextFieldType.Password
    else -> AppTextFieldType.Text
}

internal fun FormBorder?.toModifier(): Modifier {
    if (this == null) return Modifier
    return Modifier.border(
        width = width.dp,
        color = parseHexColor(color) ?: Color.Black,
        shape = RoundedCornerShape(radius.dp),
    )
}

internal fun FormSize.toModifier(): Modifier {
    var modifier: Modifier = Modifier
    modifier = when (width.lowercase()) {
        "match_parent" -> modifier.fillMaxWidth()
        "wrap_content" -> modifier
        else -> width.toIntOrNull()?.let { modifier.width(it.dp) } ?: modifier
    }
    modifier = when (height.lowercase()) {
        "match_parent" -> modifier.fillMaxHeight()
        "wrap_content" -> modifier
        else -> height.toIntOrNull()?.let { modifier.height(it.dp) } ?: modifier
    }
    return modifier
}

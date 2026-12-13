package com.touhid.composeform.designsystem.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.touhid.composeform.designsystem.components.icon.AppIcon
import com.touhid.composeform.designsystem.components.text.AppTextNew

// One sheet per token group, so the whole new design system can be reviewed at a glance in
// Android Studio's preview pane. Light only: the app is light-only today.

@Preview(name = "Typography", showBackground = true, widthDp = 360)
@Composable
private fun TypographyPreview() = TokenSheet("Typography") {
    AppTextStyleNew.entries.forEach { style ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppTextNew(style.name, style = style, modifier = Modifier.weight(1f))
            AppTextNew(
                "${style.fontSize.value.toInt()}sp / ${style.fontWeight.weight}",
                style = AppTextStyleNew.Caption,
                color = AppColorsNew.TextHint,
            )
        }
    }
    AppTextNew("বাংলা লেখা: আপনার ফোন নম্বর দিন", style = AppTextStyleNew.Body)
}

@Preview(name = "Spacing", showBackground = true, widthDp = 360)
@Composable
private fun SpacingPreview() = TokenSheet("Spacing") {
    listOf(
        "XXS" to AppSpacingNew.XXS, "XS" to AppSpacingNew.XS, "S" to AppSpacingNew.S,
        "M" to AppSpacingNew.M, "L" to AppSpacingNew.L, "XL" to AppSpacingNew.XL,
        "XXL" to AppSpacingNew.XXL, "XXXL" to AppSpacingNew.XXXL,
    ).forEach { (name, value) ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Label(name, value)
            Box(Modifier.width(value).height(AppSpacingNew.L).background(AppColorsNew.Brand))
        }
    }
}

@Preview(name = "Colors", showBackground = true, widthDp = 360)
@Composable
private fun ColorsPreview() = TokenSheet("Colors") {
    listOf(
        "Brand" to AppColorsNew.Brand,
        "OnBrand" to AppColorsNew.OnBrand,
        "BrandContainer" to AppColorsNew.BrandContainer,
        "BrandContainerLight" to AppColorsNew.BrandContainerLight,
        "Background" to AppColorsNew.Background,
        "Surface" to AppColorsNew.Surface,
        "TextPrimary" to AppColorsNew.TextPrimary,
        "TextStrong" to AppColorsNew.TextStrong,
        "TextSecondary" to AppColorsNew.TextSecondary,
        "TextHint" to AppColorsNew.TextHint,
        "Divider" to AppColorsNew.Divider,
        "Placeholder" to AppColorsNew.Placeholder,
        "Success" to AppColorsNew.Success,
        "SuccessText" to AppColorsNew.SuccessText,
        "SuccessContainer" to AppColorsNew.SuccessContainer,
        "Warning" to AppColorsNew.Warning,
        "WarningText" to AppColorsNew.WarningText,
        "WarningContainer" to AppColorsNew.WarningContainer,
        "Error" to AppColorsNew.Error,
        "ErrorContainer" to AppColorsNew.ErrorContainer,
        "Info" to AppColorsNew.Info,
        "InfoContainer" to AppColorsNew.InfoContainer,
    ).forEach { (name, color) ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Swatch(color, AppShape.S)
            AppTextNew(name, style = AppTextStyleNew.Body, modifier = Modifier.padding(start = AppSpacingNew.M))
        }
    }
}

@Preview(name = "Radius, icons, borders", showBackground = true, widthDp = 360)
@Composable
private fun ShapesPreview() = TokenSheet("Radius") {
    Row(horizontalArrangement = Arrangement.spacedBy(AppSpacingNew.M)) {
        listOf(AppShape.None, AppShape.S, AppShape.M, AppShape.L, AppShape.XL, AppShape.Pill)
            .forEach { Swatch(AppColorsNew.BrandContainer, it) }
    }
    AppTextNew("Icon sizes: S, M, L, XL", style = AppTextStyleNew.TitleBold)
    Row(
        horizontalArrangement = Arrangement.spacedBy(AppSpacingNew.M),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        listOf(AppIconSize.S, AppIconSize.M, AppIconSize.L, AppIconSize.XL).forEach {
            AppIcon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(it), tint = AppColorsNew.Brand)
        }
    }
    AppTextNew("Borders: Thin, Thick", style = AppTextStyleNew.TitleBold)
    Row(horizontalArrangement = Arrangement.spacedBy(AppSpacingNew.M)) {
        listOf(AppBorderWidth.Thin, AppBorderWidth.Thick).forEach {
            Box(Modifier.size(AppSize.AvatarM).border(it, AppColorsNew.Divider, AppShape.M))
        }
    }
}

@Composable
private fun TokenSheet(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColorsNew.Surface)
            .padding(AppSpacingNew.L),
        verticalArrangement = Arrangement.spacedBy(AppSpacingNew.S),
    ) {
        AppTextNew(title, style = AppTextStyleNew.Heading)
        content()
    }
}

@Composable
private fun Label(name: String, value: Dp) {
    AppTextNew(
        "$name ${value.value.toInt()}dp",
        style = AppTextStyleNew.Caption,
        color = AppColorsNew.TextSecondary,
        modifier = Modifier.width(AppSize.AvatarL + AppSize.AvatarS),
    )
}

@Composable
private fun Swatch(color: Color, shape: Shape) {
    Box(
        Modifier
            .size(AppSize.AvatarM)
            .background(color, shape)
            .border(AppBorderWidth.Thin, AppColorsNew.Divider, shape),
    )
}

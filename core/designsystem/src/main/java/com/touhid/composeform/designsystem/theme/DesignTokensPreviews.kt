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
import com.touhid.composeform.designsystem.components.text.AppText

// One sheet per token group, so the whole new design system can be reviewed at a glance in
// Android Studio's preview pane. Light only: the app is light-only today.

@Preview(name = "Typography", showBackground = true, widthDp = 360)
@Composable
private fun TypographyPreview() = TokenSheet("Typography") {
    AppTextStyle.entries.forEach { style ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppText(style.name, style = style, modifier = Modifier.weight(1f))
            AppText(
                "${style.fontSize.value.toInt()}sp / ${style.fontWeight.weight}",
                style = AppTextStyle.Caption,
                color = AppColors.TextHint,
            )
        }
    }
    AppText("বাংলা লেখা: আপনার ফোন নম্বর দিন", style = AppTextStyle.Body)
}

@Preview(name = "Spacing", showBackground = true, widthDp = 360)
@Composable
private fun SpacingPreview() = TokenSheet("Spacing") {
    listOf(
        "XXS" to AppSpacing.XXS, "XS" to AppSpacing.XS, "S" to AppSpacing.S,
        "M" to AppSpacing.M, "L" to AppSpacing.L, "XL" to AppSpacing.XL,
        "XXL" to AppSpacing.XXL, "XXXL" to AppSpacing.XXXL,
    ).forEach { (name, value) ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Label(name, value)
            Box(Modifier.width(value).height(AppSpacing.L).background(AppColors.Brand))
        }
    }
}

@Preview(name = "Colors", showBackground = true, widthDp = 360)
@Composable
private fun ColorsPreview() = TokenSheet("Colors") {
    listOf(
        "Brand" to AppColors.Brand,
        "OnBrand" to AppColors.OnBrand,
        "BrandContainer" to AppColors.BrandContainer,
        "BrandContainerLight" to AppColors.BrandContainerLight,
        "Background" to AppColors.Background,
        "Surface" to AppColors.Surface,
        "TextPrimary" to AppColors.TextPrimary,
        "TextStrong" to AppColors.TextStrong,
        "TextSecondary" to AppColors.TextSecondary,
        "TextHint" to AppColors.TextHint,
        "Divider" to AppColors.Divider,
        "Placeholder" to AppColors.Placeholder,
        "Success" to AppColors.Success,
        "SuccessText" to AppColors.SuccessText,
        "SuccessContainer" to AppColors.SuccessContainer,
        "Warning" to AppColors.Warning,
        "WarningText" to AppColors.WarningText,
        "WarningContainer" to AppColors.WarningContainer,
        "Error" to AppColors.Error,
        "ErrorContainer" to AppColors.ErrorContainer,
        "Info" to AppColors.Info,
        "InfoContainer" to AppColors.InfoContainer,
    ).forEach { (name, color) ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Swatch(color, AppShape.S)
            AppText(name, style = AppTextStyle.Body, modifier = Modifier.padding(start = AppSpacing.M))
        }
    }
}

@Preview(name = "Radius, icons, borders", showBackground = true, widthDp = 360)
@Composable
private fun ShapesPreview() = TokenSheet("Radius") {
    Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.M)) {
        listOf(AppShape.None, AppShape.S, AppShape.M, AppShape.L, AppShape.XL, AppShape.Pill)
            .forEach { Swatch(AppColors.BrandContainer, it) }
    }
    AppText("Icon sizes: S, M, L, XL, XXL", style = AppTextStyle.TitleBold)
    Row(
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.M),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        listOf(AppIconSize.S, AppIconSize.M, AppIconSize.L, AppIconSize.XL, AppIconSize.XXL).forEach {
            AppIcon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(it), tint = AppColors.Brand)
        }
    }
    AppText("Borders: Thin, Thick", style = AppTextStyle.TitleBold)
    Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.M)) {
        listOf(AppBorderWidth.Thin, AppBorderWidth.Thick).forEach {
            Box(Modifier.size(AppSize.AvatarM).border(it, AppColors.Divider, AppShape.M))
        }
    }
}

@Composable
private fun TokenSheet(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.Surface)
            .padding(AppSpacing.L),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.S),
    ) {
        AppText(title, style = AppTextStyle.Heading)
        content()
    }
}

@Composable
private fun Label(name: String, value: Dp) {
    AppText(
        "$name ${value.value.toInt()}dp",
        style = AppTextStyle.Caption,
        color = AppColors.TextSecondary,
        modifier = Modifier.width(AppSize.AvatarL + AppSize.AvatarS),
    )
}

@Composable
private fun Swatch(color: Color, shape: Shape) {
    Box(
        Modifier
            .size(AppSize.AvatarM)
            .background(color, shape)
            .border(AppBorderWidth.Thin, AppColors.Divider, shape),
    )
}

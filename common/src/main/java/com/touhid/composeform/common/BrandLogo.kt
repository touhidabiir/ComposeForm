package com.touhid.composeform.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.touhid.composeform.designsystem.components.text.AppText
import com.touhid.composeform.designsystem.theme.AppColors
import com.touhid.composeform.designsystem.theme.AppIconSize
import com.touhid.composeform.designsystem.theme.AppShape
import com.touhid.composeform.designsystem.theme.AppSpacing
import com.touhid.composeform.designsystem.theme.AppTextStyle

// The app's logo: mark + wordmark + product tag pill. Shared by :app's splash and the sign-in
// screens. onBrandBackground draws it white for the brand-pink splash, otherwise brand pink.
// Everything here is a placeholder until the real logo assets exist.
@Composable
fun BrandLogo(modifier: Modifier = Modifier, onBrandBackground: Boolean = false) {
    val contentColor = if (onBrandBackground) AppColors.OnBrand else AppColors.Brand
    val tagContainerColor = if (onBrandBackground) AppColors.OnBrand.copy(alpha = 0.15f) else AppColors.Brand.copy(alpha = 0.08f)
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(R.drawable.common_brand_mark),
            contentDescription = null,
            colorFilter = ColorFilter.tint(contentColor),
            modifier = Modifier.size(AppIconSize.XXL),
        )
        Column(
            modifier = Modifier.padding(start = AppSpacing.S),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.XS),
        ) {
            AppText(
                text = stringResource(R.string.common_brand_name),
                style = AppTextStyle.HeadingLarge,
                color = contentColor,
            )
            Box(
                modifier = Modifier
                    .clip(AppShape.Pill)
                    .background(tagContainerColor)
                    .padding(horizontal = AppSpacing.XL, vertical = AppSpacing.XXS),
            ) {
                AppText(
                    text = stringResource(R.string.common_brand_tag),
                    style = AppTextStyle.TitleBold,
                    color = contentColor,
                )
            }
        }
    }
}

package com.touhid.composeform.designsystem.components.text

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.touhid.composeform.designsystem.theme.AppTextStyle
import com.touhid.composeform.designsystem.theme.toTextStyle

/**
 * Text in one of the app's [AppTextStyle]s, the only way the app draws text. There is no way to
 * change the size or weight: pick the style that matches, so the same kind of text looks the
 * same everywhere.
 *
 * [color] should be one of [AppColors]. Left unspecified it follows the surrounding content
 * color: [AppColors.TextPrimary] on a plain surface, [AppColors.OnBrand] inside a brand button.
 * The font family comes from the current theme, so AppLocalizedTypography's font still applies.
 */
@Composable
fun AppText(
    text: String,
    modifier: Modifier = Modifier,
    style: AppTextStyle = AppTextStyle.Body,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    textAlign: TextAlign? = null,
) {
    AppText(AnnotatedString(text), modifier, style, color, maxLines, overflow, textAlign)
}

/**
 * For text where only part of the run needs a different color or weight (e.g. a colored "নোট:"
 * prefix ahead of plain note text), still wrapping as one paragraph, which a Row of two AppTexts
 * can't do. Build the span with [AppTextStyle.toSpanStyle].
 */
@Composable
fun AppText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    style: AppTextStyle = AppTextStyle.Body,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    textAlign: TextAlign? = null,
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        style = style.toTextStyle().copy(fontFamily = MaterialTheme.typography.bodyLarge.fontFamily),
        maxLines = maxLines,
        overflow = overflow,
        textAlign = textAlign,
    )
}

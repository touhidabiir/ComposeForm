package com.touhid.composeform.designsystem.components.text

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.touhid.composeform.designsystem.theme.AppColorsNew
import com.touhid.composeform.designsystem.theme.AppTextStyleNew

/**
 * Text in one of the app's [AppTextStyleNew] styles. Unlike AppText there is no [AppTextFontStyle]
 * to change size or weight: pick the style that matches, so the same kind of text looks the same everywhere.
 * [color] should be one of [AppColorsNew]; left unspecified it follows the surrounding content
 * color: [AppColorsNew.TextPrimary] on a plain surface, [AppColorsNew.OnBrand] inside a brand button.
 */
@Composable
fun AppTextNew(
    text: String,
    modifier: Modifier = Modifier,
    style: AppTextStyleNew = AppTextStyleNew.Body,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    textAlign: TextAlign? = null,
) {
    AppTextNew(
        text = AnnotatedString(text),
        modifier = modifier,
        style = style,
        color = color,
        maxLines = maxLines,
        overflow = overflow,
        textAlign = textAlign,
    )
}

/** For text where only part of the run needs a different color or weight, still wrapping as one paragraph. */
@Composable
fun AppTextNew(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    style: AppTextStyleNew = AppTextStyleNew.Body,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    textAlign: TextAlign? = null,
) {
    StyledText(
        text = text,
        style = style,
        color = color,
        modifier = modifier,
        maxLines = maxLines,
        overflow = overflow,
        textAlign = textAlign,
    )
}

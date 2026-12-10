package com.touhid.composeform.designsystem.components.text

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.touhid.composeform.designsystem.theme.AppColorsNew
import com.touhid.composeform.designsystem.theme.AppTextStyleNew

/**
 * Text in one of the app's [AppTextStyleNew] styles. Unlike AppText there is no size or weight
 * override: pick the style that matches, so the same kind of text looks the same everywhere.
 * [color] should be one of [AppColorsNew].
 */
@Composable
fun AppTextNew(
    text: String,
    modifier: Modifier = Modifier,
    style: AppTextStyleNew = AppTextStyleNew.Body,
    color: Color = AppColorsNew.TextPrimary,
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
    color: Color = AppColorsNew.TextPrimary,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    textAlign: TextAlign? = null,
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        style = style.toTextStyle(),
        maxLines = maxLines,
        overflow = overflow,
        textAlign = textAlign,
    )
}

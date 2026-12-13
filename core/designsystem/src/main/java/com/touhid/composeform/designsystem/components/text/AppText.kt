package com.touhid.composeform.designsystem.components.text

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.touhid.composeform.designsystem.theme.AppColorsNew
import com.touhid.composeform.designsystem.theme.AppTextStyleNew

/**
 * The old text style names, kept only so current screens compile until they move to
 * [AppTextNew]/[AppTextStyleNew]. Each one renders as the [AppTextStyleNew] it maps to below.
 */
enum class AppTextStyle(internal val newStyle: AppTextStyleNew) {
    TitleLarge(AppTextStyleNew.Heading),
    TitleMedium(AppTextStyleNew.Title),
    BodyLarge(AppTextStyleNew.Body),
    BodyMedium(AppTextStyleNew.Body),
    Label(AppTextStyleNew.BodyBold),
}

/** The old text entry point: [AppTextNew] plus [fontStyle]. Use [AppTextNew] in new code. */
@Composable
fun AppText(
    text: String,
    modifier: Modifier = Modifier,
    style: AppTextStyle = AppTextStyle.BodyLarge,
    color: Color = Color.Unspecified,
    fontStyle: AppTextFontStyle = AppTextFontStyle(),
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    textAlign: TextAlign? = null,
) {
    StyledText(AnnotatedString(text), style.newStyle, color, fontStyle, modifier, maxLines, overflow, textAlign)
}

// For text where only part of the run needs a different color/weight (e.g. a colored "নোট:"
// prefix ahead of plain note text) - the caller's SpanStyles apply on top of the resolved style,
// so one Text still wraps as a single paragraph, which a Row of two AppTexts can't do.
@Composable
fun AppText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    style: AppTextStyle = AppTextStyle.BodyLarge,
    color: Color = Color.Unspecified,
    fontStyle: AppTextFontStyle = AppTextFontStyle(),
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    textAlign: TextAlign? = null,
) {
    StyledText(text, style.newStyle, color, fontStyle, modifier, maxLines, overflow, textAlign)
}

/**
 * The one place the design system draws text, for [AppText], [AppTextNew] and every component
 * label. [fontStyle] exists only for the components whose public API still takes an
 * [AppTextFontStyle]; new code leaves it empty. An unspecified [color] follows the surrounding
 * content color: [AppColorsNew.TextPrimary] on a plain surface, white inside a brand button. The
 * font family comes from the current theme, so
 * AppLocalizedTypography's font still applies.
 */
@Composable
internal fun StyledText(
    text: AnnotatedString,
    style: AppTextStyleNew,
    color: Color = Color.Unspecified,
    fontStyle: AppTextFontStyle = AppTextFontStyle(),
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    textAlign: TextAlign? = null,
) {
    val base = style.toTextStyle().copy(fontFamily = MaterialTheme.typography.bodyLarge.fontFamily)
    val resolvedStyle = base.copy(
        fontSize = fontStyle.fontSize.orElse(base.fontSize),
        fontWeight = fontStyle.fontWeight ?: base.fontWeight,
    )
    Text(
        text = text,
        modifier = modifier,
        color = if (fontStyle.color.isSpecified) fontStyle.color else color,
        style = resolvedStyle,
        maxLines = maxLines,
        overflow = overflow,
        textAlign = textAlign,
    )
}

@Composable
internal fun StyledText(
    text: String,
    style: AppTextStyleNew,
    color: Color = Color.Unspecified,
    fontStyle: AppTextFontStyle = AppTextFontStyle(),
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    textAlign: TextAlign? = null,
) {
    StyledText(AnnotatedString(text), style, color, fontStyle, modifier, maxLines, overflow, textAlign)
}

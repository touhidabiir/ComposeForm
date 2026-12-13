package com.touhid.composeform.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * Every text style the app has. Each one fixes size, weight and line height together, and
 * AppText offers no way to change size or weight, so a text in a design that matches none of
 * these (say 15sp SemiBold) is mapped to the nearest style rather than becoming a new one-off.
 *
 * The name says the size step and, where it isn't regular, the weight: `Body` is regular,
 * `BodyBold` is bold. Add a style here only when the design system itself needs a new step.
 */
enum class AppTextStyle(
    internal val fontSize: TextUnit,
    internal val lineHeight: TextUnit,
    internal val fontWeight: FontWeight,
) {
    /** Screen-level headline, e.g. a splash or empty-state title. */
    HeadingLarge(fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold),

    /** A page or dialog title. */
    Heading(fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold),

    /** A section or card title. */
    TitleBold(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold),

    /** A list item's main line, a top bar title. */
    Title(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium),

    /** An emphasised value inside body text, e.g. an amount. */
    BodyBold(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold),

    /** Running text: the default. */
    Body(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),

    /** A small emphasised label, e.g. a badge or a field label. */
    CaptionBold(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold),

    /** Helper text, timestamps, secondary details. */
    Caption(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Normal),
    ;

    internal fun toTextStyle(): TextStyle = TextStyle(
        fontFamily = AppFontFamily,
        fontSize = fontSize,
        lineHeight = lineHeight,
        fontWeight = fontWeight,
    )
}

/** The app's one font. Swap it here (e.g. for a bundled Bangla font) and every style follows. */
internal val AppFontFamily: FontFamily = FontFamily.Default

/**
 * This style as a span, for part of an [androidx.compose.ui.text.AnnotatedString]: a link or an
 * emphasised word inside a paragraph. Only the weight is taken, so the span keeps the paragraph's
 * size; pass [color] for a colored span.
 */
fun AppTextStyle.toSpanStyle(color: Color = Color.Unspecified): SpanStyle =
    SpanStyle(color = color, fontWeight = fontWeight)

package com.touhid.composeform.designsystem.components.text

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.touhid.composeform.designsystem.theme.AppColorsNew
import com.touhid.composeform.designsystem.theme.AppIconSize
import com.touhid.composeform.designsystem.theme.AppSpacingNew
import com.touhid.composeform.designsystem.theme.AppTextStyleNew

enum class AppIconPosition { Start, End, Top, Bottom }

private val IconSlotSize = AppIconSize.S

// A value on its own (icon + value) when [label] is null, or a caption stacked above the value
// when it's set - covers both the compact rows in a list card and the label/value pairs in a
// detail screen with one component, rather than two near-identical ones. [iconPosition] decides
// which side of the label/value block [icon] sits on - Start/End keep it a Row (like a leading/
// trailing compound drawable), Top/Bottom switch the outer container to a Column. [subValue], when
// set, adds a second, smaller/muted caption below the value - e.g. a secondary identifier that
// belongs to the same value but doesn't deserve equal visual weight. [trailingIcon] sits right
// next to the value itself (not the whole label/value block) - e.g. a copy-to-clipboard glyph -
// independent of [icon]/[iconPosition], which is the leading, decorative row icon.
@Composable
fun AppIconLabelValue(
    value: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    icon: (@Composable () -> Unit)? = null,
    iconPosition: AppIconPosition = AppIconPosition.Start,
    labelFontStyle: AppTextFontStyle = AppTextFontStyle(),
    valueFontStyle: AppTextFontStyle = AppTextFontStyle(),
    subValue: String? = null,
    subValueFontStyle: AppTextFontStyle = AppTextFontStyle(),
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val textBlock: @Composable () -> Unit = {
        Column {
            label?.let {
                StyledText(
                    text = it,
                    style = AppTextStyleNew.Body,
                    color = AppColorsNew.TextStrong,
                    fontStyle = labelFontStyle,
                )
            }
            Row(
                modifier = Modifier.padding(top = if (label != null) AppSpacingNew.XS else AppSpacingNew.None),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacingNew.XS),
            ) {
                StyledText(text = value, style = AppTextStyleNew.Title, fontStyle = valueFontStyle)
                trailingIcon?.invoke()
            }
            subValue?.let {
                StyledText(
                    text = it,
                    style = AppTextStyleNew.Body,
                    color = AppColorsNew.TextSecondary,
                    fontStyle = subValueFontStyle,
                    modifier = Modifier.padding(top = AppSpacingNew.XS),
                )
            }
        }
    }

    when (iconPosition) {
        AppIconPosition.Start, AppIconPosition.End -> {
            // A fixed-size slot reserved for the icon regardless of whether one is actually
            // supplied, so a row without an icon still has its value start at the same x as a
            // sibling row that has one, instead of collapsing flush left. When a label is
            // present, the slot gets a little top margin so the icon doesn't sit flush against
            // the row's top edge, above the label's own cap height.
            val iconSlot: @Composable () -> Unit = {
                Box(
                    modifier = Modifier
                        .padding(top = if (label != null) AppSpacingNew.XS else AppSpacingNew.None)
                        .size(IconSlotSize),
                    contentAlignment = Alignment.Center,
                ) {
                    icon?.invoke()
                }
            }
            Row(
                modifier = modifier,
                verticalAlignment = if (label != null) Alignment.Top else Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacingNew.S),
            ) {
                if (iconPosition == AppIconPosition.Start) iconSlot()
                textBlock()
                if (iconPosition == AppIconPosition.End) iconSlot()
            }
        }
        AppIconPosition.Top, AppIconPosition.Bottom -> {
            Column(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(AppSpacingNew.S),
            ) {
                if (iconPosition == AppIconPosition.Top) icon?.invoke()
                textBlock()
                if (iconPosition == AppIconPosition.Bottom) icon?.invoke()
            }
        }
    }
}

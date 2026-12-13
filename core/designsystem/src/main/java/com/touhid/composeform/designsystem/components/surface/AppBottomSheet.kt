package com.touhid.composeform.designsystem.components.surface

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.touhid.composeform.designsystem.theme.AppColorsNew
import com.touhid.composeform.designsystem.theme.AppRadius
import com.touhid.composeform.designsystem.theme.AppSpacingNew

// A modal sheet anchored to the bottom of the screen - the Material3-wrapping reason this lives
// here, same as AppProgressDialog/AppPullToRefreshBox. Kept unopinionated (bare ColumnScope
// content, like AppCard) rather than baking in a title/close row - its one caller builds that
// itself from AppText/AppIconButton, since there's no second caller yet to justify baking in a
// fixed header shape. showDragHandle defaults to false since it's a Material3 affordance for a
// swipeable/expandable sheet - a plain content sheet like RejectionDetailsSheet doesn't want the
// extra icon and its reserved vertical space above the content. expandedByDefault defaults to
// false (Material3's own default) - a short sheet like RejectionDetailsSheet never hits the
// partially-expanded state anyway, but a taller one (e.g. SurveyResponsesSheet, with many rows)
// otherwise opens at half-height and needs a drag before its content is fully visible.
// ModalBottomSheet doesn't scroll its content on its own - left unscrollable, content taller than
// the sheet's max height (e.g. a long reason/response list) simply overflows, pushing anything
// below it (a confirm button, an error message) off-screen with no way to reach it. verticalScroll
// here is the one place that needs to know that, so every caller gets a scrollable sheet for free.
// Window insets are applied as fixed padding here (status bar gap above the sheet, navigation bar
// gap below the content) with Material3's own contentWindowInsets zeroed out. Left to Material3,
// a sheet whose content is almost exactly the screen's height jumps up and down in an endless
// loop (seen on the acquisition Approve/Reject sheet on some screen sizes): the sheet's top-inset
// handling keeps flipping between two positions about a status bar's height apart. Fixed padding
// gives the sheet the same max height on every layout pass, so there's nothing left to flip.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    showDragHandle: Boolean = false,
    expandedByDefault: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = expandedByDefault)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        modifier = modifier.windowInsetsPadding(WindowInsets.statusBars),
        containerColor = AppColorsNew.Surface,
        shape = RoundedCornerShape(topStart = AppRadius.XL, topEnd = AppRadius.XL),
        dragHandle = if (showDragHandle) { { BottomSheetDefaults.DragHandle() } } else null,
        contentWindowInsets = { WindowInsets(0) },
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(AppSpacingNew.L),
            content = content,
        )
    }
}

package com.touhid.composeform.designsystem.components.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Dp
import com.touhid.composeform.designsystem.components.surface.AppTopBarScrollBehavior
import com.touhid.composeform.designsystem.theme.AppColorsNew
import com.touhid.composeform.designsystem.theme.AppSpacingNew

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    modifier: Modifier = Modifier.fillMaxSize(),
    // Null (the default) hides the app bar/bottom bar entirely - callers that don't need one
    // shouldn't have to pass a no-op lambda to get that.
    topBar: (@Composable (AppTopBarScrollBehavior) -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    snackbarHost: @Composable () -> Unit = {},
    content: @Composable BoxScope.() -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = { topBar?.invoke(AppTopBarScrollBehavior(scrollBehavior)) },
        bottomBar = { bottomBar?.invoke() },
        // Scaffold positions the snackbar host using the same contentWindowInsets as content, so
        // excluding navigationBars below (when there's no bottomBar) would otherwise leave the
        // snackbar sitting under the system navigation bar in edge-to-edge mode, same "stray
        // cutoff" problem the exclusion elsewhere in this file was written to solve for content.
        // Pad just the snackbar back out here, only for the case that's actually missing a bar to
        // consume that inset itself - a bottomBar already reserves it via contentWindowInsets.
        snackbarHost = {
            Box(modifier = if (bottomBar == null) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier) {
                snackbarHost()
            }
        },
        // A real AppTopBar/AppBottomActionBar consumes its own edge's system-bar inset itself
        // (see AppBottomActionBar's windowInsetsPadding(WindowInsets.navigationBars)). With no
        // topBar/bottomBar, nothing does - left as the default, that inset still lands in
        // innerPadding, leaving a status/navigation-bar-height band painted in Scaffold's
        // containerColor at that edge of the content (reads as a stray "empty bar"). Excluding it
        // here only for the edge that's actually missing its bar lets content run edge-to-edge
        // there instead, same as an actually absent bar should look.
        containerColor = AppColorsNew.Background,
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets
            .let { if (topBar == null) it.exclude(WindowInsets.statusBars) else it }
            .let { if (bottomBar == null) it.exclude(WindowInsets.navigationBars) else it },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            content()
        }
    }
}

// The complement to the navigationBars exclusion above: a screen with no bottomBar gets
// edge-to-edge content from AppScaffold, but any scrollable content inside it still needs to
// keep its bottom edge from sitting under the system navigation bar - pass this to a LazyColumn/
// LazyRow's contentPadding, or to Modifier.padding(...) on a Column using verticalScroll(). One
// shared place for that math, rather than every such screen re-deriving it inline.
@Composable
fun edgeToEdgeContentPadding(horizontal: Dp = AppSpacingNew.L, vertical: Dp = AppSpacingNew.S): PaddingValues {
    return PaddingValues(
        start = horizontal,
        end = horizontal,
        top = vertical,
        bottom = vertical + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
    )
}

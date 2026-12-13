package com.touhid.composeform.feature.acquisition.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.touhid.composeform.common.ListEmptyState
import com.touhid.composeform.common.OnEndOfListReached
import com.touhid.composeform.common.copyIconButton
import com.touhid.composeform.designsystem.components.button.AppStepperButton
import com.touhid.composeform.designsystem.components.icon.AppIcon
import com.touhid.composeform.designsystem.components.icon.AppIconButton
import com.touhid.composeform.designsystem.components.input.AppSearchField
import com.touhid.composeform.designsystem.components.layout.AppPullToRefreshBox
import com.touhid.composeform.designsystem.components.layout.AppScaffold
import com.touhid.composeform.designsystem.components.layout.edgeToEdgeContentPadding
import com.touhid.composeform.designsystem.components.surface.AppCard
import com.touhid.composeform.designsystem.components.surface.AppProgressDialog
import com.touhid.composeform.designsystem.components.surface.AppSnackbarHost
import com.touhid.composeform.designsystem.components.surface.AppSnackbarResult
import com.touhid.composeform.designsystem.components.surface.AppStatusBadge
import com.touhid.composeform.designsystem.components.surface.AppStatusTone
import com.touhid.composeform.designsystem.components.surface.AppTopBar
import com.touhid.composeform.designsystem.components.surface.AppTopBarAction
import com.touhid.composeform.designsystem.components.surface.rememberAppSnackbarHostState
import com.touhid.composeform.designsystem.components.text.AppIconLabelValue
import com.touhid.composeform.designsystem.components.text.AppText
import com.touhid.composeform.designsystem.components.text.AppTextFontStyle
import com.touhid.composeform.designsystem.components.text.AppTextStyle
import com.touhid.composeform.designsystem.theme.AppSpacing
import com.touhid.composeform.designsystem.theme.BrandPrimary
import com.touhid.composeform.designsystem.theme.ComposeFormTheme
import com.touhid.composeform.designsystem.theme.StatusNeutral
import com.touhid.composeform.feature.acquisition.domain.AcquisitionListItem
import com.touhid.composeform.lead.domain.LeadCloser
import com.touhid.composeform.common.R as CommonR
import kotlinx.coroutines.launch

private val RowIconSize = 16.dp
private val CopyIconSize = 14.dp

// Same brand secondary accent as LeadDashboardScreen - one caller each, kept local rather than
// promoted into :designsystem's theme (see LeadDashboardScreen.kt for the fuller rationale).
private val AccentIndigo = Color(0xFF675C92)

@Composable
internal fun AcquisitionApprovalListScreen(
    onBack: () -> Unit,
    onReview: (String) -> Unit,
    modifier: Modifier = Modifier,
    // Set by AcquisitionActivity's NavHost right after the detail screen's confirm button successfully
    // submits an approve/reject decision - null the rest of the time (a plain Back tap, or first
    // entry into this screen, sets nothing).
    decisionResult: String? = null,
    onDecisionResultConsumed: () -> Unit = {},
    viewModel: AcquisitionApprovalListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AcquisitionApprovalListContent(
        state = state,
        onBack = onBack,
        onReview = onReview,
        onAction = viewModel::onAction,
        decisionResult = decisionResult,
        onDecisionResultConsumed = onDecisionResultConsumed,
        modifier = modifier,
    )
}

@Composable
private fun AcquisitionApprovalListContent(
    state: AcquisitionApprovalListState,
    onBack: () -> Unit,
    onReview: (String) -> Unit,
    onAction: (AcquisitionApprovalListAction) -> Unit,
    decisionResult: String? = null,
    onDecisionResultConsumed: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onAction(AcquisitionApprovalListAction.OnScreenStart) }

    val listState = rememberLazyListState()
    listState.OnEndOfListReached { onAction(AcquisitionApprovalListAction.OnLoadNextPage) }

    // Every successful first-page load (search, refresh, retry) bumps loadedRevision - scrolling
    // back to the top here, not on every items change, is what keeps a paginated append from
    // yanking the user's scroll position back up. LaunchedEffect(state.loadedRevision) fires on
    // every fresh composition, not just when the value changes - Navigation Compose disposes a
    // covered destination's composition entirely, so returning from the detail screen re-mounts
    // this screen from scratch and would otherwise call scrollToItem(0) unconditionally, undoing
    // the scroll position rememberSaveable(listState) just restored. lastScrolledRevision is
    // itself rememberSaveable so it survives that same dispose/recreate cycle, letting the effect
    // tell "genuinely new results" apart from "just returning to a screen already caught up".
    var lastScrolledRevision by rememberSaveable { mutableStateOf(state.loadedRevision) }
    LaunchedEffect(state.loadedRevision) {
        if (state.loadedRevision == lastScrolledRevision) return@LaunchedEffect
        lastScrolledRevision = state.loadedRevision
        listState.scrollToItem(0)
    }

    val snackbarHostState = rememberAppSnackbarHostState()
    val retryMessage = stringResource(CommonR.string.common_retry_message)
    val retryAction = stringResource(CommonR.string.common_retry_action)
    LaunchedEffect(state.error) {
        if (state.error == null) return@LaunchedEffect
        val result = snackbarHostState.showMessage(message = retryMessage, actionLabel = retryAction)
        if (result == AppSnackbarResult.ActionPerformed) onAction(AcquisitionApprovalListAction.OnRetry)
    }
    // Tied to the composable's own lifecycle, not decisionResult - showMessage() suspends until
    // the snackbar is dismissed, and by then decisionResult has already flipped back to null
    // (onDecisionResultConsumed below), which would cancel a LaunchedEffect(decisionResult)-scoped
    // coroutine mid-display. Launching it here instead lets it keep running independently.
    val coroutineScope = rememberCoroutineScope()
    val approvedMessage = stringResource(R.string.acquisition_decision_approved_message)
    val rejectedMessage = stringResource(R.string.acquisition_decision_rejected_message)
    LaunchedEffect(decisionResult) {
        if (decisionResult == null) return@LaunchedEffect
        // Resync and consume immediately - not after the snackbar dismisses - so the stale,
        // already-decided list item can't be tapped again while the snackbar is still showing.
        onAction(AcquisitionApprovalListAction.OnRefresh)
        onDecisionResultConsumed()
        val message = if (decisionResult == ReasonSheetType.Approve.name) approvedMessage else rejectedMessage
        coroutineScope.launch { snackbarHostState.showMessage(message = message) }
    }

    if (state.isLoading) {
        AppProgressDialog()
    }

    AppScaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { scrollBehavior ->
            AppTopBar(
                title = stringResource(R.string.acquisition_title),
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                onNavigationClick = onBack,
                scrollBehavior = scrollBehavior,
                actions = listOf(
                    AppTopBarAction(icon = Icons.Filled.Refresh, contentDescription = stringResource(CommonR.string.common_refresh), onClick = { onAction(AcquisitionApprovalListAction.OnRefresh) }),
                ),
            )
        },
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(AppSpacing.Medium)) {
                AppSearchField(
                    value = state.searchQuery,
                    onValueChange = { onAction(AcquisitionApprovalListAction.OnSearchQueryChanged(it)) },
                    placeholder = stringResource(R.string.acquisition_search_placeholder),
                    modifier = Modifier.fillMaxWidth(),
                    // AppSearchField's keyboardOptions already default to imeAction = Search -
                    // only the action handler needs wiring here so the IME's search key submits
                    // the same way the trailing search icon already does.
                    keyboardActions = KeyboardActions(onSearch = { onAction(AcquisitionApprovalListAction.OnSearchSubmitted) }),
                    trailingIcon = {
                        AppIconButton(
                            icon = Icons.Filled.Search,
                            contentDescription = stringResource(CommonR.string.common_search),
                            onClick = { onAction(AcquisitionApprovalListAction.OnSearchSubmitted) },
                            tint = AccentIndigo,
                        )
                    },
                )
                if (state.activeSearchQuery != null) {
                    Spacer(modifier = Modifier.height(AppSpacing.Small))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.ExtraSmall),
                    ) {
                        AppIcon(
                            icon = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(CopyIconSize),
                            tint = StatusNeutral,
                        )
                        AppText(
                            text = stringResource(CommonR.string.common_results_found_count, state.totalCount),
                            style = AppTextStyle.Label,
                            fontStyle = AppTextFontStyle(color = StatusNeutral),
                        )
                    }
                }
            }

            AppPullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = { onAction(AcquisitionApprovalListAction.OnRefresh) },
                modifier = Modifier.fillMaxSize(),
            ) {
                if (state.items.isEmpty()) {
                    // isLoading already surfaces its own AppProgressDialog - avoid flashing the
                    // empty state underneath it while that first load is still in flight. Unlike
                    // Lead Dashboard, this screen uses the same message for search and non-search.
                    if (!state.isLoading) {
                        ListEmptyState(message = stringResource(CommonR.string.common_no_leads_found), modifier = Modifier.align(Alignment.Center))
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        // This screen has no bottomBar, so AppScaffold leaves the navigation-bar
                        // inset out of its own content padding - edgeToEdgeContentPadding
                        // adds it back just for this scrollable list, so the last card doesn't
                        // sit under the system nav bar.
                        contentPadding = edgeToEdgeContentPadding(),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Medium),
                    ) {
                        // Composite id+index key: MockDataInterceptor returns the same fixed set
                        // of ids on every page, so a bare id key would collide once a second page
                        // is appended.
                        itemsIndexed(items = state.items, key = { index, item -> "${item.id}_$index" }) { _, item ->
                            AcquisitionListCard(item = item, onReview = { onReview(item.id.toString()) })
                        }
                        if (state.isLoadingMore) {
                            item {
                                AppText(
                                    text = stringResource(R.string.acquisition_loading_more),
                                    modifier = Modifier.fillMaxWidth().padding(AppSpacing.Medium),
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AcquisitionListCard(item: AcquisitionListItem, onReview: () -> Unit) {
    val iconModifier = Modifier.size(RowIconSize)

    AppCard(modifier = Modifier.fillMaxWidth()) {
        // The shop name takes the remaining width (wrapping onto multiple lines if long) so the
        // badge, measured first at its own intrinsic width, always stays pinned to the right edge.
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.Small)) {
            AppText(text = item.shopName, style = AppTextStyle.TitleMedium, modifier = Modifier.weight(1f))
            AppStatusBadge(text = stringResource(CommonR.string.common_status_pending), tone = AppStatusTone.Warning)
        }

        Spacer(modifier = Modifier.height(AppSpacing.Small))
        AppIconLabelValue(
            label = stringResource(CommonR.string.common_wallet_number),
            value = item.walletNumber,
            icon = { AppIcon(icon = Icons.Filled.Phone, contentDescription = null, modifier = iconModifier, tint = AccentIndigo) },
            trailingIcon = copyIconButton(item.walletNumber),
        )

        Spacer(modifier = Modifier.height(AppSpacing.Small))
        AppIconLabelValue(
            label = stringResource(CommonR.string.common_address),
            value = item.address,
            icon = { AppIcon(icon = Icons.Filled.LocationOn, contentDescription = null, modifier = iconModifier) },
        )

        Spacer(modifier = Modifier.height(AppSpacing.Small))
        AppIconLabelValue(
            label = stringResource(CommonR.string.common_lead_closer),
            value = "${item.leadCloser.name} (${item.leadCloser.employeeId})",
            icon = { AppIcon(icon = Icons.Filled.Person, contentDescription = null, modifier = iconModifier, tint = AccentIndigo) },
            trailingIcon = copyIconButton(item.leadCloser.employeeId),
            subValue = stringResource(CommonR.string.common_serving_ma, item.leadCloser.servingMa),
        )

        if (item.rejectionCount > 0) {
            Spacer(modifier = Modifier.height(AppSpacing.Medium))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.ExtraSmall)) {
                AppIcon(icon = Icons.Outlined.ErrorOutline, contentDescription = null, modifier = iconModifier, tint = BrandPrimary)
                AppText(
                    text = stringResource(R.string.acquisition_previously_rejected_count, item.rejectionCount.toString().toBengaliDigits()),
                    style = AppTextStyle.Label,
                    color = BrandPrimary,
                )
            }
        }

        if (item.canReview) {
            Spacer(modifier = Modifier.height(AppSpacing.Medium))
            AppStepperButton(label = stringResource(R.string.acquisition_review), onClick = onReview, modifier = Modifier.fillMaxWidth())
        }
    }
}

private val PreviewItems = listOf(
    AcquisitionListItem(
        id = 100238471,
        displayId = "LEAD-2026-100238471",
        shopName = "Romij Electric",
        walletNumber = "01723456789",
        address = "2 No. Road, Block-B, Syed Shah Road, Bakalia",
        leadCloser = LeadCloser(name = "Jamal Bhuiyan", employeeId = "A11002912", whitelistingNumber = "01930119876", servingMa = "01930198765"),
        submittedAt = "2026-07-13T14:30:00+06:00",
        canReview = true,
        rejectionCount = 2,
    ),
)

// :app's ComposeFormAppTheme forces light-only at runtime (that's how this screen actually
// renders in the real app), but this feature module can't depend on :app - that dependency would
// run backwards, since :app assembles feature modules like this one, not the other way around.
// Uses :designsystem's own ComposeFormTheme directly instead, with both Light/Dark variants.
@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun AcquisitionApprovalListScreenPreview() {
    ComposeFormTheme {
        AcquisitionApprovalListContent(
            state = AcquisitionApprovalListState(isLoading = false, items = PreviewItems),
            onBack = {},
            onReview = {},
            onAction = {},
        )
    }
}

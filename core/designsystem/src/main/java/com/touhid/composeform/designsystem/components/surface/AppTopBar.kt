package com.touhid.composeform.designsystem.components.surface

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.touhid.composeform.designsystem.components.icon.AppIconButton
import com.touhid.composeform.designsystem.components.text.AppText
import com.touhid.composeform.designsystem.theme.AppColors
import com.touhid.composeform.designsystem.theme.AppTextStyle

data class AppTopBarAction(
    val icon: ImageVector,
    val contentDescription: String,
    val onClick: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: ImageVector? = null,
    navigationIconContentDescription: String = "Navigate back",
    onNavigationClick: () -> Unit = {},
    actions: List<AppTopBarAction> = emptyList(),
    scrollBehavior: AppTopBarScrollBehavior? = null,
) {
    TopAppBar(
        modifier = modifier,
        title = { AppText(text = title, style = AppTextStyle.Title, color = AppColors.TextStrong) },
        navigationIcon = {
            navigationIcon?.let {
                AppIconButton(
                    icon = it,
                    contentDescription = navigationIconContentDescription,
                    onClick = onNavigationClick,
                )
            }
        },
        actions = {
            actions.forEach { action ->
                AppIconButton(
                    icon = action.icon,
                    contentDescription = action.contentDescription,
                    onClick = action.onClick,
                )
            }
        },
        scrollBehavior = scrollBehavior?.scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = AppColors.Surface,
            scrolledContainerColor = AppColors.Surface,
            navigationIconContentColor = AppColors.TextStrong,
            titleContentColor = AppColors.TextStrong,
            actionIconContentColor = AppColors.TextStrong,
        ),
    )
}

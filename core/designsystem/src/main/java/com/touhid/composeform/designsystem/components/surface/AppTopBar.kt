package com.touhid.composeform.designsystem.components.surface

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.touhid.composeform.designsystem.components.icon.AppIconButton
import com.touhid.composeform.designsystem.components.text.AppTextFontStyle
import com.touhid.composeform.designsystem.components.text.StyledText
import com.touhid.composeform.designsystem.theme.AppColorsNew
import com.touhid.composeform.designsystem.theme.AppTextStyleNew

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
    titleFontStyle: AppTextFontStyle = AppTextFontStyle(),
    navigationIcon: ImageVector? = null,
    navigationIconContentDescription: String = "Navigate back",
    onNavigationClick: () -> Unit = {},
    actions: List<AppTopBarAction> = emptyList(),
    scrollBehavior: AppTopBarScrollBehavior? = null,
) {
    TopAppBar(
        modifier = modifier,
        title = { StyledText(text = title, style = AppTextStyleNew.Title, color = AppColorsNew.TextStrong, fontStyle = titleFontStyle) },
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
            containerColor = AppColorsNew.Surface,
            scrolledContainerColor = AppColorsNew.Surface,
            navigationIconContentColor = AppColorsNew.TextStrong,
            titleContentColor = AppColorsNew.TextStrong,
            actionIconContentColor = AppColorsNew.TextStrong,
        ),
    )
}

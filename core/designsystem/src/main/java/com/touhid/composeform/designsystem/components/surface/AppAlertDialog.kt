package com.touhid.composeform.designsystem.components.surface

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.DialogProperties
import com.touhid.composeform.designsystem.components.button.AppButtonStyle
import com.touhid.composeform.designsystem.components.text.AppText
import com.touhid.composeform.designsystem.theme.AppColors
import com.touhid.composeform.designsystem.theme.AppShape
import com.touhid.composeform.designsystem.theme.AppTextStyle

// A plain confirm/alert dialog (title + message + confirm/optional dismiss actions) - distinct
// from AppProgressDialog (spinner-only, no actions) and AppBottomSheet (arbitrary content).
// Wraps Material3's AlertDialog with a narrowed API: plain strings instead of composable slots,
// and AppButtonStyle for the confirm action's tone (e.g. Danger for a destructive "Delete")
// instead of raw ButtonColors.
//
// dismissText is optional: leave it null for an acknowledge-only alert with a single "OK"-style
// action. onDismissRequest fires on back press / outside tap (when dismissible) and is also what
// the dismiss action calls by default, so most callers only have one "closed without confirming"
// path to handle. Pass onDismissClick when the dismiss button is a real second choice rather than
// a cancel (e.g. "Save for later" next to "Upload now"), so backing out stays distinct from it.
// Showing/hiding is the caller's state (`if (showDialog) AppAlertDialog(...)`), same as Material3.
@Composable
fun AppAlertDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    dismissText: String? = null,
    confirmButtonType: AppButtonStyle = AppButtonStyle.Primary,
    // false blocks back press / outside tap, e.g. while a decision must be made explicitly.
    dismissible: Boolean = true,
    onDismissClick: (() -> Unit)? = null,
) {
    val confirmColor = when (confirmButtonType) {
        AppButtonStyle.Primary -> AppColors.Brand
        AppButtonStyle.Success -> AppColors.SuccessText
        AppButtonStyle.Danger -> AppColors.Error
    }
    val dismissButton: (@Composable () -> Unit)? = dismissText?.let { text ->
        {
            TextButton(
                onClick = onDismissClick ?: onDismissRequest,
                colors = ButtonDefaults.textButtonColors(contentColor = AppColors.TextSecondary),
            ) {
                AppText(text = text, style = AppTextStyle.BodyBold)
            }
        }
    }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        properties = DialogProperties(dismissOnBackPress = dismissible, dismissOnClickOutside = dismissible),
        title = { AppText(text = title, style = AppTextStyle.Heading, color = AppColors.TextStrong) },
        text = { AppText(text = message, style = AppTextStyle.Body, color = AppColors.TextSecondary) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = confirmColor,
                ),
            ) {
                AppText(text = confirmText, style = AppTextStyle.BodyBold)
            }
        },
        dismissButton = dismissButton,
        shape = AppShape.XL,
        containerColor = AppColors.Surface,
    )
}

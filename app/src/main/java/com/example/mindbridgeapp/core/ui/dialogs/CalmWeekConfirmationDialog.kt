package com.example.mindbridgeapp.core.ui.dialogs

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun CalmWeekConfirmationDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    confirmText: String = "Confirm",
    dismissText: String = "Cancel"
) {
    CalmWeekAlertDialog(
        title = title,
        message = message,
        onDismissRequest = onDismiss,
        confirmButtonText = confirmText,
        onConfirm = onConfirm,
        dismissButtonText = dismissText,
        onDismiss = onDismiss,
        modifier = modifier
    )
}

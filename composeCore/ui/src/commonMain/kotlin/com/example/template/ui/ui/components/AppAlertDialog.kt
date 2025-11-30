package com.example.template.ui.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun AppAlertDialog(
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
    modifier: Modifier = Modifier,
    title: String,
    text: String,
    confirmButtonText: String = "OK",
) {
    AlertDialog(
        modifier = modifier,
        title = {
            AppText(text = title)
        },
        text = {
            AppText(text = text)
        },
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirmation()
                }
            ) {
                AppText(confirmButtonText)
            }
        }
    )
}

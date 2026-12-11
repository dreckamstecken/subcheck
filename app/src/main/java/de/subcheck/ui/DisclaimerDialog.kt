package de.subcheck.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import de.subcheck.R

@Composable
fun DisclaimerDialog(onDismiss: () -> Unit, onNeverShow: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.disclaimer_title)) },
        text = { Text(stringResource(R.string.disclaimer_text)) },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.disclaimer_ok)) } },
        dismissButton = {
            TextButton(onClick = onNeverShow) { Text(stringResource(R.string.disclaimer_never_show)) }
        },
    )
}

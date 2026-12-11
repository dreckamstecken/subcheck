package de.subcheck.ui

import android.content.Context
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import de.subcheck.R

@Composable
fun DisclaimerDialog(localized: Context, onDismiss: () -> Unit, onNeverShow: () -> Unit) {
    val res = localized.resources
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(res.getString(R.string.disclaimer_title)) },
        text = { Text(res.getString(R.string.disclaimer_text)) },
        confirmButton = { TextButton(onClick = onDismiss) { Text(res.getString(R.string.disclaimer_ok)) } },
        dismissButton = {
            TextButton(onClick = onNeverShow) { Text(res.getString(R.string.disclaimer_never_show)) }
        },
    )
}
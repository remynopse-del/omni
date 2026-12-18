package com.omni.assistant.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.omni.assistant.agent.ActionApprovalPrompt

/**
 * Explicit review surface for a pending consequential action.
 * This composable is presentation-only: callers must validate the one-shot
 * approval ticket and re-read Accessibility state before executing anything.
 */
@Composable
fun ActionApprovalDialog(
    prompt: ActionApprovalPrompt,
    onApprove: (ticketId: String) -> Unit,
    onCancel: (ticketId: String) -> Unit,
) {
    AlertDialog(
        onDismissRequest = { onCancel(prompt.ticketId) },
        title = {
            Text(
                text = "Review action before continuing",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(prompt.actionTitle, style = MaterialTheme.typography.titleMedium)
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("App", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(prompt.appPackage, style = MaterialTheme.typography.bodyMedium)
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Target", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(prompt.targetDescription, style = MaterialTheme.typography.bodyMedium)
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("What will happen", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(prompt.consequenceDescription, style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Only approve if the app, target, and exact details are correct. If anything changed, cancel and review the phone manually.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onApprove(prompt.ticketId) }) { Text("Approve this action") }
        },
        dismissButton = {
            TextButton(onClick = { onCancel(prompt.ticketId) }) { Text("Cancel") }
        },
    )
}
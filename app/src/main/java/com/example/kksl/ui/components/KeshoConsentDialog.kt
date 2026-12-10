package com.example.kksl.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kksl.ui.theme.EmeraldContainer
import com.example.kksl.ui.theme.EmeraldOnContainer
import com.example.kksl.ui.theme.EmeraldPrimary
import com.example.kksl.ui.theme.TextDark
import com.example.kksl.ui.theme.TextMuted

data class ConsentDetails(
    val title: String,
    val amount: Double,
    val providerName: String = "Safaricom M-Pesa Daraja API (CBK Regulated Paybill 400200)",
    val holdingLocation: String = "Kesho Vault Account",
    val isHardRestricted: Boolean = true,
    val durationText: String = "Locked until release condition fulfilled",
    val applicableFeesText: String = "KES 0 (Zero M-Pesa Deposit Fee)",
    val releaseConditionText: String = "Date maturity or user-defined goal completion",
    val earlyReleasePolicy: String = "Emergency early release requires PIN & 24-hour cooling-off period",
    val failedTransferConsequence: String = "If M-Pesa STK Push times out, no funds are deducted from your balance",
    val essentialFundsProtection: String = "Essential living budget (KES 12,000) is preserved and un-restricted"
)

@Composable
fun KeshoConsentDialog(
    details: ConsentDetails,
    onDismiss: () -> Unit,
    onApproved: () -> Unit
) {
    var isConsentChecked by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = "User Protection & Consent",
                tint = EmeraldPrimary,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = "🛡️ Informed Consent & Protection",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Please review the full terms of this financial action before giving explicit consent.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = EmeraldContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "📌 Action: ${details.title}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = EmeraldOnContainer)
                        )
                        Text(
                            text = "💵 Exact Amount: KES ${details.amount.toInt()}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, color = EmeraldPrimary)
                        )
                        Text(
                            text = "🏦 Provider: ${details.providerName}",
                            style = MaterialTheme.typography.labelSmall.copy(color = EmeraldOnContainer)
                        )
                        Text(
                            text = "📍 Holding Location: ${details.holdingLocation}",
                            style = MaterialTheme.typography.labelSmall.copy(color = EmeraldOnContainer)
                        )
                        Text(
                            text = "🔒 Restriction Status: ${if (details.isHardRestricted) "Hard Fund Restriction (Locked)" else "Application-Level Tracked"}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = EmeraldOnContainer)
                        )
                        Text(
                            text = "⏳ Duration: ${details.durationText}",
                            style = MaterialTheme.typography.labelSmall.copy(color = EmeraldOnContainer)
                        )
                        Text(
                            text = "⚡ Applicable Fees: ${details.applicableFeesText}",
                            style = MaterialTheme.typography.labelSmall.copy(color = EmeraldOnContainer)
                        )
                        Text(
                            text = "🔓 Early Release: ${details.earlyReleasePolicy}",
                            style = MaterialTheme.typography.labelSmall.copy(color = EmeraldOnContainer)
                        )
                        Text(
                            text = "⚠️ Failed Transfer Consequence: ${details.failedTransferConsequence}",
                            style = MaterialTheme.typography.labelSmall.copy(color = EmeraldOnContainer)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = details.essentialFundsProtection,
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                    )
                }

                // Explicit Informed Consent Checkbox
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isConsentChecked,
                        onCheckedChange = { isConsentChecked = it },
                        colors = CheckboxDefaults.colors(checkedColor = EmeraldPrimary)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "I have reviewed these terms and explicitly consent to authorize this financial action.",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = TextDark)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isConsentChecked) {
                        onApproved()
                    }
                },
                enabled = isConsentChecked,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Text("Confirm Consent & Proceed")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

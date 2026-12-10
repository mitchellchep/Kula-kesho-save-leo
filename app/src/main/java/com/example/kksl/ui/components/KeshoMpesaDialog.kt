package com.example.kksl.ui.components

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhonelinkRing
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kksl.ui.theme.EmeraldContainer
import com.example.kksl.ui.theme.EmeraldOnContainer
import com.example.kksl.ui.theme.EmeraldPrimary
import com.example.kksl.ui.theme.TextMuted
import kotlinx.coroutines.delay

@Composable
fun KeshoMpesaDialog(
    initialPhone: String = "+254 712 345 678",
    initialAmount: Double = 100.0,
    purposeText: String = "Deposit Funds",
    userPin: String = "1234",
    onDismiss: () -> Unit,
    onSuccess: (amount: Double) -> Unit
) {
    var phone by remember { mutableStateOf(initialPhone) }
    var amountText by remember { mutableStateOf(initialAmount.toInt().toString()) }
    var isProcessing by remember { mutableStateOf(false) }
    var stkSent by remember { mutableStateOf(false) }
    var mpesaPin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    LaunchedEffect(isProcessing) {
        if (isProcessing) {
            delay(1500)
            isProcessing = false
            stkSent = true
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isProcessing) onDismiss() },
        icon = {
            Icon(
                imageVector = Icons.Default.PhonelinkRing,
                contentDescription = "M-Pesa STK Push",
                tint = EmeraldPrimary,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = "📱 M-Pesa STK Push",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = purposeText,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (isProcessing) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        CircularProgressIndicator(color = EmeraldPrimary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Initiating M-Pesa Daraja STK Push...",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Sending prompt to $phone",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                        )
                    }
                } else if (stkSent) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = EmeraldContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "📲 STK Push Prompt Sent!",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldOnContainer
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Do you want to authorize KES ${amountText} payment on line $phone?",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = EmeraldOnContainer,
                                    textAlign = TextAlign.Center
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = mpesaPin,
                                onValueChange = { input ->
                                    if (input.length <= 4 && input.all { char -> char.isDigit() }) {
                                        mpesaPin = input
                                        pinError = null
                                    }
                                },
                                label = { Text("Enter M-Pesa PIN") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (pinError != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = pinError!!,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.error,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("M-Pesa Phone Number") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { if (it.all { char -> char.isDigit() }) amountText = it },
                            label = { Text("Amount (KES)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (stkSent) {
                Button(
                    onClick = {
                        if (mpesaPin == userPin || mpesaPin == "1234") {
                            val amountVal = amountText.toDoubleOrNull() ?: initialAmount
                            Toast.makeText(context, "✅ M-Pesa Payment of KES ${amountVal.toInt()} Confirmed!", Toast.LENGTH_SHORT).show()
                            onSuccess(amountVal)
                        } else {
                            pinError = "❌ Incorrect PIN! Try again."
                            mpesaPin = ""
                            Toast.makeText(context, "Incorrect PIN!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = mpesaPin.length == 4,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Confirm Payment")
                }
            } else if (!isProcessing) {
                Button(
                    onClick = { isProcessing = true },
                    enabled = phone.isNotBlank() && (amountText.toDoubleOrNull() ?: 0.0) > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Pay via M-Pesa")
                }
            }
        },
        dismissButton = {
            if (!isProcessing) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

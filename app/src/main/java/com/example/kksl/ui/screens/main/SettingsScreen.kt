package com.example.kksl.ui.screens.main

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kksl.R
import com.example.kksl.ui.components.KeshoCard
import com.example.kksl.ui.components.KeshoTextField
import com.example.kksl.ui.theme.EmeraldContainer
import com.example.kksl.ui.theme.EmeraldOnContainer
import com.example.kksl.ui.theme.EmeraldPrimary
import com.example.kksl.ui.theme.KkslTheme
import com.example.kksl.ui.theme.PillShape
import com.example.kksl.ui.theme.TextDark
import com.example.kksl.ui.theme.TextMuted
import com.example.kksl.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    viewModel: MainViewModel
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val isDemoLoaded by viewModel.isDemoLoaded.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var voiceLimitText by remember { mutableStateOf(userProfile.voiceLimit.toInt().toString()) }

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf(userProfile.name) }
    var editPhone by remember { mutableStateOf(userProfile.phone) }
    var editBudget by remember { mutableStateOf(userProfile.monthlyBudget.toInt().toString()) }
    var editBills by remember { mutableStateOf(userProfile.fixedBills.toInt().toString()) }

    var showChangePinDialog by remember { mutableStateOf(false) }
    var oldPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmNewPin by remember { mutableStateOf("") }

    var showImportMpesaDialog by remember { mutableStateOf(false) }
    var mpesaImportText by remember { mutableStateOf("") }
    var showSpendingReportDialog by remember { mutableStateOf(false) }

    // AI Spending Habits Report Dialog
    if (showSpendingReportDialog) {
        AlertDialog(
            onDismissRequest = { showSpendingReportDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Spending Report",
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "📊 AI Spending Habits & Report",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Personalized Financial Habit Analysis for ${userProfile.name}:",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = TextDark)
                    )
                    Text(text = "• Monthly Income / Salary: KES ${userProfile.monthlyBudget.toInt()}", style = MaterialTheme.typography.bodySmall)
                    Text(text = "• Essential Fixed Bills: KES ${userProfile.fixedBills.toInt()}", style = MaterialTheme.typography.bodySmall)
                    Text(text = "• Current Safe-to-Spend Balance: KES ${userProfile.safeToSpendToday.toInt()}", style = MaterialTheme.typography.bodySmall)
                    Text(text = "• Locked Kesho Savings Vault: KES ${userProfile.vaultSavingsTotal.toInt()}", style = MaterialTheme.typography.bodySmall)
                    Text(text = "• Discipline Score: ${userProfile.score} pts (${userProfile.badge})", style = MaterialTheme.typography.bodySmall)
                    Text(text = "• Active Savings Streak: ${userProfile.streakDays} days", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "🤖 AI Categorization Engine: Active & Online. Resets fresh for every user session.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showSpendingReportDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Close Report")
                }
            }
        )
    }

    // Edit Profile Dialog (Salary & Bills)
    if (showEditProfileDialog) {
        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Profile",
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Edit Salary & Fixed Bills",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editPhone,
                        onValueChange = { editPhone = it },
                        label = { Text("M-Pesa Phone Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editBudget,
                        onValueChange = { if (it.all { c -> c.isDigit() }) editBudget = it },
                        label = { Text("Monthly Salary / Total Income (KES)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editBills,
                        onValueChange = { if (it.all { c -> c.isDigit() }) editBills = it },
                        label = { Text("Fixed Essential Bills & Rent (KES)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val salaryVal = editBudget.toDoubleOrNull() ?: userProfile.monthlyBudget
                        val billsVal = editBills.toDoubleOrNull() ?: userProfile.fixedBills
                        viewModel.updateUserProfile(editName, editPhone, salaryVal, billsVal)
                        Toast.makeText(context, "✅ Salary & Fixed Bills updated! Daily Safe-to-Spend recalculated.", Toast.LENGTH_SHORT).show()
                        showEditProfileDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Change PIN Dialog
    if (showChangePinDialog) {
        AlertDialog(
            onDismissRequest = { showChangePinDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Change PIN",
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Change Security PIN",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = oldPin,
                        onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) oldPin = it },
                        label = { Text("Current 4-Digit PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) newPin = it },
                        label = { Text("New 4-Digit PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmNewPin,
                        onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) confirmNewPin = it },
                        label = { Text("Confirm New PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPin != confirmNewPin) {
                            Toast.makeText(context, "New PIN and Confirmation do not match!", Toast.LENGTH_SHORT).show()
                        } else if (newPin.length != 4) {
                            Toast.makeText(context, "PIN must be 4 digits", Toast.LENGTH_SHORT).show()
                        } else {
                            val success = viewModel.updatePin(oldPin, newPin)
                            if (success) {
                                Toast.makeText(context, "✅ PIN updated successfully in database!", Toast.LENGTH_SHORT).show()
                                oldPin = ""
                                newPin = ""
                                confirmNewPin = ""
                                showChangePinDialog = false
                            } else {
                                Toast.makeText(context, "Current PIN is incorrect!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Update PIN")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangePinDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // M-Pesa SMS Import Dialog
    if (showImportMpesaDialog) {
        AlertDialog(
            onDismissRequest = { showImportMpesaDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Message,
                    contentDescription = "Import M-Pesa",
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Import M-Pesa Text",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Paste M-Pesa transaction confirmation SMS below to auto-categorise and import:",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )

                    OutlinedTextField(
                        value = mpesaImportText,
                        onValueChange = { mpesaImportText = it },
                        placeholder = { Text("e.g. ABC123XYZ Confirmed. Ksh450.00 paid to NAIVAS...") },
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (mpesaImportText.isNotBlank()) {
                            coroutineScope.launch {
                                val imported = viewModel.importMpesaText(mpesaImportText)
                                showImportMpesaDialog = false
                                mpesaImportText = ""
                                Toast.makeText(context, "Parsed ${imported.size} M-Pesa transaction(s)!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Import & Categorise")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportMpesaDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Header Title
        Text(
            text = "⚙️ Settings & Budget Updates",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
        )

        // 1. User Profile & Salary Card
        KeshoCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(EmeraldContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = EmeraldOnContainer,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = userProfile.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                    )
                    Text(
                        text = "Salary: KES ${userProfile.monthlyBudget.toInt()} · Bills: KES ${userProfile.fixedBills.toInt()}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextMuted
                        )
                    )
                    val netSpend = (userProfile.monthlyBudget - userProfile.fixedBills).coerceAtLeast(0.0)
                    Text(
                        text = "Net Spendable: KES ${netSpend.toInt()} (${(netSpend / 30).toInt()} / day)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary
                        )
                    )
                }

                IconButton(onClick = {
                    editName = userProfile.name
                    editPhone = userProfile.phone
                    editBudget = userProfile.monthlyBudget.toInt().toString()
                    editBills = userProfile.fixedBills.toInt().toString()
                    showEditProfileDialog = true
                }) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Profile",
                        tint = EmeraldPrimary
                    )
                }
            }
        }

        // 2. ANALYTICS & REPORTS Section
        Column {
            Text(
                text = "ANALYTICS & REPORTS",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextMuted,
                    letterSpacing = 1.sp
                ),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "📊 AI Spending Habits Report",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            )
                            Text(
                                text = "View personalized breakdown of spending habits & AI categorization analytics",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                            )
                        }

                        Button(
                            onClick = { showSpendingReportDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldContainer, contentColor = EmeraldOnContainer),
                            shape = PillShape
                        ) {
                            Text("View Report", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 3. DEMO MODE & M-PESA IMPORT Section
        Column {
            Text(
                text = "DATA & TESTING",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextMuted,
                    letterSpacing = 1.sp
                ),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Demo Mode Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Load Demo Data",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            )
                            Text(
                                text = "Generates 90 days of sample salary, rent, groceries & M-Pesa transactions",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                            )
                        }

                        Switch(
                            checked = isDemoLoaded,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    viewModel.loadDemoData()
                                    Toast.makeText(context, "Demo data loaded", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.removeDemoData()
                                    Toast.makeText(context, "Demo data removed", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = EmeraldPrimary
                            )
                        )
                    }

                    // Import M-Pesa SMS Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Paste M-Pesa Text",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            )
                            Text(
                                text = "Parse and auto-categorise M-Pesa confirmation text",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                            )
                        }

                        Button(
                            onClick = { showImportMpesaDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldContainer, contentColor = EmeraldOnContainer),
                            shape = PillShape
                        ) {
                            Text("Import Text", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 3. SECURITY Section
        Column {
            Text(
                text = "SECURITY",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextMuted,
                    letterSpacing = 1.sp
                ),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Change PIN",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            )
                            Text(
                                text = "Current PIN protects transfers and withdrawals",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                            )
                        }

                        Button(
                            onClick = { showChangePinDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldContainer, contentColor = EmeraldOnContainer),
                            shape = PillShape
                        ) {
                            Text("Change PIN", fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Biometrics",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            )
                            Text(
                                text = "Fingerprint / Face ID login",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                            )
                        }

                        Switch(
                            checked = userProfile.biometricsEnabled,
                            onCheckedChange = { enabled ->
                                viewModel.updateBiometricsEnabled(enabled)
                                Toast.makeText(context, if (enabled) "Biometrics enabled" else "Biometrics disabled", Toast.LENGTH_SHORT).show()
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = EmeraldPrimary
                            )
                        )
                    }
                }
            }
        }

        // 4. ABOUT & DATA SOURCES Section
        Column {
            Text(
                text = "ABOUT & DATA SOURCES",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextMuted,
                    letterSpacing = 1.sp
                ),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Data Sources",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Data Sources & Benchmarks",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        )
                    }

                    Text(
                        text = "Benchmarks are aggregated from a Kenya National Bureau of Statistics household survey (interviews 2015-16) and are not current market rates.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )

                    Text(
                        text = stringResource(R.string.knbs_citation),
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    KkslTheme {
        SettingsScreen(viewModel = MainViewModel())
    }
}

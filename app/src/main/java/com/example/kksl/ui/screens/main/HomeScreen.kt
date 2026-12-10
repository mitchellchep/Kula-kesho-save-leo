package com.example.kksl.ui.screens.main

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kksl.data.model.json.BenchmarkQuartiles
import com.example.kksl.data.repository.RentBenchmarkResult
import com.example.kksl.ui.components.KeshoCard
import com.example.kksl.ui.components.KeshoChip
import com.example.kksl.ui.components.KeshoMpesaDialog
import com.example.kksl.ui.components.KeshoPrimaryButton
import com.example.kksl.ui.theme.EmeraldContainer
import com.example.kksl.ui.theme.EmeraldOnContainer
import com.example.kksl.ui.theme.EmeraldPrimary
import com.example.kksl.ui.theme.KkslTheme
import com.example.kksl.ui.theme.PillShape
import com.example.kksl.ui.theme.TextDark
import com.example.kksl.ui.theme.TextMuted
import com.example.kksl.ui.theme.WarningAlertBg
import com.example.kksl.ui.theme.WarningAlertIcon
import com.example.kksl.ui.theme.WarningAlertText
import com.example.kksl.ui.viewmodel.MainViewModel
import java.util.Calendar
import kotlin.math.ceil

fun getGreetingText(name: String): String {
    val firstName = name.trim().split(" ").firstOrNull()?.ifBlank { "Saver" } ?: "Saver"
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "Good morning, $firstName 👋"
        in 12..16 -> "Good afternoon, $firstName 👋"
        in 17..20 -> "Good evening, $firstName 👋"
        else -> "Good night, $firstName 🌙"
    }
}

@Composable
fun HomeScreen(
    viewModel: MainViewModel
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val upcomingBill by viewModel.upcomingBill.collectAsState()
    val microChallenge by viewModel.microChallenge.collectAsState()
    val achievements by viewModel.achievements.collectAsState()
    val spareChange by viewModel.spareChange.collectAsState()
    val predictedCategory by viewModel.predictedCategory.collectAsState()
    val context = LocalContext.current

    val netSpendable = (userProfile.monthlyBudget - userProfile.fixedBills).coerceAtLeast(0.0)
    val dailyLimit = netSpendable / 30.0
    val isOverspent = userProfile.todayExpensesTotal > dailyLimit

    // State for Quick Name Edit Dialog
    var showEditNameDialog by remember { mutableStateOf(false) }
    var editNameText by remember { mutableStateOf(userProfile.name) }

    // State for M-Pesa Deposit Dialog
    var showMpesaDepositDialog by remember { mutableStateOf(false) }
    var mpesaDepositPurpose by remember { mutableStateOf("Initial App Deposit") }
    var mpesaDepositAmountText by remember { mutableStateOf("200") }

    // State for Income Allocation Wizard Dialog
    var showIncomeAllocationDialog by remember { mutableStateOf(false) }
    var totalIncomeText by remember { mutableStateOf(userProfile.monthlyBudget.toInt().toString()) }
    var billsAllocationText by remember { mutableStateOf(userProfile.fixedBills.toInt().toString()) }
    var vaultAllocationText by remember { mutableStateOf("4000") }
    var kplcSpendText by remember { mutableStateOf("") }
    var showIncomeMpesaPrompt by remember { mutableStateOf(false) }

    // County Benchmark States
    var selectedCounty by remember { mutableStateOf("Nairobi City") }
    var countiesList by remember { mutableStateOf<List<String>>(emptyList()) }
    var countyDropdownExpanded by remember { mutableStateOf(false) }
    var rentResult by remember { mutableStateOf<RentBenchmarkResult?>(null) }
    var payTvResult by remember { mutableStateOf<BenchmarkQuartiles?>(null) }

    // State for Expense Logging Dialog
    var showLogExpenseDialog by remember { mutableStateOf(false) }
    var expenseTitleText by remember { mutableStateOf("Lunch at KFC") }
    var expenseAmountText by remember { mutableStateOf("150") }

    // State for Micro-Challenge M-Pesa STK Dialog
    var showMicroChallengeMpesaDialog by remember { mutableStateOf(false) }

    // State for Spare Change Store Purchase Simulator Dialog
    var showSpareChangeSimDialog by remember { mutableStateOf(false) }
    var storeMerchantName by remember { mutableStateOf("Naivas Supermarket") }
    var storeBillAmountText by remember { mutableStateOf("370") }

    // State for Locked Vault Access Dialog
    var showVaultAccessDialog by remember { mutableStateOf(false) }
    var showSpareChangeMpesaPrompt by remember { mutableStateOf(false) }

    LaunchedEffect(showIncomeAllocationDialog) {
        if (showIncomeAllocationDialog) {
            countiesList = viewModel.getAllCounties()
        }
    }

    LaunchedEffect(selectedCounty, showIncomeAllocationDialog) {
        if (showIncomeAllocationDialog) {
            rentResult = viewModel.rentFor(selectedCounty, "urban")
            payTvResult = viewModel.getPayTv("urban")
        }
    }

    // Quick Name Edit Dialog
    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Name",
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "✏️ Change Display Name",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Enter your preferred name so Kula Kesho greets you in real time!",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )

                    OutlinedTextField(
                        value = editNameText,
                        onValueChange = { editNameText = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editNameText.isNotBlank()) {
                            viewModel.updateUserProfile(editNameText.trim(), userProfile.phone, userProfile.monthlyBudget)
                            showEditNameDialog = false
                            Toast.makeText(context, "✅ Display name updated to ${editNameText.trim()}!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Update Name")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 0. Income Allocation Wizard Dialog
    if (showIncomeAllocationDialog) {
        val totalInc = totalIncomeText.toDoubleOrNull() ?: 0.0
        val billsAlloc = billsAllocationText.toDoubleOrNull() ?: 0.0
        val vaultAlloc = vaultAllocationText.toDoubleOrNull() ?: 0.0
        val totalAllocated = billsAlloc + vaultAlloc
        val remainingSafe = (totalInc - totalAllocated).coerceAtLeast(0.0)

        AlertDialog(
            onDismissRequest = { showIncomeAllocationDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                    contentDescription = "Income Allocation",
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "💸 Salary & Income Allocation",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "When you receive income, allocate planned portions to Essential Bills and Kesho Vault. The remaining amount becomes your daily Safe-to-Spend balance!",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )

                    // County Picker
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedCounty,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Select Your County for Rent Benchmarks") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { countyDropdownExpanded = true }
                        )
                        DropdownMenu(
                            expanded = countyDropdownExpanded,
                            onDismissRequest = { countyDropdownExpanded = false }
                        ) {
                            countiesList.forEach { countyName ->
                                DropdownMenuItem(
                                    text = { Text(countyName) },
                                    onClick = {
                                        selectedCounty = countyName
                                        countyDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Informational Rent Hint Card
                    rentResult?.let { res ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = EmeraldContainer),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "💡 Typical renters in $selectedCounty: KSh ${res.quartiles.p25.toInt()}-KSh ${res.quartiles.p75.toInt()} (median KSh ${res.quartiles.median.toInt()})",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = EmeraldOnContainer)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Note: Household interviews 2015-16 — about 10 years old, NOT inflation-adjusted; current rents likely higher.",
                                    style = MaterialTheme.typography.labelSmall.copy(color = EmeraldOnContainer.copy(alpha = 0.8f))
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = totalIncomeText,
                        onValueChange = { if (it.all { c -> c.isDigit() }) totalIncomeText = it },
                        label = { Text("Total Income Received (KES)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = billsAllocationText,
                        onValueChange = { if (it.all { c -> c.isDigit() }) billsAllocationText = it },
                        label = { Text("Allocate to Bills & Rent (KES)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = kplcSpendText,
                        onValueChange = { if (it.all { c -> c.isDigit() }) kplcSpendText = it },
                        label = { Text("KPLC Token Spend (KES)") },
                        placeholder = { Text("Enter your usual KPLC spend") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    payTvResult?.let { tv ->
                        Text(
                            text = "💡 Typical Pay-TV package: KSh ${tv.p25.toInt()}-KSh ${tv.p75.toInt()}/mo (median KSh ${tv.median.toInt()})",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                        )
                    }

                    OutlinedTextField(
                        value = vaultAllocationText,
                        onValueChange = { if (it.all { c -> c.isDigit() }) vaultAllocationText = it },
                        label = { Text("Allocate to Kesho Savings Vault (KES)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = EmeraldContainer),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total Income Received:", style = MaterialTheme.typography.bodySmall.copy(color = EmeraldOnContainer))
                                Text("KES ${totalInc.toInt()}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = EmeraldOnContainer))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total Planned Allocations:", style = MaterialTheme.typography.bodySmall.copy(color = EmeraldOnContainer))
                                Text("KES ${totalAllocated.toInt()}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = EmeraldOnContainer))
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("🎯 Available Safe-To-Spend Wallet:", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = EmeraldPrimary))
                                Text("KES ${remainingSafe.toInt()}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, color = EmeraldPrimary))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (totalInc > 0 && totalAllocated <= totalInc) {
                            showIncomeAllocationDialog = false
                            showIncomeMpesaPrompt = true
                        } else {
                            Toast.makeText(context, "Allocations cannot exceed total income!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Authorize KES ${totalInc.toInt()} via M-Pesa STK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showIncomeAllocationDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showIncomeMpesaPrompt) {
        val totalInc = totalIncomeText.toDoubleOrNull() ?: 0.0
        val billsAlloc = billsAllocationText.toDoubleOrNull() ?: 0.0
        val vaultAlloc = vaultAllocationText.toDoubleOrNull() ?: 0.0
        val totalAllocated = billsAlloc + vaultAlloc
        val remainingSafe = (totalInc - totalAllocated).coerceAtLeast(0.0)

        KeshoMpesaDialog(
            initialPhone = userProfile.phone,
            initialAmount = totalInc,
            purposeText = "Income Deposit KES ${totalInc.toInt()}: KES ${billsAlloc.toInt()} Bills + KES ${vaultAlloc.toInt()} Vault + KES ${remainingSafe.toInt()} Wallet",
            userPin = userProfile.pin,
            onDismiss = { showIncomeMpesaPrompt = false },
            onSuccess = {
                viewModel.allocateIncome(totalInc, billsAlloc, vaultAlloc, "Salary / Payment")
                showIncomeMpesaPrompt = false
                Toast.makeText(
                    context,
                    "🎉 Income allocated! Reserved Bills +KES ${billsAlloc.toInt()}, Vault +KES ${vaultAlloc.toInt()}, Safe-to-Spend Wallet +KES ${remainingSafe.toInt()}!",
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    }

    // 1. General M-Pesa Deposit Dialog
    if (showMpesaDepositDialog) {
        val depositAmt = mpesaDepositAmountText.toDoubleOrNull() ?: 200.0
        KeshoMpesaDialog(
            initialPhone = userProfile.phone,
            initialAmount = depositAmt,
            purposeText = "Deposit to Kesho App Wallet ($mpesaDepositPurpose)",
            userPin = userProfile.pin,
            onDismiss = { showMpesaDepositDialog = false },
            onSuccess = { amount ->
                viewModel.depositFunds(amount, "M-Pesa STK Push")
                showMpesaDepositDialog = false
                Toast.makeText(context, "✅ KES ${amount.toInt()} deposited to Kesho App!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // 2. Daily Expense Logging Dialog
    if (showLogExpenseDialog) {
        AlertDialog(
            onDismissRequest = { showLogExpenseDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.EditNote,
                    contentDescription = "Log Expense",
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "✍️ Log Today's Spending",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Record an expense to update your daily safe-to-spend balance and build up spending statistics over time.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )

                    OutlinedTextField(
                        value = expenseTitleText,
                        onValueChange = { expenseTitleText = it },
                        label = { Text("Expense Description") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    LaunchedEffect(expenseTitleText) {
                        viewModel.classifyExpenseNote(expenseTitleText)
                    }

                    if (predictedCategory != null) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = EmeraldContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "🤖 AI Categorized: ${predictedCategory?.category}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldOnContainer
                                    )
                                )
                                if (predictedCategory?.confidence != null) {
                                    Text(
                                        text = "${((predictedCategory?.confidence ?: 0.0) * 100).toInt()}% Match",
                                        style = MaterialTheme.typography.labelSmall.copy(color = EmeraldOnContainer)
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = expenseAmountText,
                        onValueChange = { if (it.all { c -> c.isDigit() }) expenseAmountText = it },
                        label = { Text("Amount Spent (KES)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = expenseAmountText.toDoubleOrNull()
                        if (amount != null && amount > 0) {
                            viewModel.logExpense(amount, expenseTitleText)
                            showLogExpenseDialog = false
                            if (userProfile.todayExpensesTotal + amount > dailyLimit) {
                                Toast.makeText(context, "⚠️ Overspending Alert! Expense exceeds daily Safe-to-Spend limit!", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, "Logged KES ${amount.toInt()} spent on $expenseTitleText", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Log Expense")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogExpenseDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 3. Micro-Challenge M-Pesa STK Prompt Dialog
    if (showMicroChallengeMpesaDialog) {
        KeshoMpesaDialog(
            initialPhone = userProfile.phone,
            initialAmount = microChallenge.saveAmount,
            purposeText = "Micro-Challenge Savings: ${microChallenge.title}",
            userPin = userProfile.pin,
            onDismiss = { showMicroChallengeMpesaDialog = false },
            onSuccess = { amount ->
                viewModel.completeMicroChallenge(microChallenge.id)
                showMicroChallengeMpesaDialog = false
                Toast.makeText(
                    context,
                    "🎉 M-Pesa STK Authorized! Challenge completed! +15 Score & KES ${amount.toInt()} saved to Kesho Vault!",
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    }

    // 4. Spare Change Store Purchase Simulator Dialog
    if (showSpareChangeSimDialog) {
        val billAmt = storeBillAmountText.toDoubleOrNull() ?: 370.0
        val roundedTarget = if (billAmt % 100 == 0.0) billAmt + 100 else ceil(billAmt / 100) * 100
        val spareVal = (roundedTarget - billAmt).coerceAtLeast(0.0)

        AlertDialog(
            onDismissRequest = { showSpareChangeSimDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = "Store Purchase",
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "🛒 Supermarket / Store Purchase",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Simulate an M-Pesa paybill/till transaction at a store. Kesho automatically rounds up and saves the spare change into your app!",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )

                    OutlinedTextField(
                        value = storeMerchantName,
                        onValueChange = { storeMerchantName = it },
                        label = { Text("Store / Merchant Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = storeBillAmountText,
                        onValueChange = { if (it.all { c -> c.isDigit() }) storeBillAmountText = it },
                        label = { Text("Store Bill Amount (KES)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = EmeraldContainer),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Merchant Bill:", style = MaterialTheme.typography.bodySmall.copy(color = EmeraldOnContainer))
                                Text("KES ${billAmt.toInt()}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = EmeraldOnContainer))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("M-Pesa Charge Total:", style = MaterialTheme.typography.bodySmall.copy(color = EmeraldOnContainer))
                                Text("KES ${roundedTarget.toInt()}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = EmeraldOnContainer))
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("🪙 Auto-Saved to Kesho App:", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = EmeraldPrimary))
                                Text("KES ${spareVal.toInt()}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, color = EmeraldPrimary))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSpareChangeSimDialog = false
                        showSpareChangeMpesaPrompt = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Pay KES ${roundedTarget.toInt()} via M-Pesa STK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSpareChangeSimDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 5. Spare Change M-Pesa STK Prompt Dialog
    if (showSpareChangeMpesaPrompt) {
        val billAmt = storeBillAmountText.toDoubleOrNull() ?: 370.0
        val roundedTarget = if (billAmt % 100 == 0.0) billAmt + 100 else ceil(billAmt / 100) * 100
        val spareVal = (roundedTarget - billAmt).coerceAtLeast(0.0)

        KeshoMpesaDialog(
            initialPhone = userProfile.phone,
            initialAmount = roundedTarget,
            purposeText = "M-Pesa Store Payment: KES ${billAmt.toInt()} to $storeMerchantName + KES ${spareVal.toInt()} Spare Change to Kesho App",
            userPin = userProfile.pin,
            onDismiss = { showSpareChangeMpesaPrompt = false },
            onSuccess = {
                val success = viewModel.saveSpareChange(billAmt, spareVal, storeMerchantName)
                showSpareChangeMpesaPrompt = false
                if (success) {
                    Toast.makeText(
                        context,
                        "🛒 Paid KES ${billAmt.toInt()} to $storeMerchantName + KES ${spareVal.toInt()} saved to Vault! Total KES ${roundedTarget.toInt()} deducted from Safe-to-Spend.",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    Toast.makeText(context, "❌ Transaction failed: Amount exceeds today's Safe-to-Spend limit!", Toast.LENGTH_LONG).show()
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
        // Dynamic Time-of-Day User Greeting Header with Edit Name click trigger
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.clickable {
                    editNameText = userProfile.name
                    showEditNameDialog = true
                }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = getGreetingText(userProfile.name),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Name",
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = "Phone: ${userProfile.phone} · Score: ${userProfile.score} pts",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextMuted
                    )
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                KeshoChip(
                    text = "💸 Income",
                    backgroundColor = EmeraldContainer,
                    textColor = EmeraldOnContainer,
                    modifier = Modifier.clickable {
                        showIncomeAllocationDialog = true
                    }
                )
                KeshoChip(
                    text = "📱 Deposit",
                    backgroundColor = EmeraldContainer,
                    textColor = EmeraldOnContainer,
                    modifier = Modifier.clickable {
                        mpesaDepositPurpose = "Deposit Funds to Kesho Wallet"
                        mpesaDepositAmountText = "500"
                        showMpesaDepositDialog = true
                    }
                )
            }
        }

        // Overspending Warning Alert Banner
        if (isOverspent) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = WarningAlertBg)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Warning",
                        tint = WarningAlertIcon,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    Column {
                        Text(
                            text = "⚠️ Overspending Alert!",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = WarningAlertText
                            )
                        )
                        Text(
                            text = "Today's expenses (KES ${userProfile.todayExpensesTotal.toInt()}) exceed your daily limit (KES ${dailyLimit.toInt()}/day). Consider resisting impulse spend!",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = WarningAlertText.copy(alpha = 0.9f)
                            )
                        )
                    }
                }
            }
        }

        // 1. Safe To Spend Hero Card
        KeshoCard(
            backgroundColor = EmeraldContainer,
            borderColor = EmeraldPrimary.copy(alpha = 0.2f)
        ) {
            Text(
                text = "Safe-to-Spend Balance",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = EmeraldOnContainer,
                    fontWeight = FontWeight.Medium
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "KES ${userProfile.safeToSpendToday.toInt()}",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 36.sp,
                    color = EmeraldPrimary
                )
            )

            Text(
                text = "Daily Limit: KES ${dailyLimit.toInt()} / day (Salary: KES ${userProfile.monthlyBudget.toInt()} - Bills: KES ${userProfile.fixedBills.toInt()})",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = EmeraldOnContainer
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = { (userProfile.dailyBudgetUsedPercent / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = EmeraldPrimary,
                trackColor = EmeraldPrimary.copy(alpha = 0.2f),
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Today Expenses: KES ${userProfile.todayExpensesTotal.toInt()} · Net Spendable: KES ${netSpendable.toInt()}/month",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = EmeraldOnContainer,
                    fontWeight = FontWeight.Medium
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        showIncomeAllocationDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = PillShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Allocate Income", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                Button(
                    onClick = { showLogExpenseDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = TextDark),
                    shape = PillShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Log Expense", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // 2. Bills Due Alert Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(
                containerColor = WarningAlertBg
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Warning",
                    tint = WarningAlertIcon,
                    modifier = Modifier.padding(end = 12.dp)
                )
                Column {
                    Text(
                        text = "⚠️ ${upcomingBill.dueDaysText}",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = WarningAlertText
                        )
                    )
                    Text(
                        text = "${upcomingBill.title} · KES ${userProfile.fixedBills.toInt()} auto-reserved for you",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = WarningAlertText.copy(alpha = 0.9f)
                        )
                    )
                }
            }
        }

        // 3. Locked Kesho Vault & Savings Overview Card
        KeshoCard(
            backgroundColor = EmeraldContainer,
            modifier = Modifier.clickable { showVaultAccessDialog = true }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "🔒 Locked Kesho Savings Vault (Tap to Access)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = EmeraldOnContainer
                        )
                    )
                    Text(
                        text = "Protected from impulse spending",
                        style = MaterialTheme.typography.bodySmall.copy(color = EmeraldOnContainer)
                    )
                }

                Text(
                    text = "KES ${userProfile.vaultSavingsTotal.toInt()}",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldPrimary
                    )
                )
            }
        }

        // Vault Access / Unlock Dialog
        if (showVaultAccessDialog) {
            AlertDialog(
                onDismissRequest = { showVaultAccessDialog = false },
                title = {
                    Text(
                        text = "🔒 Access Locked Kesho Savings Vault",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Your Locked Kesho Savings Vault contains KES ${userProfile.vaultSavingsTotal.toInt()}.\n\nThese funds are protected from impulse spending. You can unlock and withdraw them back to your Safe-to-Spend Wallet at any time.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextDark)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val vaultAmt = userProfile.vaultSavingsTotal
                            if (vaultAmt > 0) {
                                val success = viewModel.unlockVault(vaultAmt)
                                if (success) {
                                    Toast.makeText(context, "✅ Successfully unlocked KES ${vaultAmt.toInt()} and transferred to Safe-to-Spend!", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                Toast.makeText(context, "No vault savings to unlock.", Toast.LENGTH_SHORT).show()
                            }
                            showVaultAccessDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                    ) {
                        Text("Unlock & Withdraw All (KES ${userProfile.vaultSavingsTotal.toInt()})")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showVaultAccessDialog = false }) {
                        Text("Close")
                    }
                }
            )
        }

        // 4. Micro-Challenge Card
        KeshoCard {
            Text(
                text = "🎯 Micro-Challenge",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${microChallenge.emoji} ${microChallenge.title}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = TextDark
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            KeshoPrimaryButton(
                text = "Resisted Impulse? Save KES ${microChallenge.saveAmount.toInt()} via M-Pesa",
                onClick = {
                    showMicroChallengeMpesaDialog = true
                }
            )
        }

        // 5. Your Achievements & Level Progress Bar
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🏆 Your Achievements",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                )

                Text(
                    text = "${userProfile.badge} · ${userProfile.score % 50}/50 XP",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            LinearProgressIndicator(
                progress = { ((userProfile.score % 50) / 50f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = EmeraldPrimary,
                trackColor = EmeraldContainer,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                achievements.forEach { achievement ->
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = if (achievement.isUnlocked) EmeraldContainer else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = achievement.emoji,
                                fontSize = 28.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = achievement.title,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            )
                            Text(
                                text = achievement.subtitle,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextMuted
                                )
                            )
                        }
                    }
                }
            }
        }

        // 6. Spare Change Saver Card
        KeshoCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "🪙 Spare Change Saver",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                    )
                    Text(
                        text = "Auto round-up store purchases to Kesho App",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextMuted
                        )
                    )
                }

                KeshoChip(
                    text = "🛒 Store Pay",
                    backgroundColor = EmeraldContainer,
                    textColor = EmeraldOnContainer,
                    modifier = Modifier.clickable {
                        showSpareChangeSimDialog = true
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showSpareChangeSimDialog = true },
                shape = PillShape,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = spareChange.merchant,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        )
                        Text(
                            text = "Spent KES ${spareChange.spentAmount.toInt()}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextMuted
                            )
                        )
                    }

                    Text(
                        text = "→",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = TextMuted
                        )
                    )

                    KeshoChip(
                        text = "+KES ${spareChange.autoSavedAmount.toInt()} Total Saved",
                        backgroundColor = EmeraldContainer,
                        textColor = EmeraldOnContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { showSpareChangeSimDialog = true },
                modifier = Modifier.fillMaxWidth(),
                shape = PillShape
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Simulate Supermarket Payment (e.g. KES 370)",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                )
            }
        }

        // 7. Financial Health & Discipline Insights Card
        KeshoCard {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Speed,
                    contentDescription = "Financial Health",
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "📊 Financial Discipline Score: 85/100",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextDark)
                    )
                    Text(
                        text = "Impulse Resistance Rate: 92% · Monthly Savings Velocity: +KES 15.4K/mo",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(110.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    KkslTheme {
        HomeScreen(viewModel = MainViewModel())
    }
}

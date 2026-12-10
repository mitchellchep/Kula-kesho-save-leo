package com.example.kksl.ui.screens.auth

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kksl.data.model.json.EnterpriseRow
import com.example.kksl.data.model.json.SocialGivingQuartiles
import com.example.kksl.ui.components.KeshoPrimaryButton
import com.example.kksl.ui.components.KeshoTextField
import com.example.kksl.ui.theme.EmeraldContainer
import com.example.kksl.ui.theme.EmeraldOnContainer
import com.example.kksl.ui.theme.EmeraldPrimary
import com.example.kksl.ui.theme.KkslTheme
import com.example.kksl.ui.theme.PillShape
import com.example.kksl.ui.theme.TextDark
import com.example.kksl.ui.theme.TextMuted
import com.example.kksl.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterPhoneScreen(
    viewModel: MainViewModel? = null,
    onNavigateBack: () -> Unit,
    onNavigateNext: () -> Unit
) {
    var fullName by remember { mutableStateOf(viewModel?.registrationName ?: "James Mwangi") }
    var phoneNumber by remember { mutableStateOf(viewModel?.registrationPhone ?: "") }
    var salaryText by remember { mutableStateOf(viewModel?.registrationSalary ?: "45000") }
    var billsText by remember { mutableStateOf(viewModel?.registrationBills ?: "12000") }

    var residenceType by remember { mutableStateOf("urban") }
    var isSelfEmployed by remember { mutableStateOf(false) }

    var selectedTrade by remember { mutableStateOf<EnterpriseRow?>(null) }
    var enterpriseRows by remember { mutableStateOf<List<EnterpriseRow>>(emptyList()) }
    var socialGiving by remember { mutableStateOf<SocialGivingQuartiles?>(null) }
    var harambeeOptIn by remember { mutableStateOf(false) }

    val salaryVal = salaryText.toDoubleOrNull() ?: 0.0
    val billsVal = billsText.toDoubleOrNull() ?: 0.0
    val netMonthly = (salaryVal - billsVal).coerceAtLeast(0.0)
    val dailyLimit = netMonthly / 30.0

    val isValid = fullName.isNotBlank() && phoneNumber.length == 9 && phoneNumber.all { it.isDigit() } && salaryVal > 0

    LaunchedEffect(residenceType) {
        if (viewModel != null) {
            socialGiving = viewModel.getSocialGiving(residenceType)
        }
    }

    LaunchedEffect(isSelfEmployed) {
        if (isSelfEmployed && viewModel != null) {
            enterpriseRows = viewModel.getEnterpriseRows()
            if (enterpriseRows.isNotEmpty() && selectedTrade == null) {
                selectedTrade = enterpriseRows.first()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "STEP 1 OF 3: PROFILE & BUDGET",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextMuted,
                            letterSpacing = 1.sp
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextDark
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Welcome! Setup Your Safe-to-Spend Budget",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                KeshoTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = "YOUR FULL NAME",
                    placeholder = "e.g. James Mwangi",
                    keyboardType = KeyboardType.Text
                )

                Spacer(modifier = Modifier.height(12.dp))

                KeshoTextField(
                    value = phoneNumber,
                    onValueChange = { newValue ->
                        if (newValue.length <= 9 && newValue.all { it.isDigit() }) {
                            phoneNumber = newValue
                        }
                    },
                    label = "M-PESA PHONE NUMBER",
                    prefixText = "🇰🇪 +254 ",
                    placeholder = "7XX XXX XXX",
                    keyboardType = KeyboardType.Number
                )

                Spacer(modifier = Modifier.height(12.dp))

                KeshoTextField(
                    value = salaryText,
                    onValueChange = { if (it.all { c -> c.isDigit() }) salaryText = it },
                    label = "MONTHLY SALARY / TOTAL INCOME (KES)",
                    prefixText = "KES ",
                    keyboardType = KeyboardType.Number
                )

                Spacer(modifier = Modifier.height(12.dp))

                KeshoTextField(
                    value = billsText,
                    onValueChange = { if (it.all { c -> c.isDigit() }) billsText = it },
                    label = "FIXED ESSENTIAL BILLS & RENT (KES)",
                    prefixText = "KES ",
                    keyboardType = KeyboardType.Number
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Calculated Safe-to-Spend Summary Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = EmeraldContainer),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "📊 Safe-to-Spend Calculation:",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = EmeraldOnContainer)
                        )
                        Text(
                            text = "• Salary (${salaryVal.toInt()}) - Fixed Bills (${billsVal.toInt()}) = Spendable KES ${netMonthly.toInt()}/month",
                            style = MaterialTheme.typography.bodySmall.copy(color = EmeraldOnContainer)
                        )
                        Text(
                            text = "🎯 Daily Safe-to-Spend Limit: KES ${dailyLimit.toInt()} / day",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, color = EmeraldPrimary)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Residence Type Selector
                Text(
                    text = "RESIDENCE AREA",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = TextMuted)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("urban" to "Urban 🏙️", "rural" to "Rural 🏞️").forEach { (type, label) ->
                        val isSelected = residenceType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(PillShape)
                                .background(if (isSelected) EmeraldPrimary else EmeraldContainer)
                                .clickable { residenceType = type }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else EmeraldOnContainer
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Harambee Opt-In Section
                val harambeeAmount = socialGiving?.medianMonthlyEquiv?.toInt() ?: 830
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = EmeraldContainer),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Harambee & Gifts Reserve",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = EmeraldOnContainer)
                            )
                            Text(
                                text = "Set aside KSh $harambeeAmount/month for harambee & gifts",
                                style = MaterialTheme.typography.bodySmall.copy(color = EmeraldOnContainer)
                            )
                        }

                        Switch(
                            checked = harambeeOptIn,
                            onCheckedChange = { harambeeOptIn = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = EmeraldPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Employment Type Switcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Are you self-employed?",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextDark)
                    )
                    Switch(
                        checked = isSelfEmployed,
                        onCheckedChange = { isSelfEmployed = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = EmeraldPrimary
                        )
                    )
                }

                // Self-Employed Trade Picker & Hint
                if (isSelfEmployed && enterpriseRows.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "SELECT YOUR TRADE:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = TextMuted)
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        enterpriseRows.forEach { row ->
                            val isSelected = selectedTrade?.trade == row.trade
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedTrade = row },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) EmeraldContainer else MaterialTheme.colorScheme.surface
                                ),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = row.trade,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = TextDark
                                        )
                                    )
                                    Text(
                                        text = "Others in this trade reported roughly KSh ${row.p25.toInt()}-${row.p75.toInt()} a month (older survey data)",
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            KeshoPrimaryButton(
                text = "Continue →",
                onClick = {
                    if (isValid) {
                        viewModel?.registrationName = fullName.trim()
                        viewModel?.registrationPhone = phoneNumber.trim()
                        viewModel?.registrationSalary = salaryText.trim()
                        viewModel?.registrationBills = billsText.trim()
                        if (harambeeOptIn) {
                            val harambeeAmount = socialGiving?.medianMonthlyEquiv ?: 830.0
                            viewModel?.logExpense(harambeeAmount, "Harambee & Gifts Reserve")
                        }
                        onNavigateNext()
                    }
                },
                enabled = isValid,
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterPhoneScreenPreview() {
    KkslTheme {
        RegisterPhoneScreen(
            onNavigateBack = {},
            onNavigateNext = {}
        )
    }
}

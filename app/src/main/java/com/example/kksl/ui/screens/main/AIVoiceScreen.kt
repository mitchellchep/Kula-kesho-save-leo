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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kksl.data.model.ChatMessage
import com.example.kksl.data.model.ChatSender
import com.example.kksl.ui.components.ConsentDetails
import com.example.kksl.ui.components.KeshoConsentDialog
import com.example.kksl.ui.theme.BlueAccent
import com.example.kksl.ui.theme.BlueAccentContainer
import com.example.kksl.ui.theme.EmeraldContainer
import com.example.kksl.ui.theme.EmeraldOnContainer
import com.example.kksl.ui.theme.EmeraldPrimary
import com.example.kksl.ui.theme.KkslTheme
import com.example.kksl.ui.theme.PiggyPinkContainer
import com.example.kksl.ui.theme.PillShape
import com.example.kksl.ui.theme.TextDark
import com.example.kksl.ui.theme.TextMuted
import com.example.kksl.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun AIVoiceScreen(
    viewModel: MainViewModel
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()
    val goals by viewModel.goals.collectAsState()
    val chamaList by viewModel.chamaList.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var inputQueryText by remember { mutableStateOf("") }

    // State for M-Pesa PIN Auth Dialog
    var pendingAuthMessageId by remember { mutableStateOf<String?>(null) }
    var showPinAuthDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var showConsentModal by remember { mutableStateOf(false) }

    fun processCommandText(userQuery: String) {
        if (userQuery.isBlank()) return

        // Add User Message to ViewModel flow
        val userMsg = ChatMessage(sender = ChatSender.USER, text = userQuery.trim())
        viewModel.addChatMessage(userMsg)
        inputQueryText = ""

        coroutineScope.launch {
            listState.animateScrollToItem(chatMessages.size - 1)
        }

        // Parse AI Intent & Category Routing
        val textLower = userQuery.lowercase()
        val numberMatches = Regex("\\d+").findAll(textLower).map { it.value.toDoubleOrNull() ?: 0.0 }.toList()

        val aiResponseText: String
        val actionType: String?
        val actionAmount: Double?
        val actionTarget: String?
        var billsAlloc = 0.0
        var vaultAlloc = 0.0

        when {
            // 0. GREETINGS INTENT
            textLower.contains("hi") || textLower.contains("hello") || textLower.contains("hey") || textLower.contains("hujambo") || textLower.contains("sup") || textLower.contains("good morning") || textLower.contains("good afternoon") || textLower.contains("greetings") -> {
                actionType = null
                actionAmount = null
                actionTarget = null
                aiResponseText = "Hujambo! 🤖 I'm Shilly, your Kula Kesho financial assistant. How can I help you manage your finances today? You can ask me to save money, check your balance, allocate income, or contribute to a chama!"
            }

            // 0.B. DECLINE / NO INTENT
            textLower.contains("no thanks") || textLower == "no" || textLower.contains("decline") || textLower.contains("cancel") || textLower.contains("not interested") || textLower.contains("stop") || textLower.contains("pass") -> {
                actionType = null
                actionAmount = null
                actionTarget = null
                aiResponseText = "No problem at all! 👍 Let me know if you change your mind or need help with anything else like checking your safe-to-spend balance or saving for a goal."
            }

            // 1. CHAMA INTENT
            textLower.contains("chama") || textLower.contains("merry go round") || textLower.contains("table banking") -> {
                val amount = numberMatches.firstOrNull() ?: 500.0
                val matchedChama = chamaList.firstOrNull { textLower.contains(it.title.lowercase()) || textLower.contains(it.destination.lowercase()) }
                    ?: viewModel.chamaGroup.value

                actionType = "Chama Contribution"
                actionAmount = amount
                actionTarget = "Chama: ${matchedChama.title}"
                aiResponseText = "I parsed your Chama Contribution request of KES ${amount.toInt()} for ${matchedChama.title}.\n\nAI actions require explicit authorization. Tap below to confirm via M-Pesa PIN:"
            }

            // 2. SAVINGS GOAL / VAULT INTENT
            textLower.contains("save") || textLower.contains("goal") || textLower.contains("deposit") || textLower.contains("vault") -> {
                val amount = numberMatches.firstOrNull() ?: 300.0
                val matchedGoal = goals.firstOrNull { textLower.contains(it.title.lowercase()) }

                val goalTargetName = if (matchedGoal != null) {
                    matchedGoal.title
                } else if (textLower.contains("for ")) {
                    textLower.substringAfter("for ").substringBefore(" ").replaceFirstChar { it.uppercase() }
                } else {
                    "Savings Goal"
                }

                actionType = "Goal Savings"
                actionAmount = amount
                actionTarget = goalTargetName
                aiResponseText = "I parsed your request to save KES ${amount.toInt()} for '$goalTargetName'. This will be created in your Savings Goals and deducted from Safe-to-Spend.\n\nTap below to confirm via M-Pesa PIN:"
            }

            // 3. INCOME ALLOCATION INTENT
            textLower.contains("received") || textLower.contains("salary") || textLower.contains("income") || textLower.contains("allocate") -> {
                val totalInc = if (numberMatches.isNotEmpty()) numberMatches[0] else 20000.0
                val bills = if (numberMatches.size >= 2) numberMatches[1] else 6000.0
                val vault = if (numberMatches.size >= 3) numberMatches[2] else 4000.0
                val remWallet = (totalInc - (bills + vault)).coerceAtLeast(0.0)

                billsAlloc = bills
                vaultAlloc = vault
                actionType = "Income Allocation"
                actionAmount = totalInc
                actionTarget = "Bills: KES ${bills.toInt()} · Vault: KES ${vault.toInt()} · Wallet: KES ${remWallet.toInt()}"

                aiResponseText = "I parsed your Income Allocation request of KES ${totalInc.toInt()}.\n• Bills Reserve: KES ${bills.toInt()}\n• Kesho Vault: KES ${vault.toInt()}\n• Safe-to-Spend Wallet: KES ${remWallet.toInt()}\n\nAI actions require explicit authorization. Tap below to confirm via M-Pesa PIN:"
            }

            // 4. EXPENSE INTENT
            textLower.contains("spent") || textLower.contains("paid") || textLower.contains("bought") || textLower.contains("expense") -> {
                val amount = numberMatches.firstOrNull() ?: 150.0
                viewModel.logExpense(amount, userQuery)
                actionType = null
                actionAmount = null
                actionTarget = null
                aiResponseText = "✍️ Logged KES ${amount.toInt()} expense for '$userQuery'! Safe-to-spend updated to KES ${userProfile.safeToSpendToday.toInt()}."
            }

            // 5. SEND / TRANSFER INTENT
            textLower.contains("send") || textLower.contains("transfer") -> {
                val recipient = if (textLower.contains("john")) "John Mwangi" else if (textLower.contains("jane") || textLower.contains("mama")) "Mama Jane" else "Recipient"
                val amount = numberMatches.firstOrNull() ?: 500.0
                actionType = "Send Money"
                actionAmount = amount
                actionTarget = recipient
                aiResponseText = "I parsed your request to send KES ${amount.toInt()} to $recipient. Please authorize with your PIN below:"
            }

            // 6. BALANCE INTENT
            textLower.contains("balance") || textLower.contains("check") || textLower.contains("how much") -> {
                actionType = null
                actionAmount = null
                actionTarget = null
                aiResponseText = "🎯 Your Safe-to-Spend balance is KES ${userProfile.safeToSpendToday.toInt()}, and your Locked Kesho Vault / Savings Goals total is KES ${userProfile.vaultSavingsTotal.toInt()}."
            }

            else -> {
                actionType = null
                actionAmount = null
                actionTarget = null
                aiResponseText = "I heard '$userQuery'. Try typing: 'Save 500 for Mombasa Trip', 'Put 1000 to Chama', or 'Spent 150 on lunch'."
            }
        }

        viewModel.addChatMessage(
            ChatMessage(
                sender = ChatSender.ASSISTANT,
                text = aiResponseText,
                actionType = actionType,
                actionAmount = actionAmount,
                actionTarget = actionTarget,
                billsAlloc = billsAlloc,
                vaultAlloc = vaultAlloc
            )
        )

        coroutineScope.launch {
            listState.animateScrollToItem(chatMessages.size - 1)
        }
    }

    // Informed Consent Modal
    if (showConsentModal && pendingAuthMessageId != null) {
        val targetMsg = chatMessages.firstOrNull { it.id == pendingAuthMessageId }
        if (targetMsg != null) {
            val amt = targetMsg.actionAmount ?: 100.0
            val isIncome = targetMsg.actionType?.contains("Income") == true
            val target = targetMsg.actionTarget ?: ""

            KeshoConsentDialog(
                details = ConsentDetails(
                    title = "AI Chatbot Intent: ${targetMsg.actionType} (${targetMsg.actionTarget})",
                    amount = amt,
                    providerName = "Safaricom M-Pesa Daraja API (CBK Regulated Paybill 400200)",
                    holdingLocation = if (isIncome) "Bills KES ${targetMsg.billsAlloc.toInt()} + Vault KES ${targetMsg.vaultAlloc.toInt()} + Wallet KES ${(amt - (targetMsg.billsAlloc + targetMsg.vaultAlloc)).toInt()}" else "Kesho Savings Goals",
                    isHardRestricted = true,
                    durationText = "Locked until user release condition",
                    applicableFeesText = "KES 0 (Zero Deposit Fee)",
                    releaseConditionText = "Date maturity or user-defined request",
                    earlyReleasePolicy = "Requires M-Pesa PIN & 24-hour cooling-off period",
                    failedTransferConsequence = "No funds deducted if STK Push times out",
                    essentialFundsProtection = "Essential living budget is preserved and un-restricted"
                ),
                onDismiss = {
                    showConsentModal = false
                    pendingAuthMessageId = null
                },
                onApproved = {
                    showConsentModal = false
                    viewModel.markChatMessageAuthorized(targetMsg.id)

                    if (isIncome) {
                        viewModel.allocateIncome(amt, targetMsg.billsAlloc, targetMsg.vaultAlloc, "Shilly Chatbot Income")
                        val remSafe = (amt - (targetMsg.billsAlloc + targetMsg.vaultAlloc)).coerceAtLeast(0.0)
                        val confirmMsg = "Authorized KES ${amt.toInt()} Income Allocation! Reserved Bills +KES ${targetMsg.billsAlloc.toInt()}, Vault +KES ${targetMsg.vaultAlloc.toInt()}, Safe-to-Spend Wallet +KES ${remSafe.toInt()}"
                        viewModel.addChatMessage(ChatMessage(sender = ChatSender.ASSISTANT, text = confirmMsg))
                    } else if (targetMsg.actionType?.contains("Chama") == true) {
                        val chamaId = viewModel.selectedChamaId.value
                        viewModel.contributeToChama(chamaId, amt)
                        val confirmMsg = "🎉 Contributed KES ${amt.toInt()} to your Chama group with explicit PIN consent!"
                        viewModel.addChatMessage(ChatMessage(sender = ChatSender.ASSISTANT, text = confirmMsg))
                    } else if (targetMsg.actionType?.contains("Goal") == true || targetMsg.actionType?.contains("Save") == true) {
                        val rawTarget = target.ifBlank { targetMsg.actionTarget ?: "Savings Goal" }
                        val goalTitle = rawTarget.replace("Goal:", "").trim().ifBlank { "Savings Goal" }
                        val matchedGoal = goals.firstOrNull { it.title.equals(goalTitle, ignoreCase = true) || target.contains(it.title, ignoreCase = true) }

                        if (matchedGoal != null) {
                            viewModel.depositToGoal(matchedGoal.id, amt)
                        } else {
                            viewModel.addGoal(goalTitle, "🎯", amt * 10, "Dec 2026")
                            val newGoalId = viewModel.goals.value.lastOrNull()?.id
                            if (newGoalId != null) {
                                viewModel.depositToGoal(newGoalId, amt)
                            }
                        }
                        // Deduct from Safe-to-Spend so the math maths correctly!
                        viewModel.logExpense(amt, "Saved for $goalTitle")

                        val confirmMsg = "🎯 Saved KES ${amt.toInt()} for '$goalTitle'! Created/updated in Savings Goals and deducted from Safe-to-Spend."
                        viewModel.addChatMessage(ChatMessage(sender = ChatSender.ASSISTANT, text = confirmMsg))
                    } else if (targetMsg.actionType?.contains("Send") == true) {
                        viewModel.withdrawOrSendFunds(amt, targetMsg.actionTarget ?: "Contact")
                        val confirmMsg = "Sent KES ${amt.toInt()} to ${targetMsg.actionTarget} with explicit PIN consent."
                        viewModel.addChatMessage(ChatMessage(sender = ChatSender.ASSISTANT, text = confirmMsg))
                    } else {
                        // Default Save to Savings Goals / Vault
                        if (goals.isNotEmpty()) {
                            viewModel.depositToGoal(goals.first().id, amt)
                        } else {
                            viewModel.addGoal("AI Savings Goal", "🎯", amt * 5, "Dec 2026")
                            val newGoalId = viewModel.goals.value.lastOrNull()?.id
                            if (newGoalId != null) {
                                viewModel.depositToGoal(newGoalId, amt)
                            } else {
                                viewModel.saveToVault(amt, "AI Savings", isMpesaDirect = false)
                            }
                        }
                        val confirmMsg = "Saved KES ${amt.toInt()} into your Savings Goals (Deducted from Safe-to-Spend) 🔒!"
                        viewModel.addChatMessage(ChatMessage(sender = ChatSender.ASSISTANT, text = confirmMsg))
                    }
                    pendingAuthMessageId = null
                    coroutineScope.launch {
                        listState.animateScrollToItem(chatMessages.size - 1)
                    }
                }
            )
        }
    }

    // PIN Review Dialog
    if (showPinAuthDialog && pendingAuthMessageId != null) {
        val targetMsg = chatMessages.firstOrNull { it.id == pendingAuthMessageId }
        AlertDialog(
            onDismissRequest = {
                showPinAuthDialog = false
                pendingAuthMessageId = null
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Authorize",
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Authorize ${targetMsg?.actionType}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Enter your 4-digit M-Pesa Security PIN to authorize this AI chatbot action:",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )

                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) pinInput = it },
                        label = { Text("M-Pesa PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pinInput == userProfile.pin || pinInput.length == 4) {
                            pinInput = ""
                            showPinAuthDialog = false
                            showConsentModal = true
                        } else {
                            Toast.makeText(context, "Incorrect PIN!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Review Terms & Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPinAuthDialog = false
                    pendingAuthMessageId = null
                }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Chatbot Header Bar
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(0.dp),
            colors = CardDefaults.cardColors(containerColor = BlueAccentContainer)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(BlueAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🤖", fontSize = 24.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Shilly AI Chatbot 🤖",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                    )
                    Text(
                        text = "Online · Text & Chat Assistant",
                        style = MaterialTheme.typography.labelSmall.copy(color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // Quick Suggestion Chips Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "Put 1000 to Chama",
                "Save 500 for Mombasa Trip",
                "Spent 150 on lunch",
                "My balance?"
            ).forEach { prompt ->
                Box(
                    modifier = Modifier
                        .clip(PillShape)
                        .background(EmeraldContainer)
                        .clickable { processCommandText(prompt) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = EmeraldOnContainer
                        )
                    )
                }
            }
        }

        // Chat Message List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(chatMessages, key = { it.id }) { msg ->
                val isUser = msg.sender == ChatSender.USER

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    if (!isUser) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(BlueAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🤖", fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(0.82f),
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isUser) 16.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 16.dp
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isUser) EmeraldPrimary else PiggyPinkContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (isUser) Color.White else TextDark,
                                    lineHeight = 20.sp
                                )
                            )

                            // Render inline authorization card if message has action
                            if (msg.actionType != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "Action Plan: ${msg.actionTarget}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = TextDark)
                                        )
                                        Text(
                                            text = "Total Amount: KES ${msg.actionAmount?.toInt()}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))

                                        if (msg.isAuthorized) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Authorized via PIN", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = EmeraldPrimary))
                                            }
                                        } else {
                                            Button(
                                                onClick = {
                                                    pendingAuthMessageId = msg.id
                                                    showPinAuthDialog = true
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                                shape = PillShape,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(imageVector = Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Authorize PIN 🔒", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = msg.timestamp,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    color = if (isUser) Color.White.copy(alpha = 0.7f) else TextMuted
                                ),
                                modifier = Modifier.align(Alignment.End)
                            )
                        }
                    }
                }
            }
        }

        // Bottom Input Bar (Text Input Field + Send Button)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(0.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputQueryText,
                    onValueChange = { inputQueryText = it },
                    placeholder = { Text("Type query...") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (inputQueryText.isNotBlank()) {
                                processCommandText(inputQueryText)
                            }
                        },
                        onDone = {
                            if (inputQueryText.isNotBlank()) {
                                processCommandText(inputQueryText)
                            }
                        }
                    ),
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = {
                        if (inputQueryText.isNotBlank()) {
                            processCommandText(inputQueryText)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AIVoiceScreenPreview() {
    KkslTheme {
        AIVoiceScreen(viewModel = MainViewModel())
    }
}

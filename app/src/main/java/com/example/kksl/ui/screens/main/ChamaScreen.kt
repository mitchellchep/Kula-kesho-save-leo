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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kksl.ui.components.KeshoCard
import com.example.kksl.ui.components.KeshoChip
import com.example.kksl.ui.components.KeshoMpesaDialog
import com.example.kksl.ui.components.KeshoOutlinedButton
import com.example.kksl.ui.theme.EmeraldContainer
import com.example.kksl.ui.theme.EmeraldOnContainer
import com.example.kksl.ui.theme.EmeraldPrimary
import com.example.kksl.ui.theme.PiggyPinkContainer
import com.example.kksl.ui.theme.PiggyPinkDark
import com.example.kksl.ui.theme.PillShape
import com.example.kksl.ui.theme.TextDark
import com.example.kksl.ui.theme.TextMuted
import com.example.kksl.ui.viewmodel.MainViewModel

@Composable
fun ChamaScreen(
    viewModel: MainViewModel
) {
    val chamaList by viewModel.chamaList.collectAsState()
    val selectedChamaId by viewModel.selectedChamaId.collectAsState()
    val chamaGroup by viewModel.chamaGroup.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val context = LocalContext.current

    var showCreateChamaDialog by remember { mutableStateOf(false) }
    var newChamaTitle by remember { mutableStateOf("") }
    var newChamaDestination by remember { mutableStateOf("") }
    var newChamaTargetAmount by remember { mutableStateOf("") }

    var showAddMemberDialog by remember { mutableStateOf(false) }
    var newMemberName by remember { mutableStateOf("") }

    var showContributeMpesaDialog by remember { mutableStateOf(false) }
    var contributeAmountText by remember { mutableStateOf("1000") }

    // Create Custom Chama Group Dialog
    if (showCreateChamaDialog) {
        AlertDialog(
            onDismissRequest = { showCreateChamaDialog = false },
            title = {
                Text(
                    text = "👥 Create Custom Chama Group",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Create a new group savings goal for whatever you and your friends want (e.g. Diani Vacation, Emergency Pool, Business Fund).",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )

                    OutlinedTextField(
                        value = newChamaTitle,
                        onValueChange = { newChamaTitle = it },
                        label = { Text("Chama Group Name (e.g. Diani Vacation)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newChamaDestination,
                        onValueChange = { newChamaDestination = it },
                        label = { Text("Target Goal / Purpose (e.g. Coast Trip)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newChamaTargetAmount,
                        onValueChange = { if (it.all { c -> c.isDigit() }) newChamaTargetAmount = it },
                        label = { Text("Group Target Amount (KES)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = newChamaTargetAmount.toDoubleOrNull()
                        if (newChamaTitle.isNotBlank() && amount != null && amount > 0) {
                            viewModel.createChamaGroup(
                                title = newChamaTitle.trim(),
                                destination = newChamaDestination.trim().ifBlank { "Group Goal" },
                                targetAmount = amount
                            )
                            newChamaTitle = ""
                            newChamaDestination = ""
                            newChamaTargetAmount = ""
                            showCreateChamaDialog = false
                            Toast.makeText(context, "✅ Chama Group created successfully!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Create Chama")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateChamaDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Add Member Dialog
    if (showAddMemberDialog) {
        AlertDialog(
            onDismissRequest = { showAddMemberDialog = false },
            title = {
                Text(
                    text = "Add Member to ${chamaGroup.title}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column {
                    Text(
                        text = "Enter the name of the new member to invite:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newMemberName,
                        onValueChange = { newMemberName = it },
                        label = { Text("Member Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newMemberName.isNotBlank()) {
                            viewModel.addChamaMember(newMemberName.trim())
                            newMemberName = ""
                            showAddMemberDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Add Member")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddMemberDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Contribute via M-Pesa STK Dialog
    if (showContributeMpesaDialog) {
        val contributeAmt = contributeAmountText.toDoubleOrNull() ?: 1000.0
        KeshoMpesaDialog(
            initialPhone = userProfile.phone,
            initialAmount = contributeAmt,
            purposeText = "Chama Deposit to ${chamaGroup.title}",
            userPin = userProfile.pin,
            onDismiss = { showContributeMpesaDialog = false },
            onSuccess = { amount ->
                viewModel.contributeToChama(chamaGroup.id, amount)
                showContributeMpesaDialog = false
                Toast.makeText(context, "🎉 Contributed KES ${amount.toInt()} to ${chamaGroup.title}!", Toast.LENGTH_SHORT).show()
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
        // Screen Header Row with + New Chama Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Group Savings 👥 Chama",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                )
                Text(
                    text = "Save together for trips, investments & goals",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                )
            }

            KeshoChip(
                text = "+ New Chama",
                backgroundColor = EmeraldContainer,
                textColor = EmeraldOnContainer,
                modifier = Modifier
                    .clip(PillShape)
                    .clickable { showCreateChamaDialog = true }
            )
        }

        // Chama Switcher Chips Row
        if (chamaList.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                chamaList.forEach { group ->
                    val isSelected = group.id == selectedChamaId
                    Box(
                        modifier = Modifier
                            .clip(PillShape)
                            .background(if (isSelected) EmeraldPrimary else EmeraldContainer)
                            .clickable { viewModel.selectChamaGroup(group.id) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = group.title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else EmeraldOnContainer
                            )
                        )
                    }
                }
            }
        }

        // 1. Group Overview Card
        KeshoCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "🏖️ ${chamaGroup.title}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                    )
                    Text(
                        text = "${chamaGroup.destination} · ${chamaGroup.members.size} members",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextMuted
                        )
                    )
                }

                KeshoChip(
                    text = "+ Add Member",
                    backgroundColor = EmeraldContainer,
                    textColor = EmeraldOnContainer,
                    modifier = Modifier
                        .clip(PillShape)
                        .clickable { showAddMemberDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Overall Group Progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${chamaGroup.progressPercent}%",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                )
                Text(
                    text = "KES ${chamaGroup.currentSavedAmount.toInt()} / KES ${chamaGroup.targetAmount.toInt()}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { chamaGroup.progressPercent / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
                color = EmeraldPrimary,
                trackColor = EmeraldContainer,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Contribute Button Row
            Button(
                onClick = { showContributeMpesaDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = PillShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.AddCard, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Contribute Funds via M-Pesa STK", fontWeight = FontWeight.Bold)
            }
        }

        // 2. Member Progress Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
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
                    Text(
                        text = "Member Progress",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Private",
                            tint = TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Amounts private",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextMuted
                            )
                        )
                    }
                }

                if (chamaGroup.members.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No chama members yet. Tap '+ Add Member' above to invite friends!",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = TextMuted
                            )
                        )
                    }
                } else {
                    chamaGroup.members.forEachIndexed { index, member ->
                        val rankEmoji = when (index) {
                            0 -> "🥇"
                            1 -> "🥈"
                            2 -> "🥉"
                            else -> "${index + 1}️⃣"
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = rankEmoji, fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = member.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (member.isCurrentUser) FontWeight.Bold else FontWeight.Medium,
                                            color = TextDark
                                        )
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${member.progressPercent}%",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldPrimary
                                        )
                                    )

                                    if (!member.isCurrentUser) {
                                        IconButton(
                                            onClick = { viewModel.removeChamaMember(member.id) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Remove",
                                                tint = TextMuted,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            LinearProgressIndicator(
                                progress = { member.progressPercent / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp),
                                color = EmeraldPrimary,
                                trackColor = EmeraldContainer,
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                KeshoOutlinedButton(
                    text = "+ Add Another Member",
                    onClick = { showAddMemberDialog = true }
                )
            }
        }

        // 3. Milestone Notification Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(
                containerColor = PiggyPinkContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Group Target: KES ${chamaGroup.targetAmount.toInt()} 🎉",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = PiggyPinkDark
                    )
                )
                Text(
                    text = "KES ${(chamaGroup.targetAmount - chamaGroup.currentSavedAmount).coerceAtLeast(0.0).toInt()} away from completing ${chamaGroup.title}!",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextDark
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

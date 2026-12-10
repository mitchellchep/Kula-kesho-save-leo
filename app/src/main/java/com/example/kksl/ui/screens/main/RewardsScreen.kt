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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kksl.ui.components.KeshoCard
import com.example.kksl.ui.components.KeshoChip
import com.example.kksl.ui.components.KeshoMpesaDialog
import com.example.kksl.ui.theme.EmeraldContainer
import com.example.kksl.ui.theme.EmeraldOnContainer
import com.example.kksl.ui.theme.EmeraldPrimary
import com.example.kksl.ui.theme.GoldAccent
import com.example.kksl.ui.theme.KkslTheme
import com.example.kksl.ui.theme.PillShape
import com.example.kksl.ui.theme.TextDark
import com.example.kksl.ui.theme.TextMuted
import com.example.kksl.ui.theme.WarningAlertBg
import com.example.kksl.ui.viewmodel.MainViewModel

@Composable
fun RewardsScreen(
    viewModel: MainViewModel,
    onNavigateToLeaderboard: () -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val goals by viewModel.goals.collectAsState()
    val microChallenges by viewModel.microChallengeList.collectAsState()
    val context = LocalContext.current

    var selectedCategory by remember { mutableStateOf("All") }

    var showAddGoalDialog by remember { mutableStateOf(false) }
    var goalTitle by remember { mutableStateOf("") }
    var goalEmoji by remember { mutableStateOf("🎯") }
    var goalTargetAmount by remember { mutableStateOf("") }
    var goalEstDate by remember { mutableStateOf("") }

    var showAddChallengeDialog by remember { mutableStateOf(false) }
    var challengeTitle by remember { mutableStateOf("") }
    var challengeEmoji by remember { mutableStateOf("⚡") }
    var challengeAmount by remember { mutableStateOf("") }
    var challengeCategory by remember { mutableStateOf("Impulse Control") }

    var showMpesaDialog by remember { mutableStateOf(false) }
    var mpesaPurpose by remember { mutableStateOf("Goal Deposit") }
    var mpesaAmount by remember { mutableStateOf(500.0) }
    var pendingGoalId by remember { mutableStateOf<String?>(null) }
    var pendingChallengeId by remember { mutableStateOf<String?>(null) }

    if (showMpesaDialog) {
        KeshoMpesaDialog(
            initialPhone = userProfile.phone,
            initialAmount = mpesaAmount,
            purposeText = mpesaPurpose,
            userPin = userProfile.pin,
            onDismiss = {
                showMpesaDialog = false
                pendingGoalId = null
                pendingChallengeId = null
            },
            onSuccess = { amount ->
                if (pendingGoalId != null) {
                    val success = viewModel.depositToGoal(pendingGoalId!!, amount)
                    if (success) {
                        Toast.makeText(context, "✅ Deposited KES ${amount.toInt()} (Deducted from Safe-to-Spend)!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "❌ Transaction failed: Amount exceeds today's Safe-to-Spend limit!", Toast.LENGTH_LONG).show()
                    }
                    pendingGoalId = null
                } else if (pendingChallengeId != null) {
                    val success = viewModel.completeMicroChallenge(pendingChallengeId!!)
                    if (success) {
                        Toast.makeText(context, "🎉 Challenge completed! KES ${amount.toInt()} deducted from Safe-to-Spend & saved to Vault!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "❌ Transaction failed: Amount exceeds today's Safe-to-Spend limit!", Toast.LENGTH_LONG).show()
                    }
                    pendingChallengeId = null
                } else {
                    viewModel.depositFunds(amount, "M-Pesa STK Savings")
                }
                showMpesaDialog = false
            }
        )
    }

    if (showAddGoalDialog) {
        AlertDialog(
            onDismissRequest = { showAddGoalDialog = false },
            title = {
                Text(
                    text = "🎯 Create Custom Savings Goal",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Specify what you are saving for (e.g. Mombasa Trip, New Phone, Emergency Fund) and set your target amount.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )

                    OutlinedTextField(
                        value = goalTitle,
                        onValueChange = { goalTitle = it },
                        label = { Text("What are you saving for? (e.g. Mombasa Trip)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = goalEmoji,
                            onValueChange = { goalEmoji = it },
                            label = { Text("Emoji") },
                            singleLine = true,
                            modifier = Modifier.weight(0.4f)
                        )
                        OutlinedTextField(
                            value = goalEstDate,
                            onValueChange = { goalEstDate = it },
                            label = { Text("Target Date (e.g. Dec 2026)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = goalTargetAmount,
                        onValueChange = { if (it.all { char -> char.isDigit() }) goalTargetAmount = it },
                        label = { Text("Target Amount (KES)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = goalTargetAmount.toDoubleOrNull()
                        if (goalTitle.isNotBlank() && amount != null && amount > 0) {
                            viewModel.addGoal(
                                title = goalTitle.trim(),
                                emoji = goalEmoji.trim().ifBlank { "🎯" },
                                targetAmount = amount,
                                estimatedDate = goalEstDate.trim().ifBlank { "Dec 2026" }
                            )
                            goalTitle = ""
                            goalEmoji = "🎯"
                            goalTargetAmount = ""
                            goalEstDate = ""
                            showAddGoalDialog = false
                            Toast.makeText(context, "Goal created in database!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Save Goal")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddGoalDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showAddChallengeDialog) {
        AlertDialog(
            onDismissRequest = { showAddChallengeDialog = false },
            title = {
                Text(
                    text = "⚡ Create Custom Kesho Discipline Challenge",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = challengeTitle,
                        onValueChange = { challengeTitle = it },
                        label = { Text("Challenge Title (e.g. Skip Fast Food)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = challengeEmoji,
                            onValueChange = { challengeEmoji = it },
                            label = { Text("Emoji") },
                            singleLine = true,
                            modifier = Modifier.weight(0.4f)
                        )
                        OutlinedTextField(
                            value = challengeCategory,
                            onValueChange = { challengeCategory = it },
                            label = { Text("Category") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = challengeAmount,
                        onValueChange = { if (it.all { char -> char.isDigit() }) challengeAmount = it },
                        label = { Text("Impulse Save Amount (KES)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = challengeAmount.toDoubleOrNull()
                        if (challengeTitle.isNotBlank() && amount != null && amount > 0) {
                            viewModel.addCustomMicroChallenge(
                                title = challengeTitle.trim(),
                                emoji = challengeEmoji.trim().ifBlank { "⚡" },
                                saveAmount = amount,
                                category = challengeCategory.trim().ifBlank { "Impulse Control" }
                            )
                            challengeTitle = ""
                            challengeEmoji = "⚡"
                            challengeAmount = ""
                            showAddChallengeDialog = false
                            Toast.makeText(context, "Custom Challenge created!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Add Challenge")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddChallengeDialog = false }) {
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
        // Top Header
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "⭐ Kula Kesho Rewards & Challenges",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            )
            Text(
                text = "Build daily savings discipline and reach your goals",
                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
            )
        }

        // 1. Kula/Save Score Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = WarningAlertBg)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Kula/Save Score",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextMuted
                            )
                        )
                        Text(
                            text = "${userProfile.score} / 100",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = TextDark
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(GoldAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Trophy",
                            tint = TextDark,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Text(
                    text = "🔥 ${userProfile.streakDays}-Day Savings Streak! 🏆",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                )

                Text(
                    text = "Top 15% of discipline savers in Kenya this month",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextMuted
                    )
                )

                Spacer(modifier = Modifier.height(4.dp))

                OutlinedButton(
                    onClick = onNavigateToLeaderboard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = PillShape,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextDark)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Community Leaderboard 🏆",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "View Ranks ",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Go",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Micro-Challenges Section
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⚡ Kesho Micro-Challenges",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                )

                KeshoChip(
                    text = "+ Challenge",
                    backgroundColor = EmeraldContainer,
                    textColor = EmeraldOnContainer,
                    modifier = Modifier
                        .clip(PillShape)
                        .clickable { showAddChallengeDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Category Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Impulse Control", "Daily Streaks", "Discipline Challenge").forEach { category ->
                    val isSelected = selectedCategory == category
                    Box(
                        modifier = Modifier
                            .clip(PillShape)
                            .background(if (isSelected) EmeraldPrimary else EmeraldContainer)
                            .clickable { selectedCategory = category }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else EmeraldOnContainer
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val filteredChallenges = microChallenges.filter {
                selectedCategory == "All" || it.category.equals(selectedCategory, ignoreCase = true)
            }

            if (filteredChallenges.isEmpty()) {
                KeshoCard {
                    Text(
                        text = "No challenges in this category. Tap '+ Challenge' to add one!",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                    )
                }
            } else {
                filteredChallenges.forEach { challenge ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (challenge.isCompleted) EmeraldContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                        ),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(text = challenge.emoji, fontSize = 28.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = challenge.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = TextDark
                                        )
                                    )
                                    Text(
                                        text = "${challenge.category} · KES ${challenge.saveAmount.toInt()}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                    )
                                }
                            }

                            if (challenge.isCompleted) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Done",
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            } else {
                                Button(
                                    onClick = {
                                        pendingChallengeId = challenge.id
                                        mpesaPurpose = "Kesho Challenge: ${challenge.title}"
                                        mpesaAmount = challenge.saveAmount
                                        showMpesaDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                    shape = PillShape
                                ) {
                                    Text("Save KES ${challenge.saveAmount.toInt()}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Savings Goals Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🎯 Savings Goals",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            )

            KeshoChip(
                text = "+ New Goal",
                backgroundColor = EmeraldContainer,
                textColor = EmeraldOnContainer,
                modifier = Modifier
                    .clip(PillShape)
                    .clickable { showAddGoalDialog = true }
            )
        }

        if (goals.isEmpty()) {
            KeshoCard {
                Text(
                    text = "🎯 No savings goals set yet. Tap '+ New Goal' above to input what you're saving for (e.g. Mombasa Trip, New Phone, Emergency Fund)!",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted),
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            goals.forEach { goal ->
                KeshoCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = goal.emoji, fontSize = 22.sp)
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = goal.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark
                                    )
                                )
                                Text(
                                    text = goal.estimatedDate,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextMuted
                                    )
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = {
                                pendingGoalId = goal.id
                                mpesaPurpose = "Deposit to ${goal.title}"
                                mpesaAmount = 500.0
                                showMpesaDialog = true
                            }) {
                                Icon(
                                    imageVector = Icons.Default.AddCard,
                                    contentDescription = "Deposit",
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            IconButton(onClick = { viewModel.deleteGoal(goal.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete Goal",
                                    tint = TextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "KES ${goal.currentAmount.toInt()} / ${goal.targetAmount.toInt()}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        )

                        Text(
                            text = "${goal.progressPercent}%",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = { (goal.progressPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = EmeraldPrimary,
                        trackColor = EmeraldContainer,
                        strokeCap = StrokeCap.Round
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun RewardsScreenPreview() {
    KkslTheme {
        RewardsScreen(
            viewModel = MainViewModel(),
            onNavigateToLeaderboard = {}
        )
    }
}

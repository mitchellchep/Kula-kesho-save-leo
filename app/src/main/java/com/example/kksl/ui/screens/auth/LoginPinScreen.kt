package com.example.kksl.ui.screens.auth

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kksl.ui.components.KeshoBiometricDialog
import com.example.kksl.ui.components.KeshoKeypad
import com.example.kksl.ui.components.KeshoPinDots
import com.example.kksl.ui.components.KeshoPrimaryButton
import com.example.kksl.ui.theme.EmeraldPrimary
import com.example.kksl.ui.theme.KkslTheme
import com.example.kksl.ui.theme.PillShape
import com.example.kksl.ui.theme.TextDark
import com.example.kksl.ui.theme.TextMuted
import com.example.kksl.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginPinScreen(
    viewModel: MainViewModel? = null,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var showBiometricDialog by remember { mutableStateOf(false) }
    val isPinComplete = pin.length == 4
    val context = LocalContext.current

    val userProfile = viewModel?.userProfile?.collectAsState()?.value
    val correctPin = userProfile?.pin ?: "1234"
    val userName = userProfile?.name?.split(" ")?.firstOrNull() ?: "Brian"
    val userPhone = userProfile?.phone ?: "+254 712 345 678"

    if (showBiometricDialog) {
        KeshoBiometricDialog(
            title = "Biometric Verification",
            subtitle = "Touch sensor to log in without entering PIN",
            onDismiss = { showBiometricDialog = false },
            onSuccess = {
                viewModel?.resetRewardsOnLogin()
                showBiometricDialog = false
                onNavigateToHome()
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "ENTER YOUR PIN",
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Karibu, $userName! 👋",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = userPhone,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextMuted,
                        fontWeight = FontWeight.Medium
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                KeshoPinDots(pinLength = pin.length)

                if (pinError != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = pinError!!,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = { showBiometricDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = PillShape
                ) {
                    Icon(imageVector = Icons.Default.Fingerprint, contentDescription = null, tint = EmeraldPrimary)
                    Spacer(modifier = Modifier.padding(start = 6.dp))
                    Text("Touch Fingerprint Sensor", style = MaterialTheme.typography.labelMedium.copy(color = EmeraldPrimary, fontWeight = FontWeight.Bold))
                }

                Spacer(modifier = Modifier.height(16.dp))

                KeshoKeypad(
                    onNumberClick = { num ->
                        if (pin.length < 4) {
                            pin += num
                            pinError = null
                        }
                    },
                    onBackspaceClick = {
                        if (pin.isNotEmpty()) {
                            pin = pin.dropLast(1)
                            pinError = null
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                KeshoPrimaryButton(
                    text = "🔒 Log In",
                    onClick = {
                        if (isPinComplete) {
                            if (pin == correctPin) {
                                viewModel?.resetRewardsOnLogin()
                                Toast.makeText(context, "✅ Logged in successfully!", Toast.LENGTH_SHORT).show()
                                onNavigateToHome()
                            } else {
                                pinError = "❌ Incorrect PIN! Please try again."
                                pin = ""
                                Toast.makeText(context, "Incorrect PIN!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    enabled = isPinComplete,
                    trailingIcon = Icons.Default.Lock
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginPinScreenPreview() {
    KkslTheme {
        LoginPinScreen(
            onNavigateBack = {},
            onNavigateToHome = {}
        )
    }
}

package com.example.kksl.ui.screens.auth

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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Fingerprint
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kksl.ui.components.KeshoBiometricDialog
import com.example.kksl.ui.components.KeshoPrimaryButton
import com.example.kksl.ui.components.KeshoTextField
import com.example.kksl.ui.theme.EmeraldPrimary
import com.example.kksl.ui.theme.PillShape
import com.example.kksl.ui.theme.TextDark
import com.example.kksl.ui.theme.TextMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginPhoneScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPin: () -> Unit,
    onNavigateToBiometricsLogin: () -> Unit
) {
    var phoneNumber by remember { mutableStateOf("712345678") }
    var showBiometricDialog by remember { mutableStateOf(false) }
    val isValidPhone = phoneNumber.length == 9 && phoneNumber.all { it.isDigit() }

    if (showBiometricDialog) {
        KeshoBiometricDialog(
            title = "Biometric Login",
            subtitle = "Scan fingerprint to authorize instant login",
            onDismiss = { showBiometricDialog = false },
            onSuccess = {
                showBiometricDialog = false
                onNavigateToBiometricsLogin()
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "WELCOME BACK!",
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
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Quick Log In",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Enter your M-Pesa number to continue",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextMuted
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                KeshoTextField(
                    value = phoneNumber,
                    onValueChange = { newValue ->
                        if (newValue.length <= 9 && newValue.all { it.isDigit() }) {
                            phoneNumber = newValue
                        }
                    },
                    label = "M-PESA PHONE",
                    prefixText = "🇰🇪 +254 ",
                    placeholder = "7XX XXX XXX",
                    keyboardType = KeyboardType.Number
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedButton(
                    onClick = { showBiometricDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = PillShape
                ) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = null,
                        tint = EmeraldPrimary
                    )
                    Spacer(modifier = Modifier.padding(start = 8.dp))
                    Text(
                        text = "Use Fingerprint / Face ID Instead",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = EmeraldPrimary
                        )
                    )
                }
            }

            KeshoPrimaryButton(
                text = "Continue with PIN →",
                onClick = onNavigateToPin,
                enabled = isValidPhone,
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun LoginPhoneScreenPreview() {
    com.example.kksl.ui.theme.KkslTheme {
        LoginPhoneScreen(
            onNavigateBack = {},
            onNavigateToPin = {},
            onNavigateToBiometricsLogin = {}
        )
    }
}

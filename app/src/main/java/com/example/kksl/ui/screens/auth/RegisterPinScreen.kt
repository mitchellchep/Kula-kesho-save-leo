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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kksl.ui.components.KeshoKeypad
import com.example.kksl.ui.components.KeshoPinDots
import com.example.kksl.ui.components.KeshoPrimaryButton
import com.example.kksl.ui.theme.KkslTheme
import com.example.kksl.ui.theme.TextDark
import com.example.kksl.ui.theme.TextMuted
import com.example.kksl.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterPinScreen(
    viewModel: MainViewModel? = null,
    onNavigateBack: () -> Unit,
    onNavigateNext: () -> Unit
) {
    var pin by remember { mutableStateOf(viewModel?.registrationPin ?: "") }
    val isPinComplete = pin.length == 4

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "STEP 2 OF 3",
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
                    text = "Create Your PIN",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "4-digit code to authorize transfers",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextMuted
                    )
                )

                Spacer(modifier = Modifier.height(32.dp))

                KeshoPinDots(pinLength = pin.length)
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                KeshoKeypad(
                    onNumberClick = { num ->
                        if (pin.length < 4) {
                            pin += num
                        }
                    },
                    onBackspaceClick = {
                        if (pin.isNotEmpty()) {
                            pin = pin.dropLast(1)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                KeshoPrimaryButton(
                    text = "Set PIN →",
                    onClick = {
                        if (isPinComplete) {
                            viewModel?.registrationPin = pin
                            onNavigateNext()
                        }
                    },
                    enabled = isPinComplete,
                    trailingIcon = Icons.AutoMirrored.Filled.ArrowForward
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterPinScreenPreview() {
    KkslTheme {
        RegisterPinScreen(
            onNavigateBack = {},
            onNavigateNext = {}
        )
    }
}

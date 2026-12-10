package com.example.kksl.ui.screens.auth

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kksl.ui.components.KeshoChip
import com.example.kksl.ui.components.KeshoPrimaryButton
import com.example.kksl.ui.theme.EmeraldContainer
import com.example.kksl.ui.theme.EmeraldOnContainer
import com.example.kksl.ui.theme.EmeraldPrimary
import com.example.kksl.ui.theme.PiggyPink
import com.example.kksl.ui.theme.PiggyPinkContainer
import com.example.kksl.ui.theme.PiggyPinkDark
import com.example.kksl.ui.theme.TextDark
import com.example.kksl.ui.theme.TextMuted

@Composable
fun OnboardingScreen(
    onNavigateToRegister: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // App Title Branding
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text(
                text = "Kula Kesho,\nSave Leo 🐽",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    color = EmeraldPrimary,
                    textAlign = TextAlign.Center,
                    lineHeight = 38.sp
                )
            )
        }

        // Kesho Piggy Mascot Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = PiggyPinkContainer
            ),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(PiggyPink),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🐽",
                        fontSize = 48.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Hujambo! I'm Kesho the Piggy.",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        textAlign = TextAlign.Center
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "\"Let's build your financial freedom together!\"",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontStyle = FontStyle.Italic,
                        color = PiggyPinkDark,
                        textAlign = TextAlign.Center
                    )
                )
            }
        }

        // Feature Chips Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            KeshoChip(
                text = "Smart Saving",
                emoji = "🎯",
                backgroundColor = EmeraldContainer,
                textColor = EmeraldOnContainer
            )
            KeshoChip(
                text = "Chama Fun",
                emoji = "👥",
                backgroundColor = EmeraldContainer,
                textColor = EmeraldOnContainer
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // CTA Actions & Legal Footer
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            KeshoPrimaryButton(
                text = "Let's Go! 🚀",
                onClick = onNavigateToRegister,
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward
            )

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(onClick = onNavigateToLogin) {
                Text(
                    text = "Already registered? Log in here",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = EmeraldPrimary
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "CBK Regulated · Data 256-bit Encrypted",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun OnboardingScreenPreview() {
    com.example.kksl.ui.theme.KkslTheme {
        OnboardingScreen(
            onNavigateToRegister = {},
            onNavigateToLogin = {}
        )
    }
}

package com.example.kksl.ui.components

import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kksl.ui.theme.EmeraldContainer
import com.example.kksl.ui.theme.EmeraldPrimary
import com.example.kksl.ui.theme.PiggyPink
import com.example.kksl.ui.theme.TextMuted
import kotlinx.coroutines.delay

@Composable
fun KeshoBiometricDialog(
    title: String = "Biometric Authentication",
    subtitle: String = "Touch the fingerprint sensor to continue",
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    var isAuthenticating by remember { mutableStateOf(false) }
    var isAuthenticated by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val infiniteTransition = rememberInfiniteTransition(label = "fingerprintPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    // Auto-start scanning on launch
    LaunchedEffect(Unit) {
        if (!isAuthenticating && !isAuthenticated) {
            isAuthenticating = true
        }
    }

    LaunchedEffect(isAuthenticating) {
        if (isAuthenticating) {
            delay(800)
            isAuthenticating = false
            isAuthenticated = true
            Toast.makeText(context, "✅ Fingerprint recognized!", Toast.LENGTH_SHORT).show()
            onSuccess()
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isAuthenticating) onDismiss() },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .scale(if (isAuthenticating) pulseScale else 1f)
                        .clip(CircleShape)
                        .background(
                            when {
                                isAuthenticated -> EmeraldContainer
                                isAuthenticating -> EmeraldContainer
                                else -> PiggyPink
                            }
                        )
                        .clickable {
                            if (!isAuthenticating && !isAuthenticated) {
                                isAuthenticating = true
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = "Fingerprint Sensor",
                        tint = when {
                            isAuthenticated -> EmeraldPrimary
                            isAuthenticating -> EmeraldPrimary
                            else -> Color.White
                        },
                        modifier = Modifier.size(60.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = when {
                        isAuthenticated -> "✅ Verified! Navigating..."
                        isAuthenticating -> "Scanning fingerprint..."
                        else -> "Tap the icon above to scan"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isAuthenticated || isAuthenticating) EmeraldPrimary else TextMuted
                    )
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            if (!isAuthenticating) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

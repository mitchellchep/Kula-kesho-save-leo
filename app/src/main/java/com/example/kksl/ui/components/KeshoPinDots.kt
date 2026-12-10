package com.example.kksl.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.kksl.ui.theme.BorderLight
import com.example.kksl.ui.theme.EmeraldPrimary

@Composable
fun KeshoPinDots(
    pinLength: Int,
    modifier: Modifier = Modifier,
    maxLength: Int = 4
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until maxLength) {
            val isFilled = i < pinLength
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(
                        if (isFilled) EmeraldPrimary else Color.Transparent
                    )
                    .border(
                        width = 2.dp,
                        color = if (isFilled) EmeraldPrimary else BorderLight,
                        shape = CircleShape
                    )
            )
        }
    }
}

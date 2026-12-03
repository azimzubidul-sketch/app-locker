package com.nijer.applocker.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BENGALI_DIGITS = listOf("০", "১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯")

/** ৪ ঘরের পিনের গোল ডট (ভরা/খালি)। */
@Composable
fun PinDots(enteredLength: Int, length: Int = 4, error: Boolean = false) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(length) { index ->
            val filled = index < enteredLength
            androidx.compose.foundation.Canvas(modifier = Modifier.size(22.dp)) {
                drawCircle(
                    color = when {
                        error -> androidx.compose.ui.graphics.Color(0xFFB3261E)
                        filled -> androidx.compose.ui.graphics.Color(0xFF00695C)
                        else -> androidx.compose.ui.graphics.Color(0xFFBDBDBD)
                    },
                    radius = size.minDimension / 2f
                )
            }
        }
    }
}

/**
 * বড় বোতামের পিন প্যাড। বোতামে বাংলা সংখ্যা দেখায়, ভেতরে ইংরেজি সংখ্যা জমা হয়।
 * [onDigit] — সংখ্যা চাপলে; [onDelete] — মুছুন চাপলে।
 */
@Composable
fun PinPad(
    onDigit: (String) -> Unit,
    onDelete: () -> Unit,
    enabled: Boolean = true
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        for (row in 0..2) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (col in 1..3) {
                    val digit = row * 3 + col
                    PinKey(label = BENGALI_DIGITS[digit], enabled = enabled) { onDigit(digit.toString()) }
                }
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.size(76.dp))
            PinKey(label = BENGALI_DIGITS[0], enabled = enabled) { onDigit("0") }
            PinKey(label = "⌫", enabled = enabled, onClick = onDelete)
        }
    }
}

@Composable
private fun PinKey(label: String, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(76.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Text(text = label, fontSize = 28.sp, fontWeight = FontWeight.Bold)
    }
}


package com.nijer.applocker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nijer.applocker.data.PinStore
import com.nijer.applocker.ui.components.PinDots
import com.nijer.applocker.ui.components.PinPad

/**
 * প্রথমবারের সেটআপ: ধাপ ১ — ৪ সংখ্যার পিন + নিশ্চিত করা; ধাপ ২ — নিরাপত্তা
 * প্রশ্ন ও উত্তর (পিন ভুলে গেলে পিন ফেরত পাওয়ার একমাত্র উপায়)।
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(pinStore: PinStore, onDone: () -> Unit) {
    var step by remember { mutableStateOf(1) }
    var firstPin by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    var question by remember { mutableStateOf(PinStore.SECURITY_QUESTIONS[0]) }
    var answer by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        Text("অ্যাপ লকার", fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Text(
            "তোমার ফোনের অ্যাপগুলো পিন দিয়ে লক করো",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(32.dp))

        if (step == 1) {
            Text(
                if (firstPin.isEmpty()) "৪ সংখ্যার পিন দাও" else "পিনটা আবার দাও (নিশ্চিত করো)",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(24.dp))
            PinDots(pin.length, error = error.isNotEmpty())
            if (error.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(error, color = MaterialTheme.colorScheme.error, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(24.dp))
            PinPad(
                onDigit = { digit ->
                    if (pin.length < 4) {
                        pin += digit
                        error = ""
                        if (pin.length == 4) {
                            if (firstPin.isEmpty()) {
                                firstPin = pin
                                pin = ""
                            } else if (pin == firstPin) {
                                step = 2
                                pin = ""
                            } else {
                                error = "দুইবারের পিন মিলছে না, আবার দাও"
                                firstPin = ""
                                pin = ""
                            }
                        }
                    }
                },
                onDelete = { pin = pin.dropLast(1) }
            )
        } else {
            Text("নিরাপত্তা প্রশ্ন বাছো", fontSize = 20.sp, fontWeight = FontWeight.Medium)
            Text(
                "পিন ভুলে গেলে এই প্রশ্নের উত্তর দিয়ে পিন বদলাতে পারবে। উত্তরটা মনে রেখো।",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(20.dp))

            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(
                    value = question,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("প্রশ্ন") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    PinStore.SECURITY_QUESTIONS.forEach { q ->
                        DropdownMenuItem(
                            text = { Text(q) },
                            onClick = { question = q; expanded = false }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = answer,
                onValueChange = { answer = it },
                label = { Text("উত্তর লেখো") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            if (error.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(error, color = MaterialTheme.colorScheme.error, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    if (answer.trim().length < 2) {
                        error = "উত্তরটা অন্তত ২ অক্ষরের হতে হবে"
                    } else {
                        pinStore.setup(firstPin, question, answer)
                        onDone()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("সেটআপ শেষ করো", fontSize = 18.sp)
            }
        }
    }
}

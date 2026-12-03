package com.nijer.applocker.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
 * পিন ভুলে গেলে: নিরাপত্তা প্রশ্নের উত্তর দিলে নতুন পিন বসানো যায়।
 * উত্তর না জানলে পিন ফেরত পাওয়ার আর কোনো উপায় নেই (ইচ্ছাকৃতভাবেই)।
 */
@Composable
fun ForgotPinScreen(pinStore: PinStore, onDone: () -> Unit, onBack: () -> Unit) {
    var answer by remember { mutableStateOf("") }
    var step by remember { mutableStateOf(1) } // 1 = উত্তর দেওয়া, 2 = নতুন পিন (দুইবার দেওয়া)
    var firstPin by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        Text("পিন ভুলে গেছো?", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        if (step == 1) {
            Text(
                pinStore.securityQuestion,
                fontSize = 19.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(20.dp))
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
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    if (pinStore.verifySecurityAnswer(answer)) {
                        step = 2
                        error = ""
                    } else {
                        error = "উত্তর ভুল হয়েছে, আবার চেষ্টা করো"
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) { Text("যাচাই করো", fontSize = 18.sp) }
        } else {
            Text(
                if (firstPin.isEmpty()) "নতুন পিন দাও" else "নতুন পিন আবার দাও",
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
                                pinStore.resetPinWithSecurityAnswer(answer, pin)
                                onDone()
                            } else {
                                error = "দুইবারের পিন মিলছে না"
                                firstPin = ""
                                pin = ""
                            }
                        }
                    }
                },
                onDelete = { pin = pin.dropLast(1) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("ফিরে যাও", fontSize = 17.sp)
        }
    }
}

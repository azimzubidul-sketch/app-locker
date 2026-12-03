package com.nijer.applocker

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nijer.applocker.data.LockManager
import com.nijer.applocker.data.PinStore
import com.nijer.applocker.ui.components.PinDots
import com.nijer.applocker.ui.components.PinPad
import com.nijer.applocker.ui.theme.AppLockerTheme
import kotlinx.coroutines.delay

/**
 * লক করা অ্যাপ খুললে এই পূর্ণ-স্ক্রিন পিন প্যাড আসে।
 * Back বোতামে বন্ধ হয় না — সঠিক পিন দিলেই শুধু অ্যাপ খুলবে।
 * ৫ বার ভুল পিন দিলে ৩০ সেকেন্ডের জন্য প্যাড বন্ধ থাকে।
 */
class LockActivity : ComponentActivity() {

    companion object {
        const val EXTRA_PACKAGE = "locked_package"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val lockedPackage = intent.getStringExtra(EXTRA_PACKAGE) ?: run { finish(); return }
        val pinStore = PinStore(applicationContext)
        val appLabel = try {
            val info = packageManager.getApplicationInfo(lockedPackage, 0)
            packageManager.getApplicationLabel(info).toString()
        } catch (e: PackageManager.NameNotFoundException) {
            lockedPackage
        }
        LockManager.lockScreenShowing = true
        setContent {
            AppLockerTheme {
                LockScreen(
                    appLabel = appLabel,
                    pinStore = pinStore,
                    onUnlocked = {
                        LockManager.unlock(lockedPackage)
                        LockManager.lockScreenShowing = false
                        finish()
                    },
                    onForgotPin = {
                        LockManager.lockScreenShowing = false
                        val intent = Intent(this, MainActivity::class.java).apply {
                            putExtra(MainActivity.EXTRA_START_FORGOT, true)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        }
                        startActivity(intent)
                        finish()
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        LockManager.lockScreenShowing = false
        super.onDestroy()
    }
}

@Composable
private fun LockScreen(
    appLabel: String,
    pinStore: PinStore,
    onUnlocked: () -> Unit,
    onForgotPin: () -> Unit
) {
    // Back চাপলে কিছুই হবে না — লক এড়ানো যাবে না।
    BackHandler(enabled = true) { }

    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var wrongAttempts by remember { mutableStateOf(0) }
    var lockoutSeconds by remember { mutableStateOf(0) }

    if (lockoutSeconds > 0) {
        LaunchedEffect(lockoutSeconds) {
            delay(1000)
            lockoutSeconds--
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(appLabel, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("এই অ্যাপটি লক করা আছে", fontSize = 17.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("খুলতে পিন দাও", fontSize = 17.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(28.dp))
        PinDots(pin.length, error = error.isNotEmpty())
        if (error.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(error, color = MaterialTheme.colorScheme.error, fontSize = 16.sp)
        }
        if (lockoutSeconds > 0) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "অনেকবার ভুল হয়েছে — $lockoutSeconds সেকেন্ড পরে আবার চেষ্টা করো",
                color = MaterialTheme.colorScheme.error,
                fontSize = 16.sp
            )
        }
        Spacer(modifier = Modifier.height(28.dp))
        PinPad(
            enabled = lockoutSeconds == 0,
            onDigit = { digit ->
                if (pin.length < 4) {
                    pin += digit
                    error = ""
                    if (pin.length == 4) {
                        if (pinStore.verifyMasterPin(pin)) {
                            onUnlocked()
                        } else {
                            wrongAttempts++
                            if (wrongAttempts >= 5) {
                                lockoutSeconds = 30
                                wrongAttempts = 0
                                error = "৫ বার ভুল পিন দেওয়া হয়েছে"
                            } else {
                                error = "ভুল পিন! আবার চেষ্টা করো"
                            }
                            pin = ""
                        }
                    }
                }
            },
            onDelete = { pin = pin.dropLast(1) }
        )
        Spacer(modifier = Modifier.height(24.dp))
        TextButton(onClick = onForgotPin) {
            Text("পিন ভুলে গেছো?", fontSize = 16.sp)
        }
    }
}

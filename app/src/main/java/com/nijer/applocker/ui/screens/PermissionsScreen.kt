package com.nijer.applocker.ui.screens

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.nijer.applocker.LockActivity
import com.nijer.applocker.admin.AdminHelper
import com.nijer.applocker.data.DiagStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * পারমিশন গাইড: লকার ঠিকমতো কাজ করতে যে ৪টি অনুমতি লাগে, প্রতিটার
 * পাশে সরাসরি সিস্টেম সেটিংস খোলার বোতাম।
 */
@Composable
fun PermissionsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var tick by remember { mutableStateOf(0) }

    // সিস্টেম সেটিংস থেকে ফিরে এলে অবস্থা আবার দেখা (ON/OFF আপডেট)।
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) tick++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    @Suppress("UNUSED_VARIABLE")
    val refresh = tick // tick বদলালে নিচের check-গুলো আবার চলবে

    val accessibilityOn = remember(tick) { isAccessibilityEnabled(context) }
    val overlayOn = remember(tick) { Settings.canDrawOverlays(context) }
    val batteryOk = remember(tick) { isIgnoringBatteryOptimizations(context) }
    val adminOn = remember(tick) { AdminHelper.isAdminActive(context) }

    // ডায়াগনস্টিক হার্টবিট (সার্ভিস চালু হলে/ইভেন্ট এলে লেখা হয়)।
    val diagCreatedAt = remember(tick) { DiagStore(context).createdAt }
    val diagConnectedAt = remember(tick) { DiagStore(context).connectedAt }
    val diagLastEventAt = remember(tick) { DiagStore(context).lastEventAt }
    val diagEventCount = remember(tick) { DiagStore(context).eventCount }
    val diagLastPackage = remember(tick) { DiagStore(context).lastPackage }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())
    ) {
        Text("পারমিশন", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(
            "লকার ঠিকমতো কাজ করতে নিচের অনুমতিগুলো একে একে চালু করো।",
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        PermissionCard(
            title = "১. Accessibility Service",
            description = "কোন অ্যাপ খোলা হচ্ছে তা দেখার জন্য। এটা ছাড়া লক কাজ করবে না।",
            granted = accessibilityOn,
            buttonText = "Accessibility খোলো",
            onClick = {
                context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        )
        DiagCard(
            settingsEnabled = accessibilityOn,
            createdAt = diagCreatedAt,
            connectedAt = diagConnectedAt,
            lastEventAt = diagLastEventAt,
            eventCount = diagEventCount,
            lastPackage = diagLastPackage,
            onTestPinScreen = {
                // শুধু পরীক্ষা: Chrome-এর জন্য পিন স্ক্রিন খোলা হয়।
                // সঠিক পিন দিলে Chrome ৬০ সেকেন্ডের জন্য আনলক হবে — ক্ষতি নেই।
                val intent = Intent(context, LockActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    putExtra(LockActivity.EXTRA_PACKAGE, "com.android.chrome")
                }
                context.startActivity(intent)
            }
        )
        PermissionCard(
            title = "২. অন্য অ্যাপের উপরে দেখানো",
            description = "লক করা অ্যাপের উপরে পিনের স্ক্রিন দেখাতে লাগে।",
            granted = overlayOn,
            buttonText = "সেটিংস খোলো",
            onClick = {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}")
                )
                context.startActivity(intent)
            }
        )
        PermissionCard(
            title = "৩. ব্যাটারি অপটিমাইজেশন বন্ধ",
            description = "ফোন যাতে ব্যাটারি বাঁচাতে লকারকে বন্ধ করে না দেয়।",
            granted = batteryOk,
            buttonText = "সেটিংস খোলো",
            onClick = {
                val intent = Intent(
                    Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:${context.packageName}")
                )
                context.startActivity(intent)
            }
        )
        PermissionCard(
            title = "৪. Device Admin (আনইনস্টল সুরক্ষা)",
            description = "চালু থাকলে পাসওয়ার্ড ছাড়া অ্যাপ আনইনস্টল করা যাবে না। সেটিংস স্ক্রিন থেকেও চালু করা যায়।",
            granted = adminOn,
            buttonText = "Device Admin খোলো",
            onClick = {
                // Device Admin চালু করতে Activity দরকার; এখানে Context থেকে খোলা হলে
                // NEW_TASK ফ্ল্যাগ লাগে।
                val activity = context as? android.app.Activity
                if (activity != null) {
                    activity.startActivityForResult(AdminHelper.requestAdminIntent(activity), 1001)
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("ফিরে যাও", fontSize = 17.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "নোট: লক করা অ্যাপ খুলে পিন না দিলে অ্যাপ খুলবে না — এটাই স্বাভাবিক।",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun isAccessibilityEnabled(context: Context): Boolean {
    val manager = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
    val enabled = manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_GENERIC)
    return enabled.any { it.resolveInfo.serviceInfo.packageName == context.packageName }
}

private fun isIgnoringBatteryOptimizations(context: Context): Boolean {
    val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    return pm.isIgnoringBatteryOptimizations(context.packageName)
}

@Composable
private fun DiagCard(
    settingsEnabled: Boolean,
    createdAt: Long,
    connectedAt: Long,
    lastEventAt: Long,
    eventCount: Int,
    lastPackage: String,
    onTestPinScreen: () -> Unit
) {
    val alive = connectedAt > 0L
    val created = createdAt > 0L
    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("ডায়াগনস্টিক — সার্ভিস পরীক্ষা", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("সার্ভিস আসলেই চলছে কি না এখানে দেখা যাবে।", fontSize = 15.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                if (settingsEnabled) "১. সেটিংসে চালু: ✓ হ্যাঁ"
                else "১. সেটিংসে চালু: ✗ না — Accessibility খোলো থেকে অন করো",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = if (settingsEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                if (created) "২. সার্ভিস তৈরি হয়েছে: ✓ ${formatTime(createdAt)}"
                else "২. সার্ভিস তৈরি হয়েছে: ✗ হয়নি — সার্ভিস onCreate-এই মরছে",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = if (created) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                if (alive) "৩. সার্ভিস যুক্ত হয়েছে: ✓ ${formatTime(connectedAt)}"
                else "৩. সার্ভিস যুক্ত হয়েছে: ✗ হয়নি — কোনো heartbeat আসে নি",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = if (alive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text("মোট ইভেন্ট: $eventCount", fontSize = 15.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                if (lastEventAt > 0L) "শেষ ইভেন্ট: ${formatTime(lastEventAt)} — $lastPackage"
                else "কোনো ইভেন্ট আসে নি",
                fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onTestPinScreen, modifier = Modifier.fillMaxWidth()) {
                Text("PIN screen test koro", fontSize = 16.sp)
            }
        }
    }
}

private fun formatTime(millis: Long): String {
    if (millis <= 0L) return "—"
    return SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(millis))
}

@Composable
private fun PermissionCard(
    title: String,
    description: String,
    granted: Boolean,
    buttonText: String,
    onClick: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(description, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                if (granted) "✓ চালু আছে" else "✗ এখনো চালু হয়নি",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
                Text(buttonText, fontSize = 16.sp)
            }
        }
    }
}

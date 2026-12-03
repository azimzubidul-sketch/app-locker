package com.nijer.applocker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import com.nijer.applocker.data.AppInfo
import com.nijer.applocker.data.AppRepository
import com.nijer.applocker.data.PinStore
import com.nijer.applocker.ui.components.AppIcon

/**
 * মূল স্ক্রিন: উপরে ব্রাউজার, নিচে অন্যান্য অ্যাপ। প্রতিটার পাশে লক সুইচ।
 * দ্রুত বোতাম: সব ব্রাউজার লক / Play Store লক।
 */
@Composable
fun MainScreen(
    pinStore: PinStore,
    appRepository: AppRepository,
    onOpenPermissions: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var locked by remember { mutableStateOf<Set<String>>(emptySet()) }
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        apps = appRepository.loadApps()
        locked = pinStore.lockedPackages
    }

    fun toggle(pkg: String, value: Boolean) {
        pinStore.setLocked(pkg, value)
        locked = pinStore.lockedPackages
    }

    val filtered = apps.filter { query.isBlank() || it.label.contains(query, ignoreCase = true) }
    val browsers = filtered.filter { it.isBrowser }
    val others = filtered.filter { !it.isBrowser }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("অ্যাপ লকার", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(
            "যে অ্যাপ লক করবে, তার পাশের সুইচ অন করো। লক করা অ্যাপ খুলতে পিন লাগবে।",
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "লক করা আছে: ${locked.size}টি অ্যাপ",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val pkgs = appRepository.browsers(apps).map { it.packageName }
                            pinStore.setLockedMany(pkgs, true)
                            locked = pinStore.lockedPackages
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("সব ব্রাউজার লক করো", fontSize = 14.sp) }
                    OutlinedButton(
                        onClick = {
                            pinStore.setLocked(PinStore.PLAY_STORE_PACKAGE, true)
                            locked = pinStore.lockedPackages
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Play Store লক করো", fontSize = 14.sp) }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onOpenPermissions, modifier = Modifier.weight(1f)) {
                        Text("পারমিশন", fontSize = 14.sp)
                    }
                    OutlinedButton(onClick = onOpenSettings, modifier = Modifier.weight(1f)) {
                        Text("সেটিংস", fontSize = 14.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("অ্যাপ খুঁজো") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (browsers.isNotEmpty()) {
                item { Text("ব্রাউজার", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 6.dp)) }
                items(browsers, key = { it.packageName }) { app ->
                    AppRow(app, locked.contains(app.packageName)) { toggle(app.packageName, it) }
                }
            }
            if (others.isNotEmpty()) {
                item { Text("অন্যান্য অ্যাপ", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 6.dp)) }
                items(others, key = { it.packageName }) { app ->
                    AppRow(app, locked.contains(app.packageName)) { toggle(app.packageName, it) }
                }
            }
            if (filtered.isEmpty()) {
                item { Text("কোনো অ্যাপ পাওয়া যায়নি", modifier = Modifier.padding(16.dp)) }
            }
        }
    }
}

@Composable
private fun AppRow(app: AppInfo, isLocked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIcon(app.packageName)
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(app.label, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(app.packageName, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = isLocked, onCheckedChange = onToggle)
    }
}

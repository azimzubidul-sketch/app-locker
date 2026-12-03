package com.nijer.applocker.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nijer.applocker.admin.AdminHelper
import com.nijer.applocker.data.PinStore
import com.nijer.applocker.ui.components.PinDots
import com.nijer.applocker.ui.components.PinPad

/**
 * সেটিংস: পিন বদলানো, আনইনস্টল পাসওয়ার্ড, আনইনস্টল প্রোটেকশন,
 * Settings অ্যাপ লক, নিরাপত্তা প্রশ্ন — সব এক জায়গায়।
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(pinStore: PinStore, onBack: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? android.app.Activity

    var protectionOn by remember { mutableStateOf(pinStore.uninstallProtectionOn) }
    var lockSettings by remember { mutableStateOf(pinStore.lockSettingsApp) }
    var message by remember { mutableStateOf("") }

    // কোন ডায়ালগ খোলা: null / "master" / "uninstall" / "protection_off" / "securityq"
    var dialog by remember { mutableStateOf<String?>(null) }
    var dialogStep by remember { mutableStateOf(0) }
    var dialogPin by remember { mutableStateOf("") }
    var dialogFirst by remember { mutableStateOf("") }
    var dialogOld by remember { mutableStateOf("") }
    var dialogError by remember { mutableStateOf("") }
    var question by remember { mutableStateOf(pinStore.securityQuestion) }
    var answer by remember { mutableStateOf("") }
    var questionExpanded by remember { mutableStateOf(false) }

    fun openDialog(kind: String) {
        dialog = kind
        dialogStep = 0
        dialogPin = ""
        dialogFirst = ""
        dialogOld = ""
        dialogError = ""
        answer = ""
        question = pinStore.securityQuestion
    }

    fun closeDialog() {
        dialog = null
        dialogPin = ""
        dialogFirst = ""
        dialogOld = ""
        dialogError = ""
    }

    val adminLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (AdminHelper.isAdminActive(context)) {
            pinStore.uninstallProtectionOn = true
            protectionOn = true
            message = "আনইনস্টল প্রোটেকশন চালু হয়েছে"
        } else {
            message = "Device Admin চালু হয়নি, তাই প্রোটেকশন চালু হয়নি"
        }
    }

    fun onProtectionToggle(wantOn: Boolean) {
        if (wantOn) {
            if (AdminHelper.isAdminActive(context)) {
                pinStore.uninstallProtectionOn = true
                protectionOn = true
                message = "আনইনস্টল প্রোটেকশন চালু হয়েছে"
            } else if (activity != null) {
                adminLauncher.launch(AdminHelper.requestAdminIntent(activity))
            }
        } else {
            // বন্ধ করতে হলে আগে আনইনস্টল পিন মেলাতে হবে।
            openDialog("protection_off")
        }
    }

    /** পিন ডায়ালগে ৪ সংখ্যা পূর্ণ হলে যা হবে — ডায়ালগ ও ধাপ অনুযায়ী। */
    fun onDialogPinComplete(entered: String) {
        when (dialog) {
            "master" -> when (dialogStep) {
                0 -> if (pinStore.verifyMasterPin(entered)) {
                    dialogOld = entered
                    dialogStep = 1; dialogPin = ""; dialogError = ""
                } else dialogError = "পুরনো পিন ভুল হয়েছে"
                1 -> { dialogFirst = entered; dialogStep = 2; dialogPin = "" }
                2 -> if (entered == dialogFirst) {
                    if (pinStore.changeMasterPin(dialogOld, entered)) {
                        message = "মাস্টার পিন বদলে গেছে"
                    } else {
                        message = "পিন বদলানো যায়নি, আবার চেষ্টা করো"
                    }
                    closeDialog()
                } else {
                    dialogError = "দুইবারের পিন মিলছে না"
                    dialogStep = 1; dialogPin = ""; dialogFirst = ""
                }
            }
            "uninstall" -> when (dialogStep) {
                0 -> if (pinStore.verifyMasterPin(entered)) {
                    dialogStep = 1; dialogPin = ""; dialogError = ""
                } else dialogError = "মাস্টার পিন ভুল হয়েছে"
                1 -> { dialogFirst = entered; dialogStep = 2; dialogPin = "" }
                2 -> if (entered == dialogFirst) {
                    pinStore.setUninstallPin(entered)
                    message = "আনইনস্টল পাসওয়ার্ড বদলে গেছে"
                    closeDialog()
                } else {
                    dialogError = "দুইবারের পিন মিলছে না"
                    dialogStep = 1; dialogPin = ""; dialogFirst = ""
                }
            }
            "protection_off" -> {
                if (pinStore.verifyUninstallPin(entered)) {
                    AdminHelper.removeAdmin(context)
                    pinStore.uninstallProtectionOn = false
                    protectionOn = false
                    message = "আনইনস্টল প্রোটেকশন বন্ধ হয়েছে — এখন অ্যাপ আনইনস্টল করা যাবে"
                    closeDialog()
                } else dialogError = "আনইনস্টল পাসওয়ার্ড ভুল হয়েছে"
            }
            "securityq" -> when (dialogStep) {
                0 -> if (pinStore.verifyMasterPin(entered)) {
                    dialogStep = 1; dialogPin = ""; dialogError = ""
                } else dialogError = "মাস্টার পিন ভুল হয়েছে"
                1 -> { /* উত্তর নিচের ফর্মের বোতামে সংরক্ষণ হয় */ }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())
    ) {
        Text("সেটিংস", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        if (message.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) { Text(message, modifier = Modifier.padding(14.dp), fontSize = 15.sp) }
            Spacer(modifier = Modifier.height(12.dp))
        }

        SettingButton("মাস্টার পিন বদলাও", "লক খোলার ৪ সংখ্যার পিন") { openDialog("master") }
        SettingButton(
            "আনইনস্টল পাসওয়ার্ড বদলাও",
            if (pinStore.hasCustomUninstallPin) "আলাদা আনইনস্টল পাসওয়ার্ড সেট করা আছে"
            else "এখন মাস্টার পিনই আনইনস্টল পাসওয়ার্ড — আলাদা করতে চাইলে এখানে বদলাও"
        ) { openDialog("uninstall") }
        SettingButton("নিরাপত্তা প্রশ্ন বদলাও", "পিন ভুলে গেলে ফেরত পাওয়ার উপায়") { openDialog("securityq") }

        Spacer(modifier = Modifier.height(8.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("আনইনস্টল প্রোটেকশন", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "চালু থাকলে পাসওয়ার্ড ছাড়া এই অ্যাপ আনইনস্টল করা যাবে না।",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = protectionOn,
                        onCheckedChange = { onProtectionToggle(it) }
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Settings অ্যাপ লক করো", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "চালু থাকলে ফোনের Settings খুলতেও পিন লাগবে — যাতে Settings দিয়ে লকার বন্ধ করা না যায়।",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = lockSettings,
                        onCheckedChange = {
                            lockSettings = it
                            pinStore.lockSettingsApp = it
                            pinStore.setLocked(PinStore.SETTINGS_PACKAGE, it)
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("একবার পিন দিলে কতক্ষণ খোলা থাকবে?", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(
                    "সঠিক পিন দেওয়ার পর ওই অ্যাপ ৬০ সেকেন্ডের জন্য খোলা থাকবে। " +
                        "৬০ সেকেন্ড পরে আবার খুললে আবার পিন চাইবে। ফোন রিস্টার্ট হলে সব অ্যাপেই আবার পিন লাগবে।",
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("আনইনস্টল করবো যেভাবে", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(
                    "১) এই অ্যাপ খুলে সেটিংসে যাও\n" +
                        "২) আনইনস্টল প্রোটেকশন বন্ধ করো — আনইনস্টল পাসওয়ার্ড দিতে হবে\n" +
                        "৩) তারপর ফোনের Settings → Apps থেকে অ্যাপ আনইনস্টল করো",
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "সতর্কতা: পিন ও নিরাপত্তা প্রশ্নের উত্তর — দুটোই ভুলে গেলে আর " +
                        "Device Admin চালু থাকলে এই অ্যাপ নিজে খুলে বন্ধ করা যাবে না। " +
                        "তখন factory reset ছাড়া উপায় থাকবে না। তাই উত্তরটা কোথাও লিখে রাখো।",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("ফিরে যাও", fontSize = 17.sp)
        }
    }

    // ---------- পিন ডায়ালগ ----------
    if (dialog != null) {
        val title = when (dialog) {
            "master" -> when (dialogStep) {
                0 -> "পুরনো মাস্টার পিন দাও"
                1 -> "নতুন পিন দাও"
                else -> "নতুন পিন আবার দাও"
            }
            "uninstall" -> when (dialogStep) {
                0 -> "মাস্টার পিন দাও"
                1 -> "নতুন আনইনস্টল পাসওয়ার্ড দাও"
                else -> "আবার দাও (নিশ্চিত করো)"
            }
            "protection_off" -> "আনইনস্টল পাসওয়ার্ড দাও"
            "securityq" -> when (dialogStep) {
                0 -> "মাস্টার পিন দাও"
                else -> "নতুন নিরাপত্তা প্রশ্ন বাছো"
            }
            else -> ""
        }
        AlertDialog(
            onDismissRequest = { closeDialog() },
            title = { Text(title, fontSize = 18.sp) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (dialog == "securityq" && dialogStep == 1) {
                        ExposedDropdownMenuBox(
                            expanded = questionExpanded,
                            onExpandedChange = { questionExpanded = !questionExpanded }
                        ) {
                            OutlinedTextField(
                                value = question,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("প্রশ্ন") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = questionExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = questionExpanded,
                                onDismissRequest = { questionExpanded = false }
                            ) {
                                PinStore.SECURITY_QUESTIONS.forEach { q ->
                                    DropdownMenuItem(
                                        text = { Text(q) },
                                        onClick = { question = q; questionExpanded = false }
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = answer,
                            onValueChange = { answer = it },
                            label = { Text("উত্তর লেখো") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        if (dialogError.isNotEmpty()) {
                            Text(dialogError, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
                        }
                    } else {
                        PinDots(dialogPin.length, error = dialogError.isNotEmpty())
                        if (dialogError.isNotEmpty()) {
                            Text(dialogError, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        PinPad(
                            onDigit = { digit ->
                                if (dialogPin.length < 4) {
                                    val next = dialogPin + digit
                                    dialogPin = next
                                    if (next.length == 4) onDialogPinComplete(next)
                                }
                            },
                            onDelete = { dialogPin = dialogPin.dropLast(1) }
                        )
                    }
                }
            },
            confirmButton = {
                if (dialog == "securityq" && dialogStep == 1) {
                    TextButton(onClick = {
                        if (answer.trim().length < 2) {
                            dialogError = "উত্তরটা অন্তত ২ অক্ষরের হতে হবে"
                        } else {
                            pinStore.changeSecurityQuestion(question, answer)
                            message = "নিরাপত্তা প্রশ্ন বদলে গেছে"
                            closeDialog()
                        }
                    }) { Text("সংরক্ষণ করো") }
                }
            },
            dismissButton = {
                TextButton(onClick = { closeDialog() }) { Text("বাতিল") }
            }
        )
    }
}

@Composable
private fun SettingButton(title: String, subtitle: String, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onClick) { Text("খোলো") }
        }
    }
}

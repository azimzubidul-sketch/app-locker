package com.nijer.applocker.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * ফোন রিস্টার্ট হলে লকার আবার চালু করা। AccessibilityService-কে Android
 * নিজেই আবার চালু করে (যদি সেটিংসে অন থাকে); এখানে শুধু foreground
 * service-টা আবার চালু করা হয়।
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        try {
            context.startForegroundService(Intent(context, LockerForegroundService::class.java))
        } catch (e: Exception) {
            // Android 12+ রিস্টার্টের পরপর FGS চালু করতে বাধা দিতে পারে;
            // ব্যবহারকারী অ্যাপ খুললেই (বা AccessibilityService চালু হলেই) আবার চলবে।
        }
    }
}

package com.nijer.applocker.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.nijer.applocker.LockActivity
import com.nijer.applocker.data.DiagStore
import com.nijer.applocker.data.LockManager
import com.nijer.applocker.data.PinStore

/**
 * কোন অ্যাপ সামনে (foreground) এলো তা দেখে। লক করা অ্যাপ সামনে এলে এবং
 * ছাড়ের সময় (grace) শেষ হয়ে গেলে পিনের স্ক্রিন (LockActivity) খুলে দেয়।
 * স্ক্রিনের ভেতরের লেখা পড়া হয় না (canRetrieveWindowContent=false)।
 */
class LockerAccessibilityService : AccessibilityService() {

    private lateinit var pinStore: PinStore
    private lateinit var diagStore: DiagStore

    override fun onCreate() {
        super.onCreate()
        pinStore = PinStore(applicationContext)
        diagStore = DiagStore(applicationContext)
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        // ডায়াগনস্টিক হার্টবিট: সার্ভিস যে আসলেই যুক্ত হয়েছে তার প্রমাণ।
        try {
            diagStore.recordConnected()
        } catch (e: Exception) {
            // ডায়াগনস্টিক লেখা কখনোই সার্ভিসকে থামাবে না।
        }
        // লকার যাতে ব্যাকগ্রাউন্ডে মরে না যায়, foreground service চালু রাখা।
        try {
            startForegroundService(Intent(this, LockerForegroundService::class.java))
        } catch (e: Exception) {
            // Android 12+ ব্যাকগ্রাউন্ড সীমাবদ্ধতায় কখনো বাধা দিতে পারে;
            // তখনও AccessibilityService নিজে চলতে থাকে, লক কাজ করবে।
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        // ডায়াগনস্টিক: প্রতিটা ইভেন্ট লক/ফিল্টার করার আগেই গোনা হয় —
        // এতে বোঝা যায় সার্ভিস ইভেন্ট পাচ্ছে কি না।
        try {
            if (::diagStore.isInitialized) {
                diagStore.recordEvent(event.packageName?.toString() ?: "?")
            }
        } catch (e: Exception) {
            // ডায়াগনস্টিক লেখা কখনোই লককে থামাবে না।
        }
        if (!::pinStore.isInitialized) return
        if (!pinStore.isSetupDone) return
        if (LockManager.lockScreenShowing) return

        val packageName = event.packageName?.toString() ?: return
        if (packageName == this.packageName) return // নিজের অ্যাপে পিন নয়
        if (packageName == "com.android.systemui") return

        if (!pinStore.isLocked(packageName)) return
        if (LockManager.isUnlocked(packageName)) return

        val intent = Intent(this, LockActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(LockActivity.EXTRA_PACKAGE, packageName)
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            // ব্যাকগ্রাউন্ড থেকে Activity খুলতে বাধা পেলে কিছু করার নেই;
            // পরের window-state পরিবর্তনে আবার চেষ্টা হবে।
        }
    }

    override fun onInterrupt() {
        // কিছু করার নেই।
    }
}

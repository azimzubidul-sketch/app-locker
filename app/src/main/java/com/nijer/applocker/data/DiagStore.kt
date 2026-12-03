package com.nijer.applocker.data

import android.content.Context

/**
 * ডায়াগনস্টিক হার্টবিট: AccessibilityService আসলেই চলছে কি না তা
 * দেখার জন্য। সাধারণ (plain) SharedPreferences ব্যবহার করা হয়েছে,
 * যাতে সার্ভিসের ভেতর থেকে লেখা কখনোই ক্র্যাশ না করে।
 * শুধু ডিবাগ তথ্য — পিন বা লক করা অ্যাপের তালিকা এখানে থাকে না।
 */
class DiagStore(context: Context) {

    private val prefs = context.getSharedPreferences("applocker_diag", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_CREATED_AT = "created_at"
        private const val KEY_CONNECTED_AT = "connected_at"
        private const val KEY_LAST_EVENT_AT = "last_event_at"
        private const val KEY_EVENT_COUNT = "event_count"
        private const val KEY_LAST_PACKAGE = "last_package"
    }

    var createdAt: Long
        get() = prefs.getLong(KEY_CREATED_AT, 0L)
        set(value) = prefs.edit().putLong(KEY_CREATED_AT, value).apply()

    var connectedAt: Long
        get() = prefs.getLong(KEY_CONNECTED_AT, 0L)
        set(value) = prefs.edit().putLong(KEY_CONNECTED_AT, value).apply()

    var lastEventAt: Long
        get() = prefs.getLong(KEY_LAST_EVENT_AT, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_EVENT_AT, value).apply()

    var eventCount: Int
        get() = prefs.getInt(KEY_EVENT_COUNT, 0)
        set(value) = prefs.edit().putInt(KEY_EVENT_COUNT, value).apply()

    var lastPackage: String
        get() = prefs.getString(KEY_LAST_PACKAGE, "") ?: ""
        set(value) = prefs.edit().putString(KEY_LAST_PACKAGE, value).apply()

    /** সার্ভিসের onCreate চললে একবার ডাকা হয় — সার্ভিস তৈরি হয়েছে কি না তার প্রমাণ। */
    fun recordCreated() {
        createdAt = System.currentTimeMillis()
    }

    /** সার্ভিস সিস্টেমের সাথে যুক্ত হলে একবার ডাকা হয়। */
    fun recordConnected() {
        connectedAt = System.currentTimeMillis()
    }

    /** প্রতিটা window-state পরিবর্তনে ডাকা হয় (ফিল্টার করার আগেই)। */
    fun recordEvent(packageName: String) {
        eventCount = eventCount + 1
        lastEventAt = System.currentTimeMillis()
        lastPackage = packageName
    }
}

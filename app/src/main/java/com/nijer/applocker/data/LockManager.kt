package com.nijer.applocker.data

/**
 * কোন অ্যাপ এখন আনলক অবস্থায় আছে (সঠিক পিন দেওয়ার পরের ছাড়ের সময়) —
 * এই অবস্থা শুধু মেমরিতে থাকে, ফোন রিস্টার্ট হলে মুছে যায় (তখন আবার পিন লাগবে)।
 */
object LockManager {
    /** সঠিক পিন দেওয়ার পর কতক্ষণ ওই অ্যাপ আর পিন চাইবে না। */
    const val GRACE_MS: Long = 60_000L

    /** লক স্ক্রিন (LockActivity) এখন খোলা আছে কি — AccessibilityService যাতে
     *  লক স্ক্রিন খোলা থাকতে বারবার নতুন লক স্ক্রিন না খোলে। */
    @Volatile
    var lockScreenShowing: Boolean = false

    private val unlockedUntil = mutableMapOf<String, Long>()

    fun unlock(packageName: String) {
        synchronized(unlockedUntil) {
            unlockedUntil[packageName] = System.currentTimeMillis() + GRACE_MS
        }
    }

    fun isUnlocked(packageName: String): Boolean {
        synchronized(unlockedUntil) {
            val until = unlockedUntil[packageName] ?: return false
            if (System.currentTimeMillis() > until) {
                unlockedUntil.remove(packageName)
                return false
            }
            return true
        }
    }

    fun clearUnlock(packageName: String) {
        synchronized(unlockedUntil) { unlockedUntil.remove(packageName) }
    }
}

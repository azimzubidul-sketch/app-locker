package com.nijer.applocker.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * সব গোপন তথ্য এখানে থাকে। পিন কখনোই সরাসরি (plaintext) সংরক্ষণ করা হয় না —
 * শুধু SHA-256 হ্যাশ + আলাদা random salt রাখা হয়।
 *
 * আনইনস্টল পিন: আলাদা করে সেট না করা থাকলে মাস্টার পিনই আনইনস্টল পিন হিসেবে কাজ করে।
 */
class PinStore(context: Context) {

    private val prefs: SharedPreferences = try {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "applocker_secure",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (e: Exception) {
        // খুব পুরনো/অস্বাভাবিক ডিভাইসে encrypted prefs না খুললে সাধারণ prefs-এ
        // পড়ে যাওয়া — হ্যাশ তবুও plaintext নয়, তাই পিন সরাসরি পড়া যাবে না।
        context.getSharedPreferences("applocker_fallback", Context.MODE_PRIVATE)
    }

    companion object {
        private const val KEY_SETUP_DONE = "setup_done"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_PIN_SALT = "pin_salt"
        private const val KEY_UNINSTALL_PIN_HASH = "uninstall_pin_hash"
        private const val KEY_UNINSTALL_PIN_SALT = "uninstall_pin_salt"
        private const val KEY_SECURITY_QUESTION = "security_question"
        private const val KEY_SECURITY_ANSWER_HASH = "security_answer_hash"
        private const val KEY_SECURITY_ANSWER_SALT = "security_answer_salt"
        private const val KEY_LOCKED_PACKAGES = "locked_packages"
        private const val KEY_UNINSTALL_PROTECTION = "uninstall_protection"
        private const val KEY_LOCK_SETTINGS_APP = "lock_settings_app"

        const val PLAY_STORE_PACKAGE = "com.android.vending"
        const val SETTINGS_PACKAGE = "com.android.settings"

        val SECURITY_QUESTIONS = listOf(
            "তোমার প্রিয় শিক্ষকের নাম কী?",
            "তোমার প্রথম স্কুলের নাম কী?",
            "তোমার প্রিয় খাবার কোনটি?"
        )

        private fun newSalt(): String {
            val bytes = ByteArray(16)
            SecureRandom().nextBytes(bytes)
            return Base64.encodeToString(bytes, Base64.NO_WRAP)
        }

        private fun hash(value: String, salt: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
            val bytes = digest.digest("$salt:$value".toByteArray(Charsets.UTF_8))
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }

    var isSetupDone: Boolean
        get() = prefs.getBoolean(KEY_SETUP_DONE, false)
        set(value) = prefs.edit().putBoolean(KEY_SETUP_DONE, value).apply()

    /** প্রথমবার সেটআপ: মাস্টার পিন + নিরাপত্তা প্রশ্ন/উত্তর একসাথে সংরক্ষণ। */
    fun setup(pin: String, question: String, answer: String) {
        val pinSalt = newSalt()
        val answerSalt = newSalt()
        prefs.edit()
            .putString(KEY_PIN_HASH, hash(pin, pinSalt))
            .putString(KEY_PIN_SALT, pinSalt)
            .putString(KEY_SECURITY_QUESTION, question)
            .putString(KEY_SECURITY_ANSWER_HASH, hash(normalizeAnswer(answer), answerSalt))
            .putString(KEY_SECURITY_ANSWER_SALT, answerSalt)
            .putBoolean(KEY_SETUP_DONE, true)
            .apply()
    }

    fun verifyMasterPin(pin: String): Boolean {
        val salt = prefs.getString(KEY_PIN_SALT, null) ?: return false
        val expected = prefs.getString(KEY_PIN_HASH, null) ?: return false
        return hash(pin, salt) == expected
    }

    /** পুরনো পিন ঠিক থাকলে নতুন পিন বসে, নাহলে false। */
    fun changeMasterPin(oldPin: String, newPin: String): Boolean {
        if (!verifyMasterPin(oldPin)) return false
        val salt = newSalt()
        prefs.edit()
            .putString(KEY_PIN_HASH, hash(newPin, salt))
            .putString(KEY_PIN_SALT, salt)
            .apply()
        return true
    }

    /** আনইনস্টল পিন আলাদা করে সেট করা আছে কি? */
    val hasCustomUninstallPin: Boolean
        get() = prefs.contains(KEY_UNINSTALL_PIN_HASH)

    fun setUninstallPin(pin: String) {
        val salt = newSalt()
        prefs.edit()
            .putString(KEY_UNINSTALL_PIN_HASH, hash(pin, salt))
            .putString(KEY_UNINSTALL_PIN_SALT, salt)
            .apply()
    }

    /** কাস্টম আনইনস্টল পিন না থাকলে মাস্টার পিন দিয়েই যাচাই হয়। */
    fun verifyUninstallPin(pin: String): Boolean {
        val salt = prefs.getString(KEY_UNINSTALL_PIN_SALT, null)
        val expected = prefs.getString(KEY_UNINSTALL_PIN_HASH, null)
        if (salt != null && expected != null) return hash(pin, salt) == expected
        return verifyMasterPin(pin)
    }

    val securityQuestion: String
        get() = prefs.getString(KEY_SECURITY_QUESTION, SECURITY_QUESTIONS[0]) ?: SECURITY_QUESTIONS[0]

    private fun normalizeAnswer(answer: String): String =
        answer.trim().lowercase()

    fun verifySecurityAnswer(answer: String): Boolean {
        val salt = prefs.getString(KEY_SECURITY_ANSWER_SALT, null) ?: return false
        val expected = prefs.getString(KEY_SECURITY_ANSWER_HASH, null) ?: return false
        return hash(normalizeAnswer(answer), salt) == expected
    }

    fun changeSecurityQuestion(question: String, answer: String) {
        val salt = newSalt()
        prefs.edit()
            .putString(KEY_SECURITY_QUESTION, question)
            .putString(KEY_SECURITY_ANSWER_HASH, hash(normalizeAnswer(answer), salt))
            .putString(KEY_SECURITY_ANSWER_SALT, salt)
            .apply()
    }

    /** নিরাপত্তা প্রশ্নের উত্তর ঠিক হলে পিন রিসেট করা যায় (মাস্টার পিন বদলে যায়)। */
    fun resetPinWithSecurityAnswer(answer: String, newPin: String): Boolean {
        if (!verifySecurityAnswer(answer)) return false
        val salt = newSalt()
        prefs.edit()
            .putString(KEY_PIN_HASH, hash(newPin, salt))
            .putString(KEY_PIN_SALT, salt)
            .apply()
        return true
    }

    var lockedPackages: Set<String>
        get() = prefs.getStringSet(KEY_LOCKED_PACKAGES, emptySet()) ?: emptySet()
        set(value) = prefs.edit().putStringSet(KEY_LOCKED_PACKAGES, value).apply()

    fun isLocked(packageName: String): Boolean = lockedPackages.contains(packageName)

    fun setLocked(packageName: String, locked: Boolean) {
        val current = lockedPackages.toMutableSet()
        if (locked) current.add(packageName) else current.remove(packageName)
        lockedPackages = current
    }

    fun setLockedMany(packages: Collection<String>, locked: Boolean) {
        val current = lockedPackages.toMutableSet()
        if (locked) current.addAll(packages) else current.removeAll(packages.toSet())
        lockedPackages = current
    }

    var uninstallProtectionOn: Boolean
        get() = prefs.getBoolean(KEY_UNINSTALL_PROTECTION, false)
        set(value) = prefs.edit().putBoolean(KEY_UNINSTALL_PROTECTION, value).apply()

    var lockSettingsApp: Boolean
        get() = prefs.getBoolean(KEY_LOCK_SETTINGS_APP, false)
        set(value) = prefs.edit().putBoolean(KEY_LOCK_SETTINGS_APP, value).apply()
}

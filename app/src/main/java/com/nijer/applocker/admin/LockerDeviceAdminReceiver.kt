package com.nijer.applocker.admin

import android.app.Activity
import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent

/**
 * Device Admin receiver — শুধু আনইনস্টল আটকানোর জন্য।
 * কোনো পলিসি (force-lock / wipe / পাসওয়ার্ড নিয়ম) চাওয়া হয় না।
 *
 * সৎ সীমা (README-তেও লেখা আছে): Safe Mode, ADB, বা factory reset দিয়ে
 * Android-এর যেকোনো অ্যাপই সরানো যায় — এই সুরক্ষা শুধু সাধারণ (normal)
 * আনইনস্টল আটকায়।
 */
class LockerDeviceAdminReceiver : DeviceAdminReceiver() {
    companion object {
        fun component(context: Context): ComponentName =
            ComponentName(context, LockerDeviceAdminReceiver::class.java)
    }
}

object AdminHelper {

    fun isAdminActive(context: Context): Boolean {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        return dpm.isAdminActive(LockerDeviceAdminReceiver.component(context))
    }

    /** Device Admin চালু করার সিস্টেম স্ক্রিন খোলার Intent। */
    fun requestAdminIntent(activity: Activity): Intent {
        val component = LockerDeviceAdminReceiver.component(activity)
        return Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, component)
            putExtra(
                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "অ্যাপ লকার আনইনস্টল হওয়া আটকাতে Device Admin দরকার। " +
                    "এটা চালু থাকলে পাসওয়ার্ড ছাড়া এই অ্যাপ আনইনস্টল করা যাবে না।"
            )
        }
    }

    /** Device Admin বন্ধ করা — শুধু অ্যাপের ভেতর থেকে, আনইনস্টল পিন মিললে। */
    fun removeAdmin(context: Context) {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        try {
            dpm.removeActiveAdmin(LockerDeviceAdminReceiver.component(context))
        } catch (e: Exception) {
            // ইতিমধ্যে বন্ধ থাকলে কিছু করার নেই।
        }
    }
}

package com.nijer.applocker.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri

data class AppInfo(
    val packageName: String,
    val label: String,
    val isBrowser: Boolean
)

/**
 * ফোনে ইনস্টল করা, খোলা যায় এমন অ্যাপের তালিকা + ব্রাউজার চেনা।
 * ব্রাউজার চেনা হয় দুইভাবে: পরিচিত ব্রাউজার প্যাকেজের তালিকা + যে অ্যাপগুলো
 * http লিংক খুলতে পারে (ACTION_VIEW) সেগুলো।
 */
class AppRepository(private val context: Context) {

    companion object {
        val KNOWN_BROWSERS = setOf(
            "com.android.chrome", "com.chrome.beta", "com.chrome.dev",
            "org.mozilla.firefox", "org.mozilla.firefox_beta", "org.mozilla.fenix",
            "com.microsoft.emmx", "com.opera.browser", "com.opera.mini.native",
            "com.opera.browser.beta", "com.brave.browser", "com.brave.browser_beta",
            "com.sec.android.app.sbrowser", "com.UCMobile.intl", "com.uc.browser",
            "com.vivaldi.browser", "com.kiwibrowser.browser", "app.via",
            "com.duckduckgo.mobile.android", "com.yandex.browser",
            "com.naver.whale", "org.torproject.torbrowser",
            "com.mi.globalbrowser", "com.android.browser",
            "com.ecosia.android", "com.microsoft.edge"
        )
    }

    fun loadApps(): List<AppInfo> {
        val pm = context.packageManager
        val browserPackages = findBrowserPackages(pm)

        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolveInfos = pm.queryIntentActivities(launcherIntent, 0)
        val apps = resolveInfos.mapNotNull { info ->
            val pkg = info.activityInfo.packageName
            if (pkg == context.packageName) return@mapNotNull null // নিজের অ্যাপ বাদ
            val label = info.loadLabel(pm)?.toString() ?: pkg
            AppInfo(pkg, label, browserPackages.contains(pkg) || KNOWN_BROWSERS.contains(pkg))
        }
        // ব্রাউজার আগে, তারপর নামের ক্রমে।
        return apps.sortedWith(compareByDescending<AppInfo> { it.isBrowser }.thenBy { it.label.lowercase() })
    }

    fun browsers(apps: List<AppInfo>): List<AppInfo> = apps.filter { it.isBrowser }

    private fun findBrowserPackages(pm: PackageManager): Set<String> {
        return try {
            val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse("http://www.example.com"))
                .addCategory(Intent.CATEGORY_BROWSABLE)
            pm.queryIntentActivities(viewIntent, PackageManager.MATCH_ALL)
                .map { it.activityInfo.packageName }
                .toSet()
        } catch (e: Exception) {
            emptySet()
        }
    }
}

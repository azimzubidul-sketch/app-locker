package com.nijer.applocker

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nijer.applocker.data.AppRepository
import com.nijer.applocker.data.PinStore
import com.nijer.applocker.service.LockerForegroundService
import com.nijer.applocker.ui.screens.ForgotPinScreen
import com.nijer.applocker.ui.screens.MainScreen
import com.nijer.applocker.ui.screens.PermissionsScreen
import com.nijer.applocker.ui.screens.SettingsScreen
import com.nijer.applocker.ui.screens.SetupScreen
import com.nijer.applocker.ui.theme.AppLockerTheme

/**
 * মূল Activity: সেটআপ শেষ না হলে SetupScreen, শেষ হলে MainScreen।
 * স্ক্রিন: setup / main / permissions / settings / forgot
 */
class MainActivity : ComponentActivity() {

    companion object {
        const val EXTRA_START_FORGOT = "start_forgot"
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* ফলাফল যাই হোক, লকার চলবে — নোটিফিকেশন শুধু না দেখাতে পারে */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pinStore = PinStore(applicationContext)
        val appRepository = AppRepository(applicationContext)
        val startForgot = intent.getBooleanExtra(EXTRA_START_FORGOT, false)

        // Android 13+ : foreground service-এর নোটিফিকেশনের জন্য অনুমতি চাওয়া।
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            AppLockerTheme {
                val navController = rememberNavController()
                val startDestination = when {
                    startForgot && pinStore.isSetupDone -> "forgot"
                    pinStore.isSetupDone -> "main"
                    else -> "setup"
                }
                NavHost(navController = navController, startDestination = startDestination) {
                    composable("setup") {
                        SetupScreen(pinStore) {
                            startLockerService()
                            navController.navigate("main") {
                                popUpTo("setup") { inclusive = true }
                            }
                        }
                    }
                    composable("main") {
                        MainScreen(
                            pinStore = pinStore,
                            appRepository = appRepository,
                            onOpenPermissions = { navController.navigate("permissions") },
                            onOpenSettings = { navController.navigate("settings") }
                        )
                    }
                    composable("permissions") {
                        PermissionsScreen(onBack = { navController.popBackStack() })
                    }
                    composable("settings") {
                        SettingsScreen(pinStore) { navController.popBackStack() }
                    }
                    composable("forgot") {
                        ForgotPinScreen(
                            pinStore = pinStore,
                            onDone = {
                                navController.navigate("main") {
                                    popUpTo("forgot") { inclusive = true }
                                }
                            },
                            onBack = { if (!navController.popBackStack()) finish() }
                        )
                    }
                }
            }
        }

        if (pinStore.isSetupDone) startLockerService()
    }

    private fun startLockerService() {
        try {
            startForegroundService(Intent(this, LockerForegroundService::class.java))
        } catch (e: Exception) {
            // ব্যাকগ্রাউন্ড সীমাবদ্ধতায় বাধা পেলে AccessibilityService চালু হলেই
            // আবার চেষ্টা হবে; লক তখনও কাজ করবে।
        }
    }
}

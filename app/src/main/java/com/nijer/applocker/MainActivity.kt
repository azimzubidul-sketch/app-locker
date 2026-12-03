package com.nijer.applocker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nijer.applocker.data.AppRepository
import com.nijer.applocker.data.PinStore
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pinStore = PinStore(applicationContext)
        val appRepository = AppRepository(applicationContext)
        val startForgot = intent.getBooleanExtra(EXTRA_START_FORGOT, false)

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

        // v1.2: foreground service আর নেই — AccessibilityService-কে Android
        // নিজেই বাঁচিয়ে রাখে, তাই এখানে আর কোনো সার্ভিস চালু করা হয় না।
    }
}

package com.bykyo.lumora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bykyo.lumora.core.data.LumoraPreferencesRepository
import com.bykyo.lumora.core.display.AmoledLightActivity
import com.bykyo.lumora.core.model.AppLanguage
import com.bykyo.lumora.core.service.ActiveNotificationStore
import com.bykyo.lumora.core.util.PermissionHelper
import com.bykyo.lumora.deviceprofiles.DeviceDetector
import com.bykyo.lumora.ui.components.LocalAppLocale
import com.bykyo.lumora.ui.i18n.LumoraStrings
import java.util.Locale
import com.bykyo.lumora.ui.screens.AppsAndColorsScreen
import com.bykyo.lumora.ui.screens.DashboardScreen
import com.bykyo.lumora.ui.screens.DeviceCompatibilityScreen
import com.bykyo.lumora.ui.screens.HealthAndBatteryScreen
import com.bykyo.lumora.ui.screens.LightEditorScreen
import com.bykyo.lumora.ui.screens.SettingsAboutScreen
import com.bykyo.lumora.ui.screens.SetupWizardScreen
import com.bykyo.lumora.ui.theme.BykyoColors
import com.bykyo.lumora.ui.theme.LumoraTheme

private object Routes {
    const val SETUP = "setup"
    const val HOME = "home"
    const val LIGHT = "light"
    const val APPS = "apps"
    const val HEALTH = "health"
    const val COMPATIBILITY = "compatibility"
    const val SETTINGS = "settings"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = LumoraPreferencesRepository.getInstance(this)
        val detectedDevice = DeviceDetector.detectCurrentDevice()

        setContent {
            LumoraTheme {
                LumoraRootApp(
                    repository = repository,
                    detectedDevice = detectedDevice,
                )
            }
        }
    }
}

@Composable
private fun LumoraRootApp(
    repository: LumoraPreferencesRepository,
    detectedDevice: com.bykyo.lumora.deviceprofiles.DetectedDeviceInfo,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val navController = rememberNavController()

    val settings by repository.settings.collectAsStateWithLifecycle()
    val listenerConnected by ActiveNotificationStore.isListenerConnected.collectAsStateWithLifecycle()
    val activeNotifications by ActiveNotificationStore.activeNotifications.collectAsStateWithLifecycle()

    var notifAccessGranted by remember { mutableStateOf(PermissionHelper.isNotificationListenerEnabled(context)) }
    var batteryExempt by remember { mutableStateOf(PermissionHelper.isIgnoringBatteryOptimizations(context)) }
    var overlayGranted by remember { mutableStateOf(PermissionHelper.canDrawOverlays(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notifAccessGranted = PermissionHelper.isNotificationListenerEnabled(context)
                batteryExempt = PermissionHelper.isIgnoringBatteryOptimizations(context)
                overlayGranted = PermissionHelper.canDrawOverlays(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val strings = remember(settings.language) { LumoraStrings.forLanguage(settings.language) }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val startDestination = remember {
        if (repository.settings.value.onboardingCompleted) Routes.HOME else Routes.SETUP
    }

    val tabs = listOf(
        BottomNavTab(Routes.HOME, strings.navHome, Icons.Default.Home),
        BottomNavTab(Routes.LIGHT, strings.navLight, Icons.Default.LightMode),
        BottomNavTab(Routes.APPS, strings.navApps, Icons.Default.Apps),
        BottomNavTab(Routes.HEALTH, strings.navHealth, Icons.Default.BatteryChargingFull),
        BottomNavTab(Routes.SETTINGS, strings.navSettings, Icons.Default.Settings),
    )

    val showBottomBar = currentRoute != Routes.SETUP

    val launchPreview: () -> Unit = {
        context.startActivity(AmoledLightActivity.createLaunchIntent(context, previewMode = true))
    }

    val appLocale = remember(settings.language) {
        if (settings.language == AppLanguage.EN) Locale.US else Locale.forLanguageTag("tr")
    }

    CompositionLocalProvider(LocalAppLocale provides appLocale) {
    Scaffold(
        containerColor = BykyoColors.BgPrimary,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = BykyoColors.BgSurface) {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route ||
                            (tab.route == Routes.HOME && currentRoute == Routes.COMPATIBILITY)
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = {
                                Text(
                                    text = tab.label,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BykyoColors.AccentOn,
                                selectedTextColor = BykyoColors.AccentPrimary,
                                indicatorColor = BykyoColors.AccentPrimary,
                                unselectedIconColor = BykyoColors.TextSecondary,
                                unselectedTextColor = BykyoColors.TextSecondary,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            NavHost(
                navController = navController,
                startDestination = startDestination,
            ) {
                composable(Routes.SETUP) {
                    SetupWizardScreen(
                        settings = settings,
                        strings = strings,
                        detectedDevice = detectedDevice,
                        notificationAccessGranted = notifAccessGranted,
                        batteryOptimizationExempt = batteryExempt,
                        overlayPermissionGranted = overlayGranted,
                        onSelectBrand = { brand ->
                            repository.update { it.copy(manualBrandOverride = brand) }
                        },
                        onSelectTier = { tier ->
                            repository.update { it.copy(compatibilityTier = tier) }
                        },
                        onCompleteSetup = {
                            repository.update { it.copy(onboardingCompleted = true) }
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.SETUP) { inclusive = true }
                            }
                        },
                    )
                }

                composable(Routes.HOME) {
                    DashboardScreen(
                        settings = settings,
                        strings = strings,
                        detectedDevice = detectedDevice,
                        notificationAccessGranted = notifAccessGranted,
                        listenerConnected = listenerConnected,
                        overlayPermissionMissing = !overlayGranted &&
                            !PermissionHelper.canUseFullScreenFallback(context),
                        activeNotificationsCount = activeNotifications.size,
                        onToggleMaster = { enabled ->
                            repository.update { it.copy(masterEnabled = enabled) }
                        },
                        onLaunchLivePreview = launchPreview,
                        onNavigateToLight = { navController.navigate(Routes.LIGHT) },
                        onNavigateToApps = { navController.navigate(Routes.APPS) },
                        onNavigateToHealth = { navController.navigate(Routes.HEALTH) },
                        onNavigateToCompatibility = { navController.navigate(Routes.COMPATIBILITY) },
                    )
                }

                composable(Routes.LIGHT) {
                    LightEditorScreen(
                        settings = settings,
                        strings = strings,
                        onUpdateSettings = repository::update,
                        onLaunchFullscreenPreview = launchPreview,
                    )
                }

                composable(Routes.APPS) {
                    AppsAndColorsScreen(
                        settings = settings,
                        strings = strings,
                        onUpdateSettings = repository::update,
                    )
                }

                composable(Routes.HEALTH) {
                    HealthAndBatteryScreen(
                        settings = settings,
                        strings = strings,
                        onUpdateSettings = repository::update,
                    )
                }

                composable(Routes.COMPATIBILITY) {
                    DeviceCompatibilityScreen(
                        settings = settings,
                        strings = strings,
                        detectedDevice = detectedDevice,
                        onUpdateSettings = repository::update,
                        onTestAmoledNow = launchPreview,
                    )
                }

                composable(Routes.SETTINGS) {
                    SettingsAboutScreen(
                        settings = settings,
                        strings = strings,
                        onSelectLanguage = { lang ->
                            repository.update { it.copy(language = lang) }
                        },
                        onReopenSetupWizard = {
                            navController.navigate(Routes.SETUP)
                        },
                    )
                }
            }
        }
    }
    }
}

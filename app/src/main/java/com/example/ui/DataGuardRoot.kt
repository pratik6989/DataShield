package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppTab
import com.example.monitor.PermissionHelper
import com.example.ui.components.AutoCallCountdownDialog
import com.example.ui.components.UpdateDetailsSheet
import com.example.ui.screens.AlertsScreen
import com.example.ui.screens.MonitorScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShieldDashboardScreen
import com.example.ui.theme.CriticalCrimson
import com.example.ui.theme.GuardBlue
import com.example.ui.theme.GuardBlueSoft
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.PureWhite

private data class NavDestination(
    val tab: AppTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val navDestinations = listOf(
    NavDestination(AppTab.SHIELD, Icons.Rounded.Shield, Icons.Outlined.Shield),
    NavDestination(AppTab.MONITOR, Icons.Rounded.Radar, Icons.Outlined.Radar),
    NavDestination(AppTab.ALERTS, Icons.Rounded.Notifications, Icons.Outlined.Notifications),
    NavDestination(AppTab.SETTINGS, Icons.Rounded.Settings, Icons.Outlined.Settings),
)

@Composable
fun DataGuardRoot(viewModel: DataGuardViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Refresh permissions seamlessly whenever returning from system settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        viewModel.refreshPermissions()
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short,
            )
        }
    }

    // Back button returns smoothly from secondary tabs to Shield dashboard
    BackHandler(enabled = state.activeTab != AppTab.SHIELD) {
        viewModel.selectTab(AppTab.SHIELD)
    }

    val requestPermissions = remember(permissionLauncher) {
        { permissionLauncher.launch(PermissionHelper.requiredRuntimePermissions()) }
    }
    val openListenerAccess = remember(context) {
        { PermissionHelper.openNotificationListenerSettings(context) }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite),
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = PureWhite,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        shape = RoundedCornerShape(14.dp),
                        containerColor = InkPrimary,
                        contentColor = PureWhite,
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    Box(modifier = Modifier.background(PureWhite)) {
                        HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                        NavigationBar(
                            containerColor = PureWhite,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            navDestinations.forEach { dest ->
                                val selected = state.activeTab == dest.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}"),
                                    icon = {
                                        NavIconWithBadge(
                                            dest = dest,
                                            selected = selected,
                                            activeAlerts = state.activeIncidentCount,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.tab.label,
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = GuardBlue,
                                        selectedTextColor = GuardBlue,
                                        unselectedIconColor = InkTertiary,
                                        unselectedTextColor = InkTertiary,
                                        indicatorColor = GuardBlueSoft,
                                    ),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(PureWhite),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = PureWhite,
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(84.dp)
                            .windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = state.activeTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    NavIconWithBadge(
                                        dest = dest,
                                        selected = selected,
                                        activeAlerts = state.activeIncidentCount,
                                    )
                                },
                                label = { Text(dest.tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = GuardBlue,
                                    selectedTextColor = GuardBlue,
                                    unselectedIconColor = InkTertiary,
                                    unselectedTextColor = InkTertiary,
                                    indicatorColor = GuardBlueSoft,
                                ),
                            )
                        }
                    }
                    VerticalDivider(color = HairlineBorder, thickness = 1.dp)
                }

                // Fast, silky-smooth crossfade between screens
                AnimatedContent(
                    targetState = state.activeTab,
                    transitionSpec = {
                        (fadeIn(tween(140)) togetherWith fadeOut(tween(100)))
                            .using(SizeTransform(clip = false))
                    },
                    label = "tabTransition",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(PureWhite),
                ) { tab ->
                    when (tab) {
                        AppTab.SHIELD -> ShieldDashboardScreen(
                            state = state,
                            onToggleProtection = viewModel::toggleProtection,
                            onTestNextStrike = { viewModel.triggerTestStrike() },
                            onMarkSafeReset = viewModel::markSafeAndReset,
                            onRequestPermissions = requestPermissions,
                            onOpenNotificationAccess = openListenerAccess,
                            onNavigateTab = viewModel::selectTab,
                            onOpenUpdateSheet = viewModel::openUpdateSheet,
                        )

                        AppTab.MONITOR -> MonitorScreen(
                            state = state,
                            onScanEmail = viewModel::scanEmailExposure,
                            onTogglePlatform = viewModel::togglePlatform,
                            onAddPlatform = viewModel::addPlatform,
                            onDeletePlatform = viewModel::deletePlatform,
                            onOpenNotificationAccess = openListenerAccess,
                            onOpenUpgradeSheet = viewModel::openUpdateSheet,
                        )

                        AppTab.ALERTS -> AlertsScreen(
                            state = state,
                            onResolveIncident = viewModel::resolveIncident,
                            onDeleteIncident = viewModel::deleteIncident,
                            onClearAll = viewModel::clearAllIncidents,
                        )

                        AppTab.SETTINGS -> SettingsScreen(
                            state = state,
                            onSaveContact = viewModel::saveEmergencyContact,
                            onUpdateSmsTemplate = viewModel::updateCustomSms,
                            onUpdateCountdownSeconds = viewModel::updateCallCountdown,
                            onToggleSafeTestMode = viewModel::updateSafeTestMode,
                            onToggleVibrate = viewModel::updateVibrate,
                            onToggleSound = viewModel::updateSound,
                            onToggleBlockScreenshots = viewModel::updateBlockScreenshots,
                            onToggleRedactLockScreen = viewModel::updateRedactLockScreen,
                            onToggleSilentDiscreetMode = viewModel::updateSilentDiscreetMode,
                            onToggleMaskPhone = viewModel::updateMaskPhoneInLogs,
                            onToggleIncludeDetailsSms = viewModel::updateIncludeDetailsInSms,
                            onToggleStrictAppWatch = viewModel::updateStrictUnknownAppWatch,
                            onOpenUpdateSheet = viewModel::openUpdateSheet,
                            onRequestPermissions = requestPermissions,
                            onOpenNotificationAccess = openListenerAccess,
                        )
                    }
                }
            }
        }
    }

    // Strike 3 Auto-Call Countdown Modal Overlay
    state.pendingCall?.let { pending ->
        AutoCallCountdownDialog(
            pending = pending,
            isAlertSoundActive = state.settings.soundOnAlert && !state.settings.silentDiscreetMode,
            onCallNow = viewModel::callEmergencyNow,
            onCancel = viewModel::cancelPendingCall,
        )
    }

    // DataShield ₹120 Upgrade Sheet (Privacy in Every Online App)
    if (state.showUpdateSheet) {
        UpdateDetailsSheet(
            isUpgradeUnlocked = state.settings.isUpgradeUnlocked,
            onActivateUpgrade = viewModel::activateUpgradePreview,
            onRevertToFree = viewModel::revertToFreePlan,
            onOpenSettings = {
                viewModel.closeUpdateSheet()
                viewModel.selectTab(AppTab.SETTINGS)
            },
            onDismiss = viewModel::closeUpdateSheet,
        )
    }
}

@Composable
private fun NavIconWithBadge(
    dest: NavDestination,
    selected: Boolean,
    activeAlerts: Int,
) {
    val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
    if (dest.tab == AppTab.ALERTS && activeAlerts > 0) {
        BadgedBox(
            badge = {
                Badge(containerColor = CriticalCrimson, contentColor = PureWhite) {
                    Text(if (activeAlerts > 9) "9+" else "$activeAlerts")
                }
            },
        ) {
            Icon(imageVector = icon, contentDescription = dest.tab.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = dest.tab.label)
    }
}

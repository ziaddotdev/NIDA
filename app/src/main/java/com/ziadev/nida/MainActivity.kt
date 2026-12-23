package com.ziadev.nida

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ziadev.nida.ui.AppTab
import com.ziadev.nida.ui.NidaUiState
import com.ziadev.nida.ui.NidaViewModel
import com.ziadev.nida.ui.adhan.AdhanScreen
import com.ziadev.nida.ui.components.Hairline
import com.ziadev.nida.ui.home.HomeScreen
import com.ziadev.nida.ui.onboarding.OnboardingScreen
import com.ziadev.nida.ui.settings.CityPickerSheet
import com.ziadev.nida.ui.settings.SettingsScreen
import com.ziadev.nida.ui.theme.NidaTheme
import com.ziadev.nida.ui.times.MonthScreen

class MainActivity : ComponentActivity() {

    private val viewModel: NidaViewModel by viewModels {
        NidaViewModel.factory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        splash.setKeepOnScreenCondition { viewModel.uiState.value.isLoading }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            NidaTheme {
                // RESUMED, not STARTED: the minute ticker stops in the background and
                // emits immediately on return (NIDA-Fix-05 §2.4).
                val state by viewModel.uiState.collectAsStateWithLifecycle(
                    minActiveState = Lifecycle.State.RESUMED
                )
                NidaRoot(
                    state = state,
                    viewModel = viewModel
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPermissionsOnly()
    }
}

@Composable
private fun NidaRoot(
    state: NidaUiState,
    viewModel: NidaViewModel
) {
    if (state.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )
        return
    }

    if (!state.settings.onboardingCompleted) {
        OnboardingScreen(
            state = state,
            onSelectCity = viewModel::selectCity,
            onRequestGpsLocation = { viewModel.readGpsLocation() },
            onLocationFeedback = viewModel::setLocationFeedback,
            onSelectMethod = viewModel::setMethod,
            onNotificationAsked = viewModel::markNotificationPermissionAsked,
            onRefreshPermissions = viewModel::refreshPermissionsOnly,
            onComplete = viewModel::completeOnboarding
        )
        return
    }

    var currentTab by rememberSaveable { mutableStateOf(AppTab.HOME) }
    var showCitySheet by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = currentTab != AppTab.HOME) {
        currentTab = AppTab.HOME
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useRail = maxWidth >= 680.dp

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    AppTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = { TabIcon(tab, selected) },
                            label = { Text(tabLabel(tab)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                        )
                    }
                }
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    modifier = Modifier.weight(1f)
                ) { innerPadding ->
                    TabContent(
                        tab = currentTab,
                        state = state,
                        viewModel = viewModel,
                        onOpenCityPicker = { showCitySheet = true },
                        onOpenSettings = { currentTab = AppTab.SETTINGS },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    Column {
                        Hairline()
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.background,
                            tonalElevation = 0.dp
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = { TabIcon(tab, selected) },
                                    label = {
                                        Text(
                                            text = tabLabel(tab),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                TabContent(
                    tab = currentTab,
                    state = state,
                    viewModel = viewModel,
                    onOpenCityPicker = { showCitySheet = true },
                    onOpenSettings = { currentTab = AppTab.SETTINGS },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }

    if (showCitySheet) {
        CityPickerSheet(
            currentLocation = state.settings.location,
            isLocating = state.isLocating,
            locationServicesDisabled = state.locationServicesDisabled,
            locationFeedback = state.locationFeedback,
            onSelectCity = viewModel::selectCity,
            onRequestGps = { onSuccess -> viewModel.readGpsLocation(onSuccess) },
            onDismiss = {
                viewModel.setLocationFeedback(null)
                showCitySheet = false
            }
        )
    }
}

@Composable
private fun TabContent(
    tab: AppTab,
    state: NidaUiState,
    viewModel: NidaViewModel,
    onOpenCityPicker: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (tab) {
            AppTab.HOME -> HomeScreen(
                state = state,
                onToggleAdhanMaster = viewModel::setAdhanMasterEnabled,
                onOpenCityPicker = onOpenCityPicker,
                onOpenSettings = onOpenSettings,
                onUseDeviceTz = viewModel::setUseDeviceTimeZone,
                onDismissMissed = viewModel::dismissMissedPrayer,
                onStopActiveAdhan = viewModel::stopActiveAdhanService,
                onMarkRevealShown = viewModel::markWordmarkRevealShown
            )

            AppTab.TIMES -> MonthScreen(
                state = state,
                onPrevMonth = { viewModel.changeMonth(-1) },
                onNextMonth = { viewModel.changeMonth(1) },
                onResetMonth = viewModel::resetMonthToCurrent
            )

            AppTab.ADHAN -> AdhanScreen(
                state = state,
                onSelectSource = viewModel::selectAdhanSource,
                onDownloadNow = viewModel::downloadSelectedSourceNow,
                onImportLocalAudio = viewModel::importLocalAudio,
                onTogglePreview = viewModel::togglePreviewPlayback,
                onTogglePrayerEnabled = viewModel::setPrayerEnabled,
                onChangePreAdhanLead = viewModel::setPreAdhanLeadMinutes,
                onChangeSafetyMargin = viewModel::setSafetyMarginMinutes,
                onTogglePlayWhenSilent = viewModel::setPlayWhenSilent,
                onClearCache = viewModel::clearAdhanCache,
                onTestAdhanNotification = viewModel::testAdhanNotification,
                onStopActiveAdhan = viewModel::stopActiveAdhanService
            )

            AppTab.SETTINGS -> SettingsScreen(
                state = state,
                onOpenCityPicker = onOpenCityPicker,
                onSelectMethod = viewModel::setMethod,
                onSetCustomAngles = viewModel::setCustomAngles,
                onSelectMadhab = viewModel::setMadhab,
                onSelectHighLat = viewModel::setHighLatitudeOption,
                onToggleElevationCorrection = viewModel::setElevationCorrectionEnabled,
                onUpdateAdjustment = viewModel::updateAdjustment,
                onResetAdjustments = viewModel::resetAdjustments,
                onToggleArabicNumerals = viewModel::setUseArabicNumerals,
                onUseDeviceTz = viewModel::setUseDeviceTimeZone
            )
        }
    }
}

@Composable
private fun TabIcon(tab: AppTab, selected: Boolean) {
    val icon = when (tab) {
        AppTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        AppTab.TIMES -> if (selected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth
        AppTab.ADHAN -> if (selected) Icons.Filled.Notifications else Icons.Outlined.Notifications
        AppTab.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
    }
    Icon(imageVector = icon, contentDescription = null)
}

@Composable
private fun tabLabel(tab: AppTab): String = when (tab) {
    AppTab.HOME -> stringResource(R.string.nav_home)
    AppTab.TIMES -> stringResource(R.string.nav_times)
    AppTab.ADHAN -> stringResource(R.string.nav_adhan)
    AppTab.SETTINGS -> stringResource(R.string.nav_settings)
}

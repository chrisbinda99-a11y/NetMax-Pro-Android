// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.DiagnosticLogger
import com.example.core.ParseResult
import com.example.core.WireGuardConfigParser
import com.example.ui.MainTab
import com.example.ui.NetMaxViewModel
import com.example.ui.components.HelpFaqBottomSheet
import com.example.ui.components.PasteConfigDialog
import com.example.ui.components.PersistentTopStatusCard
import com.example.ui.components.QrScannerDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EventHorizonScreen
import com.example.ui.screens.OptimizerScreen
import com.example.ui.screens.SystemConsoleScreen
import com.example.ui.theme.LocalNetMaxColors
import com.example.ui.theme.NetMaxProTheme
import com.example.vpn.QrCodeDecoder
import com.example.vpn.VpnConnectionState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            NetMaxProTheme {
                NetMaxProApp()
            }
        }
    }
}

@Composable
fun NetMaxProApp(
    viewModel: NetMaxViewModel = viewModel()
) {
    val context = LocalContext.current
    val colors = LocalNetMaxColors.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val vpnState by viewModel.vpnState.collectAsStateWithLifecycle()
    val eventHorizonState by viewModel.eventHorizonState.collectAsStateWithLifecycle()
    val logEntries by viewModel.logEntries.collectAsStateWithLifecycle()
    val autoBackgroundCalls by viewModel.autoBackgroundCalls.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    // Back gesture returns from Optimizer/System tabs to Dashboard before exiting
    BackHandler(enabled = uiState.selectedTab != MainTab.DASHBOARD) {
        viewModel.selectTab(MainTab.DASHBOARD)
    }

    // Android 13+ runtime notification permission for persistent VPN status notification
    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { /* Start tunnel regardless; foreground notification degrades gracefully */ }
    )

    // System VpnService consent dialog
    val vpnConsentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                viewModel.startSelectedTunnel()
            } else {
                DiagnosticLogger.warn("Android VPN-Berechtigung vom Nutzer abgelehnt.")
            }
        }
    )

    // SAF .conf file import (zero storage permissions needed)
    val importConfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            if (uri != null) {
                val fileName = resolveDisplayName(context, uri)
                viewModel.importConfigFromUri(uri, fileName)
            }
        }
    )

    // SAF .conf file export (zero storage permissions needed)
    val exportConfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream"),
        onResult = { uri ->
            if (uri != null) {
                viewModel.exportSelectedConfigToUri(uri)
            }
        }
    )

    // Zero-permission Android Photo Picker for importing a WireGuard QR screenshot
    val qrPhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                val bitmap = runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val src = ImageDecoder.createSource(context.contentResolver, uri)
                        ImageDecoder.decodeBitmap(src) { decoder, _, _ ->
                            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                        }
                    } else {
                        @Suppress("DEPRECATION")
                        MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                    }
                }.getOrNull()

                val decoded = bitmap?.let { QrCodeDecoder.decodeFromBitmap(it) }
                if (!decoded.isNullOrBlank()) {
                    viewModel.importConfigText("QR-Bild-Profil", decoded, "QR-Bild")
                } else {
                    DiagnosticLogger.err("Kein gültiger WireGuard-QR-Code im gewählten Bild gefunden.")
                }
            }
        }
    )

    fun triggerVpnStartWithConsent() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        val consentIntent = viewModel.prepareVpnPermission()
        if (consentIntent != null) {
            vpnConsentLauncher.launch(consentIntent)
        } else {
            viewModel.startSelectedTunnel()
        }
    }

    val selectedParsedMtu = remember(uiState.selectedProfile?.rawConfig) {
        uiState.selectedProfile?.rawConfig?.let {
            (WireGuardConfigParser.parse(it) as? ParseResult.Success)?.config?.iface?.mtu
        }
    }

    val navItems = listOf(
        Triple(MainTab.DASHBOARD, stringResource(R.string.nav_dashboard), Pair(Icons.Rounded.Dashboard, Icons.Outlined.Dashboard)),
        Triple(MainTab.OPTIMIZER, stringResource(R.string.nav_optimizer), Pair(Icons.Rounded.Tune, Icons.Outlined.Tune)),
        Triple(MainTab.BLACKHOLE, stringResource(R.string.nav_blackhole), Pair(Icons.Rounded.Radar, Icons.Outlined.Radar)),
        Triple(MainTab.SYSTEM, stringResource(R.string.nav_system), Pair(Icons.Rounded.Terminal, Icons.Outlined.Terminal))
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = uiState.selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = colors.actionBlue,
                                    selectedTextColor = colors.actionBlue,
                                    indicatorColor = colors.actionBlueBg,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                    ) {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = uiState.selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = colors.actionBlue,
                                    selectedTextColor = colors.actionBlue,
                                    indicatorColor = colors.actionBlueBg,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                    ) {
                        PersistentTopStatusCard(
                            vpnState = vpnState,
                            selectedTunnelName = uiState.selectedProfile?.name,
                            configuredMtu = selectedParsedMtu,
                            onOpenHelp = { viewModel.toggleHelpSheet(true) },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )

                        when (uiState.selectedTab) {
                            MainTab.DASHBOARD -> DashboardScreen(
                                uiState = uiState,
                                vpnState = vpnState,
                                autoBackgroundCalls = autoBackgroundCalls,
                                onToggleConnection = {
                                    if (vpnState.connectionState == VpnConnectionState.CONNECTED) {
                                        viewModel.stopTunnel()
                                    } else {
                                        triggerVpnStartWithConsent()
                                    }
                                },
                                onRestartTunnel = {
                                    val consentIntent = viewModel.prepareVpnPermission()
                                    if (consentIntent != null) {
                                        vpnConsentLauncher.launch(consentIntent)
                                    } else {
                                        viewModel.restartTunnel()
                                    }
                                },
                                onSelectProfile = viewModel::selectProfile,
                                onDeleteProfile = viewModel::deleteProfile,
                                onImportConfFile = {
                                    importConfLauncher.launch(arrayOf("*/*"))
                                },
                                onOpenQrScanner = { viewModel.toggleQrScanner(true) },
                                onOpenPasteDialog = { viewModel.togglePasteDialog(true) },
                                onExportConfFile = {
                                    val name = uiState.selectedProfile?.name
                                        ?.replace(Regex("[^a-zA-Z0-9_-]"), "_")
                                        ?.ifEmpty { "netmax_wg" } ?: "netmax_wg"
                                    exportConfLauncher.launch("${name}.conf")
                                },
                                onShareConfFile = {
                                    val shareIntent = viewModel.buildShareConfigIntent()
                                    if (shareIntent != null) {
                                        context.startActivity(
                                            Intent.createChooser(shareIntent, "WireGuard .conf teilen")
                                        )
                                    }
                                },
                                onToggleAutoReconnect = viewModel::setAutoReconnect,
                                onCheckExternalIp = viewModel::triggerExplicitIpTelemetryCheck,
                                onGoToOptimizer = { viewModel.selectTab(MainTab.OPTIMIZER) },
                                onOpenHelp = { viewModel.toggleHelpSheet(true) },
                                modifier = Modifier.weight(1f)
                            )

                            MainTab.OPTIMIZER -> OptimizerScreen(
                                uiState = uiState,
                                onSelectPreset = viewModel::selectPreset,
                                onSelectOverheadMode = viewModel::selectOverheadMode,
                                onRunAnalysis = viewModel::runScientificAnalysis,
                                onApplyOptimization = viewModel::applyScientificOptimization,
                                onRestoreBackup = viewModel::restoreProfileBackup,
                                onOpenPasteDialog = { viewModel.togglePasteDialog(true) },
                                modifier = Modifier.weight(1f)
                            )

                            MainTab.BLACKHOLE -> EventHorizonScreen(
                                ehState = eventHorizonState,
                                onToggleProxy = viewModel::toggleEventHorizonProxy,
                                onSelectMode = viewModel::setBlackholeMode,
                                onSelectUpstream = viewModel::setBlackholeUpstream,
                                onToggleWireGuardKillSwitch = viewModel::setWireGuardKillSwitchArmed,
                                onPauseFiveMin = viewModel::pauseBlackholeFiveMinutes,
                                onResume = viewModel::resumeBlackhole,
                                onTestDomain = viewModel::testDomainInBlackhole,
                                onWhitelistDomain = viewModel::whitelistBlackholeDomain,
                                onBlacklistDomain = viewModel::blacklistBlackholeDomain,
                                onClearFeed = viewModel::clearBlackholeFeed,
                                modifier = Modifier.weight(1f)
                            )

                            MainTab.SYSTEM -> SystemConsoleScreen(
                                uiState = uiState,
                                logEntries = logEntries,
                                onRefreshTelemetry = viewModel::refreshLocalTelemetry,
                                onOpenBatterySettings = viewModel::openBatteryOptimizationSettings,
                                onOpenVpnSettings = viewModel::openVpnSettings,
                                onCopyAnonymizedLog = viewModel::copyAnonymizedLogToClipboard,
                                onClearLog = viewModel::clearDiagnosticConsole,
                                onOpenHelp = { viewModel.toggleHelpSheet(true) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.showHelpSheet) {
        HelpFaqBottomSheet(onDismiss = { viewModel.toggleHelpSheet(false) })
    }

    if (uiState.showQrScanner) {
        QrScannerDialog(
            onQrDecoded = { decodedText ->
                viewModel.importConfigText("FRITZ!Box QR", decodedText, "QR-Scanner")
            },
            onPickQrPhoto = {
                viewModel.toggleQrScanner(false)
                qrPhotoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onDismiss = { viewModel.toggleQrScanner(false) }
        )
    }

    if (uiState.showPasteConfigDialog) {
        PasteConfigDialog(
            onConfirm = { name, content ->
                viewModel.importConfigText(name, content, "Zwischenablage")
            },
            onDismiss = { viewModel.togglePasteDialog(false) }
        )
    }
}

private fun resolveDisplayName(context: android.content.Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
    }.getOrNull()
}

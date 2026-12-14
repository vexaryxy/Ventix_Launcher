package com.veyrion.ventixlauncher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veyrion.ventixlauncher.model.LauncherSection
import com.veyrion.ventixlauncher.ui.LauncherViewModel
import com.veyrion.ventixlauncher.ui.components.ConfirmLaunchDialog
import com.veyrion.ventixlauncher.ui.components.MinecraftNotInstalledDialog
import com.veyrion.ventixlauncher.ui.components.VentixBackgroundLayer
import com.veyrion.ventixlauncher.ui.components.VentixIntroSplashOverlay
import com.veyrion.ventixlauncher.ui.components.VentixNavRail
import com.veyrion.ventixlauncher.ui.screens.AboutScreen
import com.veyrion.ventixlauncher.ui.screens.HomeScreen
import com.veyrion.ventixlauncher.ui.screens.LibraryScreen
import com.veyrion.ventixlauncher.ui.screens.ServersScreen
import com.veyrion.ventixlauncher.ui.screens.SettingsScreen
import com.veyrion.ventixlauncher.ui.screens.WorldsScreen
import com.veyrion.ventixlauncher.ui.theme.VentixTheme
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureImmersiveLandscapeBars()

        setContent {
            VentixLauncherApp(viewModel = viewModel)
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            configureImmersiveLandscapeBars()
        }
    }

    private fun configureImmersiveLandscapeBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}

@Composable
private fun VentixLauncherApp(viewModel: LauncherViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showIntroOverlay by rememberSaveable { mutableStateOf(true) }

    // Refresh Minecraft installation state whenever user returns to the launcher
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshMinecraftStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Collect toast/snackbar feedback messages
    LaunchedEffect(viewModel) {
        viewModel.toastMessages.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Document picker for custom MP4 background video
    val customVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.updateCustomVideoUri(uri)
        }
    }

    // Document picker for .mcworld / .mcpack / .mcaddon files
    val minecraftFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importFileToMinecraft(uri)
        }
    }

    // Document picker for official .apk / .apks / .xapk packages (Stage 1 environment manager)
    val minecraftArchivePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importMinecraftArchive(uri)
        }
    }

    VentixTheme(settings = uiState.settings) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 1. Live MP4 Video Background (ExoPlayer) + animated fallback + readability scrim
            VentixBackgroundLayer(
                videoEnabled = uiState.settings.videoBackgroundEnabled,
                videoMuted = uiState.settings.videoMuted,
                customVideoUri = uiState.settings.customVideoUri,
                onCustomVideoFailed = { viewModel.resetToDefaultVideo() }
            )

            // 2. Main Landscape Layout (Navigation Rail + Active Screen)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                VentixNavRail(
                    currentSection = uiState.currentSection,
                    onSelectSection = viewModel::navigateTo
                )

                AnimatedContent(
                    targetState = uiState.currentSection,
                    transitionSpec = {
                        (fadeIn() + slideInVertically { it / 16 }) togetherWith
                            (fadeOut() + slideOutVertically { -it / 16 })
                    },
                    label = "section_transition",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) { section ->
                    when (section) {
                        LauncherSection.HOME -> HomeScreen(
                            minecraftStatus = uiState.minecraftStatus,
                            settings = uiState.settings,
                            worlds = uiState.worlds,
                            servers = uiState.servers,
                            onPlayClick = viewModel::onPlayClicked,
                            onToggleMute = { viewModel.setVideoMuted(!uiState.settings.videoMuted) },
                            onNavigate = viewModel::navigateTo,
                            onImportPackageClick = {
                                minecraftFilePicker.launch(arrayOf("*/*"))
                            },
                            onLaunchServer = { server -> viewModel.launchServer(server) }
                        )

                        LauncherSection.LIBRARY -> LibraryScreen(
                            minecraftStatus = uiState.minecraftStatus,
                            experimentalRuntime = uiState.experimentalRuntime,
                            worldsCount = uiState.worlds.size,
                            serversCount = uiState.servers.size,
                            onRefreshStatus = viewModel::refreshMinecraftStatus,
                            onPlayClick = viewModel::onPlayClicked,
                            onOpenPlayStore = viewModel::openPlayStore,
                            onOpenMinecraftAppInfo = viewModel::openMinecraftAppInfo,
                            onImportPackageClick = {
                                minecraftFilePicker.launch(arrayOf("*/*"))
                            },
                            onImportArchiveClick = {
                                minecraftArchivePicker.launch(arrayOf("*/*"))
                            },
                            onPrepareInstalledRuntime = viewModel::prepareInstalledPlayStoreEnvironment,
                            onPrepareManagedVersion = viewModel::prepareManagedVersionEnvironment,
                            onDeleteManagedVersion = viewModel::deleteManagedVersion,
                            onNavigate = viewModel::navigateTo
                        )

                        LauncherSection.WORLDS -> WorldsScreen(
                            worlds = uiState.worlds,
                            onLaunchMinecraft = viewModel::onPlayClicked,
                            onImportWorldClick = {
                                minecraftFilePicker.launch(arrayOf("*/*"))
                            },
                            onSaveWorld = viewModel::addOrUpdateWorld,
                            onToggleFavorite = viewModel::toggleWorldFavorite,
                            onDeleteWorld = viewModel::deleteWorld
                        )

                        LauncherSection.SERVERS -> ServersScreen(
                            servers = uiState.servers,
                            onLaunchServer = viewModel::launchServer,
                            onSaveServer = viewModel::addOrUpdateServer,
                            onToggleFavorite = viewModel::toggleServerFavorite,
                            onDeleteServer = viewModel::deleteServer,
                            onShowMessage = viewModel::showMessage
                        )

                        LauncherSection.SETTINGS -> SettingsScreen(
                            settings = uiState.settings,
                            onSelectTheme = viewModel::selectThemePreset,
                            onSelectCustomAccent = viewModel::selectCustomAccent,
                            onToggleVideoEnabled = viewModel::setVideoEnabled,
                            onToggleVideoMuted = viewModel::setVideoMuted,
                            onPickCustomVideo = {
                                customVideoPicker.launch(arrayOf("video/*"))
                            },
                            onResetDefaultVideo = viewModel::resetToDefaultVideo,
                            onScrimAlphaChange = viewModel::setScrimAlpha,
                            onGlassOpacityChange = viewModel::setGlassOpacity,
                            onToggleShowClock = viewModel::setShowClockOnHome,
                            onToggleConfirmLaunch = viewModel::setConfirmBeforeLaunch,
                            onResetAllSettings = viewModel::resetAllSettings
                        )

                        LauncherSection.ABOUT -> AboutScreen(
                            minecraftStatus = uiState.minecraftStatus
                        )
                    }
                }
            }

            // 3. Snackbar notifications
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = Color(0xFF0E1729),
                    contentColor = Color.White
                )
            }

            // 4. Branded intro splash animation on cold start
            VentixIntroSplashOverlay(
                visible = showIntroOverlay,
                onFinished = { showIntroOverlay = false }
            )

            // 5. Dialogs
            if (uiState.showNotInstalledDialog) {
                MinecraftNotInstalledDialog(
                    status = uiState.minecraftStatus,
                    onDismiss = viewModel::dismissNotInstalledDialog,
                    onOpenPlayStore = viewModel::openPlayStore
                )
            }

            if (uiState.showConfirmLaunchDialog) {
                ConfirmLaunchDialog(
                    versionName = uiState.minecraftStatus.versionName,
                    onConfirm = viewModel::confirmAndLaunchMinecraft,
                    onDismiss = viewModel::dismissConfirmLaunchDialog
                )
            }
        }
    }
}

package id.andreasmlbngaol.zap_a

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowScope
import id.andreasmlbngaol.zap_a.data.EngineConfig
import id.andreasmlbngaol.zap_a.data.ZapRepository
import id.andreasmlbngaol.zap_a.data.ZapSnapshot
import id.andreasmlbngaol.zap_a.ui.components.AppIcons
import id.andreasmlbngaol.zap_a.ui.components.ZapBrandMark
import id.andreasmlbngaol.zap_a.ui.components.ZapTitleBar
import id.andreasmlbngaol.zap_a.ui.screens.ActiveCallOverlay
import id.andreasmlbngaol.zap_a.ui.screens.ActiveCallStrip
import id.andreasmlbngaol.zap_a.ui.screens.AppLockScreen
import id.andreasmlbngaol.zap_a.ui.screens.CommunitiesPage
import id.andreasmlbngaol.zap_a.ui.screens.ConversationPane
import id.andreasmlbngaol.zap_a.ui.screens.DesktopCollapsibleSidebar
import id.andreasmlbngaol.zap_a.ui.screens.ImagePreviewOverlay
import id.andreasmlbngaol.zap_a.ui.screens.InfoSidePanel
import id.andreasmlbngaol.zap_a.ui.screens.LoginScreen
import id.andreasmlbngaol.zap_a.ui.screens.SettingsScreen
import id.andreasmlbngaol.zap_a.ui.screens.StickerPreviewOverlay
import id.andreasmlbngaol.zap_a.ui.screens.UpdatesPage
import id.andreasmlbngaol.zap_a.ui.screens.ZapDialogs
import id.andreasmlbngaol.zap_a.ui.theme.AccentRose
import id.andreasmlbngaol.zap_a.ui.theme.FontScalePreset
import id.andreasmlbngaol.zap_a.ui.theme.ThemeMode
import id.andreasmlbngaol.zap_a.ui.theme.ZapTheme

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WindowScope.ZapDesktopApp(
    repository: ZapRepository,
    isMaximized: Boolean,
    isDraggingFiles: Boolean = false,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onCloseRequest: () -> Unit,
    onWantsShow: () -> Unit,
    onWantsQuit: () -> Unit,
) {
    val state by repository.state.collectAsState()
    val startupError by repository.startupError.collectAsState()
    val alreadyRunning by repository.alreadyRunning.collectAsState()
    val videoFrame by repository.videoFrame.collectAsState()
    val callLocalFrame by repository.callLocalFrame.collectAsState()
    val callRemoteFrame by repository.callRemoteFrame.collectAsState()

    var themeMode by remember { mutableStateOf(ThemeMode.fromName(loadThemeModePreference())) }
    var fontScalePreset by remember { mutableStateOf(FontScalePreset.fromName(loadFontScalePreference())) }

    val setThemeMode: (ThemeMode) -> Unit = { next ->
        themeMode = next
        saveThemeModePreference(next.name)
        repository.setTheme(
            when (next) {
                ThemeMode.LIGHT -> "light"
                ThemeMode.DARK -> "dark"
                ThemeMode.SYSTEM -> "system"
            },
        )
    }
    val setFontScalePreset: (FontScalePreset) -> Unit = { next ->
        fontScalePreset = next
        saveFontScalePreference(next.name)
    }

    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    ZapTheme(darkTheme = darkTheme, fontScale = fontScalePreset.scale) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier
                .fillMaxSize()
                .onKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) {
                        val mod = event.isCtrlPressed || event.isMetaPressed
                        when {
                            event.key == Key.Escape -> {
                                when {
                                    state.dialog != null -> repository.cmd("closeDialog")
                                    state.imagePreview != null -> repository.cmd("closeImagePreview")
                                    state.stickerPreview != null -> repository.cmd("closeStickerPreview")
                                    state.picker != null -> repository.cmd("closePicker")
                                    state.infoPanel != null -> repository.cmd("closeInfo")
                                    state.page == "settings" ||
                                        state.page == "calls" ||
                                        state.page == "updates" ||
                                        state.page == "communities" -> repository.setPage("chats")
                                    state.showStarred -> repository.toggleStarred()
                                    state.showArchived -> repository.showArchived(false)
                                    state.lockedFolderOpen -> repository.cmd("closeLockedFolder")
                                    state.openChat != null -> repository.closeChat()
                                    else -> return@onKeyEvent false
                                }
                                true
                            }
                            mod && event.key == Key.Comma -> {
                                repository.toggleSettings()
                                true
                            }
                            else -> false
                        }
                    } else {
                        false
                    }
                },
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                ZapTitleBar(
                    state = state,
                    themeMode = themeMode,
                    isMaximized = isMaximized,
                    onToggleTheme = { setThemeMode(themeMode.next()) },
                    onMinimize = onMinimize,
                    onToggleMaximize = onToggleMaximize,
                    onClose = onCloseRequest,
                )

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when {
                        startupError != null -> StartupErrorView(startupError.orEmpty())
                        state.revision == 0L -> EngineLoadingView()
                        state.appLocked -> AppLockScreen(state = state, repository = repository)
                        !state.linked -> LoginScreen(
                            state = state,
                            repository = repository,
                            themeMode = themeMode,
                            onToggleTheme = { setThemeMode(themeMode.next()) },
                        )
                        else -> MainShell(
                            state = state,
                            repository = repository,
                            themeMode = themeMode,
                            fontScalePreset = fontScalePreset,
                            videoFrame = videoFrame,
                            isDraggingFiles = isDraggingFiles,
                            onSelectTheme = setThemeMode,
                            onSelectFontScale = setFontScalePreset,
                        )
                    }

                    // Active full-screen call overlay
                    val activeCall = state.activeCall
                    if (activeCall != null && !activeCall.surfaceHidden) {
                        ActiveCallOverlay(
                            call = activeCall,
                            localFrame = callLocalFrame,
                            remoteFrame = callRemoteFrame,
                            repository = repository,
                        )
                    }

                    // Dialogs & Media Overlays
                    ZapDialogs(state = state, repository = repository)
                    state.imagePreview?.let {
                        ImagePreviewOverlay(
                            preview = it,
                            videoPlayer = state.videoPlayer,
                            videoFrame = videoFrame,
                            repository = repository,
                        )
                    }
                    state.stickerPreview?.let { StickerPreviewOverlay(it, repository) }

                    // Toast stack
                    if (state.toasts.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            state.toasts.forEach { toast ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (toast.isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.inverseSurface,
                                    shadowElevation = 4.dp,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Text(
                                            text = toast.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (toast.isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.inverseOnSurface,
                                        )
                                        IconButton(
                                            onClick = { repository.dismissToast(toast.index) },
                                            shapes = IconButtonDefaults.shapes(),
                                            modifier = Modifier.size(28.dp),
                                        ) {
                                            Icon(
                                                Icons.Rounded.Close,
                                                contentDescription = "Dismiss",
                                                tint = if (toast.isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.inverseOnSurface,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MainShell(
    state: ZapSnapshot,
    repository: ZapRepository,
    themeMode: ThemeMode,
    fontScalePreset: FontScalePreset,
    videoFrame: androidx.compose.ui.graphics.ImageBitmap?,
    isDraggingFiles: Boolean,
    onSelectTheme: (ThemeMode) -> Unit,
    onSelectFontScale: (FontScalePreset) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        val activeCall = state.activeCall
        if (activeCall != null && activeCall.surfaceHidden) {
            ActiveCallStrip(call = activeCall, repository = repository)
        }

        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val availableWidth = maxWidth
            val isNarrow = availableWidth < 760.dp
            var sidebarExpanded by remember { mutableStateOf(true) }
            val effectiveExpanded = if (isNarrow) false else sidebarExpanded

            Row(modifier = Modifier.fillMaxSize()) {
                val showSidebar = !isNarrow || state.openChat == null || (state.page != "chats" && state.page != "calls")
                if (showSidebar) {
                    DesktopCollapsibleSidebar(
                        state = state,
                        expanded = effectiveExpanded,
                        themeMode = themeMode,
                        onToggleExpanded = { sidebarExpanded = !sidebarExpanded },
                        onToggleTheme = { onSelectTheme(themeMode.next()) },
                        repository = repository,
                    )
                }

                when (state.page) {
                    "settings" -> SettingsScreen(
                        state = state,
                        repository = repository,
                        themeMode = themeMode,
                        fontScalePreset = fontScalePreset,
                        onSelectTheme = onSelectTheme,
                        onSelectFontScale = onSelectFontScale,
                        onBack = { repository.setPage("chats") },
                        modifier = Modifier.weight(1f),
                    )

                    "updates" -> UpdatesPage(
                        state = state,
                        repository = repository,
                        modifier = Modifier.weight(1f),
                    )

                    "communities" -> CommunitiesPage(
                        state = state,
                        repository = repository,
                        modifier = Modifier.weight(1f),
                    )

                    else -> {
                        val infoOpen = state.infoPanel != null
                        val replaceConversationWithInfo = infoOpen && (
                            isNarrow ||
                                (effectiveExpanded && availableWidth < 1200.dp) ||
                                (!effectiveExpanded && availableWidth < 880.dp)
                            )
                        if ((!isNarrow || state.openChat == null) && !replaceConversationWithInfo) {
                            ConversationPane(
                                state = state,
                                repository = repository,
                                videoFrame = videoFrame,
                                showBackButton = isNarrow,
                                isDraggingFiles = isDraggingFiles,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (replaceConversationWithInfo) {
                            state.infoPanel?.let { info ->
                                InfoSidePanel(
                                    info = info,
                                    repository = repository,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        } else {
                            AnimatedVisibility(visible = infoOpen) {
                                state.infoPanel?.let { info ->
                                    InfoSidePanel(
                                        info = info,
                                        repository = repository,
                                        modifier = Modifier.width(396.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EngineLoadingView() {
    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ZapBrandMark(size = 56.dp)
            LoadingIndicator(modifier = Modifier.size(36.dp))
            Text(
                text = "Starting ZapA engine…",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StartupErrorView(message: String) {
    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier.widthIn(max = 520.dp).padding(24.dp),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(AppIcons.ErrorOutline, contentDescription = null, tint = AccentRose, modifier = Modifier.size(36.dp))
                Text(
                    text = "Could not start ZapA engine",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Convenience entry for previews or simple host shells. */
@Composable
fun App(demo: Boolean = false) {
    val repository = remember { ZapRepository(EngineConfig(demo = demo)).also { it.start() } }
    DisposableEffect(Unit) { onDispose { repository.close() } }
    Box(Modifier.fillMaxSize()) {
        Text("ZapA desktop host runs via desktopApp/src/main.kt", color = Color.Gray)
    }
}

package id.andreasmlbngaol.zap_a.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.andreasmlbngaol.zap_a.PlatformVerticalScrollbar
import id.andreasmlbngaol.zap_a.copyTextToClipboard
import id.andreasmlbngaol.zap_a.data.InfoPanelDto
import id.andreasmlbngaol.zap_a.data.ZapRepository
import id.andreasmlbngaol.zap_a.data.ZapSnapshot
import id.andreasmlbngaol.zap_a.openExternalUrl
import id.andreasmlbngaol.zap_a.ui.components.AppIcons
import id.andreasmlbngaol.zap_a.ui.components.ConnectedFontScaleGroup
import id.andreasmlbngaol.zap_a.ui.components.ConnectedThemeGroup
import id.andreasmlbngaol.zap_a.ui.components.NavSectionCard
import id.andreasmlbngaol.zap_a.ui.components.ZapAvatar
import id.andreasmlbngaol.zap_a.ui.components.ZapTooltip
import id.andreasmlbngaol.zap_a.ui.components.formatBytes
import id.andreasmlbngaol.zap_a.ui.components.loadBitmapFromFile
import id.andreasmlbngaol.zap_a.ui.theme.AccentEmerald
import id.andreasmlbngaol.zap_a.ui.theme.AccentRose
import id.andreasmlbngaol.zap_a.ui.theme.FontScalePreset
import id.andreasmlbngaol.zap_a.ui.theme.ThemeMode
import kotlinx.serialization.json.put

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun InfoSidePanel(
    info: InfoPanelDto,
    repository: ZapRepository,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        when (info.view) {
            "media" -> {
                NavSectionCard(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    InfoSubViewHeader(title = "Media", repository = repository)
                    if (info.mediaPending) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { LoadingIndicator() }
                    } else if (info.mediaItems.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No shared media yet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(info.mediaItems, key = { it.messageId }) { item ->
                                val bmp by produceState<androidx.compose.ui.graphics.ImageBitmap?>(initialValue = null, item.path, item.isVideo) {
                                    value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                        if (item.isVideo) loadVideoPosterFrame(item.path)
                                        else loadImageBitmapAnyFormat(item.path)
                                    }
                                }
                                Surface(
                                    onClick = {
                                        repository.cmd("openMessage") {
                                            put("chat", info.chat.id)
                                            put("message", item.messageId)
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        if (bmp != null) {
                                            Image(
                                                bmp!!,
                                                null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)),
                                            )
                                        } else {
                                            Icon(
                                                if (item.isVideo) AppIcons.Videocam else AppIcons.Image,
                                                null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(28.dp),
                                            )
                                        }
                                        Text(item.label, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "docs" -> {
                NavSectionCard(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    InfoSubViewHeader(title = "Documents", repository = repository)
                    if (info.mediaPending) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { LoadingIndicator() }
                    } else if (info.docItems.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No documents yet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(info.docItems, key = { it.messageId }) { item ->
                                Surface(
                                    onClick = {
                                        if (item.path != null) {
                                            repository.cmd("openFile") { put("path", item.path) }
                                        } else {
                                            repository.cmd("openMessage") {
                                                put("chat", info.chat.id)
                                                put("message", item.messageId)
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(AppIcons.Document, null, tint = MaterialTheme.colorScheme.primary)
                                        Text(item.label, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "links" -> {
                NavSectionCard(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    InfoSubViewHeader(title = "Links", repository = repository)
                    if (info.mediaPending) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { LoadingIndicator() }
                    } else if (info.linkItems.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No links yet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(info.linkItems, key = { "${it.messageId}:${it.url}" }) { link ->
                                Surface(
                                    onClick = { openExternalUrl(link.url) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        link.title?.let { Text(it, style = MaterialTheme.typography.titleSmall, maxLines = 1) }
                                        Text(
                                            link.url,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "members" -> {
                NavSectionCard(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    InfoSubViewHeader(title = "Members (${info.members.size})", repository = repository)
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(info.members, key = { it.id }) { m ->
                            var mMenu by remember { mutableStateOf(false) }
                            Box {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        if (info.canManageGroup && !m.isCreator) mMenu = true
                                    },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        ZapAvatar(name = m.name, id = m.id, avatarPath = m.avatar, size = 34.dp)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(m.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                                            m.phone?.let {
                                                Text("+$it", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        if (m.isAdmin || m.isCreator) {
                                            Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                                Text(
                                                    if (m.isCreator) "Owner" else "Admin",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                                DropdownMenu(expanded = mMenu, onDismissRequest = { mMenu = false }) {
                                    DropdownMenuItem(
                                        text = { Text(if (m.isAdmin) "Dismiss as admin" else "Make admin") },
                                        onClick = {
                                            mMenu = false
                                            repository.cmd("changeGroupMember") {
                                                put("chat", info.chat.id)
                                                put("member", m.id)
                                                put("change", if (m.isAdmin) "demote" else "promote")
                                            }
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Remove from group", color = AccentRose) },
                                        onClick = {
                                            mMenu = false
                                            repository.cmd("showDialog") {
                                                put("kind", "confirmRemoveMember")
                                                put("chat", info.chat.id)
                                                put("member", m.id)
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            "permissions" -> {
                val gs = info.groupSettings
                NavSectionCard(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    InfoSubViewHeader(title = "Group permissions", repository = repository)
                    InfoSwitchRow("Members can edit info", info.infoLocked == false) { checked ->
                        repository.cmd("setGroupPermission") { put("chat", info.chat.id); put("permission", "editInfo"); put("members", checked) }
                    }
                    InfoSwitchRow("Members can send messages", gs?.announce == false) { checked ->
                        repository.cmd("setGroupPermission") { put("chat", info.chat.id); put("permission", "sendMessages"); put("members", checked) }
                    }
                    InfoSwitchRow("Members can add people", gs?.membersAdd == true) { checked ->
                        repository.cmd("setGroupPermission") { put("chat", info.chat.id); put("permission", "addMembers"); put("members", checked) }
                    }
                    InfoSwitchRow("Approve new members", gs?.approval == true) { checked ->
                        repository.cmd("setGroupPermission") { put("chat", info.chat.id); put("permission", "approveMembers"); put("members", checked) }
                    }
                }
            }

            else -> {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Profile Island (close X embedded directly, no separate header card)
                    NavSectionCard(
                        contentPadding = PaddingValues(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            ZapTooltip("Close info", modifier = Modifier.align(Alignment.TopEnd)) {
                                IconButton(
                                    onClick = { repository.cmd("closeInfo") },
                                    shapes = IconButtonDefaults.shapes(),
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                                }
                            }
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                ZapAvatar(
                                    name = info.chat.name,
                                    id = info.chat.id,
                                    avatarPath = info.chat.avatar,
                                    isGroup = info.chat.kind == "group",
                                    size = 84.dp,
                                )
                                Text(
                                    info.chat.name,
                                    style = MaterialTheme.typography.titleLargeEmphasized,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                        info.description?.takeIf { it.isNotBlank() }?.let {
                            Text(
                                it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilledTonalButton(
                                onClick = { repository.cmd("showInfoView") { put("view", "media") } },
                                shapes = ButtonDefaults.shapes(),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = Modifier.weight(1f),
                            ) { Text("Media", maxLines = 1) }
                            FilledTonalButton(
                                onClick = { repository.cmd("showInfoView") { put("view", "docs") } },
                                shapes = ButtonDefaults.shapes(),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = Modifier.weight(1f),
                            ) { Text("Docs", maxLines = 1) }
                            FilledTonalButton(
                                onClick = { repository.cmd("showInfoView") { put("view", "links") } },
                                shapes = ButtonDefaults.shapes(),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = Modifier.weight(1f),
                            ) { Text("Links", maxLines = 1) }
                        }
                    }

                    // Group Options Island
                    if (info.chat.kind == "group") {
                        NavSectionCard(contentPadding = PaddingValues(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            InfoActionRow("Members (${info.members.size})") {
                                repository.cmd("showInfoView") { put("view", "members") }
                            }
                            if (info.canAddMembers) {
                                InfoActionRow("Add members") {
                                    repository.cmd("showDialog") { put("kind", "addGroupMembers"); put("chat", info.chat.id) }
                                }
                            }
                            if (info.canManageGroup) {
                                InfoActionRow("Group permissions") {
                                    repository.cmd("showInfoView") { put("view", "permissions") }
                                }
                            }
                            if (info.canShareInviteLink) {
                                InfoActionRow(info.inviteLink?.url ?: "Fetch invite link") {
                                    val url = info.inviteLink?.url
                                    if (url != null) copyTextToClipboard(url)
                                    else repository.cmd("fetchInviteLink") { put("chat", info.chat.id) }
                                }
                            }
                        }
                    }

                    // Actions Island
                    NavSectionCard(contentPadding = PaddingValues(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        InfoActionRow("Export chat") {
                            repository.cmd("showDialog") { put("kind", "exportChat"); put("chat", info.chat.id) }
                        }
                        if (info.chat.kind == "group" && !info.chat.left) {
                            InfoActionRow("Leave group", danger = true) {
                                repository.cmd("showDialog") { put("kind", "confirmLeaveGroup"); put("chat", info.chat.id) }
                            }
                        }
                        InfoActionRow("Delete chat", danger = true) {
                            repository.cmd("showDialog") { put("kind", "confirmDeleteChat"); put("chat", info.chat.id) }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun InfoSubViewHeader(title: String, repository: ZapRepository) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ZapTooltip("Back") {
            FilledTonalIconButton(
                onClick = { repository.cmd("showInfoView") { put("view", "overview") } },
                shapes = IconButtonDefaults.shapes(),
                modifier = Modifier.size(34.dp),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", modifier = Modifier.size(18.dp))
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMediumEmphasized,
            modifier = Modifier.weight(1f),
        )
        ZapTooltip("Close info") {
            IconButton(
                onClick = { repository.cmd("closeInfo") },
                shapes = IconButtonDefaults.shapes(),
                modifier = Modifier.size(34.dp),
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun InfoActionRow(
    label: String,
    danger: Boolean = false,
    onSurfaceCard: Boolean = false,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (danger) {
            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
        } else if (onSurfaceCard) {
            MaterialTheme.colorScheme.surfaceContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (danger) AccentRose else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
        )
    }
}

@Composable
private fun InfoSwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

private enum class SettingsTab(val label: String, val icon: ImageVector) {
    GENERAL("General", AppIcons.Palette),
    CHATS("Chats", AppIcons.Chat),
    PRIVACY("Privacy", AppIcons.Shield),
    DESKTOP("Desktop", AppIcons.Bell),
    NETWORK("Network", AppIcons.Link),
    ACCOUNT("Account", AppIcons.Person),
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: ZapSnapshot,
    repository: ZapRepository,
    themeMode: ThemeMode,
    fontScalePreset: FontScalePreset,
    onSelectTheme: (ThemeMode) -> Unit,
    onSelectFontScale: (FontScalePreset) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = state.settings
    var selectedTab by remember { mutableStateOf(SettingsTab.GENERAL) }
    val scrollState = rememberScrollState()
    var proxyDraft by remember(s.proxy) { mutableStateOf(s.proxy) }
    var giphyDraft by remember(s.giphyKey) { mutableStateOf(s.giphyKey) }
    var profileName by remember(state.meName) { mutableStateOf(state.meName.orEmpty()) }
    var profileAbout by remember(state.meAbout) { mutableStateOf(state.meAbout.orEmpty()) }

    LaunchedEffect(selectedTab) {
        scrollState.scrollTo(0)
    }

    val appearanceCard: @Composable () -> Unit = {
        SettingsSection(title = "Appearance") {
            Text(
                text = "Theme",
                style = MaterialTheme.typography.labelLargeEmphasized,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ConnectedThemeGroup(selected = themeMode, onSelect = onSelectTheme)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Font Size",
                style = MaterialTheme.typography.labelLargeEmphasized,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ConnectedFontScaleGroup(selected = fontScalePreset, onSelect = onSelectFontScale)
            SettingsToggle("Custom title bar", "Use ZapA's M3 window chrome", s.customTitlebar) {
                repository.cmd("setCustomTitlebar") { put("enabled", it) }
            }
            SettingsToggle("Chat wallpaper", "Subtle tonal canvas behind messages", s.showWallpaper) {
                repository.cmd("setShowWallpaper") { put("enabled", it) }
            }
        }
    }

    val profileCard: @Composable () -> Unit = {
        SettingsSection(title = "Profile") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                ZapAvatar(name = state.meName ?: "Me", id = state.me ?: "me", avatarPath = state.meAvatar, size = 58.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = profileName,
                        onValueChange = { profileName = it },
                        label = { Text("Display name") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = profileAbout,
                        onValueChange = { profileAbout = it },
                        label = { Text("About") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { repository.cmd("pickProfilePicture") },
                    shapes = ButtonDefaults.shapes(),
                ) { Text("Change photo") }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        repository.cmd("setProfile") {
                            put("name", profileName.trim())
                            put("about", profileAbout.trim())
                        }
                    },
                    shapes = ButtonDefaults.shapes(),
                ) { Text("Save profile") }
            }
        }
    }

    val chatsCard: @Composable () -> Unit = {
        SettingsSection(title = "Chats & Behavior") {
            SettingsToggle("Enter sends message", "When off, use Ctrl+Enter to send", s.enterSends) {
                repository.cmd("setEnterSends") { put("enabled", it) }
            }
            SettingsToggle("Auto-download media", "Download photos & files automatically", s.autoDownload) {
                repository.cmd("setAutoDownload") { put("enabled", it) }
            }
            SettingsToggle("Keep chats archived", "Stay archived when new messages arrive", s.keepChatsArchived) {
                repository.cmd("setKeepChatsArchived") { put("enabled", it) }
            }
            SettingsToggle("Prefetch older history", "Ask your phone for older messages in background", s.historyPrefetch) {
                repository.cmd("setHistoryPrefetch") { put("enabled", it) }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Download folder", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        s.downloadFolder ?: "Default cache folder",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                FilledTonalButton(
                    onClick = { repository.cmd("pickDownloadFolder") },
                    shapes = ButtonDefaults.shapes(),
                ) { Text("Choose…") }
            }
        }
    }

    val privacyCard: @Composable () -> Unit = {
        SettingsSection(title = "Privacy & Security") {
            SettingsToggle("Send read receipts", "Blue double ticks when you open a chat", s.sendReadReceipts) {
                repository.cmd("setSendReadReceipts") { put("enabled", it) }
            }
            SettingsToggle("Send typing indicators", "Show when you are typing or recording", s.sendTyping) {
                repository.cmd("setSendTyping") { put("enabled", it) }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("App lock", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        if (s.appLockConfigured) "Password enabled" else "Off · protect this window with a password",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (s.appLockConfigured) AccentEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (s.appLockConfigured) {
                    TextButton(
                        onClick = { repository.cmd("openAppLockForm") { put("mode", "remove") } },
                        shapes = ButtonDefaults.shapes(),
                    ) { Text("Turn off", color = AccentRose) }
                } else {
                    FilledTonalButton(
                        onClick = { repository.cmd("openAppLockForm") { put("mode", "set") } },
                        shapes = ButtonDefaults.shapes(),
                    ) { Text("Set password") }
                }
            }
            InfoActionRow("Blocked contacts (${state.blocklist.size})", onSurfaceCard = true) {
                repository.cmd("fetchBlocklist")
                repository.cmd("showDialog") { put("kind", "blockedContacts") }
            }
        }
    }

    val desktopCard: @Composable () -> Unit = {
        SettingsSection(title = "Desktop & Notifications") {
            SettingsToggle("Keep running in background", "Minimize to system tray when window closes", s.keepRunningInBackground) {
                repository.cmd("setKeepRunningInBackground") { put("enabled", it) }
            }
            SettingsToggle("Desktop notifications", "Notify on incoming messages when away", s.notifications) {
                repository.cmd("setNotifications") { put("enabled", it) }
            }
            SettingsToggle("Show message previews", "Include sender and text in notifications", s.notificationContent) {
                repository.cmd("setNotificationContent") { put("enabled", it) }
            }
            s.startWithSystem?.let { autoStart ->
                SettingsToggle("Start at login", "Launch ZapA in the background at sign-in", autoStart) {
                    repository.cmd("setStartWithSystem") { put("enabled", it) }
                }
            }
        }
    }

    val integrationsCard: @Composable () -> Unit = {
        SettingsSection(title = "Network & Integrations") {
            OutlinedTextField(
                value = proxyDraft,
                onValueChange = { proxyDraft = it },
                label = { Text("Proxy URL (optional)") },
                placeholder = { Text("socks5h://127.0.0.1:9050") },
                singleLine = true,
                shape = MaterialTheme.shapes.large,
                trailingIcon = {
                    TextButton(
                        onClick = { repository.cmd("setProxy") { put("proxy", proxyDraft.trim()) } },
                        shapes = ButtonDefaults.shapes(),
                    ) { Text("Apply") }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = giphyDraft,
                onValueChange = { giphyDraft = it },
                label = { Text("GIPHY API key (optional)") },
                singleLine = true,
                shape = MaterialTheme.shapes.large,
                trailingIcon = {
                    TextButton(
                        onClick = { repository.cmd("setGiphyKey") { put("key", giphyDraft.trim()) } },
                        shapes = ButtonDefaults.shapes(),
                    ) { Text("Save") }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    val storageCard: @Composable () -> Unit = {
        SettingsSection(title = "Storage & Account") {
            s.storageStats?.let { st ->
                Text(
                    "Cached media: ${formatBytes(st.bytesTotal)} across ${st.filesTotal} files",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledTonalButton(
                    onClick = { repository.cmd("clearMediaCache") { put("id", state.activeAccountId) } },
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Text("Clear cache")
                }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = { repository.cmd("showDialog") { put("kind", "confirmUnlink") } },
                    shapes = ButtonDefaults.shapes(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text("Unlink device")
                }
            }
        }
    }

    val aboutCard: @Composable () -> Unit = {
        SettingsSection(
            title = "About",
            trailing = {
                FilledTonalButton(
                    onClick = { repository.cmd("showUpdate") },
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.updateAvailable?.let { "Update $it" } ?: "Check updates")
                }
            },
        ) {
            Text("ZapA · Compose Desktop (M3 Expressive)", style = MaterialTheme.typography.titleSmall)
            Text(
                "Powered by ZapFast Rust engine v${s.version}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            navigationIcon = {
                IconButton(onClick = onBack, shapes = IconButtonDefaults.shapes()) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            },
            title = {
                Text("Settings", style = MaterialTheme.typography.headlineSmallEmphasized)
            },
        )

        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val isWide = maxWidth >= 760.dp

            val tabContent: @Composable () -> Unit = {
                Column(
                    modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    when (selectedTab) {
                        SettingsTab.GENERAL -> {
                            appearanceCard()
                            profileCard()
                        }
                        SettingsTab.CHATS -> chatsCard()
                        SettingsTab.PRIVACY -> privacyCard()
                        SettingsTab.DESKTOP -> desktopCard()
                        SettingsTab.NETWORK -> integrationsCard()
                        SettingsTab.ACCOUNT -> {
                            storageCard()
                            aboutCard()
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }

            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.width(232.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            SettingsTab.entries.forEach { tab ->
                                val active = selectedTab == tab
                                Surface(
                                    onClick = { selectedTab = tab },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                    modifier = Modifier.fillMaxWidth().height(42.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Icon(
                                            tab.icon,
                                            contentDescription = null,
                                            tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = tab.label,
                                            style = if (active) MaterialTheme.typography.labelLargeEmphasized else MaterialTheme.typography.labelLarge,
                                            color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(scrollState),
                            horizontalAlignment = Alignment.Start,
                        ) {
                            tabContent()
                        }
                        PlatformVerticalScrollbar(
                            scrollState = scrollState,
                            modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight().padding(end = 2.dp),
                        )
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            SettingsTab.entries.forEach { tab ->
                                FilterChip(
                                    selected = selectedTab == tab,
                                    onClick = { selectedTab = tab },
                                    leadingIcon = { Icon(tab.icon, null, modifier = Modifier.size(16.dp)) },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                                    shape = RoundedCornerShape(12.dp),
                                )
                            }
                        }
                        tabContent()
                    }
                    PlatformVerticalScrollbar(
                        scrollState = scrollState,
                        modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight().padding(end = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                )
                trailing?.invoke()
            }
            content()
        }
    }
}

@Composable
private fun SettingsToggle(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

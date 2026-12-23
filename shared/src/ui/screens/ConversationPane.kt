package id.andreasmlbngaol.zap_a.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import id.andreasmlbngaol.zap_a.PlatformLazyVerticalScrollbar
import id.andreasmlbngaol.zap_a.copyTextToClipboard
import id.andreasmlbngaol.zap_a.data.MessageDto
import id.andreasmlbngaol.zap_a.data.OpenChatDto
import id.andreasmlbngaol.zap_a.data.ZapRepository
import id.andreasmlbngaol.zap_a.data.ZapSnapshot
import id.andreasmlbngaol.zap_a.openExternalUrl
import id.andreasmlbngaol.zap_a.pickFilesDialog
import id.andreasmlbngaol.zap_a.ui.components.AppIcons
import id.andreasmlbngaol.zap_a.ui.components.NavSectionCard
import id.andreasmlbngaol.zap_a.ui.components.WhatsAppMarkupText
import id.andreasmlbngaol.zap_a.ui.components.ZapAvatar
import id.andreasmlbngaol.zap_a.ui.components.ZapBrandMark
import id.andreasmlbngaol.zap_a.ui.components.ZapTooltip
import id.andreasmlbngaol.zap_a.ui.components.decodeBase64Bitmap
import id.andreasmlbngaol.zap_a.ui.components.formatBytes
import id.andreasmlbngaol.zap_a.ui.components.formatDuration
import id.andreasmlbngaol.zap_a.ui.components.formatTimeOnly
import id.andreasmlbngaol.zap_a.ui.components.formatTimestamp
import id.andreasmlbngaol.zap_a.ui.components.loadBitmapFromFile
import id.andreasmlbngaol.zap_a.ui.theme.AccentAmber
import id.andreasmlbngaol.zap_a.ui.theme.AccentEmerald
import id.andreasmlbngaol.zap_a.ui.theme.AccentRose
import id.andreasmlbngaol.zap_a.ui.theme.LocalZapColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.add
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val QUICK_REACTIONS = listOf("👍", "❤️", "😂", "😮", "😢")

/**
 * Main conversation workspace mirroring AGent's airy M3 Expressive ChatMainPane:
 * clean `background` canvas, frameless TopAppBar with tonal icon buttons,
 * generous horizontal padding, borderless tonal bubbles, centered floating
 * scroll-to-bottom FAB, and floating rounded composer pill.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ConversationPane(
    state: ZapSnapshot,
    repository: ZapRepository,
    videoFrame: ImageBitmap?,
    showBackButton: Boolean,
    isDraggingFiles: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val open = state.openChat

    if (open == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ZapBrandMark(
                    size = 68.dp,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                    text = "ZapA",
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Select a conversation on the left to begin.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                FilledTonalButton(
                    onClick = { repository.cmd("showDialog") { put("kind", "newChat") } },
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("New Chat")
                }
            }
        }
        return
    }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var headerMenuOpen by remember { mutableStateOf(false) }

    var composerText by remember(open.chat.id, open.editingId) { mutableStateOf(open.composer) }
    LaunchedEffect(open.composer) {
        if (open.composer != composerText) composerText = open.composer
    }

    val mentionQuery = remember(open.chat.kind, composerText, open.groupMembers, open.canMentionEveryone) {
        if (open.chat.kind == "group" && (open.groupMembers.isNotEmpty() || open.canMentionEveryone)) {
            trailingMentionQuery(composerText)
        } else {
            null
        }
    }
    val mentionSuggestions = remember(mentionQuery, open.groupMembers, open.canMentionEveryone, state.me) {
        if (mentionQuery == null) {
            emptyList()
        } else {
            val q = mentionQuery.lowercase()
            val list = mutableListOf<id.andreasmlbngaol.zap_a.data.ContactDto>()
            if (open.canMentionEveryone && (q.isEmpty() || "all".startsWith(q) || "everyone".startsWith(q))) {
                list.add(
                    id.andreasmlbngaol.zap_a.data.ContactDto(
                        id = "mention-all",
                        name = "all",
                    ),
                )
            }
            val matching = open.groupMembers
                .filter { m -> m.id != state.me }
                .filter { m ->
                    q.isEmpty() ||
                        m.name.contains(q, ignoreCase = true) ||
                        (m.phone?.contains(q) == true)
                }
                .sortedBy { m -> if (m.name.startsWith(q, ignoreCase = true)) 0 else 1 }
            list.addAll(matching)
            list.take(7)
        }
    }
    var mentionSelectedIdx by remember(mentionSuggestions) { mutableStateOf(0) }
    var mentionDismissed by remember(composerText) { mutableStateOf(false) }
    val showMentionOverlay = mentionSuggestions.isNotEmpty() && !mentionDismissed && state.picker == null

    val topEmojis = remember(open.emojiSuggestions) { open.emojiSuggestions.take(7) }
    var emojiSelectedIdx by remember(topEmojis) { mutableStateOf(-1) }
    var emojiDismissed by remember(open.composer) { mutableStateOf(false) }
    val showEmojiOverlay = !showMentionOverlay && topEmojis.isNotEmpty() && !emojiDismissed && state.picker == null
    val composerPadding = if (showBackButton) 12.dp else 28.dp
    var albumViewerItems by remember { mutableStateOf<List<MessageDto>?>(null) }
    var albumViewerIndex by remember { mutableStateOf(0) }
    var reactPickerTarget by remember(open.chat.id) { mutableStateOf<MessageDto?>(null) }
    var contactCardTarget by remember(open.chat.id) { mutableStateOf<ParsedContactCard?>(null) }
    var phoneActionTarget by remember(open.chat.id) { mutableStateOf<String?>(null) }
    val handleLinkClick: (String) -> Unit = { url ->
        if (url.startsWith("tel:", ignoreCase = true)) {
            val number = url.substring(4).trim()
            if (number.isNotEmpty()) phoneActionTarget = number
        } else {
            openExternalUrl(url)
        }
    }
    val openMoreReactions: (MessageDto) -> Unit = { target ->
        reactPickerTarget = target
        if (state.picker == null || state.picker.tab != "emoji") {
            repository.cmd("togglePicker") { put("tab", "emoji") }
        }
    }

    val showScrollToBottom by remember { derivedStateOf { listState.canScrollForward } }
    val lastMessage = open.messages.lastOrNull()
    val lastMessageId = lastMessage?.id
    val lastMessageFromMe = lastMessage?.fromMe == true
    val entries = remember(open.messages) { buildTranscriptEntries(open.messages) }
    val senderAvatars = remember(open.groupMembers) {
        open.groupMembers.associate { it.id to it.avatar }
    }
    var previousChatId by remember { mutableStateOf<String?>(null) }
    var previousLastMessageId by remember { mutableStateOf<String?>(null) }

    // Scroll to the true bottom item (accounting for load-older header, date chips, and albums).
    // Only key on chat/scrollToBottom/lastMessageId so prepending older history does not jump down.
    LaunchedEffect(open.chat.id, open.scrollToBottom, lastMessageId) {
        val chatChanged = previousChatId != open.chat.id
        val newBottomMessage = !chatChanged && lastMessageId != null && lastMessageId != previousLastMessageId
        val wasNearBottom = run {
            val total = listState.layoutInfo.totalItemsCount
            total == 0 || !listState.canScrollForward ||
                (listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0) >= total - 4
        }

        if (entries.isEmpty()) {
            previousChatId = open.chat.id
            previousLastMessageId = lastMessageId
            return@LaunchedEffect
        }
        val shouldScroll = chatChanged || open.scrollToBottom || (newBottomMessage && (lastMessageFromMe || wasNearBottom))
        if (shouldScroll) {
            androidx.compose.runtime.withFrameNanos { }
            val lastItem = (listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0)
            listState.scrollToItem(lastItem, 100_000)
        }
        previousChatId = open.chat.id
        previousLastMessageId = lastMessageId
    }

    LaunchedEffect(open.jumpToMessageId, entries) {
        val target = open.jumpToMessageId ?: return@LaunchedEffect
        val entryIdx = entries.indexOfFirst { entry ->
            when (entry) {
                is TranscriptEntry.Single -> entry.message.id == target
                is TranscriptEntry.Album -> entry.items.any { it.id == target }
            }
        }
        if (entryIdx >= 0) {
            val offset = if (!open.historyComplete) 1 else 0
            listState.animateScrollToItem((entryIdx + offset).coerceAtLeast(0))
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Scaffold(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                if (open.selection.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 10.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        IconButton(onClick = { repository.cmd("cancelSelection") }, shapes = IconButtonDefaults.shapes()) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cancel selection")
                        }
                        Text(
                            text = "${open.selection.size} selected",
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        FilledTonalButton(
                            onClick = {
                                repository.cmd("openForward") {
                                    put("chat", open.chat.id)
                                    putJsonArray("messages") { open.selection.forEach { add(it) } }
                                }
                            },
                            shapes = ButtonDefaults.shapes(),
                        ) {
                            Icon(AppIcons.Forward, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Forward")
                        }
                    }
                } else {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                        ),
                        navigationIcon = {
                            if (showBackButton) {
                                IconButton(
                                    onClick = { repository.closeChat() },
                                    shapes = IconButtonDefaults.shapes(),
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                                }
                            }
                        },
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                    ) {
                                        if (state.infoPanel?.chat?.id == open.chat.id) {
                                            repository.cmd("closeInfo")
                                        } else {
                                            repository.cmd("openInfo") { put("chat", open.chat.id) }
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                ZapAvatar(
                                    name = open.chat.name,
                                    id = open.chat.id,
                                    avatarPath = open.chat.avatar,
                                    isGroup = open.chat.kind == "group",
                                    size = 38.dp,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = open.chat.name,
                                        style = MaterialTheme.typography.titleMediumEmphasized,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    val subtitle = when {
                                        open.typing.isNotEmpty() -> {
                                            val first = open.typing.first()
                                            if (open.chat.kind == "group") {
                                                "${first.name} is ${if (first.recording) "recording…" else "typing…"}"
                                            } else {
                                                if (first.recording) "recording audio…" else "typing…"
                                            }
                                        }
                                        open.presence?.online == true -> "online"
                                        open.presence?.lastSeen != null -> "last seen ${formatTimestamp(open.presence.lastSeen)}"
                                        open.chat.kind == "group" && open.groupMembers.isNotEmpty() -> "${open.groupMembers.size} members"
                                        open.blocked -> "Blocked"
                                        else -> ""
                                    }
                                    if (subtitle.isNotEmpty()) {
                                        Text(
                                            text = subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (open.typing.isNotEmpty() || open.presence?.online == true) {
                                                AccentEmerald
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        },
                        actions = {
                            Row(
                                modifier = Modifier.padding(end = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (open.canCall) {
                                    ZapTooltip("Voice call") {
                                        FilledTonalIconButton(
                                            onClick = { repository.cmd("startCall") { put("chat", open.chat.id); put("video", false) } },
                                            shapes = IconButtonDefaults.shapes(),
                                            modifier = Modifier.size(38.dp),
                                        ) {
                                            Icon(Icons.Rounded.Call, "Voice call", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    ZapTooltip("Video call") {
                                        FilledTonalIconButton(
                                            onClick = { repository.cmd("startCall") { put("chat", open.chat.id); put("video", true) } },
                                            shapes = IconButtonDefaults.shapes(),
                                            modifier = Modifier.size(38.dp),
                                        ) {
                                            Icon(AppIcons.Videocam, "Video call", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                ZapTooltip("Search in chat") {
                                    FilledTonalIconButton(
                                        onClick = {
                                            if (open.chatSearchOpen) repository.cmd("closeChatSearch")
                                            else repository.cmd("openChatSearch")
                                        },
                                        shapes = IconButtonDefaults.shapes(),
                                        modifier = Modifier.size(38.dp),
                                    ) {
                                        Icon(Icons.Rounded.Search, "Search in chat", modifier = Modifier.size(18.dp))
                                    }
                                }
                                ZapTooltip("Chat info") {
                                    FilledTonalIconButton(
                                        onClick = {
                                            if (state.infoPanel != null) repository.cmd("closeInfo")
                                            else repository.cmd("openInfo") { put("chat", open.chat.id) }
                                        },
                                        shapes = IconButtonDefaults.shapes(),
                                        modifier = Modifier.size(38.dp),
                                    ) {
                                        Icon(Icons.Rounded.Info, "Chat info", modifier = Modifier.size(18.dp))
                                    }
                                }
                                Box {
                                    ZapTooltip("More options") {
                                        IconButton(
                                            onClick = { headerMenuOpen = true },
                                            shapes = IconButtonDefaults.shapes(),
                                            modifier = Modifier.size(38.dp),
                                        ) {
                                            Icon(Icons.Rounded.MoreVert, "Menu", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = headerMenuOpen,
                                        onDismissRequest = { headerMenuOpen = false },
                                        shape = MaterialTheme.shapes.extraLarge,
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Select messages") },
                                            leadingIcon = { Icon(AppIcons.CheckCircle, null, modifier = Modifier.size(18.dp)) },
                                            onClick = { headerMenuOpen = false; repository.cmd("startSelection") },
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Export chat") },
                                            leadingIcon = { Icon(AppIcons.Download, null, modifier = Modifier.size(18.dp)) },
                                            onClick = {
                                                headerMenuOpen = false
                                                repository.cmd("showDialog") { put("kind", "exportChat"); put("chat", open.chat.id) }
                                            },
                                        )
                                        DropdownMenuItem(
                                            text = { Text(if (open.blocked) "Unblock" else "Block") },
                                            leadingIcon = { Icon(AppIcons.Block, null, modifier = Modifier.size(18.dp)) },
                                            onClick = {
                                                headerMenuOpen = false
                                                repository.cmd("showDialog") {
                                                    put("kind", "confirmBlock")
                                                    put("chat", open.chat.id)
                                                    put("blocked", !open.blocked)
                                                }
                                            },
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Clear chat", color = AccentRose) },
                                            leadingIcon = { Icon(AppIcons.DeleteOutline, null, tint = AccentRose, modifier = Modifier.size(18.dp)) },
                                            onClick = {
                                                headerMenuOpen = false
                                                repository.cmd("showDialog") { put("kind", "confirmClearChat"); put("chat", open.chat.id) }
                                            },
                                        )
                                    }
                                }
                            }
                        },
                    )
                }
            },
            bottomBar = {
                FloatingComposerBar(
                    state = state,
                    open = open,
                    composerText = composerText,
                    onComposerChange = { next ->
                        composerText = next
                        repository.setComposer(next)
                    },
                    onSend = {
                        if (composerText.isNotBlank() || open.pending.isNotEmpty() || open.editingId != null) {
                            repository.sendComposer()
                            composerText = ""
                        }
                    },
                    showEmojiOverlay = showEmojiOverlay,
                    topEmojis = topEmojis,
                    emojiSelectedIdx = emojiSelectedIdx,
                    onEmojiSelectedIdxChange = { emojiSelectedIdx = it },
                    onDismissEmojiOverlay = { emojiDismissed = true },
                    showMentionOverlay = showMentionOverlay,
                    mentionSuggestions = mentionSuggestions,
                    mentionSelectedIdx = mentionSelectedIdx,
                    onMentionSelectedIdxChange = { mentionSelectedIdx = it },
                    onDismissMentionOverlay = { mentionDismissed = true },
                    onPickMention = { member ->
                        val insertedName = if (member.id == "mention-all") "all" else member.name
                        composerText = replaceTrailingMentionToken(composerText, insertedName)
                        repository.cmd("insertMention") {
                            put("id", member.id)
                            put("name", member.name)
                        }
                        mentionDismissed = true
                    },
                    repository = repository,
                    horizontalPadding = composerPadding,
                    hideComposerPicker = reactPickerTarget != null,
                )
            },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                // Pinned message floating pill
                if (open.pins.isNotEmpty()) {
                    val firstPin = open.pins.first()
                    Surface(
                        onClick = {
                            repository.cmd("openMessage") {
                                put("chat", open.chat.id)
                                put("message", firstPin.messageId)
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (showBackButton) 12.dp else 28.dp, vertical = 4.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(AppIcons.Pin, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                            Text(
                                text = firstPin.summary.ifBlank { "Pinned message" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            if (open.pins.size > 1) {
                                Text("+${open.pins.size - 1}", style = MaterialTheme.typography.labelSmallEmphasized, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(
                            start = if (showBackButton) 16.dp else 32.dp,
                            end = if (showBackButton) 16.dp else 36.dp,
                            top = 12.dp,
                            bottom = 16.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        if (!open.historyComplete) {
                            item(key = "load-older") {
                                Box(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), contentAlignment = Alignment.Center) {
                                    if (open.loadingOlder) {
                                        LoadingIndicator(modifier = Modifier.size(24.dp))
                                    } else {
                                        FilledTonalButton(
                                            onClick = {
                                                repository.cmd("loadOlder") {
                                                    put("chat", open.chat.id)
                                                    put("explicit", true)
                                                }
                                            },
                                            shapes = ButtonDefaults.shapes(),
                                        ) {
                                            Text("Load older messages", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }

                        itemsIndexed(
                            items = entries,
                            key = { _, entry -> entry.key },
                        ) { index, entry ->
                            val prevMsg = entries.getOrNull(index - 1)?.lastMessage
                            val nextMsg = entries.getOrNull(index + 1)?.firstMessage
                            val msg = entry.firstMessage
                            val showDate = prevMsg == null || dayKey(prevMsg.timestamp) != dayKey(msg.timestamp)
                            val samePrev = !showDate && prevMsg.fromMe == msg.fromMe && prevMsg.sender == msg.sender && prevMsg.kind != "disappearingTimer" && msg.kind != "disappearingTimer"
                            val sameNext = nextMsg != null && dayKey(nextMsg.timestamp) == dayKey(msg.timestamp) && nextMsg.fromMe == msg.fromMe && nextMsg.sender == msg.sender && nextMsg.kind != "disappearingTimer"

                            if (showDate) {
                                DateSeparatorChip(msg.timestamp)
                            }

                            when (entry) {
                                is TranscriptEntry.Single -> {
                                    if (entry.message.kind == "disappearingTimer") {
                                        SystemPill(
                                            if ((entry.message.disappearingSeconds ?: 0) == 0) {
                                                "Disappearing messages turned off"
                                            } else {
                                                "Disappearing messages timer set to ${formatTimer(entry.message.disappearingSeconds ?: 0)}"
                                            },
                                        )
                                    } else {
                                        ExpressiveMessageRow(
                                            msg = entry.message,
                                            state = state,
                                            repository = repository,
                                            videoFrame = if (state.videoPlayer?.messageId == entry.message.id) videoFrame else null,
                                            senderAvatar = senderAvatars[entry.message.sender],
                                            groupedTop = samePrev,
                                            groupedBottom = sameNext,
                                            isSelecting = open.selection.isNotEmpty(),
                                            isSelected = open.selection.contains(entry.message.id),
                                            onMoreReactions = { openMoreReactions(entry.message) },
                                            onOpenContact = { contactCardTarget = it },
                                            onLinkClick = handleLinkClick,
                                        )
                                    }
                                }

                                is TranscriptEntry.Album -> {
                                    MediaAlbumBubble(
                                        items = entry.items,
                                        senderAvatar = senderAvatars[entry.firstMessage.sender],
                                        groupedTop = samePrev,
                                        groupedBottom = sameNext,
                                        repository = repository,
                                        onOpenTile = { startIdx ->
                                            albumViewerItems = entry.items
                                            albumViewerIndex = startIdx
                                        },
                                    )
                                }
                            }
                        }
                    }

                    PlatformLazyVerticalScrollbar(
                        listState = listState,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight()
                            .padding(end = 4.dp, top = 6.dp, bottom = 6.dp),
                    )

                    androidx.compose.animation.AnimatedVisibility(
                        visible = showScrollToBottom,
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp),
                    ) {
                        SmallFloatingActionButton(
                            onClick = {
                                scope.launch {
                                    val last = (listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0)
                                    listState.animateScrollToItem(last, 100_000)
                                }
                            },
                            shape = CircleShape,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            elevation = FloatingActionButtonDefaults.elevation(
                                defaultElevation = 3.dp,
                                pressedElevation = 6.dp,
                            ),
                        ) {
                            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Scroll to bottom", modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
        }

        // In-chat search floating card island
        AnimatedVisibility(visible = open.chatSearchOpen) {
            ChatSearchSidePane(open = open, repository = repository)
        }
        }

        if (open.pending.isNotEmpty()) {
            AttachmentStagingOverlay(open = open, repository = repository)
        }

        albumViewerItems?.let { albumItems ->
            AlbumViewerOverlay(
                items = albumItems,
                index = albumViewerIndex.coerceIn(0, albumItems.lastIndex),
                onIndexChange = { albumViewerIndex = it },
                repository = repository,
                onDismiss = { albumViewerItems = null },
            )
        }

        reactPickerTarget?.let { target ->
            val dismissReactPicker = {
                reactPickerTarget = null
                repository.cmd("closePicker")
            }
            Dialog(onDismissRequest = dismissReactPicker) {
                val picker = state.picker?.takeIf { it.tab == "emoji" }
                if (picker != null) {
                    PickerPanel(
                        picker = picker,
                        repository = repository,
                        emojiOnly = true,
                        onPickEmoji = { em ->
                            repository.cmd("react") {
                                put("chat", target.chat)
                                put("message", target.id)
                                put("emoji", em)
                            }
                            dismissReactPicker()
                        },
                        onClose = dismissReactPicker,
                        modifier = Modifier.width(390.dp),
                    )
                } else {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.width(390.dp).height(180.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            LoadingIndicator(modifier = Modifier.size(30.dp))
                        }
                    }
                }
            }
        }

        contactCardTarget?.let { card ->
            ContactCardDialog(
                card = card,
                repository = repository,
                onDismiss = { contactCardTarget = null },
            )
        }

        phoneActionTarget?.let { rawNumber ->
            PhoneNumberActionDialog(
                rawNumber = rawNumber,
                repository = repository,
                onDismiss = { phoneActionTarget = null },
            )
        }

        if (isDraggingFiles) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f))
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 36.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            AppIcons.AttachFile,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp),
                        )
                        Text(
                            text = "Drop files to attach",
                            style = MaterialTheme.typography.titleLargeEmphasized,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Files will be added to your message for ${open.chat.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveMessageRow(
    msg: MessageDto,
    state: ZapSnapshot,
    repository: ZapRepository,
    videoFrame: ImageBitmap?,
    senderAvatar: String?,
    groupedTop: Boolean,
    groupedBottom: Boolean,
    isSelecting: Boolean,
    isSelected: Boolean,
    onMoreReactions: () -> Unit,
    onOpenContact: (ParsedContactCard) -> Unit,
    onLinkClick: (String) -> Unit,
) {
    val ext = LocalZapColors.current
    val density = LocalDensity.current
    var menuOpen by remember { mutableStateOf(false) }
    var contextMenuOpen by remember { mutableStateOf(false) }
    var contextMenuOffset by remember { mutableStateOf(DpOffset.Zero) }
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1400)
            copied = false
        }
    }

    // Pure tonal bubbles (zero borders, zero harsh shadows) matching AGent's RoundedCornerShape(24, 24, 24, 6).
    val bubbleColor = if (msg.fromMe) ext.bubbleOut else ext.bubbleIn
    val textColor = if (msg.fromMe) ext.onBubbleOut else ext.onBubbleIn
    val shape = if (msg.fromMe) {
        RoundedCornerShape(
            topStart = 24.dp,
            topEnd = if (groupedTop) 8.dp else 24.dp,
            bottomStart = 24.dp,
            bottomEnd = if (groupedBottom) 8.dp else 6.dp,
        )
    } else {
        RoundedCornerShape(
            topStart = if (groupedTop) 8.dp else 24.dp,
            topEnd = 24.dp,
            bottomStart = if (groupedBottom) 8.dp else 6.dp,
            bottomEnd = 24.dp,
        )
    }

    val copyableText = msg.text ?: msg.caption ?: msg.summary
    val rowInteraction = remember { MutableInteractionSource() }
    val rowHovered by rowInteraction.collectIsHoveredAsState()
    val triggerReply: () -> Unit = {
        if (!msg.isLocal && !isSelecting) {
            repository.cmd("reply") { put("message", msg.id) }
        }
    }
    val isBorderless = msg.kind == "sticker" || (msg.singleEmoji && msg.quoted == null)
    val isDarkCanvas = LocalZapColors.current.chatCanvas.luminance() < 0.5f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .hoverable(rowInteraction)
            .pointerInput(msg.id, isSelecting) {
                if (isSelecting) return@pointerInput
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                            val change = event.changes.firstOrNull() ?: continue
                            contextMenuOffset = with(density) {
                                DpOffset(change.position.x.toDp(), (change.position.y - size.height).toDp())
                            }
                            contextMenuOpen = true
                            change.consume()
                        }
                    }
                }
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = if (groupedTop) 2.dp else 10.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    else Color.Transparent,
                )
                .then(
                    if (isSelecting) {
                        Modifier.clickable { repository.cmd("toggleSelected") { put("message", msg.id) } }
                    } else {
                        Modifier.combinedClickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                            onDoubleClick = triggerReply,
                        )
                    },
                )
                .padding(horizontal = 4.dp, vertical = 1.dp),
            horizontalArrangement = if (msg.fromMe) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Bottom,
        ) {
        if (isSelecting) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { repository.cmd("toggleSelected") { put("message", msg.id) } },
                modifier = Modifier.padding(end = 6.dp),
            )
        }

        if (msg.fromMe && !isSelecting) {
            QuietBubbleActions(
                visible = rowHovered || menuOpen,
                menuOpen = menuOpen,
                onOpenMenu = { menuOpen = true },
                onDismissMenu = { menuOpen = false },
                msg = msg,
                repository = repository,
                onMoreReactions = onMoreReactions,
            )
        }

        if (!msg.fromMe && msg.showSenderName) {
            if (!groupedBottom) {
                ZapAvatar(
                    name = msg.senderName.ifBlank { msg.sender },
                    id = msg.sender,
                    avatarPath = senderAvatar,
                    size = 28.dp,
                )
                Spacer(Modifier.width(8.dp))
            } else {
                Spacer(Modifier.width(36.dp))
            }
        }

        val hasReactions = msg.reactions.isNotEmpty()
        Column(
            horizontalAlignment = if (msg.fromMe) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 600.dp),
        ) {
            if (msg.showSenderName && !groupedTop) {
                val senderTint = groupSenderColor(msg.sender, isDarkCanvas)
                Text(
                    text = msg.senderName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.1.sp,
                    ),
                    color = senderTint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 10.dp, bottom = 3.dp),
                )
            }
            Surface(
                shape = shape,
                color = if (isBorderless) Color.Transparent else bubbleColor,
                modifier = if (!msg.isLocal && !isSelecting) {
                    Modifier.doubleClickReplyDetector(key = msg.id, onDoubleClick = triggerReply)
                } else {
                    Modifier
                },
            ) {
                Column(
                    modifier = Modifier
                        .width(IntrinsicSize.Max)
                        .padding(
                            horizontal = if (isBorderless) 4.dp else 16.dp,
                            vertical = if (isBorderless) 4.dp else 11.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (msg.forwarded) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(AppIcons.Forward, null, tint = textColor.copy(alpha = 0.62f), modifier = Modifier.size(12.dp))
                            Text(
                                "Forwarded",
                                style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                                color = textColor.copy(alpha = 0.65f),
                            )
                        }
                    }
                    msg.quoted?.let { q ->
                        Surface(
                            onClick = {
                                repository.cmd("openMessage") {
                                    put("chat", msg.chat)
                                    put("message", q.id)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.62f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .fillMaxHeight()
                                        .heightIn(min = 26.dp)
                                        .clip(CircleShape)
                                        .background(ext.bubbleQuoteBar),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(q.senderName, style = MaterialTheme.typography.labelSmallEmphasized, color = ext.bubbleQuoteBar, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(q.summary, style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.8f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }

                    when (msg.kind) {
                        "revoked" -> Text(
                            text = if (msg.fromMe) "You deleted this message" else "This message was deleted",
                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                            color = textColor.copy(alpha = 0.6f),
                        )

                        "image", "sticker" -> {
                            val bmp = remember(msg.media?.path, msg.thumbnailB64) {
                                loadImageBitmapAnyFormat(msg.media?.path) ?: loadBitmapFromFile(msg.media?.path) ?: decodeBase64Bitmap(msg.id, msg.thumbnailB64)
                            }
                            val needsDownload = msg.media != null && msg.media.path == null
                            val isSticker = msg.kind == "sticker"
                            val onMediaClick = {
                                val path = msg.media?.path
                                if (path != null) {
                                    if (isSticker) repository.cmd("previewSticker") { put("path", path) }
                                    else repository.cmd("previewImage") { put("path", path); put("chat", msg.chat); put("message", msg.id) }
                                } else {
                                    repository.cmd("download") { put("chat", msg.chat); put("message", msg.id) }
                                }
                            }
                            if (bmp != null) {
                                Box(
                                    modifier = Modifier
                                        .widthIn(min = 120.dp, max = if (isSticker) 180.dp else 340.dp)
                                        .heightIn(min = 100.dp, max = if (isSticker) 180.dp else 280.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable(onClick = onMediaClick),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = msg.caption ?: msg.kind,
                                        contentScale = if (isSticker) ContentScale.Fit else ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    if (needsDownload) {
                                        Box(
                                            modifier = Modifier
                                                .matchParentSize()
                                                .background(Color.Black.copy(alpha = 0.28f)),
                                        )
                                        MediaDownloadOverlay(msg = msg, repository = repository)
                                    }
                                }
                            } else {
                                MediaDownloadChip(msg, repository, textColor)
                            }
                            if (!msg.caption.isNullOrBlank()) {
                                WhatsAppMarkupText(msg.spans, msg.caption, textColor, msg.fromMe, MaterialTheme.typography.bodyMedium, onLinkClick = onLinkClick)
                            }
                        }

                        "video", "gif", "videoNote" -> {
                            val thumbFallback = remember(msg.thumbnailB64) { decodeBase64Bitmap(msg.id, msg.thumbnailB64) }
                            val posterBmp by produceState<ImageBitmap?>(initialValue = null, msg.media?.path) {
                                value = if (videoFrame == null && thumbFallback == null && msg.media?.path != null) {
                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                        loadVideoPosterFrame(msg.media.path)
                                    }
                                } else null
                            }
                            val activeBmp = videoFrame ?: thumbFallback ?: posterBmp
                            val isPlaying = state.videoPlayer?.messageId == msg.id && state.videoPlayer.playing
                            Box(
                                modifier = Modifier
                                    .widthIn(min = 200.dp, max = 340.dp)
                                    .heightIn(min = 140.dp, max = 260.dp)
                                    .clip(if (msg.kind == "videoNote") CircleShape else RoundedCornerShape(16.dp))
                                    .background(Color.Black.copy(alpha = 0.72f))
                                    .clickable {
                                        val path = msg.media?.path
                                        if (path != null) repository.cmd("expandVideo") { put("message", msg.id); put("path", path) }
                                        else repository.cmd("download") { put("chat", msg.chat); put("message", msg.id) }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (activeBmp != null) {
                                    Image(activeBmp, msg.summary, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                }
                                Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.56f), modifier = Modifier.size(46.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (msg.media?.path == null && msg.media?.state == "downloading") {
                                            CircularProgressIndicator(
                                                color = Color.White,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        } else {
                                            Icon(
                                                when {
                                                    msg.media?.path == null -> AppIcons.Download
                                                    isPlaying -> AppIcons.Pause
                                                    else -> Icons.Rounded.PlayArrow
                                                },
                                                contentDescription = "Play video",
                                                tint = Color.White,
                                                modifier = Modifier.size(24.dp),
                                            )
                                        }
                                    }
                                }
                                msg.seconds?.let { sec ->
                                    Text(
                                        formatDuration(sec.toLong()),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(10.dp)
                                            .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 7.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            if (!msg.caption.isNullOrBlank()) {
                                WhatsAppMarkupText(msg.spans, msg.caption, textColor, msg.fromMe, MaterialTheme.typography.bodyMedium, onLinkClick = onLinkClick)
                            }
                        }

                        "voice", "audio" -> {
                            val vp = state.voicePlayer?.takeIf { it.messageId == msg.id }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.widthIn(min = 220.dp, max = 310.dp),
                            ) {
                                FilledIconButton(
                                    onClick = {
                                        val path = msg.media?.path
                                        if (path != null) repository.cmd("playVoice") { put("message", msg.id); put("path", path) }
                                        else repository.cmd("download") { put("chat", msg.chat); put("message", msg.id) }
                                    },
                                    shapes = IconButtonDefaults.shapes(),
                                    modifier = Modifier.size(40.dp),
                                ) {
                                    Icon(
                                        when {
                                            msg.media?.path == null -> AppIcons.Download
                                            vp?.playing == true -> AppIcons.Pause
                                            else -> Icons.Rounded.PlayArrow
                                        },
                                        contentDescription = "Play audio",
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    val bars = if (msg.waveform.isNotEmpty()) msg.waveform else List(24) { 25 + ((it * 37) % 60) }
                                    val shownBars = bars.take(28)
                                    val progress = if (vp != null && vp.totalSecs > 0f) (vp.positionSecs / vp.totalSecs).coerceIn(0f, 1f) else 0f
                                    Row(
                                        modifier = Modifier.fillMaxWidth().height(22.dp),
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        shownBars.forEachIndexed { i, amp ->
                                            val active = i.toFloat() / shownBars.size <= progress
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height((4f + (amp / 100f) * 16f).dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (active) MaterialTheme.colorScheme.primary
                                                        else textColor.copy(alpha = 0.25f),
                                                    ),
                                            )
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            formatDuration(vp?.positionSecs?.toLong() ?: msg.seconds?.toLong() ?: 0L),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = textColor.copy(alpha = 0.7f),
                                        )
                                        Spacer(Modifier.weight(1f))
                                        if (vp != null) {
                                            Text(
                                                "${vp.speed}x",
                                                style = MaterialTheme.typography.labelSmallEmphasized,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.clickable {
                                                    val next = when {
                                                        vp.speed < 1.25f -> 1.5f
                                                        vp.speed < 1.75f -> 2.0f
                                                        else -> 1.0f
                                                    }
                                                    repository.cmd("setVoiceSpeed") { put("speed", next) }
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        "document" -> {
                            Surface(
                                onClick = {
                                    val path = msg.media?.path
                                    if (path != null) repository.cmd("openFile") { put("path", path) }
                                    else repository.cmd("download") { put("chat", msg.chat); put("message", msg.id) }
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.75f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(AppIcons.Document, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(msg.fileName ?: "Document", style = MaterialTheme.typography.titleSmallEmphasized, color = textColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            buildString {
                                                msg.media?.let { append(formatBytes(it.size)) }
                                                msg.pages?.let { append(" · $it pages") }
                                                if (msg.media?.path == null) append(" · click to download")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = textColor.copy(alpha = 0.7f),
                                        )
                                    }
                                }
                            }
                            if (!msg.caption.isNullOrBlank()) {
                                WhatsAppMarkupText(msg.spans, msg.caption, textColor, msg.fromMe, MaterialTheme.typography.bodyMedium, onLinkClick = onLinkClick)
                            }
                        }

                        "location", "liveLocation" -> {
                            val loc = msg.location
                            if (loc != null) {
                                Surface(
                                    onClick = {
                                        openExternalUrl("https://www.openstreetmap.org/?mlat=${loc.latitude}&mlon=${loc.longitude}#map=16/${loc.latitude}/${loc.longitude}")
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.75f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(AppIcons.LocationOn, null, tint = AccentRose, modifier = Modifier.size(24.dp))
                                        Column {
                                            Text(loc.name ?: if (loc.live) "Live location" else "Location", style = MaterialTheme.typography.titleSmallEmphasized, color = textColor)
                                            Text(loc.address ?: "${"%.5f".format(loc.latitude)}, ${"%.5f".format(loc.longitude)}", style = MaterialTheme.typography.labelSmall, color = textColor.copy(alpha = 0.72f))
                                        }
                                    }
                                }
                            }
                        }

                        "poll" -> {
                            val poll = msg.poll
                            if (poll != null) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.widthIn(min = 264.dp)) {
                                    Text(poll.question, style = MaterialTheme.typography.titleSmallEmphasized, color = textColor)
                                    val maxVotes = (poll.counts.maxOrNull() ?: 1).coerceAtLeast(1)
                                    poll.options.forEachIndexed { idx, option ->
                                        val count = poll.counts.getOrElse(idx) { 0 }
                                        val checked = poll.selected.contains(idx)
                                        Surface(
                                            onClick = {
                                                if (poll.canVote) {
                                                    val next = if (poll.selectable <= 1) {
                                                        if (checked) emptyList() else listOf(idx)
                                                    } else {
                                                        if (checked) poll.selected - idx else poll.selected + idx
                                                    }
                                                    repository.cmd("votePoll") {
                                                        put("chat", msg.chat)
                                                        put("message", msg.id)
                                                        putJsonArray("choices") { next.forEach { add(it) } }
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (checked) {
                                                MaterialTheme.colorScheme.primaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.72f)
                                            },
                                            border = if (checked) {
                                                BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                            } else {
                                                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                ) {
                                                    if (checked) {
                                                        Icon(
                                                            AppIcons.CheckCircle,
                                                            contentDescription = "Selected",
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(18.dp),
                                                        )
                                                    } else {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(18.dp)
                                                                .clip(CircleShape)
                                                                .background(textColor.copy(alpha = 0.12f)),
                                                        )
                                                    }
                                                    Text(
                                                        text = option,
                                                        style = MaterialTheme.typography.bodySmall.copy(
                                                            fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium,
                                                        ),
                                                        color = if (checked) MaterialTheme.colorScheme.onPrimaryContainer else textColor,
                                                        modifier = Modifier.weight(1f),
                                                    )
                                                    Text(
                                                        text = "$count",
                                                        style = MaterialTheme.typography.labelMediumEmphasized,
                                                        color = if (checked) MaterialTheme.colorScheme.onPrimaryContainer else textColor.copy(alpha = 0.78f),
                                                    )
                                                }
                                                LinearProgressIndicator(
                                                    progress = { count.toFloat() / maxVotes.toFloat() },
                                                    color = if (checked) MaterialTheme.colorScheme.primary else textColor.copy(alpha = 0.48f),
                                                    trackColor = textColor.copy(alpha = 0.12f),
                                                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                                                )
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = if (poll.voters == 1) "1 vote" else "${poll.voters} votes",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = textColor.copy(alpha = 0.72f),
                                        )
                                        FilledTonalButton(
                                            onClick = {
                                                repository.cmd("showDialog") { put("kind", "pollResults"); put("chat", msg.chat); put("message", msg.id) }
                                            },
                                            shapes = ButtonDefaults.shapes(),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                            modifier = Modifier.height(30.dp),
                                        ) {
                                            Text("View results", style = MaterialTheme.typography.labelSmallEmphasized)
                                        }
                                    }
                                }
                            }
                        }

                        "interactive" -> {
                            val card = msg.interactive
                            val body = card?.body?.takeIf { it.isNotBlank() } ?: msg.text.orEmpty()
                            WhatsAppMarkupText(msg.spans, body, textColor, msg.fromMe, MaterialTheme.typography.bodyMedium, onLinkClick = onLinkClick)
                            card?.buttons?.forEach { btn ->
                                FilledTonalButton(
                                    onClick = {
                                        when (btn.actionKind) {
                                            "reply" -> repository.cmd("replyInteractive") { put("chat", msg.chat); put("message", msg.id); put("button", btn.index) }
                                            "copy" -> btn.copyCode?.let { copyTextToClipboard(it) }
                                            "url" -> btn.url?.let { openExternalUrl(it) }
                                            "select" -> repository.cmd("showDialog") { put("kind", "interactiveList"); put("chat", msg.chat); put("message", msg.id); put("button", btn.index) }
                                        }
                                    },
                                    enabled = btn.actionKind != "unavailable",
                                    shapes = ButtonDefaults.shapes(),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(btn.label, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }

                        "contact" -> {
                            val parsed = remember(msg.contact?.displayName, msg.contact?.vcard) {
                                parseVCard(
                                    displayName = msg.contact?.displayName.orEmpty(),
                                    vcard = msg.contact?.vcard.orEmpty(),
                                )
                            }
                            Surface(
                                onClick = { onOpenContact(parsed) },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.72f),
                                modifier = Modifier.widthIn(min = 220.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    ZapAvatar(name = parsed.name, id = msg.id, size = 40.dp)
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                        Text(
                                            text = parsed.name,
                                            style = MaterialTheme.typography.titleSmallEmphasized,
                                            color = textColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = parsed.phones.firstOrNull()?.display ?: "View contact",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = textColor.copy(alpha = 0.72f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Icon(
                                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = "View contact",
                                        tint = textColor.copy(alpha = 0.6f),
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }

                        "call" -> {
                            val c = msg.callInfo
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(
                                    if (c?.status == "missed") AppIcons.CallMissed
                                    else if (msg.fromMe) AppIcons.CallOutgoing else AppIcons.CallIncoming,
                                    null,
                                    tint = if (c?.status == "missed") AccentRose else textColor,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    buildString {
                                        append(if (c?.video == true) "Video call" else "Voice call")
                                        if ((c?.duration ?: 0L) > 0) append(" · ${formatDuration(c!!.duration)}")
                                        else if (c != null) append(" · ${c.status}")
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = textColor,
                                )
                            }
                        }

                        "phoneOnly" -> Text(
                            "View on your phone (${msg.onceKind ?: "view once"})",
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = textColor.copy(alpha = 0.7f),
                        )

                        "unsupported" -> Text(
                            msg.unsupportedWhat ?: "Unsupported message",
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = textColor.copy(alpha = 0.7f),
                        )

                        else -> {
                            if (msg.singleEmoji) {
                                Box(
                                    modifier = if (msg.quoted != null) {
                                        Modifier.align(Alignment.CenterHorizontally).padding(vertical = 4.dp)
                                    } else {
                                        Modifier
                                    },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = (msg.text ?: msg.summary).trim(),
                                        fontSize = 48.sp,
                                        lineHeight = 56.sp,
                                    )
                                }
                            } else {
                                WhatsAppMarkupText(msg.spans, msg.text ?: msg.summary, textColor, msg.fromMe, MaterialTheme.typography.bodyMedium, onLinkClick = onLinkClick)
                            }
                            msg.linkPreview?.let { lp ->
                                Surface(
                                    onClick = { openExternalUrl(lp.url) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.75f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        lp.title?.let { Text(it, style = MaterialTheme.typography.labelLargeEmphasized, color = textColor, maxLines = 2, overflow = TextOverflow.Ellipsis) }
                                        lp.description?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.78f), maxLines = 2, overflow = TextOverflow.Ellipsis) }
                                        Text(lp.url, style = MaterialTheme.typography.labelSmall, color = ext.link, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.align(Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (hasReactions) {
                            // Reverse so the first reaction sits right beside the timestamp, filling right-to-left.
                            val grouped = remember(msg.reactions) {
                                msg.reactions.groupBy { it.emoji }.entries.toList().reversed()
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(end = 6.dp),
                            ) {
                                grouped.forEach { (emoji, list) ->
                                    val mine = list.any { it.fromMe }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .then(
                                                if (mine) {
                                                    Modifier.background(
                                                        MaterialTheme.colorScheme.primary.copy(alpha = if (isDarkCanvas) 0.22f else 0.14f),
                                                    )
                                                } else {
                                                    Modifier
                                                },
                                            )
                                            .clickable {
                                                repository.cmd("react") {
                                                    put("chat", msg.chat)
                                                    put("message", msg.id)
                                                    put("emoji", if (mine) "" else emoji)
                                                }
                                            }
                                            .padding(horizontal = if (mine || list.size > 1) 6.dp else 3.dp, vertical = 1.dp),
                                    ) {
                                        Text(emoji, fontSize = 16.sp, lineHeight = 18.sp)
                                        if (list.size > 1) {
                                            Text(
                                                "${list.size}",
                                                style = MaterialTheme.typography.labelSmallEmphasized,
                                                color = textColor.copy(alpha = 0.85f),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (msg.pinned) Icon(AppIcons.Pin, null, tint = textColor.copy(alpha = 0.56f), modifier = Modifier.size(11.dp))
                        if (msg.starred) Icon(Icons.Rounded.Star, null, tint = AccentAmber, modifier = Modifier.size(11.dp))
                        if (msg.edited) Text("edited", style = MaterialTheme.typography.labelSmall, color = textColor.copy(alpha = 0.56f))
                        Text(formatTimeOnly(msg.timestamp), style = MaterialTheme.typography.labelSmall, color = textColor.copy(alpha = 0.6f))
                        if (msg.fromMe) DeliveryTickIcon(status = msg.status, size = 13)
                    }
                }
            }
        }

        if (!msg.fromMe && !isSelecting) {
            QuietBubbleActions(
                visible = rowHovered || menuOpen,
                menuOpen = menuOpen,
                onOpenMenu = { menuOpen = true },
                onDismissMenu = { menuOpen = false },
                msg = msg,
                repository = repository,
                onMoreReactions = onMoreReactions,
            )
        }
        }
        MessageActionsMenu(
            expanded = contextMenuOpen,
            onDismiss = { contextMenuOpen = false },
            msg = msg,
            repository = repository,
            onMoreReactions = onMoreReactions,
            offset = contextMenuOffset,
        )
    }
}

private fun Modifier.doubleClickReplyDetector(
    key: Any,
    onDoubleClick: () -> Unit,
): Modifier = pointerInput(key) {
    var lastPressMs = 0L
    var lastPos = androidx.compose.ui.geometry.Offset.Zero
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            if (event.type == PointerEventType.Press && event.buttons.isPrimaryPressed) {
                val change = event.changes.firstOrNull() ?: continue
                val now = System.currentTimeMillis()
                val dx = change.position.x - lastPos.x
                val dy = change.position.y - lastPos.y
                val distSq = dx * dx + dy * dy
                if (now - lastPressMs in 40L..340L && distSq < 12f * 12f) {
                    lastPressMs = 0L
                    onDoubleClick()
                } else {
                    lastPressMs = now
                    lastPos = change.position
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QuietBubbleActions(
    visible: Boolean,
    menuOpen: Boolean,
    onOpenMenu: () -> Unit,
    onDismissMenu: () -> Unit,
    msg: MessageDto,
    repository: ZapRepository,
    onMoreReactions: () -> Unit,
) {
    Box(
        modifier = Modifier
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .alpha(if (visible) 1f else 0f),
    ) {
        IconButton(
            onClick = onOpenMenu,
            enabled = visible,
            shapes = IconButtonDefaults.shapes(),
            modifier = Modifier.size(32.dp),
        ) {
            Icon(
                AppIcons.ExpandMore,
                contentDescription = "Actions",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                modifier = Modifier.size(18.dp),
            )
        }
        MessageActionsMenu(menuOpen, onDismissMenu, msg, repository, onMoreReactions)
    }
}

@Composable
private fun MediaDownloadOverlay(msg: MessageDto, repository: ZapRepository) {
    val m = msg.media ?: return
    Surface(
        onClick = { repository.cmd("download") { put("chat", msg.chat); put("message", msg.id) } },
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.62f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (m.state == "downloading") {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = m.progress?.let { "$it%" } ?: "Downloading…",
                    style = MaterialTheme.typography.labelMediumEmphasized,
                    color = Color.White,
                )
            } else {
                Icon(AppIcons.Download, contentDescription = "Download", tint = Color.White, modifier = Modifier.size(18.dp))
                Text(
                    text = if (m.state == "failed") "Retry" else formatBytes(m.size),
                    style = MaterialTheme.typography.labelMediumEmphasized,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun MediaDownloadChip(msg: MessageDto, repository: ZapRepository, textColor: Color) {
    val m = msg.media ?: return
    Surface(
        onClick = { repository.cmd("download") { put("chat", msg.chat); put("message", msg.id) } },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.65f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (m.state == "downloading") {
                CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                Text(m.progress?.let { "Downloading $it%" } ?: "Downloading…", style = MaterialTheme.typography.labelSmall, color = textColor)
            } else {
                Icon(AppIcons.Download, null, tint = textColor, modifier = Modifier.size(16.dp))
                Text(
                    if (m.state == "failed") "${m.error ?: "Download failed"} (retry)" else "Download (${formatBytes(m.size)})",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (m.state == "failed") AccentRose else textColor,
                )
            }
        }
    }
}

@Composable
private fun MessageActionsMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    msg: MessageDto,
    repository: ZapRepository,
    onMoreReactions: () -> Unit,
    offset: DpOffset = DpOffset.Zero,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        offset = offset,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        if (!msg.isLocal) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                QUICK_REACTIONS.forEach { emoji ->
                    Text(
                        emoji,
                        fontSize = 18.sp,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                onDismiss()
                                repository.cmd("react") { put("chat", msg.chat); put("message", msg.id); put("emoji", emoji) }
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                    )
                }
                ZapTooltip("More reactions") {
                    Surface(
                        onClick = {
                            onDismiss()
                            onMoreReactions()
                        },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier.size(30.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.Add,
                                contentDescription = "More reactions",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                    }
                }
            }
            DropdownMenuItem(
                text = { Text("Reply") },
                leadingIcon = { Icon(AppIcons.Reply, null, modifier = Modifier.size(17.dp)) },
                onClick = { onDismiss(); repository.cmd("reply") { put("message", msg.id) } },
            )
            if (msg.canPrivateReply) {
                DropdownMenuItem(
                    text = { Text("Reply privately") },
                    leadingIcon = { Icon(AppIcons.Chat, null, modifier = Modifier.size(17.dp)) },
                    onClick = { onDismiss(); repository.cmd("replyPrivately") { put("chat", msg.chat); put("message", msg.id) } },
                )
            }
            DropdownMenuItem(
                text = { Text(if (msg.starred) "Unstar" else "Star") },
                leadingIcon = { Icon(if (msg.starred) Icons.Rounded.Star else AppIcons.StarOutline, null, modifier = Modifier.size(17.dp)) },
                onClick = { onDismiss(); repository.cmd("setStar") { put("chat", msg.chat); put("message", msg.id); put("starred", !msg.starred) } },
            )
            DropdownMenuItem(
                text = { Text(if (msg.pinned) "Unpin" else "Pin") },
                leadingIcon = { Icon(AppIcons.Pin, null, modifier = Modifier.size(17.dp)) },
                onClick = { onDismiss(); repository.cmd("setMessagePinned") { put("chat", msg.chat); put("message", msg.id); put("pinned", !msg.pinned) } },
            )
            DropdownMenuItem(
                text = { Text("Forward") },
                leadingIcon = { Icon(AppIcons.Forward, null, modifier = Modifier.size(17.dp)) },
                onClick = {
                    onDismiss()
                    repository.cmd("openForward") {
                        put("chat", msg.chat)
                        putJsonArray("messages") { add(msg.id) }
                    }
                },
            )
        }
        val copyable = msg.text ?: msg.caption ?: msg.summary
        if (copyable.isNotBlank()) {
            DropdownMenuItem(
                text = { Text("Copy") },
                leadingIcon = { Icon(AppIcons.ContentCopy, null, modifier = Modifier.size(17.dp)) },
                onClick = { onDismiss(); copyTextToClipboard(copyable) },
            )
        }
        if (msg.canEdit) {
            DropdownMenuItem(
                text = { Text("Edit") },
                leadingIcon = { Icon(Icons.Rounded.Edit, null, modifier = Modifier.size(17.dp)) },
                onClick = { onDismiss(); repository.cmd("edit") { put("message", msg.id) } },
            )
        }
        if (msg.fromMe && !msg.isLocal) {
            DropdownMenuItem(
                text = { Text("Message info") },
                leadingIcon = { Icon(Icons.Rounded.Info, null, modifier = Modifier.size(17.dp)) },
                onClick = { onDismiss(); repository.cmd("showDialog") { put("kind", "messageInfo"); put("chat", msg.chat); put("message", msg.id) } },
            )
        }
        DropdownMenuItem(
            text = { Text("Select") },
            leadingIcon = { Icon(AppIcons.CheckCircle, null, modifier = Modifier.size(17.dp)) },
            onClick = { onDismiss(); repository.cmd("selectMessage") { put("message", msg.id) } },
        )
        if (!msg.isLocal) {
            DropdownMenuItem(
                text = { Text("Delete for me", color = AccentRose) },
                leadingIcon = { Icon(AppIcons.DeleteOutline, null, tint = AccentRose, modifier = Modifier.size(17.dp)) },
                onClick = {
                    onDismiss()
                    repository.cmd("showDialog") { put("kind", "confirmDeleteMessage"); put("chat", msg.chat); put("message", msg.id); put("forEveryone", false) }
                },
            )
            if (msg.canDeleteForEveryone) {
                DropdownMenuItem(
                    text = { Text("Delete for everyone", color = AccentRose) },
                    leadingIcon = { Icon(Icons.Rounded.Delete, null, tint = AccentRose, modifier = Modifier.size(17.dp)) },
                    onClick = {
                        onDismiss()
                        repository.cmd("showDialog") { put("kind", "confirmDeleteMessage"); put("chat", msg.chat); put("message", msg.id); put("forEveryone", true) }
                    },
                )
            }
        }
    }
}

/**
 * Floating rounded composer pill mirroring AGent's iconic ComposerBar:
 * `surfaceContainer` `RoundedCornerShape(26.dp)` card floating cleanly over `background`,
 * unified `+` tonal menu button, `surfaceContainerLowest` `RoundedCornerShape(20.dp)` field,
 * and `52.dp` morphing Send/Mic `FilledIconButton`.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun FloatingComposerBar(
    state: ZapSnapshot,
    open: OpenChatDto,
    composerText: String,
    onComposerChange: (String) -> Unit,
    onSend: () -> Unit,
    showEmojiOverlay: Boolean,
    topEmojis: List<id.andreasmlbngaol.zap_a.data.EmojiSuggestionDto>,
    emojiSelectedIdx: Int,
    onEmojiSelectedIdxChange: (Int) -> Unit,
    onDismissEmojiOverlay: () -> Unit,
    showMentionOverlay: Boolean,
    mentionSuggestions: List<id.andreasmlbngaol.zap_a.data.ContactDto>,
    mentionSelectedIdx: Int,
    onMentionSelectedIdxChange: (Int) -> Unit,
    onDismissMentionOverlay: () -> Unit,
    onPickMention: (id.andreasmlbngaol.zap_a.data.ContactDto) -> Unit,
    repository: ZapRepository,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    hideComposerPicker: Boolean = false,
) {
    var attachMenuOpen by remember { mutableStateOf(false) }
    var lastReply by remember(open.chat.id) { mutableStateOf(open.replyTo) }
    LaunchedEffect(open.replyTo) {
        if (open.replyTo != null) lastReply = open.replyTo
    }
    val hasBanner = open.replyTo != null || open.editingId != null
    val isEditing = open.editingId != null

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 12.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AnimatedVisibility(
                    visible = hasBanner,
                    enter = expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeIn(),
                    exit = shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut(),
                ) {
                    val shownReply = open.replyTo ?: lastReply
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.78f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 10.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(30.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                            )
                            Icon(
                                if (isEditing) Icons.Rounded.Edit else AppIcons.Reply,
                                null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(16.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    if (isEditing) "Editing message" else shownReply?.senderName.orEmpty(),
                                    style = MaterialTheme.typography.labelSmallEmphasized,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    maxLines = 1,
                                )
                                shownReply?.let {
                                    Text(
                                        it.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.82f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    if (isEditing) repository.cmd("cancelEdit")
                                    else repository.cmd("cancelReply")
                                },
                                shapes = IconButtonDefaults.shapes(),
                                modifier = Modifier.size(30.dp),
                            ) {
                                Icon(Icons.Rounded.Close, "Cancel", tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                open.composerPreview?.let { lp ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                lp.title?.let { Text(it, style = MaterialTheme.typography.labelMediumEmphasized, maxLines = 1) }
                                Text(lp.url, style = MaterialTheme.typography.labelSmall, color = LocalZapColors.current.link, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(
                                onClick = { repository.cmd("dismissLinkPreview") },
                                shapes = IconButtonDefaults.shapes(),
                                modifier = Modifier.size(30.dp),
                            ) {
                                Icon(Icons.Rounded.Close, null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                open.uploads.forEach { up ->
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LinearProgressIndicator(progress = { up.percent / 100f }, modifier = Modifier.weight(1f).height(4.dp).clip(CircleShape))
                        Text("${up.name.ifBlank { "Upload" }} ${up.percent}%", style = MaterialTheme.typography.labelSmall)
                        IconButton(
                            onClick = { repository.cmd("cancelUpload") { put("id", up.id) } },
                            shapes = IconButtonDefaults.shapes(),
                            modifier = Modifier.size(30.dp),
                        ) {
                            Icon(Icons.Rounded.Close, null, modifier = Modifier.size(15.dp))
                        }
                    }
                }

                if (!hideComposerPicker) {
                    state.picker?.let { picker ->
                        PickerPanel(picker = picker, repository = repository)
                    }
                }

                val rec = state.recording
                if (rec != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        FilledTonalIconButton(onClick = { repository.cmd("cancelRecording") }, shapes = IconButtonDefaults.shapes(), modifier = Modifier.size(44.dp)) {
                            Icon(Icons.Rounded.Delete, "Cancel recording", tint = AccentRose)
                        }
                        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(AccentRose))
                        Text(formatDuration(rec.elapsedSecs.toLong()), style = MaterialTheme.typography.titleSmallEmphasized)
                        Row(
                            modifier = Modifier.weight(1f).height(24.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            rec.levels.takeLast(32).forEach { lvl ->
                                Box(
                                    modifier = Modifier.weight(1f).height((4f + lvl.coerceIn(0f, 1f) * 18f).dp).clip(CircleShape).background(AccentRose),
                                )
                            }
                        }
                        FilledIconButton(onClick = { repository.cmd("sendRecording") }, shapes = IconButtonDefaults.shapes(), modifier = Modifier.size(52.dp)) {
                            Icon(Icons.AutoMirrored.Rounded.Send, "Send voice note")
                        }
                    }
                } else if (!open.canSend) {
                    Text(
                        text = if (open.blocked) "You blocked this contact." else "You cannot send messages in this chat.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp),
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box {
                            ZapTooltip("Attachments & actions") {
                                FilledTonalIconButton(
                                    onClick = { attachMenuOpen = !attachMenuOpen },
                                    shapes = IconButtonDefaults.shapes(),
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Attachments and actions")
                                }
                            }
                            DropdownMenu(
                                expanded = attachMenuOpen,
                                onDismissRequest = { attachMenuOpen = false },
                                shape = MaterialTheme.shapes.extraLarge,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.width(240.dp),
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Photos & files") },
                                    leadingIcon = { Icon(AppIcons.Image, null, modifier = Modifier.size(18.dp)) },
                                    onClick = {
                                        attachMenuOpen = false
                                        val picked = pickFilesDialog("Select files to send")
                                        if (picked.isNotEmpty()) repository.sendFiles(picked)
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Emoji, GIFs & stickers") },
                                    leadingIcon = { Icon(AppIcons.Emoji, null, modifier = Modifier.size(18.dp)) },
                                    onClick = {
                                        attachMenuOpen = false
                                        repository.cmd("togglePicker") { put("tab", "emoji") }
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Create poll") },
                                    leadingIcon = { Icon(AppIcons.Poll, null, modifier = Modifier.size(18.dp)) },
                                    onClick = {
                                        attachMenuOpen = false
                                        repository.cmd("showDialog") { put("kind", "createPoll"); put("chat", open.chat.id) }
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Send location") },
                                    leadingIcon = { Icon(AppIcons.LocationOn, null, modifier = Modifier.size(18.dp)) },
                                    onClick = {
                                        attachMenuOpen = false
                                        repository.cmd("showDialog") { put("kind", "sendLocation"); put("chat", open.chat.id) }
                                    },
                                )
                            }
                        }

                        val composerFocus = remember { FocusRequester() }
                        LaunchedEffect(open.chat.id, open.replyTo?.id, open.editingId, open.pending.isEmpty(), state.dialog == null, state.picker == null) {
                            if (open.pending.isEmpty() && state.dialog == null && state.picker == null && !open.chatSearchOpen && state.infoPanel == null) {
                                try {
                                    composerFocus.requestFocus()
                                } catch (_: IllegalStateException) {
                                }
                            }
                        }

                        OutlinedTextField(
                            value = composerText,
                            onValueChange = onComposerChange,
                            placeholder = { Text("Message ${open.chat.name}…") },
                            maxLines = 5,
                            shape = RoundedCornerShape(20.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(composerFocus)
                                .onPreviewKeyEvent { event ->
                                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                                    if (showMentionOverlay) {
                                        when (event.key) {
                                            Key.DirectionDown -> {
                                                onMentionSelectedIdxChange((mentionSelectedIdx + 1) % mentionSuggestions.size)
                                                return@onPreviewKeyEvent true
                                            }
                                            Key.DirectionUp -> {
                                                onMentionSelectedIdxChange(
                                                    if (mentionSelectedIdx <= 0) mentionSuggestions.lastIndex else mentionSelectedIdx - 1,
                                                )
                                                return@onPreviewKeyEvent true
                                            }
                                            Key.Tab, Key.Enter, Key.NumPadEnter -> {
                                                val chosen = mentionSuggestions.getOrElse(mentionSelectedIdx.coerceAtLeast(0)) { mentionSuggestions.first() }
                                                onPickMention(chosen)
                                                return@onPreviewKeyEvent true
                                            }
                                            Key.Escape -> {
                                                onDismissMentionOverlay()
                                                return@onPreviewKeyEvent true
                                            }
                                            else -> Unit
                                        }
                                    }
                                    if (showEmojiOverlay) {
                                        when (event.key) {
                                            Key.DirectionRight -> {
                                                onEmojiSelectedIdxChange(
                                                    if (emojiSelectedIdx < 0) 0 else (emojiSelectedIdx + 1) % topEmojis.size,
                                                )
                                                return@onPreviewKeyEvent true
                                            }
                                            Key.DirectionLeft -> {
                                                onEmojiSelectedIdxChange(
                                                    if (emojiSelectedIdx <= 0) topEmojis.lastIndex else emojiSelectedIdx - 1,
                                                )
                                                return@onPreviewKeyEvent true
                                            }
                                            Key.Tab -> {
                                                val chosen = topEmojis.getOrElse(emojiSelectedIdx.coerceAtLeast(0)) { topEmojis.first() }
                                                onEmojiSelectedIdxChange(-1)
                                                onComposerChange(replaceTrailingEmojiShortcode(composerText, chosen.emoji))
                                                return@onPreviewKeyEvent true
                                            }
                                            Key.Enter, Key.NumPadEnter -> {
                                                if (emojiSelectedIdx >= 0) {
                                                    val chosen = topEmojis[emojiSelectedIdx]
                                                    onEmojiSelectedIdxChange(-1)
                                                    onComposerChange(replaceTrailingEmojiShortcode(composerText, chosen.emoji))
                                                    return@onPreviewKeyEvent true
                                                }
                                            }
                                            Key.Escape -> {
                                                if (emojiSelectedIdx >= 0) {
                                                    onEmojiSelectedIdxChange(-1)
                                                } else {
                                                    onDismissEmojiOverlay()
                                                }
                                                return@onPreviewKeyEvent true
                                            }
                                            else -> Unit
                                        }
                                    }
                                    if (event.key == Key.Enter || event.key == Key.NumPadEnter) {
                                        val sendWithCtrl = event.isCtrlPressed || event.isMetaPressed
                                        val plainEnter = !event.isShiftPressed && !sendWithCtrl && state.settings.enterSends
                                        if (sendWithCtrl || plainEnter) {
                                            onSend()
                                            true
                                        } else {
                                            false
                                        }
                                    } else {
                                        false
                                    }
                                },
                        )

                        if (composerText.isBlank() && open.pending.isEmpty() && open.editingId == null) {
                            ZapTooltip("Record voice note") {
                                FilledTonalIconButton(
                                    onClick = { repository.cmd("startRecording") },
                                    shapes = IconButtonDefaults.shapes(),
                                    modifier = Modifier.size(52.dp),
                                ) {
                                    Icon(AppIcons.Mic, contentDescription = "Record voice note")
                                }
                            }
                        } else {
                            ZapTooltip("Send") {
                                FilledIconButton(
                                    onClick = onSend,
                                    shapes = IconButtonDefaults.shapes(),
                                    modifier = Modifier.size(52.dp),
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating @mention autocomplete popup sitting right above the text field
        androidx.compose.animation.AnimatedVisibility(
            visible = showMentionOverlay,
            enter = fadeIn() + scaleIn(initialScale = 0.94f),
            exit = fadeOut() + scaleOut(targetScale = 0.94f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, bottom = 84.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                shadowElevation = 8.dp,
                modifier = Modifier.widthIn(min = 240.dp, max = 340.dp),
            ) {
                Column(
                    modifier = Modifier.padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    mentionSuggestions.forEachIndexed { idx, member ->
                        val selected = idx == mentionSelectedIdx
                        val isAll = member.id == "mention-all"
                        Surface(
                            onClick = { onPickMention(member) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                if (isAll) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        modifier = Modifier.size(28.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(AppIcons.Groups, null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                } else {
                                    ZapAvatar(name = member.name, id = member.id, avatarPath = member.avatar, size = 28.dp)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isAll) "@all" else member.name,
                                        style = MaterialTheme.typography.labelLargeEmphasized,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    val sub = if (isAll) "Mention everyone" else member.phone?.let { "+$it" }
                                    if (!sub.isNullOrBlank()) {
                                        Text(
                                            text = sub,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating :emoji autocomplete popup sitting right above the text field
        // (overlaps the reply banner when open, never shifting layout).
        androidx.compose.animation.AnimatedVisibility(
            visible = showEmojiOverlay,
            enter = fadeIn() + scaleIn(initialScale = 0.94f),
            exit = fadeOut() + scaleOut(targetScale = 0.94f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, bottom = 84.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                shadowElevation = 8.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    topEmojis.forEachIndexed { idx, sug ->
                        val selected = idx == emojiSelectedIdx
                        Surface(
                            onClick = {
                                onEmojiSelectedIdxChange(-1)
                                onComposerChange(replaceTrailingEmojiShortcode(composerText, sug.emoji))
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                Color.Transparent
                            },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(sug.emoji, fontSize = 28.sp)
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
private fun ChatSearchSidePane(open: OpenChatDto, repository: ZapRepository) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.width(308.dp).fillMaxHeight(),
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            NavSectionCard(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("Search messages", style = MaterialTheme.typography.titleSmallEmphasized, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    IconButton(onClick = { repository.cmd("closeChatSearch") }, shapes = IconButtonDefaults.shapes(), modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Close, "Close", modifier = Modifier.size(18.dp))
                    }
                }
                var queryDraft by remember(open.chat.id, open.chatSearchOpen) { mutableStateOf(open.chatSearchQuery) }
                OutlinedTextField(
                    value = queryDraft,
                    onValueChange = { next ->
                        queryDraft = next
                        repository.cmd("chatSearch") { put("query", next) }
                    },
                    placeholder = { Text("Keyword…") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    itemsIndexed(open.chatSearchHits, key = { _, m -> m.id }) { _, hit ->
                        Surface(
                            onClick = { repository.cmd("openMessage") { put("chat", hit.chat); put("message", hit.id) } },
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(formatTimestamp(hit.timestamp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(hit.summary, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DateSeparatorChip(epochSeconds: Long) {
    val label = remember(epochSeconds) {
        val date = Instant.ofEpochSecond(epochSeconds).atZone(ZoneId.systemDefault()).toLocalDate()
        val today = Instant.now().atZone(ZoneId.systemDefault()).toLocalDate()
        when (date) {
            today -> "Today"
            today.minusDays(1) -> "Yesterday"
            else -> date.format(DateTimeFormatter.ofPattern("d MMM yyyy"))
        }
    }
    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Text(label, style = MaterialTheme.typography.labelSmallEmphasized, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
        }
    }
}

@Composable
private fun SystemPill(text: String) {
    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainer) {
            Text(text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
        }
    }
}

private fun formatTimer(seconds: Int): String = when {
    seconds >= 86400 -> "${seconds / 86400}d"
    seconds >= 3600 -> "${seconds / 3600}h"
    else -> "${seconds / 60}m"
}

private val groupSenderLightPalette = listOf(
    Color(0xFF1A6B52),
    Color(0xFF1D5C8A),
    Color(0xFF9C4B2C),
    Color(0xFF6B3E82),
    Color(0xFF8C5E14),
    Color(0xFF286C75),
    Color(0xFF993955),
    Color(0xFF476A34),
)

private val groupSenderDarkPalette = listOf(
    Color(0xFF7CD4B2),
    Color(0xFF79BEEB),
    Color(0xFFEDA07E),
    Color(0xFFC9A2E8),
    Color(0xFFE6C173),
    Color(0xFF7ED0DA),
    Color(0xFFED96AE),
    Color(0xFFA7D48C),
)

private fun groupSenderColor(sender: String, darkTheme: Boolean): Color {
    val palette = if (darkTheme) groupSenderDarkPalette else groupSenderLightPalette
    val idx = (sender.hashCode() and Int.MAX_VALUE) % palette.size
    return palette[idx]
}

private fun replaceTrailingEmojiShortcode(text: String, emoji: String): String {
    val idx = text.lastIndexOf(':')
    if (idx < 0) return "$text$emoji "
    return text.substring(0, idx) + emoji + " "
}

private fun trailingMentionQuery(text: String): String? {
    for (idx in text.lastIndex downTo 0) {
        val ch = text[idx]
        if (ch.isWhitespace()) return null
        if (ch == '@') {
            val atBoundary = idx == 0 || text[idx - 1].isWhitespace()
            return if (atBoundary) text.substring(idx + 1) else null
        }
    }
    return null
}

private fun replaceTrailingMentionToken(text: String, name: String): String {
    for (idx in text.lastIndex downTo 0) {
        val ch = text[idx]
        if (ch.isWhitespace()) break
        if (ch == '@') {
            val atBoundary = idx == 0 || text[idx - 1].isWhitespace()
            if (atBoundary) {
                return text.substring(0, idx) + "@$name "
            }
        }
    }
    return "$text@$name "
}

private sealed interface TranscriptEntry {
    val key: String
    val firstMessage: MessageDto
    val lastMessage: MessageDto

    data class Single(val message: MessageDto) : TranscriptEntry {
        override val key: String = message.id
        override val firstMessage: MessageDto = message
        override val lastMessage: MessageDto = message
    }

    data class Album(val items: List<MessageDto>) : TranscriptEntry {
        override val key: String = "album:${items.first().id}"
        override val firstMessage: MessageDto = items.first()
        override val lastMessage: MessageDto = items.last()
    }
}

private fun isAlbumMediaKind(m: MessageDto): Boolean =
    (m.kind == "image" || m.kind == "video" || m.kind == "gif") && m.quoted == null

private fun buildTranscriptEntries(messages: List<MessageDto>): List<TranscriptEntry> {
    val result = ArrayList<TranscriptEntry>(messages.size)
    var i = 0
    while (i < messages.size) {
        val m = messages[i]
        if (!isAlbumMediaKind(m)) {
            result.add(TranscriptEntry.Single(m))
            i++
            continue
        }
        val group = mutableListOf(m)
        var j = i + 1
        while (j < messages.size) {
            val next = messages[j]
            val prev = group.last()
            if (isAlbumMediaKind(next) &&
                next.fromMe == prev.fromMe &&
                next.sender == prev.sender &&
                dayKey(next.timestamp) == dayKey(prev.timestamp) &&
                kotlin.math.abs(next.timestamp - prev.timestamp) <= 120L
            ) {
                group.add(next)
                j++
            } else {
                break
            }
        }
        if (group.size >= 2) {
            result.add(TranscriptEntry.Album(group))
        } else {
            result.add(TranscriptEntry.Single(m))
        }
        i = j
    }
    return result
}

@Composable
private fun MediaAlbumBubble(
    items: List<MessageDto>,
    senderAvatar: String?,
    groupedTop: Boolean,
    groupedBottom: Boolean,
    repository: ZapRepository,
    onOpenTile: (Int) -> Unit,
) {
    val ext = LocalZapColors.current
    val first = items.first()
    val last = items.last()
    val bubbleColor = if (first.fromMe) ext.bubbleOut else ext.bubbleIn
    val textColor = if (first.fromMe) ext.onBubbleOut else ext.onBubbleIn
    val isDarkCanvas = ext.chatCanvas.luminance() < 0.5f
    val shape = if (first.fromMe) {
        RoundedCornerShape(
            topStart = 22.dp,
            topEnd = if (groupedTop) 8.dp else 22.dp,
            bottomStart = 22.dp,
            bottomEnd = if (groupedBottom) 8.dp else 6.dp,
        )
    } else {
        RoundedCornerShape(
            topStart = if (groupedTop) 8.dp else 22.dp,
            topEnd = 22.dp,
            bottomStart = if (groupedBottom) 8.dp else 6.dp,
            bottomEnd = 22.dp,
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = if (groupedTop) 2.dp else 10.dp),
        horizontalArrangement = if (first.fromMe) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom,
    ) {
        if (!first.fromMe && first.showSenderName) {
            if (!groupedBottom) {
                ZapAvatar(
                    name = first.senderName.ifBlank { first.sender },
                    id = first.sender,
                    avatarPath = senderAvatar,
                    size = 28.dp,
                )
                Spacer(Modifier.width(8.dp))
            } else {
                Spacer(Modifier.width(36.dp))
            }
        }
        Column(horizontalAlignment = if (first.fromMe) Alignment.End else Alignment.Start) {
            if (first.showSenderName && !groupedTop) {
                val senderTint = groupSenderColor(first.sender, isDarkCanvas)
                Text(
                    text = first.senderName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.1.sp,
                    ),
                    color = senderTint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 10.dp, bottom = 3.dp),
                )
            }
            Surface(shape = shape, color = bubbleColor) {
                Column(
                    modifier = Modifier.width(332.dp).padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {

                when (items.size) {
                    2 -> Row(modifier = Modifier.fillMaxWidth().height(186.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        AlbumTile(items[0], 0, 0, repository, onOpenTile, Modifier.weight(1f).fillMaxHeight())
                        AlbumTile(items[1], 1, 0, repository, onOpenTile, Modifier.weight(1f).fillMaxHeight())
                    }
                    3 -> Row(modifier = Modifier.fillMaxWidth().height(238.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        AlbumTile(items[0], 0, 0, repository, onOpenTile, Modifier.weight(1.25f).fillMaxHeight())
                        Column(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            AlbumTile(items[1], 1, 0, repository, onOpenTile, Modifier.weight(1f).fillMaxWidth())
                            AlbumTile(items[2], 2, 0, repository, onOpenTile, Modifier.weight(1f).fillMaxWidth())
                        }
                    }
                    else -> {
                        val hidden = (items.size - 4).coerceAtLeast(0)
                        Column(modifier = Modifier.fillMaxWidth().height(264.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                AlbumTile(items[0], 0, 0, repository, onOpenTile, Modifier.weight(1f).fillMaxHeight())
                                AlbumTile(items[1], 1, 0, repository, onOpenTile, Modifier.weight(1f).fillMaxHeight())
                            }
                            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                AlbumTile(items[2], 2, 0, repository, onOpenTile, Modifier.weight(1f).fillMaxHeight())
                                AlbumTile(items[3], 3, hidden, repository, onOpenTile, Modifier.weight(1f).fillMaxHeight())
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.align(Alignment.End).padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        "${items.size} items  ${formatTimeOnly(last.timestamp)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = textColor.copy(alpha = 0.65f),
                    )
                    if (first.fromMe) DeliveryTickIcon(status = last.status, size = 13)
                }
            }
            }
        }
    }
}

@Composable
private fun AlbumTile(
    msg: MessageDto,
    index: Int,
    hiddenCount: Int,
    repository: ZapRepository,
    onOpenTile: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isVid = msg.kind == "video" || msg.kind == "gif"
    val bmp by produceState<ImageBitmap?>(initialValue = null, msg.media?.path, msg.thumbnailB64, isVid) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            when {
                isVid -> decodeBase64Bitmap(msg.id, msg.thumbnailB64) ?: loadVideoPosterFrame(msg.media?.path)
                else -> loadImageBitmapAnyFormat(msg.media?.path) ?: decodeBase64Bitmap(msg.id, msg.thumbnailB64)
            }
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.2f))
            .clickable {
                if (msg.media?.path == null && msg.thumbnailB64 == null) {
                    repository.cmd("download") { put("chat", msg.chat); put("message", msg.id) }
                } else {
                    onOpenTile(index)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp!!,
                contentDescription = msg.caption ?: msg.kind,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                if (isVid) AppIcons.Videocam else AppIcons.Image,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(28.dp),
            )
        }

        if (isVid && hiddenCount == 0) {
            Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.56f), modifier = Modifier.size(38.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Video", tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }
        }

        if (hiddenCount > 0) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.56f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "+$hiddenCount",
                    style = MaterialTheme.typography.headlineMediumEmphasized,
                    color = Color.White,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AlbumViewerOverlay(
    items: List<MessageDto>,
    index: Int,
    onIndexChange: (Int) -> Unit,
    repository: ZapRepository,
    onDismiss: () -> Unit,
) {
    val msg = items[index]
    val isVid = msg.kind == "video" || msg.kind == "gif"
    val focusRequester = remember { FocusRequester() }
    var zoom by remember(index, msg.id) { mutableStateOf(1f) }
    var pan by remember(index, msg.id) { mutableStateOf(Offset.Zero) }
    val bmp by produceState<ImageBitmap?>(initialValue = null, msg.media?.path, msg.thumbnailB64, isVid) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            when {
                isVid -> loadVideoPosterFrame(msg.media?.path) ?: decodeBase64Bitmap(msg.id, msg.thumbnailB64)
                else -> loadImageBitmapAnyFormat(msg.media?.path) ?: decodeBase64Bitmap(msg.id, msg.thumbnailB64)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        LaunchedEffect(Unit) {
            try {
                focusRequester.requestFocus()
            } catch (_: IllegalStateException) {
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.9f))
                .focusRequester(focusRequester)
                .focusable()
                .onPreviewKeyEvent { ev ->
                    if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (ev.key) {
                        Key.DirectionLeft -> {
                            if (index > 0) onIndexChange(index - 1)
                            true
                        }
                        Key.DirectionRight -> {
                            if (index < items.lastIndex) onIndexChange(index + 1)
                            true
                        }
                        Key.Equals, Key.NumPadAdd -> {
                            if (!isVid) {
                                zoom = (zoom * 1.25f).coerceIn(1f, 5f)
                                true
                            } else false
                        }
                        Key.Minus, Key.NumPadSubtract -> {
                            if (!isVid) {
                                zoom = (zoom / 1.25f).coerceIn(1f, 5f)
                                if (zoom <= 1.01f) pan = Offset.Zero
                                true
                            } else false
                        }
                        Key.Zero, Key.NumPad0 -> {
                            if (!isVid) {
                                zoom = 1f
                                pan = Offset.Zero
                                true
                            } else false
                        }
                        Key.Escape -> {
                            onDismiss()
                            true
                        }
                        else -> false
                    }
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .padding(20.dp),
        ) {
            Row(
                modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${index + 1} / ${items.size}",
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = Color.White,
                )
                ZapTooltip("Close (Esc)", below = true) {
                    FilledTonalIconButton(onClick = onDismiss, shapes = IconButtonDefaults.shapes()) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.76f)
                    .fillMaxHeight(0.82f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (bmp != null) {
                    if (isVid) {
                        Image(
                            bmp!!,
                            contentDescription = msg.caption ?: msg.kind,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        ZoomableMediaImage(
                            bitmap = bmp!!,
                            contentDescription = msg.caption ?: msg.kind,
                            zoom = zoom,
                            pan = pan,
                            onZoomChange = { z, p -> zoom = z; pan = p },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
                if (isVid && msg.media?.path != null) {
                    FilledIconButton(
                        onClick = {
                            onDismiss()
                            repository.cmd("expandVideo") {
                                put("message", msg.id)
                                put("path", msg.media.path)
                            }
                        },
                        shapes = IconButtonDefaults.shapes(),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = Color.Black.copy(alpha = 0.65f),
                            contentColor = Color.White,
                        ),
                        modifier = Modifier.size(68.dp),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play video", modifier = Modifier.size(36.dp))
                    }
                }
            }

            if (index > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(96.dp)
                        .height(280.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onIndexChange(index - 1) },
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Previous",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }
            }
            if (index < items.lastIndex) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(96.dp)
                        .height(280.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onIndexChange(index + 1) },
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Next",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }
            }

            msg.caption?.takeIf { it.isNotBlank() }?.let { cap ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Black.copy(alpha = 0.6f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                ) {
                    Text(
                        cap,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

private fun dayKey(epochSeconds: Long): Long =
    if (epochSeconds <= 0) 0 else Instant.ofEpochSecond(epochSeconds).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()

private data class ContactPhoneEntry(
    val display: String,
    val digits: String,
    val label: String? = null,
)

private data class ParsedContactCard(
    val name: String,
    val org: String? = null,
    val phones: List<ContactPhoneEntry> = emptyList(),
    val emails: List<String> = emptyList(),
)

private fun unescapeVCardValue(value: String): String =
    value
        .replace("\\n", "\n")
        .replace("\\N", "\n")
        .replace("\\;", ";")
        .replace("\\,", ",")
        .replace("\\\\", "\\")
        .trim()

private fun parseVCard(displayName: String, vcard: String): ParsedContactCard {
    val unfolded = buildList<String> {
        for (rawLine in vcard.replace("\r\n", "\n").replace("\r", "\n").split('\n')) {
            if ((rawLine.startsWith(' ') || rawLine.startsWith('\t')) && isNotEmpty()) {
                val prev = removeAt(lastIndex)
                add(prev + rawLine.substring(1))
            } else {
                add(rawLine)
            }
        }
    }

    var fullName: String? = null
    var org: String? = null
    val phones = mutableListOf<ContactPhoneEntry>()
    val emails = mutableListOf<String>()
    val seenDigits = mutableSetOf<String>()

    for (line in unfolded) {
        val colonIdx = line.indexOf(':')
        if (colonIdx <= 0) continue
        val header = line.substring(0, colonIdx)
        val rawValue = line.substring(colonIdx + 1)
        val parts = header.split(';')
        val key = parts.firstOrNull()?.substringAfterLast('.')?.uppercase() ?: continue
        when (key) {
            "FN" -> {
                val fn = unescapeVCardValue(rawValue)
                if (fn.isNotBlank() && fullName == null) fullName = fn
            }
            "ORG" -> {
                val o = unescapeVCardValue(rawValue).trim(';').replace(';', ' ').trim()
                if (o.isNotBlank() && org == null) org = o
            }
            "TEL" -> {
                val shown = unescapeVCardValue(rawValue)
                val waid = parts.drop(1)
                    .firstOrNull { it.startsWith("waid=", ignoreCase = true) }
                    ?.substringAfter('=')
                    ?.filter(Char::isDigit)
                    ?.takeIf { it.isNotEmpty() }
                val digits = waid ?: shown.filter(Char::isDigit)
                if (digits.isNotEmpty() && seenDigits.add(digits)) {
                    val label = parts.drop(1)
                        .firstOrNull { it.startsWith("TYPE=", ignoreCase = true) }
                        ?.substringAfter('=')
                        ?.replace(',', ' ')
                        ?.lowercase()
                        ?.replaceFirstChar { it.uppercase() }
                    phones.add(
                        ContactPhoneEntry(
                            display = shown.ifBlank { "+$digits" },
                            digits = digits,
                            label = label?.takeIf { it.isNotBlank() },
                        ),
                    )
                }
            }
            "EMAIL" -> {
                val email = unescapeVCardValue(rawValue)
                if (email.isNotBlank() && email !in emails) emails.add(email)
            }
        }
    }

    return ParsedContactCard(
        name = displayName.ifBlank { fullName ?: "Contact" },
        org = org,
        phones = phones,
        emails = emails,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ContactCardDialog(
    card: ParsedContactCard,
    repository: ZapRepository,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ZapAvatar(name = card.name, id = card.phones.firstOrNull()?.digits ?: card.name, size = 48.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = card.name,
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    card.org?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                if (card.phones.isEmpty() && card.emails.isEmpty()) {
                    Text(
                        "No phone number or email found in this contact card.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                card.phones.forEach { phone ->
                    val jid = "${phone.digits}@s.whatsapp.net"
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(phone.display, style = MaterialTheme.typography.titleSmallEmphasized)
                                    phone.label?.let {
                                        Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                ZapTooltip("Copy number") {
                                    IconButton(
                                        onClick = { copyTextToClipboard(phone.display) },
                                        shapes = IconButtonDefaults.shapes(),
                                        modifier = Modifier.size(34.dp),
                                    ) {
                                        Icon(AppIcons.ContentCopy, contentDescription = "Copy number", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                FilledTonalButton(
                                    onClick = {
                                        repository.cmd("startChat") {
                                            put("id", jid)
                                            put("name", card.name)
                                            put("dismissDialog", true)
                                        }
                                        onDismiss()
                                    },
                                    shapes = ButtonDefaults.shapes(),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(AppIcons.Chat, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Message", maxLines = 1)
                                }
                                FilledTonalIconButton(
                                    onClick = {
                                        repository.cmd("startChat") {
                                            put("id", jid)
                                            put("name", card.name)
                                            put("dismissDialog", true)
                                        }
                                        repository.cmd("startCall") {
                                            put("chat", jid)
                                            put("video", false)
                                        }
                                        onDismiss()
                                    },
                                    shapes = IconButtonDefaults.shapes(),
                                    modifier = Modifier.size(40.dp),
                                ) {
                                    Icon(Icons.Rounded.Call, contentDescription = "Voice call", modifier = Modifier.size(18.dp))
                                }
                                FilledTonalIconButton(
                                    onClick = {
                                        repository.cmd("startChat") {
                                            put("id", jid)
                                            put("name", card.name)
                                            put("dismissDialog", true)
                                        }
                                        repository.cmd("startCall") {
                                            put("chat", jid)
                                            put("video", true)
                                        }
                                        onDismiss()
                                    },
                                    shapes = IconButtonDefaults.shapes(),
                                    modifier = Modifier.size(40.dp),
                                ) {
                                    Icon(AppIcons.Videocam, contentDescription = "Video call", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
                card.emails.forEach { email ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(email, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            ZapTooltip("Copy email") {
                                IconButton(
                                    onClick = { copyTextToClipboard(email) },
                                    shapes = IconButtonDefaults.shapes(),
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(AppIcons.ContentCopy, contentDescription = "Copy email", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                Text("Close")
            }
        },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PhoneNumberActionDialog(
    rawNumber: String,
    repository: ZapRepository,
    onDismiss: () -> Unit,
) {
    val digits = rawNumber.filter(Char::isDigit)
    val jid = if (digits.isNotEmpty()) "$digits@s.whatsapp.net" else null
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = { Text(rawNumber, style = MaterialTheme.typography.titleMediumEmphasized) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                if (jid != null) {
                    Button(
                        onClick = {
                            repository.cmd("startChat") {
                                put("id", jid)
                                put("name", rawNumber)
                                put("dismissDialog", true)
                            }
                            onDismiss()
                        },
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(AppIcons.Chat, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Message on WhatsApp")
                    }
                    FilledTonalButton(
                        onClick = {
                            repository.cmd("startChat") {
                                put("id", jid)
                                put("name", rawNumber)
                                put("dismissDialog", true)
                            }
                            repository.cmd("startCall") {
                                put("chat", jid)
                                put("video", false)
                            }
                            onDismiss()
                        },
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.Call, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Voice call")
                    }
                }
                FilledTonalButton(
                    onClick = {
                        copyTextToClipboard(rawNumber)
                        onDismiss()
                    },
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(AppIcons.ContentCopy, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Copy number")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                Text("Cancel")
            }
        },
    )
}

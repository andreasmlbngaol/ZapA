package id.andreasmlbngaol.zap_a.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.andreasmlbngaol.zap_a.PlatformLazyVerticalScrollbar
import id.andreasmlbngaol.zap_a.data.ChatDto
import id.andreasmlbngaol.zap_a.data.LinkStatusDto
import id.andreasmlbngaol.zap_a.data.ZapRepository
import id.andreasmlbngaol.zap_a.data.ZapSnapshot
import id.andreasmlbngaol.zap_a.ui.components.AppIcons
import id.andreasmlbngaol.zap_a.ui.components.NavSectionCard
import id.andreasmlbngaol.zap_a.ui.components.ThemeToggleButton
import id.andreasmlbngaol.zap_a.ui.components.UnreadBadge
import id.andreasmlbngaol.zap_a.ui.components.ZapAvatar
import id.andreasmlbngaol.zap_a.ui.components.ZapBrandMark
import id.andreasmlbngaol.zap_a.ui.components.ZapTooltip
import id.andreasmlbngaol.zap_a.ui.components.formatTimestamp
import id.andreasmlbngaol.zap_a.ui.components.parseHexColor
import id.andreasmlbngaol.zap_a.ui.theme.AccentAmber
import id.andreasmlbngaol.zap_a.ui.theme.AccentEmerald
import id.andreasmlbngaol.zap_a.ui.theme.AccentRose
import id.andreasmlbngaol.zap_a.ui.theme.LocalZapColors
import id.andreasmlbngaol.zap_a.ui.theme.ThemeMode
import kotlinx.serialization.json.put

private val CHAT_FILTERS = listOf(
    "all" to "All",
    "unread" to "Unread",
    "private" to "Private",
    "favorites" to "Favorites",
    "groups" to "Groups",
    "channels" to "Channels",
)

/**
 * Unified collapsible M3 Expressive sidebar modeled directly after AGent's
 * `DesktopCollapsibleRail`: tonal `NavSectionCard` islands floating on
 * `surfaceContainerLow` with spring-animated width and zero hard dividers.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun DesktopCollapsibleSidebar(
    state: ZapSnapshot,
    expanded: Boolean,
    themeMode: ThemeMode,
    onToggleExpanded: () -> Unit,
    onToggleTheme: () -> Unit,
    repository: ZapRepository,
    modifier: Modifier = Modifier,
) {
    val railWidth by animateDpAsState(
        targetValue = if (expanded) 388.dp else 104.dp,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "zapSidebarWidth",
    )
    val listState = rememberLazyListState()
    var headerMenuOpen by remember { mutableStateOf(false) }
    var accountMenuOpen by remember { mutableStateOf(false) }
    var filterMenuOpen by remember { mutableStateOf(false) }
    var searchDraft by remember(state.activeAccountId, state.showArchived, state.lockedFolderOpen) {
        mutableStateOf(state.search)
    }
    LaunchedEffect(state.search) {
        if (state.search.isEmpty() && searchDraft.isNotEmpty() && state.page != "chats") {
            searchDraft = ""
        }
    }

    val otherAccountUnread = state.accounts.any { !it.active && it.unreadChats > 0 }
    val hasUnseenStatus = state.statusGroups.any { !it.fromMe && !it.allViewed }

    Surface(
        modifier = modifier.width(railWidth).fillMaxHeight(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (expanded) 10.dp else 8.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = if (expanded) Alignment.Start else Alignment.CenterHorizontally,
        ) {
            if (expanded) {
                // Island 1 (Top): Section Switcher right at the top (Chats / Calls / Updates / Groups)
                NavSectionCard(
                    contentPadding = PaddingValues(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        SectionTabPill(
                            icon = AppIcons.Chat,
                            label = "Chats",
                            selected = state.page == "chats" && !state.showStarred && !state.showArchived && !state.lockedFolderOpen,
                            badge = state.unreadChatsTotal,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                repository.setPage("chats")
                                if (state.showArchived) repository.showArchived(false)
                                if (state.showStarred) repository.toggleStarred()
                                if (state.lockedFolderOpen) repository.cmd("closeLockedFolder")
                            },
                        )
                        SectionTabPill(
                            icon = Icons.Rounded.Call,
                            label = "Calls",
                            selected = state.page == "calls",
                            modifier = Modifier.weight(1f),
                            onClick = { repository.setPage("calls") },
                        )
                        SectionTabPill(
                            icon = AppIcons.StatusRing,
                            label = "Updates",
                            selected = state.page == "updates",
                            dot = hasUnseenStatus,
                            modifier = Modifier.weight(1f),
                            onClick = { repository.setPage("updates") },
                        )
                        SectionTabPill(
                            icon = AppIcons.Groups,
                            label = "Groups",
                            selected = state.page == "communities",
                            modifier = Modifier.weight(1f),
                            onClick = { repository.setPage("communities") },
                        )
                    }

                    // Contextual quick toggles for Archived / Starred (desktop-sized, no horizontal scroll)
                    if (state.page == "chats" || state.archivedCount > 0) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            QuickFolderToggle(
                                icon = AppIcons.StarOutline,
                                label = "Starred",
                                selected = state.page == "chats" && state.showStarred,
                                onClick = {
                                    repository.setPage("chats")
                                    repository.toggleStarred()
                                },
                            )
                            QuickFolderToggle(
                                icon = AppIcons.Archive,
                                label = if (state.archivedCount > 0) "Archived (${state.archivedCount})" else "Archived",
                                selected = state.page == "chats" && state.showArchived,
                                onClick = {
                                    repository.setPage("chats")
                                    repository.showArchived(!state.showArchived)
                                },
                            )
                        }
                    }
                }

                // Island 3: Scrollable Chat List / Calls / Starred / All Unread
                NavSectionCard(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 10.dp, end = 6.dp, top = 12.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val sectionLabel = when {
                        state.page == "calls" -> "Recent calls"
                        state.lockedFolderOpen -> "Locked chats"
                        state.showArchived -> "Archived"
                        state.showStarred -> "Starred messages"
                        state.showAllUnread -> "All unread"
                        else -> "Conversations"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (state.showArchived || state.showStarred || state.lockedFolderOpen || state.showAllUnread) {
                            ZapTooltip("Back to chats") {
                                FilledTonalIconButton(
                                    onClick = {
                                        when {
                                            state.lockedFolderOpen -> repository.cmd("closeLockedFolder")
                                            state.showArchived -> repository.showArchived(false)
                                            state.showStarred -> repository.toggleStarred()
                                            state.showAllUnread -> repository.showAllUnread(false)
                                        }
                                    },
                                    shapes = IconButtonDefaults.shapes(),
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back to chats",
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = sectionLabel,
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Box {
                            ZapTooltip("More options") {
                                IconButton(
                                    onClick = { headerMenuOpen = true },
                                    shapes = IconButtonDefaults.shapes(),
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(Icons.Rounded.MoreVert, contentDescription = "More", modifier = Modifier.size(18.dp))
                                }
                            }
                            SidebarOverflowMenu(
                                expanded = headerMenuOpen,
                                onDismiss = { headerMenuOpen = false },
                                state = state,
                                repository = repository,
                            )
                        }
                    }

                    if (state.page == "calls") {
                        CallsSidebarContent(state = state, repository = repository, modifier = Modifier.weight(1f))
                    } else {
                        if (!state.showStarred && !state.showAllUnread) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                OutlinedTextField(
                                    value = searchDraft,
                                    onValueChange = { next ->
                                        searchDraft = next
                                        repository.search(next)
                                    },
                                    placeholder = { Text("Search…", style = MaterialTheme.typography.bodyMedium) },
                                    leadingIcon = { Icon(Icons.Rounded.Search, null, modifier = Modifier.size(18.dp)) },
                                    trailingIcon = if (searchDraft.isNotEmpty()) {
                                        {
                                            ZapTooltip("Clear search") {
                                                IconButton(
                                                    onClick = {
                                                        searchDraft = ""
                                                        repository.search("")
                                                    },
                                                    shapes = IconButtonDefaults.shapes(),
                                                    modifier = Modifier.size(30.dp),
                                                ) {
                                                    Icon(Icons.Rounded.Close, "Clear", modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    } else null,
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                        unfocusedBorderColor = Color.Transparent,
                                        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                    ),
                                    modifier = Modifier.weight(1f),
                                )

                                if (!state.showArchived && !state.lockedFolderOpen) {
                                    val activeLabelObj = state.labels.firstOrNull { it.id == state.labelFilter }
                                    val activeFilterText = activeLabelObj?.name
                                        ?: CHAT_FILTERS.firstOrNull { it.first == state.chatFilter }?.second
                                        ?: "All"
                                    val filterActive = state.labelFilter != null || state.chatFilter != "all"

                                    Box {
                                        Surface(
                                            onClick = { filterMenuOpen = true },
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (filterActive) {
                                                MaterialTheme.colorScheme.secondaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerLow
                                            },
                                            modifier = Modifier.height(50.dp),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                if (activeLabelObj != null) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(8.dp)
                                                            .clip(CircleShape)
                                                            .background(parseHexColor(activeLabelObj.colorHex)),
                                                    )
                                                }
                                                Text(
                                                    text = activeFilterText,
                                                    style = MaterialTheme.typography.labelMediumEmphasized,
                                                    color = if (filterActive) {
                                                        MaterialTheme.colorScheme.onSecondaryContainer
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    },
                                                    maxLines = 1,
                                                )
                                                Icon(
                                                    AppIcons.ExpandMore,
                                                    contentDescription = "Filter chats",
                                                    tint = if (filterActive) {
                                                        MaterialTheme.colorScheme.onSecondaryContainer
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    },
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                        DropdownMenu(
                                            expanded = filterMenuOpen,
                                            onDismissRequest = { filterMenuOpen = false },
                                            shape = MaterialTheme.shapes.extraLarge,
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        ) {
                                            CHAT_FILTERS.forEach { (key, label) ->
                                                val selected = state.labelFilter == null && state.chatFilter == key
                                                DropdownMenuItem(
                                                    text = { Text(label) },
                                                    trailingIcon = if (selected) {
                                                        { Icon(Icons.Rounded.Check, null, modifier = Modifier.size(16.dp)) }
                                                    } else null,
                                                    onClick = {
                                                        filterMenuOpen = false
                                                        repository.selectLabel(null)
                                                        repository.setChatFilter(key)
                                                    },
                                                )
                                            }
                                            if (state.labels.isNotEmpty()) {
                                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                                state.labels.forEach { lbl ->
                                                    val selected = state.labelFilter == lbl.id
                                                    DropdownMenuItem(
                                                        text = { Text(lbl.name) },
                                                        leadingIcon = {
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(10.dp)
                                                                    .clip(CircleShape)
                                                                    .background(parseHexColor(lbl.colorHex)),
                                                            )
                                                        },
                                                        trailingIcon = if (selected) {
                                                            { Icon(Icons.Rounded.Check, null, modifier = Modifier.size(16.dp)) }
                                                        } else null,
                                                        onClick = {
                                                            filterMenuOpen = false
                                                            repository.selectLabel(if (selected) null else lbl.id)
                                                        },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            ChatListBody(state = state, repository = repository, listState = listState)
                            PlatformLazyVerticalScrollbar(
                                listState = listState,
                                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                            )
                        }
                    }
                }

                // Island 3 (Bottom): ZapA Brand + Collapse/Expand, then Avatar + Settings + New Chat in 1 row
                NavSectionCard(
                    contentPadding = PaddingValues(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ZapBrandMark(size = 32.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ZapA",
                                style = MaterialTheme.typography.titleSmallEmphasized,
                                maxLines = 1,
                            )
                            ConnectionBadge(state)
                        }
                        ZapTooltip("Collapse sidebar") {
                            IconButton(
                                onClick = onToggleExpanded,
                                shapes = IconButtonDefaults.shapes(),
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(AppIcons.MenuOpen, contentDescription = "Collapse sidebar", modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box {
                            ZapTooltip(state.meName?.let { "$it (Accounts)" } ?: "Accounts") {
                                Box {
                                    ZapAvatar(
                                        name = state.meName ?: "Me",
                                        id = state.me ?: state.activeAccountId,
                                        avatarPath = state.meAvatar,
                                        size = 40.dp,
                                        onClick = { accountMenuOpen = true },
                                    )
                                    if (otherAccountUnread) {
                                        Box(
                                            modifier = Modifier
                                                .size(11.dp)
                                                .align(Alignment.TopEnd)
                                                .offset(x = 2.dp, y = (-2).dp)
                                                .clip(CircleShape)
                                                .border(2.dp, MaterialTheme.colorScheme.surfaceContainerLowest, CircleShape)
                                                .background(AccentEmerald),
                                        )
                                    }
                                }
                            }
                            AccountSwitcherMenu(accountMenuOpen, { accountMenuOpen = false }, state, repository)
                        }
                        ZapTooltip("Settings") {
                            FilledTonalIconButton(
                                onClick = { repository.toggleSettings() },
                                shapes = IconButtonDefaults.shapes(),
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(Icons.Rounded.Settings, contentDescription = "Settings", modifier = Modifier.size(18.dp))
                            }
                        }
                        Button(
                            onClick = { repository.cmd("showDialog") { put("kind", "newChat") } },
                            shapes = ButtonDefaults.shapes(),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f).height(40.dp),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("New Chat", style = MaterialTheme.typography.labelLargeEmphasized, maxLines = 1)
                        }
                    }
                }
            } else {
                // Collapsed Island (Top): quick folder toggles (Starred, Archived).
                NavSectionCard(
                    contentPadding = PaddingValues(vertical = 8.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val starredActive = state.page == "chats" && state.showStarred
                    val archivedActive = state.page == "chats" && state.showArchived
                    ZapTooltip("Starred") {
                        FilledTonalIconButton(
                            onClick = {
                                repository.setPage("chats")
                                repository.toggleStarred()
                            },
                            shapes = IconButtonDefaults.shapes(),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = if (starredActive) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                contentColor = if (starredActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                            modifier = Modifier.size(42.dp),
                        ) {
                            Icon(AppIcons.StarOutline, contentDescription = "Starred", modifier = Modifier.size(20.dp))
                        }
                    }
                    ZapTooltip(if (state.archivedCount > 0) "Archived (${state.archivedCount})" else "Archived") {
                        Box {
                            FilledTonalIconButton(
                                onClick = {
                                    repository.setPage("chats")
                                    repository.showArchived(!state.showArchived)
                                },
                                shapes = IconButtonDefaults.shapes(),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = if (archivedActive) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                    contentColor = if (archivedActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.size(42.dp),
                            ) {
                                Icon(AppIcons.Archive, contentDescription = "Archived", modifier = Modifier.size(20.dp))
                            }
                            if (state.archivedCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .align(Alignment.TopEnd)
                                        .offset(x = (-4).dp, y = 4.dp)
                                        .clip(CircleShape)
                                        .background(AccentEmerald),
                                )
                            }
                        }
                    }
                }

                // Collapsed mode goes straight to conversations list (no redundant Chats island).
                NavSectionCard(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 10.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        items(state.chats, key = { it.id }) { chat ->
                            val selected = state.openChat?.chat?.id == chat.id
                            var collapsedMenuOpen by remember { mutableStateOf(false) }
                            var collapsedMenuOffset by remember { mutableStateOf(DpOffset.Zero) }
                            val density = LocalDensity.current
                            ZapTooltip(chat.name) {
                                Box(
                                    modifier = Modifier
                                        .width(82.dp)
                                        .pointerInput(chat.id) {
                                            awaitPointerEventScope {
                                                while (true) {
                                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                                    if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                                                        val change = event.changes.firstOrNull() ?: continue
                                                        collapsedMenuOffset = with(density) {
                                                            DpOffset(change.position.x.toDp(), (change.position.y - size.height).toDp())
                                                        }
                                                        collapsedMenuOpen = true
                                                        change.consume()
                                                    }
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(
                                                if (selected) MaterialTheme.colorScheme.primaryContainer
                                                else MaterialTheme.colorScheme.surfaceContainerLow,
                                            )
                                            .then(
                                                if (!selected) {
                                                    Modifier.clickable {
                                                        repository.setPage("chats")
                                                        repository.openChat(chat.id)
                                                    }
                                                } else {
                                                    Modifier
                                                },
                                            )
                                            .padding(horizontal = 5.dp, vertical = 7.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        ZapAvatar(
                                            name = chat.name,
                                            id = chat.id,
                                            avatarPath = chat.avatar,
                                            isGroup = chat.kind == "group",
                                            size = 44.dp,
                                        )
                                        Text(
                                            text = chat.name,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.5.sp,
                                                lineHeight = 12.sp,
                                            ),
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }

                                    // Drawn outside the clipped tile so unread badge is never cut off.
                                    if (chat.unread > 0 || chat.markedUnread) {
                                        val badgeBg = if (chat.muted) {
                                            MaterialTheme.colorScheme.surfaceContainerHighest
                                        } else {
                                            AccentEmerald
                                        }
                                        if (chat.unread > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .offset(x = 3.dp, y = (-3).dp)
                                                    .heightIn(min = 20.dp)
                                                    .widthIn(min = 20.dp)
                                                    .border(2.dp, MaterialTheme.colorScheme.surfaceContainerLowest, CircleShape)
                                                    .clip(CircleShape)
                                                    .background(badgeBg)
                                                    .padding(horizontal = 5.dp, vertical = 2.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = if (chat.unread > 99) "99+" else chat.unread.toString(),
                                                    style = MaterialTheme.typography.labelSmallEmphasized,
                                                    color = if (chat.muted) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
                                                    maxLines = 1,
                                                )
                                            }
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .offset(x = 1.dp, y = (-1).dp)
                                                    .size(14.dp)
                                                    .border(2.dp, MaterialTheme.colorScheme.surfaceContainerLowest, CircleShape)
                                                    .clip(CircleShape)
                                                    .background(badgeBg),
                                            )
                                        }
                                    }

                                    ChatRowActionsMenu(
                                        expanded = collapsedMenuOpen,
                                        onDismiss = { collapsedMenuOpen = false },
                                        offset = collapsedMenuOffset,
                                        chat = chat,
                                        repository = repository,
                                    )
                                }
                            }
                        }
                    }
                }

                // Collapsed Island (Bottom): Expand + New Chat + Settings + Account Avatar
                NavSectionCard(
                    contentPadding = PaddingValues(vertical = 10.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ZapTooltip("Expand sidebar") {
                        IconButton(
                            onClick = onToggleExpanded,
                            shapes = IconButtonDefaults.shapes(),
                            modifier = Modifier.size(44.dp),
                        ) {
                            Icon(Icons.Rounded.Menu, contentDescription = "Expand sidebar", modifier = Modifier.size(20.dp))
                        }
                    }
                    ZapTooltip("New Chat") {
                        FilledIconButton(
                            onClick = { repository.cmd("showDialog") { put("kind", "newChat") } },
                            shapes = IconButtonDefaults.shapes(),
                            modifier = Modifier.size(46.dp),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "New Chat", modifier = Modifier.size(21.dp))
                        }
                    }
                    ZapTooltip("Settings") {
                        FilledTonalIconButton(
                            onClick = { repository.toggleSettings() },
                            shapes = IconButtonDefaults.shapes(),
                            modifier = Modifier.size(44.dp),
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Settings", modifier = Modifier.size(19.dp))
                        }
                    }
                    Box {
                        ZapTooltip(state.meName?.let { "$it (Accounts)" } ?: "Accounts") {
                            Box {
                                ZapAvatar(
                                    name = state.meName ?: "Me",
                                    id = state.me ?: state.activeAccountId,
                                    avatarPath = state.meAvatar,
                                    size = 42.dp,
                                    onClick = { accountMenuOpen = true },
                                )
                                if (otherAccountUnread) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .align(Alignment.TopEnd)
                                            .offset(x = 2.dp, y = (-2).dp)
                                            .border(2.dp, MaterialTheme.colorScheme.surfaceContainerLowest, CircleShape)
                                            .clip(CircleShape)
                                            .background(AccentEmerald),
                                    )
                                }
                            }
                        }
                        AccountSwitcherMenu(accountMenuOpen, { accountMenuOpen = false }, state, repository)
                    }
                }
            }
        }
    }
}

@Composable
private fun ConnectionBadge(state: ZapSnapshot) {
    val (color, label) = when {
        state.demo -> AccentEmerald to "Demo Mode"
        state.syncing -> AccentAmber to (state.syncPercent?.let { "Syncing $it%" } ?: "Syncing…")
        state.linkStatus is LinkStatusDto.Connected -> AccentEmerald to "Connected"
        state.linkStatus is LinkStatusDto.Connecting -> AccentAmber to "Connecting…"
        state.linkStatus is LinkStatusDto.Disconnected -> AccentAmber to "Reconnecting…"
        else -> AccentRose to "Offline"
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun SectionTabPill(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    badge: Int = 0,
    dot: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val fg = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = bg,
        modifier = modifier.height(52.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(19.dp))
                Text(label, style = MaterialTheme.typography.labelSmall, color = fg, maxLines = 1)
            }
            if (badge > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 4.dp, end = 6.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                )
            } else if (dot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 4.dp, end = 6.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(AccentEmerald),
                )
            }
        }
    }
}

@Composable
private fun QuickFolderToggle(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.height(36.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                icon,
                null,
                tint = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun CollapsedNavIcon(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    badge: Int = 0,
    dot: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(MaterialTheme.shapes.large)
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        if (badge > 0 || dot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(AccentEmerald),
            )
        }
    }
}

@Composable
private fun ChatListBody(
    state: ZapSnapshot,
    repository: ZapRepository,
    listState: androidx.compose.foundation.lazy.LazyListState,
) {
    when {
        state.showStarred -> {
            if (state.starred.isEmpty()) {
                EmptyListNotice("No starred messages", "Star any message to pin it here.")
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(end = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(state.starred, key = { "${it.chat}:${it.messageId}" }) { item ->
                        Surface(
                            onClick = {
                                repository.cmd("openMessage") {
                                    put("chat", item.chat)
                                    put("message", item.messageId)
                                }
                            },
                            shape = MaterialTheme.shapes.large,
                            color = Color.Transparent,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Star, null, tint = AccentAmber, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("${item.senderName} · ${item.chatName}", style = MaterialTheme.typography.labelMediumEmphasized, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    Text(formatTimestamp(item.timestamp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(item.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        state.showAllUnread -> {
            if (state.allUnread.isEmpty()) {
                EmptyListNotice("All caught up", "No unread chats across accounts.")
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(end = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(state.allUnread, key = { "${it.accountId}:${it.chat}" }) { row ->
                        Surface(
                            onClick = {
                                repository.cmd("openUnreadIn") {
                                    put("account", row.accountId)
                                    put("chat", row.chat)
                                }
                            },
                            shape = MaterialTheme.shapes.large,
                            color = Color.Transparent,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                ZapAvatar(name = row.name, id = row.chat, size = 36.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(row.name, style = MaterialTheme.typography.labelLargeEmphasized, maxLines = 1)
                                    Text("Account ${row.accountId}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                UnreadBadge(count = row.unread, muted = row.muted)
                            }
                        }
                    }
                }
            }
        }

        state.chats.isEmpty() && state.searchHits.isEmpty() -> {
            EmptyListNotice(
                if (state.search.isNotBlank()) "No matches" else "No chats yet",
                if (state.search.isNotBlank()) "Try another search term." else "Tap New Chat above to begin.",
            )
        }

        else -> {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(end = 4.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                items(state.chats, key = { it.id }) { chat ->
                    ChatListRow(
                        chat = chat,
                        selected = state.openChat?.chat?.id == chat.id,
                        repository = repository,
                        onClick = { repository.openChat(chat.id) },
                    )
                }
                if (state.searchHits.isNotEmpty()) {
                    item(key = "msg-hits-header") {
                        Text(
                            text = "Messages",
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        )
                    }
                    items(state.searchHits, key = { "hit:${it.chat}:${it.messageId}" }) { hit ->
                        Surface(
                            onClick = {
                                repository.cmd("openMessage") {
                                    put("chat", hit.chat)
                                    put("message", hit.messageId)
                                }
                            },
                            shape = MaterialTheme.shapes.large,
                            color = Color.Transparent,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(hit.chatName, style = MaterialTheme.typography.labelLargeEmphasized, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    Text(formatTimestamp(hit.timestamp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(hit.snippet, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CallsSidebarContent(
    state: ZapSnapshot,
    repository: ZapRepository,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
                selected = state.callFilter == "all",
                onClick = { repository.cmd("setCallFilter") { put("filter", "all") } },
                label = { Text("All", style = MaterialTheme.typography.labelMedium) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(32.dp),
            )
            FilterChip(
                selected = state.callFilter == "missed",
                onClick = { repository.cmd("setCallFilter") { put("filter", "missed") } },
                label = { Text("Missed", style = MaterialTheme.typography.labelMedium) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(32.dp),
            )
        }
        if (state.calls.isEmpty()) {
            EmptyListNotice("No calls yet", "Voice and video calls appear here.")
        } else {
            LazyColumn(
                contentPadding = PaddingValues(end = 4.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(state.calls, key = { "${it.chat}:${it.messageId}" }) { entry ->
                    Surface(
                        onClick = {
                            if (entry.chat != "zapfast-call-link") {
                                repository.cmd("pickCall") {
                                    put("chat", entry.chat)
                                    put("message", entry.messageId)
                                }
                            }
                        },
                        shape = MaterialTheme.shapes.large,
                        color = Color.Transparent,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ZapAvatar(name = entry.name, id = entry.chat, avatarPath = entry.avatar, isGroup = entry.group, size = 36.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    entry.name,
                                    style = MaterialTheme.typography.labelLargeEmphasized,
                                    color = if (entry.status == "missed") AccentRose else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    formatTimestamp(entry.timestamp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (entry.chat != "zapfast-call-link") {
                                IconButton(
                                    onClick = {
                                        repository.cmd("startCall") {
                                            put("chat", entry.chat)
                                            put("video", entry.video)
                                        }
                                    },
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Icon(
                                        if (entry.video) AppIcons.Videocam else Icons.Rounded.Call,
                                        contentDescription = "Call back",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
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

@Composable
private fun SidebarOverflowMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    state: ZapSnapshot,
    repository: ZapRepository,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        DropdownMenuItem(
            text = { Text("New group") },
            leadingIcon = { Icon(AppIcons.Groups, null, modifier = Modifier.size(18.dp)) },
            onClick = {
                onDismiss()
                repository.cmd("showDialog") { put("kind", "newChat") }
                repository.cmd("startNewGroup")
            },
        )
        DropdownMenuItem(
            text = { Text("New contact") },
            leadingIcon = { Icon(AppIcons.PersonAdd, null, modifier = Modifier.size(18.dp)) },
            onClick = { onDismiss(); repository.cmd("showDialog") { put("kind", "newContact") } },
        )
        DropdownMenuItem(
            text = { Text("Message yourself") },
            leadingIcon = { Icon(AppIcons.Person, null, modifier = Modifier.size(18.dp)) },
            onClick = { onDismiss(); repository.cmd("messageYourself") },
        )
        DropdownMenuItem(
            text = { Text("Labels") },
            leadingIcon = { Icon(AppIcons.Label, null, modifier = Modifier.size(18.dp)) },
            onClick = { onDismiss(); repository.cmd("showDialog") { put("kind", "labels") } },
        )
        if (state.accounts.size > 1) {
            DropdownMenuItem(
                text = { Text(if (state.showAllUnread) "Show active account" else "All unread accounts") },
                leadingIcon = { Icon(AppIcons.MarkUnread, null, modifier = Modifier.size(18.dp)) },
                onClick = { onDismiss(); repository.showAllUnread(!state.showAllUnread) },
            )
        }
        DropdownMenuItem(
            text = { Text("Keyboard shortcuts") },
            leadingIcon = { Icon(AppIcons.Keyboard, null, modifier = Modifier.size(18.dp)) },
            onClick = { onDismiss(); repository.cmd("showDialog") { put("kind", "shortcuts") } },
        )
        if (state.appLockHasPassword) {
            DropdownMenuItem(
                text = { Text("Lock ZapA") },
                leadingIcon = { Icon(Icons.Rounded.Lock, null, modifier = Modifier.size(18.dp)) },
                onClick = { onDismiss(); repository.cmd("lockApp") },
            )
        }
    }
}

@Composable
private fun AccountSwitcherMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    state: ZapSnapshot,
    repository: ZapRepository,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        state.accounts.forEach { acc ->
            DropdownMenuItem(
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ZapAvatar(name = acc.label, id = acc.id, avatarPath = acc.avatar, size = 28.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(acc.label, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                            acc.phone?.let { Text("+$it", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        }
                        if (acc.unreadChats > 0) UnreadBadge(count = acc.unreadChats)
                        if (acc.active) Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    }
                },
                onClick = {
                    onDismiss()
                    if (!acc.active) repository.cmd("switchAccount") { put("id", acc.id) }
                },
            )
        }
        DropdownMenuItem(
            text = { Text("Add account") },
            leadingIcon = { Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp)) },
            onClick = { onDismiss(); repository.cmd("addAccount") },
        )
    }
}

@Composable
private fun ChatListRow(
    chat: ChatDto,
    selected: Boolean,
    repository: ZapRepository,
    onClick: () -> Unit,
) {
    val ext = LocalZapColors.current
    val density = LocalDensity.current
    var buttonMenuOpen by remember { mutableStateOf(false) }
    var contextMenuOpen by remember { mutableStateOf(false) }
    var contextMenuOffset by remember { mutableStateOf(DpOffset.Zero) }

    Box(
        modifier = Modifier.pointerInput(chat.id) {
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
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .then(if (!selected) Modifier.clickable(onClick = onClick) else Modifier),
        ) {
            Row(
                modifier = Modifier.padding(start = 12.dp, end = 8.dp, top = 11.dp, bottom = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ZapAvatar(
                    name = chat.name,
                    id = chat.id,
                    avatarPath = chat.avatar,
                    isGroup = chat.kind == "group",
                    size = 48.dp,
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = chat.name,
                            style = if (selected || chat.unread > 0 || chat.markedUnread) {
                                MaterialTheme.typography.labelLargeEmphasized
                            } else {
                                MaterialTheme.typography.bodyMedium
                            },
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = formatTimestamp(chat.lastActivity),
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                selected -> MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                                chat.unread > 0 && !chat.muted -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        val subColor = if (selected) {
                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        when {
                            chat.typing != null -> Text(
                                text = if (chat.typing == "recording") "Recording…" else "Typing…",
                                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                color = AccentEmerald,
                                maxLines = 1,
                                modifier = Modifier.weight(1f),
                            )
                            !selected && !chat.draft.isNullOrBlank() -> Text(
                                text = "Draft: ${chat.draft}",
                                style = MaterialTheme.typography.bodySmall,
                                color = AccentRose,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            chat.last != null -> {
                                if (chat.last.fromMe) DeliveryTickIcon(status = chat.last.status, size = 13)
                                val prefix = if (chat.kind == "group" && !chat.last.fromMe && !chat.last.senderName.isNullOrBlank()) {
                                    "${chat.last.senderName}: "
                                } else ""
                                Text(
                                    text = "$prefix${chat.last.summary}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = subColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            else -> Spacer(Modifier.weight(1f))
                        }

                        if (chat.pinned) Icon(AppIcons.Pin, null, tint = subColor, modifier = Modifier.size(12.dp))
                        if (chat.muted) Icon(AppIcons.VolumeOff, null, tint = subColor, modifier = Modifier.size(12.dp))
                        if (chat.unreadMention) Text("@", style = MaterialTheme.typography.labelSmallEmphasized, color = ext.unreadBadge)
                        if (chat.unread > 0 || chat.markedUnread) {
                            UnreadBadge(count = chat.unread, markedUnread = chat.markedUnread, muted = chat.muted)
                        }
                        Box {
                            ZapTooltip("Chat actions") {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .clickable { buttonMenuOpen = true },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(AppIcons.ExpandMore, "Actions", tint = subColor, modifier = Modifier.size(18.dp))
                                }
                            }
                            ChatRowActionsMenu(
                                expanded = buttonMenuOpen,
                                onDismiss = { buttonMenuOpen = false },
                                chat = chat,
                                repository = repository,
                            )
                        }
                    }
                }
            }
        }

        ChatRowActionsMenu(
            expanded = contextMenuOpen,
            onDismiss = { contextMenuOpen = false },
            offset = contextMenuOffset,
            chat = chat,
            repository = repository,
        )
    }
}

@Composable
private fun ChatRowActionsMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    offset: DpOffset = DpOffset.Zero,
    chat: ChatDto,
    repository: ZapRepository,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        offset = offset,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        DropdownMenuItem(
            text = { Text(if (chat.pinned) "Unpin" else "Pin") },
            leadingIcon = { Icon(AppIcons.Pin, null, modifier = Modifier.size(17.dp)) },
            onClick = { onDismiss(); repository.cmd("setPinned") { put("chat", chat.id); put("pinned", !chat.pinned) } },
        )
        DropdownMenuItem(
            text = { Text(if (chat.favorite) "Remove favorite" else "Add to favorites") },
            leadingIcon = { Icon(AppIcons.StarOutline, null, modifier = Modifier.size(17.dp)) },
            onClick = { onDismiss(); repository.cmd("setFavorite") { put("chat", chat.id); put("favorite", !chat.favorite) } },
        )
        DropdownMenuItem(
            text = { Text(if (chat.muted) "Unmute" else "Mute") },
            leadingIcon = { Icon(if (chat.muted) AppIcons.VolumeUp else AppIcons.VolumeOff, null, modifier = Modifier.size(17.dp)) },
            onClick = {
                onDismiss()
                repository.cmd("setMuted") {
                    put("chat", chat.id)
                    if (chat.muted) put("until", null as Long?) else put("until", 0L)
                }
            },
        )
        DropdownMenuItem(
            text = { Text(if (chat.unread > 0 || chat.markedUnread) "Mark as read" else "Mark as unread") },
            leadingIcon = { Icon(AppIcons.MarkUnread, null, modifier = Modifier.size(17.dp)) },
            onClick = {
                onDismiss()
                if (chat.unread > 0 || chat.markedUnread) repository.cmd("markRead") { put("chat", chat.id) }
                else repository.cmd("markUnread") { put("chat", chat.id) }
            },
        )
        DropdownMenuItem(
            text = { Text(if (chat.archived) "Unarchive" else "Archive") },
            leadingIcon = { Icon(AppIcons.Archive, null, modifier = Modifier.size(17.dp)) },
            onClick = { onDismiss(); repository.cmd("setArchived") { put("chat", chat.id); put("archived", !chat.archived) } },
        )
        DropdownMenuItem(
            text = { Text("Chat info") },
            leadingIcon = { Icon(AppIcons.Person, null, modifier = Modifier.size(17.dp)) },
            onClick = { onDismiss(); repository.openChat(chat.id); repository.cmd("openInfo") { put("chat", chat.id) } },
        )
        DropdownMenuItem(
            text = { Text("Clear messages") },
            leadingIcon = { Icon(AppIcons.DeleteOutline, null, modifier = Modifier.size(17.dp)) },
            onClick = { onDismiss(); repository.cmd("showDialog") { put("kind", "confirmClearChat"); put("chat", chat.id) } },
        )
        if (chat.kind == "group" && !chat.left) {
            DropdownMenuItem(
                text = { Text("Leave group", color = AccentRose) },
                leadingIcon = { Icon(AppIcons.Logout, null, tint = AccentRose, modifier = Modifier.size(17.dp)) },
                onClick = { onDismiss(); repository.cmd("showDialog") { put("kind", "confirmLeaveGroup"); put("chat", chat.id) } },
            )
        }
        DropdownMenuItem(
            text = { Text("Delete chat", color = AccentRose) },
            leadingIcon = { Icon(AppIcons.DeleteOutline, null, tint = AccentRose, modifier = Modifier.size(17.dp)) },
            onClick = { onDismiss(); repository.cmd("showDialog") { put("kind", "confirmDeleteChat"); put("chat", chat.id) } },
        )
    }
}

@Composable
fun DeliveryTickIcon(status: String, size: Int = 15, modifier: Modifier = Modifier) {
    val ext = LocalZapColors.current
    val tint = when (status) {
        "read", "played" -> ext.readTick
        "failed" -> AccentRose
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
    }
    val icon = when (status) {
        "pending" -> AppIcons.Clock
        "sent" -> Icons.Rounded.Check
        "delivered", "read", "played" -> AppIcons.DoneAll
        "failed" -> AppIcons.ErrorOutline
        else -> return
    }
    Icon(
        imageVector = icon,
        contentDescription = status,
        tint = tint,
        modifier = modifier.size(size.dp),
    )
}

@Composable
fun EmptyListNotice(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(title, style = MaterialTheme.typography.titleSmallEmphasized, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

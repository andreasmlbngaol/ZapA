package id.andreasmlbngaol.zap_a.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.andreasmlbngaol.zap_a.data.ActiveCallDto
import id.andreasmlbngaol.zap_a.data.PickerDto
import id.andreasmlbngaol.zap_a.data.ZapRepository
import id.andreasmlbngaol.zap_a.data.ZapSnapshot
import id.andreasmlbngaol.zap_a.ui.components.AppIcons
import id.andreasmlbngaol.zap_a.ui.components.NavSectionCard
import id.andreasmlbngaol.zap_a.ui.components.ZapAvatar
import id.andreasmlbngaol.zap_a.ui.components.ZapTooltip
import id.andreasmlbngaol.zap_a.ui.components.formatDuration
import id.andreasmlbngaol.zap_a.ui.components.formatTimestamp
import id.andreasmlbngaol.zap_a.ui.components.loadBitmapFromFile
import id.andreasmlbngaol.zap_a.ui.theme.AccentEmerald
import id.andreasmlbngaol.zap_a.ui.theme.AccentRose
import kotlinx.serialization.json.put

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun PickerPanel(
    picker: PickerDto,
    repository: ZapRepository,
    modifier: Modifier = Modifier,
    emojiOnly: Boolean = false,
    onPickEmoji: ((String) -> Unit)? = null,
    onClose: (() -> Unit)? = null,
) {
    var selectedGroupId by remember { mutableStateOf("smileys") }
    Surface(
        modifier = modifier.fillMaxWidth().height(364.dp),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (emojiOnly) {
                    Text(
                        text = "React with emoji",
                        style = MaterialTheme.typography.titleSmallEmphasized,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                } else {
                    listOf("emoji" to "Emoji", "gifs" to "GIFs", "stickers" to "Stickers").forEach { (key, label) ->
                        FilterChip(
                            selected = picker.tab == key,
                            onClick = { repository.cmd("togglePicker") { put("tab", key) } },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                            shape = RoundedCornerShape(14.dp),
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                ZapTooltip("Close picker") {
                    IconButton(
                        onClick = {
                            if (onClose != null) onClose()
                            else repository.cmd("closePicker")
                        },
                        shapes = IconButtonDefaults.shapes(),
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close picker", modifier = Modifier.size(18.dp))
                    }
                }
            }

            var searchQuery by remember(picker.tab) { mutableStateOf(picker.search) }
            if (picker.tab != "stickers") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { q ->
                        searchQuery = q
                        repository.cmd("setPickerSearch") { put("query", q) }
                        if (picker.tab == "gifs") {
                            repository.cmd("searchGifs") { put("query", q) }
                        }
                    },
                    placeholder = { Text(if (picker.tab == "gifs") "Search GIFs (GIPHY)…" else "Search emoji…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, modifier = Modifier.size(16.dp)) },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            ZapTooltip("Clear search") {
                                IconButton(
                                    onClick = {
                                        searchQuery = ""
                                        repository.cmd("setPickerSearch") { put("query", "") }
                                        if (picker.tab == "gifs") {
                                            repository.cmd("searchGifs") { put("query", "") }
                                        }
                                    },
                                    modifier = Modifier.size(28.dp),
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search", modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            when (picker.tab) {
                "emoji" -> {
                    val isSearching = searchQuery.isNotBlank()
                    val groups = picker.emojiGroups
                    val hasRecent = picker.recentEmoji.isNotEmpty()
                    val activeId = when {
                        isSearching -> "search"
                        selectedGroupId == "recent" && hasRecent -> "recent"
                        groups.any { it.id == selectedGroupId } -> selectedGroupId
                        hasRecent -> "recent"
                        else -> groups.firstOrNull()?.id ?: "all"
                    }

                    if (!isSearching && (hasRecent || groups.isNotEmpty())) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (hasRecent) {
                                Surface(
                                    onClick = { selectedGroupId = "recent" },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (activeId == "recent") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(AppIcons.Clock, contentDescription = "Recent", modifier = Modifier.size(17.dp))
                                    }
                                }
                            }
                            groups.forEach { group ->
                                val active = activeId == group.id
                                Surface(
                                    onClick = { selectedGroupId = group.id },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(group.icon, fontSize = 17.sp)
                                    }
                                }
                            }
                        }
                    }

                    val (headerLabel, items) = remember(activeId, isSearching, picker.search, picker.recentEmoji, picker.emojiItems, groups) {
                        when {
                            isSearching -> "Results" to picker.emojiItems
                            activeId == "recent" -> "Recent" to picker.recentEmoji.distinct()
                            else -> {
                                val g = groups.firstOrNull { it.id == activeId }
                                if (g != null) g.label to g.emojis else "All emoji" to picker.emojiItems
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = headerLabel,
                            style = MaterialTheme.typography.labelMediumEmphasized,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "${items.size} emoji",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (items.isEmpty()) {
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("No matching emoji found.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 40.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(4.dp),
                        ) {
                            items(items, key = { "$activeId:$it" }) { em ->
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            if (onPickEmoji != null) onPickEmoji(em)
                                            else repository.cmd("insertEmoji") { put("emoji", em) }
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(em, fontSize = 22.sp)
                                }
                            }
                        }
                    }
                }

                "gifs" -> {
                    when {
                        picker.gifPending -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            LoadingIndicator(modifier = Modifier.size(28.dp))
                        }
                        !picker.gifError.isNullOrBlank() -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(picker.gifError, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        picker.gifs.isEmpty() -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("Set a GIPHY API key in Settings to search GIFs.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        else -> LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 110.dp),
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(picker.gifs, key = { it.id }) { gif ->
                                val bmp = remember(gif.animated, gif.still) {
                                    loadBitmapFromFile(gif.animated ?: gif.still)
                                }
                                Surface(
                                    onClick = {
                                        repository.cmd("sendGif") {
                                            put("id", gif.id)
                                            put("mp4", gif.mp4)
                                            put("width", gif.width)
                                            put("height", gif.height)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    modifier = Modifier.height(80.dp),
                                ) {
                                    if (bmp != null) {
                                        Image(bmp, contentDescription = "GIF", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                    } else {
                                        Box(contentAlignment = Alignment.Center) { Text("GIF", style = MaterialTheme.typography.labelSmall) }
                                    }
                                }
                            }
                        }
                    }
                }

                "stickers" -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("recent" to "Recent", "favorites" to "Favorites", "received" to "Received").forEach { (key, label) ->
                            FilterChip(
                                selected = picker.stickerShelf == key,
                                onClick = { repository.cmd("selectStickerShelf") { put("shelf", key) } },
                                label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(32.dp),
                            )
                        }
                    }
                    if (picker.stickers.isEmpty()) {
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("No stickers in this shelf yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 68.dp),
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(picker.stickers) { path ->
                                val bmp = remember(path) { loadBitmapFromFile(path) }
                                Surface(
                                    onClick = { repository.cmd("sendSticker") { put("path", path) } },
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.Transparent,
                                    modifier = Modifier.size(68.dp),
                                ) {
                                    if (bmp != null) {
                                        Image(bmp, contentDescription = "Sticker", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(4.dp))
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UpdatesPage(
    state: ZapSnapshot,
    repository: ZapRepository,
    modifier: Modifier = Modifier,
) {
    var textDraft by remember { mutableStateOf("") }
    val activeGroup = state.statusGroups.firstOrNull { it.sender == state.statusViewerSender }
    val activeItem = activeGroup?.items?.getOrNull(state.statusViewerIndex)

    Row(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier
                .width(304.dp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            NavSectionCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Updates", style = MaterialTheme.typography.titleLargeEmphasized, modifier = Modifier.weight(1f))
                    FilledTonalIconButton(
                        onClick = { repository.cmd("composeStatus") },
                        shapes = IconButtonDefaults.shapes(),
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "New status", modifier = Modifier.size(18.dp))
                    }
                }
            }
            NavSectionCard(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(8.dp),
            ) {
                if (state.statusGroups.isEmpty()) {
                    EmptyListNotice("No status updates", "Recent 24-hour updates from contacts appear here.")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(state.statusGroups, key = { it.sender }) { group ->
                            Surface(
                                onClick = { repository.cmd("openStatusSender") { put("sender", group.sender) } },
                                shape = RoundedCornerShape(14.dp),
                                color = if (state.statusViewerSender == group.sender) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else Color.Transparent,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(if (group.allViewed) MaterialTheme.colorScheme.outlineVariant else AccentEmerald)
                                            .padding(2.5.dp),
                                    ) {
                                        ZapAvatar(name = group.name, id = group.sender, avatarPath = group.avatar, size = 41.dp)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            if (group.fromMe) "My status" else group.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (state.statusViewerSender == group.sender) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        val latest = group.items.firstOrNull()
                                        Text(
                                            "${group.items.size} update(s) · ${latest?.let { formatTimestamp(it.timestamp) }.orEmpty()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxHeight().padding(24.dp), contentAlignment = Alignment.Center) {
            when {
                state.statusComposing -> {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.widthIn(max = 460.dp),
                    ) {
                        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text("New status update", style = MaterialTheme.typography.headlineSmallEmphasized)
                            OutlinedTextField(
                                value = textDraft,
                                onValueChange = { textDraft = it },
                                label = { Text("Share a thought…") },
                                minLines = 3,
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { repository.cmd("pickStatusImage") },
                                    shapes = ButtonDefaults.shapes(),
                                ) {
                                    Icon(AppIcons.Image, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Pick photo")
                                }
                                Spacer(Modifier.weight(1f))
                                TextButton(
                                    onClick = { repository.cmd("composeStatus") },
                                    shapes = ButtonDefaults.shapes(),
                                ) { Text("Cancel") }
                                Button(
                                    onClick = {
                                        if (textDraft.isNotBlank()) {
                                            repository.cmd("postStatusText") {
                                                put("text", textDraft.trim())
                                                put("background", 0xFF1D6A54L)
                                            }
                                            textDraft = ""
                                        }
                                    },
                                    enabled = textDraft.isNotBlank(),
                                    shapes = ButtonDefaults.shapes(),
                                ) {
                                    Text("Post")
                                }
                            }
                        }
                    }
                }

                activeGroup != null && activeItem != null -> {
                    LaunchedEffect(activeItem.id) {
                        repository.cmd("markStatusViewed") {
                            put("id", activeItem.id)
                            put("sender", activeItem.sender)
                        }
                    }
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = activeItem.background?.let { Color(it.toInt()) } ?: MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth(0.76f).fillMaxHeight(0.86f),
                    ) {
                        Box(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                            Column(modifier = Modifier.align(Alignment.TopStart).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    activeGroup.items.indices.forEach { i ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(3.dp)
                                                .clip(CircleShape)
                                                .background(if (i <= state.statusViewerIndex) Color.White else Color.White.copy(alpha = 0.35f)),
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    ZapAvatar(name = activeGroup.name, id = activeGroup.sender, avatarPath = activeGroup.avatar, size = 34.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(activeGroup.name, style = MaterialTheme.typography.titleSmall, color = Color.White)
                                        Text(formatTimestamp(activeItem.timestamp), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                                    }
                                    IconButton(
                                        onClick = { repository.cmd("closeStatusViewer") },
                                        shapes = IconButtonDefaults.shapes(),
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                                    }
                                }
                            }
                            val bmp = remember(activeItem.mediaPath) { loadBitmapFromFile(activeItem.mediaPath) }
                            if (bmp != null) {
                                Image(bmp, contentDescription = "Status", contentScale = ContentScale.Fit, modifier = Modifier.align(Alignment.Center).fillMaxSize(0.82f))
                            }
                            activeItem.text?.let { txt ->
                                Text(
                                    text = txt,
                                    style = if (bmp == null) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.bodyLarge,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.align(if (bmp == null) Alignment.Center else Alignment.BottomCenter).padding(16.dp),
                                )
                            }
                            Row(
                                modifier = Modifier.align(Alignment.Center).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                IconButton(
                                    onClick = { repository.cmd("previousStatus") },
                                    shapes = IconButtonDefaults.shapes(),
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous", tint = Color.White)
                                }
                                IconButton(
                                    onClick = { repository.cmd("nextStatus") },
                                    shapes = IconButtonDefaults.shapes(),
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next", tint = Color.White)
                                }
                            }
                        }
                    }
                }

                else -> {
                    EmptyListNotice("Status updates", "Click a contact on the left to view their status, or + to post yours.")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CommunitiesPage(
    state: ZapSnapshot,
    repository: ZapRepository,
    modifier: Modifier = Modifier,
) {
    val selected = state.communities.firstOrNull { it.id == state.selectedCommunity } ?: state.communities.firstOrNull()

    Row(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier
                .width(304.dp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            NavSectionCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Communities", style = MaterialTheme.typography.titleLargeEmphasized, modifier = Modifier.weight(1f))
                    IconButton(
                        onClick = { repository.cmd("refreshCommunities") },
                        shapes = IconButtonDefaults.shapes(),
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh communities", modifier = Modifier.size(19.dp))
                    }
                }
                if (state.communitiesLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().clip(CircleShape))
                }
            }
            NavSectionCard(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(8.dp),
            ) {
                if (state.communities.isEmpty()) {
                    EmptyListNotice("No communities", "Communities you join on WhatsApp will appear here.")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(state.communities, key = { it.id }) { comm ->
                            Surface(
                                onClick = { repository.cmd("selectCommunity") { put("id", comm.id) } },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected?.id == comm.id) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    ZapAvatar(name = comm.name, id = comm.id, isGroup = true, size = 40.dp)
                                    Column {
                                        Text(
                                            comm.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (selected?.id == comm.id) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            "${comm.subgroups.size} groups",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f).fillMaxHeight().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (selected == null) {
                EmptyListNotice("Select a community", "View linked announcements and subgroups.")
            } else {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        ZapAvatar(name = selected.name, id = selected.id, isGroup = true, size = 54.dp)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(selected.name, style = MaterialTheme.typography.headlineSmallEmphasized)
                            selected.description?.takeIf { it.isNotBlank() }?.let {
                                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(selected.subgroups, key = { it.id }) { sg ->
                        Surface(
                            shape = MaterialTheme.shapes.extraLarge,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                ZapAvatar(name = sg.name, id = sg.id, isGroup = true, size = 40.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        if (sg.isAnnouncements) "${sg.name} · Announcements" else sg.name,
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    sg.memberCount?.let {
                                        Text("$it members", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                if (sg.joined) {
                                    FilledTonalButton(
                                        onClick = { repository.setPage("chats"); repository.openChat(sg.id) },
                                        shapes = ButtonDefaults.shapes(),
                                    ) {
                                        Text("Open")
                                    }
                                } else {
                                    Button(
                                        enabled = !sg.joining,
                                        shapes = ButtonDefaults.shapes(),
                                        onClick = {
                                            repository.cmd("joinCommunitySubgroup") {
                                                put("community", selected.id)
                                                put("subgroup", sg.id)
                                            }
                                        },
                                    ) {
                                        Text(if (sg.joining) "Joining…" else "Join")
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ActiveCallStrip(call: ActiveCallDto, repository: ZapRepository) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Surface(
            onClick = { repository.cmd("returnToCall") },
            shape = RoundedCornerShape(18.dp),
            color = AccentEmerald,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Rounded.Call, null, tint = Color.White, modifier = Modifier.size(16.dp))
                Text(
                    text = "${call.title} · ${call.phase.replaceFirstChar { it.uppercase() }}" +
                        if (call.phase == "active") " (${formatDuration(call.durationSecs)})" else "",
                    style = MaterialTheme.typography.labelLargeEmphasized,
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = { repository.cmd("hangupCall") },
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Text("End", color = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ActiveCallOverlay(
    call: ActiveCallDto,
    localFrame: ImageBitmap?,
    remoteFrame: ImageBitmap?,
    repository: ZapRepository,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0C1411)),
    ) {
        if (remoteFrame != null && call.video) {
            Image(
                bitmap = remoteFrame,
                contentDescription = call.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ZapAvatar(name = call.title, id = call.chat, avatarPath = call.avatar, size = 104.dp)
                Text(call.title, style = MaterialTheme.typography.headlineMediumEmphasized, color = Color.White)
                Text(
                    text = when (call.phase) {
                        "active" -> formatDuration(call.durationSecs)
                        else -> call.phase.replaceFirstChar { it.uppercase() }
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.8f),
                )
            }
        }

        if (localFrame != null && call.cameraOn) {
            Image(
                bitmap = localFrame,
                contentDescription = "Your camera",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(24.dp)
                    .size(width = 180.dp, height = 120.dp)
                    .clip(RoundedCornerShape(20.dp)),
            )
        }

        ZapTooltip("Minimize call", modifier = Modifier.align(Alignment.TopStart).padding(18.dp)) {
            FilledTonalButton(
                onClick = { repository.cmd("leaveCallSurface") },
                shapes = ButtonDefaults.shapes(),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = Color.White.copy(alpha = 0.16f),
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.size(46.dp),
            ) {
                Icon(AppIcons.ExpandMore, contentDescription = "Minimize call", modifier = Modifier.size(24.dp))
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 36.dp)
                .clip(RoundedCornerShape(36.dp))
                .background(Color.Black.copy(alpha = 0.46f))
                .padding(horizontal = 22.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (call.phase == "incoming") {
                ZapTooltip("Decline call") {
                    Button(
                        onClick = { repository.cmd("declineCall") },
                        shapes = ButtonDefaults.shapes(),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentRose, contentColor = Color.White),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(width = 82.dp, height = 60.dp),
                    ) {
                        Icon(AppIcons.PhoneEnd, contentDescription = "Decline", modifier = Modifier.size(26.dp))
                    }
                }
                ZapTooltip("Answer call") {
                    Button(
                        onClick = { repository.cmd("answerCall") },
                        shapes = ButtonDefaults.shapes(),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald, contentColor = Color.White),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(width = 82.dp, height = 60.dp),
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = "Answer", modifier = Modifier.size(26.dp))
                    }
                }
            } else {
                ZapTooltip(if (call.muted) "Unmute microphone" else "Mute microphone") {
                    FilledTonalButton(
                        onClick = { repository.cmd("setCallMuted") { put("muted", !call.muted) } },
                        shapes = ButtonDefaults.shapes(),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (call.muted) Color.White else Color.White.copy(alpha = 0.16f),
                            contentColor = if (call.muted) Color(0xFF101915) else Color.White,
                        ),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(50.dp),
                    ) {
                        Icon(if (call.muted) AppIcons.MicOff else AppIcons.Mic, contentDescription = "Mute", modifier = Modifier.size(21.dp))
                    }
                }
                ZapTooltip(if (call.speakerMuted) "Unmute speaker" else "Mute speaker") {
                    FilledTonalButton(
                        onClick = { repository.cmd("setCallSpeakerMuted") { put("muted", !call.speakerMuted) } },
                        shapes = ButtonDefaults.shapes(),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (call.speakerMuted) Color.White else Color.White.copy(alpha = 0.16f),
                            contentColor = if (call.speakerMuted) Color(0xFF101915) else Color.White,
                        ),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(50.dp),
                    ) {
                        Icon(if (call.speakerMuted) AppIcons.VolumeOff else AppIcons.VolumeUp, contentDescription = "Speaker", modifier = Modifier.size(21.dp))
                    }
                }
                ZapTooltip(if (call.cameraOn) "Turn off camera" else "Turn on camera") {
                    FilledTonalButton(
                        onClick = { repository.cmd("setCallCamera") { put("on", !call.cameraOn) } },
                        shapes = ButtonDefaults.shapes(),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (!call.cameraOn) Color.White.copy(alpha = 0.16f) else Color.White,
                            contentColor = if (!call.cameraOn) Color.White else Color(0xFF101915),
                        ),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(50.dp),
                    ) {
                        Icon(if (call.cameraOn) AppIcons.Videocam else AppIcons.VideocamOff, contentDescription = "Camera", modifier = Modifier.size(21.dp))
                    }
                }
                Spacer(Modifier.width(4.dp))
                ZapTooltip("End call") {
                    Button(
                        onClick = { repository.cmd("hangupCall") },
                        shapes = ButtonDefaults.shapes(),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentRose, contentColor = Color.White),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(width = 82.dp, height = 60.dp),
                    ) {
                        Icon(AppIcons.PhoneEnd, contentDescription = "Hang up", modifier = Modifier.size(26.dp))
                    }
                }
            }
        }
    }
}

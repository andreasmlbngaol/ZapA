package id.andreasmlbngaol.zap_a.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import id.andreasmlbngaol.zap_a.data.ImagePreviewDto
import id.andreasmlbngaol.zap_a.data.VideoPlayerDto
import id.andreasmlbngaol.zap_a.data.ZapRepository
import id.andreasmlbngaol.zap_a.data.ZapSnapshot
import id.andreasmlbngaol.zap_a.ui.components.AppIcons
import id.andreasmlbngaol.zap_a.ui.components.ZapAvatar
import id.andreasmlbngaol.zap_a.ui.components.ZapTooltip
import id.andreasmlbngaol.zap_a.ui.components.formatDuration
import id.andreasmlbngaol.zap_a.ui.components.formatTimestamp
import id.andreasmlbngaol.zap_a.ui.components.loadBitmapFromFile
import id.andreasmlbngaol.zap_a.ui.theme.AccentRose
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.put

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ZapAlertDialog(
    onDismissRequest: () -> Unit,
    title: String,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = { Text(title, style = MaterialTheme.typography.headlineSmallEmphasized) },
        text = text,
        confirmButton = confirmButton,
        dismissButton = dismissButton,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ZapDialogs(state: ZapSnapshot, repository: ZapRepository) {
    val d = state.dialog ?: return
    val close = { repository.cmd("closeDialog") }

    when (d.kind) {
        "newChat" -> {
            var search by remember { mutableStateOf("") }
            val ng = d.newGroup
            ZapAlertDialog(
                onDismissRequest = close,
                title = if (ng == null) "New chat" else if (ng.step == "members") "Select group members" else "Group details",
                text = {
                    if (ng != null && ng.step == "details") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = ng.name,
                                onValueChange = { repository.cmd("setNewGroupName") { put("name", it) } },
                                label = { Text("Group name") },
                                singleLine = true,
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text("${ng.selected.size} members selected", style = MaterialTheme.typography.bodySmall)
                        }
                    } else {
                        Column(modifier = Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = search,
                                onValueChange = { search = it },
                                placeholder = { Text("Search contacts…") },
                                singleLine = true,
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            val filtered = state.newChatContacts.filter {
                                search.isBlank() || it.name.contains(search, ignoreCase = true) || (it.phone?.contains(search) == true)
                            }
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                items(filtered, key = { it.id }) { c ->
                                    val picked = ng?.selected?.contains(c.id) == true
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                if (ng != null) {
                                                    repository.cmd("toggleNewGroupMember") { put("id", c.id) }
                                                } else {
                                                    repository.cmd("startChat") {
                                                        put("id", c.id)
                                                        put("name", c.name)
                                                        put("dismissDialog", true)
                                                    }
                                                }
                                            }
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        if (ng != null) {
                                            Checkbox(checked = picked, onCheckedChange = null)
                                        }
                                        ZapAvatar(name = c.name, id = c.id, avatarPath = c.avatar, size = 34.dp)
                                        Column {
                                            Text(c.name, style = MaterialTheme.typography.bodyMedium)
                                            c.phone?.let { Text("+$it", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    when {
                        ng == null -> FilledTonalButton(
                            onClick = { repository.cmd("startNewGroup") },
                            shapes = ButtonDefaults.shapes(),
                        ) { Text("New group") }
                        ng.step == "members" -> Button(
                            onClick = { repository.cmd("newGroupNext") },
                            enabled = ng.selected.isNotEmpty(),
                            shapes = ButtonDefaults.shapes(),
                        ) { Text("Next") }
                        else -> Button(
                            onClick = { repository.cmd("createGroup") },
                            enabled = ng.name.isNotBlank() && !ng.creating,
                            shapes = ButtonDefaults.shapes(),
                        ) { Text(if (ng.creating) "Creating…" else "Create") }
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { if (ng != null) repository.cmd("newGroupBack") else close() },
                        shapes = ButtonDefaults.shapes(),
                    ) {
                        Text(if (ng != null) "Back" else "Close")
                    }
                },
            )
        }

        "newContact" -> {
            var phone by remember { mutableStateOf("") }
            var first by remember { mutableStateOf("") }
            var last by remember { mutableStateOf("") }
            ZapAlertDialog(
                onDismissRequest = close,
                title = "New contact",
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(phone, { phone = it }, label = { Text("Phone number") }, placeholder = { Text("+62 812...") }, singleLine = true, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(first, { first = it }, label = { Text("First name") }, singleLine = true, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(last, { last = it }, label = { Text("Last name (optional)") }, singleLine = true, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth())
                    }
                },
                confirmButton = {
                    Button(
                        enabled = phone.isNotBlank(),
                        shapes = ButtonDefaults.shapes(),
                        onClick = {
                            repository.cmd("newContact") {
                                put("phone", phone.trim())
                                put("first", first.trim())
                                put("last", last.trim())
                                put("toPhone", true)
                            }
                            close()
                        },
                    ) { Text("Open chat") }
                },
                dismissButton = { TextButton(onClick = close, shapes = ButtonDefaults.shapes()) { Text("Cancel") } },
            )
        }

        "createPoll" -> {
            val chat = d.chat ?: return
            var question by remember { mutableStateOf("") }
            var optA by remember { mutableStateOf("") }
            var optB by remember { mutableStateOf("") }
            var optC by remember { mutableStateOf("") }
            var multiple by remember { mutableStateOf(false) }
            ZapAlertDialog(
                onDismissRequest = close,
                title = "Create poll",
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(question, { question = it }, label = { Text("Question") }, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(optA, { optA = it }, label = { Text("Option 1") }, singleLine = true, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(optB, { optB = it }, label = { Text("Option 2") }, singleLine = true, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(optC, { optC = it }, label = { Text("Option 3 (optional)") }, singleLine = true, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth())
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Allow multiple answers", modifier = Modifier.weight(1f))
                            Switch(checked = multiple, onCheckedChange = { multiple = it })
                        }
                    }
                },
                confirmButton = {
                    val opts = listOf(optA, optB, optC).map { it.trim() }.filter { it.isNotEmpty() }
                    Button(
                        enabled = question.isNotBlank() && opts.size >= 2,
                        shapes = ButtonDefaults.shapes(),
                        onClick = {
                            repository.cmd("createPoll") {
                                put("chat", chat)
                                put("question", question.trim())
                                put("multiple", multiple)
                                put("options", JsonArray(opts.map { JsonPrimitive(it) }))
                            }
                            close()
                        },
                    ) { Text("Send poll") }
                },
                dismissButton = { TextButton(onClick = close, shapes = ButtonDefaults.shapes()) { Text("Cancel") } },
            )
        }

        "sendLocation" -> {
            val chat = d.chat ?: return
            var lat by remember { mutableStateOf("") }
            var lon by remember { mutableStateOf("") }
            ZapAlertDialog(
                onDismissRequest = close,
                title = "Send location",
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(lat, { lat = it }, label = { Text("Latitude") }, placeholder = { Text("-6.2088") }, singleLine = true, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(lon, { lon = it }, label = { Text("Longitude") }, placeholder = { Text("106.8456") }, singleLine = true, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth())
                    }
                },
                confirmButton = {
                    val la = lat.toDoubleOrNull()
                    val lo = lon.toDoubleOrNull()
                    Button(
                        enabled = la != null && lo != null,
                        shapes = ButtonDefaults.shapes(),
                        onClick = {
                            repository.cmd("sendLocation") { put("chat", chat); put("latitude", la!!); put("longitude", lo!!) }
                            close()
                        },
                    ) { Text("Send") }
                },
                dismissButton = { TextButton(onClick = close, shapes = ButtonDefaults.shapes()) { Text("Cancel") } },
            )
        }

        "forward" -> {
            var q by remember { mutableStateOf("") }
            val needsReview = d.forwardRecipients.size > 1 && !d.forwardReviewing
            ZapAlertDialog(
                onDismissRequest = close,
                title = if (d.forwardReviewing) "Confirm forward (${d.forwardRecipients.size})" else "Forward (${d.forwardRecipients.size}/${d.forwardLimit})",
                text = {
                    if (d.forwardReviewing) {
                        Column(modifier = Modifier.heightIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "Send ${d.messages.size} message(s) to:",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            val chosen = state.chats.filter { d.forwardRecipients.contains(it.id) }
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(chosen, key = { it.id }) { c ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                    ) {
                                        ZapAvatar(name = c.name, id = c.id, avatarPath = c.avatar, size = 32.dp)
                                        Text(c.name, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    } else {
                        Column(modifier = Modifier.heightIn(max = 340.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                q,
                                { q = it; repository.cmd("setForwardSearch") { put("query", it) } },
                                placeholder = { Text("Search chats…") },
                                singleLine = true,
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            val list = state.chats.filter { q.isBlank() || it.name.contains(q, ignoreCase = true) }
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                items(list, key = { it.id }) { c ->
                                    val picked = d.forwardRecipients.contains(c.id)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { repository.cmd("toggleForwardRecipient") { put("chat", c.id) } }
                                            .padding(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Checkbox(checked = picked, onCheckedChange = null)
                                        ZapAvatar(name = c.name, id = c.id, avatarPath = c.avatar, size = 32.dp)
                                        Text(c.name, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        enabled = d.forwardRecipients.isNotEmpty(),
                        shapes = ButtonDefaults.shapes(),
                        onClick = {
                            if (needsReview) repository.cmd("reviewForward")
                            else repository.cmd("confirmForward")
                        },
                    ) {
                        Text(if (needsReview) "Next" else "Forward")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            if (d.forwardReviewing) repository.cmd("backToForwardSelection")
                            else close()
                        },
                        shapes = ButtonDefaults.shapes(),
                    ) {
                        Text(if (d.forwardReviewing) "Back" else "Cancel")
                    }
                },
            )
        }

        "labels" -> {
            var name by remember { mutableStateOf("") }
            ZapAlertDialog(
                onDismissRequest = close,
                title = "Labels",
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.labels.forEach { lbl ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text(lbl.name, modifier = Modifier.weight(1f))
                                IconButton(
                                    onClick = { repository.cmd("deleteLabel") { put("id", lbl.id) } },
                                    shapes = IconButtonDefaults.shapes(),
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = AccentRose, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        OutlinedTextField(
                            name,
                            { name = it },
                            label = { Text("New label name") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                },
                confirmButton = {
                    Button(
                        enabled = name.isNotBlank(),
                        shapes = ButtonDefaults.shapes(),
                        onClick = {
                            repository.cmd("createLabel") { put("name", name.trim()); put("colorHex", "#1D6A54") }
                            name = ""
                        },
                    ) { Text("Add label") }
                },
                dismissButton = { TextButton(onClick = close, shapes = ButtonDefaults.shapes()) { Text("Close") } },
            )
        }

        "blockedContacts" -> {
            ZapAlertDialog(
                onDismissRequest = close,
                title = "Blocked contacts",
                text = {
                    if (state.blocklist.isEmpty()) Text("No blocked contacts.")
                    else Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.blocklist.forEach { b ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text(b.name, modifier = Modifier.weight(1f))
                                TextButton(
                                    onClick = { repository.cmd("setBlocked") { put("chat", b.id); put("blocked", false) } },
                                    shapes = ButtonDefaults.shapes(),
                                ) { Text("Unblock") }
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = close, shapes = ButtonDefaults.shapes()) { Text("Close") } },
            )
        }

        "unlockLockedChats" -> {
            var code by remember { mutableStateOf("") }
            var visible by remember { mutableStateOf(false) }
            var dismissedError by remember { mutableStateOf(false) }
            val showError = state.hasChatLockCode && state.chatLockError && !dismissedError
            val submit: () -> Unit = {
                if (code.isNotBlank()) {
                    dismissedError = false
                    if (state.hasChatLockCode) {
                        repository.cmd("unlockLockedFolder") { put("code", code) }
                    } else {
                        repository.cmd("createChatLockCode") { put("code", code) }
                    }
                }
            }
            ZapAlertDialog(
                onDismissRequest = close,
                title = if (state.hasChatLockCode) "Unlock locked chats" else "Create chat lock code",
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (state.hasChatLockCode) {
                                "Enter the local secret code or PIN you set in ZapA."
                            } else {
                                "Choose any local secret code or PIN (not synced from your phone)."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        OutlinedTextField(
                            value = code,
                            onValueChange = {
                                code = it
                                dismissedError = true
                            },
                            label = { Text("Secret code") },
                            isError = showError,
                            supportingText = if (showError) {
                                { Text("Incorrect secret code") }
                            } else null,
                            singleLine = true,
                            visualTransformation = if (visible) {
                                androidx.compose.ui.text.input.VisualTransformation.None
                            } else {
                                androidx.compose.ui.text.input.PasswordVisualTransformation()
                            },
                            trailingIcon = {
                                IconButton(onClick = { visible = !visible }, modifier = Modifier.size(32.dp)) {
                                    Icon(
                                        if (visible) AppIcons.EyeOff else AppIcons.Eye,
                                        contentDescription = if (visible) "Hide code" else "Show code",
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            },
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier
                                .fillMaxWidth()
                                .onPreviewKeyEvent { ev ->
                                    if (ev.type == KeyEventType.KeyDown && (ev.key == Key.Enter || ev.key == Key.NumPadEnter)) {
                                        submit()
                                        true
                                    } else false
                                },
                        )
                    }
                },
                confirmButton = {
                    Button(
                        enabled = code.isNotBlank(),
                        shapes = ButtonDefaults.shapes(),
                        onClick = submit,
                    ) { Text(if (state.hasChatLockCode) "Unlock" else "Save") }
                },
                dismissButton = { TextButton(onClick = close, shapes = ButtonDefaults.shapes()) { Text("Cancel") } },
            )
        }

        "exportChat" -> {
            val chat = d.chat ?: return
            var includeMedia by remember { mutableStateOf(d.includeMedia == true) }
            ZapAlertDialog(
                onDismissRequest = close,
                title = "Export chat",
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Include downloaded media (ZIP)", modifier = Modifier.weight(1f))
                        Switch(checked = includeMedia, onCheckedChange = { includeMedia = it })
                    }
                },
                confirmButton = {
                    Button(
                        shapes = ButtonDefaults.shapes(),
                        onClick = { repository.cmd("exportChat") { put("chat", chat); put("includeMedia", includeMedia) }; close() },
                    ) {
                        Text("Export")
                    }
                },
                dismissButton = { TextButton(onClick = close, shapes = ButtonDefaults.shapes()) { Text("Cancel") } },
            )
        }

        "messageInfo" -> {
            val r = state.messageReceipts
            ZapAlertDialog(
                onDismissRequest = close,
                title = "Message info",
                text = {
                    if (r == null || r.recipients.isEmpty()) Text("No recipient receipts recorded yet.")
                    else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        r.recipients.forEach { rec ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(rec.name, modifier = Modifier.weight(1f))
                                Text(
                                    when {
                                        rec.readAt != null -> "Read ${formatTimestamp(rec.readAt)}"
                                        rec.deliveredAt != null -> "Delivered ${formatTimestamp(rec.deliveredAt)}"
                                        else -> "Pending"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = close, shapes = ButtonDefaults.shapes()) { Text("Close") } },
            )
        }

        "shortcuts" -> {
            ZapAlertDialog(
                onDismissRequest = close,
                title = "Keyboard shortcuts",
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "Ctrl+K" to "Focus chat search",
                            "Enter" to "Send message (Shift+Enter for newline)",
                            "Ctrl+Enter" to "Always send message",
                            "Esc" to "Close dialog, picker, or info panel",
                        ).forEach { (k, desc) ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(k, style = MaterialTheme.typography.labelLargeEmphasized, modifier = Modifier.width(100.dp))
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = close, shapes = ButtonDefaults.shapes()) { Text("Done") } },
            )
        }

        "confirmDeleteMessage" -> ConfirmDialog(
            title = if (d.forEveryone == true) "Delete for everyone?" else "Delete for me?",
            body = "This removes the selected message and cannot be undone.",
            confirmLabel = "Delete",
            onConfirm = {
                if (d.chat != null && d.message != null) {
                    val cmd = if (d.forEveryone == true) "deleteForEveryone" else "deleteForMe"
                    repository.cmd(cmd) { put("chat", d.chat); put("id", d.message) }
                }
                close()
            },
            onDismiss = close,
        )

        "confirmDeleteChat" -> ConfirmDialog(
            title = "Delete this chat?",
            body = "Messages and chat history will be deleted here and on your phone.",
            confirmLabel = "Delete",
            onConfirm = { d.chat?.let { repository.cmd("deleteChat") { put("chat", it) } }; close() },
            onDismiss = close,
        )

        "confirmClearChat" -> ConfirmDialog(
            title = "Clear all messages?",
            body = "All messages inside this chat will be cleared.",
            confirmLabel = "Clear",
            onConfirm = { d.chat?.let { repository.cmd("clearChat") { put("chat", it) } }; close() },
            onDismiss = close,
        )

        "confirmLeaveGroup" -> ConfirmDialog(
            title = "Leave group?",
            body = "You will no longer receive messages from this group.",
            confirmLabel = "Leave",
            onConfirm = { d.chat?.let { repository.cmd("leaveGroup") { put("chat", it); put("archive", false) } }; close() },
            onDismiss = close,
        )

        "confirmLockChat" -> ConfirmDialog(
            title = "Lock this chat?",
            body = "It will be moved into your Locked chats folder.",
            confirmLabel = "Lock",
            onConfirm = { d.chat?.let { repository.cmd("setLocked") { put("chat", it); put("locked", true) } }; close() },
            onDismiss = close,
        )

        "confirmBlock" -> ConfirmDialog(
            title = if (d.blocked == true) "Block contact?" else "Unblock contact?",
            body = if (d.blocked == true) "Blocked contacts cannot call or send you messages." else "This contact will be able to message you again.",
            confirmLabel = if (d.blocked == true) "Block" else "Unblock",
            onConfirm = { d.chat?.let { repository.cmd("setBlocked") { put("chat", it); put("blocked", d.blocked == true) } }; close() },
            onDismiss = close,
        )

        "confirmUnlink" -> ConfirmDialog(
            title = "Unlink this device?",
            body = "Your session on this computer will be signed out.",
            confirmLabel = "Unlink",
            onConfirm = { repository.cmd("unlink"); close() },
            onDismiss = close,
        )

        "confirmStartOver" -> ConfirmDialog(
            title = "Start over?",
            body = "The existing unreadable local archive will be set aside so you can link again.",
            confirmLabel = "Start over",
            onConfirm = { repository.cmd("startOverArchive"); close() },
            onDismiss = close,
        )

        "confirmRemoveMember" -> ConfirmDialog(
            title = "Remove member?",
            body = "Remove this person from the group?",
            confirmLabel = "Remove",
            onConfirm = {
                if (d.chat != null && d.member != null) {
                    repository.cmd("changeGroupMember") {
                        put("chat", d.chat); put("member", d.member); put("change", "remove")
                    }
                }
                close()
            },
            onDismiss = close,
        )

        "pollResults" -> {
            val pollMsg = state.openChat?.messages?.find { it.id == d.message }
                ?: state.openChat?.takeIf { it.chat.id == d.chat }?.messages?.find { it.id == d.message }
            val poll = pollMsg?.poll
            ZapAlertDialog(
                onDismissRequest = close,
                title = "Poll results",
                text = {
                    if (poll == null) {
                        Text("This poll is no longer available.", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        val maxVotes = (poll.counts.maxOrNull() ?: 1).coerceAtLeast(1)
                        val totalVoters = poll.voters
                        Column(
                            modifier = Modifier.widthIn(min = 320.dp).heightIn(max = 420.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(poll.question, style = MaterialTheme.typography.titleMediumEmphasized)
                            Text(
                                if (totalVoters == 1) "1 vote total" else "$totalVoters votes total",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(poll.options.indices.toList(), key = { it }) { idx ->
                                    val option = poll.options[idx]
                                    val count = poll.counts.getOrElse(idx) { 0 }
                                    val selected = poll.selected.contains(idx)
                                    val voters = if (poll.hideVoterNames) emptyList() else {
                                        poll.votes.filter { it.choices.contains(idx) }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                                        border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                if (selected) {
                                                    Icon(
                                                        AppIcons.CheckCircle,
                                                        contentDescription = "Your vote",
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                }
                                                Text(
                                                    text = option,
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    ),
                                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                Text(
                                                    text = "$count",
                                                    style = MaterialTheme.typography.labelLargeEmphasized,
                                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            LinearProgressIndicator(
                                                progress = { count.toFloat() / maxVotes.toFloat() },
                                                modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                                            )
                                            if (voters.isNotEmpty()) {
                                                Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.padding(top = 2.dp)) {
                                                    voters.forEach { v ->
                                                        Text(
                                                            text = if (v.fromMe) "You" else v.name,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (selected) {
                                                                MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                                            } else {
                                                                MaterialTheme.colorScheme.onSurfaceVariant
                                                            },
                                                        )
                                                    }
                                                }
                                            } else if (poll.hideVoterNames && count > 0) {
                                                Text(
                                                    text = "Anonymous votes",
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
                },
                confirmButton = {
                    TextButton(onClick = close, shapes = ButtonDefaults.shapes()) { Text("Close") }
                },
            )
        }

        "interactiveList" -> {
            val msg = state.openChat?.messages?.find { it.id == d.message }
            val btn = msg?.interactive?.buttons?.find { it.index == d.button }
            ZapAlertDialog(
                onDismissRequest = close,
                title = btn?.label?.ifBlank { "Choose an option" } ?: "Choose an option",
                text = {
                    val options = btn?.options.orEmpty()
                    if (options.isEmpty()) {
                        Text("No options available.", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 360.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(options, key = { it.index }) { opt ->
                                Surface(
                                    onClick = {
                                        if (d.chat != null && d.message != null && d.button != null) {
                                            repository.cmd("replyInteractive") {
                                                put("chat", d.chat)
                                                put("message", d.message)
                                                put("button", d.button)
                                                put("choice", opt.index)
                                            }
                                        }
                                        close()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        if (opt.section.isNotBlank()) {
                                            Text(opt.section, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                        Text(opt.title, style = MaterialTheme.typography.bodyMedium)
                                        if (opt.description.isNotBlank()) {
                                            Text(opt.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = close, shapes = ButtonDefaults.shapes()) { Text("Close") } },
            )
        }

        "about" -> {
            ZapAlertDialog(
                onDismissRequest = close,
                title = "ZapA",
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Engine version ${state.settings.version}", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Native WhatsApp desktop client powered by Compose Multiplatform and ZapFast.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                confirmButton = { TextButton(onClick = close, shapes = ButtonDefaults.shapes()) { Text("Close") } },
            )
        }

        "pairWithPhone" -> {
            var phone by remember { mutableStateOf("") }
            ZapAlertDialog(
                onDismissRequest = close,
                title = "Link with phone number",
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone number") },
                            placeholder = { Text("628123456789") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            "Enter your phone number with country code to request a pairing code.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                confirmButton = {
                    Button(
                        enabled = phone.filter(Char::isDigit).length >= 6,
                        shapes = ButtonDefaults.shapes(),
                        onClick = {
                            repository.cmd("pairWithPhone") { put("phone", phone.trim()) }
                            close()
                        },
                    ) { Text("Get code") }
                },
                dismissButton = { TextButton(onClick = close, shapes = ButtonDefaults.shapes()) { Text("Cancel") } },
            )
        }

        "addGroupMembers" -> {
            val chatId = d.chat ?: return
            var search by remember { mutableStateOf("") }
            val existing = state.infoPanel?.takeIf { it.chat.id == chatId }?.members?.map { it.id }?.toSet().orEmpty()
            val candidates = state.newChatContacts.filter { c ->
                c.id !in existing && (search.isBlank() || c.name.contains(search, ignoreCase = true) || (c.phone?.contains(search) == true))
            }
            ZapAlertDialog(
                onDismissRequest = close,
                title = "Add members",
                text = {
                    Column(modifier = Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            placeholder = { Text("Search contacts…") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (candidates.isEmpty()) {
                            Text("No contacts to add.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                items(candidates, key = { it.id }) { c ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                repository.cmd("changeGroupMember") {
                                                    put("chat", chatId)
                                                    put("member", c.id)
                                                    put("change", "add")
                                                }
                                                close()
                                            }
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        ZapAvatar(name = c.name, id = c.id, avatarPath = c.avatar, size = 34.dp)
                                        Column {
                                            Text(c.name, style = MaterialTheme.typography.bodyMedium)
                                            c.phone?.let { Text("+$it", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = close, shapes = ButtonDefaults.shapes()) { Text("Close") } },
            )
        }

        "confirmResetInviteLink" -> ConfirmDialog(
            title = "Reset invite link?",
            body = "The previous invite link will stop working immediately.",
            confirmLabel = "Reset",
            onConfirm = { d.chat?.let { repository.cmd("resetInviteLink") { put("chat", it) } }; close() },
            onDismiss = close,
        )

        "confirmRemoveAccount" -> ConfirmDialog(
            title = "Remove account?",
            body = "This removes the linked account and its local files from this computer.",
            confirmLabel = "Remove",
            onConfirm = { d.chat?.let { repository.cmd("removeAccount") { put("id", it) } }; close() },
            onDismiss = close,
        )

        "confirmClearMediaCache" -> ConfirmDialog(
            title = "Clear media cache?",
            body = "Downloaded media copies will be removed from disk. You can re-download them later.",
            confirmLabel = "Clear",
            onConfirm = { d.chat?.let { repository.cmd("clearMediaCache") { put("id", it) } }; close() },
            onDismiss = close,
        )

        "confirmDeleteSelection" -> ConfirmDialog(
            title = if (d.forEveryone == true) "Delete ${d.messages.size} for everyone?" else "Delete ${d.messages.size} for me?",
            body = "This removes the selected messages and cannot be undone.",
            confirmLabel = "Delete",
            onConfirm = {
                val chatId = d.chat
                if (chatId != null) {
                    val cmd = if (d.forEveryone == true) "deleteForEveryone" else "deleteForMe"
                    d.messages.forEach { msgId ->
                        repository.cmd(cmd) { put("chat", chatId); put("id", msgId) }
                    }
                    repository.cmd("cancelSelection")
                }
                close()
            },
            onDismiss = close,
        )

        "confirmJoinCallLink" -> ConfirmDialog(
            title = "Join call link?",
            body = "Joining will activate your microphone" + if (d.video == true) " and camera." else ".",
            confirmLabel = "Join",
            onConfirm = {
                d.token?.let { repository.cmd("joinCallLink") { put("token", it); put("video", d.video == true) } }
                close()
            },
            onDismiss = close,
        )

        else -> {
            ZapAlertDialog(
                onDismissRequest = close,
                title = d.kind.replaceFirstChar { it.uppercase() },
                text = { Text("Confirm action?") },
                confirmButton = { Button(onClick = close, shapes = ButtonDefaults.shapes()) { Text("OK") } },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    ZapAlertDialog(
        onDismissRequest = onDismiss,
        title = title,
        text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shapes = ButtonDefaults.shapes(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
            ) { Text(confirmLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) { Text("Cancel") }
        },
    )
}

private val VIDEO_EXTENSIONS = setOf("mp4", "mkv", "webm", "mov", "avi", "m4v", "3gp")

private fun isVideoPath(path: String): Boolean {
    val ext = path.substringAfterLast('.', "").lowercase()
    return ext in VIDEO_EXTENSIONS
}

internal fun clampZoomPan(pan: Offset, zoom: Float, size: IntSize): Offset {
    if (zoom <= 1.01f || size.width <= 0 || size.height <= 0) return Offset.Zero
    val maxX = (size.width * (zoom - 1f)) / 2f
    val maxY = (size.height * (zoom - 1f)) / 2f
    return Offset(pan.x.coerceIn(-maxX, maxX), pan.y.coerceIn(-maxY, maxY))
}

@Composable
internal fun ZoomableMediaImage(
    bitmap: ImageBitmap,
    contentDescription: String,
    zoom: Float,
    pan: Offset,
    onZoomChange: (Float, Offset) -> Unit,
    modifier: Modifier = Modifier,
) {
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    val currentZoom by rememberUpdatedState(zoom)
    val currentPan by rememberUpdatedState(pan)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .onSizeChanged { boxSize = it }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        when {
                            // Touchpad pinch-to-zoom / magnify gesture (supported toolkits).
                            event.type == PointerEventType.ScaleChange -> {
                                val change = event.changes.firstOrNull() ?: continue
                                val factor = change.scaleFactor
                                if (factor.isFinite() && factor > 0f && factor != 1f) {
                                    val nextZoom = (currentZoom * factor).coerceIn(1f, 5f)
                                    val nextPan = clampZoomPan(currentPan + change.panOffset, nextZoom, boxSize)
                                    onZoomChange(nextZoom, nextPan)
                                    change.consume()
                                }
                            }
                            event.type == PointerEventType.PanMove -> {
                                val change = event.changes.firstOrNull() ?: continue
                                if (currentZoom > 1.01f && change.panOffset != Offset.Zero) {
                                    val nextPan = clampZoomPan(currentPan + change.panOffset, currentZoom, boxSize)
                                    onZoomChange(currentZoom, nextPan)
                                    change.consume()
                                }
                            }
                            event.type == PointerEventType.Scroll -> {
                                val change = event.changes.firstOrNull() ?: continue
                                val dy = change.scrollDelta.y
                                if (dy != 0f) {
                                    // Scroll up zooms in, scroll down zooms out.
                                    val factor = if (dy > 0f) 1.18f else 1f / 1.18f
                                    val nextZoom = (currentZoom * factor).coerceIn(1f, 5f)
                                    val nextPan = clampZoomPan(currentPan, nextZoom, boxSize)
                                    onZoomChange(nextZoom, nextPan)
                                    change.consume()
                                }
                            }
                            // Multi-touch screen pinch-to-zoom gesture.
                            event.changes.size >= 2 -> {
                                val pinchZoom = event.calculateZoom()
                                val pinchPan = event.calculatePan()
                                if (pinchZoom != 1f || pinchPan != Offset.Zero) {
                                    val nextZoom = (currentZoom * pinchZoom).coerceIn(1f, 5f)
                                    val nextPan = clampZoomPan(currentPan + pinchPan, nextZoom, boxSize)
                                    onZoomChange(nextZoom, nextPan)
                                    event.changes.forEach { it.consume() }
                                }
                            }
                        }
                    }
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        val nextZoom = if (currentZoom > 1.05f) 1f else 2.5f
                        onZoomChange(nextZoom, Offset.Zero)
                    },
                )
            }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    if (currentZoom > 1.01f) {
                        change.consume()
                        val nextPan = clampZoomPan(currentPan + dragAmount, currentZoom, boxSize)
                        onZoomChange(currentZoom, nextPan)
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = zoom
                    scaleY = zoom
                    translationX = pan.x
                    translationY = pan.y
                },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ImagePreviewOverlay(
    preview: ImagePreviewDto,
    videoPlayer: VideoPlayerDto?,
    videoFrame: ImageBitmap?,
    repository: ZapRepository,
) {
    val activeVideo = videoPlayer?.takeIf { it.messageId == preview.messageId }
    val isVideo = activeVideo != null || isVideoPath(preview.path)
    val videoPath = activeVideo?.path?.takeIf { it.isNotBlank() } ?: preview.path
    val hasPrev = preview.hasPrev
    val hasNext = preview.hasNext
    val bmp = remember(preview.path, isVideo) {
        if (isVideo) null else loadImageBitmapAnyFormat(preview.path) ?: loadBitmapFromFile(preview.path)
    }
    val videoPoster by produceState<ImageBitmap?>(initialValue = null, videoPath, isVideo) {
        value = if (isVideo && videoPath.isNotBlank()) {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                loadVideoPosterFrame(videoPath)
            }
        } else null
    }
    val focusRequester = remember { FocusRequester() }
    val close = { repository.cmd("closeImagePreview") }

    var zoom by remember(preview.messageId, preview.path) { mutableStateOf(1f) }
    var pan by remember(preview.messageId, preview.path) { mutableStateOf(Offset.Zero) }
    var isScrubbing by remember(preview.messageId) { mutableStateOf(false) }
    var scrubFraction by remember(preview.messageId) { mutableStateOf(0f) }

    val togglePlay: () -> Unit = {
        if (videoPath.isNotBlank()) {
            repository.cmd("playVideo") {
                put("message", preview.messageId)
                put("path", videoPath)
            }
        }
    }

    Dialog(
        onDismissRequest = close,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        LaunchedEffect(preview.messageId, preview.path) {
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
                            if (hasPrev) {
                                repository.cmd("viewerStep") { put("delta", -1) }
                                true
                            } else false
                        }
                        Key.DirectionRight -> {
                            if (hasNext) {
                                repository.cmd("viewerStep") { put("delta", 1) }
                                true
                            } else false
                        }
                        Key.Spacebar -> {
                            if (isVideo) {
                                togglePlay()
                                true
                            } else false
                        }
                        Key.Equals, Key.NumPadAdd -> {
                            if (!isVideo) {
                                zoom = (zoom * 1.25f).coerceIn(1f, 5f)
                                true
                            } else false
                        }
                        Key.Minus, Key.NumPadSubtract -> {
                            if (!isVideo) {
                                zoom = (zoom / 1.25f).coerceIn(1f, 5f)
                                if (zoom <= 1.01f) pan = Offset.Zero
                                true
                            } else false
                        }
                        Key.Zero, Key.NumPad0 -> {
                            if (!isVideo) {
                                zoom = 1f
                                pan = Offset.Zero
                                true
                            } else false
                        }
                        Key.Escape -> {
                            close()
                            true
                        }
                        else -> false
                    }
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = close,
                ),
        ) {
            // Side gutters keep Prev/Next arrows cleanly outside the photo/video frame (zero overlap).
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = 8.dp,
                        end = 8.dp,
                        top = 68.dp,
                        bottom = if (isVideo) 92.dp else 24.dp,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.width(84.dp).fillMaxHeight(),
                    contentAlignment = Alignment.Center,
                ) {
                    if (hasPrev) {
                        Box(
                            modifier = Modifier
                                .width(76.dp)
                                .height(220.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .clickable { repository.cmd("viewerStep") { put("delta", -1) } },
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f),
                                modifier = Modifier.size(48.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous", modifier = Modifier.size(28.dp))
                                }
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = 8.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = if (isVideo) togglePlay else ({}),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isVideo) {
                        val frame = if (activeVideo != null) (videoFrame ?: videoPoster) else videoPoster
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.Black),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (frame != null) {
                                Image(
                                    bitmap = frame,
                                    contentDescription = "Video",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                LoadingIndicator(color = Color.White, modifier = Modifier.size(36.dp))
                            }
                            if (activeVideo?.loading == true) {
                                LoadingIndicator(color = Color.White, modifier = Modifier.size(36.dp))
                            } else if (activeVideo?.playing != true) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.Black.copy(alpha = 0.6f),
                                    modifier = Modifier.size(64.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play video", tint = Color.White, modifier = Modifier.size(36.dp))
                                    }
                                }
                            }
                        }
                    } else if (bmp != null) {
                        ZoomableMediaImage(
                            bitmap = bmp,
                            contentDescription = "Preview",
                            zoom = zoom,
                            pan = pan,
                            onZoomChange = { z, p -> zoom = z; pan = p },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }

                Box(
                    modifier = Modifier.width(84.dp).fillMaxHeight(),
                    contentAlignment = Alignment.Center,
                ) {
                    if (hasNext) {
                        Box(
                            modifier = Modifier
                                .width(76.dp)
                                .height(220.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .clickable { repository.cmd("viewerStep") { put("delta", 1) } },
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f),
                                modifier = Modifier.size(48.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next", modifier = Modifier.size(28.dp))
                                }
                            }
                        }
                    }
                }
            }

            if (isVideo) {
                // Bottom floating video timeline and playback controls
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Black.copy(alpha = 0.74f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 28.dp, vertical = 20.dp)
                        .widthIn(max = 780.dp)
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                ) {
                    val total = activeVideo?.totalSecs ?: 0f
                    val liveFraction = if (total > 0f) ((activeVideo?.positionSecs ?: 0f) / total).coerceIn(0f, 1f) else 0f
                    val shownFraction = if (isScrubbing) scrubFraction else liveFraction
                    val shownSecs = if (isScrubbing) scrubFraction * total else (activeVideo?.positionSecs ?: 0f)
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ZapTooltip(if (activeVideo?.playing == true) "Pause (Space)" else "Play (Space)") {
                            IconButton(
                                onClick = togglePlay,
                                shapes = IconButtonDefaults.shapes(),
                                modifier = Modifier.size(38.dp),
                            ) {
                                Icon(
                                    if (activeVideo?.playing == true) AppIcons.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (activeVideo?.playing == true) "Pause" else "Play",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        Text(
                            formatDuration(shownSecs.toLong()),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                        Slider(
                            value = shownFraction,
                            onValueChange = { next ->
                                isScrubbing = true
                                scrubFraction = next.coerceIn(0f, 1f)
                            },
                            onValueChangeFinished = {
                                val target = scrubFraction.coerceIn(0f, 1f)
                                if (activeVideo != null && total > 0f) {
                                    repository.cmd("seekVideo") {
                                        put("message", activeVideo.messageId)
                                        put("fraction", target)
                                    }
                                }
                                isScrubbing = false
                            },
                            enabled = activeVideo != null && total > 0f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = Color.White.copy(alpha = 0.28f),
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            formatDuration(total.toLong()),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.72f),
                        )
                        ZapTooltip(if (activeVideo?.muted == true) "Unmute" else "Mute") {
                            IconButton(
                                onClick = { repository.cmd("toggleVideoSound") },
                                shapes = IconButtonDefaults.shapes(),
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(
                                    if (activeVideo?.muted == true) AppIcons.VolumeOff else AppIcons.VolumeUp,
                                    contentDescription = if (activeVideo?.muted == true) "Unmute" else "Mute",
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                        ZapTooltip("Playback speed") {
                            TextButton(
                                onClick = { repository.cmd("cycleVideoSpeed") },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                modifier = Modifier.height(32.dp),
                            ) {
                                val spd = activeVideo?.speed ?: 1f
                                val label = if (spd == spd.toInt().toFloat()) "${spd.toInt()}x" else "${spd}x"
                                Text(label, style = MaterialTheme.typography.labelMediumEmphasized, color = Color.White)
                            }
                        }
                    }
                }
            }

            // Plain Box guarantees Alignment.TopEnd is respected instead of TooltipBox defaulting to TopStart.
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(20.dp),
            ) {
                ZapTooltip(text = "Close (Esc)", below = true) {
                    FilledTonalIconButton(
                        onClick = close,
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StickerPreviewOverlay(path: String, repository: ZapRepository) {
    val bmp = remember(path) { loadBitmapFromFile(path) }
    Dialog(onDismissRequest = { repository.cmd("closeStickerPreview") }) {
        Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (bmp != null) {
                    Image(bmp, contentDescription = "Sticker", contentScale = ContentScale.Fit, modifier = Modifier.size(220.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledTonalButton(
                        onClick = { repository.cmd("saveSticker") { put("path", path) } },
                        shapes = ButtonDefaults.shapes(),
                    ) {
                        Icon(AppIcons.Sticker, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save favorite")
                    }
                    TextButton(
                        onClick = { repository.cmd("closeStickerPreview") },
                        shapes = ButtonDefaults.shapes(),
                    ) { Text("Close") }
                }
            }
        }
    }
}

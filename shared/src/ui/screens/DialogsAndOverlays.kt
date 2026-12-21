package id.andreasmlbngaol.zap_a.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import id.andreasmlbngaol.zap_a.data.ZapRepository
import id.andreasmlbngaol.zap_a.data.ZapSnapshot
import id.andreasmlbngaol.zap_a.ui.components.AppIcons
import id.andreasmlbngaol.zap_a.ui.components.ZapAvatar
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
            ZapAlertDialog(
                onDismissRequest = close,
                title = if (state.hasChatLockCode) "Unlock locked chats" else "Create chat lock code",
                text = {
                    OutlinedTextField(
                        code,
                        { code = it },
                        label = { Text("Secret code") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
                confirmButton = {
                    Button(
                        enabled = code.isNotBlank(),
                        shapes = ButtonDefaults.shapes(),
                        onClick = {
                            if (state.hasChatLockCode) repository.cmd("unlockLockedFolder") { put("code", code) }
                            else repository.cmd("createChatLockCode") { put("code", code) }
                        },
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ImagePreviewOverlay(path: String, repository: ZapRepository) {
    val bmp = remember(path) { loadImageBitmapAnyFormat(path) ?: loadBitmapFromFile(path) }
    val focusRequester = remember { FocusRequester() }
    val close = { repository.cmd("closeImagePreview") }
    Dialog(
        onDismissRequest = close,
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
                .background(Color.Black.copy(alpha = 0.88f))
                .focusRequester(focusRequester)
                .focusable()
                .onPreviewKeyEvent { ev ->
                    if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (ev.key) {
                        Key.DirectionLeft -> {
                            repository.cmd("viewerStep") { put("delta", -1) }
                            true
                        }
                        Key.DirectionRight -> {
                            repository.cmd("viewerStep") { put("delta", 1) }
                            true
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
            if (bmp != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(0.76f)
                        .fillMaxHeight(0.84f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(bmp, contentDescription = "Preview", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                }
            }
            FilledTonalIconButton(
                onClick = close,
                shapes = IconButtonDefaults.shapes(),
                modifier = Modifier.align(Alignment.TopEnd).padding(20.dp),
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close")
            }
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 12.dp)
                    .width(96.dp)
                    .height(280.dp)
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
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp)
                    .width(96.dp)
                    .height(280.dp)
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

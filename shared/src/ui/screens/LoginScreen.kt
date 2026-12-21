package id.andreasmlbngaol.zap_a.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.andreasmlbngaol.zap_a.data.LinkStatusDto
import id.andreasmlbngaol.zap_a.data.ZapRepository
import id.andreasmlbngaol.zap_a.data.ZapSnapshot
import id.andreasmlbngaol.zap_a.ui.components.AppIcons
import id.andreasmlbngaol.zap_a.ui.components.ThemeToggleButton
import id.andreasmlbngaol.zap_a.ui.components.ZapBrandMark
import id.andreasmlbngaol.zap_a.ui.components.expressiveToggleColors
import id.andreasmlbngaol.zap_a.ui.theme.AccentRose
import id.andreasmlbngaol.zap_a.ui.theme.ThemeMode
import kotlinx.serialization.json.put

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LoginScreen(
    state: ZapSnapshot,
    repository: ZapRepository,
    themeMode: ThemeMode,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var usePhoneCode by remember { mutableStateOf(false) }
    var phoneInput by remember { mutableStateOf("") }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
        ) {
            // Subtle expressive background pill matching AGent's PairingScreen.
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 56.dp, y = (-32).dp)
                    .size(210.dp, 320.dp)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin.Center
                        rotationZ = 34f
                    }
                    .background(
                        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                        CircleShape,
                    ),
            )

            ThemeToggleButton(
                themeMode = themeMode,
                onToggle = onToggleTheme,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp),
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            ZapBrandMark(size = 54.dp)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (state.addingAccount) "Add account" else "ZapA",
                                    style = MaterialTheme.typography.headlineSmallEmphasized,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = if (state.addingAccount) "Link another WhatsApp account" else "Link this device with your phone",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                when (val link = state.linkStatus) {
                    is LinkStatusDto.Starting, LinkStatusDto.Connecting -> {
                        Box(
                            modifier = Modifier.size(220.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                LoadingIndicator(modifier = Modifier.size(48.dp))
                                Text(
                                    text = if (link is LinkStatusDto.Connecting) "Connecting to WhatsApp…" else "Starting secure engine…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    is LinkStatusDto.Unlinked -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                        ) {
                            ToggleButton(
                                checked = !usePhoneCode,
                                onCheckedChange = { if (it) usePhoneCode = false },
                                shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
                                colors = expressiveToggleColors(),
                                modifier = Modifier.weight(1f).height(42.dp),
                            ) {
                                Icon(AppIcons.QrCode, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("QR code", style = MaterialTheme.typography.labelLarge)
                            }
                            ToggleButton(
                                checked = usePhoneCode,
                                onCheckedChange = { if (it) usePhoneCode = true },
                                shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
                                colors = expressiveToggleColors(),
                                modifier = Modifier.weight(1f).height(42.dp),
                            ) {
                                Icon(AppIcons.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Phone number", style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        AnimatedContent(
                            targetState = usePhoneCode,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "loginMethod",
                        ) { phoneMode ->
                            if (!phoneMode) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Surface(
                                        shape = MaterialTheme.shapes.extraLarge,
                                        color = Color.White,
                                        modifier = Modifier.size(236.dp),
                                    ) {
                                        if (link.qrWidth > 0 && !link.qrBits.isNullOrEmpty()) {
                                            QrMatrixCanvas(
                                                width = link.qrWidth,
                                                bits = link.qrBits,
                                                modifier = Modifier.fillMaxSize().padding(16.dp),
                                            )
                                        } else {
                                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                LoadingIndicator(modifier = Modifier.size(36.dp))
                                            }
                                        }
                                    }
                                    Surface(
                                        shape = MaterialTheme.shapes.large,
                                        color = MaterialTheme.colorScheme.surfaceContainer,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = "WhatsApp → Settings → Linked devices → Link a device",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(12.dp),
                                        )
                                    }
                                }
                            } else {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    OutlinedTextField(
                                        value = phoneInput,
                                        onValueChange = { phoneInput = it },
                                        label = { Text("Phone number with country code") },
                                        placeholder = { Text("+62 812 3456 7890") },
                                        singleLine = true,
                                        shape = MaterialTheme.shapes.large,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Phone,
                                            imeAction = ImeAction.Done,
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onDone = {
                                                if (phoneInput.isNotBlank()) {
                                                    repository.cmd("pairWithPhone") { put("phone", phoneInput.trim()) }
                                                }
                                            },
                                        ),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    Button(
                                        onClick = {
                                            if (phoneInput.isNotBlank()) {
                                                repository.cmd("pairWithPhone") { put("phone", phoneInput.trim()) }
                                            }
                                        },
                                        enabled = phoneInput.isNotBlank(),
                                        shapes = ButtonDefaults.shapes(),
                                        modifier = Modifier.fillMaxWidth().height(56.dp),
                                    ) {
                                        Text("Get pairing code", style = MaterialTheme.typography.titleMedium)
                                    }
                                    if (!link.pairCode.isNullOrBlank()) {
                                        Surface(
                                            shape = MaterialTheme.shapes.large,
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Text(
                                                    text = "Enter this code on your phone",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                )
                                                Text(
                                                    text = link.pairCode,
                                                    style = MaterialTheme.typography.headlineMediumEmphasized.copy(
                                                        fontFamily = FontFamily.Monospace,
                                                        letterSpacing = 4.sp,
                                                    ),
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is LinkStatusDto.Disconnected -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                AppIcons.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(36.dp),
                            )
                            Text(
                                text = "Disconnected: ${link.reason.ifBlank { "Reconnecting…" }}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            FilledTonalButton(
                                onClick = { repository.cmd("reconnect") },
                                shapes = ButtonDefaults.shapes(),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Reconnect")
                            }
                        }
                    }

                    is LinkStatusDto.LoggedOut -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = "This device was logged out from your phone.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            Button(
                                onClick = { repository.cmd("reconnect") },
                                shapes = ButtonDefaults.shapes(),
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text("Link again")
                            }
                        }
                    }

                    is LinkStatusDto.Failed -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                AppIcons.ErrorOutline,
                                contentDescription = null,
                                tint = AccentRose,
                                modifier = Modifier.size(36.dp),
                            )
                            Text(
                                text = link.reason.ifBlank { "Could not connect to WhatsApp." },
                                style = MaterialTheme.typography.bodyMedium,
                                color = AccentRose,
                                textAlign = TextAlign.Center,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                FilledTonalButton(
                                    onClick = { repository.cmd("reconnect") },
                                    shapes = ButtonDefaults.shapes(),
                                ) {
                                    Text("Retry")
                                }
                                OutlinedButton(
                                    onClick = { repository.cmd("showDialog") { put("kind", "confirmStartOver") } },
                                    shapes = ButtonDefaults.shapes(),
                                ) {
                                    Text("Start over")
                                }
                            }
                        }
                    }

                    LinkStatusDto.Connected -> Unit
                }

                if (state.addingAccount) {
                    TextButton(
                        onClick = { repository.cmd("cancelAddAccount") },
                        shapes = ButtonDefaults.shapes(),
                    ) {
                        Text("Cancel")
                    }
                }
            }
        }
            }
        }
    }
}

@Composable
private fun QrMatrixCanvas(
    width: Int,
    bits: String,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.clip(RoundedCornerShape(4.dp))) {
        val quiet = 2
        val total = width + quiet * 2
        val module = minOf(size.width, size.height) / total.toFloat()
        val ox = (size.width - module * total) / 2f
        val oy = (size.height - module * total) / 2f
        drawRect(Color.White)
        val limit = minOf(bits.length, width * width)
        for (y in 0 until width) {
            var x = 0
            while (x < width) {
                val idx = y * width + x
                if (idx >= limit || bits[idx] != '1') {
                    x++
                    continue
                }
                val start = x
                while (x < width && (y * width + x) < limit && bits[y * width + x] == '1') {
                    x++
                }
                drawRect(
                    color = Color(0xFF0F1512),
                    topLeft = Offset(ox + (start + quiet) * module, oy + (y + quiet) * module),
                    size = Size((x - start) * module + 0.4f, module + 0.4f),
                )
            }
        }
    }
}

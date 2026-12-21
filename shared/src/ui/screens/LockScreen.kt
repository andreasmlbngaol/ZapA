package id.andreasmlbngaol.zap_a.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.andreasmlbngaol.zap_a.data.ZapRepository
import id.andreasmlbngaol.zap_a.data.ZapSnapshot
import id.andreasmlbngaol.zap_a.ui.components.AppIcons
import id.andreasmlbngaol.zap_a.ui.theme.AccentRose
import kotlinx.serialization.json.put

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppLockScreen(
    state: ZapSnapshot,
    repository: ZapRepository,
    modifier: Modifier = Modifier,
) {
    var password by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var confirmForgot by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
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
                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f),
                    CircleShape,
                ),
        )
        Surface(
            modifier = Modifier.widthIn(max = 420.dp).padding(24.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(56.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
                Text(
                    text = "ZapA is locked",
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                )
                Text(
                    text = "Enter your app lock password to view your chats.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    isError = state.appLockWrong,
                    supportingText = if (state.appLockWrong) {
                        { Text("Wrong password. Please try again.", color = AccentRose) }
                    } else null,
                    visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(
                            onClick = { visible = !visible },
                            shapes = IconButtonDefaults.shapes(),
                        ) {
                            Icon(
                                if (visible) AppIcons.EyeOff else AppIcons.Eye,
                                contentDescription = if (visible) "Hide password" else "Show password",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    },
                    shape = MaterialTheme.shapes.large,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (password.isNotEmpty()) {
                                repository.cmd("unlockApp") { put("password", password) }
                            }
                        },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = {
                        if (password.isNotEmpty()) {
                            repository.cmd("unlockApp") { put("password", password) }
                        }
                    },
                    enabled = password.isNotEmpty(),
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) {
                    Text("Unlock", style = MaterialTheme.typography.titleSmall)
                }
                if (!confirmForgot) {
                    TextButton(
                        onClick = { confirmForgot = true },
                        shapes = ButtonDefaults.shapes(),
                    ) {
                        Text("Forgot password?")
                    }
                } else {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Forgetting the password requires unlinking this device and re-linking with your phone.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(
                                    onClick = { confirmForgot = false },
                                    shapes = ButtonDefaults.shapes(),
                                ) { Text("Cancel") }
                                Button(
                                    onClick = { repository.cmd("unlinkLockedApp") },
                                    shapes = ButtonDefaults.shapes(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error,
                                        contentColor = MaterialTheme.colorScheme.onError,
                                    ),
                                ) {
                                    Text("Unlink")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

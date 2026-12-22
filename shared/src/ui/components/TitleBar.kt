package id.andreasmlbngaol.zap_a.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowScope
import id.andreasmlbngaol.zap_a.data.LinkStatusDto
import id.andreasmlbngaol.zap_a.data.ZapSnapshot
import id.andreasmlbngaol.zap_a.ui.theme.AccentAmber
import id.andreasmlbngaol.zap_a.ui.theme.AccentEmerald
import id.andreasmlbngaol.zap_a.ui.theme.AccentRose
import id.andreasmlbngaol.zap_a.ui.theme.ThemeMode

/**
 * Minimal seamless M3 Expressive window drag strip matching AGent's frameless canvas aesthetic:
 * sits gently on `background` with soft tonal pill controls and no heavy chrome bar.
 */
@Composable
fun WindowScope.ZapTitleBar(
    state: ZapSnapshot,
    themeMode: ThemeMode,
    isMaximized: Boolean,
    onToggleTheme: () -> Unit,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val nativeDragModifier = Modifier.pointerInput(window) {
        var pressPos: Offset? = null
        var dragStarted = false
        var lastPressMs = 0L
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull() ?: continue
                when (event.type) {
                    PointerEventType.Press -> if (event.buttons.isPrimaryPressed) {
                        val now = System.currentTimeMillis()
                        if (now - lastPressMs in 40L..340L) {
                            lastPressMs = 0L
                            pressPos = null
                            dragStarted = false
                            onToggleMaximize()
                        } else {
                            lastPressMs = now
                            pressPos = change.position
                            dragStarted = false
                        }
                    }
                    PointerEventType.Move -> {
                        val start = pressPos
                        if (start != null && !dragStarted && event.buttons.isPrimaryPressed) {
                            val dx = change.position.x - start.x
                            val dy = change.position.y - start.y
                            if (dx * dx + dy * dy >= 9f) {
                                dragStarted = true
                                pressPos = null
                                startNativeWindowMove(window)
                            }
                        }
                    }
                    PointerEventType.Release -> {
                        pressPos = null
                        dragStarted = false
                    }
                    else -> {}
                }
            }
        }
    }

    val titleBarContent: @Composable (Modifier) -> Unit = { dragModifier ->
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(44.dp)
                .background(MaterialTheme.colorScheme.background)
                .padding(start = 16.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(dragModifier),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = if (state.demo) "ZapA · Demo" else "ZapA",
                    style = MaterialTheme.typography.titleSmallEmphasized,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                val dotColor = when {
                    state.demo -> AccentEmerald
                    state.syncing -> AccentAmber
                    state.linkStatus is LinkStatusDto.Connected -> AccentEmerald
                    state.linkStatus is LinkStatusDto.Connecting -> AccentAmber
                    state.linkStatus is LinkStatusDto.Disconnected -> AccentRose
                    state.linkStatus is LinkStatusDto.Failed -> AccentRose
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )

                Spacer(Modifier.weight(1f))
            }

            WindowCaptionButton(AppIcons.Minimize, "Minimize", onClick = onMinimize)
            WindowCaptionButton(
                if (isMaximized) AppIcons.Restore else AppIcons.Maximize,
                if (isMaximized) "Restore" else "Maximize",
                onClick = onToggleMaximize,
            )
            WindowCaptionButton(
                Icons.Rounded.Close,
                "Close",
                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                onClick = onClose,
            )
        }
    }

    if (supportsNativeWindowMove()) {
        titleBarContent(nativeDragModifier)
    } else {
        WindowDraggableArea(modifier = modifier.fillMaxWidth()) {
            titleBarContent(Modifier)
        }
    }
}

@Composable
private fun WindowCaptionButton(
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color = Color.Transparent,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    onClick: () -> Unit,
) {
    ZapTooltip(text = contentDescription, below = true) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(10.dp),
            color = containerColor,
            modifier = Modifier.size(width = 40.dp, height = 32.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = contentColor,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

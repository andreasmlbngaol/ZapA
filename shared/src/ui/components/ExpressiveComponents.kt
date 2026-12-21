package id.andreasmlbngaol.zap_a.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.andreasmlbngaol.zap_a.ui.theme.AccentWhatsApp
import id.andreasmlbngaol.zap_a.ui.theme.FontScalePreset
import id.andreasmlbngaol.zap_a.ui.theme.ThemeMode
import org.jetbrains.skia.Image as SkiaImage
import java.io.File
import java.util.Base64
import java.util.concurrent.ConcurrentHashMap
import androidx.compose.foundation.Image
import id.andreasmlbngaol.zap_a.resources.Res
import id.andreasmlbngaol.zap_a.resources.zapa_app_icon
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun expressiveToggleColors() = ToggleButtonDefaults.colors(
    containerColor = MaterialTheme.colorScheme.secondaryContainer,
    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    checkedContainerColor = MaterialTheme.colorScheme.primary,
    checkedContentColor = MaterialTheme.colorScheme.onPrimary,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZapTooltip(
    text: String,
    below: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (text.isBlank()) {
        content()
        return
    }
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
            positioning = if (below) TooltipAnchorPosition.Below else TooltipAnchorPosition.Above,
            spacingBetweenTooltipAndAnchor = 6.dp,
        ),
        tooltip = {
            PlainTooltip(
                shape = RoundedCornerShape(10.dp),
                containerColor = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            ) {
                Text(text, style = MaterialTheme.typography.labelSmall)
            }
        },
        state = rememberTooltipState(),
        modifier = modifier,
        content = content,
    )
}

@Composable
fun ZapBrandMark(
    size: Dp = 44.dp,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    iconTint: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(Res.drawable.zapa_app_icon),
        contentDescription = "ZapA",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.225f)),
    )
}

/**
 * Rounded tonal island container matching AGent's M3 Expressive sidebar architecture:
 * groups are separated by tonal contrast and whitespace, never hard line dividers.
 */
@Composable
fun NavSectionCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(10.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            horizontalAlignment = horizontalAlignment,
            verticalArrangement = verticalArrangement,
            content = content,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ThemeToggleButton(
    themeMode: ThemeMode,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledTonalIconButton(
        onClick = onToggle,
        shapes = IconButtonDefaults.shapes(),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        modifier = modifier.size(38.dp),
    ) {
        AnimatedContent(
            targetState = themeMode,
            transitionSpec = {
                (fadeIn(tween(200)) + scaleIn(tween(200), initialScale = 0.82f)) togetherWith
                    (fadeOut(tween(160)) + scaleOut(tween(160), targetScale = 0.82f))
            },
            label = "zapThemeIcon",
        ) { mode ->
            val (icon, desc) = when (mode) {
                ThemeMode.LIGHT -> AppIcons.LightMode to "Theme: Light"
                ThemeMode.DARK -> AppIcons.DarkMode to "Theme: Dark"
                ThemeMode.SYSTEM -> AppIcons.BrightnessAuto to "Theme: System"
            }
            Icon(icon, contentDescription = desc, modifier = Modifier.size(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ConnectedThemeGroup(
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = ThemeMode.entries
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        items.forEachIndexed { index, mode ->
            ToggleButton(
                checked = mode == selected,
                onCheckedChange = { checked -> if (checked) onSelect(mode) },
                shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    items.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                colors = expressiveToggleColors(),
                modifier = Modifier.weight(1f).height(42.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
            ) {
                Text(
                    text = mode.label,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ConnectedFontScaleGroup(
    selected: FontScalePreset,
    onSelect: (FontScalePreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = FontScalePreset.entries
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        items.forEachIndexed { index, preset ->
            ToggleButton(
                checked = preset == selected,
                onCheckedChange = { checked -> if (checked) onSelect(preset) },
                shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    items.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                colors = expressiveToggleColors(),
                modifier = Modifier.weight(1f).height(40.dp),
                contentPadding = PaddingValues(horizontal = 4.dp),
            ) {
                Text(
                    text = preset.label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private val avatarPalette = listOf(
    Color(0xFF1D6A54),
    Color(0xFF2D6A4F),
    Color(0xFF2E6F7E),
    Color(0xFF3E6374),
    Color(0xFF4C6359),
    Color(0xFF6B5B7B),
    Color(0xFF7D5A50),
    Color(0xFF3B7A57),
)

private val imageCache = ConcurrentHashMap<String, ImageBitmap>()

fun loadBitmapFromFile(path: String?): ImageBitmap? {
    if (path.isNullOrBlank()) return null
    imageCache[path]?.let { return it }
    val file = File(path)
    if (!file.isFile) return null
    return runCatching {
        val bytes = file.readBytes()
        val bitmap = SkiaImage.makeFromEncoded(bytes).toComposeImageBitmap()
        if (imageCache.size > 400) {
            imageCache.clear()
        }
        imageCache[path] = bitmap
        bitmap
    }.getOrNull()
}

fun decodeBase64Bitmap(key: String, b64: String?): ImageBitmap? {
    if (b64.isNullOrBlank()) return null
    val cacheKey = "b64:$key:${b64.hashCode()}"
    imageCache[cacheKey]?.let { return it }
    return runCatching {
        val bytes = Base64.getDecoder().decode(b64)
        val bitmap = SkiaImage.makeFromEncoded(bytes).toComposeImageBitmap()
        if (imageCache.size > 400) {
            imageCache.clear()
        }
        imageCache[cacheKey] = bitmap
        bitmap
    }.getOrNull()
}

@Composable
fun ZapAvatar(
    name: String,
    id: String,
    avatarPath: String? = null,
    size: Dp = 42.dp,
    isGroup: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val bitmap = remember(avatarPath) { loadBitmapFromFile(avatarPath) }
    val initials = remember(name) {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        when {
            parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "?"
        }
    }
    val tint = remember(id) {
        val idx = (id.hashCode() and Int.MAX_VALUE) % avatarPalette.size
        avatarPalette[idx]
    }
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(if (bitmap != null) MaterialTheme.colorScheme.surfaceContainerHighest else tint.copy(alpha = 0.88f))
            .then(clickMod),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else if (isGroup && initials == "?") {
            Icon(
                imageVector = AppIcons.Groups,
                contentDescription = name,
                tint = Color.White,
                modifier = Modifier.size(size * 0.5f),
            )
        } else {
            Text(
                text = initials,
                color = Color.White,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (MaterialTheme.typography.titleSmall.fontSize * (size.value / 42f)).let {
                        if (size < 32.dp) MaterialTheme.typography.labelSmall.fontSize else it
                    },
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
fun UnreadBadge(
    count: Int,
    markedUnread: Boolean = false,
    muted: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val bg = if (muted) {
        MaterialTheme.colorScheme.surfaceContainerHighest
    } else {
        id.andreasmlbngaol.zap_a.ui.theme.LocalZapColors.current.unreadBadge
    }
    val fg = if (muted) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        id.andreasmlbngaol.zap_a.ui.theme.LocalZapColors.current.onUnreadBadge
    }
    if (count > 0) {
        Box(
            modifier = modifier
                .heightIn(min = 20.dp)
                .widthIn(min = 20.dp)
                .clip(CircleShape)
                .background(bg)
                .padding(horizontal = 6.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (count > 999) "999+" else count.toString(),
                color = fg,
                style = MaterialTheme.typography.labelSmallEmphasized,
                maxLines = 1,
            )
        }
    } else if (markedUnread) {
        Box(
            modifier = modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(bg),
        )
    }
}

fun formatTimestamp(epochSeconds: Long): String {
    if (epochSeconds <= 0L) return ""
    val instant = java.time.Instant.ofEpochSecond(epochSeconds)
    val zone = java.time.ZoneId.systemDefault()
    val zdt = instant.atZone(zone)
    val now = java.time.ZonedDateTime.now(zone)
    return when {
        zdt.toLocalDate() == now.toLocalDate() -> "%02d:%02d".format(zdt.hour, zdt.minute)
        zdt.toLocalDate() == now.toLocalDate().minusDays(1) -> "Yesterday"
        java.time.temporal.ChronoUnit.DAYS.between(zdt.toLocalDate(), now.toLocalDate()) < 7 ->
            zdt.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }.take(3)
        else -> "%02d/%02d/%02d".format(zdt.dayOfMonth, zdt.monthValue, zdt.year % 100)
    }
}

fun formatTimeOnly(epochSeconds: Long): String {
    if (epochSeconds <= 0L) return ""
    val zdt = java.time.Instant.ofEpochSecond(epochSeconds).atZone(java.time.ZoneId.systemDefault())
    return "%02d:%02d".format(zdt.hour, zdt.minute)
}

fun formatDuration(seconds: Long): String {
    val s = seconds.coerceAtLeast(0L)
    val h = s / 3600
    val m = (s % 3600) / 60
    val sec = s % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, sec) else "%d:%02d".format(m, sec)
}

fun formatBytes(bytes: Long): String = when {
    bytes >= 1_073_741_824L -> "%.1f GB".format(bytes / 1_073_741_824.0)
    bytes >= 1_048_576L -> "%.1f MB".format(bytes / 1_048_576.0)
    bytes >= 1024L -> "%.0f KB".format(bytes / 1024.0)
    else -> "$bytes B"
}

fun parseHexColor(hex: String, fallback: Color = Color(0xFF1D6A54)): Color {
    val clean = hex.trim().removePrefix("#")
    val parsed = clean.toLongOrNull(16) ?: return fallback
    return when (clean.length) {
        6 -> Color(0xFF000000L or parsed)
        8 -> Color(parsed)
        else -> fallback
    }
}

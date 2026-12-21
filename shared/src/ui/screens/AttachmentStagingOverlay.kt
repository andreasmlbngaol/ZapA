package id.andreasmlbngaol.zap_a.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import id.andreasmlbngaol.zap_a.data.OpenChatDto
import id.andreasmlbngaol.zap_a.data.ZapRepository
import id.andreasmlbngaol.zap_a.pickFilesDialog
import id.andreasmlbngaol.zap_a.ui.components.AppIcons
import id.andreasmlbngaol.zap_a.ui.components.ZapTooltip
import id.andreasmlbngaol.zap_a.ui.components.formatBytes
import id.andreasmlbngaol.zap_a.ui.components.formatDuration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.put
import java.awt.Cursor
import java.awt.geom.AffineTransform
import java.awt.image.AffineTransformOp
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.abs

private data class LocalImageEdit(
    val rotations: Int = 0,
    val cropLeft: Float = 0f,
    val cropTop: Float = 0f,
    val cropRight: Float = 1f,
    val cropBottom: Float = 1f,
) {
    val isEdited: Boolean
        get() = (rotations % 4) != 0 || cropLeft > 0.005f || cropTop > 0.005f || cropRight < 0.995f || cropBottom < 0.995f
}

private enum class CropDragMode {
    NONE,
    MOVE,
    TOP_LEFT,
    TOP_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_RIGHT,
    LEFT,
    RIGHT,
    TOP,
    BOTTOM,
}

private fun rotateBufferedImage(src: BufferedImage, quarterTurns: Int): BufferedImage {
    val turns = ((quarterTurns % 4) + 4) % 4
    if (turns == 0) return src
    var img = src
    repeat(turns) {
        val w = img.width
        val h = img.height
        val rotated = BufferedImage(h, w, BufferedImage.TYPE_INT_ARGB)
        val g = rotated.createGraphics()
        val tx = AffineTransform()
        tx.translate(h.toDouble(), 0.0)
        tx.rotate(Math.PI / 2.0)
        g.drawImage(img, AffineTransformOp(tx, AffineTransformOp.TYPE_BILINEAR), 0, 0)
        g.dispose()
        img = rotated
    }
    return img
}

private fun applyEditToBufferedImage(src: BufferedImage, edit: LocalImageEdit): BufferedImage {
    val rotated = rotateBufferedImage(src, edit.rotations)
    val x0 = (edit.cropLeft.coerceIn(0f, 0.98f) * rotated.width).toInt()
    val y0 = (edit.cropTop.coerceIn(0f, 0.98f) * rotated.height).toInt()
    val x1 = (edit.cropRight.coerceIn(0.02f, 1f) * rotated.width).toInt().coerceAtLeast(x0 + 1)
    val y1 = (edit.cropBottom.coerceIn(0.02f, 1f) * rotated.height).toInt().coerceAtLeast(y0 + 1)
    val w = (x1 - x0).coerceAtMost(rotated.width - x0).coerceAtLeast(1)
    val h = (y1 - y0).coerceAtMost(rotated.height - y0).coerceAtLeast(1)
    return rotated.getSubimage(x0, y0, w, h)
}

private fun bufferedToCompose(img: BufferedImage): ImageBitmap {
    val baos = ByteArrayOutputStream()
    ImageIO.write(img, "png", baos)
    return org.jetbrains.skia.Image.makeFromEncoded(baos.toByteArray()).toComposeImageBitmap()
}

private fun isViewOnceSupportedPath(path: String?): Boolean {
    val ext = path?.substringAfterLast('.', "")?.lowercase().orEmpty()
    return ext in setOf("jpg", "jpeg", "png", "webp")
}

private fun detectCropHitMode(
    pos: Offset,
    boxSize: IntSize,
    e: LocalImageEdit,
    hitRadiusPx: Float,
): CropDragMode {
    if (boxSize.width <= 0 || boxSize.height <= 0) return CropDragMode.NONE
    val l = e.cropLeft * boxSize.width
    val t = e.cropTop * boxSize.height
    val r = e.cropRight * boxSize.width
    val b = e.cropBottom * boxSize.height
    val midX = (l + r) / 2f
    val midY = (t + b) / 2f
    fun near(px: Float, py: Float) =
        abs(pos.x - px) <= hitRadiusPx && abs(pos.y - py) <= hitRadiusPx

    return when {
        near(r, b) -> CropDragMode.BOTTOM_RIGHT
        near(l, t) -> CropDragMode.TOP_LEFT
        near(r, t) -> CropDragMode.TOP_RIGHT
        near(l, b) -> CropDragMode.BOTTOM_LEFT
        near(r, midY) -> CropDragMode.RIGHT
        near(midX, b) -> CropDragMode.BOTTOM
        near(l, midY) -> CropDragMode.LEFT
        near(midX, t) -> CropDragMode.TOP
        pos.x in l..r && pos.y in t..b -> CropDragMode.MOVE
        else -> CropDragMode.NONE
    }
}

private fun cropCursorForMode(mode: CropDragMode): Int = when (mode) {
    CropDragMode.BOTTOM_RIGHT -> Cursor.SE_RESIZE_CURSOR
    CropDragMode.TOP_LEFT -> Cursor.NW_RESIZE_CURSOR
    CropDragMode.TOP_RIGHT -> Cursor.NE_RESIZE_CURSOR
    CropDragMode.BOTTOM_LEFT -> Cursor.SW_RESIZE_CURSOR
    CropDragMode.RIGHT -> Cursor.E_RESIZE_CURSOR
    CropDragMode.LEFT -> Cursor.W_RESIZE_CURSOR
    CropDragMode.BOTTOM -> Cursor.S_RESIZE_CURSOR
    CropDragMode.TOP -> Cursor.N_RESIZE_CURSOR
    CropDragMode.MOVE -> Cursor.MOVE_CURSOR
    CropDragMode.NONE -> Cursor.DEFAULT_CURSOR
}

private fun saveEditedTempPng(originalPath: String, edit: LocalImageEdit): String {
    if (!edit.isEdited) return originalPath
    return runCatching {
        val src = decodeBufferedViaSkia(originalPath) ?: return originalPath
        val out = applyEditToBufferedImage(src, edit)
        val dir = File(System.getProperty("java.io.tmpdir"), "zapa-edited").apply { mkdirs() }
        val target = File(dir, "edit-${System.currentTimeMillis()}-${originalPath.hashCode()}.png")
        ImageIO.write(out, "png", target)
        target.absolutePath
    }.getOrDefault(originalPath)
}

/**
 * Full WhatsApp-style staging modal shown whenever files are dropped or picked,
 * supporting icon-only Crop (move + resize handles), Rotate, Reset, View Once ("1"),
 * WEBP via Skia, video poster preview via ffmpeg, and per-file captions.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AttachmentStagingOverlay(
    open: OpenChatDto,
    repository: ZapRepository,
    modifier: Modifier = Modifier,
) {
    val items = open.pending
    if (items.isEmpty()) return

    var activeId by remember(items.map { it.id }) { mutableStateOf(items.first().id) }
    val activeIdx = items.indexOfFirst { it.id == activeId }.takeIf { it >= 0 } ?: 0
    val activeItem = items[activeIdx]

    val captions = remember(open.chat.id) { mutableStateMapOf<Long, String>() }
    val edits = remember(open.chat.id) { mutableStateMapOf<Long, LocalImageEdit>() }
    var cropMode by remember(activeItem.id) { mutableStateOf(false) }

    val activeEdit = edits[activeItem.id] ?: LocalImageEdit()
    val activeCaption = captions[activeItem.id].orEmpty()
    val activeIsVideo = isVideoFilePath(activeItem.path)

    val sourceBuffered by produceState<BufferedImage?>(initialValue = null, activeItem.path, activeItem.isImage) {
        value = if (activeItem.isImage && !activeItem.path.isNullOrBlank()) {
            withContext(Dispatchers.IO) { decodeBufferedViaSkia(activeItem.path) }
        } else null
    }
    val previewBitmap = remember(
        sourceBuffered,
        activeEdit.rotations,
        activeEdit.cropLeft,
        activeEdit.cropTop,
        activeEdit.cropRight,
        activeEdit.cropBottom,
        cropMode,
    ) {
        sourceBuffered?.let { src ->
            runCatching {
                val img = if (cropMode) rotateBufferedImage(src, activeEdit.rotations)
                else applyEditToBufferedImage(src, activeEdit)
                bufferedToCompose(img)
            }.getOrNull()
        }
    }

    val videoPoster by produceState<ImageBitmap?>(initialValue = null, activeItem.path, activeIsVideo) {
        value = if (activeIsVideo) withContext(Dispatchers.IO) { loadVideoPosterFrame(activeItem.path) } else null
    }
    val videoDuration by produceState<Long?>(initialValue = null, activeItem.path, activeIsVideo) {
        value = if (activeIsVideo) withContext(Dispatchers.IO) { probeVideoDurationSecs(activeItem.path) } else null
    }

    val sendAll: () -> Unit = {
        val chatId = open.chat.id
        val singleViewOnce = items.size == 1 && items[0].isImage && open.pendingViewOnce
        items.forEach { item ->
            val srcPath = item.path ?: return@forEach
            val edit = edits[item.id]
            val finalPath = if (item.isImage && edit != null && edit.isEdited) {
                saveEditedTempPng(srcPath, edit)
            } else {
                srcPath
            }
            val caption = captions[item.id]?.trim()?.takeIf { it.isNotEmpty() }
            repository.cmd("sendFileDirect") {
                put("chat", chatId)
                put("path", finalPath)
                if (caption != null) put("caption", caption)
                put("documents", !item.isImage && !isVideoFilePath(srcPath))
                put("viewOnce", singleViewOnce)
            }
        }
        captions.clear()
        edits.clear()
        repository.cmd("clearPending")
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.96f))
            .padding(20.dp),
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxSize(),
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Icon-only toolbar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ZapTooltip("Cancel") {
                        FilledTonalIconButton(
                            onClick = { repository.cmd("clearPending") },
                            shapes = IconButtonDefaults.shapes(),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cancel", modifier = Modifier.size(20.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeItem.name.ifBlank { "Attachment" },
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val fileSize = activeItem.path?.let { p -> File(p).takeIf(File::isFile)?.length() }
                        Text(
                            text = buildString {
                                append("To ${open.chat.name}")
                                if (fileSize != null) append(" · ${formatBytes(fileSize)}")
                                if (videoDuration != null) append(" · ${formatDuration(videoDuration!!)}")
                                if (items.size > 1) append(" · ${activeIdx + 1}/${items.size}")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }

                    if (activeItem.isImage && sourceBuffered != null) {
                        ZapTooltip(if (cropMode) "Done crop" else "Crop") {
                            FilledTonalIconButton(
                                onClick = { cropMode = !cropMode },
                                shapes = IconButtonDefaults.shapes(),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = if (cropMode) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = if (cropMode) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                ),
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(AppIcons.Crop, contentDescription = if (cropMode) "Done crop" else "Crop", modifier = Modifier.size(20.dp))
                            }
                        }
                        ZapTooltip("Rotate 90°") {
                            FilledTonalIconButton(
                                onClick = {
                                    edits[activeItem.id] = activeEdit.copy(
                                        rotations = (activeEdit.rotations + 1) % 4,
                                        cropLeft = 0f,
                                        cropTop = 0f,
                                        cropRight = 1f,
                                        cropBottom = 1f,
                                    )
                                },
                                shapes = IconButtonDefaults.shapes(),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                ),
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(AppIcons.RotateRight, contentDescription = "Rotate 90°", modifier = Modifier.size(20.dp))
                            }
                        }
                        if (activeEdit.isEdited) {
                            ZapTooltip("Reset edits") {
                                FilledTonalIconButton(
                                    onClick = {
                                        edits.remove(activeItem.id)
                                        cropMode = false
                                    },
                                    shapes = IconButtonDefaults.shapes(),
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                    ),
                                    modifier = Modifier.size(40.dp),
                                ) {
                                    Icon(AppIcons.Reset, contentDescription = "Reset edits", modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }

                // Main Preview Area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                    contentAlignment = Alignment.Center,
                ) {
                    when {
                        activeItem.isImage && previewBitmap != null -> {
                            ImagePreviewWithCrop(
                                bitmap = previewBitmap,
                                cropMode = cropMode,
                                edit = activeEdit,
                                onEditChange = { edits[activeItem.id] = it },
                            )
                        }

                        activeIsVideo && videoPoster != null -> {
                            Box(
                                modifier = Modifier.fillMaxSize().padding(20.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Image(
                                        bitmap = videoPoster!!,
                                        contentDescription = activeItem.name,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.clip(RoundedCornerShape(16.dp)),
                                    )
                                    FilledIconButton(
                                        onClick = { activeItem.path?.let(::openLocalFileWithSystem) },
                                        shapes = IconButtonDefaults.shapes(),
                                        colors = IconButtonDefaults.filledIconButtonColors(
                                            containerColor = Color.Black.copy(alpha = 0.62f),
                                            contentColor = Color.White,
                                        ),
                                        modifier = Modifier.size(64.dp),
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play video", modifier = Modifier.size(34.dp))
                                    }
                                    videoDuration?.let { secs ->
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color.Black.copy(alpha = 0.62f),
                                            modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
                                        ) {
                                            Text(
                                                text = formatDuration(secs),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            val size = activeItem.path?.let { p -> File(p).takeIf(File::isFile)?.length() }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(32.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.size(76.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            if (activeIsVideo) AppIcons.Videocam else AppIcons.Document,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(36.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = activeItem.name.ifBlank { "File" },
                                    style = MaterialTheme.typography.titleMediumEmphasized,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = buildString {
                                        append(if (activeIsVideo) "Video attachment" else "Document attachment")
                                        if (size != null) append(" · ${formatBytes(size)}")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                // Per-file caption + Send row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = activeCaption,
                        onValueChange = { captions[activeItem.id] = it },
                        placeholder = { Text("Add a caption for ${activeItem.name.ifBlank { "this file" }}…") },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    if (items.any { it.isImage }) {
                        val canViewOnce = items.size == 1 && isViewOnceSupportedPath(items[0].path)
                        ZapTooltip(if (canViewOnce) "View once" else "View once (single JPG/PNG/WEBP only)") {
                            FilledTonalIconButton(
                                onClick = {
                                    if (canViewOnce) {
                                        repository.cmd("setPendingViewOnce") { put("enabled", !open.pendingViewOnce) }
                                    }
                                },
                                enabled = canViewOnce,
                                shapes = IconButtonDefaults.shapes(),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = if (canViewOnce && open.pendingViewOnce) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                    contentColor = if (canViewOnce && open.pendingViewOnce) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                ),
                                modifier = Modifier.size(52.dp).alpha(if (canViewOnce) 1f else 0.45f),
                            ) {
                                Icon(
                                    AppIcons.ViewOnce,
                                    contentDescription = if (canViewOnce) "View once" else "View once (single JPG/PNG/WEBP only)",
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                    Button(
                        onClick = sendAll,
                        shapes = ButtonDefaults.shapes(),
                        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
                        modifier = Modifier.height(52.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (items.size > 1) "Send (${items.size})" else "Send")
                    }
                }

                // Thumbnail strip + Add more
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LazyRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        itemsIndexed(items, key = { _, it -> it.id }) { idx, item ->
                            val selected = item.id == activeItem.id
                            val isVid = isVideoFilePath(item.path)
                            val thumb by produceState<ImageBitmap?>(initialValue = null, item.path, item.isImage, isVid) {
                                value = withContext(Dispatchers.IO) {
                                    when {
                                        item.isImage -> loadImageBitmapAnyFormat(item.path)
                                        isVid -> loadVideoPosterFrame(item.path)
                                        else -> null
                                    }
                                }
                            }
                            Box(modifier = Modifier.size(58.dp)) {
                                Surface(
                                    onClick = { activeId = item.id },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (thumb != null) {
                                            Image(
                                                bitmap = thumb!!,
                                                contentDescription = item.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(if (selected) 3.dp else 0.dp)
                                                    .clip(RoundedCornerShape(11.dp)),
                                            )
                                            if (isVid) {
                                                Icon(
                                                    Icons.Rounded.PlayArrow,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            }
                                        } else {
                                            Icon(
                                                if (isVid) AppIcons.Videocam else AppIcons.Document,
                                                contentDescription = item.name,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }
                                    }
                                }
                                Surface(
                                    onClick = {
                                        repository.cmd("removePending") { put("index", idx) }
                                    },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    modifier = Modifier.align(Alignment.TopEnd).size(20.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Remove", modifier = Modifier.size(12.dp))
                                    }
                                }
                            }
                        }
                    }

                    ZapTooltip("Add more files") {
                        FilledTonalIconButton(
                            onClick = {
                                val picked = pickFilesDialog("Add more files")
                                if (picked.isNotEmpty()) repository.sendFiles(picked)
                            },
                            shapes = IconButtonDefaults.shapes(),
                            modifier = Modifier.size(50.dp),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add more files")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ImagePreviewWithCrop(
    bitmap: ImageBitmap,
    cropMode: Boolean,
    edit: LocalImageEdit,
    onEditChange: (LocalImageEdit) -> Unit,
) {
    val density = LocalDensity.current
    val hitRadiusPx = with(density) { 22.dp.toPx() }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    var dragMode by remember { mutableStateOf(CropDragMode.NONE) }
    var hoverCursor by remember { mutableStateOf(Cursor.DEFAULT_CURSOR) }
    val latestEdit by rememberUpdatedState(edit)
    val latestOnChange by rememberUpdatedState(onEditChange)

    val minFrac = 0.08f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .onSizeChanged { boxSize = it }
                .then(
                    if (cropMode) {
                        Modifier
                            .pointerHoverIcon(PointerIcon(Cursor.getPredefinedCursor(hoverCursor)))
                            .pointerInput(hitRadiusPx) {
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        when (event.type) {
                                            PointerEventType.Move -> {
                                                if (dragMode == CropDragMode.NONE) {
                                                    val pos = event.changes.firstOrNull()?.position ?: continue
                                                    hoverCursor = cropCursorForMode(
                                                        detectCropHitMode(pos, boxSize, latestEdit, hitRadiusPx),
                                                    )
                                                }
                                            }
                                            PointerEventType.Exit -> {
                                                if (dragMode == CropDragMode.NONE) {
                                                    hoverCursor = Cursor.DEFAULT_CURSOR
                                                }
                                            }
                                            else -> Unit
                                        }
                                    }
                                }
                            }
                            .pointerInput(hitRadiusPx) {
                                detectDragGestures(
                                    onDragStart = { start ->
                                        dragMode = detectCropHitMode(start, boxSize, latestEdit, hitRadiusPx)
                                        hoverCursor = cropCursorForMode(dragMode)
                                    },
                                onDrag = { change, dragAmount ->
                                    if (boxSize.width <= 0 || boxSize.height <= 0 || dragMode == CropDragMode.NONE) {
                                        return@detectDragGestures
                                    }
                                    change.consume()
                                    val dx = dragAmount.x / boxSize.width
                                    val dy = dragAmount.y / boxSize.height
                                    val e = latestEdit
                                    val next = when (dragMode) {
                                        CropDragMode.MOVE -> {
                                            val w = e.cropRight - e.cropLeft
                                            val h = e.cropBottom - e.cropTop
                                            val nl = (e.cropLeft + dx).coerceIn(0f, 1f - w)
                                            val nt = (e.cropTop + dy).coerceIn(0f, 1f - h)
                                            e.copy(cropLeft = nl, cropTop = nt, cropRight = nl + w, cropBottom = nt + h)
                                        }
                                        CropDragMode.BOTTOM_RIGHT -> e.copy(
                                            cropRight = (e.cropRight + dx).coerceIn(e.cropLeft + minFrac, 1f),
                                            cropBottom = (e.cropBottom + dy).coerceIn(e.cropTop + minFrac, 1f),
                                        )
                                        CropDragMode.TOP_LEFT -> e.copy(
                                            cropLeft = (e.cropLeft + dx).coerceIn(0f, e.cropRight - minFrac),
                                            cropTop = (e.cropTop + dy).coerceIn(0f, e.cropBottom - minFrac),
                                        )
                                        CropDragMode.TOP_RIGHT -> e.copy(
                                            cropRight = (e.cropRight + dx).coerceIn(e.cropLeft + minFrac, 1f),
                                            cropTop = (e.cropTop + dy).coerceIn(0f, e.cropBottom - minFrac),
                                        )
                                        CropDragMode.BOTTOM_LEFT -> e.copy(
                                            cropLeft = (e.cropLeft + dx).coerceIn(0f, e.cropRight - minFrac),
                                            cropBottom = (e.cropBottom + dy).coerceIn(e.cropTop + minFrac, 1f),
                                        )
                                        CropDragMode.RIGHT -> e.copy(
                                            cropRight = (e.cropRight + dx).coerceIn(e.cropLeft + minFrac, 1f),
                                        )
                                        CropDragMode.BOTTOM -> e.copy(
                                            cropBottom = (e.cropBottom + dy).coerceIn(e.cropTop + minFrac, 1f),
                                        )
                                        CropDragMode.LEFT -> e.copy(
                                            cropLeft = (e.cropLeft + dx).coerceIn(0f, e.cropRight - minFrac),
                                        )
                                        CropDragMode.TOP -> e.copy(
                                            cropTop = (e.cropTop + dy).coerceIn(0f, e.cropBottom - minFrac),
                                        )
                                        CropDragMode.NONE -> e
                                    }
                                    latestOnChange(next)
                                },
                                onDragEnd = { dragMode = CropDragMode.NONE },
                                onDragCancel = { dragMode = CropDragMode.NONE },
                            )
                        }
                    } else Modifier,
                ),
        ) {
            Image(
                bitmap = bitmap,
                contentDescription = "Preview",
                contentScale = ContentScale.Fit,
                modifier = Modifier.clip(RoundedCornerShape(14.dp)),
            )

            if (cropMode) {
                val primary = MaterialTheme.colorScheme.primary
                Canvas(modifier = Modifier.matchParentSize()) {
                    val left = edit.cropLeft * size.width
                    val top = edit.cropTop * size.height
                    val right = edit.cropRight * size.width
                    val bottom = edit.cropBottom * size.height
                    val w = right - left
                    val h = bottom - top
                    val midX = (left + right) / 2f
                    val midY = (top + bottom) / 2f
                    val mask = Color.Black.copy(alpha = 0.48f)

                    // Dim outside region
                    drawRect(mask, Offset.Zero, Size(size.width, top))
                    drawRect(mask, Offset(0f, bottom), Size(size.width, size.height - bottom))
                    drawRect(mask, Offset(0f, top), Size(left, h))
                    drawRect(mask, Offset(right, top), Size(size.width - right, h))

                    // Subtle rule-of-thirds grid
                    val gridColor = Color.White.copy(alpha = 0.35f)
                    for (i in 1..2) {
                        val gx = left + w * (i / 3f)
                        val gy = top + h * (i / 3f)
                        drawLine(gridColor, Offset(gx, top), Offset(gx, bottom), strokeWidth = 1f)
                        drawLine(gridColor, Offset(left, gy), Offset(right, gy), strokeWidth = 1f)
                    }

                    // Frame border
                    drawRect(
                        color = Color.White.copy(alpha = 0.9f),
                        topLeft = Offset(left, top),
                        size = Size(w, h),
                        style = Stroke(width = 2f),
                    )

                    // Bold corner L-brackets
                    val arm = minOf(22f, w / 3f, h / 3f)
                    val thick = 5f
                    drawLine(primary, Offset(left, top), Offset(left + arm, top), thick, StrokeCap.Round)
                    drawLine(primary, Offset(left, top), Offset(left, top + arm), thick, StrokeCap.Round)
                    drawLine(primary, Offset(right, top), Offset(right - arm, top), thick, StrokeCap.Round)
                    drawLine(primary, Offset(right, top), Offset(right, top + arm), thick, StrokeCap.Round)
                    drawLine(primary, Offset(left, bottom), Offset(left + arm, bottom), thick, StrokeCap.Round)
                    drawLine(primary, Offset(left, bottom), Offset(left, bottom - arm), thick, StrokeCap.Round)
                    drawLine(primary, Offset(right, bottom), Offset(right - arm, bottom), thick, StrokeCap.Round)
                    drawLine(primary, Offset(right, bottom), Offset(right, bottom - arm), thick, StrokeCap.Round)

                    // Side center edge handles (right-middle for width, bottom-middle for height, plus left/top)
                    val edgeLen = minOf(28f, w / 2.5f, h / 2.5f)
                    drawLine(Color.White, Offset(right, midY - edgeLen / 2f), Offset(right, midY + edgeLen / 2f), 6f, StrokeCap.Round)
                    drawLine(Color.White, Offset(left, midY - edgeLen / 2f), Offset(left, midY + edgeLen / 2f), 6f, StrokeCap.Round)
                    drawLine(Color.White, Offset(midX - edgeLen / 2f, bottom), Offset(midX + edgeLen / 2f, bottom), 6f, StrokeCap.Round)
                    drawLine(Color.White, Offset(midX - edgeLen / 2f, top), Offset(midX + edgeLen / 2f, top), 6f, StrokeCap.Round)
                }
            }
        }
    }
}

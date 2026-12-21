package id.andreasmlbngaol.zap_a.ui.screens

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image as SkiaImage
import org.jetbrains.skia.ImageInfo
import java.awt.Desktop
import java.awt.image.BufferedImage
import java.io.File
import java.util.concurrent.ConcurrentHashMap

private val posterCache = ConcurrentHashMap<String, ImageBitmap>()
private val durationCache = ConcurrentHashMap<String, Long>()
private val noPosterSet = ConcurrentHashMap.newKeySet<String>()
private val anyImageCache = ConcurrentHashMap<String, ImageBitmap>()

fun isVideoFilePath(path: String?): Boolean {
    val ext = path?.substringAfterLast('.', "")?.lowercase().orEmpty()
    return ext in setOf("mp4", "mov", "mkv", "webm", "avi", "m4v")
}

/**
 * Decodes PNG, JPEG, WEBP, GIF, and BMP using Skia (Java ImageIO lacks WEBP).
 */
fun loadImageBitmapAnyFormat(path: String?): ImageBitmap? {
    if (path.isNullOrBlank()) return null
    anyImageCache[path]?.let { return it }
    val file = File(path)
    if (!file.isFile) return null
    return runCatching {
        val bytes = file.readBytes()
        val img = SkiaImage.makeFromEncoded(bytes).toComposeImageBitmap()
        if (anyImageCache.size > 300) anyImageCache.clear()
        anyImageCache[path] = img
        img
    }.getOrNull()
}

/**
 * Decodes any Skia-supported image (including WEBP) into a BufferedImage for crop/rotate export.
 */
fun decodeBufferedViaSkia(path: String): BufferedImage? {
    val file = File(path)
    if (!file.isFile) return null
    return runCatching {
        val bytes = file.readBytes()
        val skia = SkiaImage.makeFromEncoded(bytes)
        val w = skia.width
        val h = skia.height
        if (w <= 0 || h <= 0) return null
        val info = ImageInfo(w, h, ColorType.BGRA_8888, ColorAlphaType.UNPREMUL)
        val skiaBitmap = Bitmap()
        skiaBitmap.allocPixels(info)
        if (!skia.readPixels(skiaBitmap, 0, 0)) return null
        val pixels = skiaBitmap.readPixels(info, w * 4, 0, 0) ?: return null
        val buffered = BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB)
        val argb = IntArray(w * h)
        var pi = 0
        for (i in argb.indices) {
            val b = pixels[pi].toInt() and 0xFF
            val g = pixels[pi + 1].toInt() and 0xFF
            val r = pixels[pi + 2].toInt() and 0xFF
            val a = pixels[pi + 3].toInt() and 0xFF
            argb[i] = (a shl 24) or (r shl 16) or (g shl 8) or b
            pi += 4
        }
        buffered.setRGB(0, 0, w, h, argb, 0, w)
        buffered
    }.getOrNull()
}

/**
 * Extracts a poster frame for local video files via ffmpeg (cached in memory).
 */
fun loadVideoPosterFrame(path: String?): ImageBitmap? {
    if (path.isNullOrBlank()) return null
    posterCache[path]?.let { return it }
    if (noPosterSet.contains(path)) return null
    val file = File(path)
    if (!file.isFile) return null

    val bytes = extractFrameWithFfmpeg(file.absolutePath, "0.5")
        ?: extractFrameWithFfmpeg(file.absolutePath, "0")
    if (bytes == null || bytes.isEmpty()) {
        noPosterSet.add(path)
        return null
    }
    return runCatching {
        val img = SkiaImage.makeFromEncoded(bytes).toComposeImageBitmap()
        if (posterCache.size > 160) posterCache.clear()
        posterCache[path] = img
        img
    }.getOrNull()
}

private fun extractFrameWithFfmpeg(path: String, atSecond: String): ByteArray? = runCatching {
    val proc = ProcessBuilder(
        "ffmpeg",
        "-v", "error",
        "-ss", atSecond,
        "-i", path,
        "-frames:v", "1",
        "-vf", "scale='min(960,iw)':-2",
        "-f", "image2pipe",
        "-vcodec", "png",
        "-",
    ).redirectErrorStream(false).start()
    val data = proc.inputStream.readBytes()
    proc.waitFor()
    if (data.isNotEmpty() && proc.exitValue() == 0) data else null
}.getOrNull()

fun probeVideoDurationSecs(path: String?): Long? {
    if (path.isNullOrBlank()) return null
    durationCache[path]?.let { return it }
    val file = File(path)
    if (!file.isFile) return null
    return runCatching {
        val proc = ProcessBuilder(
            "ffprobe",
            "-v", "error",
            "-show_entries", "format=duration",
            "-of", "default=noprint_wrappers=1:nokey=1",
            file.absolutePath,
        ).redirectErrorStream(false).start()
        val text = proc.inputStream.bufferedReader().readText().trim()
        proc.waitFor()
        val secs = text.toDoubleOrNull()?.toLong()?.coerceAtLeast(0L)
        if (secs != null) durationCache[path] = secs
        secs
    }.getOrNull()
}

fun openLocalFileWithSystem(path: String) {
    val file = File(path)
    if (!file.exists()) return
    val opened = runCatching {
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            Desktop.getDesktop().open(file)
            true
        } else false
    }.getOrDefault(false)
    if (!opened) {
        val os = System.getProperty("os.name").lowercase()
        val cmd = when {
            os.contains("linux") -> listOf("xdg-open", file.absolutePath)
            os.contains("mac") -> listOf("open", file.absolutePath)
            else -> return
        }
        try {
            ProcessBuilder(cmd).start()
        } catch (_: Exception) {
        }
    }
}

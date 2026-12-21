package id.andreasmlbngaol.zap_a

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.ScrollbarStyle
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.awt.Desktop
import java.awt.FileDialog
import java.awt.Frame
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.net.URI
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

class JVMPlatform : Platform {
    override val name: String = "${System.getProperty("os.name")} · Java ${System.getProperty("java.version")}"
}

actual fun getPlatform(): Platform = JVMPlatform()

actual fun isWindowsPlatform(): Boolean =
    System.getProperty("os.name")?.lowercase()?.contains("win") == true

actual fun openExternalUrl(url: String): Boolean {
    val normalized = when {
        url.startsWith("http://") || url.startsWith("https://") || url.startsWith("mailto:") || url.startsWith("tel:") -> url
        else -> "https://$url"
    }
    return runCatching {
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            Desktop.getDesktop().browse(URI(normalized))
            true
        } else if (isWindowsPlatform()) {
            ProcessBuilder("cmd", "/c", "start", "", normalized).start()
            true
        } else {
            ProcessBuilder("xdg-open", normalized).start()
            true
        }
    }.getOrElse {
        runCatching {
            if (!isWindowsPlatform()) {
                ProcessBuilder("xdg-open", normalized).start()
                true
            } else {
                false
            }
        }.getOrDefault(false)
    }
}

actual fun copyTextToClipboard(text: String) {
    try {
        Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(text), null)
    } catch (_: Throwable) {
        // Ignore headless / unavailable clipboard errors.
    }
}

private fun jvmConfigDir(): Path {
    if (isWindowsPlatform()) {
        val appData = System.getenv("APPDATA")?.takeIf { it.isNotBlank() }
        if (appData != null) return Paths.get(appData, "ZapA")
    }
    val xdg = System.getenv("XDG_CONFIG_HOME")?.takeIf { it.isNotBlank() }
    val base = if (xdg != null) Paths.get(xdg) else Paths.get(System.getProperty("user.home"), ".config")
    return base.resolve("zapa")
}

private fun readPrefFile(name: String): String? = runCatching {
    val path = jvmConfigDir().resolve(name)
    if (Files.exists(path)) Files.readString(path).trim().takeIf { it.isNotEmpty() } else null
}.getOrNull()

private fun writePrefFile(name: String, value: String) {
    try {
        val dir = jvmConfigDir()
        Files.createDirectories(dir)
        Files.writeString(dir.resolve(name), value)
    } catch (_: Throwable) {
        // Ignore read-only config directories.
    }
}

actual fun loadThemeModePreference(): String? = readPrefFile("theme.txt")
actual fun saveThemeModePreference(value: String) = writePrefFile("theme.txt", value)

actual fun loadFontScalePreference(): String? = readPrefFile("font_scale.txt")
actual fun saveFontScalePreference(value: String) = writePrefFile("font_scale.txt", value)

actual fun pickFilesDialog(title: String, multiple: Boolean): List<String> {
    val dialog = FileDialog(null as Frame?, title, FileDialog.LOAD)
    dialog.isMultipleMode = multiple
    dialog.isVisible = true
    val files = dialog.files
    return if (!files.isNullOrEmpty()) {
        files.map { it.absolutePath }
    } else {
        val dir = dialog.directory
        val file = dialog.file
        if (dir != null && file != null) listOf(Paths.get(dir, file).toString()) else emptyList()
    }
}

@Composable
private fun themedScrollbarStyle(): ScrollbarStyle = ScrollbarStyle(
    minimalHeight = 28.dp,
    thickness = 6.dp,
    shape = CircleShape,
    hoverDurationMillis = 250,
    unhoverColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.36f),
    hoverColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.78f),
)

@Composable
actual fun PlatformLazyVerticalScrollbar(listState: LazyListState, modifier: Modifier) {
    VerticalScrollbar(
        adapter = rememberScrollbarAdapter(listState),
        style = themedScrollbarStyle(),
        modifier = modifier,
    )
}

@Composable
actual fun PlatformVerticalScrollbar(scrollState: ScrollState, modifier: Modifier) {
    VerticalScrollbar(
        adapter = rememberScrollbarAdapter(scrollState),
        style = themedScrollbarStyle(),
        modifier = modifier,
    )
}

package id.andreasmlbngaol.zap_a

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

expect fun isWindowsPlatform(): Boolean

expect fun openExternalUrl(url: String): Boolean

expect fun copyTextToClipboard(text: String)

expect fun loadThemeModePreference(): String?
expect fun saveThemeModePreference(value: String)

expect fun loadFontScalePreference(): String?
expect fun saveFontScalePreference(value: String)

expect fun pickFilesDialog(title: String, multiple: Boolean = true): List<String>

@Composable
expect fun PlatformLazyVerticalScrollbar(
    listState: LazyListState,
    modifier: Modifier = Modifier,
)

@Composable
expect fun PlatformVerticalScrollbar(
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
)

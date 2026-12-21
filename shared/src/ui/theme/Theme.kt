package id.andreasmlbngaol.zap_a.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalZapFontScale = compositionLocalOf { 1.0f }

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    fun next(): ThemeMode = when (this) {
        SYSTEM -> LIGHT
        LIGHT -> DARK
        DARK -> SYSTEM
    }

    companion object {
        fun fromName(raw: String?): ThemeMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: SYSTEM
    }
}

private const val THEME_TRANSITION_MILLIS = 420

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ZapTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit,
) {
    val target = if (darkTheme) ExpressiveDarkColors else ExpressiveLightColors
    val extTarget = if (darkTheme) DarkExtendedColors else LightExtendedColors
    CompositionLocalProvider(
        LocalZapFontScale provides fontScale,
        LocalZapColors provides animatedExtendedColors(extTarget, THEME_TRANSITION_MILLIS),
    ) {
        MaterialExpressiveTheme(
            colorScheme = animatedColorScheme(target, THEME_TRANSITION_MILLIS),
            typography = zapTypography(fontScale),
            shapes = ZapShapes,
            motionScheme = MotionScheme.expressive(),
            content = content,
        )
    }
}

@Composable
private fun animatedExtendedColors(target: ZapExtendedColors, durationMillis: Int): ZapExtendedColors {
    val spec = tween<Color>(durationMillis = durationMillis, easing = FastOutSlowInEasing)
    @Composable fun a(c: Color): Color = animateColorAsState(c, spec, label = "zapExtColor").value
    return ZapExtendedColors(
        chatCanvas = a(target.chatCanvas),
        railBackground = a(target.railBackground),
        bubbleIn = a(target.bubbleIn),
        onBubbleIn = a(target.onBubbleIn),
        bubbleOut = a(target.bubbleOut),
        onBubbleOut = a(target.onBubbleOut),
        bubbleQuoteBar = a(target.bubbleQuoteBar),
        link = a(target.link),
        mention = a(target.mention),
        readTick = a(target.readTick),
        onlineDot = a(target.onlineDot),
        unreadBadge = a(target.unreadBadge),
        onUnreadBadge = a(target.onUnreadBadge),
    )
}

@Composable
private fun animatedColorScheme(target: ColorScheme, durationMillis: Int): ColorScheme {
    val spec = tween<Color>(durationMillis = durationMillis, easing = FastOutSlowInEasing)
    @Composable fun a(c: Color): Color = animateColorAsState(c, spec, label = "zapThemeColor").value
    return target.copy(
        primary = a(target.primary),
        onPrimary = a(target.onPrimary),
        primaryContainer = a(target.primaryContainer),
        onPrimaryContainer = a(target.onPrimaryContainer),
        inversePrimary = a(target.inversePrimary),
        secondary = a(target.secondary),
        onSecondary = a(target.onSecondary),
        secondaryContainer = a(target.secondaryContainer),
        onSecondaryContainer = a(target.onSecondaryContainer),
        tertiary = a(target.tertiary),
        onTertiary = a(target.onTertiary),
        tertiaryContainer = a(target.tertiaryContainer),
        onTertiaryContainer = a(target.onTertiaryContainer),
        background = a(target.background),
        onBackground = a(target.onBackground),
        surface = a(target.surface),
        onSurface = a(target.onSurface),
        surfaceVariant = a(target.surfaceVariant),
        onSurfaceVariant = a(target.onSurfaceVariant),
        surfaceTint = a(target.surfaceTint),
        inverseSurface = a(target.inverseSurface),
        inverseOnSurface = a(target.inverseOnSurface),
        error = a(target.error),
        onError = a(target.onError),
        errorContainer = a(target.errorContainer),
        onErrorContainer = a(target.onErrorContainer),
        outline = a(target.outline),
        outlineVariant = a(target.outlineVariant),
        scrim = a(target.scrim),
        surfaceBright = a(target.surfaceBright),
        surfaceDim = a(target.surfaceDim),
        surfaceContainer = a(target.surfaceContainer),
        surfaceContainerHigh = a(target.surfaceContainerHigh),
        surfaceContainerHighest = a(target.surfaceContainerHighest),
        surfaceContainerLow = a(target.surfaceContainerLow),
        surfaceContainerLowest = a(target.surfaceContainerLowest),
        primaryFixed = a(target.primaryFixed),
        primaryFixedDim = a(target.primaryFixedDim),
        onPrimaryFixed = a(target.onPrimaryFixed),
        onPrimaryFixedVariant = a(target.onPrimaryFixedVariant),
        secondaryFixed = a(target.secondaryFixed),
        secondaryFixedDim = a(target.secondaryFixedDim),
        onSecondaryFixed = a(target.onSecondaryFixed),
        onSecondaryFixedVariant = a(target.onSecondaryFixedVariant),
        tertiaryFixed = a(target.tertiaryFixed),
        tertiaryFixedDim = a(target.tertiaryFixedDim),
        onTertiaryFixed = a(target.onTertiaryFixed),
        onTertiaryFixedVariant = a(target.onTertiaryFixedVariant),
    )
}

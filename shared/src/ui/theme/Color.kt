package id.andreasmlbngaol.zap_a.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Material 3 Expressive Green-Slate scheme inspired by AGent's Studio tokens,
// shifted from blue-slate to a calm WhatsApp-familiar emerald-slate family.
val ExpressiveLightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF1D6A54), onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFA6F2D5), onPrimaryContainer = Color(0xFF002117),
    secondary = Color(0xFF4C6359), onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCEE9DC), onSecondaryContainer = Color(0xFF082018),
    tertiary = Color(0xFF3E6374), onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFC2E8FC), onTertiaryContainer = Color(0xFF001F2A),
    error = Color(0xFFBA1A1A), onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF5FBF6), onBackground = Color(0xFF171D1A),
    surface = Color(0xFFF5FBF6), onSurface = Color(0xFF171D1A),
    surfaceVariant = Color(0xFFDBE5DE), onSurfaceVariant = Color(0xFF3F4944),
    outline = Color(0xFF6F7973), outlineVariant = Color(0xFFBFC9C2),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF2C322F), inverseOnSurface = Color(0xFFEDF2EE),
    inversePrimary = Color(0xFF84D6B8),
    surfaceDim = Color(0xFFD6DBD7), surfaceBright = Color(0xFFF5FBF6),
    surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF0F5F1),
    surfaceContainer = Color(0xFFEAF0EC), surfaceContainerHigh = Color(0xFFE4EAE6),
    surfaceContainerHighest = Color(0xFFDEE4E0),
)

val ExpressiveDarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFF84D6B8), onPrimary = Color(0xFF00382A),
    primaryContainer = Color(0xFF00513D), onPrimaryContainer = Color(0xFFA6F2D5),
    secondary = Color(0xFFB2CCC0), onSecondary = Color(0xFF1E352C),
    secondaryContainer = Color(0xFF344C42), onSecondaryContainer = Color(0xFFCEE9DC),
    tertiary = Color(0xFFA6CCDF), onTertiary = Color(0xFF093544),
    tertiaryContainer = Color(0xFF254B5B), onTertiaryContainer = Color(0xFFC2E8FC),
    error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0F1512), onBackground = Color(0xFFDEE4E0),
    surface = Color(0xFF0F1512), onSurface = Color(0xFFDEE4E0),
    surfaceVariant = Color(0xFF3F4944), onSurfaceVariant = Color(0xFFBFC9C2),
    outline = Color(0xFF89938D), outlineVariant = Color(0xFF3F4944),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFDEE4E0), inverseOnSurface = Color(0xFF2C322F),
    inversePrimary = Color(0xFF1D6A54),
    surfaceDim = Color(0xFF0F1512), surfaceBright = Color(0xFF353B38),
    surfaceContainerLowest = Color(0xFF0A0F0D), surfaceContainerLow = Color(0xFF171D1A),
    surfaceContainer = Color(0xFF1B211E), surfaceContainerHigh = Color(0xFF252B28),
    surfaceContainerHighest = Color(0xFF303633),
)

// Semantic status accents harmonized with the Green-Slate M3 Expressive scheme.
val AccentEmerald = Color(0xFF1B9E77)
val AccentAmber = Color(0xFFD98A16)
val AccentRose = Color(0xFFD44A5C)
val AccentReadBlue = Color(0xFF3B99D8)
val AccentWhatsApp = Color(0xFF00A884)

@Immutable
data class ZapExtendedColors(
    val chatCanvas: Color,
    val railBackground: Color,
    val bubbleIn: Color,
    val onBubbleIn: Color,
    val bubbleOut: Color,
    val onBubbleOut: Color,
    val bubbleQuoteBar: Color,
    val link: Color,
    val mention: Color,
    val readTick: Color,
    val onlineDot: Color,
    val unreadBadge: Color,
    val onUnreadBadge: Color,
)

val LightExtendedColors = ZapExtendedColors(
    chatCanvas = Color(0xFFF5FBF6),
    railBackground = Color(0xFFF0F5F1),
    bubbleIn = Color(0xFFE7EDE9),
    onBubbleIn = Color(0xFF1A221E),
    bubbleOut = Color(0xFFD2EBE0),
    onBubbleOut = Color(0xFF13261F),
    bubbleQuoteBar = Color(0xFF28725A),
    link = Color(0xFF0F6280),
    mention = Color(0xFF195E47),
    readTick = Color(0xFF2386C9),
    onlineDot = Color(0xFF1B9E77),
    unreadBadge = Color(0xFF1D6A54),
    onUnreadBadge = Color(0xFFFFFFFF),
)

val DarkExtendedColors = ZapExtendedColors(
    chatCanvas = Color(0xFF0F1512),
    railBackground = Color(0xFF171D1A),
    bubbleIn = Color(0xFF1E2622),
    onBubbleIn = Color(0xFFE2E8E4),
    bubbleOut = Color(0xFF1F3B31),
    onBubbleOut = Color(0xFFE4EFEA),
    bubbleQuoteBar = Color(0xFF7BC4A6),
    link = Color(0xFF7AC5EA),
    mention = Color(0xFF8CD0B4),
    readTick = Color(0xFF53BDEB),
    onlineDot = Color(0xFF2CC592),
    unreadBadge = Color(0xFF84D6B8),
    onUnreadBadge = Color(0xFF00382A),
)

val LocalZapColors = staticCompositionLocalOf { LightExtendedColors }

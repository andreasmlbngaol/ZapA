package id.andreasmlbngaol.zap_a.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import id.andreasmlbngaol.zap_a.resources.GoogleSansFlex_24pt_Bold
import id.andreasmlbngaol.zap_a.resources.GoogleSansFlex_24pt_Medium
import id.andreasmlbngaol.zap_a.resources.GoogleSansFlex_24pt_Regular
import id.andreasmlbngaol.zap_a.resources.Res
import org.jetbrains.compose.resources.Font

enum class FontScalePreset(val label: String, val scale: Float) {
    SMALL("Small", 0.9f),
    NORMAL("Normal", 1.0f),
    LARGE("Large", 1.12f),
    XLARGE("X-Large", 1.24f);

    companion object {
        fun fromName(raw: String?): FontScalePreset =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NORMAL
    }
}

@Composable
fun zapFontFamily(): FontFamily = FontFamily(
    Font(Res.font.GoogleSansFlex_24pt_Regular, FontWeight.Normal),
    Font(Res.font.GoogleSansFlex_24pt_Medium, FontWeight.Medium),
    Font(Res.font.GoogleSansFlex_24pt_Bold, FontWeight.Bold),
)

private fun ts(f: FontFamily, size: Int, line: Int, track: Double, w: FontWeight, scale: Float) =
    TextStyle(
        fontFamily = f,
        fontSize = (size * scale).sp,
        lineHeight = (line * scale).sp,
        letterSpacing = (track * scale).sp,
        fontWeight = w,
    )

/**
 * Balanced desktop Material 3 Expressive type scale using Google Sans Flex:
 * tighter range (12sp floor, 19–21sp headings) avoids oversized headers next to tiny labels.
 */
@Composable
fun zapTypography(fontScale: Float = 1.0f): Typography {
    val f = zapFontFamily()
    return Typography(
        displayLarge = ts(f, 44, 52, -0.2, FontWeight.Normal, fontScale),
        displayMedium = ts(f, 36, 44, 0.0, FontWeight.Normal, fontScale),
        displaySmall = ts(f, 30, 38, 0.0, FontWeight.Normal, fontScale),
        headlineLarge = ts(f, 26, 34, 0.0, FontWeight.Normal, fontScale),
        headlineMedium = ts(f, 23, 30, 0.0, FontWeight.Normal, fontScale),
        headlineSmall = ts(f, 20, 28, 0.0, FontWeight.Normal, fontScale),
        titleLarge = ts(f, 18, 25, 0.0, FontWeight.Normal, fontScale),
        titleMedium = ts(f, 16, 22, 0.1, FontWeight.Medium, fontScale),
        titleSmall = ts(f, 14, 20, 0.1, FontWeight.Medium, fontScale),
        bodyLarge = ts(f, 15, 22, 0.15, FontWeight.Normal, fontScale),
        bodyMedium = ts(f, 14, 20, 0.15, FontWeight.Normal, fontScale),
        bodySmall = ts(f, 13, 18, 0.15, FontWeight.Normal, fontScale),
        labelLarge = ts(f, 14, 20, 0.05, FontWeight.Medium, fontScale),
        labelMedium = ts(f, 13, 18, 0.15, FontWeight.Medium, fontScale),
        labelSmall = ts(f, 12, 16, 0.2, FontWeight.Medium, fontScale),
        displayLargeEmphasized = ts(f, 44, 52, -0.2, FontWeight.Bold, fontScale),
        displayMediumEmphasized = ts(f, 36, 44, 0.0, FontWeight.Bold, fontScale),
        displaySmallEmphasized = ts(f, 30, 38, 0.0, FontWeight.Bold, fontScale),
        headlineLargeEmphasized = ts(f, 26, 34, 0.0, FontWeight.Bold, fontScale),
        headlineMediumEmphasized = ts(f, 23, 30, 0.0, FontWeight.Bold, fontScale),
        headlineSmallEmphasized = ts(f, 20, 28, 0.0, FontWeight.Bold, fontScale),
        titleLargeEmphasized = ts(f, 18, 25, 0.0, FontWeight.Bold, fontScale),
        titleMediumEmphasized = ts(f, 16, 22, 0.1, FontWeight.Bold, fontScale),
        titleSmallEmphasized = ts(f, 14, 20, 0.1, FontWeight.Bold, fontScale),
        labelLargeEmphasized = ts(f, 14, 20, 0.05, FontWeight.Bold, fontScale),
        labelMediumEmphasized = ts(f, 13, 18, 0.15, FontWeight.Bold, fontScale),
        labelSmallEmphasized = ts(f, 12, 16, 0.2, FontWeight.Bold, fontScale),
    )
}

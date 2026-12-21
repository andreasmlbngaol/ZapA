package id.andreasmlbngaol.zap_a.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Local vector icons to avoid pulling the multi-megabyte `material-icons-extended` artifact.
 * Clean 24dp Lucide-inspired stroke icons matching the M3 Expressive Green-Slate UI.
 */
object AppIcons {
    private fun strokeIcon(
        name: String,
        strokeWidth: Float = 2f,
        builder: PathBuilder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = builder,
        )
    }.build()

    private fun multiIcon(
        name: String,
        block: ImageVector.Builder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(block).build()

    private fun ImageVector.Builder.s(strokeWidth: Float = 2f, builder: PathBuilder.() -> Unit) {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = builder,
        )
    }

    val Chat: ImageVector by lazy {
        strokeIcon("Chat") {
            moveTo(21f, 11.5f)
            arcToRelative(8.38f, 8.38f, 0f, false, true, -0.9f, 3.8f)
            arcToRelative(8.5f, 8.5f, 0f, false, true, -7.6f, 4.7f)
            arcToRelative(8.38f, 8.38f, 0f, false, true, -3.8f, -0.9f)
            lineTo(3f, 21f)
            lineToRelative(1.9f, -5.7f)
            arcToRelative(8.38f, 8.38f, 0f, false, true, -0.9f, -3.8f)
            arcToRelative(8.5f, 8.5f, 0f, false, true, 4.7f, -7.6f)
            arcToRelative(8.38f, 8.38f, 0f, false, true, 3.8f, -0.9f)
            horizontalLineToRelative(0.5f)
            arcToRelative(8.48f, 8.48f, 0f, false, true, 8f, 8f)
            close()
        }
    }

    val StatusRing: ImageVector by lazy {
        multiIcon("StatusRing") {
            s {
                moveTo(12f, 3f); arcToRelative(9f, 9f, 0f, false, true, 7.79f, 4.5f)
            }
            s {
                moveTo(20.66f, 10.5f); arcToRelative(9f, 9f, 0f, false, true, -5.66f, 10f)
            }
            s {
                moveTo(11f, 20.94f); arcToRelative(9f, 9f, 0f, false, true, -7.6f, -6.44f)
            }
            s {
                moveTo(3.34f, 10.5f); arcToRelative(9f, 9f, 0f, false, true, 5.66f, -7f)
            }
            s {
                moveTo(12f, 12f); moveToRelative(-2.5f, 0f)
                arcToRelative(2.5f, 2.5f, 0f, true, true, 5f, 0f)
                arcToRelative(2.5f, 2.5f, 0f, true, true, -5f, 0f)
            }
        }
    }

    val Groups: ImageVector by lazy {
        multiIcon("Groups") {
            s { moveTo(16f, 21f); verticalLineToRelative(-2f); arcToRelative(4f, 4f, 0f, false, false, -4f, -4f); horizontalLineTo(6f); arcToRelative(4f, 4f, 0f, false, false, -4f, 4f); verticalLineToRelative(2f) }
            s { moveTo(9f, 7f); moveToRelative(-4f, 0f); arcToRelative(4f, 4f, 0f, true, true, 8f, 0f); arcToRelative(4f, 4f, 0f, true, true, -8f, 0f) }
            s { moveTo(22f, 21f); verticalLineToRelative(-2f); arcToRelative(4f, 4f, 0f, false, false, -3f, -3.87f) }
            s { moveTo(16f, 3.13f); arcToRelative(4f, 4f, 0f, false, true, 0f, 7.75f) }
        }
    }

    val Archive: ImageVector by lazy {
        multiIcon("Archive") {
            s { moveTo(2f, 4f); horizontalLineToRelative(20f); verticalLineToRelative(5f); horizontalLineTo(2f); close() }
            s { moveTo(4f, 9f); verticalLineToRelative(9f); arcToRelative(2f, 2f, 0f, false, false, 2f, 2f); horizontalLineToRelative(12f); arcToRelative(2f, 2f, 0f, false, false, 2f, -2f); verticalLineTo(9f) }
            s { moveTo(10f, 13f); horizontalLineToRelative(4f) }
        }
    }

    val Pin: ImageVector by lazy {
        multiIcon("Pin") {
            s { moveTo(12f, 17f); verticalLineToRelative(5f) }
            s { moveTo(9f, 10.76f); arcToRelative(2f, 2f, 0f, false, true, -1.11f, 1.79f); lineToRelative(-1.78f, 0.9f); arcTo(2f, 2f, 0f, false, false, 5f, 15.24f); verticalLineTo(16f); arcToRelative(1f, 1f, 0f, false, false, 1f, 1f); horizontalLineToRelative(12f); arcToRelative(1f, 1f, 0f, false, false, 1f, -1f); verticalLineToRelative(-0.76f); arcToRelative(2f, 2f, 0f, false, false, -1.11f, -1.79f); lineToRelative(-1.78f, -0.9f); arcTo(2f, 2f, 0f, false, true, 15f, 10.76f); verticalLineTo(7f); arcToRelative(1f, 1f, 0f, false, true, 1f, -1f); horizontalLineToRelative(0.5f); arcToRelative(1.5f, 1.5f, 0f, false, false, 0f, -3f); horizontalLineToRelative(-9f); arcToRelative(1.5f, 1.5f, 0f, false, false, 0f, 3f); horizontalLineTo(8f); arcToRelative(1f, 1f, 0f, false, true, 1f, 1f); close() }
        }
    }

    val DoneAll: ImageVector by lazy {
        multiIcon("DoneAll") {
            s { moveTo(18f, 6f); lineTo(7f, 17f); lineToRelative(-5f, -5f) }
            s { moveTo(22f, 10f); lineToRelative(-7.5f, 7.5f); lineTo(13f, 16f) }
        }
    }

    val Clock: ImageVector by lazy {
        multiIcon("Clock") {
            s { moveTo(12f, 12f); moveToRelative(-9f, 0f); arcToRelative(9f, 9f, 0f, true, true, 18f, 0f); arcToRelative(9f, 9f, 0f, true, true, -18f, 0f) }
            s { moveTo(12f, 7f); verticalLineToRelative(5f); lineToRelative(3f, 2f) }
        }
    }

    val Reply: ImageVector by lazy {
        multiIcon("Reply") {
            s { moveTo(9f, 17f); lineToRelative(-5f, -5f); lineToRelative(5f, -5f) }
            s { moveTo(20f, 18f); verticalLineToRelative(-2f); arcToRelative(4f, 4f, 0f, false, false, -4f, -4f); horizontalLineTo(4f) }
        }
    }

    val Forward: ImageVector by lazy {
        multiIcon("Forward") {
            s { moveTo(15f, 17f); lineToRelative(5f, -5f); lineToRelative(-5f, -5f) }
            s { moveTo(4f, 18f); verticalLineToRelative(-2f); arcToRelative(4f, 4f, 0f, false, true, 4f, -4f); horizontalLineToRelative(12f) }
        }
    }

    val ContentCopy: ImageVector by lazy {
        multiIcon("ContentCopy") {
            s { moveTo(9f, 9f); horizontalLineToRelative(11f); arcToRelative(1f, 1f, 0f, false, true, 1f, 1f); verticalLineToRelative(11f); arcToRelative(1f, 1f, 0f, false, true, -1f, 1f); horizontalLineTo(9f); arcToRelative(1f, 1f, 0f, false, true, -1f, -1f); verticalLineTo(10f); arcToRelative(1f, 1f, 0f, false, true, 1f, -1f); close() }
            s { moveTo(5f, 15f); horizontalLineTo(4f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f); verticalLineTo(4f); arcToRelative(2f, 2f, 0f, false, true, 2f, -2f); horizontalLineToRelative(9f); arcToRelative(2f, 2f, 0f, false, true, 2f, 2f); verticalLineToRelative(1f) }
        }
    }

    val AttachFile: ImageVector by lazy {
        strokeIcon("AttachFile") {
            moveTo(21.44f, 11.05f); lineToRelative(-9.19f, 9.19f)
            arcToRelative(6f, 6f, 0f, false, true, -8.49f, -8.49f)
            lineToRelative(9.19f, -9.19f)
            arcToRelative(4f, 4f, 0f, false, true, 5.66f, 5.66f)
            lineToRelative(-9.2f, 9.19f)
            arcToRelative(2f, 2f, 0f, false, true, -2.83f, -2.83f)
            lineToRelative(8.49f, -8.48f)
        }
    }

    val Document: ImageVector by lazy {
        multiIcon("Document") {
            s { moveTo(14f, 2f); horizontalLineTo(6f); arcToRelative(2f, 2f, 0f, false, false, -2f, 2f); verticalLineToRelative(16f); arcToRelative(2f, 2f, 0f, false, false, 2f, 2f); horizontalLineToRelative(12f); arcToRelative(2f, 2f, 0f, false, false, 2f, -2f); verticalLineTo(8f); close() }
            s { moveTo(14f, 2f); verticalLineToRelative(6f); horizontalLineToRelative(6f) }
            s { moveTo(8f, 13f); horizontalLineToRelative(8f) }
            s { moveTo(8f, 17f); horizontalLineToRelative(6f) }
        }
    }

    val Image: ImageVector by lazy {
        multiIcon("Image") {
            s { moveTo(5f, 3f); horizontalLineToRelative(14f); arcToRelative(2f, 2f, 0f, false, true, 2f, 2f); verticalLineToRelative(14f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f); horizontalLineTo(5f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f); verticalLineTo(5f); arcToRelative(2f, 2f, 0f, false, true, 2f, -2f); close() }
            s { moveTo(8.5f, 8.5f); moveToRelative(-1.5f, 0f); arcToRelative(1.5f, 1.5f, 0f, true, true, 3f, 0f); arcToRelative(1.5f, 1.5f, 0f, true, true, -3f, 0f) }
            s { moveTo(21f, 15f); lineToRelative(-5f, -5f); lineTo(5f, 21f) }
        }
    }

    val Videocam: ImageVector by lazy {
        multiIcon("Videocam") {
            s { moveTo(22f, 8f); lineToRelative(-6f, 4f); lineToRelative(6f, 4f); close() }
            s { moveTo(4f, 6f); horizontalLineToRelative(10f); arcToRelative(2f, 2f, 0f, false, true, 2f, 2f); verticalLineToRelative(8f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f); horizontalLineTo(4f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f); verticalLineTo(8f); arcToRelative(2f, 2f, 0f, false, true, 2f, -2f); close() }
        }
    }

    val VideocamOff: ImageVector by lazy {
        multiIcon("VideocamOff") {
            s { moveTo(2f, 2f); lineToRelative(20f, 20f) }
            s { moveTo(16f, 16f); verticalLineToRelative(1f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f); horizontalLineTo(4f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f); verticalLineTo(7f); arcToRelative(2f, 2f, 0f, false, true, 2f, -2f); horizontalLineToRelative(1f) }
            s { moveTo(22f, 8f); lineToRelative(-6f, 4f); lineToRelative(6f, 4f); close() }
            s { moveTo(10.66f, 6f); horizontalLineTo(14f); arcToRelative(2f, 2f, 0f, false, true, 2f, 2f); verticalLineToRelative(2.34f) }
        }
    }

    val Mic: ImageVector by lazy {
        multiIcon("Mic") {
            s { moveTo(12f, 2f); arcToRelative(3f, 3f, 0f, false, false, -3f, 3f); verticalLineToRelative(7f); arcToRelative(3f, 3f, 0f, false, false, 6f, 0f); verticalLineTo(5f); arcToRelative(3f, 3f, 0f, false, false, -3f, -3f); close() }
            s { moveTo(19f, 10f); verticalLineToRelative(2f); arcToRelative(7f, 7f, 0f, false, true, -14f, 0f); verticalLineToRelative(-2f) }
            s { moveTo(12f, 19f); verticalLineToRelative(3f) }
        }
    }

    val MicOff: ImageVector by lazy {
        multiIcon("MicOff") {
            s { moveTo(2f, 2f); lineToRelative(20f, 20f) }
            s { moveTo(18.89f, 13.23f); arcTo(7.12f, 7.12f, 0f, false, false, 19f, 12f); verticalLineToRelative(-2f) }
            s { moveTo(5f, 10f); verticalLineToRelative(2f); arcToRelative(7f, 7f, 0f, false, false, 12f, 5f) }
            s { moveTo(15f, 9.34f); verticalLineTo(5f); arcToRelative(3f, 3f, 0f, false, false, -5.68f, -1.33f) }
            s { moveTo(9f, 9f); verticalLineToRelative(3f); arcToRelative(3f, 3f, 0f, false, false, 5.12f, 2.12f) }
            s { moveTo(12f, 19f); verticalLineToRelative(3f) }
        }
    }

    val VolumeUp: ImageVector by lazy {
        multiIcon("VolumeUp") {
            s { moveTo(11f, 5f); lineTo(6f, 9f); horizontalLineTo(2f); verticalLineToRelative(6f); horizontalLineToRelative(4f); lineToRelative(5f, 4f); close() }
            s { moveTo(15.54f, 8.46f); arcToRelative(5f, 5f, 0f, false, true, 0f, 7.07f) }
            s { moveTo(19.07f, 4.93f); arcToRelative(10f, 10f, 0f, false, true, 0f, 14.14f) }
        }
    }

    val VolumeOff: ImageVector by lazy {
        multiIcon("VolumeOff") {
            s { moveTo(11f, 5f); lineTo(6f, 9f); horizontalLineTo(2f); verticalLineToRelative(6f); horizontalLineToRelative(4f); lineToRelative(5f, 4f); close() }
            s { moveTo(22f, 9f); lineToRelative(-6f, 6f) }
            s { moveTo(16f, 9f); lineToRelative(6f, 6f) }
        }
    }

    val Pause: ImageVector by lazy {
        multiIcon("Pause") {
            s { moveTo(6f, 4f); horizontalLineToRelative(4f); verticalLineToRelative(16f); horizontalLineTo(6f); close() }
            s { moveTo(14f, 4f); horizontalLineToRelative(4f); verticalLineToRelative(16f); horizontalLineTo(14f); close() }
        }
    }

    val Stop: ImageVector by lazy {
        strokeIcon("Stop") {
            moveTo(6f, 6f); horizontalLineToRelative(12f); verticalLineToRelative(12f); horizontalLineTo(6f); close()
        }
    }

    val Download: ImageVector by lazy {
        multiIcon("Download") {
            s { moveTo(21f, 15f); verticalLineToRelative(4f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f); horizontalLineTo(5f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f); verticalLineToRelative(-4f) }
            s { moveTo(7f, 10f); lineToRelative(5f, 5f); lineToRelative(5f, -5f) }
            s { moveTo(12f, 15f); verticalLineTo(3f) }
        }
    }

    val Emoji: ImageVector by lazy {
        multiIcon("Emoji") {
            s { moveTo(12f, 12f); moveToRelative(-9f, 0f); arcToRelative(9f, 9f, 0f, true, true, 18f, 0f); arcToRelative(9f, 9f, 0f, true, true, -18f, 0f) }
            s { moveTo(8f, 14f); curveToRelative(1f, 1.5f, 2.5f, 2f, 4f, 2f); curveToRelative(1.5f, 0f, 3f, -0.5f, 4f, -2f) }
            s { moveTo(9f, 9f); horizontalLineToRelative(0.01f) }
            s { moveTo(15f, 9f); horizontalLineToRelative(0.01f) }
        }
    }

    val Sticker: ImageVector by lazy {
        multiIcon("Sticker") {
            s { moveTo(15.5f, 3f); horizontalLineTo(5f); arcToRelative(2f, 2f, 0f, false, false, -2f, 2f); verticalLineToRelative(14f); arcToRelative(2f, 2f, 0f, false, false, 2f, 2f); horizontalLineToRelative(14f); arcToRelative(2f, 2f, 0f, false, false, 2f, -2f); verticalLineTo(8.5f); close() }
            s { moveTo(15f, 3f); verticalLineToRelative(6f); horizontalLineToRelative(6f) }
        }
    }

    val Poll: ImageVector by lazy {
        multiIcon("Poll") {
            s { moveTo(18f, 20f); verticalLineTo(10f) }
            s { moveTo(12f, 20f); verticalLineTo(4f) }
            s { moveTo(6f, 20f); verticalLineToRelative(-6f) }
        }
    }

    val LocationOn: ImageVector by lazy {
        multiIcon("LocationOn") {
            s { moveTo(20f, 10f); curveToRelative(0f, 6f, -8f, 12f, -8f, 12f); reflectiveCurveToRelative(-8f, -6f, -8f, -12f); arcToRelative(8f, 8f, 0f, false, true, 16f, 0f); close() }
            s { moveTo(12f, 10f); moveToRelative(-3f, 0f); arcToRelative(3f, 3f, 0f, true, true, 6f, 0f); arcToRelative(3f, 3f, 0f, true, true, -6f, 0f) }
        }
    }

    val Camera: ImageVector by lazy {
        multiIcon("Camera") {
            s { moveTo(14.5f, 4f); horizontalLineToRelative(-5f); lineTo(7f, 7f); horizontalLineTo(4f); arcToRelative(2f, 2f, 0f, false, false, -2f, 2f); verticalLineToRelative(9f); arcToRelative(2f, 2f, 0f, false, false, 2f, 2f); horizontalLineToRelative(16f); arcToRelative(2f, 2f, 0f, false, false, 2f, -2f); verticalLineTo(9f); arcToRelative(2f, 2f, 0f, false, false, -2f, -2f); horizontalLineToRelative(-3f); close() }
            s { moveTo(12f, 13f); moveToRelative(-3f, 0f); arcToRelative(3f, 3f, 0f, true, true, 6f, 0f); arcToRelative(3f, 3f, 0f, true, true, -6f, 0f) }
        }
    }

    val LightMode: ImageVector by lazy {
        multiIcon("LightMode") {
            s { moveTo(12f, 12f); moveToRelative(-4f, 0f); arcToRelative(4f, 4f, 0f, true, true, 8f, 0f); arcToRelative(4f, 4f, 0f, true, true, -8f, 0f) }
            s { moveTo(12f, 2f); verticalLineToRelative(2f) }
            s { moveTo(12f, 20f); verticalLineToRelative(2f) }
            s { moveTo(4.93f, 4.93f); lineToRelative(1.41f, 1.41f) }
            s { moveTo(17.66f, 17.66f); lineToRelative(1.41f, 1.41f) }
            s { moveTo(2f, 12f); horizontalLineToRelative(2f) }
            s { moveTo(20f, 12f); horizontalLineToRelative(2f) }
            s { moveTo(6.34f, 17.66f); lineToRelative(-1.41f, 1.41f) }
            s { moveTo(19.07f, 4.93f); lineToRelative(-1.41f, 1.41f) }
        }
    }

    val DarkMode: ImageVector by lazy {
        strokeIcon("DarkMode") {
            moveTo(21f, 12.79f); arcTo(9f, 9f, 0f, true, true, 11.21f, 3f)
            arcTo(7f, 7f, 0f, false, false, 21f, 12.79f); close()
        }
    }

    val BrightnessAuto: ImageVector by lazy {
        multiIcon("BrightnessAuto") {
            s { moveTo(12f, 12f); moveToRelative(-9f, 0f); arcToRelative(9f, 9f, 0f, true, true, 18f, 0f); arcToRelative(9f, 9f, 0f, true, true, -18f, 0f) }
            s { moveTo(12f, 3f); verticalLineToRelative(18f) }
        }
    }

    val Shield: ImageVector by lazy {
        strokeIcon("Shield") {
            moveTo(12f, 22f)
            curveToRelative(6f, -3f, 8f, -6f, 8f, -12f)
            verticalLineTo(5f)
            lineToRelative(-8f, -3f)
            lineToRelative(-8f, 3f)
            verticalLineToRelative(5f)
            curveToRelative(0f, 6f, 2f, 9f, 8f, 12f)
            close()
        }
    }

    val Block: ImageVector by lazy {
        multiIcon("Block") {
            s { moveTo(12f, 12f); moveToRelative(-9f, 0f); arcToRelative(9f, 9f, 0f, true, true, 18f, 0f); arcToRelative(9f, 9f, 0f, true, true, -18f, 0f) }
            s { moveTo(5.64f, 5.64f); lineToRelative(12.72f, 12.72f) }
        }
    }

    val ErrorOutline: ImageVector by lazy {
        multiIcon("ErrorOutline") {
            s { moveTo(12f, 12f); moveToRelative(-9f, 0f); arcToRelative(9f, 9f, 0f, true, true, 18f, 0f); arcToRelative(9f, 9f, 0f, true, true, -18f, 0f) }
            s { moveTo(12f, 8f); verticalLineToRelative(4f) }
            s { moveTo(12f, 16f); horizontalLineToRelative(0.01f) }
        }
    }

    val QrCode: ImageVector by lazy {
        multiIcon("QrCode") {
            s { moveTo(3f, 3f); horizontalLineToRelative(7f); verticalLineToRelative(7f); horizontalLineTo(3f); close() }
            s { moveTo(14f, 3f); horizontalLineToRelative(7f); verticalLineToRelative(7f); horizontalLineTo(14f); close() }
            s { moveTo(3f, 14f); horizontalLineToRelative(7f); verticalLineToRelative(7f); horizontalLineTo(3f); close() }
            s { moveTo(14f, 14f); horizontalLineToRelative(3f); verticalLineToRelative(3f); horizontalLineTo(14f); close() }
            s { moveTo(20f, 14f); verticalLineToRelative(3f) }
            s { moveTo(14f, 20f); horizontalLineToRelative(7f) }
        }
    }

    val Link: ImageVector by lazy {
        multiIcon("Link") {
            s { moveTo(10f, 13f); arcToRelative(5f, 5f, 0f, false, false, 7.54f, 0.54f); lineToRelative(3f, -3f); arcToRelative(5f, 5f, 0f, false, false, -7.07f, -7.07f); lineToRelative(-1.72f, 1.71f) }
            s { moveTo(14f, 11f); arcToRelative(5f, 5f, 0f, false, false, -7.54f, -0.54f); lineToRelative(-3f, 3f); arcToRelative(5f, 5f, 0f, false, false, 7.07f, 7.07f); lineToRelative(1.71f, -1.71f) }
        }
    }

    val OpenInNew: ImageVector by lazy {
        multiIcon("OpenInNew") {
            s { moveTo(15f, 3f); horizontalLineToRelative(6f); verticalLineToRelative(6f) }
            s { moveTo(10f, 14f); lineTo(21f, 3f) }
            s { moveTo(18f, 13f); verticalLineToRelative(6f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f); horizontalLineTo(5f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f); verticalLineTo(8f); arcToRelative(2f, 2f, 0f, false, true, 2f, -2f); horizontalLineToRelative(6f) }
        }
    }

    val Label: ImageVector by lazy {
        multiIcon("Label") {
            s { moveTo(20.59f, 13.41f); lineToRelative(-7.17f, 7.17f); arcToRelative(2f, 2f, 0f, false, true, -2.83f, 0f); lineTo(2f, 12f); verticalLineTo(2f); horizontalLineToRelative(10f); lineToRelative(8.59f, 8.59f); arcToRelative(2f, 2f, 0f, false, true, 0f, 2.82f); close() }
            s { moveTo(7f, 7f); horizontalLineToRelative(0.01f) }
        }
    }

    val PhoneEnd: ImageVector by lazy {
        strokeIcon("PhoneEnd") {
            moveTo(10.68f, 13.31f); arcToRelative(16f, 16f, 0f, false, false, 3.41f, 2.6f); lineToRelative(1.27f, -1.27f); arcToRelative(2f, 2f, 0f, false, true, 2.11f, -0.45f); arcToRelative(12.84f, 12.84f, 0f, false, false, 2.81f, 0.7f); arcToRelative(2f, 2f, 0f, false, true, 1.72f, 2f); verticalLineToRelative(3f); arcToRelative(2f, 2f, 0f, false, true, -2.18f, 2f); arcToRelative(19.79f, 19.79f, 0f, false, true, -8.63f, -3.07f); arcToRelative(19.42f, 19.42f, 0f, false, true, -6f, -6f); arcToRelative(19.79f, 19.79f, 0f, false, true, -3.07f, -8.67f); arcTo(2f, 2f, 0f, false, true, 4.11f, 2f); horizontalLineToRelative(3f); arcToRelative(2f, 2f, 0f, false, true, 2f, 1.72f); arcToRelative(12.84f, 12.84f, 0f, false, false, 0.7f, 2.81f); arcToRelative(2f, 2f, 0f, false, true, -0.45f, 2.11f); lineTo(8.09f, 9.91f)
        }
    }

    val CallMissed: ImageVector by lazy {
        multiIcon("CallMissed") {
            s { moveTo(23f, 7f); lineToRelative(-7f, 7f); lineToRelative(-4f, -4f); lineToRelative(-7f, 7f) }
            s { moveTo(5f, 11f); verticalLineToRelative(6f); horizontalLineToRelative(6f) }
        }
    }

    val CallIncoming: ImageVector by lazy {
        multiIcon("CallIncoming") {
            s { moveTo(17f, 7f); lineTo(7f, 17f) }
            s { moveTo(17f, 17f); horizontalLineTo(7f); verticalLineTo(7f) }
        }
    }

    val CallOutgoing: ImageVector by lazy {
        multiIcon("CallOutgoing") {
            s { moveTo(7f, 17f); lineTo(17f, 7f) }
            s { moveTo(7f, 7f); horizontalLineToRelative(10f); verticalLineToRelative(10f) }
        }
    }

    val MarkUnread: ImageVector by lazy {
        multiIcon("MarkUnread") {
            s { moveTo(21f, 15f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f); horizontalLineTo(7f); lineToRelative(-4f, 4f); verticalLineTo(5f); arcToRelative(2f, 2f, 0f, false, true, 2f, -2f); horizontalLineToRelative(9f) }
            s { moveTo(19f, 6f); moveToRelative(-2.5f, 0f); arcToRelative(2.5f, 2.5f, 0f, true, true, 5f, 0f); arcToRelative(2.5f, 2.5f, 0f, true, true, -5f, 0f) }
        }
    }

    val Minimize: ImageVector by lazy {
        strokeIcon("Minimize") { moveTo(5f, 12f); horizontalLineToRelative(14f) }
    }

    val Maximize: ImageVector by lazy {
        strokeIcon("Maximize") { moveTo(5f, 5f); horizontalLineToRelative(14f); verticalLineToRelative(14f); horizontalLineTo(5f); close() }
    }

    val Restore: ImageVector by lazy {
        multiIcon("Restore") {
            s { moveTo(8f, 8f); horizontalLineToRelative(11f); verticalLineToRelative(11f); horizontalLineTo(8f); close() }
            s { moveTo(5f, 16f); verticalLineTo(5f); horizontalLineToRelative(11f) }
        }
    }

    val ExpandMore: ImageVector by lazy {
        strokeIcon("ExpandMore") { moveTo(6f, 9f); lineToRelative(6f, 6f); lineToRelative(6f, -6f) }
    }

    val ExpandLess: ImageVector by lazy {
        strokeIcon("ExpandLess") { moveTo(18f, 15f); lineToRelative(-6f, -6f); lineToRelative(-6f, 6f) }
    }

    val SidebarToggle: ImageVector by lazy {
        multiIcon("SidebarToggle") {
            s { moveTo(3f, 4f); horizontalLineToRelative(18f); verticalLineToRelative(16f); horizontalLineTo(3f); close() }
            s { moveTo(9f, 4f); verticalLineToRelative(16f) }
        }
    }

    val Folder: ImageVector by lazy {
        strokeIcon("Folder") {
            moveTo(22f, 19f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f); horizontalLineTo(4f)
            arcToRelative(2f, 2f, 0f, false, true, -2f, -2f); verticalLineTo(5f)
            arcToRelative(2f, 2f, 0f, false, true, 2f, -2f); horizontalLineToRelative(5f)
            lineToRelative(2f, 3f); horizontalLineToRelative(9f); arcToRelative(2f, 2f, 0f, false, true, 2f, 2f); close()
        }
    }

    val Key: ImageVector by lazy {
        multiIcon("Key") {
            s { moveTo(7.5f, 15.5f); moveToRelative(-4.5f, 0f); arcToRelative(4.5f, 4.5f, 0f, true, true, 9f, 0f); arcToRelative(4.5f, 4.5f, 0f, true, true, -9f, 0f) }
            s { moveTo(21f, 2f); lineToRelative(-9.6f, 9.6f) }
            s { moveTo(15.5f, 7.5f); lineToRelative(3f, 3f) }
        }
    }

    val Logout: ImageVector by lazy {
        multiIcon("Logout") {
            s { moveTo(9f, 21f); horizontalLineTo(5f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f); verticalLineTo(5f); arcToRelative(2f, 2f, 0f, false, true, 2f, -2f); horizontalLineToRelative(4f) }
            s { moveTo(16f, 17f); lineToRelative(5f, -5f); lineToRelative(-5f, -5f) }
            s { moveTo(21f, 12f); horizontalLineTo(9f) }
        }
    }

    val StarOutline: ImageVector by lazy {
        strokeIcon("StarOutline") {
            moveTo(12f, 2f); lineToRelative(3.09f, 6.26f); lineTo(22f, 9.27f)
            lineToRelative(-5f, 4.87f); lineToRelative(1.18f, 6.88f); lineTo(12f, 17.77f)
            lineToRelative(-6.18f, 3.25f); lineTo(7f, 14.14f); lineTo(2f, 9.27f)
            lineToRelative(6.91f, -1.01f); close()
        }
    }

    val Community: ImageVector by lazy {
        multiIcon("Community") {
            s { moveTo(12f, 2f); lineTo(3f, 7f); verticalLineToRelative(10f); lineToRelative(9f, 5f); lineToRelative(9f, -5f); verticalLineTo(7f); close() }
            s { moveTo(12f, 12f); moveToRelative(-2.5f, 0f); arcToRelative(2.5f, 2.5f, 0f, true, true, 5f, 0f); arcToRelative(2.5f, 2.5f, 0f, true, true, -5f, 0f) }
        }
    }

    val Palette: ImageVector by lazy {
        multiIcon("Palette") {
            s { moveTo(12f, 2f); arcToRelative(10f, 10f, 0f, false, false, 0f, 20f); arcToRelative(2f, 2f, 0f, false, false, 1.5f, -3.3f); arcToRelative(1.7f, 1.7f, 0f, false, true, 1.3f, -2.7f); horizontalLineTo(17f); arcToRelative(5f, 5f, 0f, false, false, 5f, -5f); curveToRelative(0f, -5f, -4.5f, -9f, -10f, -9f); close() }
            s { moveTo(7.5f, 10.5f); horizontalLineToRelative(0.01f) }
            s { moveTo(11f, 7.5f); horizontalLineToRelative(0.01f) }
            s { moveTo(15.5f, 8.5f); horizontalLineToRelative(0.01f) }
        }
    }

    val EyeOff: ImageVector by lazy {
        multiIcon("EyeOff") {
            s { moveTo(2f, 2f); lineToRelative(20f, 20f) }
            s { moveTo(10.58f, 10.58f); arcToRelative(2f, 2f, 0f, false, false, 2.84f, 2.84f) }
            s { moveTo(9.36f, 5.36f); arcTo(10.5f, 10.5f, 0f, false, true, 12f, 5f); curveToRelative(5f, 0f, 9f, 4f, 10f, 7f); arcToRelative(11f, 11f, 0f, false, true, -2.42f, 3.66f) }
            s { moveTo(6.61f, 6.61f); arcTo(11f, 11f, 0f, false, false, 2f, 12f); curveToRelative(1f, 3f, 5f, 7f, 10f, 7f); arcToRelative(10.5f, 10.5f, 0f, false, false, 4.61f, -1.07f) }
        }
    }

    val Eye: ImageVector by lazy {
        multiIcon("Eye") {
            s { moveTo(2f, 12f); curveToRelative(1f, -3f, 5f, -7f, 10f, -7f); reflectiveCurveToRelative(9f, 4f, 10f, 7f); curveToRelative(-1f, 3f, -5f, 7f, -10f, 7f); reflectiveCurveToRelative(-9f, -4f, -10f, -7f); close() }
            s { moveTo(12f, 12f); moveToRelative(-3f, 0f); arcToRelative(3f, 3f, 0f, true, true, 6f, 0f); arcToRelative(3f, 3f, 0f, true, true, -6f, 0f) }
        }
    }

    val CheckCircle: ImageVector by lazy {
        multiIcon("CheckCircle") {
            s { moveTo(12f, 12f); moveToRelative(-9f, 0f); arcToRelative(9f, 9f, 0f, true, true, 18f, 0f); arcToRelative(9f, 9f, 0f, true, true, -18f, 0f) }
            s { moveTo(8.5f, 12f); lineToRelative(2.5f, 2.5f); lineToRelative(4.5f, -5f) }
        }
    }

    val MenuOpen: ImageVector by lazy {
        multiIcon("MenuOpen") {
            s { moveTo(3f, 6f); horizontalLineToRelative(10f) }
            s { moveTo(3f, 12f); horizontalLineToRelative(8f) }
            s { moveTo(3f, 18f); horizontalLineToRelative(10f) }
            s { moveTo(20f, 8f); lineToRelative(-4f, 4f); lineToRelative(4f, 4f) }
        }
    }

    val DeleteOutline: ImageVector by lazy {
        multiIcon("DeleteOutline") {
            s { moveTo(3f, 6f); horizontalLineToRelative(18f) }
            s { moveTo(8f, 6f); verticalLineTo(4f); arcToRelative(1f, 1f, 0f, false, true, 1f, -1f); horizontalLineToRelative(6f); arcToRelative(1f, 1f, 0f, false, true, 1f, 1f); verticalLineToRelative(2f) }
            s { moveTo(19f, 6f); lineToRelative(-1f, 14f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f); horizontalLineTo(8f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f); lineTo(5f, 6f) }
            s { moveTo(10f, 11f); verticalLineToRelative(6f) }
            s { moveTo(14f, 11f); verticalLineToRelative(6f) }
        }
    }

    val Person: ImageVector by lazy {
        multiIcon("Person") {
            s { moveTo(19f, 21f); verticalLineToRelative(-2f); arcToRelative(4f, 4f, 0f, false, false, -4f, -4f); horizontalLineTo(9f); arcToRelative(4f, 4f, 0f, false, false, -4f, 4f); verticalLineToRelative(2f) }
            s { moveTo(12f, 7f); moveToRelative(-4f, 0f); arcToRelative(4f, 4f, 0f, true, true, 8f, 0f); arcToRelative(4f, 4f, 0f, true, true, -8f, 0f) }
        }
    }

    val PersonAdd: ImageVector by lazy {
        multiIcon("PersonAdd") {
            s { moveTo(16f, 21f); verticalLineToRelative(-2f); arcToRelative(4f, 4f, 0f, false, false, -4f, -4f); horizontalLineTo(6f); arcToRelative(4f, 4f, 0f, false, false, -4f, 4f); verticalLineToRelative(2f) }
            s { moveTo(9f, 7f); moveToRelative(-4f, 0f); arcToRelative(4f, 4f, 0f, true, true, 8f, 0f); arcToRelative(4f, 4f, 0f, true, true, -8f, 0f) }
            s { moveTo(19f, 8f); verticalLineToRelative(6f) }
            s { moveTo(22f, 11f); horizontalLineToRelative(-6f) }
        }
    }

    val Keyboard: ImageVector by lazy {
        multiIcon("Keyboard") {
            s { moveTo(4f, 5f); horizontalLineToRelative(16f); arcToRelative(2f, 2f, 0f, false, true, 2f, 2f); verticalLineToRelative(10f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f); horizontalLineTo(4f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f); verticalLineTo(7f); arcToRelative(2f, 2f, 0f, false, true, 2f, -2f); close() }
            s { moveTo(6f, 9f); horizontalLineToRelative(0.01f) }
            s { moveTo(10f, 9f); horizontalLineToRelative(0.01f) }
            s { moveTo(14f, 9f); horizontalLineToRelative(0.01f) }
            s { moveTo(18f, 9f); horizontalLineToRelative(0.01f) }
            s { moveTo(7f, 13f); horizontalLineToRelative(0.01f) }
            s { moveTo(17f, 13f); horizontalLineToRelative(0.01f) }
            s { moveTo(8f, 15.5f); horizontalLineToRelative(8f) }
        }
    }

    val Bell: ImageVector by lazy {
        multiIcon("Bell") {
            s { moveTo(18f, 8f); arcTo(6f, 6f, 0f, false, false, 6f, 8f); curveToRelative(0f, 7f, -3f, 9f, -3f, 9f); horizontalLineToRelative(18f); curveToRelative(0f, 0f, -3f, -2f, -3f, -9f) }
            s { moveTo(13.73f, 21f); arcToRelative(2f, 2f, 0f, false, true, -3.46f, 0f) }
        }
    }

    val Crop: ImageVector by lazy {
        multiIcon("Crop") {
            s { moveTo(6f, 2f); verticalLineToRelative(14f); arcToRelative(2f, 2f, 0f, false, false, 2f, 2f); horizontalLineToRelative(14f) }
            s { moveTo(18f, 22f); verticalLineTo(8f); arcToRelative(2f, 2f, 0f, false, false, -2f, -2f); horizontalLineTo(2f) }
        }
    }

    val RotateRight: ImageVector by lazy {
        multiIcon("RotateRight") {
            s { moveTo(21f, 12f); arcToRelative(9f, 9f, 0f, true, true, -2.64f, -6.36f); lineTo(21f, 8f) }
            s { moveTo(21f, 3f); verticalLineToRelative(5f); horizontalLineToRelative(-5f) }
        }
    }

    val Reset: ImageVector by lazy {
        multiIcon("Reset") {
            // Corner brackets + center cross: clear "reset edits to original", distinct from rotate arrows.
            s { moveTo(4f, 8f); verticalLineTo(5f); arcToRelative(1f, 1f, 0f, false, true, 1f, -1f); horizontalLineTo(8f) }
            s { moveTo(16f, 4f); horizontalLineTo(19f); arcToRelative(1f, 1f, 0f, false, true, 1f, 1f); verticalLineTo(8f) }
            s { moveTo(20f, 16f); verticalLineTo(19f); arcToRelative(1f, 1f, 0f, false, true, -1f, 1f); horizontalLineTo(16f) }
            s { moveTo(8f, 20f); horizontalLineTo(5f); arcToRelative(1f, 1f, 0f, false, true, -1f, -1f); verticalLineTo(16f) }
            s { moveTo(9f, 9f); lineTo(15f, 15f) }
            s { moveTo(15f, 9f); lineTo(9f, 15f) }
        }
    }

    val ViewOnce: ImageVector by lazy {
        multiIcon("ViewOnce") {
            s { moveTo(12f, 3f); arcToRelative(9f, 9f, 0f, true, true, -0.01f, 0f) }
            s { moveTo(10.5f, 9.5f); lineTo(12.5f, 8f); verticalLineToRelative(8f) }
        }
    }
}

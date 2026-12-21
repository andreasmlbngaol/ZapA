package id.andreasmlbngaol.zap_a.ui.components

import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.em
import id.andreasmlbngaol.zap_a.data.MarkupSpanDto
import id.andreasmlbngaol.zap_a.openExternalUrl
import id.andreasmlbngaol.zap_a.ui.theme.LocalZapColors

/**
 * Renders pre-parsed WhatsApp markup spans from the Rust engine (`src/markup.rs`)
 * with clickable URLs, emails, and phone links plus bold/italic/strike/mono/mentions.
 */
@Composable
fun WhatsAppMarkupText(
    spans: List<MarkupSpanDto>,
    fallbackText: String,
    textColor: Color,
    isOutgoing: Boolean,
    style: TextStyle = LocalTextStyle.current,
    onLinkClick: (String) -> Unit = { url -> openExternalUrl(url) },
    selectable: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val ext = LocalZapColors.current
    val linkColor = ext.link
    val mentionColor = ext.mention
    val secondaryColor = textColor.copy(alpha = 0.72f)
    val monoBg = if (isOutgoing) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.85f)
    }

    val annotated = remember(spans, fallbackText, textColor, linkColor, mentionColor, monoBg) {
        buildAnnotatedString {
            if (spans.isEmpty()) {
                append(fallbackText)
                return@buildAnnotatedString
            }
            for (span in spans) {
                val decorations = buildList {
                    if (span.strike) add(TextDecoration.LineThrough)
                    if (span.link != null) add(TextDecoration.Underline)
                }
                val combinedDecoration = when {
                    decorations.isEmpty() -> TextDecoration.None
                    else -> TextDecoration.combine(decorations)
                }
                val color = when {
                    span.link != null -> linkColor
                    span.mention -> mentionColor
                    span.quote && span.text.startsWith("▎") -> secondaryColor
                    else -> textColor
                }
                val spanStyle = SpanStyle(
                    color = color,
                    fontWeight = if (span.bold || span.mention) FontWeight.Bold else null,
                    fontStyle = if (span.italic) FontStyle.Italic else null,
                    fontFamily = if (span.mono) FontFamily.Monospace else null,
                    fontSize = if (span.mono) 0.92.em else style.fontSize,
                    background = if (span.mono) monoBg else Color.Unspecified,
                    textDecoration = combinedDecoration,
                )

                val targetUrl = span.link
                if (targetUrl != null) {
                    val start = length
                    append(span.text)
                    val end = length
                    addLink(
                        LinkAnnotation.Clickable(
                            tag = "url",
                            styles = TextLinkStyles(
                                style = spanStyle,
                                hoveredStyle = spanStyle.copy(
                                    color = linkColor.copy(alpha = 0.82f),
                                    textDecoration = TextDecoration.Underline,
                                ),
                            ),
                            linkInteractionListener = { onLinkClick(targetUrl) },
                        ),
                        start = start,
                        end = end,
                    )
                } else {
                    val start = length
                    append(span.text)
                    addStyle(spanStyle, start = start, end = length)
                }
            }
        }
    }

    if (selectable) {
        SelectionContainer(modifier = modifier) {
            Text(
                text = annotated,
                style = style.copy(color = textColor),
            )
        }
    } else {
        Text(
            text = annotated,
            style = style.copy(color = textColor),
            modifier = modifier,
        )
    }
}

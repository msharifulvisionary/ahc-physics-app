package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.AcademicCyan
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurfaceTinted
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PracticalIndigo
import com.example.ui.theme.PracticalIndigoTint
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.containsBengali
import com.example.util.ExternalLinks

private sealed interface NewsBlock {
    data class Heading(val level: Int, val text: String) : NewsBlock
    data class Paragraph(val text: String) : NewsBlock
    data class BulletItem(val text: String) : NewsBlock
    data class NumberedItem(val numberLabel: String, val text: String) : NewsBlock
    data class Quote(val text: String) : NewsBlock
    data class ImageBlock(val url: String, val caption: String) : NewsBlock
    data object Divider : NewsBlock
}

/**
 * Strips raw Markdown tokens (especially literal `*`, `**`, `#`, `_`, backticks, link syntax)
 * cleanly for plain previews/excerpts/cards so users never see ugly star marks.
 */
fun stripMarkdownMarks(raw: String): String {
    if (raw.isBlank()) return ""
    var text = raw.replace("\r\n", "\n").replace("\r", "\n")
    // Convert markdown images ![alt](url) -> alt
    text = text.replace(Regex("""!\[([^]]*)]\([^)]+\)"""), "$1")
    // Convert markdown links [label](url) -> label
    text = text.replace(Regex("""\[([^]]+)]\([^)]+\)"""), "$1")
    // Strip heading hashes & blockquote prefixes per line
    text = text.lines().joinToString("\n") { line ->
        line.trimStart()
            .replace(Regex("""^#{1,6}\s*"""), "")
            .replace(Regex("""^>\s?"""), "")
            .replace(Regex("""^[-*+]\s+"""), "• ")
    }
    // Strip bold/italic/code markers completely
    text = text
        .replace("**", "")
        .replace("__", "")
        .replace("`", "")
        .replace(Regex("""(?<!\w)\*|\*(?!\w)"""), "")
        .replace(Regex("""(?<!\w)_|_(?!\w)"""), "")
        .replace("*", "")
    return text.replace(Regex("""\n{3,}"""), "\n\n").trim()
}

/**
 * Parses Markdown into structured reading blocks so NewsDetailScreen renders
 * clean Bengali/English typography without any literal `*` or `**` symbols.
 */
private fun parseNewsMarkdownBlocks(raw: String): List<NewsBlock> {
    if (raw.isBlank()) return emptyList()
    val lines = raw.replace("\r\n", "\n").replace("\r", "\n").lines()
    val blocks = mutableListOf<NewsBlock>()
    val paragraphBuffer = mutableListOf<String>()

    fun flushParagraph() {
        if (paragraphBuffer.isNotEmpty()) {
            val joined = paragraphBuffer.joinToString(" ").trim()
            if (joined.isNotBlank()) {
                blocks += NewsBlock.Paragraph(joined)
            }
            paragraphBuffer.clear()
        }
    }

    val headingRegex = Regex("""^(#{1,6})\s+(.+)$""")
    val bulletRegex = Regex("""^\s*[-*+•]\s+(.+)$""")
    val numberedRegex = Regex("""^\s*([\d০-৯]+)[.)]\s+(.+)$""")
    val quoteRegex = Regex("""^\s*>\s?(.*)$""")
    val imageRegex = Regex("""^!\[([^]]*)]\((https?://[^)\s]+|/[^)\s]+)\)\s*$""")
    val dividerRegex = Regex("""^\s*([-*_])\1{2,}\s*$""")

    for (rawLine in lines) {
        val trimmed = rawLine.trim()
        if (trimmed.isEmpty()) {
            flushParagraph()
            continue
        }

        dividerRegex.matchEntire(trimmed)?.let {
            flushParagraph()
            blocks += NewsBlock.Divider
            continue
        }

        imageRegex.matchEntire(trimmed)?.let { m ->
            flushParagraph()
            blocks += NewsBlock.ImageBlock(
                url = m.groupValues[2].trim(),
                caption = cleanImageCaption(m.groupValues[1].trim())
            )
            continue
        }

        headingRegex.matchEntire(trimmed)?.let { m ->
            flushParagraph()
            val level = m.groupValues[1].length
            val headingText = m.groupValues[2].trim()
            if (headingText.isNotEmpty()) {
                blocks += NewsBlock.Heading(level = level, text = headingText)
            }
            continue
        }

        bulletRegex.matchEntire(rawLine)?.let { m ->
            flushParagraph()
            blocks += NewsBlock.BulletItem(m.groupValues[1].trim())
            continue
        }

        numberedRegex.matchEntire(rawLine)?.let { m ->
            flushParagraph()
            blocks += NewsBlock.NumberedItem(
                numberLabel = m.groupValues[1],
                text = m.groupValues[2].trim()
            )
            continue
        }

        quoteRegex.matchEntire(rawLine)?.let { m ->
            flushParagraph()
            val q = m.groupValues[1].trim()
            if (q.isNotEmpty()) {
                blocks += NewsBlock.Quote(q)
            }
            continue
        }

        // Detect standalone emoji subheadings (e.g. "💡 এলইডি আসলে কী?")
        if (isStandaloneEmojiHeading(trimmed)) {
            flushParagraph()
            blocks += NewsBlock.Heading(level = 2, text = trimmed)
            continue
        }

        paragraphBuffer += trimmed
    }

    flushParagraph()
    return blocks
}

private fun isStandaloneEmojiHeading(line: String): Boolean {
    if (line.length !in 4..72) return false
    val firstCodePoint = Character.codePointAt(line, 0)
    val isSymbolOrEmoji = firstCodePoint >= 0x2600 ||
        Character.getType(firstCodePoint) == Character.OTHER_SYMBOL.toInt()
    return isSymbolOrEmoji && !line.endsWith("।") && !line.endsWith(".")
}

fun cleanImageCaption(raw: String): String {
    val cleaned = stripMarkdownMarks(raw).trim()
    if (cleaned.isEmpty()) return ""
    return cleaned
        .replace(Regex("""^(চিত্র\s*:\s*)+"""), "")
        .trim()
        .let { if (it.isNotEmpty()) "চিত্র: $it" else "" }
}

/**
 * Converts inline Markdown (`**bold**`, `__bold__`, `*italic*`, `` `code` ``, `[label](url)`)
 * into a clean Jetpack Compose [AnnotatedString] with proper Bengali/English font pairing
 * and NO leftover `*` or `**` characters.
 */
fun formatInlineMarkdown(
    raw: String,
    boldColor: Color = AcademicNavy,
    linkColor: Color = PracticalIndigo
): AnnotatedString {
    if (raw.isEmpty()) return AnnotatedString("")
    return buildAnnotatedString {
        var i = 0
        val n = raw.length

        fun appendStyledRun(segment: String, extraStyle: SpanStyle? = null) {
            if (segment.isEmpty()) return
            var idx = 0
            while (idx < segment.length) {
                val isBn = segment[idx] in '\u0980'..'\u09FF'
                var end = idx + 1
                while (end < segment.length) {
                    val ch = segment[end]
                    val chIsBn = ch in '\u0980'..'\u09FF' ||
                        (isBn && (ch == ' ' || ch == '।' || ch == '-' || ch == '–'))
                    if (chIsBn != isBn) break
                    end++
                }
                val part = segment.substring(idx, end)
                val baseFont = if (isBn) AnekBanglaFont else FrauncesFont
                val merged = (extraStyle ?: SpanStyle()).merge(SpanStyle(fontFamily = baseFont))
                pushStyle(merged)
                append(part)
                pop()
                idx = end
            }
        }

        while (i < n) {
            // Link: [label](url)
            if (raw[i] == '[') {
                val closeBracket = raw.indexOf(']', i + 1)
                if (closeBracket > i + 1 && closeBracket + 1 < n && raw[closeBracket + 1] == '(') {
                    val closeParen = raw.indexOf(')', closeBracket + 2)
                    if (closeParen > closeBracket + 2) {
                        val label = raw.substring(i + 1, closeBracket)
                        val url = raw.substring(closeBracket + 2, closeParen).trim()
                        val startOffset = length
                        appendStyledRun(
                            label,
                            SpanStyle(
                                color = linkColor,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = TextDecoration.Underline
                            )
                        )
                        addStringAnnotation(
                            tag = "URL",
                            annotation = url,
                            start = startOffset,
                            end = length
                        )
                        i = closeParen + 1
                        continue
                    }
                }
            }

            // Bold: **text** or __text__
            if (i + 1 < n && ((raw[i] == '*' && raw[i + 1] == '*') || (raw[i] == '_' && raw[i + 1] == '_'))) {
                val delim = raw.substring(i, i + 2)
                val endIdx = raw.indexOf(delim, i + 2)
                if (endIdx > i + 2) {
                    val inner = raw.substring(i + 2, endIdx)
                    // Strip any single nested * inside bold cleanly
                    val cleanInner = inner.replace("*", "")
                    appendStyledRun(
                        cleanInner,
                        SpanStyle(
                            fontWeight = FontWeight.Bold,
                            color = boldColor
                        )
                    )
                    i = endIdx + 2
                    continue
                } else {
                    // Unmatched ** — skip delimiter so no star shows!
                    i += 2
                    continue
                }
            }

            // Inline code: `code`
            if (raw[i] == '`') {
                val endIdx = raw.indexOf('`', i + 1)
                if (endIdx > i + 1) {
                    val codeText = raw.substring(i + 1, endIdx)
                    pushStyle(
                        SpanStyle(
                            fontFamily = if (containsBengali(codeText)) AnekBanglaFont else JetBrainsMono,
                            background = CardSurfaceTinted,
                            color = AcademicNavy,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    append(codeText)
                    pop()
                    i = endIdx + 1
                    continue
                } else {
                    i++
                    continue
                }
            }

            // Italic: *text*
            if (raw[i] == '*') {
                val endIdx = raw.indexOf('*', i + 1)
                if (endIdx > i + 1 && !raw.substring(i + 1, endIdx).contains('\n')) {
                    val inner = raw.substring(i + 1, endIdx)
                    appendStyledRun(
                        inner,
                        SpanStyle(fontStyle = FontStyle.Italic)
                    )
                    i = endIdx + 1
                    continue
                } else {
                    // Stray star — skip so no literal * ever renders!
                    i++
                    continue
                }
            }

            // Regular run until next markdown control char
            var nextControl = i + 1
            while (nextControl < n && raw[nextControl] !in charArrayOf('*', '_', '`', '[')) {
                nextControl++
            }
            val plain = raw.substring(i, nextControl)
            appendStyledRun(plain)
            i = nextControl
        }
    }
}

@Composable
fun RichMarkdownNewsBody(
    content: String,
    baseFontSizeSp: Float,
    onOpenImage: ((String, String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val blocks = remember(content) { parseNewsMarkdownBlocks(content) }
    val lineHeightSp = (baseFontSizeSp * 1.65f).sp

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        blocks.forEach { block ->
            when (block) {
                is NewsBlock.Heading -> {
                    val headingSize = when (block.level) {
                        1 -> (baseFontSizeSp + 5f).sp
                        2 -> (baseFontSizeSp + 3.5f).sp
                        else -> (baseFontSizeSp + 2f).sp
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = formatInlineMarkdown(block.text),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = if (containsBengali(block.text)) AnekBanglaFont else FrauncesFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = headingSize,
                            lineHeight = (headingSize.value * 1.38f).sp
                        ),
                        color = AcademicNavy
                    )
                }

                is NewsBlock.Paragraph -> {
                    Text(
                        text = formatInlineMarkdown(block.text),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = baseFontSizeSp.sp,
                            lineHeight = lineHeightSp
                        ),
                        color = InkPrimary
                    )
                }

                is NewsBlock.BulletItem -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = (baseFontSizeSp * 0.55f).dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(PracticalIndigo)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = formatInlineMarkdown(block.text),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = baseFontSizeSp.sp,
                                lineHeight = lineHeightSp
                            ),
                            color = InkPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                is NewsBlock.NumberedItem -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "${block.numberLabel}.",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = baseFontSizeSp.sp,
                                lineHeight = lineHeightSp
                            ),
                            color = PracticalIndigo,
                            modifier = Modifier.width(26.dp)
                        )
                        Text(
                            text = formatInlineMarkdown(block.text),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = baseFontSizeSp.sp,
                                lineHeight = lineHeightSp
                            ),
                            color = InkPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                is NewsBlock.Quote -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PracticalIndigoTint.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, PracticalIndigo.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .width(3.5.dp)
                                    .height(24.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(PracticalIndigo)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = formatInlineMarkdown(block.text),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = baseFontSizeSp.sp,
                                    lineHeight = lineHeightSp,
                                    fontStyle = FontStyle.Italic
                                ),
                                color = AcademicNavy,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                is NewsBlock.ImageBlock -> {
                    val resolvedUrl = ExternalLinks.resolveMediaUrl(block.url) ?: block.url
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AsyncImage(
                            model = resolvedUrl,
                            contentDescription = block.caption.ifBlank { "Article image" },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 10f)
                                .clip(RoundedCornerShape(14.dp))
                                .let { m ->
                                    if (onOpenImage != null) {
                                        m.clickable { onOpenImage(resolvedUrl, block.caption) }
                                    } else m
                                }
                        )
                        if (block.caption.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = block.caption,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontStyle = FontStyle.Italic
                                ),
                                color = InkSecondary
                            )
                        }
                    }
                }

                NewsBlock.Divider -> {
                    HorizontalDivider(color = SlateBorder)
                }
            }
        }
    }
}

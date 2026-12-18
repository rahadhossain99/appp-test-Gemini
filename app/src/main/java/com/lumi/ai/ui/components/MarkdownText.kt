package com.lumi.ai.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.lumi.ai.ui.icons.LumiIcons
import com.lumi.ai.ui.theme.LumiCodeTextStyle
import kotlinx.coroutines.delay

private sealed class MarkdownBlock {
    data class Heading(val level: Int, val text: String) : MarkdownBlock()
    data class Paragraph(val text: String) : MarkdownBlock()
    data class BulletItem(val text: String) : MarkdownBlock()
    data class NumberedItem(val number: String, val text: String) : MarkdownBlock()
    data class CodeBlock(val language: String, val code: String, val closed: Boolean) : MarkdownBlock()
}

@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    isStreaming: Boolean = false,
    reducedMotion: Boolean = false,
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val blocks = remember(markdown) { parseMarkdownBlocks(markdown) }
    val cursorAlpha = if (isStreaming && !reducedMotion) {
        val transition = rememberInfiniteTransition(label = "cursor_blink")
        val alpha by transition.animateFloat(
            initialValue = 1f,
            targetValue = 0.15f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 550),
                repeatMode = RepeatMode.Reverse
            ),
            label = "alpha"
        )
        alpha
    } else if (isStreaming) {
        0.9f
    } else {
        0f
    }

    val primary = MaterialTheme.colorScheme.primary
    val codeBg = MaterialTheme.colorScheme.surfaceContainerHigh
    val codeFg = MaterialTheme.colorScheme.onSurface

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        blocks.forEachIndexed { index, block ->
            val showCursor = isStreaming && index == blocks.lastIndex
            when (block) {
                is MarkdownBlock.Heading -> {
                    val style = when (block.level) {
                        1 -> MaterialTheme.typography.headlineSmall
                        2 -> MaterialTheme.typography.titleLarge
                        else -> MaterialTheme.typography.titleMedium
                    }
                    Text(
                        text = buildInlineAnnotated(block.text, primary, codeBg, codeFg, showCursor, cursorAlpha),
                        style = style,
                        color = textColor
                    )
                }

                is MarkdownBlock.Paragraph -> {
                    Text(
                        text = buildInlineAnnotated(block.text, primary, codeBg, codeFg, showCursor, cursorAlpha),
                        style = MaterialTheme.typography.bodyLarge,
                        color = textColor
                    )
                }

                is MarkdownBlock.BulletItem -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 10.dp, end = 10.dp)
                                .size(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(primary)
                        )
                        Text(
                            text = buildInlineAnnotated(block.text, primary, codeBg, codeFg, showCursor, cursorAlpha),
                            style = MaterialTheme.typography.bodyLarge,
                            color = textColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                is MarkdownBlock.NumberedItem -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 2.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "${block.number}.",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = primary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = buildInlineAnnotated(block.text, primary, codeBg, codeFg, showCursor, cursorAlpha),
                            style = MaterialTheme.typography.bodyLarge,
                            color = textColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                is MarkdownBlock.CodeBlock -> {
                    CodeFenceCard(
                        language = block.language,
                        code = block.code,
                        showCursor = showCursor,
                        cursorAlpha = cursorAlpha
                    )
                }
            }
        }
    }
}

@Composable
private fun CodeFenceCard(
    language: String,
    code: String,
    showCursor: Boolean,
    cursorAlpha: Float
) {
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1600)
            copied = false
        }
    }

    val containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val headerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val keywordColor = MaterialTheme.colorScheme.primary
    val stringColor = MaterialTheme.colorScheme.tertiary
    val commentColor = MaterialTheme.colorScheme.onSurfaceVariant
    val numberColor = MaterialTheme.colorScheme.secondary
    val baseColor = MaterialTheme.colorScheme.onSurface

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerColor)
                    .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = language.ifBlank { "code" },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(code))
                        copied = true
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = if (copied) LumiIcons.Check else LumiIcons.Copy,
                        contentDescription = if (copied) "কপি হয়েছে" else "কোড কপি করুন",
                        tint = if (copied) keywordColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            val highlighted = remember(code, keywordColor, stringColor, commentColor, numberColor, baseColor) {
                highlightCode(code, keywordColor, stringColor, commentColor, numberColor, baseColor)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(14.dp)
            ) {
                val rendered = if (showCursor) {
                    buildAnnotatedString {
                        append(highlighted)
                        withStyle(SpanStyle(color = keywordColor.copy(alpha = cursorAlpha))) {
                            append(" ▌")
                        }
                    }
                } else {
                    highlighted
                }
                Text(
                    text = rendered,
                    style = LumiCodeTextStyle,
                    color = baseColor
                )
            }
        }
    }
}

private fun parseMarkdownBlocks(input: String): List<MarkdownBlock> {
    val lines = input.replace("\r\n", "\n").split("\n")
    val blocks = mutableListOf<MarkdownBlock>()
    val paragraphBuffer = mutableListOf<String>()

    fun flushParagraph() {
        if (paragraphBuffer.isNotEmpty()) {
            blocks.add(MarkdownBlock.Paragraph(paragraphBuffer.joinToString("\n")))
            paragraphBuffer.clear()
        }
    }

    var i = 0
    while (i < lines.size) {
        val line = lines[i]
        val trimmed = line.trimStart()

        if (trimmed.startsWith("```")) {
            flushParagraph()
            val lang = trimmed.removePrefix("```").trim()
            val codeLines = mutableListOf<String>()
            i++
            var closed = false
            while (i < lines.size) {
                if (lines[i].trimStart().startsWith("```")) {
                    closed = true
                    i++
                    break
                }
                codeLines.add(lines[i])
                i++
            }
            blocks.add(MarkdownBlock.CodeBlock(lang, codeLines.joinToString("\n"), closed))
            continue
        }

        if (trimmed.isBlank()) {
            flushParagraph()
            i++
            continue
        }

        val headingMatch = Regex("^(#{1,3})\\s+(.+)$").find(trimmed)
        if (headingMatch != null) {
            flushParagraph()
            blocks.add(
                MarkdownBlock.Heading(
                    level = headingMatch.groupValues[1].length,
                    text = headingMatch.groupValues[2].trim()
                )
            )
            i++
            continue
        }

        if (trimmed.startsWith("- ") || trimmed.startsWith("* ")) {
            flushParagraph()
            blocks.add(MarkdownBlock.BulletItem(trimmed.drop(2).trim()))
            i++
            continue
        }

        val numMatch = Regex("^(\\d+)\\.\\s+(.+)$").find(trimmed)
        if (numMatch != null) {
            flushParagraph()
            blocks.add(
                MarkdownBlock.NumberedItem(
                    number = numMatch.groupValues[1],
                    text = numMatch.groupValues[2].trim()
                )
            )
            i++
            continue
        }

        paragraphBuffer.add(line)
        i++
    }

    flushParagraph()
    return blocks
}

private fun buildInlineAnnotated(
    text: String,
    accentColor: Color,
    codeBg: Color,
    codeFg: Color,
    showCursor: Boolean,
    cursorAlpha: Float
): AnnotatedString = buildAnnotatedString {
    var idx = 0
    while (idx < text.length) {
        when {
            text.startsWith("**", idx) -> {
                val end = text.indexOf("**", idx + 2)
                if (end != -1) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(text.substring(idx + 2, end))
                    }
                    idx = end + 2
                } else {
                    append(text[idx])
                    idx++
                }
            }

            text[idx] == '`' -> {
                val end = text.indexOf('`', idx + 1)
                if (end != -1) {
                    withStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            background = codeBg,
                            color = codeFg
                        )
                    ) {
                        append(" ${text.substring(idx + 1, end)} ")
                    }
                    idx = end + 1
                } else {
                    append(text[idx])
                    idx++
                }
            }

            text[idx] == '*' && !text.startsWith("* ", idx) -> {
                val end = text.indexOf('*', idx + 1)
                if (end != -1 && end > idx + 1) {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                        append(text.substring(idx + 1, end))
                    }
                    idx = end + 1
                } else {
                    append(text[idx])
                    idx++
                }
            }

            else -> {
                append(text[idx])
                idx++
            }
        }
    }

    if (showCursor) {
        withStyle(SpanStyle(color = accentColor.copy(alpha = cursorAlpha), fontWeight = FontWeight.Bold)) {
            append(" ▌")
        }
    }
}

private val codeKeywords = setOf(
    "fun", "val", "var", "class", "object", "interface", "enum", "data", "sealed",
    "return", "if", "else", "when", "for", "while", "try", "catch", "finally",
    "import", "package", "private", "public", "override", "suspend", "true", "false",
    "null", "const", "def", "lambda", "async", "await", "function", "let"
)

private val codeTokenRegex = Regex(
    """(//[^\n]*|#[^\n]*|"(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*'|@[A-Za-z_]\w*|\b[A-Za-z_]\w*\b|\b\d+(?:\.\d+)?\b)"""
)

private fun highlightCode(
    code: String,
    keywordColor: Color,
    stringColor: Color,
    commentColor: Color,
    numberColor: Color,
    baseColor: Color
): AnnotatedString = buildAnnotatedString {
    var lastEnd = 0
    for (match in codeTokenRegex.findAll(code)) {
        if (match.range.first > lastEnd) {
            withStyle(SpanStyle(color = baseColor)) {
                append(code.substring(lastEnd, match.range.first))
            }
        }
        val token = match.value
        val style = when {
            token.startsWith("//") || token.startsWith("#") ->
                SpanStyle(color = commentColor, fontStyle = FontStyle.Italic)
            token.startsWith("\"") || token.startsWith("'") ->
                SpanStyle(color = stringColor)
            token.startsWith("@") ->
                SpanStyle(color = keywordColor, fontWeight = FontWeight.Medium)
            token in codeKeywords ->
                SpanStyle(color = keywordColor, fontWeight = FontWeight.SemiBold)
            token.first().isDigit() ->
                SpanStyle(color = numberColor)
            else -> SpanStyle(color = baseColor)
        }
        withStyle(style) { append(token) }
        lastEnd = match.range.last + 1
    }
    if (lastEnd < code.length) {
        withStyle(SpanStyle(color = baseColor)) {
            append(code.substring(lastEnd))
        }
    }
}

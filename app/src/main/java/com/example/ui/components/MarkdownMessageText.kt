package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.TextPrimary

sealed class MarkdownBlock {
    data class Heading(val level: Int, val text: String) : MarkdownBlock()
    data class ListItem(val prefix: String, val text: String) : MarkdownBlock()
    data class Paragraph(val text: String) : MarkdownBlock()
}

/**
 * Safely parses raw text with markdown formatting (bold, italic, code, lists, headings)
 * into structured Compose blocks and AnnotatedStrings so literal syntax like '**' or '###'
 * is never rendered as raw text.
 */
@Composable
fun MarkdownMessageText(
    markdown: String,
    modifier: Modifier = Modifier,
    textColor: Color = TextPrimary,
    isUser: Boolean = false
) {
    val blocks = remember(markdown) { parseMarkdownBlocks(markdown) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        blocks.forEach { block ->
            when (block) {
                is MarkdownBlock.Heading -> {
                    Text(
                        text = buildMarkdownAnnotatedString(block.text, defaultColor = if (isUser) TextPrimary else ElectricLime),
                        style = if (block.level <= 2) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleSmall,
                        color = if (isUser) TextPrimary else ElectricLime,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 22.sp,
                        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                    )
                }
                is MarkdownBlock.ListItem -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 2.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = block.prefix,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isUser) TextPrimary else ElectricLime,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text(
                            text = buildMarkdownAnnotatedString(block.text, defaultColor = textColor),
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor,
                            lineHeight = 20.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                is MarkdownBlock.Paragraph -> {
                    Text(
                        text = buildMarkdownAnnotatedString(block.text, defaultColor = textColor),
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor,
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}

/**
 * Splits markdown text into distinct blocks (Headings, List Items, Paragraphs).
 */
fun parseMarkdownBlocks(rawText: String): List<MarkdownBlock> {
    if (rawText.isBlank()) return emptyList()

    val lines = rawText.lines()
    val blocks = mutableListOf<MarkdownBlock>()
    val currentParagraph = StringBuilder()

    fun flushParagraph() {
        if (currentParagraph.isNotBlank()) {
            blocks.add(MarkdownBlock.Paragraph(currentParagraph.toString().trim()))
            currentParagraph.clear()
        }
    }

    for (line in lines) {
        val trimmed = line.trim()
        if (trimmed.isEmpty()) {
            flushParagraph()
            continue
        }

        // Heading detection
        if (trimmed.startsWith("#")) {
            flushParagraph()
            val level = trimmed.takeWhile { it == '#' }.length
            val headingText = trimmed.removePrefix("#".repeat(level)).trim()
            blocks.add(MarkdownBlock.Heading(level, headingText))
            continue
        }

        // Bullet list detection (•, -, *)
        if (trimmed.startsWith("• ") || trimmed.startsWith("- ") || trimmed.startsWith("* ")) {
            flushParagraph()
            val prefix = trimmed.substring(0, 1)
            val itemText = trimmed.substring(2).trim()
            blocks.add(MarkdownBlock.ListItem(prefix, itemText))
            continue
        }

        // Numbered list detection (e.g. "1. ", "2. ")
        val numberedMatch = Regex("""^(\d+\.)\s+(.+)""").find(trimmed)
        if (numberedMatch != null) {
            flushParagraph()
            val prefix = numberedMatch.groupValues[1]
            val itemText = numberedMatch.groupValues[2].trim()
            blocks.add(MarkdownBlock.ListItem(prefix, itemText))
            continue
        }

        // Regular line part of paragraph
        if (currentParagraph.isNotEmpty()) {
            currentParagraph.append("\n")
        }
        currentParagraph.append(trimmed)
    }

    flushParagraph()
    return blocks
}

/**
 * Parses inline markdown: **bold**, *italic*, `code` into a styled AnnotatedString.
 */
@Composable
fun buildMarkdownAnnotatedString(text: String, defaultColor: Color = TextPrimary): AnnotatedString {
    return buildAnnotatedString {
        var i = 0
        val len = text.length

        while (i < len) {
            // Bold check: **text**
            if (i + 1 < len && text[i] == '*' && text[i + 1] == '*') {
                val end = text.indexOf("**", i + 2)
                if (end != -1) {
                    val boldContent = text.substring(i + 2, end)
                    pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                    append(boldContent)
                    pop()
                    i = end + 2
                    continue
                }
            }

            // Inline code check: `code`
            if (text[i] == '`') {
                val end = text.indexOf('`', i + 1)
                if (end != -1) {
                    val codeContent = text.substring(i + 1, end)
                    pushStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            background = Color(0x33FFFFFF),
                            fontWeight = FontWeight.Medium
                        )
                    )
                    append(codeContent)
                    pop()
                    i = end + 1
                    continue
                }
            }

            // Italic check: *text* (single asterisk, not followed or preceded by another)
            if (text[i] == '*' && (i + 1 == len || text[i + 1] != '*')) {
                val end = text.indexOf('*', i + 1)
                if (end != -1 && (end + 1 == len || text[end + 1] != '*')) {
                    val italicContent = text.substring(i + 1, end)
                    pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                    append(italicContent)
                    pop()
                    i = end + 1
                    continue
                }
            }

            // Regular character
            append(text[i])
            i++
        }
    }
}

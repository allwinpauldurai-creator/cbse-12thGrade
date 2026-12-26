package com.cbse12.guide.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp

/** The small Markdown subset the guides use: #/##/### headings, "- " bullets, "> " tips, **bold**. */
sealed interface Block {
    data class Heading(val level: Int, val text: String) : Block
    /** A list item; [marker] is "•" for "- " items or "3." for numbered ones. */
    data class Bullet(val text: String, val depth: Int, val marker: String = "•") : Block
    data class Tip(val text: String) : Block
    data class Paragraph(val text: String) : Block
}

object MarkdownParser {
    fun parse(source: String): List<Block> {
        val blocks = mutableListOf<Block>()
        val para = StringBuilder()
        fun flush() {
            if (para.isNotBlank()) blocks += Block.Paragraph(para.toString().trim())
            para.clear()
        }
        for (raw in source.lines()) {
            val line = raw.trimEnd()
            val trimmed = line.trimStart()
            val heading = Regex("^(#{1,3}) +(.*)$").find(trimmed)
            val numbered = Regex("^(\\d{1,2}\\.) +(.*)$").find(trimmed)
            when {
                trimmed.isEmpty() -> flush()
                heading != null -> {
                    flush(); blocks += Block.Heading(heading.groupValues[1].length, heading.groupValues[2])
                }
                trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                    flush(); blocks += Block.Bullet(trimmed.drop(2), (line.length - trimmed.length) / 2)
                }
                numbered != null -> {
                    flush()
                    blocks += Block.Bullet(
                        numbered.groupValues[2], (line.length - trimmed.length) / 2, numbered.groupValues[1],
                    )
                }
                trimmed.startsWith(">") -> {
                    flush()
                    val text = trimmed.removePrefix(">").trim()
                    val last = blocks.lastOrNull()
                    if (last is Block.Tip) blocks[blocks.lastIndex] = Block.Tip(last.text + "\n" + text)
                    else blocks += Block.Tip(text)
                }
                else -> {
                    val last = blocks.lastOrNull()
                    // A wrapped bullet line continues the bullet.
                    if (para.isEmpty() && last is Block.Bullet && raw.startsWith("  ")) {
                        blocks[blocks.lastIndex] = last.copy(text = last.text + " " + trimmed)
                    } else {
                        if (para.isNotEmpty()) para.append(' ')
                        para.append(trimmed)
                    }
                }
            }
        }
        flush()
        return blocks
    }

    /** Turns **bold** into bold spans. */
    fun inline(text: String): AnnotatedString = buildAnnotatedString {
        val parts = text.split("**")
        parts.forEachIndexed { i, part ->
            if (i % 2 == 1 && i < parts.lastIndex) withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(part) }
            else append(if (i % 2 == 1) "**$part" else part)
        }
    }
}

@Composable
fun MarkdownText(source: String, modifier: Modifier = Modifier) {
    val blocks = MarkdownParser.parse(source)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        blocks.forEach { b ->
            when (b) {
                is Block.Heading -> Text(
                    MarkdownParser.inline(b.text),
                    style = when (b.level) {
                        1 -> MaterialTheme.typography.headlineSmall
                        2 -> MaterialTheme.typography.titleLarge
                        else -> MaterialTheme.typography.titleMedium
                    },
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = if (b.level <= 2) 12.dp else 4.dp),
                )
                is Block.Bullet -> Row(Modifier.padding(start = (b.depth * 16).dp)) {
                    Text(b.marker, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.width(8.dp))
                    Text(MarkdownParser.inline(b.text), style = MaterialTheme.typography.bodyLarge)
                }
                is Block.Tip -> Text(
                    MarkdownParser.inline(b.text),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.tertiaryContainer, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                )
                is Block.Paragraph -> Text(MarkdownParser.inline(b.text), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

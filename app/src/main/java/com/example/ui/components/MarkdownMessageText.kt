package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NexonCyanBlue

@Composable
fun MarkdownMessageText(
    markdown: String,
    isStreaming: Boolean = false,
    modifier: Modifier = Modifier
) {
    val blocks = remember(markdown) { parseMarkdownBlocks(markdown) }
    val inlineCodeBg = MaterialTheme.colorScheme.surfaceContainerHigh
    val primaryAccent = MaterialTheme.colorScheme.primary
    val mathAccent = NexonCyanBlue

    SelectionContainer(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            blocks.forEachIndexed { blockIndex, block ->
                val isLastBlock = blockIndex == blocks.lastIndex
                val cursorSuffix = if (isStreaming && isLastBlock) " ▍" else ""

                when (block) {
                    is MarkdownBlock.Heading -> {
                        val style = when (block.level) {
                            1 -> MaterialTheme.typography.titleLarge
                            2 -> MaterialTheme.typography.titleMedium
                            else -> MaterialTheme.typography.titleSmall
                        }
                        Text(
                            text = parseInlineMarkdownWithMath(
                                text = block.text + cursorSuffix,
                                codeBg = inlineCodeBg,
                                accentColor = primaryAccent,
                                mathColor = mathAccent,
                                codeFontFamily = JetBrainsMonoFontFamily
                            ),
                            style = style.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    is MarkdownBlock.BulletItem -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp)
                        ) {
                            Text(
                                text = block.marker,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                block.parts.forEachIndexed { partIndex, part ->
                                    val partCursor = if (
                                        isStreaming && isLastBlock && partIndex == block.parts.lastIndex &&
                                        part is BulletContentPart.Text
                                    ) {
                                        " ▍"
                                    } else {
                                        ""
                                    }
                                    when (part) {
                                        is BulletContentPart.Text -> {
                                            Text(
                                                text = parseInlineMarkdownWithMath(
                                                    text = part.text + partCursor,
                                                    codeBg = inlineCodeBg,
                                                    accentColor = primaryAccent,
                                                    mathColor = mathAccent,
                                                    codeFontFamily = JetBrainsMonoFontFamily
                                                ),
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        is BulletContentPart.Math -> {
                                            KatexEquationView(latex = part.latex)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is MarkdownBlock.MathBlock -> {
                        KatexEquationView(latex = block.latex)
                    }

                    is MarkdownBlock.CodeBlock -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            tonalElevation = 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                if (block.language.isNotBlank()) {
                                    Text(
                                        text = block.language.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                ) {
                                    Text(
                                        text = block.code,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    is MarkdownBlock.Paragraph -> {
                        Text(
                            text = parseInlineMarkdownWithMath(
                                text = block.text + cursorSuffix,
                                codeBg = inlineCodeBg,
                                accentColor = primaryAccent,
                                mathColor = mathAccent,
                                codeFontFamily = JetBrainsMonoFontFamily
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (isStreaming && (blocks.isEmpty() || blocks.last() is MarkdownBlock.MathBlock || blocks.last() is MarkdownBlock.CodeBlock)) {
                Text(
                    text = "▍",
                    style = MaterialTheme.typography.bodyLarge,
                    color = mathAccent
                )
            }
        }
    }
}

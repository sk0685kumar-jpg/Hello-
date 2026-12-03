package com.example

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.example.ui.components.BulletContentPart
import com.example.ui.components.MarkdownBlock
import com.example.ui.components.latexToReadableUnicode
import com.example.ui.components.parseInlineMarkdownWithMath
import com.example.ui.components.parseMarkdownBlocks
import com.example.ui.components.renderReadablePreviewText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val D = "$"
private const val DD = "$$"

class MathMarkdownParserTest {

    @Test
    fun `display math block V equals R times I extracts MathBlock without raw delimiters`() {
        val input = "ओम का नियम (Ohm's Law):\n${DD}V = R \\times I${DD}\nयहाँ ${D}V${D} वोल्टेज है।"

        val blocks = parseMarkdownBlocks(input)
        assertTrue(blocks.any { it is MarkdownBlock.MathBlock && it.latex == "V = R \\times I" })

        val preview = renderReadablePreviewText(input)
        assertFalse(preview.contains(DD))
        assertFalse(preview.contains("\\times"))
        assertTrue(preview.contains("V = R × I"))
        assertTrue(preview.contains("ओम का नियम"))
    }

    @Test
    fun `multiline display math and bracket display math are parsed cleanly`() {
        val input = "$DD\nE = m c^2\n$DD\nऔर द्विघात सूत्र:\n\\[\nx = \\frac{-b \\pm \\sqrt{b^2 - 4ac}}{2a}\n\\]"

        val blocks = parseMarkdownBlocks(input)
        val mathBlocks = blocks.filterIsInstance<MarkdownBlock.MathBlock>()
        assertEquals(2, mathBlocks.size)
        assertEquals("E = m c^2", mathBlocks[0].latex)
        assertEquals("x = \\frac{-b \\pm \\sqrt{b^2 - 4ac}}{2a}", mathBlocks[1].latex)

        val preview = renderReadablePreviewText(input)
        assertFalse(preview.contains("\\["))
        assertFalse(preview.contains("\\]"))
        assertFalse(preview.contains("\\frac"))
        assertTrue(preview.contains("±"))
        assertTrue(preview.contains("√"))
    }

    @Test
    fun `inline complex fraction inside bullet promotes to KaTeX math part`() {
        val input = "- प्रतिरोध का सूत्र: ${D}R = \\frac{V}{I}${D} होता है।"

        val blocks = parseMarkdownBlocks(input)
        assertEquals(1, blocks.size)
        val bullet = blocks.first() as MarkdownBlock.BulletItem
        assertTrue(bullet.parts.any { it is BulletContentPart.Math && it.latex == "R = \\frac{V}{I}" })
    }

    @Test
    fun `inline math formats symbols and scripts cleanly without raw dollar signs`() {
        val styled = parseInlineMarkdownWithMath(
            text = "Formula is ${D}V = R \\times I${D} and area is ${D}\\pi r^2${D} with ${D}H_2O${D}",
            codeBg = Color.DarkGray,
            accentColor = Color.Cyan,
            mathColor = Color.Cyan,
            codeFontFamily = FontFamily.Monospace
        ).text

        assertFalse(styled.contains(D))
        assertFalse(styled.contains("\\times"))
        assertFalse(styled.contains("\\pi"))
        assertTrue(styled.contains("V = R × I"))
        assertTrue(styled.contains("π r2"))
        assertTrue(styled.contains("H2O"))
    }

    @Test
    fun `unclosed streaming display math does not expose raw dollar delimiters`() {
        val partial = "Ohm's Law:\n${DD}V = R \\times I"
        val blocks = parseMarkdownBlocks(partial)
        assertTrue(blocks.any { it is MarkdownBlock.MathBlock && it.latex == "V = R \\times I" })

        val preview = renderReadablePreviewText(partial)
        assertFalse(preview.contains(DD))
        assertTrue(preview.contains("V = R × I"))
    }

    @Test
    fun `currency values like 100 and 200 are preserved`() {
        val styled = parseInlineMarkdownWithMath(
            text = "Book price is ${D}100 and bag is ${D}200.",
            codeBg = Color.DarkGray,
            accentColor = Color.Cyan,
            mathColor = Color.Cyan,
            codeFontFamily = FontFamily.Monospace
        ).text

        assertEquals("Book price is ${D}100 and bag is ${D}200.", styled)
    }

    @Test
    fun `latexToReadableUnicode handles common symbols`() {
        val converted = latexToReadableUnicode("\\Delta x \\ge \\frac{a + b}{2} \\rightarrow \\infty")
        assertEquals("Δ x ≥ (a + b)/2 → ∞", converted)
    }
}

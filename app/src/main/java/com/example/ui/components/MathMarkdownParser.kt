package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp

sealed interface MarkdownBlock {
    data class Heading(val level: Int, val text: String) : MarkdownBlock
    data class BulletItem(val marker: String, val parts: List<BulletContentPart>) : MarkdownBlock
    data class Paragraph(val text: String) : MarkdownBlock
    data class CodeBlock(val language: String, val code: String) : MarkdownBlock
    data class MathBlock(val latex: String) : MarkdownBlock
}

sealed interface BulletContentPart {
    data class Text(val text: String) : BulletContentPart
    data class Math(val latex: String) : BulletContentPart
}

private val COMPLEX_LATEX_HINT_REGEX = Regex(
    """\\(?:frac|dfrac|tfrac|cfrac|sqrt|sum|int|iint|iiint|oint|prod|lim|binom|tbinom|dbinom|begin|overline|underline|overrightarrow|overleftarrow|vec|hat|bar|widetilde|widehat|xrightarrow|xleftarrow|underset|overset|stackrel|cases|pmatrix|bmatrix|vmatrix|array|ce)\b"""
)

private val STANDALONE_BARE_LATEX_REGEX = Regex(
    """^\\(?:frac|dfrac|tfrac|sqrt|sum|int|prod|lim|binom|begin)\b.*"""
)

private val BARE_INLINE_LATEX_COMMANDS = listOf(
    "\\leftrightarrow" to "↔",
    "\\Leftrightarrow" to "⇔",
    "\\rightarrow" to "→",
    "\\leftarrow" to "←",
    "\\Rightarrow" to "⇒",
    "\\Leftarrow" to "⇐",
    "\\mapsto" to "↦",
    "\\times" to "×",
    "\\cdot" to "·",
    "\\div" to "÷",
    "\\pm" to "±",
    "\\mp" to "∓",
    "\\approx" to "≈",
    "\\neq" to "≠",
    "\\ne" to "≠",
    "\\leq" to "≤",
    "\\le" to "≤",
    "\\geq" to "≥",
    "\\ge" to "≥",
    "\\equiv" to "≡",
    "\\propto" to "∝",
    "\\infty" to "∞",
    "\\degree" to "°",
    "\\angle" to "∠",
    "\\triangle" to "△",
    "\\perp" to "⊥",
    "\\parallel" to "∥",
    "\\therefore" to "∴",
    "\\because" to "∵",
    "\\forall" to "∀",
    "\\exists" to "∃",
    "\\notin" to "∉",
    "\\subset" to "⊂",
    "\\subseteq" to "⊆",
    "\\supset" to "⊃",
    "\\cup" to "∪",
    "\\cap" to "∩",
    "\\in" to "∈",
    "\\Delta" to "Δ",
    "\\Sigma" to "Σ",
    "\\Omega" to "Ω",
    "\\Theta" to "Θ",
    "\\Lambda" to "Λ",
    "\\Phi" to "Φ",
    "\\Psi" to "Ψ",
    "\\Gamma" to "Γ",
    "\\alpha" to "α",
    "\\beta" to "β",
    "\\gamma" to "γ",
    "\\delta" to "δ",
    "\\epsilon" to "ε",
    "\\varepsilon" to "ε",
    "\\zeta" to "ζ",
    "\\eta" to "η",
    "\\theta" to "θ",
    "\\iota" to "ι",
    "\\kappa" to "κ",
    "\\lambda" to "λ",
    "\\mu" to "μ",
    "\\nu" to "ν",
    "\\xi" to "ξ",
    "\\pi" to "π",
    "\\rho" to "ρ",
    "\\sigma" to "σ",
    "\\tau" to "τ",
    "\\phi" to "φ",
    "\\varphi" to "φ",
    "\\chi" to "χ",
    "\\psi" to "ψ",
    "\\omega" to "ω",
    "\\hbar" to "ℏ",
    "\\ell" to "ℓ",
    "\\partial" to "∂",
    "\\nabla" to "∇",
    "\\ldots" to "…",
    "\\cdots" to "⋯",
    "\\dots" to "…",
    "\\star" to "★",
    "\\ast" to "∗",
    "\\circ" to "°",
    "\\to" to "→"
)

fun parseMarkdownBlocks(input: String): List<MarkdownBlock> {
    if (input.isBlank()) return emptyList()

    val lines = input.replace("\r\n", "\n").lines()
    val rawBlocks = mutableListOf<MarkdownBlock>()
    val paragraphBuffer = mutableListOf<String>()

    var inCodeBlock = false
    var codeLang = ""
    val codeBuffer = mutableListOf<String>()

    var inMathBlock = false
    var mathClosingDelimiter = "$$"
    val mathBuffer = mutableListOf<String>()

    fun flushParagraph() {
        if (paragraphBuffer.isNotEmpty()) {
            rawBlocks.add(MarkdownBlock.Paragraph(paragraphBuffer.joinToString("\n")))
            paragraphBuffer.clear()
        }
    }

    fun flushMathBlock() {
        val expr = mathBuffer.joinToString("\n").trim()
        if (expr.isNotEmpty()) {
            rawBlocks.add(MarkdownBlock.MathBlock(expr))
        }
        mathBuffer.clear()
        inMathBlock = false
    }

    for (line in lines) {
        val trimmed = line.trim()

        if (inMathBlock) {
            val closeIdx = line.indexOf(mathClosingDelimiter)
            if (closeIdx != -1) {
                val beforeClose = line.substring(0, closeIdx).trim()
                if (beforeClose.isNotEmpty()) {
                    mathBuffer.add(beforeClose)
                }
                flushMathBlock()
                val afterClose = line.substring(closeIdx + mathClosingDelimiter.length).trim()
                if (afterClose.isNotEmpty()) {
                    paragraphBuffer.add(afterClose)
                }
            } else {
                mathBuffer.add(line)
            }
            continue
        }

        if (trimmed.startsWith("```")) {
            if (!inCodeBlock) {
                flushParagraph()
                inCodeBlock = true
                codeLang = trimmed.removePrefix("```").trim()
                codeBuffer.clear()
            } else {
                rawBlocks.add(MarkdownBlock.CodeBlock(codeLang, codeBuffer.joinToString("\n")))
                inCodeBlock = false
                codeLang = ""
                codeBuffer.clear()
            }
            continue
        }

        if (inCodeBlock) {
            codeBuffer.add(line)
            continue
        }

        // Handle pure multi-line display math start: $$ or \[
        if (trimmed == "$$" || trimmed == "\\[") {
            flushParagraph()
            inMathBlock = true
            mathClosingDelimiter = if (trimmed == "$$") "$$" else "\\]"
            mathBuffer.clear()
            continue
        }

        if (trimmed.startsWith("$$") && trimmed.indexOf("$$", startIndex = 2) == -1) {
            flushParagraph()
            inMathBlock = true
            mathClosingDelimiter = "$$"
            mathBuffer.clear()
            val afterOpen = trimmed.removePrefix("$$").trim()
            if (afterOpen.isNotEmpty()) mathBuffer.add(afterOpen)
            continue
        }

        if (trimmed.startsWith("\\[") && !trimmed.contains("\\]")) {
            flushParagraph()
            inMathBlock = true
            mathClosingDelimiter = "\\]"
            mathBuffer.clear()
            val afterOpen = trimmed.removePrefix("\\[").trim()
            if (afterOpen.isNotEmpty()) mathBuffer.add(afterOpen)
            continue
        }

        if (trimmed.isEmpty()) {
            flushParagraph()
            continue
        }

        when {
            trimmed.startsWith("### ") -> {
                flushParagraph()
                rawBlocks.add(MarkdownBlock.Heading(3, trimmed.removePrefix("### ").trim()))
            }
            trimmed.startsWith("## ") -> {
                flushParagraph()
                rawBlocks.add(MarkdownBlock.Heading(2, trimmed.removePrefix("## ").trim()))
            }
            trimmed.startsWith("# ") -> {
                flushParagraph()
                rawBlocks.add(MarkdownBlock.Heading(1, trimmed.removePrefix("# ").trim()))
            }
            trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                flushParagraph()
                val body = trimmed.drop(2).trim()
                rawBlocks.add(MarkdownBlock.BulletItem("•", splitIntoBulletParts(body)))
            }
            trimmed.matches(Regex("^\\d+\\.\\s+.*")) -> {
                flushParagraph()
                val dotIndex = trimmed.indexOf('.')
                val marker = trimmed.substring(0, dotIndex + 1)
                val body = trimmed.substring(dotIndex + 1).trim()
                rawBlocks.add(MarkdownBlock.BulletItem(marker, splitIntoBulletParts(body)))
            }
            STANDALONE_BARE_LATEX_REGEX.matches(trimmed) && !trimmed.contains("$") -> {
                flushParagraph()
                rawBlocks.add(MarkdownBlock.MathBlock(trimmed))
            }
            else -> {
                paragraphBuffer.add(line)
            }
        }
    }

    if (inMathBlock) {
        flushMathBlock()
    }
    if (inCodeBlock && codeBuffer.isNotEmpty()) {
        rawBlocks.add(MarkdownBlock.CodeBlock(codeLang, codeBuffer.joinToString("\n")))
    }
    flushParagraph()

    // Second pass: expand embedded $$...$$, \[...\], or complex 2D inline LaTeX inside Paragraphs
    val expanded = mutableListOf<MarkdownBlock>()
    for (block in rawBlocks) {
        when (block) {
            is MarkdownBlock.Paragraph -> {
                val parts = splitTextAndDisplayMath(block.text)
                for (part in parts) {
                    when (part) {
                        is BulletContentPart.Text -> {
                            val clean = part.text.trim()
                            if (clean.isNotEmpty()) {
                                expanded.add(MarkdownBlock.Paragraph(clean))
                            }
                        }
                        is BulletContentPart.Math -> {
                            expanded.add(MarkdownBlock.MathBlock(part.latex))
                        }
                    }
                }
            }
            else -> expanded.add(block)
        }
    }
    return expanded
}

private fun splitIntoBulletParts(text: String): List<BulletContentPart> {
    val parts = splitTextAndDisplayMath(text)
    return if (parts.isEmpty()) listOf(BulletContentPart.Text(text)) else parts
}

/**
 * Splits text into normal inline text runs and KaTeX display math blocks.
 * Promotes:
 * 1) Any `$$...$$` or `\[...\]` expression
 * 2) Any inline `$...$` or `\(...\)` expression that uses 2D layout commands like `\frac`, `\sqrt`, `\sum`, `\int`, `\begin{...}`, etc.
 * 3) Any unclosed trailing `$$...` or `\[...` during streaming so raw delimiters never appear.
 */
internal fun splitTextAndDisplayMath(text: String): List<BulletContentPart> {
    val result = mutableListOf<BulletContentPart>()
    val textBuf = StringBuilder()

    fun flushText() {
        val current = textBuf.toString().trim()
        if (current.isNotEmpty()) {
            result.add(BulletContentPart.Text(current))
        }
        textBuf.clear()
    }

    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("\\$", i) -> {
                textBuf.append("\\$")
                i += 2
            }
            text.startsWith("$$", i) -> {
                val close = findUnescapedClose(text, "$$", i + 2)
                if (close != -1) {
                    val latex = text.substring(i + 2, close).trim()
                    if (latex.isNotEmpty()) {
                        flushText()
                        result.add(BulletContentPart.Math(latex))
                    }
                    i = close + 2
                } else {
                    val latex = text.substring(i + 2).trim()
                    if (latex.isNotEmpty()) {
                        flushText()
                        result.add(BulletContentPart.Math(latex))
                    }
                    i = text.length
                }
            }
            text.startsWith("\\[", i) -> {
                val close = text.indexOf("\\]", i + 2)
                if (close != -1) {
                    val latex = text.substring(i + 2, close).trim()
                    if (latex.isNotEmpty()) {
                        flushText()
                        result.add(BulletContentPart.Math(latex))
                    }
                    i = close + 2
                } else {
                    val latex = text.substring(i + 2).trim()
                    if (latex.isNotEmpty()) {
                        flushText()
                        result.add(BulletContentPart.Math(latex))
                    }
                    i = text.length
                }
            }
            text.startsWith("\\(", i) -> {
                val close = text.indexOf("\\)", i + 2)
                if (close != -1) {
                    val latex = text.substring(i + 2, close).trim()
                    if (isComplex2dLatex(latex)) {
                        flushText()
                        result.add(BulletContentPart.Math(latex))
                    } else {
                        textBuf.append("\\(").append(latex).append("\\)")
                    }
                    i = close + 2
                } else {
                    val partial = text.substring(i + 2).trim()
                    if (partial.isNotEmpty()) {
                        if (isComplex2dLatex(partial)) {
                            flushText()
                            result.add(BulletContentPart.Math(partial))
                        } else {
                            textBuf.append(latexToReadableUnicode(partial))
                        }
                    }
                    i = text.length
                }
            }
            text[i] == '$' -> {
                val close = findInlineDollarClose(text, i + 1)
                if (close != -1) {
                    val latex = text.substring(i + 1, close).trim()
                    if (isComplex2dLatex(latex)) {
                        flushText()
                        result.add(BulletContentPart.Math(latex))
                    } else {
                        textBuf.append('$').append(latex).append('$')
                    }
                    i = close + 1
                } else {
                    // Check if it looks like an unclosed streaming inline math expression (not currency)
                    val remaining = text.substring(i + 1)
                    if (looksLikeUnclosedStreamingMath(remaining)) {
                        val partial = remaining.trim()
                        if (partial.isNotEmpty()) {
                            if (isComplex2dLatex(partial)) {
                                flushText()
                                result.add(BulletContentPart.Math(partial))
                            } else {
                                textBuf.append(latexToReadableUnicode(partial))
                            }
                        }
                        i = text.length
                    } else {
                        textBuf.append('$')
                        i++
                    }
                }
            }
            else -> {
                textBuf.append(text[i])
                i++
            }
        }
    }
    flushText()
    return result
}

private fun isComplex2dLatex(latex: String): Boolean {
    return COMPLEX_LATEX_HINT_REGEX.containsMatchIn(latex)
}

private fun findUnescapedClose(text: String, delimiter: String, startIndex: Int): Int {
    var idx = startIndex
    while (idx < text.length) {
        val found = text.indexOf(delimiter, idx)
        if (found == -1) return -1
        if (found > 0 && text[found - 1] == '\\') {
            idx = found + 1
            continue
        }
        return found
    }
    return -1
}

private fun findInlineDollarClose(text: String, startIndex: Int): Int {
    if (startIndex >= text.length) return -1
    var idx = startIndex
    while (idx < text.length) {
        val ch = text[idx]
        if (ch == '\n' && idx + 1 < text.length && text[idx + 1] == '\n') {
            return -1
        }
        if (ch == '\\') {
            idx += 2
            continue
        }
        if (ch == '$') {
            if (idx + 1 < text.length && text[idx + 1] == '$') {
                return -1
            }
            val candidate = text.substring(startIndex, idx)
            if (isValidInlineMathCandidate(candidate)) {
                return idx
            }
            return -1
        }
        idx++
    }
    return -1
}

private fun isValidInlineMathCandidate(candidate: String): Boolean {
    val trimmed = candidate.trim()
    if (trimmed.isEmpty()) return false
    // Avoid misparsing currency spans like "$10 and $20"
    val hasMathSyntax = trimmed.contains('\\') ||
        trimmed.contains('=') ||
        trimmed.contains('^') ||
        trimmed.contains('_') ||
        trimmed.contains('+') ||
        trimmed.contains('-') ||
        trimmed.contains('*') ||
        trimmed.contains('/') ||
        trimmed.contains('<') ||
        trimmed.contains('>') ||
        trimmed.contains('{') ||
        trimmed.contains('(') ||
        trimmed.contains('|')
    if (hasMathSyntax) return true

    // Single variable/constant without spaces, e.g. $V$, $I$, $R$, $x$, $2x$
    if (!candidate.any { it.isWhitespace() } && candidate.any { it.isLetter() }) {
        return true
    }
    return false
}

private fun looksLikeUnclosedStreamingMath(remaining: String): Boolean {
    val trimmed = remaining.trim()
    if (trimmed.isEmpty() || trimmed.length > 120) return false
    if (trimmed.all { it.isDigit() || it == '.' || it == ',' }) return false
    return trimmed.contains('\\') ||
        trimmed.contains('^') ||
        trimmed.contains('_') ||
        trimmed.contains('=')
}

fun parseInlineMarkdownWithMath(
    text: String,
    codeBg: Color,
    accentColor: Color,
    mathColor: Color,
    codeFontFamily: FontFamily
): AnnotatedString {
    return buildAnnotatedString {
        var i = 0
        while (i < text.length) {
            when {
                text.startsWith("\\$", i) -> {
                    append('$')
                    i += 2
                }
                text.startsWith("`", i) -> {
                    val end = text.indexOf('`', i + 1)
                    if (end != -1) {
                        withStyle(
                            SpanStyle(
                                fontFamily = codeFontFamily,
                                fontSize = 13.5.sp,
                                background = codeBg,
                                color = accentColor
                            )
                        ) {
                            append(" ${text.substring(i + 1, end)} ")
                        }
                        i = end + 1
                    } else {
                        append('`')
                        i++
                    }
                }
                text.startsWith("\\(", i) -> {
                    val end = text.indexOf("\\)", i + 2)
                    if (end != -1) {
                        appendStyledInlineMath(
                            latex = text.substring(i + 2, end),
                            mathColor = mathColor
                        )
                        i = end + 2
                    } else {
                        appendStyledInlineMath(
                            latex = text.substring(i + 2),
                            mathColor = mathColor
                        )
                        i = text.length
                    }
                }
                text[i] == '$' -> {
                    val end = findInlineDollarClose(text, i + 1)
                    if (end != -1) {
                        appendStyledInlineMath(
                            latex = text.substring(i + 1, end),
                            mathColor = mathColor
                        )
                        i = end + 1
                    } else {
                        append('$')
                        i++
                    }
                }
                text.startsWith("**", i) -> {
                    val end = text.indexOf("**", i + 2)
                    if (end != -1) {
                        val inner = text.substring(i + 2, end)
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(
                                parseInlineMarkdownWithMath(
                                    text = inner,
                                    codeBg = codeBg,
                                    accentColor = accentColor,
                                    mathColor = mathColor,
                                    codeFontFamily = codeFontFamily
                                )
                            )
                        }
                        i = end + 2
                    } else {
                        append("**")
                        i += 2
                    }
                }
                text[i] == '*' && (i + 1 < text.length && text[i + 1] != ' ') -> {
                    val end = text.indexOf('*', i + 1)
                    if (end != -1) {
                        val inner = text.substring(i + 1, end)
                        withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                            append(
                                parseInlineMarkdownWithMath(
                                    text = inner,
                                    codeBg = codeBg,
                                    accentColor = accentColor,
                                    mathColor = mathColor,
                                    codeFontFamily = codeFontFamily
                                )
                            )
                        }
                        i = end + 1
                    } else {
                        append('*')
                        i++
                    }
                }
                text[i] == '\\' -> {
                    val replaced = matchBareCommandAt(text, i)
                    if (replaced != null) {
                        append(replaced.second)
                        i += replaced.first
                    } else {
                        append(text[i])
                        i++
                    }
                }
                else -> {
                    append(text[i])
                    i++
                }
            }
        }
    }
}

private fun matchBareCommandAt(text: String, index: Int): Pair<Int, String>? {
    for ((cmd, symbol) in BARE_INLINE_LATEX_COMMANDS) {
        if (text.startsWith(cmd, index)) {
            val endIndex = index + cmd.length
            val nextChar = text.getOrNull(endIndex)
            if (nextChar == null || !nextChar.isLetter()) {
                return Pair(cmd.length, symbol)
            }
        }
    }
    return null
}

private fun AnnotatedString.Builder.appendStyledInlineMath(
    latex: String,
    mathColor: Color
) {
    val normalized = unwrapLatexTextWrappers(latex.trim())
    withStyle(
        SpanStyle(
            color = mathColor,
            fontWeight = FontWeight.SemiBold
        )
    ) {
        appendInlineScriptsAndSymbols(normalized)
    }
}

private fun AnnotatedString.Builder.appendInlineScriptsAndSymbols(expr: String) {
    var i = 0
    while (i < expr.length) {
        val ch = expr[i]
        when {
            ch == '^' -> {
                val (scriptContent, nextIdx) = readScriptGroup(expr, i + 1)
                if (scriptContent == "\\circ" || scriptContent == "circ") {
                    append("°")
                } else if (scriptContent.isNotEmpty()) {
                    withStyle(
                        SpanStyle(
                            baselineShift = BaselineShift.Superscript,
                            fontSize = 11.5.sp
                        )
                    ) {
                        append(latexToReadableUnicode(scriptContent))
                    }
                }
                i = nextIdx
            }
            ch == '_' -> {
                val (scriptContent, nextIdx) = readScriptGroup(expr, i + 1)
                if (scriptContent.isNotEmpty()) {
                    withStyle(
                        SpanStyle(
                            baselineShift = BaselineShift.Subscript,
                            fontSize = 11.5.sp
                        )
                    ) {
                        append(latexToReadableUnicode(scriptContent))
                    }
                }
                i = nextIdx
            }
            ch == '\\' -> {
                val escapedPunct = readEscapedPunctuation(expr, i)
                if (escapedPunct != null) {
                    append(escapedPunct.second)
                    i += escapedPunct.first
                } else {
                    val replaced = matchBareCommandAt(expr, i)
                    if (replaced != null) {
                        append(replaced.second)
                        i += replaced.first
                    } else if (expr.startsWith("\\left", i) && expr.getOrNull(i + 5)?.isLetter() != true) {
                        i += 5
                    } else if (expr.startsWith("\\right", i) && expr.getOrNull(i + 6)?.isLetter() != true) {
                        i += 6
                    } else {
                        // Unknown command: skip leading backslash and keep readable name if short
                        val cmdEnd = readCommandEnd(expr, i + 1)
                        val cmdName = expr.substring(i + 1, cmdEnd)
                        if (cmdName == "text" || cmdName == "mathrm" || cmdName == "mathbf" || cmdName == "ce" || cmdName == "mathit") {
                            i = cmdEnd
                        } else {
                            append(cmdName)
                            i = cmdEnd
                        }
                    }
                }
            }
            ch == '{' || ch == '}' -> {
                i++
            }
            else -> {
                append(ch)
                i++
            }
        }
    }
}

private fun readScriptGroup(expr: String, startIndex: Int): Pair<String, Int> {
    if (startIndex >= expr.length) return "" to startIndex
    if (expr[startIndex] == '{') {
        var depth = 1
        var idx = startIndex + 1
        while (idx < expr.length && depth > 0) {
            if (expr[idx] == '{') depth++
            else if (expr[idx] == '}') depth--
            idx++
        }
        val content = expr.substring(startIndex + 1, (idx - 1).coerceAtLeast(startIndex + 1))
        return content to idx
    }
    if (expr[startIndex] == '\\') {
        val cmdEnd = readCommandEnd(expr, startIndex + 1)
        return expr.substring(startIndex, cmdEnd) to cmdEnd
    }
    return expr[startIndex].toString() to (startIndex + 1)
}

private fun readCommandEnd(expr: String, start: Int): Int {
    var idx = start
    while (idx < expr.length && expr[idx].isLetter()) {
        idx++
    }
    return idx
}

private fun readEscapedPunctuation(expr: String, index: Int): Pair<Int, String>? {
    if (index + 1 >= expr.length) return null
    return when (expr[index + 1]) {
        '%' -> 2 to "%"
        '{' -> 2 to "{"
        '}' -> 2 to "}"
        '&' -> 2 to "&"
        '#' -> 2 to "#"
        '_' -> 2 to "_"
        '$' -> 2 to "$"
        ',' , ';', ':', ' ' -> 2 to " "
        else -> null
    }
}

private fun unwrapLatexTextWrappers(latex: String): String {
    return latex
        .replace(Regex("""\\(?:text|mathrm|mathbf|mathit|mathsf|ce)\{([^{}]*)\}"""), "$1")
        .replace(Regex("""\\left(?![a-zA-Z])"""), "")
        .replace(Regex("""\\right(?![a-zA-Z])"""), "")
        .replace(Regex("""\\quad(?![a-zA-Z])"""), " ")
        .replace(Regex("""\\qquad(?![a-zA-Z])"""), "  ")
}

private fun replaceLatexFractions(input: String): String {
    val cmdRegex = Regex("""\\(?:d|t|c)?frac(?![a-zA-Z])""")
    var out = input
    var searchFrom = 0
    while (true) {
        val match = cmdRegex.find(out, searchFrom) ?: break
        var pos = match.range.last + 1
        while (pos < out.length && out[pos].isWhitespace()) pos++
        if (pos >= out.length || out[pos] != '{') {
            searchFrom = match.range.last + 1
            continue
        }
        val (numRaw, afterNum) = readBracedGroup(out, pos)
        var denPos = afterNum
        while (denPos < out.length && out[denPos].isWhitespace()) denPos++
        if (denPos >= out.length || out[denPos] != '{') {
            searchFrom = match.range.last + 1
            continue
        }
        val (denRaw, afterDen) = readBracedGroup(out, denPos)
        val num = replaceLatexFractions(numRaw.trim())
        val den = replaceLatexFractions(denRaw.trim())
        val numFmt = if (num.contains(" ") || num.contains("+") || num.contains("-")) "($num)" else num
        val denFmt = if (den.contains(" ") || den.contains("+") || den.contains("-")) "($den)" else den
        val replacement = "$numFmt/$denFmt"
        out = out.substring(0, match.range.first) + replacement + out.substring(afterDen)
        searchFrom = match.range.first + replacement.length
    }
    return out
}

private fun readBracedGroup(text: String, openBraceIdx: Int): Pair<String, Int> {
    var depth = 1
    var idx = openBraceIdx + 1
    while (idx < text.length && depth > 0) {
        when (text[idx]) {
            '{' -> depth++
            '}' -> depth--
        }
        idx++
    }
    val inner = text.substring(openBraceIdx + 1, (idx - 1).coerceAtLeast(openBraceIdx + 1))
    return inner to idx
}

/**
 * Converts LaTeX into clean human-readable Unicode math for fallback rendering, previews,
 * and plain-text verification. Never leaves raw `$$` or common LaTeX control words behind.
 */
fun latexToReadableUnicode(rawLatex: String): String {
    var out = rawLatex.trim()
        .removePrefix("$$").removeSuffix("$$")
        .removePrefix("\\[").removeSuffix("\\]")
        .removePrefix("\\(").removeSuffix("\\)")
        .removePrefix("$").removeSuffix("$")
        .trim()

    out = unwrapLatexTextWrappers(out)
    out = out.replace(Regex("""\\sqrt\{([^{}]+)\}"""), "√($1)")
    out = out.replace(Regex("""\\sqrt(?![a-zA-Z])"""), "√")
    out = replaceLatexFractions(out)
    out = out.replace("^{\\circ}", "°").replace("^\\circ", "°")

    for ((cmd, sym) in BARE_INLINE_LATEX_COMMANDS) {
        out = out.replace(Regex("${Regex.escape(cmd)}(?![a-zA-Z])"), sym)
    }

    out = out
        .replace("\\%", "%")
        .replace("\\{", "{")
        .replace("\\}", "}")
        .replace("\\,", " ")
        .replace("\\;", " ")
        .replace("\\:", " ")
        .replace("\\ ", " ")
        .replace("{", "")
        .replace("}", "")
        .replace(Regex("\\s{2,}"), " ")
        .trim()

    return out
}

/**
 * Helper for tests & copy/plain-text inspection to verify no raw LaTeX delimiters remain.
 */
fun renderReadablePreviewText(markdown: String): String {
    return parseMarkdownBlocks(markdown).joinToString("\n") { block ->
        when (block) {
            is MarkdownBlock.Heading -> block.text
            is MarkdownBlock.CodeBlock -> block.code
            is MarkdownBlock.MathBlock -> latexToReadableUnicode(block.latex)
            is MarkdownBlock.Paragraph -> latexToReadableUnicodeFromMixedText(block.text)
            is MarkdownBlock.BulletItem -> block.marker + " " + block.parts.joinToString(" ") { part ->
                when (part) {
                    is BulletContentPart.Text -> latexToReadableUnicodeFromMixedText(part.text)
                    is BulletContentPart.Math -> latexToReadableUnicode(part.latex)
                }
            }
        }
    }
}

private fun latexToReadableUnicodeFromMixedText(text: String): String {
    var out = text
    out = Regex("""\\\((.+?)\\\)""").replace(out) { latexToReadableUnicode(it.groupValues[1]) }
    out = Regex("""\$([^$\n]+?)\$""").replace(out) { m ->
        val inner = m.groupValues[1]
        if (isValidInlineMathCandidate(inner)) latexToReadableUnicode(inner) else m.value
    }
    for ((cmd, sym) in BARE_INLINE_LATEX_COMMANDS) {
        out = out.replace(Regex("${Regex.escape(cmd)}(?![a-zA-Z])"), sym)
    }
    return out
}

package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceTinted
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NewsViolet
import com.example.ui.theme.NewsVioletTint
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
    data class CodeBlock(val language: String, val code: String) : NewsBlock
    data class MathBlock(val latex: String) : NewsBlock
    data class TableBlock(val headers: List<String>, val rows: List<List<String>>) : NewsBlock
    data class ImageBlock(val url: String, val caption: String) : NewsBlock
    data object Divider : NewsBlock
}

// -----------------------------------------------------------------------------
// HTML & LaTeX Normalization Utilities
// -----------------------------------------------------------------------------

private val HtmlNamedEntities = mapOf(
    "nbsp" to " ",
    "amp" to "&",
    "lt" to "<",
    "gt" to ">",
    "quot" to "\"",
    "apos" to "'",
    "times" to "×",
    "divide" to "÷",
    "minus" to "−",
    "plusmn" to "±",
    "deg" to "°",
    "middot" to "·",
    "sdot" to "·",
    "hellip" to "…",
    "ndash" to "–",
    "mdash" to "—",
    "lsquo" to "‘",
    "rsquo" to "’",
    "ldquo" to "“",
    "rdquo" to "”",
    "copy" to "©",
    "reg" to "®",
    "trade" to "™",
    "infin" to "∞",
    "ne" to "≠",
    "le" to "≤",
    "ge" to "≥",
    "asymp" to "≈",
    "equiv" to "≡",
    "prop" to "∝",
    "radic" to "√",
    "int" to "∫",
    "sum" to "∑",
    "prod" to "∏",
    "part" to "∂",
    "nabla" to "∇",
    "forall" to "∀",
    "exist" to "∃",
    "isin" to "∈",
    "notin" to "∉",
    "sub" to "⊂",
    "sup" to "⊃",
    "sube" to "⊆",
    "supe" to "⊇",
    "cap" to "∩",
    "cup" to "∪",
    "empty" to "∅",
    "perp" to "⊥",
    "ang" to "∠",
    "larr" to "←",
    "rarr" to "→",
    "uarr" to "↑",
    "darr" to "↓",
    "harr" to "↔",
    "rArr" to "⇒",
    "lArr" to "⇐",
    "hArr" to "⇔",
    "prime" to "′",
    "Prime" to "″",
    "alpha" to "α",
    "beta" to "β",
    "gamma" to "γ",
    "delta" to "δ",
    "epsilon" to "ε",
    "zeta" to "ζ",
    "eta" to "η",
    "theta" to "θ",
    "iota" to "ι",
    "kappa" to "κ",
    "lambda" to "λ",
    "mu" to "μ",
    "nu" to "ν",
    "xi" to "ξ",
    "omicron" to "ο",
    "pi" to "π",
    "rho" to "ρ",
    "sigmaf" to "ς",
    "sigma" to "σ",
    "tau" to "τ",
    "upsilon" to "υ",
    "phi" to "φ",
    "chi" to "χ",
    "psi" to "ψ",
    "omega" to "ω",
    "Gamma" to "Γ",
    "Delta" to "Δ",
    "Theta" to "Θ",
    "Lambda" to "Λ",
    "Xi" to "Ξ",
    "Pi" to "Π",
    "Sigma" to "Σ",
    "Upsilon" to "Υ",
    "Phi" to "Φ",
    "Psi" to "Ψ",
    "Omega" to "Ω",
    "micro" to "µ",
    "sup1" to "¹",
    "sup2" to "²",
    "sup3" to "³",
    "frac12" to "½",
    "frac14" to "¼",
    "frac34" to "¾"
)

private val LatexSymbols = mapOf(
    // Greek lowercase
    "alpha" to "α", "beta" to "β", "gamma" to "γ", "delta" to "δ",
    "epsilon" to "ε", "varepsilon" to "ε", "zeta" to "ζ", "eta" to "η",
    "theta" to "θ", "vartheta" to "ϑ", "iota" to "ι", "kappa" to "κ",
    "varkappa" to "ϰ", "lambda" to "λ", "mu" to "μ", "nu" to "ν",
    "xi" to "ξ", "omicron" to "ο", "pi" to "π", "varpi" to "ϖ",
    "rho" to "ρ", "varrho" to "ϱ", "sigma" to "σ", "varsigma" to "ς",
    "tau" to "τ", "upsilon" to "υ", "phi" to "φ", "varphi" to "ϕ",
    "chi" to "χ", "psi" to "ψ", "omega" to "ω",
    // Greek uppercase
    "Gamma" to "Γ", "Delta" to "Δ", "Theta" to "Θ", "Lambda" to "Λ",
    "Xi" to "Ξ", "Pi" to "Π", "Sigma" to "Σ", "Upsilon" to "Υ",
    "Phi" to "Φ", "Psi" to "Ψ", "Omega" to "Ω",
    // Physics & misc symbols
    "hbar" to "ℏ", "hslash" to "ℏ", "ell" to "ℓ", "nabla" to "∇",
    "partial" to "∂", "infty" to "∞", "aleph" to "ℵ", "Re" to "ℜ",
    "Im" to "ℑ", "wp" to "℘", "degree" to "°", "circ" to "∘",
    "prime" to "′", "angle" to "∠", "measuredangle" to "∡",
    "triangle" to "△", "bigtriangleup" to "△", "square" to "□",
    "Box" to "□", "diamond" to "◇", "lozenge" to "◊",
    "angstrom" to "Å", "AA" to "Å", "ohm" to "Ω", "celsius" to "℃",
    "ldots" to "…", "cdots" to "⋯", "vdots" to "⋮", "ddots" to "⋱", "dots" to "…",
    // Big operators
    "int" to "∫", "iint" to "∬", "iiint" to "∭", "oint" to "∮",
    "oiint" to "∯", "sum" to "∑", "prod" to "∏", "coprod" to "∐",
    "bigcup" to "⋃", "bigcap" to "⋂",
    // Binary operators
    "pm" to "±", "mp" to "∓", "times" to "×", "div" to "÷",
    "cdot" to "·", "bullet" to "•", "ast" to "∗", "star" to "⋆",
    "oplus" to "⊕", "ominus" to "⊖", "otimes" to "⊗", "oslash" to "⊘",
    "odot" to "⊙", "wedge" to "∧", "vee" to "∨", "setminus" to "∖",
    "dagger" to "†", "ddagger" to "‡", "amalg" to "⨿",
    // Relations
    "approx" to "≈", "simeq" to "≃", "equiv" to "≡", "cong" to "≅",
    "propto" to "∝", "neq" to "≠", "ne" to "≠", "leq" to "≤", "le" to "≤",
    "geq" to "≥", "ge" to "≥", "ll" to "≪", "gg" to "≫", "sim" to "∼",
    "doteq" to "≐", "asymp" to "≍", "perp" to "⊥", "parallel" to "∥",
    "mid" to "∣", "nmid" to "∤", "in" to "∈", "notin" to "∉", "ni" to "∋",
    "subset" to "⊂", "subseteq" to "⊆", "supset" to "⊃", "supseteq" to "⊇",
    "nsubseteq" to "⊈", "cup" to "∪", "cap" to "∩", "emptyset" to "∅",
    "varnothing" to "∅", "forall" to "∀", "exists" to "∃", "nexists" to "∄",
    "therefore" to "∴", "because" to "∵", "neg" to "¬", "lnot" to "¬",
    "langle" to "⟨", "rangle" to "⟩", "lceil" to "⌈", "rceil" to "⌉",
    "lfloor" to "⌊", "rfloor" to "⌋", "Vert" to "‖", "vert" to "|",
    "colon" to ":",
    // Arrows
    "rightarrow" to "→", "to" to "→", "leftarrow" to "←", "gets" to "←",
    "leftrightarrow" to "↔", "longrightarrow" to "⟶", "longleftarrow" to "⟵",
    "longleftrightarrow" to "⟷", "Rightarrow" to "⇒", "implies" to "⇒",
    "Leftarrow" to "⇐", "Leftrightarrow" to "⇔", "iff" to "⇔",
    "Longrightarrow" to "⟹", "Longleftarrow" to "⟸", "Longleftrightarrow" to "⟺",
    "mapsto" to "↦", "longmapsto" to "⟼", "uparrow" to "↑", "downarrow" to "↓",
    "updownarrow" to "↕", "Uparrow" to "⇑", "Downarrow" to "⇓",
    "nearrow" to "↗", "searrow" to "↘", "swarrow" to "↙", "nwarrow" to "↖",
    "rightharpoonup" to "⇀", "rightharpoondown" to "⇁", "rightleftharpoons" to "⇌",
    // Spacing & escaped punctuation
    "quad" to "   ", "qquad" to "     ", "enspace" to "  ", "thinspace" to " ",
    "space" to " ", "newline" to "\n"
)

private val LatexFunctions = setOf(
    "lim", "liminf", "limsup", "sin", "cos", "tan", "cot", "sec", "csc",
    "arcsin", "arccos", "arctan", "sinh", "cosh", "tanh", "coth",
    "log", "ln", "lg", "exp", "max", "min", "sup", "inf", "det", "dim",
    "ker", "deg", "arg", "gcd", "lcm", "mod", "bmod", "sgn", "rank", "tr", "Re", "Im"
)

private val BlackboardBoldMap = mapOf(
    'R' to "ℝ", 'C' to "ℂ", 'N' to "ℕ", 'Z' to "ℤ", 'Q' to "ℚ",
    'H' to "ℍ", 'P' to "ℙ", 'E' to "𝔼", 'F' to "𝔽", 'K' to "𝕂"
)

private val BigOperatorSet = setOf("int", "iint", "iiint", "oint", "oiint", "sum", "prod", "coprod", "lim", "bigcup", "bigcap")

private fun decodeHtmlEntities(input: String): String {
    if (!input.contains('&')) return input
    return input.replace(Regex("""&(#x[0-9a-fA-F]+|#[0-9]+|[a-zA-Z]+);""")) { m ->
        val token = m.groupValues[1]
        when {
            token.startsWith("#x", ignoreCase = true) ->
                token.substring(2).toIntOrNull(16)?.let { String(Character.toChars(it)) } ?: m.value
            token.startsWith("#") ->
                token.substring(1).toIntOrNull()?.let { String(Character.toChars(it)) } ?: m.value
            else -> HtmlNamedEntities[token] ?: m.value
        }
    }
}

/**
 * Normalizes HTML snippets from the website while carefully preserving LaTeX math
 * delimiters so symbols like `<` or `>` inside equations remain untouched.
 */
private fun normalizeHtmlPreservingMath(raw: String): String {
    val unified = raw.replace("\r\n", "\n").replace("\r", "\n")
    // Protect math segments with unique placeholders before HTML cleanup
    val mathPlaceholders = mutableListOf<String>()
    val mathPattern = Regex(
        """(\$\$[\s\S]*?\$\$|\\\[[\s\S]*?\\\]|\\begin\{(equation\*?|align\*?|gather\*?|displaymath|cases)\}[\s\S]*?\\end\{\2\}|\\\([\s\S]*?\\\)|(?<![\\$])\$(?!\s)([^$\n]+?)(?<!\s)\$(?!\$))"""
    )
    var work = mathPattern.replace(unified) { m ->
        val idx = mathPlaceholders.size
        mathPlaceholders += m.value
        "\u0000MATH_${idx}\u0000"
    }

    work = decodeHtmlEntities(work)

    // Block HTML tags -> newlines / Markdown equivalents
    work = work.replace(Regex("""<br\s*/?>""", RegexOption.IGNORE_CASE), "\n")
    work = work.replace(Regex("""<hr\s*/?>""", RegexOption.IGNORE_CASE), "\n\n---\n\n")
    work = work.replace(Regex("""<h([1-6])[^>]*>([\s\S]*?)</h\1>""", RegexOption.IGNORE_CASE)) { m ->
        val hashes = "#".repeat(m.groupValues[1].toIntOrNull()?.coerceIn(1, 6) ?: 2)
        "\n\n$hashes ${m.groupValues[2].trim()}\n\n"
    }
    work = work.replace(Regex("""<li[^>]*>([\s\S]*?)</li>""", RegexOption.IGNORE_CASE)) { m ->
        "\n• ${m.groupValues[1].trim()}"
    }
    work = work.replace(Regex("""<blockquote[^>]*>([\s\S]*?)</blockquote>""", RegexOption.IGNORE_CASE)) { m ->
        val lines = m.groupValues[1].trim().lines().joinToString("\n") { "> ${it.trim()}" }
        "\n\n$lines\n\n"
    }
    work = work.replace(Regex("""<img[^>]*src=["']([^"']+)["'][^>]*alt=["']([^"']*)["'][^>]*/?>""", RegexOption.IGNORE_CASE)) { m ->
        "\n\n![${m.groupValues[2]}](${m.groupValues[1]})\n\n"
    }
    work = work.replace(Regex("""<img[^>]*alt=["']([^"']*)["'][^>]*src=["']([^"']+)["'][^>]*/?>""", RegexOption.IGNORE_CASE)) { m ->
        "\n\n![${m.groupValues[1]}](${m.groupValues[2]})\n\n"
    }
    work = work.replace(Regex("""<img[^>]*src=["']([^"']+)["'][^>]*/?>""", RegexOption.IGNORE_CASE)) { m ->
        "\n\n![](${m.groupValues[1]})\n\n"
    }
    work = work.replace(Regex("""<a[^>]*href=["']([^"']+)["'][^>]*>([\s\S]*?)</a>""", RegexOption.IGNORE_CASE)) { m ->
        "[${m.groupValues[2].trim()}](${m.groupValues[1].trim()})"
    }

    // Inline HTML formatting -> internal lightweight tags parsed by formatInlineMarkdown
    work = work.replace(Regex("""<(strong|b)(?:\s[^>]*)?>([\s\S]*?)</\1>""", RegexOption.IGNORE_CASE)) { m ->
        "**${m.groupValues[2]}**"
    }
    work = work.replace(Regex("""<(em|i)(?:\s[^>]*)?>([\s\S]*?)</\1>""", RegexOption.IGNORE_CASE)) { m ->
        "*${m.groupValues[2]}*"
    }
    work = work.replace(Regex("""<u(?:\s[^>]*)?>([\s\S]*?)</u>""", RegexOption.IGNORE_CASE)) { m ->
        "++${m.groupValues[1]}++"
    }
    work = work.replace(Regex("""<(s|del|strike)(?:\s[^>]*)?>([\s\S]*?)</\1>""", RegexOption.IGNORE_CASE)) { m ->
        "~~${m.groupValues[2]}~~"
    }
    work = work.replace(Regex("""<code(?:\s[^>]*)?>([\s\S]*?)</code>""", RegexOption.IGNORE_CASE)) { m ->
        "`${m.groupValues[1]}`"
    }
    work = work.replace(Regex("""<sup(?:\s[^>]*)?>([\s\S]*?)</sup>""", RegexOption.IGNORE_CASE)) { m ->
        "\u0001SUP${m.groupValues[1]}\u0001/SUP"
    }
    work = work.replace(Regex("""<sub(?:\s[^>]*)?>([\s\S]*?)</sub>""", RegexOption.IGNORE_CASE)) { m ->
        "\u0001SUB${m.groupValues[1]}\u0001/SUB"
    }
    work = work.replace(Regex("""</(p|div|tr|section|article|ul|ol)>""", RegexOption.IGNORE_CASE), "\n\n")
    work = work.replace(Regex("""<(p|div|section|article|ul|ol|span|font)(?:\s[^>]*)?>|</(span|font)>""", RegexOption.IGNORE_CASE), "")

    // Restore math segments verbatim (decoding only common HTML entities like &amp; inside HTML-escaped feeds)
    work = Regex("""\u0000MATH_(\d+)\u0000""").replace(work) { m ->
        val idx = m.groupValues[1].toIntOrNull() ?: return@replace ""
        val mathRaw = mathPlaceholders.getOrNull(idx).orEmpty()
        mathRaw.replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&").replace("&nbsp;", " ")
    }

    return work.replace(Regex("""\n{3,}"""), "\n\n")
}

// -----------------------------------------------------------------------------
// Plain-Text Stripper (for cards / excerpts / share text)
// -----------------------------------------------------------------------------

fun stripMarkdownMarks(raw: String): String {
    if (raw.isBlank()) return ""
    var text = normalizeHtmlPreservingMath(raw)
    // Convert block/inline math to crisp Unicode text for previews
    text = text.replace(Regex("""\$\$([\s\S]*?)\$\$""")) { m -> " ${latexToPlainText(m.groupValues[1])} " }
    text = text.replace(Regex("""\\\[([\s\S]*?)\\\]""")) { m -> " ${latexToPlainText(m.groupValues[1])} " }
    text = text.replace(Regex("""\\\(([\s\S]*?)\\\)""")) { m -> latexToPlainText(m.groupValues[1]) }
    text = text.replace(Regex("""(?<![\\$])\$(?!\s)([^$\n]+?)(?<!\s)\$(?!\$)""")) { m ->
        latexToPlainText(m.groupValues[1])
    }
    text = text.replace(Regex("""```[a-zA-Z0-9_-]*\n?([\s\S]*?)```""")) { m -> m.groupValues[1].trim() }
    text = text.replace(Regex("""!\[([^\]]*)\]\([^)]+\)"""), "$1")
    text = text.replace(Regex("""\[([^\]]+)\]\([^)]+\)"""), "$1")
    text = text.replace(Regex("""\u0001(?:SUP|SUB)([^\u0001]*)\u0001/(?:SUP|SUB)"""), "$1")
    text = text.lines().joinToString("\n") { line ->
        line.trimStart()
            .replace(Regex("""^#{1,6}\s*"""), "")
            .replace(Regex("""^>\s?"""), "")
            .replace(Regex("""^[-*+]\s+"""), "• ")
    }
    text = text
        .replace("**", "")
        .replace("__", "")
        .replace("++", "")
        .replace("~~", "")
        .replace("`", "")
        .replace(Regex("""(?<!\w)\*|\*(?!\w)"""), "")
        .replace("*", "")
    return text.replace(Regex("""[ \t]{2,}"""), " ")
        .replace(Regex("""\n{3,}"""), "\n\n")
        .trim()
}

private fun latexToPlainText(rawLatex: String): String {
    val cleaned = unwrapMathDelimiters(rawLatex)
    val nodes = parseMathNodes(cleaned)
    return nodes.joinToString("") { nodeToPlainText(it) }.replace(Regex("""\s+"""), " ").trim()
}

private fun nodeToPlainText(node: MathNode): String = when (node) {
    is MathNode.Text -> node.value
    is MathNode.Fraction -> {
        val n = node.numerator.joinToString("") { nodeToPlainText(it) }.trim()
        val d = node.denominator.joinToString("") { nodeToPlainText(it) }.trim()
        val nWrap = if (n.contains(' ') || n.contains('+') || n.contains('-') || n.contains('−')) "($n)" else n
        val dWrap = if (d.contains(' ') || d.contains('+') || d.contains('-') || d.contains('−')) "($d)" else d
        "$nWrap/$dWrap"
    }
    is MathNode.Binom -> {
        val n = node.top.joinToString("") { nodeToPlainText(it) }.trim()
        val k = node.bottom.joinToString("") { nodeToPlainText(it) }.trim()
        "C($n, $k)"
    }
    is MathNode.Sqrt -> {
        val inner = node.radicand.joinToString("") { nodeToPlainText(it) }.trim()
        val idx = node.index?.joinToString("") { nodeToPlainText(it) }?.trim()
        val prefix = if (!idx.isNullOrEmpty()) "${toUnicodeSupOrPlain(idx)}√" else "√"
        if (inner.length <= 2) "$prefix$inner" else "$prefix($inner)"
    }
    is MathNode.BigOp -> {
        val sb = StringBuilder(node.symbol)
        node.lower?.let { l -> sb.append("_(").append(l.joinToString("") { nodeToPlainText(it) }).append(')') }
        node.upper?.let { u -> sb.append("^(").append(u.joinToString("") { nodeToPlainText(it) }).append(')') }
        sb.toString()
    }
    is MathNode.Script -> {
        val b = node.base?.let { nodeToPlainText(it) }.orEmpty()
        val sub = node.sub?.joinToString("") { nodeToPlainText(it) }.orEmpty()
        val sup = node.sup?.joinToString("") { nodeToPlainText(it) }.orEmpty()
        buildString {
            append(b)
            if (sub.isNotEmpty()) append(sub.map { SubscriptUnicodeMap[it] ?: it }.joinToString(""))
            if (sup.isNotEmpty()) append(sup.map { SuperscriptUnicodeMap[it] ?: it }.joinToString(""))
        }
    }
    is MathNode.Styled -> node.children.joinToString("") { nodeToPlainText(it) }
    is MathNode.Accent -> {
        val inner = node.children.joinToString("") { nodeToPlainText(it) }
        if (inner.isNotEmpty()) inner + node.combiningMark else ""
    }
    is MathNode.Group -> node.children.joinToString("") { nodeToPlainText(it) }
    is MathNode.Cases -> "{ " + node.rows.joinToString("; ") { row ->
        row.joinToString(", ") { cell -> cell.joinToString("") { nodeToPlainText(it) } }
    } + " }"
    is MathNode.Matrix -> node.rows.joinToString("; ") { row ->
        row.joinToString(", ") { cell -> cell.joinToString("") { nodeToPlainText(it) } }
    }
    MathNode.LineBreak -> "\n"
}

private val SuperscriptUnicodeMap = mapOf(
    '0' to '⁰', '1' to '¹', '2' to '²', '3' to '³', '4' to '⁴',
    '5' to '⁵', '6' to '⁶', '7' to '⁷', '8' to '⁸', '9' to '⁹',
    '+' to '⁺', '-' to '⁻', '−' to '⁻', '=' to '⁼', '(' to '⁽', ')' to '⁾',
    'n' to 'ⁿ', 'i' to 'ⁱ'
)

private val SubscriptUnicodeMap = mapOf(
    '0' to '₀', '1' to '₁', '2' to '₂', '3' to '₃', '4' to '₄',
    '5' to '₅', '6' to '₆', '7' to '₇', '8' to '₈', '9' to '₉',
    '+' to '₊', '-' to '₋', '−' to '₋', '=' to '₌', '(' to '₍', ')' to '₎',
    'a' to 'ₐ', 'e' to 'ₑ', 'h' to 'ₕ', 'i' to 'ᵢ', 'j' to 'ⱼ',
    'k' to 'ₖ', 'l' to 'ₗ', 'm' to 'ₘ', 'n' to 'ₙ', 'o' to 'ₒ',
    'p' to 'ₚ', 'r' to 'ᵣ', 's' to 'ₛ', 't' to 'ₜ', 'u' to 'ᵤ',
    'v' to 'ᵥ', 'x' to 'ₓ'
)

private fun toUnicodeSupOrPlain(s: String): String =
    s.map { SuperscriptUnicodeMap[it] ?: it }.joinToString("")

// -----------------------------------------------------------------------------
// Block Markdown + Math Parser
// -----------------------------------------------------------------------------

private fun parseNewsMarkdownBlocks(raw: String): List<NewsBlock> {
    if (raw.isBlank()) return emptyList()
    val normalized = normalizeHtmlPreservingMath(raw)
    val lines = normalized.lines()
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
    val imageRegex = Regex("""^!\[([^\]]*)\]\((https?://[^)\s]+|/[^)\s]+)\)\s*$""")
    val dividerRegex = Regex("""^\s*([-*_])\1{2,}\s*$""")
    val tableSepRegex = Regex("""^\s*\|?\s*:?-{2,}:?\s*(\|\s*:?-{2,}:?\s*)+\|?\s*$""")
    val envOpenRegex = Regex("""^\\begin\{(equation\*?|align\*?|gather\*?|displaymath|cases)\}""")

    var idx = 0
    while (idx < lines.size) {
        val rawLine = lines[idx]
        val trimmed = rawLine.trim()

        if (trimmed.isEmpty()) {
            flushParagraph()
            idx++
            continue
        }

        // Fenced code block: ```lang ... ```
        if (trimmed.startsWith("```")) {
            flushParagraph()
            val lang = trimmed.removePrefix("```").trim()
            val codeLines = mutableListOf<String>()
            idx++
            while (idx < lines.size && !lines[idx].trim().startsWith("```")) {
                codeLines += lines[idx]
                idx++
            }
            if (idx < lines.size) idx++
            blocks += NewsBlock.CodeBlock(language = lang, code = codeLines.joinToString("\n"))
            continue
        }

        // Block math: $$ ... $$ (single or multi-line)
        if (trimmed.startsWith("$$")) {
            flushParagraph()
            val afterOpen = trimmed.removePrefix("$$")
            if (afterOpen.contains("$$") && afterOpen.trim() != "") {
                val endPos = afterOpen.indexOf("$$")
                val latex = afterOpen.substring(0, endPos).trim()
                val trailing = afterOpen.substring(endPos + 2).trim()
                if (latex.isNotEmpty()) blocks += NewsBlock.MathBlock(latex)
                if (trailing.isNotEmpty()) paragraphBuffer += trailing
                idx++
                continue
            }
            val mathLines = mutableListOf<String>()
            if (afterOpen.isNotBlank()) mathLines += afterOpen
            idx++
            while (idx < lines.size) {
                val l = lines[idx]
                val endPos = l.indexOf("$$")
                if (endPos >= 0) {
                    val before = l.substring(0, endPos).trim()
                    if (before.isNotEmpty()) mathLines += before
                    val after = l.substring(endPos + 2).trim()
                    if (after.isNotEmpty()) paragraphBuffer += after
                    idx++
                    break
                }
                mathLines += l
                idx++
            }
            val latex = mathLines.joinToString("\n").trim()
            if (latex.isNotEmpty()) blocks += NewsBlock.MathBlock(latex)
            continue
        }

        // Block math: \[ ... \] (single or multi-line)
        if (trimmed.startsWith("""\[""")) {
            flushParagraph()
            val afterOpen = trimmed.removePrefix("""\[""")
            val sameLineClose = afterOpen.indexOf("""\]""")
            if (sameLineClose >= 0) {
                val latex = afterOpen.substring(0, sameLineClose).trim()
                val trailing = afterOpen.substring(sameLineClose + 2).trim()
                if (latex.isNotEmpty()) blocks += NewsBlock.MathBlock(latex)
                if (trailing.isNotEmpty()) paragraphBuffer += trailing
                idx++
                continue
            }
            val mathLines = mutableListOf<String>()
            if (afterOpen.isNotBlank()) mathLines += afterOpen
            idx++
            while (idx < lines.size) {
                val l = lines[idx]
                val closePos = l.indexOf("""\]""")
                if (closePos >= 0) {
                    val before = l.substring(0, closePos).trim()
                    if (before.isNotEmpty()) mathLines += before
                    idx++
                    break
                }
                mathLines += l
                idx++
            }
            val latex = mathLines.joinToString("\n").trim()
            if (latex.isNotEmpty()) blocks += NewsBlock.MathBlock(latex)
            continue
        }

        // Block math: \begin{equation|align|gather|displaymath|cases} ... \end{...}
        val envOpen = envOpenRegex.find(trimmed)
        if (envOpen != null) {
            flushParagraph()
            val envName = envOpen.groupValues[1]
            val endTag = "\\end{$envName}"
            val mathLines = mutableListOf<String>()
            if (trimmed.contains(endTag)) {
                blocks += NewsBlock.MathBlock(trimmed)
                idx++
                continue
            }
            mathLines += trimmed
            idx++
            while (idx < lines.size) {
                val l = lines[idx]
                mathLines += l
                idx++
                if (l.contains(endTag)) break
            }
            blocks += NewsBlock.MathBlock(mathLines.joinToString("\n").trim())
            continue
        }

        // Markdown table
        if (trimmed.contains('|') && idx + 1 < lines.size && tableSepRegex.matches(lines[idx + 1])) {
            flushParagraph()
            val headers = splitTableRow(trimmed)
            idx += 2
            val rows = mutableListOf<List<String>>()
            while (idx < lines.size) {
                val rowTrim = lines[idx].trim()
                if (rowTrim.isEmpty() || !rowTrim.contains('|')) break
                rows += splitTableRow(rowTrim)
                idx++
            }
            if (headers.isNotEmpty()) {
                blocks += NewsBlock.TableBlock(headers = headers, rows = rows)
            }
            continue
        }

        dividerRegex.matchEntire(trimmed)?.let {
            flushParagraph()
            blocks += NewsBlock.Divider
            idx++
            continue
        }

        imageRegex.matchEntire(trimmed)?.let { m ->
            flushParagraph()
            blocks += NewsBlock.ImageBlock(
                url = m.groupValues[2].trim(),
                caption = cleanImageCaption(m.groupValues[1].trim())
            )
            idx++
            continue
        }

        headingRegex.matchEntire(trimmed)?.let { m ->
            flushParagraph()
            val level = m.groupValues[1].length
            val headingText = m.groupValues[2].trim()
            if (headingText.isNotEmpty()) {
                blocks += NewsBlock.Heading(level = level, text = headingText)
            }
            idx++
            continue
        }

        bulletRegex.matchEntire(rawLine)?.let { m ->
            flushParagraph()
            blocks += NewsBlock.BulletItem(m.groupValues[1].trim())
            idx++
            continue
        }

        numberedRegex.matchEntire(rawLine)?.let { m ->
            flushParagraph()
            blocks += NewsBlock.NumberedItem(
                numberLabel = m.groupValues[1],
                text = m.groupValues[2].trim()
            )
            idx++
            continue
        }

        quoteRegex.matchEntire(rawLine)?.let { m ->
            flushParagraph()
            val q = m.groupValues[1].trim()
            if (q.isNotEmpty()) {
                blocks += NewsBlock.Quote(q)
            }
            idx++
            continue
        }

        if (isStandaloneEmojiHeading(trimmed)) {
            flushParagraph()
            blocks += NewsBlock.Heading(level = 2, text = trimmed)
            idx++
            continue
        }

        paragraphBuffer += trimmed
        idx++
    }

    flushParagraph()
    return blocks
}

private fun splitTableRow(line: String): List<String> =
    line.trim()
        .removePrefix("|")
        .removeSuffix("|")
        .split('|')
        .map { it.trim() }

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

// -----------------------------------------------------------------------------
// Inline Markdown + Inline Math Formatter
// -----------------------------------------------------------------------------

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
                val merged = SpanStyle(fontFamily = baseFont).merge(extraStyle ?: SpanStyle())
                pushStyle(merged)
                append(part)
                pop()
                idx = end
            }
        }

        fun appendInlineMath(latex: String) {
            val nodes = parseMathNodes(unwrapMathDelimiters(latex))
            appendMathNodesInline(nodes, target = this, baseStyle = SpanStyle(
                color = AcademicNavy,
                fontFamily = FrauncesFont,
                fontStyle = FontStyle.Italic
            ))
        }

        while (i < n) {
            // HTML <sup> / <sub> internal markers
            if (raw.startsWith("\u0001SUP", i)) {
                val close = raw.indexOf("\u0001/SUP", i + 4)
                if (close > i + 4) {
                    val inner = raw.substring(i + 4, close)
                    appendStyledRun(
                        inner,
                        SpanStyle(
                            baselineShift = BaselineShift.Superscript,
                            fontSize = 0.78.em
                        )
                    )
                    i = close + 5
                    continue
                }
            }
            if (raw.startsWith("\u0001SUB", i)) {
                val close = raw.indexOf("\u0001/SUB", i + 4)
                if (close > i + 4) {
                    val inner = raw.substring(i + 4, close)
                    appendStyledRun(
                        inner,
                        SpanStyle(
                            baselineShift = BaselineShift.Subscript,
                            fontSize = 0.78.em
                        )
                    )
                    i = close + 5
                    continue
                }
            }

            // Inline math: \( ... \)
            if (i + 1 < n && raw[i] == '\\' && raw[i + 1] == '(') {
                val closeIdx = raw.indexOf("""\)""", i + 2)
                if (closeIdx > i + 2) {
                    appendInlineMath(raw.substring(i + 2, closeIdx))
                    i = closeIdx + 2
                    continue
                }
            }

            // Inline math: $$ ... $$ inside a paragraph
            if (i + 1 < n && raw[i] == '$' && raw[i + 1] == '$') {
                val closeIdx = raw.indexOf("$$", i + 2)
                if (closeIdx > i + 2) {
                    appendInlineMath(raw.substring(i + 2, closeIdx))
                    i = closeIdx + 2
                    continue
                }
            }

            // Inline math: $ ... $
            if (raw[i] == '$' && (i == 0 || raw[i - 1] != '\\')) {
                val nextCh = raw.getOrNull(i + 1)
                if (nextCh != null && !nextCh.isWhitespace() && nextCh != '$') {
                    var closeIdx = i + 1
                    var found = -1
                    while (closeIdx < n) {
                        if (raw[closeIdx] == '$' && raw[closeIdx - 1] != '\\' && !raw[closeIdx - 1].isWhitespace()) {
                            found = closeIdx
                            break
                        }
                        if (raw[closeIdx] == '\n') break
                        closeIdx++
                    }
                    if (found > i + 1) {
                        val expr = raw.substring(i + 1, found)
                        // Avoid matching currency pairs like "$5 and $10" when expr looks like plain digits+space+word
                        val looksLikeCurrency = Regex("""^\d+([.,]\d+)?\s+[a-zA-Z\u0980-\u09FF]+""").matches(expr)
                        if (!looksLikeCurrency) {
                            appendInlineMath(expr)
                            i = found + 1
                            continue
                        }
                    }
                }
            }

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

            // Bold (rendered softly as SemiBold for crisp Bengali legibility): **text** or __text__
            if (i + 1 < n && ((raw[i] == '*' && raw[i + 1] == '*') || (raw[i] == '_' && raw[i + 1] == '_'))) {
                val delim = raw.substring(i, i + 2)
                val endIdx = raw.indexOf(delim, i + 2)
                if (endIdx > i + 2) {
                    val inner = raw.substring(i + 2, endIdx).replace("*", "")
                    appendStyledRun(
                        inner,
                        SpanStyle(
                            fontWeight = FontWeight.SemiBold,
                            color = boldColor
                        )
                    )
                    i = endIdx + 2
                    continue
                } else {
                    i += 2
                    continue
                }
            }

            // Underline: ++text++
            if (i + 1 < n && raw[i] == '+' && raw[i + 1] == '+') {
                val endIdx = raw.indexOf("++", i + 2)
                if (endIdx > i + 2) {
                    val inner = raw.substring(i + 2, endIdx)
                    appendStyledRun(inner, SpanStyle(textDecoration = TextDecoration.Underline))
                    i = endIdx + 2
                    continue
                }
            }

            // Strikethrough: ~~text~~
            if (i + 1 < n && raw[i] == '~' && raw[i + 1] == '~') {
                val endIdx = raw.indexOf("~~", i + 2)
                if (endIdx > i + 2) {
                    val inner = raw.substring(i + 2, endIdx)
                    appendStyledRun(inner, SpanStyle(textDecoration = TextDecoration.LineThrough, color = InkMuted))
                    i = endIdx + 2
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
                    appendStyledRun(inner, SpanStyle(fontStyle = FontStyle.Italic))
                    i = endIdx + 1
                    continue
                } else {
                    i++
                    continue
                }
            }

            // Escaped dollar \$ -> literal $
            if (i + 1 < n && raw[i] == '\\' && raw[i + 1] == '$') {
                appendStyledRun("$")
                i += 2
                continue
            }

            // Regular run until next control char
            var nextControl = i + 1
            while (nextControl < n && raw[nextControl] !in charArrayOf('*', '_', '`', '[', '$', '\\', '+', '~', '\u0001')) {
                nextControl++
            }
            val plain = raw.substring(i, nextControl)
            appendStyledRun(plain)
            i = nextControl
        }
    }
}

private fun appendMathNodesInline(
    nodes: List<MathNode>,
    target: AnnotatedString.Builder,
    baseStyle: SpanStyle
) {
    fun appendSymbolOrText(text: String, style: SpanStyle) {
        if (text.isEmpty()) return
        val nonItalic = text.any { ch ->
            ch.isDigit() || ch in "+−=×÷±≠≤≥≈≡∝→←↔⇒⇔∫∑∏√∂∇∞°()[]{}|,.;: /·" || ch in '\u0980'..'\u09FF'
        }
        val font = when {
            containsBengali(text) -> AnekBanglaFont
            else -> style.fontFamily ?: FrauncesFont
        }
        val resolved = style.copy(
            fontFamily = font,
            fontStyle = if (nonItalic && style.fontStyle == FontStyle.Italic) FontStyle.Normal else style.fontStyle
        )
        target.pushStyle(resolved)
        target.append(text)
        target.pop()
    }

    for (node in nodes) {
        when (node) {
            is MathNode.Text -> appendSymbolOrText(node.value, baseStyle)
            is MathNode.Fraction -> {
                appendSymbolOrText("(", baseStyle.copy(fontStyle = FontStyle.Normal))
                appendMathNodesInline(node.numerator, target, baseStyle)
                appendSymbolOrText("/", baseStyle.copy(fontStyle = FontStyle.Normal))
                appendMathNodesInline(node.denominator, target, baseStyle)
                appendSymbolOrText(")", baseStyle.copy(fontStyle = FontStyle.Normal))
            }
            is MathNode.Binom -> {
                appendSymbolOrText("C(", baseStyle.copy(fontStyle = FontStyle.Normal))
                appendMathNodesInline(node.top, target, baseStyle)
                appendSymbolOrText(", ", baseStyle.copy(fontStyle = FontStyle.Normal))
                appendMathNodesInline(node.bottom, target, baseStyle)
                appendSymbolOrText(")", baseStyle.copy(fontStyle = FontStyle.Normal))
            }
            is MathNode.Sqrt -> {
                node.index?.let { idx ->
                    val idxStyle = baseStyle.copy(baselineShift = BaselineShift.Superscript, fontStyle = FontStyle.Normal)
                    appendMathNodesInline(idx, target, idxStyle)
                }
                appendSymbolOrText("√", baseStyle.copy(fontStyle = FontStyle.Normal))
                val simple = node.radicand.size == 1 && (node.radicand[0] as? MathNode.Text)?.value?.length == 1
                if (!simple) appendSymbolOrText("(", baseStyle.copy(fontStyle = FontStyle.Normal))
                appendMathNodesInline(node.radicand, target, baseStyle)
                if (!simple) appendSymbolOrText(")", baseStyle.copy(fontStyle = FontStyle.Normal))
            }
            is MathNode.BigOp -> {
                appendSymbolOrText(node.symbol, baseStyle.copy(fontStyle = FontStyle.Normal))
                node.lower?.let { l ->
                    appendMathNodesInline(l, target, baseStyle.copy(baselineShift = BaselineShift.Subscript))
                }
                node.upper?.let { u ->
                    appendMathNodesInline(u, target, baseStyle.copy(baselineShift = BaselineShift.Superscript))
                }
            }
            is MathNode.Script -> {
                node.base?.let { b -> appendMathNodesInline(listOf(b), target, baseStyle) }
                node.sub?.let { s ->
                    val plain = s.joinToString("") { nodeToPlainText(it) }
                    val mapped = plain.map { SubscriptUnicodeMap[it] }.takeIf { it.all { c -> c != null } }
                    if (mapped != null) {
                        appendSymbolOrText(mapped.joinToString(""), baseStyle.copy(fontStyle = FontStyle.Normal))
                    } else {
                        appendMathNodesInline(s, target, baseStyle.copy(baselineShift = BaselineShift.Subscript))
                    }
                }
                node.sup?.let { s ->
                    val plain = s.joinToString("") { nodeToPlainText(it) }
                    val mapped = plain.map { SuperscriptUnicodeMap[it] }.takeIf { it.all { c -> c != null } }
                    if (mapped != null) {
                        appendSymbolOrText(mapped.joinToString(""), baseStyle.copy(fontStyle = FontStyle.Normal))
                    } else {
                        appendMathNodesInline(s, target, baseStyle.copy(baselineShift = BaselineShift.Superscript))
                    }
                }
            }
            is MathNode.Styled -> {
                val styled = baseStyle.copy(
                    fontWeight = if (node.bold) FontWeight.SemiBold else baseStyle.fontWeight,
                    fontStyle = if (node.upright) FontStyle.Normal else baseStyle.fontStyle,
                    fontFamily = if (node.mono) JetBrainsMono else baseStyle.fontFamily,
                    textDecoration = if (node.underline) TextDecoration.Underline else baseStyle.textDecoration
                )
                appendMathNodesInline(node.children, target, styled)
            }
            is MathNode.Accent -> {
                val inner = node.children.joinToString("") { nodeToPlainText(it) }
                appendSymbolOrText(if (inner.isNotEmpty()) inner + node.combiningMark else "", baseStyle)
            }
            is MathNode.Group -> appendMathNodesInline(node.children, target, baseStyle)
            is MathNode.Cases -> {
                appendSymbolOrText("{ ", baseStyle.copy(fontStyle = FontStyle.Normal))
                node.rows.forEachIndexed { rIdx, row ->
                    if (rIdx > 0) appendSymbolOrText("; ", baseStyle.copy(fontStyle = FontStyle.Normal))
                    row.forEachIndexed { cIdx, cell ->
                        if (cIdx > 0) appendSymbolOrText(" ", baseStyle.copy(fontStyle = FontStyle.Normal))
                        appendMathNodesInline(cell, target, baseStyle)
                    }
                }
                appendSymbolOrText(" }", baseStyle.copy(fontStyle = FontStyle.Normal))
            }
            is MathNode.Matrix -> {
                node.rows.forEachIndexed { rIdx, row ->
                    if (rIdx > 0) appendSymbolOrText("; ", baseStyle.copy(fontStyle = FontStyle.Normal))
                    row.forEachIndexed { cIdx, cell ->
                        if (cIdx > 0) appendSymbolOrText(", ", baseStyle.copy(fontStyle = FontStyle.Normal))
                        appendMathNodesInline(cell, target, baseStyle)
                    }
                }
            }
            MathNode.LineBreak -> appendSymbolOrText("\n", baseStyle.copy(fontStyle = FontStyle.Normal))
        }
    }
}

// -----------------------------------------------------------------------------
// LaTeX Math AST Parser
// -----------------------------------------------------------------------------

private sealed interface MathNode {
    data class Text(val value: String, val isOperator: Boolean = false) : MathNode
    data class Fraction(val numerator: List<MathNode>, val denominator: List<MathNode>) : MathNode
    data class Binom(val top: List<MathNode>, val bottom: List<MathNode>) : MathNode
    data class Sqrt(val radicand: List<MathNode>, val index: List<MathNode>? = null) : MathNode
    data class BigOp(val symbol: String, val lower: List<MathNode>?, val upper: List<MathNode>?) : MathNode
    data class Script(val base: MathNode?, val sub: List<MathNode>?, val sup: List<MathNode>?) : MathNode
    data class Styled(
        val children: List<MathNode>,
        val upright: Boolean = false,
        val bold: Boolean = false,
        val mono: Boolean = false,
        val underline: Boolean = false
    ) : MathNode
    data class Accent(val children: List<MathNode>, val combiningMark: String) : MathNode
    data class Group(val children: List<MathNode>) : MathNode
    data class Cases(val rows: List<List<List<MathNode>>>) : MathNode
    data class Matrix(val rows: List<List<List<MathNode>>>, val leftDelim: String, val rightDelim: String) : MathNode
    data object LineBreak : MathNode
}

private fun unwrapMathDelimiters(raw: String): String {
    var s = raw.trim()
    if (s.startsWith("$$") && s.endsWith("$$") && s.length >= 4) s = s.substring(2, s.length - 2).trim()
    if (s.startsWith("""\[""") && s.endsWith("""\]""") && s.length >= 4) s = s.substring(2, s.length - 2).trim()
    if (s.startsWith("""\(""") && s.endsWith("""\)""") && s.length >= 4) s = s.substring(2, s.length - 2).trim()
    if (s.startsWith("$") && s.endsWith("$") && s.length >= 2) s = s.substring(1, s.length - 1).trim()
    val eqEnv = Regex("""^\\begin\{(equation\*?|align\*?|gather\*?|displaymath)\}([\s\S]*?)\\end\{\1\}$""")
    eqEnv.matchEntire(s)?.let { s = it.groupValues[2].trim() }
    // Drop alignment markers that are only layout hints inside align environments
    return s
}

private fun parseMathNodes(input: String): List<MathNode> {
    var pos = 0
    val len = input.length

    fun skipWhitespace() {
        while (pos < len && (input[pos] == ' ' || input[pos] == '\t' || input[pos] == '\r')) pos++
    }

    fun readBalanced(open: Char, close: Char): String {
        if (pos >= len || input[pos] != open) return ""
        pos++ // skip open
        val start = pos
        var depth = 1
        while (pos < len && depth > 0) {
            val ch = input[pos]
            if (ch == '\\' && pos + 1 < len) {
                pos += 2
                continue
            }
            if (ch == open) depth++
            else if (ch == close) depth--
            if (depth > 0) pos++
        }
        val result = input.substring(start, pos)
        if (pos < len && input[pos] == close) pos++
        return result
    }

    fun readArgument(): List<MathNode> {
        skipWhitespace()
        if (pos >= len) return emptyList()
        return when (input[pos]) {
            '{' -> parseMathNodes(readBalanced('{', '}'))
            '\\' -> {
                val start = pos
                pos++
                if (pos < len && input[pos].isLetter()) {
                    while (pos < len && input[pos].isLetter()) pos++
                    val cmd = input.substring(start + 1, pos)
                    when (cmd) {
                        "frac", "dfrac", "tfrac" -> {
                            val num = readArgument()
                            val den = readArgument()
                            listOf(MathNode.Fraction(num, den))
                        }
                        "sqrt" -> {
                            skipWhitespace()
                            val idx = if (pos < len && input[pos] == '[') parseMathNodes(readBalanced('[', ']')) else null
                            val rad = readArgument()
                            listOf(MathNode.Sqrt(rad, idx))
                        }
                        else -> listOf(MathNode.Text(LatexSymbols[cmd] ?: cmd))
                    }
                } else if (pos < len) {
                    val ch = input[pos++]
                    listOf(MathNode.Text(ch.toString()))
                } else emptyList()
            }
            else -> {
                val ch = input[pos++]
                listOf(MathNode.Text(ch.toString()))
            }
        }
    }

    fun parseEnvironmentRows(body: String): List<List<List<MathNode>>> {
        val rawRows = body.split(Regex("""\\\\(?:\[[^\]]*\])?"""))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        return rawRows.map { row ->
            row.split('&').map { cell -> parseMathNodes(cell.trim()) }
        }
    }

    val result = mutableListOf<MathNode>()

    fun attachScripts(baseNode: MathNode): MathNode {
        var sub: List<MathNode>? = null
        var sup: List<MathNode>? = null
        while (true) {
            skipWhitespace()
            if (pos < len && input[pos] == '_') {
                pos++
                sub = readArgument()
            } else if (pos < len && input[pos] == '^') {
                pos++
                sup = readArgument()
            } else {
                break
            }
        }
        return if (sub != null || sup != null) MathNode.Script(baseNode, sub, sup) else baseNode
    }

    while (pos < len) {
        val ch = input[pos]
        when {
            ch == '\n' -> {
                pos++
                if (result.lastOrNull() != MathNode.LineBreak) {
                    result += MathNode.LineBreak
                }
            }
            ch == ' ' || ch == '\t' || ch == '\r' -> {
                pos++
                // Collapse spaces around binary ops slightly, preserve a single space when meaningful
                if (result.isNotEmpty() && (result.last() as? MathNode.Text)?.value != " ") {
                    result += MathNode.Text(" ", isOperator = false)
                }
            }
            ch == '&' -> {
                // Alignment tab inside align environment -> clean spacing
                pos++
                result += MathNode.Text(" ", isOperator = false)
            }
            ch == '{' -> {
                val inner = readBalanced('{', '}')
                val groupNode = MathNode.Group(parseMathNodes(inner))
                result += attachScripts(groupNode)
            }
            ch == '_' || ch == '^' -> {
                val prev = if (result.isNotEmpty()) result.removeAt(result.lastIndex) else null
                if (prev != null) {
                    result += attachScripts(prev)
                } else {
                    val isSub = ch == '_'
                    pos++
                    val arg = readArgument()
                    result += MathNode.Script(
                        base = null,
                        sub = if (isSub) arg else null,
                        sup = if (!isSub) arg else null
                    )
                }
            }
            ch == '\\' -> {
                pos++
                if (pos >= len) break
                val next = input[pos]
                if (!next.isLetter()) {
                    pos++
                    when (next) {
                        '\\' -> {
                            // Optional spacing like \\[4pt]
                            if (pos < len && input[pos] == '[') readBalanced('[', ']')
                            result += MathNode.LineBreak
                        }
                        ',' -> result += MathNode.Text(" ")
                        ';', ':', ' ' -> result += MathNode.Text(" ")
                        '!' -> Unit
                        '{', '}', '%', '$', '&', '#', '_' -> result += MathNode.Text(next.toString())
                        else -> result += MathNode.Text(next.toString())
                    }
                    continue
                }

                val cmdStart = pos
                while (pos < len && input[pos].isLetter()) pos++
                val cmd = input.substring(cmdStart, pos)

                when (cmd) {
                    "left", "right", "big", "Big", "bigg", "Bigg", "displaystyle", "textstyle", "scriptstyle", "limits", "nolimits" -> {
                        // Skip sizing directives; keep delimiter symbol itself
                        if (cmd == "left" || cmd == "right") {
                            skipWhitespace()
                            if (pos < len && input[pos] == '.') {
                                pos++ // invisible delimiter \left. or \right.
                            } else if (pos < len && input[pos] == '\\') {
                                val save = pos
                                pos++
                                val dStart = pos
                                while (pos < len && input[pos].isLetter()) pos++
                                val dCmd = input.substring(dStart, pos)
                                val mapped = LatexSymbols[dCmd]
                                if (mapped != null) {
                                    result += MathNode.Text(mapped, isOperator = true)
                                } else {
                                    pos = save
                                }
                            } else if (pos < len) {
                                result += attachScripts(MathNode.Text(input[pos++].toString(), isOperator = true))
                            }
                        }
                    }
                    "frac", "dfrac", "tfrac" -> {
                        val num = readArgument()
                        val den = readArgument()
                        result += attachScripts(MathNode.Fraction(num, den))
                    }
                    "binom", "dbinom", "tbinom" -> {
                        val top = readArgument()
                        val bot = readArgument()
                        result += attachScripts(MathNode.Binom(top, bot))
                    }
                    "sqrt" -> {
                        skipWhitespace()
                        val idx = if (pos < len && input[pos] == '[') parseMathNodes(readBalanced('[', ']')) else null
                        val rad = readArgument()
                        result += attachScripts(MathNode.Sqrt(rad, idx))
                    }
                    "text", "textrm", "mathrm", "operatorname", "mbox" -> {
                        val inner = readArgument()
                        result += attachScripts(MathNode.Styled(inner, upright = true))
                    }
                    "mathbf", "textbf", "boldsymbol", "bm" -> {
                        val inner = readArgument()
                        result += attachScripts(MathNode.Styled(inner, bold = true, upright = cmd == "mathbf" || cmd == "textbf"))
                    }
                    "mathit", "textit", "emph" -> {
                        val inner = readArgument()
                        result += attachScripts(MathNode.Styled(inner, upright = false))
                    }
                    "mathtt", "texttt" -> {
                        val inner = readArgument()
                        result += attachScripts(MathNode.Styled(inner, upright = true, mono = true))
                    }
                    "underline" -> {
                        val inner = readArgument()
                        result += attachScripts(MathNode.Styled(inner, underline = true))
                    }
                    "mathbb" -> {
                        val arg = readArgument().joinToString("") { nodeToPlainText(it) }
                        val mapped = arg.map { BlackboardBoldMap[it] ?: it.toString() }.joinToString("")
                        result += attachScripts(MathNode.Text(mapped, isOperator = true))
                    }
                    "mathcal", "mathscr" -> {
                        val inner = readArgument()
                        result += attachScripts(MathNode.Styled(inner, upright = false))
                    }
                    "vec", "overrightarrow" -> result += attachScripts(MathNode.Accent(readArgument(), "\u20D7"))
                    "hat", "widehat" -> result += attachScripts(MathNode.Accent(readArgument(), "\u0302"))
                    "bar", "overline" -> result += attachScripts(MathNode.Accent(readArgument(), "\u0304"))
                    "dot" -> result += attachScripts(MathNode.Accent(readArgument(), "\u0307"))
                    "ddot" -> result += attachScripts(MathNode.Accent(readArgument(), "\u0308"))
                    "tilde", "widetilde" -> result += attachScripts(MathNode.Accent(readArgument(), "\u0303"))
                    "begin" -> {
                        skipWhitespace()
                        val envName = if (pos < len && input[pos] == '{') readBalanced('{', '}').trim() else ""
                        val endMarker = "\\end{$envName}"
                        val endIdx = input.indexOf(endMarker, pos)
                        val body = if (endIdx >= 0) {
                            val b = input.substring(pos, endIdx)
                            pos = endIdx + endMarker.length
                            b
                        } else {
                            val b = input.substring(pos)
                            pos = len
                            b
                        }
                        when (envName) {
                            "cases" -> result += MathNode.Cases(parseEnvironmentRows(body))
                            "pmatrix" -> result += MathNode.Matrix(parseEnvironmentRows(body), "(", ")")
                            "bmatrix" -> result += MathNode.Matrix(parseEnvironmentRows(body), "[", "]")
                            "vmatrix" -> result += MathNode.Matrix(parseEnvironmentRows(body), "|", "|")
                            "matrix", "Bmatrix" -> result += MathNode.Matrix(parseEnvironmentRows(body), "{", "}")
                            else -> result += parseMathNodes(body)
                        }
                    }
                    in BigOperatorSet -> {
                        val sym = if (cmd == "lim") "lim" else LatexSymbols[cmd] ?: cmd
                        var lower: List<MathNode>? = null
                        var upper: List<MathNode>? = null
                        while (true) {
                            skipWhitespace()
                            if (pos < len && input[pos] == '_') {
                                pos++
                                lower = readArgument()
                            } else if (pos < len && input[pos] == '^') {
                                pos++
                                upper = readArgument()
                            } else break
                        }
                        result += MathNode.BigOp(sym, lower, upper)
                    }
                    in LatexFunctions -> {
                        result += attachScripts(MathNode.Text(cmd, isOperator = true))
                    }
                    else -> {
                        val mapped = LatexSymbols[cmd]
                        if (mapped != null) {
                            val isOp = mapped.length == 1 && mapped[0] in "±∓×÷·∘∗⋆≈≃≡≅∝≠≤≥≪≫∼⊥∥∈∉⊂⊆⊃⊇∪∩→←↔⇒⇐⇔"
                            result += attachScripts(MathNode.Text(mapped, isOperator = isOp))
                        } else {
                            result += attachScripts(MathNode.Text(cmd))
                        }
                    }
                }
            }
            ch == '-' -> {
                pos++
                result += MathNode.Text("−", isOperator = true)
            }
            ch in "+=<>*/(),.;:!|[]" -> {
                pos++
                result += attachScripts(MathNode.Text(ch.toString(), isOperator = true))
            }
            else -> {
                val start = pos
                while (pos < len && input[pos] !in charArrayOf('\\', '{', '}', '_', '^', ' ', '\t', '\r', '\n', '&', '-', '+', '=', '<', '>', '*', '/', '(', ')', ',', '.', ';', ':', '!', '|', '[', ']')) {
                    pos++
                }
                val chunk = input.substring(start, pos)
                // If single char or chunk followed by _ / ^, attach script to the last char cleanly
                if (pos < len && (input[pos] == '_' || input[pos] == '^') && chunk.length > 1) {
                    result += MathNode.Text(chunk.dropLast(1))
                    result += attachScripts(MathNode.Text(chunk.last().toString()))
                } else {
                    result += attachScripts(MathNode.Text(chunk))
                }
            }
        }
    }

    // Trim leading/trailing empty space nodes
    while (result.firstOrNull() is MathNode.Text && (result.first() as MathNode.Text).value.isBlank()) {
        result.removeAt(0)
    }
    while (result.lastOrNull() is MathNode.Text && (result.last() as MathNode.Text).value.isBlank()) {
        result.removeAt(result.lastIndex)
    }
    return result
}

private fun splitMathLines(nodes: List<MathNode>): List<List<MathNode>> {
    val lines = mutableListOf<List<MathNode>>()
    var current = mutableListOf<MathNode>()
    for (node in nodes) {
        if (node == MathNode.LineBreak) {
            if (current.isNotEmpty()) {
                lines += current
                current = mutableListOf()
            }
        } else {
            current += node
        }
    }
    if (current.isNotEmpty()) lines += current
    return lines
}

// -----------------------------------------------------------------------------
// Composables: Block Math Renderer
// -----------------------------------------------------------------------------

@Composable
private fun MathBlockCard(
    latex: String,
    baseFontSizeSp: Float,
    modifier: Modifier = Modifier
) {
    val lines = remember(latex) {
        splitMathLines(parseMathNodes(unwrapMathDelimiters(latex)))
    }
    val mathFontSize = (baseFontSizeSp * 1.06f).coerceIn(13f, 24f)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NewsVioletTint.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, NewsViolet.copy(alpha = 0.22f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                lines.forEach { lineNodes ->
                    MathNodesRow(
                        nodes = lineNodes,
                        fontSizeSp = mathFontSize,
                        color = AcademicNavy
                    )
                }
            }
        }
    }
}

@Composable
private fun MathNodesRow(
    nodes: List<MathNode>,
    fontSizeSp: Float,
    color: Color,
    bold: Boolean = false,
    upright: Boolean = false,
    mono: Boolean = false,
    underline: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        nodes.forEach { node ->
            RenderMathNode(
                node = node,
                fontSizeSp = fontSizeSp,
                color = color,
                bold = bold,
                upright = upright,
                mono = mono,
                underline = underline
            )
        }
    }
}

@Composable
private fun RenderMathNode(
    node: MathNode,
    fontSizeSp: Float,
    color: Color,
    bold: Boolean = false,
    upright: Boolean = false,
    mono: Boolean = false,
    underline: Boolean = false
) {
    when (node) {
        is MathNode.Text -> {
            val isNumericOrPunct = node.isOperator || node.value.all {
                it.isDigit() || it in " +-−=×÷±≠≤≥≈≡∝→←↔⇒⇔()[]{}|,.;:/·°′ℏℓ∞∂∇√∑∏∫" || it == '\n'
            }
            val fontFamily: FontFamily = when {
                mono -> JetBrainsMono
                containsBengali(node.value) -> AnekBanglaFont
                else -> FrauncesFont
            }
            val useItalic = !upright && !mono && !isNumericOrPunct && !containsBengali(node.value)
            val horizontalPad = if (node.isOperator && node.value in listOf("=", "+", "−", "≈", "≠", "≤", "≥", "≡", "∝", "→", "←", "↔", "⇒", "⇔", "×", "÷", "±", "∓")) 4.dp else 0.dp
            Text(
                text = node.value,
                color = color,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp * 1.25f).sp,
                fontFamily = fontFamily,
                fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal,
                fontStyle = if (useItalic) FontStyle.Italic else FontStyle.Normal,
                textDecoration = if (underline) TextDecoration.Underline else TextDecoration.None,
                modifier = if (horizontalPad > 0.dp) Modifier.padding(horizontal = horizontalPad) else Modifier
            )
        }

        is MathNode.Fraction -> {
            val innerSize = (fontSizeSp * 0.86f).coerceAtLeast(10f)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(IntrinsicSize.Max)
                    .padding(horizontal = 3.dp)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    MathNodesRow(node.numerator, innerSize, color, bold, upright, mono, underline)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.2.dp)
                        .background(color)
                )
                Box(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    MathNodesRow(node.denominator, innerSize, color, bold, upright, mono, underline)
                }
            }
        }

        is MathNode.Binom -> {
            val innerSize = (fontSizeSp * 0.86f).coerceAtLeast(10f)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 2.dp)) {
                Text("(", fontSize = (fontSizeSp * 1.7f).sp, color = color, fontFamily = FrauncesFont)
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 2.dp)) {
                    MathNodesRow(node.top, innerSize, color, bold, upright, mono, underline)
                    MathNodesRow(node.bottom, innerSize, color, bold, upright, mono, underline)
                }
                Text(")", fontSize = (fontSizeSp * 1.7f).sp, color = color, fontFamily = FrauncesFont)
            }
        }

        is MathNode.Sqrt -> {
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.padding(horizontal = 2.dp)
            ) {
                node.index?.let { idxNodes ->
                    Box(modifier = Modifier.padding(bottom = (fontSizeSp * 0.55f).dp)) {
                        MathNodesRow(idxNodes, (fontSizeSp * 0.65f).coerceAtLeast(9f), color, bold, upright, mono)
                    }
                }
                Box(
                    modifier = Modifier
                        .drawBehind {
                            val strokeW = 1.35.dp.toPx()
                            val radW = 9.dp.toPx()
                            val path = Path().apply {
                                moveTo(0f, size.height * 0.58f)
                                lineTo(radW * 0.30f, size.height * 0.54f)
                                lineTo(radW * 0.55f, size.height * 0.90f)
                                lineTo(radW, strokeW)
                                lineTo(size.width, strokeW)
                            }
                            drawPath(
                                path = path,
                                color = color,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                        .padding(start = 11.dp, end = 3.dp, top = 3.dp, bottom = 1.dp)
                ) {
                    MathNodesRow(node.radicand, fontSizeSp, color, bold, upright, mono, underline)
                }
            }
        }

        is MathNode.BigOp -> {
            val isLim = node.symbol == "lim"
            val limitSize = (fontSizeSp * 0.68f).coerceAtLeast(9f)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 3.dp)
            ) {
                if (node.upper != null) {
                    MathNodesRow(node.upper, limitSize, color, upright = false)
                }
                Text(
                    text = node.symbol,
                    color = color,
                    fontSize = if (isLim) fontSizeSp.sp else (fontSizeSp * 1.45f).sp,
                    lineHeight = if (isLim) (fontSizeSp * 1.1f).sp else (fontSizeSp * 1.35f).sp,
                    fontFamily = FrauncesFont,
                    fontWeight = FontWeight.Normal
                )
                if (node.lower != null) {
                    MathNodesRow(node.lower, limitSize, color, upright = false)
                }
            }
        }

        is MathNode.Script -> {
            val scriptSize = (fontSizeSp * 0.72f).coerceAtLeast(9.5f)
            Row(verticalAlignment = Alignment.CenterVertically) {
                node.base?.let { RenderMathNode(it, fontSizeSp, color, bold, upright, mono, underline) }
                if (node.sub != null && node.sup != null) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(0.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        MathNodesRow(node.sup, scriptSize, color)
                        MathNodesRow(node.sub, scriptSize, color)
                    }
                } else if (node.sup != null) {
                    Box(modifier = Modifier.padding(bottom = (fontSizeSp * 0.45f).dp)) {
                        MathNodesRow(node.sup, scriptSize, color)
                    }
                } else if (node.sub != null) {
                    Box(modifier = Modifier.padding(top = (fontSizeSp * 0.42f).dp)) {
                        MathNodesRow(node.sub, scriptSize, color)
                    }
                }
            }
        }

        is MathNode.Styled -> {
            MathNodesRow(
                nodes = node.children,
                fontSizeSp = fontSizeSp,
                color = color,
                bold = bold || node.bold,
                upright = upright || node.upright,
                mono = mono || node.mono,
                underline = underline || node.underline
            )
        }

        is MathNode.Accent -> {
            val inner = node.children.joinToString("") { nodeToPlainText(it) }
            Text(
                text = if (inner.isNotEmpty()) inner + node.combiningMark else "",
                color = color,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp * 1.25f).sp,
                fontFamily = if (containsBengali(inner)) AnekBanglaFont else FrauncesFont,
                fontStyle = if (upright || containsBengali(inner)) FontStyle.Normal else FontStyle.Italic,
                fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal
            )
        }

        is MathNode.Group -> {
            MathNodesRow(node.children, fontSizeSp, color, bold, upright, mono, underline)
        }

        is MathNode.Cases -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(IntrinsicSize.Min)
            ) {
                Box(
                    modifier = Modifier
                        .width(10.dp)
                        .fillMaxHeight()
                        .drawBehind {
                            val strokeW = 1.4.dp.toPx()
                            val path = Path().apply {
                                moveTo(size.width, 0f)
                                cubicTo(size.width * 0.3f, 0f, size.width * 0.5f, size.height * 0.4f, 0f, size.height * 0.5f)
                                cubicTo(size.width * 0.5f, size.height * 0.6f, size.width * 0.3f, size.height, size.width, size.height)
                            }
                            drawPath(path, color = color, style = Stroke(strokeW, cap = StrokeCap.Round))
                        }
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    node.rows.forEach { row ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            row.forEach { cell ->
                                MathNodesRow(cell, (fontSizeSp * 0.92f).coerceAtLeast(10f), color)
                            }
                        }
                    }
                }
            }
        }

        is MathNode.Matrix -> {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(IntrinsicSize.Min)) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(color)
                )
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    node.rows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            row.forEach { cell ->
                                MathNodesRow(cell, (fontSizeSp * 0.92f).coerceAtLeast(10f), color)
                            }
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(color)
                )
            }
        }

        MathNode.LineBreak -> Unit
    }
}

// -----------------------------------------------------------------------------
// Rich Article Body Renderer
// -----------------------------------------------------------------------------

@Suppress("DEPRECATION")
@Composable
fun RichMarkdownNewsBody(
    content: String,
    baseFontSizeSp: Float,
    onOpenImage: ((String, String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val blocks = remember(content) { parseNewsMarkdownBlocks(content) }
    val lineHeightSp = (baseFontSizeSp * 1.62f).sp

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        blocks.forEach { block ->
            when (block) {
                is NewsBlock.Heading -> {
                    val headingSize = when (block.level) {
                        1 -> (baseFontSizeSp + 4f).sp
                        2 -> (baseFontSizeSp + 2.5f).sp
                        else -> (baseFontSizeSp + 1.2f).sp
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = formatInlineMarkdown(block.text),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = if (containsBengali(block.text)) AnekBanglaFont else FrauncesFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = headingSize,
                            lineHeight = (headingSize.value * 1.38f).sp
                        ),
                        color = AcademicNavy
                    )
                }

                is NewsBlock.Paragraph -> {
                    val annotated = remember(block.text) { formatInlineMarkdown(block.text) }
                    val textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = baseFontSizeSp.sp,
                        lineHeight = lineHeightSp,
                        fontWeight = FontWeight.Normal,
                        color = InkPrimary
                    )
                    if (annotated.getStringAnnotations(tag = "URL", start = 0, end = annotated.length).isNotEmpty()) {
                        ClickableText(
                            text = annotated,
                            style = textStyle,
                            onClick = { offset ->
                                annotated.getStringAnnotations(tag = "URL", start = offset, end = offset)
                                    .firstOrNull()?.let { ann ->
                                        ExternalLinks.openHttpsUrl(context, ann.item)
                                    }
                            }
                        )
                    } else {
                        Text(
                            text = annotated,
                            style = textStyle,
                            color = InkPrimary
                        )
                    }
                }

                is NewsBlock.BulletItem -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = (baseFontSizeSp * 0.56f).dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(NewsViolet)
                        )
                        Spacer(modifier = Modifier.width(9.dp))
                        Text(
                            text = formatInlineMarkdown(block.text),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = baseFontSizeSp.sp,
                                lineHeight = lineHeightSp,
                                fontWeight = FontWeight.Normal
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
                            .padding(start = 2.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "${block.numberLabel}.",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = baseFontSizeSp.sp,
                                lineHeight = lineHeightSp
                            ),
                            color = NewsViolet,
                            modifier = Modifier.width(24.dp)
                        )
                        Text(
                            text = formatInlineMarkdown(block.text),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = baseFontSizeSp.sp,
                                lineHeight = lineHeightSp,
                                fontWeight = FontWeight.Normal
                            ),
                            color = InkPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                is NewsBlock.Quote -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PracticalIndigoTint.copy(alpha = 0.42f),
                        border = BorderStroke(1.dp, PracticalIndigo.copy(alpha = 0.22f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .height(IntrinsicSize.Min)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(PracticalIndigo)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = formatInlineMarkdown(block.text),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = (baseFontSizeSp * 0.96f).sp,
                                    lineHeight = (baseFontSizeSp * 1.55f).sp,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Normal
                                ),
                                color = AcademicNavy,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                is NewsBlock.MathBlock -> {
                    MathBlockCard(
                        latex = block.latex,
                        baseFontSizeSp = baseFontSizeSp
                    )
                }

                is NewsBlock.CodeBlock -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AcademicNavy.copy(alpha = 0.06f),
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            if (block.language.isNotBlank()) {
                                Text(
                                    text = block.language.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 10.sp
                                    ),
                                    color = InkMuted,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(CardSurfaceTinted)
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = block.code,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = JetBrainsMono,
                                    fontSize = (baseFontSizeSp * 0.84f).coerceIn(11f, 16f).sp,
                                    lineHeight = (baseFontSizeSp * 1.32f).sp
                                ),
                                color = AcademicNavy,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(12.dp)
                            )
                        }
                    }
                }

                is NewsBlock.TableBlock -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            Column {
                                Row(
                                    modifier = Modifier.background(NewsVioletTint.copy(alpha = 0.7f))
                                ) {
                                    block.headers.forEach { header ->
                                        Text(
                                            text = formatInlineMarkdown(header),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = (baseFontSizeSp * 0.88f).sp
                                            ),
                                            color = AcademicNavy,
                                            textAlign = TextAlign.Start,
                                            modifier = Modifier
                                                .widthIn(min = 96.dp, max = 220.dp)
                                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                                block.rows.forEachIndexed { rIdx, row ->
                                    HorizontalDivider(color = SlateBorder.copy(alpha = 0.6f))
                                    Row(
                                        modifier = Modifier.background(
                                            if (rIdx % 2 == 1) CardSurfaceTinted.copy(alpha = 0.5f) else CardSurface
                                        )
                                    ) {
                                        block.headers.indices.forEach { cIdx ->
                                            val cell = row.getOrNull(cIdx).orEmpty()
                                            Text(
                                                text = formatInlineMarkdown(cell),
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontSize = (baseFontSizeSp * 0.86f).sp,
                                                    lineHeight = (baseFontSizeSp * 1.35f).sp
                                                ),
                                                color = InkPrimary,
                                                modifier = Modifier
                                                    .widthIn(min = 96.dp, max = 220.dp)
                                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }
                            }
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
                                .clip(RoundedCornerShape(12.dp))
                                .let { m ->
                                    if (onOpenImage != null) {
                                        m.clickable { onOpenImage(resolvedUrl, block.caption) }
                                    } else m
                                }
                        )
                        if (block.caption.isNotBlank()) {
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = block.caption,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 11.5.sp
                                ),
                                color = InkSecondary
                            )
                        }
                    }
                }

                NewsBlock.Divider -> {
                    HorizontalDivider(color = SlateBorder.copy(alpha = 0.7f))
                }
            }
        }
    }
}

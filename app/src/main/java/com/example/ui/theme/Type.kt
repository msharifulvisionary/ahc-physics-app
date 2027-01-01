package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import com.example.R

@OptIn(ExperimentalTextApi::class)
val FrauncesFont = FontFamily(
    Font(
        resId = R.font.fraunces,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(400),
            FontVariation.Setting("opsz", 14f)
        )
    ),
    Font(
        resId = R.font.fraunces,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(500),
            FontVariation.Setting("opsz", 16f)
        )
    ),
    Font(
        resId = R.font.fraunces,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(600),
            FontVariation.Setting("opsz", 18f)
        )
    ),
    Font(
        resId = R.font.fraunces,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(700),
            FontVariation.Setting("opsz", 24f)
        )
    )
)

@OptIn(ExperimentalTextApi::class)
val AnekBanglaFont = FontFamily(
    Font(
        resId = R.font.anek_bangla,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(400),
            FontVariation.width(100f)
        )
    ),
    Font(
        resId = R.font.anek_bangla,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(500),
            FontVariation.width(100f)
        )
    ),
    Font(
        resId = R.font.anek_bangla,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(600),
            FontVariation.width(100f)
        )
    ),
    Font(
        resId = R.font.anek_bangla,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(600),
            FontVariation.width(100f)
        )
    )
)

val JetBrainsMono = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

fun containsBengali(text: String): Boolean =
    text.any { it in '\u0980'..'\u09FF' }

fun academicFontFor(text: String): FontFamily =
    if (containsBengali(text)) AnekBanglaFont else FrauncesFont

private val bilingualTextCache = android.util.LruCache<String, AnnotatedString>(256)

/**
 * Splits mixed English + Bengali text so Bengali runs use Anek Bangla and English runs use Fraunces.
 * Results are cached in memory to avoid rebuilding spans on every recomposition or scroll frame.
 */
fun bilingualText(text: String): AnnotatedString {
    if (text.isEmpty()) return AnnotatedString("")
    if (!containsBengali(text)) return AnnotatedString(text)
    if (text.length <= 240) {
        bilingualTextCache.get(text)?.let { return it }
    }
    val built = buildAnnotatedString {
        var idx = 0
        while (idx < text.length) {
            val isBn = text[idx] in '\u0980'..'\u09FF'
            var end = idx + 1
            while (end < text.length) {
                val ch = text[end]
                val chIsBn = ch in '\u0980'..'\u09FF' || (isBn && (ch == ' ' || ch == '।' || ch == '-' || ch == '–'))
                if (chIsBn != isBn) break
                end++
            }
            val segment = text.substring(idx, end)
            withStyle(SpanStyle(fontFamily = if (isBn) AnekBanglaFont else FrauncesFont)) {
                append(segment)
            }
            idx = end
        }
    }
    if (text.length <= 240) {
        bilingualTextCache.put(text, built)
    }
    return built
}

val AppTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FrauncesFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 23.sp,
        lineHeight = 29.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FrauncesFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.15).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FrauncesFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FrauncesFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FrauncesFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FrauncesFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.5.sp,
        lineHeight = 17.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FrauncesFont,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FrauncesFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.5.sp
    ),
    bodySmall = TextStyle(
        fontFamily = AnekBanglaFont,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 15.5.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FrauncesFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FrauncesFont,
        fontWeight = FontWeight.Medium,
        fontSize = 10.5.sp,
        lineHeight = 14.sp
    ),
    labelSmall = TextStyle(
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 13.sp
    )
)

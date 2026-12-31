package com.example.widget

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import android.util.LruCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.glance.unit.ColorProvider
import com.example.R
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.WidgetThemeMode

data class ResolvedWidgetColors(
    val outerBg: Color,
    val outerBorder: Color,
    val cardBg: Color,
    val cardBorder: Color,
    val subtleSurface: Color,
    val pillBg: Color,
    val brandTeal: Color,
    val brandTealTint: Color,
    val brandTealText: Color,
    val liveHighlightBg: Color,
    val liveHighlightBorder: Color,
    val noticeStripBg: Color,
    val noticeStripBorder: Color,
    val noticePdfBg: Color,
    val noticePdfText: Color,
    val examCardBg: Color,
    val examCardBorder: Color,
    val examDateBoxBg: Color,
    val examDateBoxBorder: Color,
    val urgentAccent: Color,
    val urgentBadgeBg: Color,
    val urgentBadgeText: Color,
    val warnBadgeBg: Color,
    val warnBadgeText: Color,
    val infoBadgeBg: Color,
    val infoBadgeText: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val divider: Color,
    val avatarBg: Color,
    val avatarText: Color,
    // Calendar Widget semantics
    val calWeekendHeader: Color,
    val calWeekendBg: Color,
    val calTodayBg: Color,
    val calTodayBorder: Color,
    val calTodayText: Color,
    val calSelectedBg: Color,
    val calSelectedBorder: Color,
    val calBannerBg: Color,
    val calBannerBorder: Color,
    val isDark: Boolean
) {
    fun cp(color: Color): ColorProvider = ColorProvider(color)

    companion object {
        val DOT_GENERAL = Color(0xFFF43F5E)
        val DOT_EXECUTIVE = Color(0xFFF59E0B)
        val DOT_MUSLIM = Color(0xFF10B981)
        val DOT_HINDU = Color(0xFF0EA5E9)
        val DOT_COLLEGE = Color(0xFF6366F1)
        val DOT_EXAM = Color(0xFFD946EF)
        val DOT_WEEKEND = Color(0xFFFB7185)
    }
}

object WidgetThemeEngine {

    fun swatchColor(mode: WidgetThemeMode): Color = when (mode) {
        WidgetThemeMode.LIGHT_MINIMAL -> Color(0xFFF1F5F9)
        WidgetThemeMode.DARK_GLASS -> Color(0xFF19263B)
        WidgetThemeMode.AMOLED_BLACK -> Color(0xFF000000)
        WidgetThemeMode.MATERIAL_YOU -> Color(0xFF3B82F6)
        WidgetThemeMode.EMERALD_MIST -> Color(0xFF0F766E)
        WidgetThemeMode.MIDNIGHT_NAVY -> Color(0xFF0B162C)
        WidgetThemeMode.LAVENDER_PAPER -> Color(0xFF6366F1)
        WidgetThemeMode.WARM_SAND -> Color(0xFFD97706)
        WidgetThemeMode.ROSE_QUARTZ -> Color(0xFFF43F5E)
        WidgetThemeMode.AURORA_PINE -> Color(0xFF0D4A42)
    }

    fun resolveColors(
        context: Context,
        themeMode: WidgetThemeMode,
        opacity: Float
    ): ResolvedWidgetColors {
        val clampedAlpha = opacity.coerceIn(0.40f, 1.0f)
        val systemNight = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

        val base = when (themeMode) {
            WidgetThemeMode.LIGHT_MINIMAL -> lightMinimalPalette()
            WidgetThemeMode.DARK_GLASS -> darkGlassPalette()
            WidgetThemeMode.AMOLED_BLACK -> amoledBlackPalette()
            WidgetThemeMode.MATERIAL_YOU -> resolveMaterialYouPalette(context, systemNight)
            WidgetThemeMode.EMERALD_MIST -> emeraldMistPalette()
            WidgetThemeMode.MIDNIGHT_NAVY -> midnightNavyPalette()
            WidgetThemeMode.LAVENDER_PAPER -> lavenderPaperPalette()
            WidgetThemeMode.WARM_SAND -> warmSandPalette()
            WidgetThemeMode.ROSE_QUARTZ -> roseQuartzPalette()
            WidgetThemeMode.AURORA_PINE -> auroraPinePalette()
        }

        // Apply transparency cleanly to outer shell while preserving crisp inner card contrast
        val innerAlpha = if (clampedAlpha < 0.72f) (clampedAlpha + 0.14f).coerceAtMost(0.96f) else 1f
        return base.copy(
            outerBg = base.outerBg.copy(alpha = clampedAlpha),
            cardBg = if (innerAlpha < 1f) base.cardBg.copy(alpha = innerAlpha) else base.cardBg
        )
    }

    private fun lightMinimalPalette() = ResolvedWidgetColors(
        outerBg = Color(0xFFF6F9FC),
        outerBorder = Color(0xFFDCE5EE),
        cardBg = Color(0xFFFFFFFF),
        cardBorder = Color(0xFFE2E8F0),
        subtleSurface = Color(0xFFF1F5F9),
        pillBg = Color(0xFFEFF4F9),
        brandTeal = Color(0xFF0F766E),
        brandTealTint = Color(0xFFD9F3EE),
        brandTealText = Color(0xFF0F766E),
        liveHighlightBg = Color(0xFFEBF8F5),
        liveHighlightBorder = Color(0xFFB3E5DA),
        noticeStripBg = Color(0xFFFEF5F5),
        noticeStripBorder = Color(0xFFF9D7D7),
        noticePdfBg = Color(0xFFFBE1E1),
        noticePdfText = Color(0xFFB91C1C),
        examCardBg = Color(0xFFF0FAF5),
        examCardBorder = Color(0xFFC2EBDA),
        examDateBoxBg = Color(0xFFEBFAF3),
        examDateBoxBorder = Color(0xFFB7E9D3),
        urgentAccent = Color(0xFFD99B26),
        urgentBadgeBg = Color(0xFFFEF3C7),
        urgentBadgeText = Color(0xFFB45309),
        warnBadgeBg = Color(0xFFFEF3C7),
        warnBadgeText = Color(0xFFB45309),
        infoBadgeBg = Color(0xFFDBEAFE),
        infoBadgeText = Color(0xFF1D4ED8),
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF475569),
        textMuted = Color(0xFF64748B),
        divider = Color(0xFFE2E8F0),
        avatarBg = Color(0xFFE2E8F0),
        avatarText = Color(0xFF334155),
        calWeekendHeader = Color(0xFFE11D48),
        calWeekendBg = Color(0xFFFFF1F2),
        calTodayBg = Color(0xFFFDE68A),
        calTodayBorder = Color(0xFFF59E0B),
        calTodayText = Color(0xFF0F172A),
        calSelectedBg = Color(0xFFE0F2FE),
        calSelectedBorder = Color(0xFF0F766E),
        calBannerBg = Color(0xFFEBF6F4),
        calBannerBorder = Color(0xFFCBE5DF),
        isDark = false
    )

    private fun darkGlassPalette() = ResolvedWidgetColors(
        outerBg = Color(0xFF111C2D),
        outerBorder = Color(0xFF263650),
        cardBg = Color(0xFF19263B),
        cardBorder = Color(0xFF2B3D5A),
        subtleSurface = Color(0xFF1F2F48),
        pillBg = Color(0xFF22334E),
        brandTeal = Color(0xFF14B8A6),
        brandTealTint = Color(0xFF123B38),
        brandTealText = Color(0xFF5EEAD4),
        liveHighlightBg = Color(0xFF113537),
        liveHighlightBorder = Color(0xFF1D5C5C),
        noticeStripBg = Color(0xFF2B1C24),
        noticeStripBorder = Color(0xFF522A38),
        noticePdfBg = Color(0xFF4A202B),
        noticePdfText = Color(0xFFFCA5A5),
        examCardBg = Color(0xFF122E2A),
        examCardBorder = Color(0xFF20514A),
        examDateBoxBg = Color(0xFF123732),
        examDateBoxBorder = Color(0xFF1F5D54),
        urgentAccent = Color(0xFFF59E0B),
        urgentBadgeBg = Color(0xFF422C11),
        urgentBadgeText = Color(0xFFFCD34D),
        warnBadgeBg = Color(0xFF422C11),
        warnBadgeText = Color(0xFFFCD34D),
        infoBadgeBg = Color(0xFF1E3256),
        infoBadgeText = Color(0xFF93C5FD),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFFCBD5E1),
        textMuted = Color(0xFF94A3B8),
        divider = Color(0xFF2B3C57),
        avatarBg = Color(0xFF293B58),
        avatarText = Color(0xFFE2E8F0),
        calWeekendHeader = Color(0xFFFDA4AF),
        calWeekendBg = Color(0xFF331B26),
        calTodayBg = Color(0xFF523910),
        calTodayBorder = Color(0xFFFBBF24),
        calTodayText = Color(0xFFFEF3C7),
        calSelectedBg = Color(0xFF154340),
        calSelectedBorder = Color(0xFF2DD4BF),
        calBannerBg = Color(0xFF132D38),
        calBannerBorder = Color(0xFF234D59),
        isDark = true
    )

    private fun amoledBlackPalette() = ResolvedWidgetColors(
        outerBg = Color(0xFF000000),
        outerBorder = Color(0xFF1E293B),
        cardBg = Color(0xFF0D1117),
        cardBorder = Color(0xFF1F2937),
        subtleSurface = Color(0xFF141A24),
        pillBg = Color(0xFF161E2B),
        brandTeal = Color(0xFF14B8A6),
        brandTealTint = Color(0xFF0D302D),
        brandTealText = Color(0xFF5EEAD4),
        liveHighlightBg = Color(0xFF0A2726),
        liveHighlightBorder = Color(0xFF14534E),
        noticeStripBg = Color(0xFF1C0F14),
        noticeStripBorder = Color(0xFF3E1C26),
        noticePdfBg = Color(0xFF3A1620),
        noticePdfText = Color(0xFFFCA5A5),
        examCardBg = Color(0xFF0A221E),
        examCardBorder = Color(0xFF18453E),
        examDateBoxBg = Color(0xFF0C2A25),
        examDateBoxBorder = Color(0xFF1B5349),
        urgentAccent = Color(0xFFF59E0B),
        urgentBadgeBg = Color(0xFF33210B),
        urgentBadgeText = Color(0xFFFCD34D),
        warnBadgeBg = Color(0xFF33210B),
        warnBadgeText = Color(0xFFFCD34D),
        infoBadgeBg = Color(0xFF152542),
        infoBadgeText = Color(0xFF93C5FD),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFCBD5E1),
        textMuted = Color(0xFF94A3B8),
        divider = Color(0xFF1E293B),
        avatarBg = Color(0xFF1F2937),
        avatarText = Color(0xFFF1F5F9),
        calWeekendHeader = Color(0xFFFDA4AF),
        calWeekendBg = Color(0xFF221017),
        calTodayBg = Color(0xFF422C08),
        calTodayBorder = Color(0xFFFBBF24),
        calTodayText = Color(0xFFFEF3C7),
        calSelectedBg = Color(0xFF0D302D),
        calSelectedBorder = Color(0xFF14B8A6),
        calBannerBg = Color(0xFF0B1C1E),
        calBannerBorder = Color(0xFF163D40),
        isDark = true
    )

    private fun emeraldMistPalette() = lightMinimalPalette().copy(
        outerBg = Color(0xFFECF8F5),
        outerBorder = Color(0xFFBCE6DB),
        cardBg = Color(0xFFFFFFFF),
        cardBorder = Color(0xFFCBECE3),
        subtleSurface = Color(0xFFE3F5F0),
        pillBg = Color(0xFFD9F2EB),
        brandTeal = Color(0xFF0D9488),
        brandTealTint = Color(0xFFCCFBF1),
        brandTealText = Color(0xFF0F766E),
        calWeekendBg = Color(0xFFFFF1F3),
        calBannerBg = Color(0xFFDCF5EE),
        calBannerBorder = Color(0xFFACE2D3)
    )

    private fun midnightNavyPalette() = darkGlassPalette().copy(
        outerBg = Color(0xFF0A1428),
        outerBorder = Color(0xFF1E3258),
        cardBg = Color(0xFF11203E),
        cardBorder = Color(0xFF233A66),
        subtleSurface = Color(0xFF16284B),
        pillBg = Color(0xFF1B3057),
        brandTeal = Color(0xFF38BDF8),
        brandTealTint = Color(0xFF12365E),
        brandTealText = Color(0xFF7DD3FC),
        liveHighlightBg = Color(0xFF102E52),
        liveHighlightBorder = Color(0xFF2563EB),
        calSelectedBg = Color(0xFF173A66),
        calSelectedBorder = Color(0xFF38BDF8),
        calBannerBg = Color(0xFF102647),
        calBannerBorder = Color(0xFF244577)
    )

    private fun lavenderPaperPalette() = lightMinimalPalette().copy(
        outerBg = Color(0xFFF3F1FB),
        outerBorder = Color(0xFFCFC6EA),
        cardBg = Color(0xFFFFFFFF),
        cardBorder = Color(0xFFDDD5F3),
        subtleSurface = Color(0xFFECE8F8),
        pillBg = Color(0xFFE8E2FA),
        brandTeal = Color(0xFF4F46E5),
        brandTealTint = Color(0xFFE0E7FF),
        brandTealText = Color(0xFF4338CA),
        liveHighlightBg = Color(0xFFEEF2FF),
        liveHighlightBorder = Color(0xFFA5B4FC),
        calWeekendBg = Color(0xFFFFF1F4),
        calSelectedBg = Color(0xFFE0E7FF),
        calSelectedBorder = Color(0xFF4F46E5),
        calBannerBg = Color(0xFFECE9FA),
        calBannerBorder = Color(0xFFC7BCF0)
    )

    private fun warmSandPalette() = lightMinimalPalette().copy(
        outerBg = Color(0xFFFAF5EC),
        outerBorder = Color(0xFFEADBC4),
        cardBg = Color(0xFFFFFEFB),
        cardBorder = Color(0xFFE9DEC9),
        subtleSurface = Color(0xFFF4ECDE),
        pillBg = Color(0xFFF2E6D2),
        brandTeal = Color(0xFF0F766E),
        brandTealTint = Color(0xFFDDF3EC),
        brandTealText = Color(0xFF115E59),
        calWeekendBg = Color(0xFFFFF0EE),
        calBannerBg = Color(0xFFF4ECE0),
        calBannerBorder = Color(0xFFE2D0B6),
        textPrimary = Color(0xFF292018),
        textSecondary = Color(0xFF5C4E3E)
    )

    private fun roseQuartzPalette() = lightMinimalPalette().copy(
        outerBg = Color(0xFFFFF4F6),
        outerBorder = Color(0xFFF7CBD4),
        cardBg = Color(0xFFFFFFFF),
        cardBorder = Color(0xFFF7D6DD),
        subtleSurface = Color(0xFFFDE9EE),
        pillBg = Color(0xFFFCE2E8),
        brandTeal = Color(0xFF0F766E),
        brandTealTint = Color(0xFFDDF5F0),
        brandTealText = Color(0xFF0F766E),
        calWeekendBg = Color(0xFFFFE4E9),
        calBannerBg = Color(0xFFFEEBEF),
        calBannerBorder = Color(0xFFF4C0CB)
    )

    private fun auroraPinePalette() = darkGlassPalette().copy(
        outerBg = Color(0xFF071917),
        outerBorder = Color(0xFF17403B),
        cardBg = Color(0xFF0E2925),
        cardBorder = Color(0xFF1D4D46),
        subtleSurface = Color(0xFF13332E),
        pillBg = Color(0xFF173D37),
        brandTeal = Color(0xFF2DD4BF),
        brandTealTint = Color(0xFF103F39),
        brandTealText = Color(0xFF99F6E4),
        liveHighlightBg = Color(0xFF0E3933),
        liveHighlightBorder = Color(0xFF14B8A6),
        calSelectedBg = Color(0xFF134840),
        calSelectedBorder = Color(0xFF2DD4BF),
        calBannerBg = Color(0xFF0D2F2A),
        calBannerBorder = Color(0xFF1E564E)
    )

    private fun resolveMaterialYouPalette(
        context: Context,
        isNight: Boolean
    ): ResolvedWidgetColors {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return if (isNight) darkGlassPalette() else lightMinimalPalette()
        }
        return runCatching {
            val accentStrong = Color(ContextCompat.getColor(context, android.R.color.system_accent1_600))
            val accentSoft = Color(ContextCompat.getColor(context, android.R.color.system_accent1_100))
            val accentDeep = Color(ContextCompat.getColor(context, android.R.color.system_accent1_800))
            val surfaceLight = Color(ContextCompat.getColor(context, android.R.color.system_neutral1_50))
            val cardLight = Color(ContextCompat.getColor(context, android.R.color.system_neutral1_0))
            val surfaceDark = Color(ContextCompat.getColor(context, android.R.color.system_neutral1_900))
            val cardDark = Color(ContextCompat.getColor(context, android.R.color.system_neutral1_800))
            val pillLight = Color(ContextCompat.getColor(context, android.R.color.system_neutral2_100))
            val pillDark = Color(ContextCompat.getColor(context, android.R.color.system_neutral2_700))

            if (isNight) {
                darkGlassPalette().copy(
                    outerBg = surfaceDark,
                    cardBg = cardDark,
                    pillBg = pillDark,
                    brandTeal = Color(ContextCompat.getColor(context, android.R.color.system_accent1_300)),
                    brandTealTint = accentDeep,
                    brandTealText = accentSoft,
                    liveHighlightBg = accentDeep.copy(alpha = 0.7f),
                    liveHighlightBorder = accentStrong,
                    calSelectedBg = accentDeep,
                    calSelectedBorder = Color(ContextCompat.getColor(context, android.R.color.system_accent1_300)),
                    calBannerBg = cardDark,
                    calBannerBorder = accentStrong
                )
            } else {
                lightMinimalPalette().copy(
                    outerBg = surfaceLight,
                    cardBg = cardLight,
                    pillBg = pillLight,
                    brandTeal = accentStrong,
                    brandTealTint = accentSoft,
                    brandTealText = accentDeep,
                    liveHighlightBg = accentSoft.copy(alpha = 0.52f),
                    liveHighlightBorder = accentStrong.copy(alpha = 0.35f),
                    examDateBoxBg = accentSoft.copy(alpha = 0.45f),
                    examDateBoxBorder = accentStrong.copy(alpha = 0.30f),
                    calSelectedBg = accentSoft,
                    calSelectedBorder = accentStrong,
                    calBannerBg = accentSoft.copy(alpha = 0.35f),
                    calBannerBorder = accentStrong.copy(alpha = 0.35f)
                )
            }
        }.getOrElse {
            if (isNight) darkGlassPalette() else lightMinimalPalette()
        }
    }
}

/**
 * Renders Glance headlines, brand title, localized dates & DB content using bundled
 * Fraunces (English) and Anek Bangla (Bengali) fonts into compact cached bitmaps,
 * keeping RemoteViews payloads safely well under Android's 1MB Binder limit.
 */
object WidgetTextBitmapRenderer {

    private val bitmapCache = object : LruCache<String, Bitmap>(180) {
        override fun sizeOf(key: String, value: Bitmap): Int = 1
    }

    @Volatile
    private var cachedFrauncesRegular: Typeface? = null
    @Volatile
    private var cachedFrauncesBold: Typeface? = null
    @Volatile
    private var cachedAnekRegular: Typeface? = null
    @Volatile
    private var cachedAnekBold: Typeface? = null

    private fun resolveTypeface(context: Context, text: String, bold: Boolean): Typeface {
        val isBn = AcademicScheduleLogic.containsBengaliScript(text)
        return if (isBn) {
            val base = cachedAnekRegular ?: runCatching {
                ResourcesCompat.getFont(context, R.font.anek_bangla)
            }.getOrNull()?.also { cachedAnekRegular = it } ?: Typeface.DEFAULT
            if (bold) {
                cachedAnekBold ?: Typeface.create(base, Typeface.BOLD).also { cachedAnekBold = it }
            } else {
                base
            }
        } else {
            val base = cachedFrauncesRegular ?: runCatching {
                ResourcesCompat.getFont(context, R.font.fraunces)
            }.getOrNull()?.also { cachedFrauncesRegular = it } ?: Typeface.SERIF
            if (bold) {
                cachedFrauncesBold ?: Typeface.create(base, Typeface.BOLD).also { cachedFrauncesBold = it }
            } else {
                base
            }
        }
    }

    fun renderSingleLine(
        context: Context,
        text: String,
        fontSp: Float,
        color: Color,
        bold: Boolean = false,
        maxWidthDp: Int = 260
    ): Bitmap {
        val clean = text.ifBlank { " " }
        val colorArgb = color.toArgb()
        val key = "1L|$clean|$fontSp|$colorArgb|$bold|$maxWidthDp"
        bitmapCache.get(key)?.let { if (!it.isRecycled) return it }

        val scale = context.resources.displayMetrics.density.coerceIn(1.5f, 2.4f)
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            this.color = colorArgb
            textSize = fontSp * scale
            typeface = resolveTypeface(context, clean, bold)
        }

        val maxWidthPx = (maxWidthDp * scale).toInt().coerceAtLeast(16)
        val ellipsized = TextUtils.ellipsize(clean, paint, maxWidthPx.toFloat(), TextUtils.TruncateAt.END).toString()
        val textWidth = paint.measureText(ellipsized).toInt().coerceIn(8, maxWidthPx)
        val fm = paint.fontMetrics
        val heightPx = (fm.descent - fm.ascent + 2f * scale).toInt().coerceIn(12, 160)

        val bmp = Bitmap.createBitmap(textWidth + 2, heightPx, Bitmap.Config.ARGB_8888)
        bmp.density = (scale * 160f).toInt()
        val canvas = Canvas(bmp)
        canvas.drawText(ellipsized, 1f, -fm.ascent + scale * 0.5f, paint)
        bitmapCache.put(key, bmp)
        return bmp
    }

    fun renderMultiLine(
        context: Context,
        text: String,
        fontSp: Float,
        color: Color,
        bold: Boolean = false,
        maxWidthDp: Int = 240,
        maxLines: Int = 2
    ): Bitmap {
        val clean = text.ifBlank { " " }
        val colorArgb = color.toArgb()
        val key = "ML|$clean|$fontSp|$colorArgb|$bold|$maxWidthDp|$maxLines"
        bitmapCache.get(key)?.let { if (!it.isRecycled) return it }

        val scale = context.resources.displayMetrics.density.coerceIn(1.5f, 2.3f)
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            this.color = colorArgb
            textSize = fontSp * scale
            typeface = resolveTypeface(context, clean, bold)
        }

        val widthPx = (maxWidthDp * scale).toInt().coerceAtLeast(48)
        val layout = StaticLayout.Builder.obtain(clean, 0, clean.length, paint, widthPx)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(false)
            .setEllipsize(TextUtils.TruncateAt.END)
            .setMaxLines(maxLines)
            .build()

        var maxUsedLineWidth = 8f
        for (i in 0 until layout.lineCount) {
            maxUsedLineWidth = maxOf(maxUsedLineWidth, layout.getLineWidth(i))
        }
        val finalW = (maxUsedLineWidth + 4f).toInt().coerceIn(12, widthPx + 4)
        val finalH = (layout.height + 2).coerceIn(16, 200)

        val bmp = Bitmap.createBitmap(finalW, finalH, Bitmap.Config.ARGB_8888)
        bmp.density = (scale * 160f).toInt()
        val canvas = Canvas(bmp)
        layout.draw(canvas)
        bitmapCache.put(key, bmp)
        return bmp
    }
}

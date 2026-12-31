package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.DailyQuoteLogic
import com.example.domain.model.DefaultLeadership
import com.example.domain.model.DefaultPhysicsQuotes
import com.example.domain.model.LeadershipProfileItem
import com.example.domain.model.PhysicsQuoteItem
import com.example.ui.theme.AnekBanglaFont
import com.example.util.ExternalLinks
import kotlinx.coroutines.delay

private const val LEADERSHIP_PREVIEW_MAX_CHARS = 220

// Daily Science Quote deep-teal palette matching reference design
private val QuoteTealStart = Color(0xFF0A4349)
private val QuoteTealMid = Color(0xFF08363B)
private val QuoteTealEnd = Color(0xFF062C31)
private val QuoteYellowAccent = Color(0xFFFACC15)
private val QuoteYellowDarkInk = Color(0xFF0A2428)
private val QuoteMarkGold = Color(0xFFAFA243)
private val QuoteMutedTeal = Color(0xFFB3D5D7)
private val QuoteSubtitleTeal = Color(0xFF81B9BD)
private val QuoteDividerColor = Color.White.copy(alpha = 0.14f)
private val QuoteGridLineColor = Color.White.copy(alpha = 0.055f)
private val QuoteCopyPillBg = Color.White.copy(alpha = 0.07f)
private val QuoteCopyPillBorder = Color.White.copy(alpha = 0.24f)

// Leadership light-navy blueprint palette matching reference design
private val LeaderBgStart = Color(0xFFFAFCFF)
private val LeaderBgEnd = Color(0xFFF1F7FD)
private val LeaderBorder = Color(0xFFD4E2F1)
private val LeaderNavy = Color(0xFF0F3D73)
private val LeaderNavyDark = Color(0xFF0A2548)
private val LeaderKicker = Color(0xFF1D4F88)
private val LeaderMuted = Color(0xFF4B6483)
private val LeaderQuoteStroke = Color(0xFF8AA1BE)
private val LeaderTabContainerBg = Color(0xFFE5EFF9)
private val LeaderDividerColor = Color(0xFFDAE6F2)
private val LeaderGridLineColor = Color(0xFFC5D8EC).copy(alpha = 0.28f)
private val LeaderRingColor = Color(0xFFB0C8E2).copy(alpha = 0.42f)

@Suppress("DEPRECATION")
@Composable
fun DailyScienceQuoteCard(
    quotes: List<PhysicsQuoteItem>,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val resolvedQuotes = remember(quotes) {
        if (quotes.isNotEmpty()) quotes else DefaultPhysicsQuotes.items
    }
    var currentIndex by remember(resolvedQuotes.size) {
        mutableIntStateOf(DailyQuoteLogic.indexForDate(resolvedQuotes.size))
    }
    var copiedRecently by remember { mutableStateOf(false) }

    LaunchedEffect(copiedRecently) {
        if (copiedRecently) {
            delay(2000L)
            copiedRecently = false
        }
    }

    val safeIndex = currentIndex.coerceIn(0, (resolvedQuotes.size - 1).coerceAtLeast(0))
    val currentQuote = resolvedQuotes[safeIndex]
    val bnQuote = remember(currentQuote.quoteTextBn) {
        DailyQuoteLogic.sanitizeQuoteText(currentQuote.quoteTextBn)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = QuoteTealMid,
        shadowElevation = 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_daily_quote_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(QuoteTealStart, QuoteTealMid, QuoteTealEnd)
                    )
                )
        ) {
            // Subtle square graph-grid + bottom-right atomic orbital ellipses
            Canvas(modifier = Modifier.matchParentSize()) {
                val cellSize = 30.dp.toPx()
                var x = cellSize
                while (x < size.width) {
                    drawLine(
                        color = QuoteGridLineColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1f
                    )
                    x += cellSize
                }
                var y = cellSize
                while (y < size.height) {
                    drawLine(
                        color = QuoteGridLineColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                    y += cellSize
                }

                // Atomic orbital rings at bottom-right
                val center = Offset(size.width * 0.87f, size.height * 0.90f)
                val ringStroke = Stroke(width = 1.4.dp.toPx())
                val dashedStroke = Stroke(
                    width = 1.3.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = 74.dp.toPx(),
                    center = center,
                    style = dashedStroke
                )
                val ovalSize = Size(190.dp.toPx(), 78.dp.toPx())
                val ovalTopLeft = Offset(center.x - ovalSize.width / 2f, center.y - ovalSize.height / 2f)
                rotate(degrees = 26f, pivot = center) {
                    drawOval(
                        color = Color.White.copy(alpha = 0.10f),
                        topLeft = ovalTopLeft,
                        size = ovalSize,
                        style = ringStroke
                    )
                }
                rotate(degrees = -26f, pivot = center) {
                    drawOval(
                        color = Color.White.copy(alpha = 0.085f),
                        topLeft = ovalTopLeft,
                        size = ovalSize,
                        style = ringStroke
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header row: golden kicker + 2-line white heading | কপি pill + yellow পরবর্তী pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "বিজ্ঞানের অনুপ্রেরণা",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            ),
                            color = QuoteYellowAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "আজকের\nবিজ্ঞান উক্তি",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                lineHeight = 23.sp
                            ),
                            color = Color.White,
                            maxLines = 2
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = QuoteCopyPillBg,
                            border = BorderStroke(
                                1.dp,
                                if (copiedRecently) QuoteYellowAccent else QuoteCopyPillBorder
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    clipboard.setText(
                                        AnnotatedString("\"$bnQuote\" - ${currentQuote.authorName}")
                                    )
                                    copiedRecently = true
                                }
                                .testTag("daily_quote_copy_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (copiedRecently) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                    contentDescription = "উক্তিটি কপি করুন",
                                    tint = if (copiedRecently) QuoteYellowAccent else QuoteSubtitleTeal,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "কপি",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    ),
                                    color = if (copiedRecently) QuoteYellowAccent else Color.White,
                                    maxLines = 1
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = QuoteYellowAccent,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    currentIndex = (safeIndex + 1) % resolvedQuotes.size
                                    copiedRecently = false
                                }
                                .testTag("daily_quote_next_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "অন্য একটি উক্তি দেখুন",
                                    tint = QuoteYellowDarkInk,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = "পরবর্তী",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    ),
                                    color = QuoteYellowDarkInk,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = QuoteDividerColor, thickness = 1.dp)

                AnimatedContent(
                    targetState = currentQuote,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "daily_quote_transition"
                ) { quoteItem ->
                    val displayBn = DailyQuoteLogic.sanitizeQuoteText(quoteItem.quoteTextBn)
                    val displayEn = DailyQuoteLogic.sanitizeQuoteText(quoteItem.quoteTextEn)

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Outlined double-quote mark (strictly no star icon)
                        OutlinedDoubleQuoteGlyph(
                            strokeColor = QuoteMarkGold,
                            width = 30.dp,
                            height = 24.dp,
                            strokeWidth = 2.dp
                        )

                        Text(
                            text = "“$displayBn”",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                lineHeight = 28.sp
                            ),
                            color = Color.White,
                            modifier = Modifier.testTag("daily_quote_text_bn")
                        )

                        if (displayEn.isNotBlank() && displayEn != displayBn) {
                            HorizontalDivider(color = QuoteDividerColor, thickness = 1.dp)
                            Text(
                                text = displayEn,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp
                                ),
                                color = QuoteMutedTeal,
                                modifier = Modifier.testTag("daily_quote_text_en")
                            )
                        }

                        HorizontalDivider(color = QuoteDividerColor, thickness = 1.dp)

                        // Author row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PortraitAvatar(
                                imageUrl = quoteItem.authorImageUrl,
                                name = quoteItem.authorName,
                                accentColor = Color.White,
                                backgroundTint = Color.White.copy(alpha = 0.14f),
                                borderColor = Color.White.copy(alpha = 0.35f),
                                sizeDp = 46
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Text(
                                    text = quoteItem.authorName,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp
                                    ),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("daily_quote_author")
                                )
                                Text(
                                    text = "পদার্থবিদ ও চিন্তাবিদ",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontSize = 12.sp
                                    ),
                                    color = QuoteSubtitleTeal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LeadershipSectionCard(
    profiles: List<LeadershipProfileItem>,
    onOpenVideoLink: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resolvedProfiles = remember(profiles) {
        if (profiles.isNotEmpty()) profiles else DefaultLeadership.items
    }
    var currentIndex by remember(resolvedProfiles.size) { mutableIntStateOf(0) }
    var expanded by remember(currentIndex) { mutableStateOf(false) }

    val safeIndex = currentIndex.coerceIn(0, (resolvedProfiles.size - 1).coerceAtLeast(0))
    val currentProfile = resolvedProfiles[safeIndex]
    val fullMessage = currentProfile.message.trim()
    val canExpand = fullMessage.length > LEADERSHIP_PREVIEW_MAX_CHARS
    val displayMessage = if (!canExpand || expanded) {
        fullMessage
    } else {
        fullMessage.take(LEADERSHIP_PREVIEW_MAX_CHARS).trimEnd() + "..."
    }

    val counterLabel = if (resolvedProfiles.size > 1) {
        val currentBn = AcademicScheduleLogic.toBengaliDigits((safeIndex + 1).toString())
        val totalBn = AcademicScheduleLogic.toBengaliDigits(resolvedProfiles.size.toString())
        "$currentBn / $totalBn"
    } else {
        null
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = LeaderBgStart,
        border = BorderStroke(1.dp, LeaderBorder),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_leadership_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(LeaderBgStart, LeaderBgEnd)
                    )
                )
        ) {
            // Subtle square blueprint grid + bottom-right concentric rings
            Canvas(modifier = Modifier.matchParentSize()) {
                val cellSize = 30.dp.toPx()
                var x = cellSize
                while (x < size.width) {
                    drawLine(
                        color = LeaderGridLineColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1f
                    )
                    x += cellSize
                }
                var y = cellSize
                while (y < size.height) {
                    drawLine(
                        color = LeaderGridLineColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                    y += cellSize
                }

                val center = Offset(size.width * 0.85f, size.height * 0.87f)
                val solidStroke = Stroke(width = 1.dp.toPx())
                val dashedStroke = Stroke(
                    width = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 9f), 0f)
                )
                drawCircle(
                    color = LeaderRingColor,
                    radius = 52.dp.toPx(),
                    center = center,
                    style = solidStroke
                )
                drawCircle(
                    color = LeaderRingColor.copy(alpha = 0.34f),
                    radius = 78.dp.toPx(),
                    center = center,
                    style = solidStroke
                )
                drawCircle(
                    color = LeaderRingColor.copy(alpha = 0.48f),
                    radius = 104.dp.toPx(),
                    center = center,
                    style = dashedStroke
                )
                drawCircle(
                    color = LeaderRingColor.copy(alpha = 0.25f),
                    radius = 132.dp.toPx(),
                    center = center,
                    style = solidStroke
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header: kicker + bold navy heading
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "প্রশাসনিক ও প্রাতিষ্ঠানিক নেতৃত্ব",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = LeaderKicker,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "কলেজ নেতৃত্ব ও শুভেচ্ছা বার্তা",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            lineHeight = 25.sp
                        ),
                        color = LeaderNavyDark,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Segmented role selector tab container
                if (resolvedProfiles.size > 1) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = LeaderTabContainerBg,
                        border = BorderStroke(1.dp, LeaderBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            resolvedProfiles.forEachIndexed { idx, profile ->
                                val isSelected = idx == safeIndex
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) LeaderNavy else Color.Transparent,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { currentIndex = idx }
                                        .testTag("leadership_tab_${profile.id}")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = profile.shortRoleLabel,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = AnekBanglaFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            ),
                                            color = if (isSelected) Color.White else LeaderNavy,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = LeaderDividerColor, thickness = 1.dp)

                // Active profile message + avatar + actions
                AnimatedContent(
                    targetState = currentProfile,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "leadership_profile_transition"
                ) { profile ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Quote meta row: outlined quote glyph + role label | counter badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedDoubleQuoteGlyph(
                                    strokeColor = LeaderQuoteStroke,
                                    width = 24.dp,
                                    height = 19.dp,
                                    strokeWidth = 1.8.dp
                                )
                                Text(
                                    text = profile.messageTitleLabel,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = LeaderKicker,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("leadership_message_title")
                                )
                            }
                            if (counterLabel != null) {
                                Text(
                                    text = counterLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    ),
                                    color = LeaderMuted,
                                    modifier = Modifier
                                        .padding(start = 8.dp)
                                        .testTag("leadership_counter_badge")
                                )
                            }
                        }

                        // Message body
                        if (fullMessage.isNotBlank()) {
                            Text(
                                text = "“$displayMessage”",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    lineHeight = 25.sp
                                ),
                                color = LeaderNavyDark,
                                modifier = Modifier.testTag("leadership_message_body")
                            )

                            if (canExpand) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { expanded = !expanded }
                                        .padding(vertical = 6.dp, horizontal = 2.dp)
                                        .testTag("leadership_expand_button"),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = if (expanded) "সংক্ষিপ্ত করুন" else "সম্পূর্ণ বার্তাটি পড়ুন",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        ),
                                        color = LeaderNavy
                                    )
                                }
                            }
                        }

                        // Optional video message button
                        if (profile.videoUrl.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = LeaderNavy,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onOpenVideoLink(profile.videoUrl, "${profile.name} — ভিডিও বার্তা")
                                    }
                                    .testTag("leadership_video_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayCircle,
                                        contentDescription = "ভিডিও চালান",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ভিডিও বার্তা দেখুন",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp
                                        ),
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = LeaderDividerColor, thickness = 1.dp)

                        // Leader portrait + name + designation
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PortraitAvatar(
                                imageUrl = profile.imageUrl,
                                name = profile.name,
                                accentColor = LeaderNavy,
                                backgroundTint = LeaderTabContainerBg,
                                borderColor = LeaderBorder,
                                sizeDp = 56
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = profile.name,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.5.sp
                                    ),
                                    color = LeaderNavyDark,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("leadership_active_name")
                                )
                                Text(
                                    text = profile.designation,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontSize = 12.5.sp
                                    ),
                                    color = LeaderMuted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Bottom action bar: Call & Facebook pills left | < and > rounded-square buttons right
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (profile.phone.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, LeaderBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { ExternalLinks.dialPhoneNumber(context, profile.phone) }
                                        .testTag("leadership_call_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Call,
                                            contentDescription = "সরাসরি ফোন করুন",
                                            tint = LeaderNavy,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "কল",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = AnekBanglaFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            ),
                                            color = LeaderNavyDark,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            if (profile.facebookLink.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, LeaderBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { ExternalLinks.openWebUrl(context, profile.facebookLink) }
                                        .testTag("leadership_facebook_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        OutlinedFacebookGlyph(
                                            strokeColor = LeaderNavy,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "ফেসবুক",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = AnekBanglaFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            ),
                                            color = LeaderNavyDark,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            if (resolvedProfiles.size > 1) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, LeaderBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            currentIndex = (safeIndex - 1 + resolvedProfiles.size) % resolvedProfiles.size
                                        }
                                        .testTag("leadership_prev_button")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ChevronLeft,
                                            contentDescription = "পূর্ববর্তী নেতৃত্ব",
                                            tint = LeaderNavyDark,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, LeaderBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            currentIndex = (safeIndex + 1) % resolvedProfiles.size
                                        }
                                        .testTag("leadership_next_button")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ChevronRight,
                                            contentDescription = "পরবর্তী নেতৃত্ব",
                                            tint = LeaderNavyDark,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Custom crisp outlined double-quotation mark glyph matching both reference cards.
 * Drawn via Canvas so no filled Material icon or star icon is used.
 */
@Composable
private fun OutlinedDoubleQuoteGlyph(
    strokeColor: Color,
    width: Dp,
    height: Dp,
    strokeWidth: Dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(width = width, height = height)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = strokeWidth.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        fun buildQuotePath(offsetX: Float): Path = Path().apply {
            val left = offsetX
            val top = h * 0.08f
            val right = offsetX + w * 0.36f
            val midY = h * 0.54f
            val bottom = h * 0.92f
            moveTo(left + w * 0.04f, top)
            lineTo(right - w * 0.04f, top)
            quadraticTo(right, top, right, top + h * 0.14f)
            lineTo(right, midY)
            cubicTo(
                right, h * 0.78f,
                left + w * 0.22f, bottom,
                left + w * 0.06f, bottom
            )
            lineTo(left + w * 0.06f, h * 0.74f)
            cubicTo(
                left + w * 0.16f, h * 0.74f,
                left + w * 0.19f, h * 0.66f,
                left + w * 0.19f, midY
            )
            lineTo(left + w * 0.04f, midY)
            quadraticTo(left, midY, left, midY - h * 0.12f)
            lineTo(left, top + h * 0.14f)
            quadraticTo(left, top, left + w * 0.04f, top)
            close()
        }

        drawPath(path = buildQuotePath(w * 0.04f), color = strokeColor, style = stroke)
        drawPath(path = buildQuotePath(w * 0.56f), color = strokeColor, style = stroke)
    }
}

@Composable
private fun OutlinedFacebookGlyph(
    strokeColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = 1.4.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        val path = Path().apply {
            moveTo(w * 0.78f, h * 0.08f)
            lineTo(w * 0.60f, h * 0.08f)
            cubicTo(w * 0.42f, h * 0.08f, w * 0.36f, h * 0.20f, w * 0.36f, h * 0.36f)
            lineTo(w * 0.36f, h * 0.46f)
            lineTo(w * 0.22f, h * 0.46f)
            lineTo(w * 0.22f, h * 0.62f)
            lineTo(w * 0.36f, h * 0.62f)
            lineTo(w * 0.36f, h * 0.94f)
            lineTo(w * 0.55f, h * 0.94f)
            lineTo(w * 0.55f, h * 0.62f)
            lineTo(w * 0.72f, h * 0.62f)
            lineTo(w * 0.75f, h * 0.46f)
            lineTo(w * 0.55f, h * 0.46f)
            lineTo(w * 0.55f, h * 0.35f)
            cubicTo(w * 0.55f, h * 0.28f, w * 0.58f, h * 0.24f, w * 0.66f, h * 0.24f)
            lineTo(w * 0.78f, h * 0.24f)
            close()
        }
        drawPath(path = path, color = strokeColor, style = stroke)
    }
}

@Composable
private fun PortraitAvatar(
    imageUrl: String,
    name: String,
    accentColor: Color,
    backgroundTint: Color,
    borderColor: Color,
    sizeDp: Int
) {
    val context = LocalContext.current
    val initial = name.trim().firstOrNull()?.toString() ?: "A"
    val resolvedUrl = remember(imageUrl) { ExternalLinks.resolveMediaUrl(imageUrl) }

    Surface(
        shape = CircleShape,
        color = backgroundTint,
        border = BorderStroke(1.5.dp, borderColor),
        modifier = Modifier.size(sizeDp.dp)
    ) {
        if (!resolvedUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(resolvedUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                loading = {
                    MonogramCircle(initial = initial, color = accentColor)
                },
                error = {
                    MonogramCircle(initial = initial, color = accentColor)
                },
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else {
            MonogramCircle(initial = initial, color = accentColor)
        }
    }
}

@Composable
private fun MonogramCircle(initial: String, color: Color) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = AnekBanglaFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp
            ),
            color = color
        )
    }
}

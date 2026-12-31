package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LeadershipWarmBorder
import com.example.ui.theme.LeadershipWarmEnd
import com.example.ui.theme.LeadershipWarmInk
import com.example.ui.theme.LeadershipWarmMid
import com.example.ui.theme.LeadershipWarmStart
import com.example.ui.theme.NewsViolet
import com.example.ui.theme.QuoteVioletBorder
import com.example.ui.theme.QuoteVioletEnd
import com.example.ui.theme.QuoteVioletInk
import com.example.ui.theme.QuoteVioletMid
import com.example.ui.theme.QuoteVioletStart
import com.example.ui.theme.SuccessEmerald
import com.example.util.ExternalLinks
import kotlinx.coroutines.delay

private const val LEADERSHIP_PREVIEW_MAX_CHARS = 220

@Suppress("DEPRECATION")
@Composable
fun DailyScienceQuoteCard(
    quotes: List<PhysicsQuoteItem>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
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
    val enQuote = remember(currentQuote.quoteTextEn) {
        DailyQuoteLogic.sanitizeQuoteText(currentQuote.quoteTextEn)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = QuoteVioletMid,
        border = BorderStroke(1.dp, QuoteVioletBorder),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_daily_quote_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(QuoteVioletStart, QuoteVioletMid, QuoteVioletEnd)
                    )
                )
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NewsViolet.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, NewsViolet.copy(alpha = 0.28f)),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "আজকের বিজ্ঞান উক্তি",
                            tint = QuoteVioletInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "বিজ্ঞানের অনুপ্রেরণা",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.5.sp
                        ),
                        color = NewsViolet,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "আজকের বিজ্ঞান উক্তি",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        ),
                        color = QuoteVioletInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.FormatQuote,
                    contentDescription = null,
                    tint = NewsViolet.copy(alpha = 0.35f),
                    modifier = Modifier.size(28.dp)
                )
            }

            // Quote body card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, QuoteVioletBorder.copy(alpha = 0.8f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = currentQuote,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "daily_quote_transition"
                ) { quoteItem ->
                    val displayBn = DailyQuoteLogic.sanitizeQuoteText(quoteItem.quoteTextBn)
                    val displayEn = DailyQuoteLogic.sanitizeQuoteText(quoteItem.quoteTextEn)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "“$displayBn”",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                lineHeight = 21.sp
                            ),
                            color = QuoteVioletInk,
                            modifier = Modifier.testTag("daily_quote_text_bn")
                        )

                        if (displayEn.isNotBlank() && displayEn != displayBn) {
                            HorizontalDivider(color = QuoteVioletBorder.copy(alpha = 0.6f))
                            Text(
                                text = displayEn,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp
                                ),
                                color = InkSecondary,
                                modifier = Modifier.testTag("daily_quote_text_en")
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        // Author row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            PortraitAvatar(
                                imageUrl = quoteItem.authorImageUrl,
                                name = quoteItem.authorName,
                                accentColor = QuoteVioletInk,
                                backgroundTint = QuoteVioletStart,
                                borderColor = QuoteVioletBorder,
                                sizeDp = 38
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = quoteItem.authorName,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp
                                    ),
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("daily_quote_author")
                                )
                                Text(
                                    text = "পদার্থবিদ ও চিন্তাবিদ",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontSize = 10.5.sp
                                    ),
                                    color = NewsViolet
                                )
                            }
                        }
                    }
                }
            }

            // Strictly 2 action buttons: কপি and পরবর্তী
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, if (copiedRecently) SuccessEmerald else QuoteVioletBorder),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            clipboard.setText(AnnotatedString("\"$bnQuote\" - ${currentQuote.authorName}"))
                            copiedRecently = true
                        }
                        .testTag("daily_quote_copy_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (copiedRecently) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            contentDescription = "উক্তিটি কপি করুন",
                            tint = if (copiedRecently) SuccessEmerald else QuoteVioletInk,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "কপি",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = if (copiedRecently) SuccessEmerald else QuoteVioletInk
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = QuoteVioletInk,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            currentIndex = (safeIndex + 1) % resolvedQuotes.size
                            copiedRecently = false
                        }
                        .testTag("daily_quote_next_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "অন্য একটি উক্তি দেখুন",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "পরবর্তী",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = Color.White
                        )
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
        shape = RoundedCornerShape(18.dp),
        color = LeadershipWarmMid,
        border = BorderStroke(1.dp, LeadershipWarmBorder),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_leadership_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(LeadershipWarmStart, LeadershipWarmMid, LeadershipWarmEnd)
                    )
                )
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Section header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LeadershipWarmInk.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, LeadershipWarmBorder),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Groups,
                            contentDescription = "কলেজ নেতৃত্ব ও শুভেচ্ছা বার্তা",
                            tint = LeadershipWarmInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "প্রশাসনিক ও প্রাতিষ্ঠানিক নেতৃত্ব",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.5.sp
                        ),
                        color = LeadershipWarmInk.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "কলেজ নেতৃত্ব ও শুভেচ্ছা বার্তা",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        ),
                        color = LeadershipWarmInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (counterLabel != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, LeadershipWarmBorder),
                        modifier = Modifier.testTag("leadership_counter_badge")
                    ) {
                        Text(
                            text = counterLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.5.sp
                            ),
                            color = LeadershipWarmInk,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Role selector tabs
            if (resolvedProfiles.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    resolvedProfiles.forEachIndexed { idx, profile ->
                        val isSelected = idx == safeIndex
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) LeadershipWarmInk else Color.White.copy(alpha = 0.78f),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) LeadershipWarmInk else LeadershipWarmBorder
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { currentIndex = idx }
                                .testTag("leadership_tab_${profile.id}")
                        ) {
                            Text(
                                text = profile.shortRoleLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ),
                                color = if (isSelected) Color.White else LeadershipWarmInk,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Active Leader Profile & Message Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, LeadershipWarmBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = currentProfile,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "leadership_profile_transition"
                ) { profile ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        // Avatar + Name + Designation
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PortraitAvatar(
                                imageUrl = profile.imageUrl,
                                name = profile.name,
                                accentColor = LeadershipWarmInk,
                                backgroundTint = LeadershipWarmStart,
                                borderColor = LeadershipWarmBorder,
                                sizeDp = 50
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = profile.name,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    ),
                                    color = InkPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("leadership_active_name")
                                )
                                Text(
                                    text = profile.designation,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontSize = 11.sp
                                    ),
                                    color = InkSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Subtitle pill
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = LeadershipWarmStart,
                            border = BorderStroke(1.dp, LeadershipWarmBorder.copy(alpha = 0.8f))
                        ) {
                            Text(
                                text = profile.messageTitleLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.5.sp
                                ),
                                color = LeadershipWarmInk,
                                modifier = Modifier
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                    .testTag("leadership_message_title")
                            )
                        }

                        // Message blockquote
                        if (fullMessage.isNotBlank()) {
                            Text(
                                text = "“$displayMessage”",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 12.5.sp,
                                    lineHeight = 19.sp
                                ),
                                color = InkPrimary,
                                modifier = Modifier.testTag("leadership_message_body")
                            )

                            if (canExpand) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { expanded = !expanded }
                                        .padding(vertical = 4.dp, horizontal = 2.dp)
                                        .testTag("leadership_expand_button")
                                ) {
                                    Text(
                                        text = if (expanded) "সংক্ষিপ্ত করুন" else "সম্পূর্ণ বার্তাটি পড়ুন",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.5.sp
                                        ),
                                        color = LeadershipWarmInk
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Icon(
                                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = if (expanded) "সংক্ষিপ্ত করুন" else "সম্পূর্ণ বার্তাটি পড়ুন",
                                        tint = LeadershipWarmInk,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        // Optional video message launch button (opens in hardened in-app video viewer)
                        if (profile.videoUrl.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = LeadershipWarmInk,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onOpenVideoLink(profile.videoUrl, "${profile.name} — ভিডিও বার্তা")
                                    }
                                    .testTag("leadership_video_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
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
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        ),
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = LeadershipWarmBorder.copy(alpha = 0.6f))

                        // Actions row: Call, Facebook, Prev / Next
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (profile.phone.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = LeadershipWarmStart,
                                    border = BorderStroke(1.dp, LeadershipWarmBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(9.dp))
                                        .clickable { ExternalLinks.dialPhoneNumber(context, profile.phone) }
                                        .testTag("leadership_call_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Call,
                                            contentDescription = "সরাসরি ফোন করুন",
                                            tint = LeadershipWarmInk,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "কল",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = AnekBanglaFont,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp
                                            ),
                                            color = LeadershipWarmInk
                                        )
                                    }
                                }
                            }

                            if (profile.facebookLink.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = LeadershipWarmStart,
                                    border = BorderStroke(1.dp, LeadershipWarmBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(9.dp))
                                        .clickable { ExternalLinks.openWebUrl(context, profile.facebookLink) }
                                        .testTag("leadership_facebook_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Public,
                                            contentDescription = "অফিসিয়াল ফেসবুক পেজ",
                                            tint = LeadershipWarmInk,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "ফেসবুক",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = AnekBanglaFont,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp
                                            ),
                                            color = LeadershipWarmInk
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            if (resolvedProfiles.size > 1) {
                                Surface(
                                    shape = CircleShape,
                                    color = LeadershipWarmStart,
                                    border = BorderStroke(1.dp, LeadershipWarmBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .clickable {
                                            currentIndex = (safeIndex - 1 + resolvedProfiles.size) % resolvedProfiles.size
                                        }
                                        .testTag("leadership_prev_button")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ChevronLeft,
                                            contentDescription = "পূর্ববর্তী নেতৃত্ব",
                                            tint = LeadershipWarmInk,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = LeadershipWarmInk,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .clickable {
                                            currentIndex = (safeIndex + 1) % resolvedProfiles.size
                                        }
                                        .testTag("leadership_next_button")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ChevronRight,
                                            contentDescription = "পরবর্তী নেতৃত্ব",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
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

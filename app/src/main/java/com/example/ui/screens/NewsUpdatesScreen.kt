package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.remote.AppEndpoints
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.NewsArticle
import com.example.ui.components.EmptyAcademicStateCard
import com.example.ui.components.FullScreenImageViewerDialog
import com.example.ui.components.MoreModuleTopBar
import com.example.ui.components.RichMarkdownNewsBody
import com.example.ui.components.cleanImageCaption
import com.example.ui.components.stripMarkdownMarks
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceTinted
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NewsViolet
import com.example.ui.theme.NewsVioletInk
import com.example.ui.theme.NewsVioletTint
import com.example.ui.theme.PracticalIndigo
import com.example.ui.theme.PracticalIndigoTint
import com.example.ui.theme.SkyHighlight
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCanvas
import com.example.ui.theme.bilingualText
import com.example.ui.viewmodel.AppUiState
import com.example.util.ExternalLinks
import kotlin.math.roundToInt

private const val ALL_NEWS_CATEGORY = "সব খবর"

@Composable
fun NewsUpdatesScreen(
    uiState: AppUiState,
    onNewsClick: (NewsArticle) -> Unit,
    onBack: () -> Unit,
    onSyncNow: () -> Unit,
    onOpenInAppLink: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(ALL_NEWS_CATEGORY) }

    val allArticles = uiState.newsArticles
    val categories = remember(allArticles) {
        allArticles.map { it.category.trim() }.filter { it.isNotEmpty() }.distinct()
    }
    val latestDateLabel = remember(allArticles) {
        allArticles.firstOrNull()?.createdAt
            ?.let { AcademicScheduleLogic.formatBengaliDate(it) }
            ?.takeIf { it.isNotBlank() }
            ?: "আপডেট"
    }

    val filteredArticles = remember(allArticles, query, selectedCategory) {
        val q = query.trim()
        allArticles.filter { article ->
            val categoryMatch = selectedCategory == ALL_NEWS_CATEGORY ||
                article.category.trim().equals(selectedCategory, ignoreCase = true)
            val queryMatch = q.isEmpty() ||
                stripMarkdownMarks(article.title).contains(q, ignoreCase = true) ||
                stripMarkdownMarks(article.excerpt).contains(q, ignoreCase = true) ||
                article.authorName.contains(q, ignoreCase = true) ||
                article.category.contains(q, ignoreCase = true)
            categoryMatch && queryMatch
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateCanvas)
    ) {
        MoreModuleTopBar(
            titleEn = "News & Blog",
            titleBn = "খবর ও ব্লগ",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = onSyncNow,
                    modifier = Modifier.testTag("updates_sync_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_sync_now),
                        tint = SkyHighlight,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = { onOpenInAppLink(AppEndpoints.WEBSITE_NEWS_URL, "News & Blog") },
                    modifier = Modifier.testTag("updates_website_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Website",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Compact 3-column summary row
            item(key = "news_stats_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompactNewsStatTile(
                        icon = Icons.Rounded.Newspaper,
                        iconTint = NewsViolet,
                        iconBg = NewsVioletTint,
                        value = "${AcademicScheduleLogic.toBengaliDigits(allArticles.size.toString())}টি",
                        label = "মোট খবর",
                        borderColor = NewsViolet.copy(alpha = 0.28f),
                        modifier = Modifier.weight(1f)
                    )
                    CompactNewsStatTile(
                        icon = Icons.Rounded.Layers,
                        iconTint = PracticalIndigo,
                        iconBg = PracticalIndigoTint,
                        value = "${AcademicScheduleLogic.toBengaliDigits(categories.size.coerceAtLeast(1).toString())}টি",
                        label = "ক্যাটাগরি",
                        borderColor = SlateBorder,
                        modifier = Modifier.weight(1f)
                    )
                    CompactNewsStatTile(
                        icon = Icons.Rounded.CalendarToday,
                        iconTint = AcademicTealDeep,
                        iconBg = AcademicTealTint,
                        value = latestDateLabel,
                        label = "সর্বশেষ",
                        borderColor = SlateBorder,
                        modifier = Modifier.weight(1.25f)
                    )
                }
            }

            // Compact search + category filter bar
            item(key = "news_search_filter_card") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardSurface,
                    shadowElevation = 1.dp,
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CardSurfaceTinted,
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 10.dp, end = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = NewsViolet,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(vertical = 10.dp)
                                ) {
                                    if (query.isEmpty()) {
                                        Text(
                                            text = "নিউজ, লেখক বা ক্যাটাগরি খুঁজুন...",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = AnekBanglaFont,
                                                fontSize = 13.sp
                                            ),
                                            color = InkMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    BasicTextField(
                                        value = query,
                                        onValueChange = { query = it },
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontSize = 13.sp,
                                            color = InkPrimary
                                        ),
                                        cursorBrush = SolidColor(NewsViolet),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("news_search_input")
                                    )
                                }
                                if (query.isNotEmpty()) {
                                    IconButton(
                                        onClick = { query = "" },
                                        modifier = Modifier.testTag("news_clear_search")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Clear,
                                            contentDescription = "Clear",
                                            tint = InkMuted,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        ExternalLinks.shareContent(
                                            context = context,
                                            title = "AHC Physics নিউজ ও ব্লগ",
                                            body = "সর্বশেষ খবর ও ব্লগ পড়ুন",
                                            url = AppEndpoints.WEBSITE_NEWS_URL
                                        )
                                    },
                                    modifier = Modifier.testTag("news_search_share_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = "Share News",
                                        tint = InkMuted,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val chipCategories = listOf(ALL_NEWS_CATEGORY) + categories
                            chipCategories.forEach { category ->
                                val selected = selectedCategory == category
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .clickable { selectedCategory = category }
                                        .testTag("news_category_chip_$category"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) NewsViolet else CardSurfaceTinted,
                                        border = if (selected) null else BorderStroke(1.dp, SlateBorder)
                                    ) {
                                        Text(
                                            text = bilingualText(category),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = AnekBanglaFont,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 12.sp
                                            ),
                                            color = if (selected) Color.White else InkPrimary,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = buildAnnotatedString {
                                append("প্রদর্শিত: ")
                                withStyle(
                                    SpanStyle(
                                        color = NewsViolet,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                ) {
                                    append("${AcademicScheduleLogic.toBengaliDigits(filteredArticles.size.toString())}টি")
                                }
                                append(" খবর ও নিবন্ধ")
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 11.5.sp
                            ),
                            color = InkSecondary
                        )
                    }
                }
            }

            if (filteredArticles.isEmpty()) {
                item(key = "news_empty_state") {
                    EmptyAcademicStateCard(
                        icon = Icons.Rounded.Newspaper,
                        titleEn = "No Updates Found",
                        titleBn = "কোনো খবর বা নিবন্ধ পাওয়া যায়নি",
                        actionLabel = if (query.isNotBlank() || selectedCategory != ALL_NEWS_CATEGORY) {
                            "সব খবর দেখুন"
                        } else {
                            "ওয়েবসাইট পোর্টাল দেখুন"
                        },
                        onActionClick = {
                            if (query.isNotBlank() || selectedCategory != ALL_NEWS_CATEGORY) {
                                query = ""
                                selectedCategory = ALL_NEWS_CATEGORY
                            } else {
                                onOpenInAppLink(AppEndpoints.WEBSITE_NEWS_URL, "Academic Updates")
                            }
                        }
                    )
                }
            } else {
                itemsIndexed(
                    items = filteredArticles,
                    key = { index, item -> "news_row_${index}_${item.id}" }
                ) { _, article ->
                    NewsArticleCard(
                        article = article,
                        onClick = { onNewsClick(article) },
                        onShare = {
                            ExternalLinks.shareContent(
                                context = context,
                                title = stripMarkdownMarks(article.title),
                                body = stripMarkdownMarks(article.excerpt),
                                url = AppEndpoints.newsDetailUrl(article.slug)
                            )
                        }
                    )
                }
            }

            item(key = "news_bottom_spacer") { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun CompactNewsStatTile(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    value: String,
    label: String,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 1.dp,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bilingualText(value),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp
                    ),
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontSize = 10.sp
                    ),
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun NewsArticleCard(
    article: NewsArticle,
    onClick: () -> Unit,
    onShare: () -> Unit
) {
    val cleanTitle = remember(article.title) { stripMarkdownMarks(article.title) }
    val cleanExcerpt = remember(article.excerpt, article.content) {
        stripMarkdownMarks(article.excerpt.ifBlank { article.content })
    }
    val dateLabel = remember(article.createdAt) {
        AcademicScheduleLogic.formatBengaliDate(article.createdAt)
    }
    val readTimeLabel = remember(article.readTime) {
        AcademicScheduleLogic.toBengaliDigits(article.readTime.trim())
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(15.dp),
        color = CardSurface,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("news_card_${article.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (article.category.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = NewsVioletTint,
                        border = BorderStroke(0.8.dp, NewsViolet.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = bilingualText(article.category),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.5.sp
                            ),
                            color = NewsVioletInk,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                        )
                    }
                }
                if (dateLabel.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = NewsViolet,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 10.5.sp
                            ),
                            color = InkSecondary,
                            maxLines = 1
                        )
                    }
                }
                if (readTimeLabel.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = PracticalIndigo,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = readTimeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 10.5.sp
                            ),
                            color = InkSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = bilingualText(cleanTitle),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    lineHeight = 21.sp
                ),
                color = InkPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (article.thumbnailUrl.isNotBlank()) {
                val resolvedThumb = ExternalLinks.resolveMediaUrl(article.thumbnailUrl) ?: article.thumbnailUrl
                Spacer(modifier = Modifier.height(8.dp))
                AsyncImage(
                    model = resolvedThumb,
                    contentDescription = cleanTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(11.dp))
                )
            }

            if (cleanExcerpt.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = bilingualText(cleanExcerpt),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    ),
                    color = InkSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(9.dp))
            HorizontalDivider(color = SlateBorder.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    NewsAuthorAvatar(
                        authorAvatar = article.authorAvatar,
                        authorName = article.authorName,
                        sizeDp = 24
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = article.authorName.ifBlank { "AHC Physics Desk" },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp
                        ),
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onShare,
                    modifier = Modifier.testTag("news_card_share_${article.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "শেয়ার করুন",
                        tint = NewsViolet,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onClick)
                        .testTag("news_card_read_${article.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NewsViolet
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "পড়ুন",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                ),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NewsAuthorAvatar(
    authorAvatar: String,
    authorName: String,
    sizeDp: Int = 20
) {
    val resolvedAvatar = remember(authorAvatar) {
        ExternalLinks.resolveMediaUrl(authorAvatar)
    }
    if (!resolvedAvatar.isNullOrBlank()) {
        AsyncImage(
            model = resolvedAvatar,
            contentDescription = authorName.ifBlank { "AHC Physics Desk" },
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
        )
    } else {
        Image(
            painter = painterResource(R.drawable.img_ahc_logo),
            contentDescription = authorName.ifBlank { "AHC Physics Desk" },
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
        )
    }
}

@Composable
fun NewsDetailScreen(
    article: NewsArticle?,
    onBack: () -> Unit,
    onOpenInAppLink: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var zoomImageUrl by remember { mutableStateOf<String?>(null) }
    var readerFontSizeSp by rememberSaveable { mutableFloatStateOf(14f) }

    zoomImageUrl?.let { url ->
        FullScreenImageViewerDialog(
            imageUrl = url,
            title = article?.title?.let { stripMarkdownMarks(it) }.orEmpty(),
            onDismiss = { zoomImageUrl = null },
            onDownload = {
                ExternalLinks.downloadFileUserInitiated(
                    context = context,
                    rawUrl = url,
                    title = article?.title?.let { stripMarkdownMarks(it) } ?: "news_image",
                    mimeType = "image/jpeg"
                )
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CardSurface)
    ) {
        // Refined compact reader toolbar with Zoom Out / size pill / Zoom In / Share
        Surface(
            color = CardSurface,
            shadowElevation = 2.dp,
            border = BorderStroke(0.8.dp, SlateBorder.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onBack)
                        .padding(horizontal = 8.dp)
                        .testTag("news_detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = InkPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "সব খবর",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = InkPrimary
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Sleek Compact Zoom Control Pill (keeps 48.dp touch targets via minimumInteractiveComponentSize)
                Box(contentAlignment = Alignment.Center) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = NewsVioletTint.copy(alpha = 0.55f),
                        border = BorderStroke(0.8.dp, NewsViolet.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .matchParentSize()
                            .padding(vertical = 10.dp)
                    ) {}
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable { readerFontSizeSp = (readerFontSizeSp - 1f).coerceAtLeast(11f) }
                                .testTag("news_font_decrease")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ZoomOut,
                                contentDescription = "ফন্ট ছোট করুন",
                                tint = NewsVioletInk,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = AcademicScheduleLogic.toBengaliDigits(readerFontSizeSp.roundToInt().toString()),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            ),
                            color = NewsVioletInk,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable { readerFontSizeSp = (readerFontSizeSp + 1f).coerceAtMost(24f) }
                                .testTag("news_font_increase")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ZoomIn,
                                contentDescription = "ফন্ট বড় করুন",
                                tint = NewsVioletInk,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }

                if (article != null) {
                    Spacer(modifier = Modifier.width(2.dp))
                    IconButton(
                        onClick = {
                            ExternalLinks.shareContent(
                                context = context,
                                title = stripMarkdownMarks(article.title),
                                body = stripMarkdownMarks(article.excerpt),
                                url = AppEndpoints.newsDetailUrl(article.slug)
                            )
                        },
                        modifier = Modifier.testTag("news_detail_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "শেয়ার করুন",
                            tint = NewsViolet,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 800.dp)
                    .fillMaxWidth()
            ) {
                if (article == null) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        EmptyAcademicStateCard(
                            icon = Icons.Rounded.Newspaper,
                            titleEn = "Article Not Found",
                            titleBn = "আর্টিকেলটি পাওয়া যায়নি",
                            actionLabel = "সব খবর দেখুন",
                            onActionClick = onBack
                        )
                    }
                } else {
                    val cleanTitle = remember(article.title) { stripMarkdownMarks(article.title) }
                    val dateLabel = remember(article.createdAt) {
                        AcademicScheduleLogic.formatBengaliDate(article.createdAt)
                    }
                    val readTimeLabel = remember(article.readTime) {
                        AcademicScheduleLogic.toBengaliDigits(article.readTime.trim())
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        if (article.category.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = NewsVioletTint,
                                border = BorderStroke(0.8.dp, NewsViolet.copy(alpha = 0.25f))
                            ) {
                                Text(
                                    text = bilingualText(article.category),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.sp
                                    ),
                                    color = NewsVioletInk,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        Text(
                            text = bilingualText(cleanTitle),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 19.sp,
                                lineHeight = 27.sp
                            ),
                            color = InkPrimary
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            NewsAuthorAvatar(
                                authorAvatar = article.authorAvatar,
                                authorName = article.authorName,
                                sizeDp = 28
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = article.authorName.ifBlank { "AHC Physics Desk" },
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.5.sp
                                    ),
                                    color = InkPrimary
                                )
                                val metaParts = listOfNotNull(
                                    dateLabel.takeIf { it.isNotBlank() },
                                    readTimeLabel.takeIf { it.isNotBlank() }
                                )
                                if (metaParts.isNotEmpty()) {
                                    Text(
                                        text = metaParts.joinToString("  •  "),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontSize = 11.sp
                                        ),
                                        color = InkMuted
                                    )
                                }
                            }
                        }

                        if (article.thumbnailUrl.isNotBlank()) {
                            val resolvedHero = ExternalLinks.resolveMediaUrl(article.thumbnailUrl)
                                ?: article.thumbnailUrl
                            Spacer(modifier = Modifier.height(12.dp))
                            AsyncImage(
                                model = resolvedHero,
                                contentDescription = cleanTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 10f)
                                    .clip(RoundedCornerShape(13.dp))
                                    .clickable { zoomImageUrl = resolvedHero }
                            )
                            val captionText = cleanImageCaption(cleanTitle)
                            if (captionText.isNotBlank()) {
                                Text(
                                    text = captionText,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontStyle = FontStyle.Italic,
                                        fontSize = 11.sp
                                    ),
                                    color = InkMuted,
                                    modifier = Modifier
                                        .align(Alignment.CenterHorizontally)
                                        .padding(top = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = SlateBorder.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(14.dp))

                        val body = article.content.ifBlank { article.excerpt }
                        if (body.isNotBlank()) {
                            RichMarkdownNewsBody(
                                content = body,
                                baseFontSizeSp = readerFontSizeSp,
                                onOpenImage = { url, _ -> zoomImageUrl = url },
                                modifier = Modifier.testTag("news_detail_formatted_body")
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        HorizontalDivider(color = SlateBorder.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(12.dp))

                        val detailUrl = AppEndpoints.newsDetailUrl(article.slug)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    ExternalLinks.shareContent(
                                        context = context,
                                        title = cleanTitle,
                                        body = stripMarkdownMarks(article.excerpt),
                                        url = detailUrl
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SlateBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("news_detail_bottom_share")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = null,
                                    tint = NewsViolet,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "শেয়ার করুন",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp
                                    ),
                                    color = InkPrimary
                                )
                            }
                            Button(
                                onClick = { onOpenInAppLink(detailUrl, cleanTitle) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NewsViolet),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("news_open_website_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ওয়েবসাইটে দেখুন",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp
                                    )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.data.remote.AppEndpoints
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.Notice
import com.example.domain.model.NoticeCategory
import com.example.ui.components.EmptyAcademicStateCard
import com.example.ui.components.FullScreenImageViewerDialog
import com.example.ui.components.MidnightHeaderBanner
import com.example.ui.components.MoreModuleTopBar
import com.example.ui.components.SyncStatusChip
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicNavyTint
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealInk
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceTinted
import com.example.ui.theme.SkyHighlight
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCanvas
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.UrgentCrimson
import com.example.ui.theme.UrgentCrimsonTint
import com.example.ui.theme.bilingualText
import com.example.ui.viewmodel.AppUiState
import com.example.util.ExternalLinks

@Composable
fun NoticesScreen(
    uiState: AppUiState,
    onNoticeClick: (Notice) -> Unit,
    onSyncNow: () -> Unit,
    onOpenInAppLink: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedCategory by rememberSaveable { mutableStateOf("all") }
    var query by rememberSaveable { mutableStateOf("") }
    var previewImage by remember { mutableStateOf<Pair<String, String>?>(null) }

    previewImage?.let { (url, title) ->
        FullScreenImageViewerDialog(
            imageUrl = url,
            title = title,
            onDismiss = { previewImage = null },
            onDownload = {
                ExternalLinks.downloadFileUserInitiated(
                    context = context,
                    rawUrl = url,
                    title = title,
                    mimeType = "image/jpeg"
                )
            }
        )
    }

    val importantCount = uiState.notices.count { it.category == NoticeCategory.IMPORTANT }
    val filtered = uiState.notices.filter { notice ->
        val matchesCategory = when (selectedCategory) {
            "important" -> notice.category == NoticeCategory.IMPORTANT
            "regular" -> notice.category == NoticeCategory.REGULAR
            else -> true
        }
        val matchesQuery = query.isBlank() ||
            notice.title.contains(query, ignoreCase = true) ||
            notice.summary.contains(query, ignoreCase = true) ||
            notice.body.contains(query, ignoreCase = true)
        matchesCategory && matchesQuery
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SlateCanvas),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            item {
                MidnightHeaderBanner(
                    titleEn = "Notice Board",
                    titleBn = "নোটিশ বোর্ড ও বিভাগীয় বিজ্ঞপ্তি",
                    trailing = {
                        SyncStatusChip(
                            metadata = uiState.syncMetadata,
                            isSyncing = uiState.isSyncing,
                            onClick = onSyncNow,
                            onDarkBanner = true
                        )
                    },
                    footerContent = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "মোট ${AcademicScheduleLogic.toBengaliDigits(uiState.notices.size.toString())} টি নোটিশ",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 11.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "${AcademicScheduleLogic.toBengaliDigits(importantCount.toString())} টি জরুরি",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 10.5.sp
                                ),
                                color = SkyHighlight
                            )
                        }
                    }
                )
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("notice_search_input"),
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.Search,
                            contentDescription = null,
                            tint = AcademicNavy,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    placeholder = {
                        Text(
                            text = bilingualText("নোটিশ খুঁজুন • Search notices"),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp
                            )
                        )
                    },
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontSize = 12.5.sp
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardSurface,
                        unfocusedContainerColor = CardSurface,
                        focusedBorderColor = AcademicNavy,
                        unfocusedBorderColor = SlateBorder
                    )
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "all" to "সব • All",
                        "important" to "জরুরি • Important",
                        "regular" to "সাধারণ • Regular"
                    ).forEach { (key, label) ->
                        val selected = selectedCategory == key
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategory = key },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (key == "important") UrgentCrimson else AcademicNavy,
                                selectedLabelColor = Color.White,
                                containerColor = CardSurface
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = SlateBorder
                            ),
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = AnekBanglaFont)
                                )
                            },
                            modifier = Modifier.testTag("notice_filter_$key")
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyAcademicStateCard(
                        icon = Icons.Rounded.Campaign,
                        titleEn = if (query.isNotBlank()) "No Matching Notices" else "No Published Notices",
                        titleBn = "কোনো নোটিশ পাওয়া যায়নি",
                        actionLabel = "নোটিশ পোর্টাল দেখুন",
                        onActionClick = { onOpenInAppLink(AppEndpoints.WEBSITE_NOTICES_URL, "AHC Notices") }
                    )
                }
            } else {
                itemsIndexed(
                    items = filtered,
                    key = { index, item -> "notice_row_${index}_${item.id}" }
                ) { index, notice ->
                    WebsiteStyleNoticeCard(
                        notice = notice,
                        indexNumber = index + 1,
                        onOpenDetail = { onNoticeClick(notice) },
                        onViewAttachment = {
                            val isPdf = ExternalLinks.isPdfUrl(notice.attachmentUrl)
                            val isImage = !isPdf && ExternalLinks.isLikelyImageUrl(notice.attachmentUrl)
                            when {
                                isImage -> previewImage = notice.attachmentUrl to notice.title
                                notice.attachmentUrl.isNotBlank() ->
                                    onOpenInAppLink(notice.attachmentUrl, notice.title)
                                else -> onNoticeClick(notice)
                            }
                        },
                        onDownloadAttachment = {
                            val isPdf = ExternalLinks.isPdfUrl(notice.attachmentUrl)
                            val isImage = !isPdf && ExternalLinks.isLikelyImageUrl(notice.attachmentUrl)
                            ExternalLinks.downloadFileUserInitiated(
                                context = context,
                                rawUrl = notice.attachmentUrl,
                                title = notice.title,
                                mimeType = when {
                                    isPdf -> "application/pdf"
                                    isImage -> "image/jpeg"
                                    else -> "*/*"
                                }
                            )
                        },
                        onShare = {
                            ExternalLinks.shareContent(
                                context = context,
                                title = notice.title,
                                body = notice.body.ifBlank { notice.summary },
                                url = notice.attachmentUrl.ifBlank { notice.websiteUrl }
                            )
                        },
                        onOpenWebInApp = {
                            val target = notice.websiteUrl.ifBlank { AppEndpoints.WEBSITE_NOTICES_URL }
                            onOpenInAppLink(target, notice.title)
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(6.dp)) }
        }
    }
}

@Composable
private fun WebsiteStyleNoticeCard(
    notice: Notice,
    indexNumber: Int,
    onOpenDetail: () -> Unit,
    onViewAttachment: () -> Unit,
    onDownloadAttachment: () -> Unit,
    onShare: () -> Unit,
    onOpenWebInApp: () -> Unit
) {
    val isImportant = notice.category == NoticeCategory.IMPORTANT
    val hasAttachment = notice.attachmentUrl.isNotBlank()
    val isPdf = ExternalLinks.isPdfUrl(notice.attachmentUrl)
    val isImage = !isPdf && ExternalLinks.isLikelyImageUrl(notice.attachmentUrl)

    Surface(
        onClick = onOpenDetail,
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        shadowElevation = 1.dp,
        border = BorderStroke(
            width = if (isImportant) 1.3.dp else 1.dp,
            color = if (isImportant) UrgentCrimson.copy(alpha = 0.38f) else SlateBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("notice_card_${notice.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = if (isImportant) UrgentCrimsonTint else AcademicTealTint,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isImportant) UrgentCrimson.copy(alpha = 0.3f) else AcademicTeal.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = AcademicScheduleLogic.toBengaliDigits(indexNumber.toString()),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = if (isImportant) UrgentCrimson else AcademicTealDeep
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bilingualText(notice.title),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            lineHeight = 18.5.sp
                        ),
                        color = AcademicNavy
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (hasAttachment) {
                            val badgeBg = when {
                                isPdf -> UrgentCrimsonTint
                                isImage -> AcademicTealTint
                                else -> AcademicNavyTint
                            }
                            val badgeFg = when {
                                isPdf -> UrgentCrimson
                                isImage -> AcademicTealDeep
                                else -> AcademicNavy
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = badgeBg,
                                border = BorderStroke(1.dp, badgeFg.copy(alpha = 0.28f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = when {
                                            isPdf -> Icons.Rounded.PictureAsPdf
                                            isImage -> Icons.Rounded.Image
                                            else -> Icons.Rounded.AttachFile
                                        },
                                        contentDescription = null,
                                        tint = badgeFg,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = when {
                                            isPdf -> "পিডিএফ"
                                            isImage -> "ছবি"
                                            else -> "ফাইল"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 9.5.sp
                                        ),
                                        color = badgeFg
                                    )
                                }
                            }
                        }
                        if (isImportant) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = UrgentCrimsonTint,
                                border = BorderStroke(1.dp, UrgentCrimson.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PriorityHigh,
                                        contentDescription = null,
                                        tint = UrgentCrimson,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Text(
                                        text = "জরুরি",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 9.5.sp
                                        ),
                                        color = UrgentCrimson
                                    )
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = null,
                                tint = AcademicTealDeep,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = AcademicScheduleLogic.formatBengaliDate(notice.publishedAt),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 10.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            val bodyPreview = notice.body.ifBlank { notice.summary }
            if (bodyPreview.isNotBlank()) {
                Spacer(modifier = Modifier.height(7.dp))
                Text(
                    text = bilingualText(bodyPreview),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Normal,
                        fontSize = 11.8.sp,
                        lineHeight = 16.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = SlateBorder.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(6.dp))

            // Single Compact Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = if (hasAttachment) onViewAttachment else onOpenDetail,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AcademicTealDeep),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("notice_card_view_${notice.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = when {
                            hasAttachment && isImage -> "দেখুন"
                            hasAttachment && isPdf -> "পিডিএফ"
                            hasAttachment -> "দেখুন"
                            else -> "বিস্তারিত"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (hasAttachment) {
                    Button(
                        onClick = onDownloadAttachment,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessEmerald),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("notice_card_download_${notice.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "ডাউনলোড",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onShare,
                    modifier = Modifier.testTag("notice_card_share_${notice.id}")
                ) {
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = CardSurfaceTinted,
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share notice",
                            tint = AcademicNavy,
                            modifier = Modifier.padding(7.dp).size(15.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onOpenWebInApp,
                    modifier = Modifier.testTag("notice_card_web_${notice.id}")
                ) {
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = AcademicNavyTint,
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Open notice page",
                            tint = AcademicNavy,
                            modifier = Modifier.padding(7.dp).size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NoticeDetailScreen(
    notice: Notice?,
    onBack: () -> Unit,
    onOpenAttachment: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var zoomImageUrl by remember { mutableStateOf<String?>(null) }

    zoomImageUrl?.let { url ->
        FullScreenImageViewerDialog(
            imageUrl = url,
            title = notice?.title.orEmpty(),
            onDismiss = { zoomImageUrl = null },
            onDownload = {
                ExternalLinks.downloadFileUserInitiated(
                    context = context,
                    rawUrl = url,
                    title = notice?.title ?: "notice_image",
                    mimeType = "image/jpeg"
                )
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateCanvas)
    ) {
        MoreModuleTopBar(
            titleEn = "Notice Details",
            titleBn = "নোটিশের বিস্তারিত",
            onBack = onBack,
            actions = {
                if (notice != null) {
                    IconButton(
                        onClick = {
                            ExternalLinks.shareContent(
                                context = context,
                                title = notice.title,
                                body = notice.body.ifBlank { notice.summary },
                                url = notice.attachmentUrl.ifBlank { notice.websiteUrl }
                            )
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share notice",
                            tint = SkyHighlight
                        )
                    }
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 800.dp).fillMaxWidth()) {
                if (notice == null) {
                    EmptyAcademicStateCard(
                        icon = Icons.Rounded.Campaign,
                        titleEn = "Notice Not Found",
                        titleBn = "নোটিশটি পাওয়া যায়নি",
                        actionLabel = "নোটিশ পোর্টাল",
                        onActionClick = { onOpenAttachment(AppEndpoints.WEBSITE_NOTICES_URL, "AHC Notices") }
                    )
                } else {
                    val isImportant = notice.category == NoticeCategory.IMPORTANT
                    val hasAttachment = notice.attachmentUrl.isNotBlank()
                    val isPdf = ExternalLinks.isPdfUrl(notice.attachmentUrl)
                    val isImage = !isPdf && ExternalLinks.isLikelyImageUrl(notice.attachmentUrl)

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CardSurface,
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isImportant) UrgentCrimsonTint else AcademicTealTint
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (isImportant) {
                                            Icon(
                                                imageVector = Icons.Rounded.PriorityHigh,
                                                contentDescription = null,
                                                tint = UrgentCrimson,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                        Text(
                                            text = "${notice.category.labelEn} • ${notice.category.labelBn}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = AnekBanglaFont,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 10.sp
                                            ),
                                            color = if (isImportant) UrgentCrimson else AcademicTealInk
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarToday,
                                        contentDescription = null,
                                        tint = AcademicTealDeep,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = AcademicScheduleLogic.formatBengaliDate(notice.publishedAt),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 10.5.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = bilingualText(notice.title),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    lineHeight = 21.sp
                                ),
                                color = AcademicNavy
                            )
                            val bodyContent = notice.body.ifBlank { notice.summary }
                            if (bodyContent.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = bilingualText(bodyContent),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 12.5.sp,
                                        lineHeight = 18.5.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (hasAttachment && isImage) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = CardSurfaceTinted,
                                    border = BorderStroke(1.dp, SlateBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { zoomImageUrl = notice.attachmentUrl }
                                ) {
                                    Column {
                                        SubcomposeAsyncImage(
                                            model = ExternalLinks.resolveMediaUrl(notice.attachmentUrl)
                                                ?: notice.attachmentUrl,
                                            contentDescription = notice.title,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 180.dp, max = 380.dp)
                                                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(AcademicNavyTint)
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Image,
                                                    contentDescription = null,
                                                    tint = AcademicNavy,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "ছবি বড় করে দেখতে ট্যাপ করুন",
                                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                                                    color = AcademicNavy
                                                )
                                            }
                                            Text(
                                                text = "Zoom",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AcademicTealDeep
                                            )
                                        }
                                    }
                                }
                            }

                            if (hasAttachment) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            if (isImage) {
                                                zoomImageUrl = notice.attachmentUrl
                                            } else {
                                                onOpenAttachment(notice.attachmentUrl, notice.title)
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = AcademicTealDeep),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("notice_open_attachment_button")
                                    ) {
                                        Icon(
                                            imageVector = when {
                                                isPdf -> Icons.Rounded.PictureAsPdf
                                                isImage -> Icons.Rounded.Visibility
                                                else -> Icons.Rounded.AttachFile
                                            },
                                            contentDescription = null,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = when {
                                                isPdf -> "পিডিএফ দেখুন"
                                                isImage -> "ছবি দেখুন"
                                                else -> "অ্যাপেই দেখুন"
                                            },
                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = AnekBanglaFont)
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            ExternalLinks.downloadFileUserInitiated(
                                                context = context,
                                                rawUrl = notice.attachmentUrl,
                                                title = notice.title,
                                                mimeType = when {
                                                    isPdf -> "application/pdf"
                                                    isImage -> "image/jpeg"
                                                    else -> "*/*"
                                                }
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessEmerald),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("notice_download_attachment_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Download,
                                            contentDescription = null,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "ডাউনলোড",
                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = AnekBanglaFont)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val targetWebUrl = notice.websiteUrl.ifBlank { AppEndpoints.WEBSITE_NOTICES_URL }
                                OutlinedButton(
                                    onClick = { onOpenAttachment(targetWebUrl, notice.title) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("notice_open_website_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Visibility,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ওয়েব পেজ",
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = AnekBanglaFont)
                                    )
                                }
                                OutlinedButton(
                                    onClick = { ExternalLinks.openHttpsUrl(context, targetWebUrl) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ব্রাউজার",
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = AnekBanglaFont)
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

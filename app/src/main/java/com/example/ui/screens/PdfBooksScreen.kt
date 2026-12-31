package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.StaticAcademicCatalog
import com.example.data.remote.AppEndpoints
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.PdfBookItem
import com.example.ui.components.EmptyAcademicStateCard
import com.example.ui.components.MoreModuleTopBar
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealInk
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceTinted
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PracticalIndigo
import com.example.ui.theme.PracticalIndigoTint
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCanvas
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessEmeraldTint
import com.example.ui.theme.bilingualText
import com.example.util.ExternalLinks
import kotlinx.coroutines.launch

private data class SemesterBookGroup(
    val index: Int,
    val semesterLabel: String,
    val books: List<PdfBookItem>
)

@Composable
fun PdfBooksScreen(
    onOpenAttachment: (String, String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var selectedSemester by rememberSaveable { mutableStateOf("all") }
    var query by rememberSaveable { mutableStateOf("") }

    val allBooks = StaticAcademicCatalog.semesterPdfBooks
    val semesterLabels = remember(allBooks) {
        allBooks.map { it.semesterLabel }.filter { it.isNotBlank() }.distinct()
    }

    val groupedSections = remember(selectedSemester, query, allBooks) {
        val filtered = allBooks.filter { book ->
            val matchesSemester = selectedSemester == "all" || book.semesterLabel == selectedSemester
            val q = query.trim()
            val matchesQuery = q.isEmpty() ||
                book.title.contains(q, ignoreCase = true) ||
                book.semesterLabel.contains(q, ignoreCase = true)
            matchesSemester && matchesQuery
        }
        val grouped = filtered.groupBy { it.semesterLabel.ifBlank { "অন্যান্য বই" } }
        grouped.entries.mapIndexed { idx, entry ->
            SemesterBookGroup(
                index = idx + 1,
                semesterLabel = entry.key,
                books = entry.value
            )
        }
    }

    val showScrollToTop by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateCanvas)
    ) {
        // No top bar action buttons per user instruction
        MoreModuleTopBar(
            titleEn = "PDF Books",
            titleBn = "পিডিএফ বই (${AcademicScheduleLogic.toBengaliDigits(allBooks.size.toString())}টি)",
            onBack = onBack,
            actions = {}
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Compact 3-column summary row
                item(key = "pdf_books_stats_row") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactPdfStatTile(
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            iconTint = AcademicTealDeep,
                            iconBg = AcademicTealTint,
                            value = "${AcademicScheduleLogic.toBengaliDigits(allBooks.size.toString())}টি",
                            label = "মোট বই",
                            borderColor = AcademicTeal.copy(alpha = 0.28f),
                            modifier = Modifier.weight(1f)
                        )
                        CompactPdfStatTile(
                            icon = Icons.Rounded.Layers,
                            iconTint = PracticalIndigo,
                            iconBg = PracticalIndigoTint,
                            value = "${AcademicScheduleLogic.toBengaliDigits(semesterLabels.size.toString())}টি",
                            label = "সেমিস্টার",
                            borderColor = SlateBorder,
                            modifier = Modifier.weight(1f)
                        )
                        CompactPdfStatTile(
                            icon = Icons.Rounded.Download,
                            iconTint = SuccessEmerald,
                            iconBg = SuccessEmeraldTint,
                            value = "পিডিএফ",
                            label = "সহজ রিডার",
                            borderColor = SlateBorder,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Compact search & semester filter chips
                item(key = "pdf_books_search_card") {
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
                                        tint = AcademicTealDeep,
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
                                                text = "বই বা সেমিস্টার খুঁজুন...",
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
                                            cursorBrush = SolidColor(AcademicTealDeep),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("pdf_books_search_input")
                                        )
                                    }
                                    if (query.isNotEmpty()) {
                                        IconButton(
                                            onClick = { query = "" },
                                            modifier = Modifier.testTag("pdf_books_clear_search")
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
                                                title = "AHC Physics পিডিএফ বই লাইব্রেরি",
                                                body = "সেমিস্টারভিত্তিক ${allBooks.size}টি পদার্থবিজ্ঞান পিডিএফ বই",
                                                url = AppEndpoints.WEBSITE_PDF_BOOKS_URL
                                            )
                                        },
                                        modifier = Modifier.testTag("pdf_books_share_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Share,
                                            contentDescription = "Share PDF Books",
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
                                val allSelected = selectedSemester == "all"
                                CompactSemesterChip(
                                    label = "সকল (${AcademicScheduleLogic.toBengaliDigits(allBooks.size.toString())})",
                                    selected = allSelected,
                                    onClick = { selectedSemester = "all" },
                                    modifier = Modifier.testTag("pdf_books_filter_all")
                                )
                                semesterLabels.forEach { semester ->
                                    val selected = selectedSemester == semester
                                    CompactSemesterChip(
                                        label = normalizeSemesterLabel(semester),
                                        selected = selected,
                                        onClick = { selectedSemester = semester }
                                    )
                                }
                            }
                        }
                    }
                }

                if (groupedSections.isEmpty()) {
                    item(key = "pdf_books_empty") {
                        EmptyAcademicStateCard(
                            icon = Icons.Rounded.PictureAsPdf,
                            titleEn = "No Matching PDF Books",
                            titleBn = "কোনো পিডিএফ বই পাওয়া যায়নি",
                            actionLabel = "সকল বই দেখুন",
                            onActionClick = {
                                query = ""
                                selectedSemester = "all"
                            }
                        )
                    }
                } else {
                    itemsIndexed(
                        items = groupedSections,
                        key = { index, group -> "semester_group_${index}_${group.semesterLabel}" }
                    ) { _, group ->
                        SemesterBookSectionCard(
                            group = group,
                            onPreviewBook = { book -> onOpenAttachment(book.pdfUrl, book.title) },
                            onDownloadBook = { book ->
                                ExternalLinks.downloadFileUserInitiated(
                                    context = context,
                                    rawUrl = book.pdfUrl,
                                    title = book.title,
                                    mimeType = "application/pdf"
                                )
                            }
                        )
                    }
                }

                item(key = "pdf_books_bottom_spacer") {
                    Spacer(modifier = Modifier.height(60.dp))
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 14.dp)
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = showScrollToTop,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        onClick = { scope.launch { listState.animateScrollToItem(0) } },
                        shape = RoundedCornerShape(50),
                        color = AcademicTealDeep,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("pdf_books_scroll_top")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = "উপরে যান",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "উপরে",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Medium,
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
}

@Composable
private fun CompactSemesterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = if (selected) AcademicTealDeep else CardSurfaceTinted,
            border = if (selected) null else BorderStroke(1.dp, SlateBorder)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = 11.5.sp
                ),
                color = if (selected) Color.White else InkPrimary,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun CompactPdfStatTile(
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
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, borderColor),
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
private fun SemesterBookSectionCard(
    group: SemesterBookGroup,
    onPreviewBook: (PdfBookItem) -> Unit,
    onDownloadBook: (PdfBookItem) -> Unit
) {
    val bnCount = "${AcademicScheduleLogic.toBengaliDigits(group.books.size.toString())}টি বই"
    val bnIndex = AcademicScheduleLogic.toBengaliDigits(group.index.toString())

    Surface(
        shape = RoundedCornerShape(15.dp),
        color = CardSurface,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("semester_section_${group.index}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSurfaceTinted.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AcademicTealTint,
                    border = BorderStroke(0.8.dp, AcademicTeal.copy(alpha = 0.28f)),
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = bnIndex,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = AcademicTealInk
                        )
                    }
                }
                Spacer(modifier = Modifier.width(9.dp))
                Text(
                    text = bilingualText(normalizeSemesterLabel(group.semesterLabel)),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = InkPrimary,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AcademicTealTint.copy(alpha = 0.75f),
                    border = BorderStroke(0.8.dp, AcademicTeal.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = bnCount,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.5.sp
                        ),
                        color = AcademicTealInk,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            HorizontalDivider(color = SlateBorder.copy(alpha = 0.7f))

            group.books.forEachIndexed { idx, book ->
                PdfBookItemRow(
                    book = book,
                    onPreview = { onPreviewBook(book) },
                    onDownload = { onDownloadBook(book) }
                )
                if (idx < group.books.lastIndex) {
                    HorizontalDivider(
                        color = SlateBorder.copy(alpha = 0.55f),
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PdfBookItemRow(
    book: PdfBookItem,
    onPreview: () -> Unit,
    onDownload: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("pdf_book_card_${book.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = AcademicTealTint.copy(alpha = 0.75f),
                border = BorderStroke(0.8.dp, AcademicTeal.copy(alpha = 0.22f)),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = AcademicTealDeep,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bilingualText(book.title),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp
                    ),
                    color = InkPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircleOutline,
                        contentDescription = null,
                        tint = SuccessEmerald,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "পিডিএফ ফাইল • ইন-অ্যাপ রিডার",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 10.5.sp
                        ),
                        color = InkSecondary
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onPreview)
                    .testTag("pdf_book_preview_${book.id}"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AcademicTealDeep,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "পিডিএফ দেখুন",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onDownload)
                    .testTag("pdf_book_download_${book.id}"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SuccessEmerald,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "ডাউনলোড",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private fun normalizeSemesterLabel(raw: String): String =
    raw.replace("সেমিস্টর", "সেমিস্টার")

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MenuBook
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
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.StaticAcademicCatalog
import com.example.data.remote.AppEndpoints
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.SyllabusPdfItem
import com.example.ui.components.BilingualSectionHeader
import com.example.ui.components.EmptyAcademicStateCard
import com.example.ui.components.FullScreenImageViewerDialog
import com.example.ui.components.MoreModuleTopBar
import com.example.ui.theme.AcademicNavy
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
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PracticalIndigo
import com.example.ui.theme.PracticalIndigoTint
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCanvas
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessEmeraldTint
import com.example.ui.theme.bilingualText
import com.example.ui.viewmodel.AppUiState
import com.example.util.ExternalLinks

private data class SyllabusYearFilterOption(
    val code: String,
    val label: String,
    val count: Int
)

@Composable
fun SyllabusScreen(
    uiState: AppUiState,
    onOpenAttachment: (String, String) -> Unit,
    onBack: () -> Unit,
    onNavigateSubjectIndex: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedYear by rememberSaveable { mutableStateOf("all") }
    var query by rememberSaveable { mutableStateOf("") }
    var previewImage by remember { mutableStateOf<Pair<String, String>?>(null) }

    val allStaticPdfs = StaticAcademicCatalog.officialSyllabusPdfs
    val questionCount = remember(allStaticPdfs) {
        allStaticPdfs.count {
            it.id.contains("question", ignoreCase = true) ||
                it.categoryLabel.contains("কোশ্চেন") ||
                it.categoryLabel.contains("প্রশ্ন")
        }
    }
    val syllabusDocCount = (allStaticPdfs.size - questionCount).coerceAtLeast(0)

    val yearFilterOptions = remember(allStaticPdfs) {
        listOf(
            SyllabusYearFilterOption("all", "সকল বর্ষ", allStaticPdfs.size),
            SyllabusYearFilterOption("1st", "১ম বর্ষ", allStaticPdfs.count { it.academicYear == "1st" }),
            SyllabusYearFilterOption("2nd", "২য় বর্ষ", allStaticPdfs.count { it.academicYear == "2nd" }),
            SyllabusYearFilterOption("3rd", "৩য় বর্ষ", allStaticPdfs.count { it.academicYear == "3rd" }),
            SyllabusYearFilterOption("4th", "৪র্থ বর্ষ", allStaticPdfs.count { it.academicYear == "4th" })
        ).filter { it.code == "all" || it.count > 0 }
    }

    val staticPdfs = remember(selectedYear, query, allStaticPdfs) {
        val q = query.trim()
        allStaticPdfs.filter { pdf ->
            val yearMatch = selectedYear == "all" || pdf.academicYear.equals(selectedYear, ignoreCase = true)
            val queryMatch = q.isEmpty() ||
                pdf.title.contains(q, ignoreCase = true) ||
                pdf.categoryLabel.contains(q, ignoreCase = true) ||
                pdf.description.contains(q, ignoreCase = true) ||
                yearPillLabel(pdf.academicYear).contains(q, ignoreCase = true)
            yearMatch && queryMatch
        }
    }
    val syncedSheets = remember(uiState.syllabusSubjects, selectedYear, query) {
        val q = query.trim()
        uiState.syllabusSubjects.filter { subj ->
            val yearMatch = selectedYear == "all" || subj.academicYear.equals(selectedYear, ignoreCase = true)
            val hasMedia = subj.syllabusImageUrl.isNotBlank() || subj.indexLink.isNotBlank()
            val queryMatch = q.isEmpty() ||
                subj.subjectName.contains(q, ignoreCase = true) ||
                subj.subjectCode.contains(q, ignoreCase = true)
            yearMatch && hasMedia && queryMatch
        }
    }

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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateCanvas)
    ) {
        MoreModuleTopBar(
            titleEn = "Syllabus",
            titleBn = "অফিসিয়াল সিলেবাস",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = { onOpenAttachment(AppEndpoints.syllabusUrlForYear(selectedYear), "Official Syllabus") },
                    modifier = Modifier.testTag("syllabus_website_button")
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
            item(key = "syllabus_stats_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompactSyllabusStatTile(
                        icon = Icons.Rounded.Description,
                        iconTint = AcademicTealDeep,
                        iconBg = AcademicTealTint,
                        value = "${AcademicScheduleLogic.toBengaliDigits(allStaticPdfs.size.toString())}টি",
                        label = "মোট নথি",
                        borderColor = AcademicTeal.copy(alpha = 0.28f),
                        modifier = Modifier.weight(1f)
                    )
                    CompactSyllabusStatTile(
                        icon = Icons.Rounded.Layers,
                        iconTint = PracticalIndigo,
                        iconBg = PracticalIndigoTint,
                        value = "${AcademicScheduleLogic.toBengaliDigits(syllabusDocCount.toString())} • ${AcademicScheduleLogic.toBengaliDigits(questionCount.toString())}",
                        label = "সিলেবাস • প্রশ্ন",
                        borderColor = SlateBorder,
                        modifier = Modifier.weight(1.2f)
                    )
                    CompactSyllabusStatTile(
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        iconTint = SuccessEmerald,
                        iconBg = SuccessEmeraldTint,
                        value = "৪ বর্ষ",
                        label = "অনার্স কোর্স",
                        borderColor = SlateBorder,
                        modifier = Modifier.weight(0.95f)
                    )
                }
            }

            // Compact search + subject index + year chips card
            item(key = "syllabus_filter_search_card") {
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = CardSurfaceTinted,
                                border = BorderStroke(1.dp, SlateBorder),
                                modifier = Modifier.weight(1f)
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
                                                text = "সিলেবাস বা বর্ষ খুঁজুন...",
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
                                                .testTag("syllabus_search_input")
                                        )
                                    }
                                    if (query.isNotEmpty()) {
                                        IconButton(
                                            onClick = { query = "" },
                                            modifier = Modifier.testTag("syllabus_clear_search")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Clear,
                                                contentDescription = "Clear",
                                                tint = InkMuted,
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            IconButton(
                                onClick = {
                                    ExternalLinks.shareContent(
                                        context = context,
                                        title = "AHC Physics অফিসিয়াল সিলেবাস ও নমুনা প্রশ্ন",
                                        body = "জাতীয় বিশ্ববিদ্যালয় অনুমোদিত পদার্থবিজ্ঞান অনার্স ১ম থেকে ৪র্থ বর্ষের সিলেবাস",
                                        url = AppEndpoints.WEBSITE_SYLLABUS_URL
                                    )
                                },
                                modifier = Modifier.testTag("syllabus_portal_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "Share Syllabus Portal",
                                    tint = AcademicTealDeep,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        // Compact Subject Index button
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onNavigateSubjectIndex)
                                .testTag("syllabus_subject_index_button")
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = AcademicTealTint.copy(alpha = 0.55f),
                                border = BorderStroke(0.8.dp, AcademicTeal.copy(alpha = 0.28f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                        contentDescription = null,
                                        tint = AcademicTealDeep,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "বিষয়ের সূচিপত্র দেখুন",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.5.sp
                                        ),
                                        color = AcademicTealInk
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
                            yearFilterOptions.forEach { option ->
                                val selected = selectedYear == option.code
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .clickable { selectedYear = option.code }
                                        .testTag("syllabus_year_filter_${option.code}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) AcademicTealDeep else CardSurfaceTinted,
                                        border = if (selected) null else BorderStroke(1.dp, SlateBorder)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = option.label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = AnekBanglaFont,
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                                    fontSize = 11.5.sp
                                                ),
                                                color = if (selected) Color.White else InkPrimary
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = AcademicScheduleLogic.toBengaliDigits(option.count.toString()),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = AnekBanglaFont,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 10.5.sp
                                                ),
                                                color = if (selected) Color.White.copy(alpha = 0.85f) else InkMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        val displayedCount = staticPdfs.size + syncedSheets.size
                        Text(
                            text = buildAnnotatedString {
                                append("প্রদর্শিত: ")
                                withStyle(
                                    SpanStyle(
                                        color = AcademicTealDeep,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                ) {
                                    append("${AcademicScheduleLogic.toBengaliDigits(displayedCount.toString())}টি")
                                }
                                append(" সিলেবাস ও নথি")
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

            if (staticPdfs.isNotEmpty()) {
                itemsIndexed(
                    items = staticPdfs,
                    key = { index, item -> "syl_pdf_${index}_${item.id}" }
                ) { index, pdf ->
                    SyllabusPdfCard(
                        indexNumber = index + 1,
                        item = pdf,
                        onPreview = { onOpenAttachment(pdf.pdfUrl, pdf.title) },
                        onDownload = {
                            ExternalLinks.downloadFileUserInitiated(
                                context = context,
                                rawUrl = pdf.pdfUrl,
                                title = pdf.title,
                                mimeType = "application/pdf"
                            )
                        },
                        onShare = {
                            ExternalLinks.shareContent(
                                context = context,
                                title = pdf.title,
                                body = pdf.description,
                                url = pdf.pdfUrl
                            )
                        }
                    )
                }
            }

            if (syncedSheets.isNotEmpty()) {
                item(key = "syllabus_sheets_header") {
                    BilingualSectionHeader(
                        titleEn = "Subject Syllabus Sheets",
                        titleBn = "বিষয়ভিত্তিক সিলেবাস"
                    )
                }
                itemsIndexed(
                    items = syncedSheets,
                    key = { index, item -> "syl_sheet_${index}_${item.id}" }
                ) { _, subj ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CardSurface,
                        shadowElevation = 1.dp,
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = AcademicTealTint
                                ) {
                                    Text(
                                        text = subj.yearGroupLabel.ifBlank { yearPillLabel(subj.academicYear) },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 10.5.sp
                                        ),
                                        color = AcademicTealInk,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                if (subj.subjectCode.isNotBlank()) {
                                    Text(
                                        text = subj.subjectCode,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMono,
                                            fontSize = 11.sp
                                        ),
                                        color = AcademicNavy
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = bilingualText(subj.subjectName),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                ),
                                color = InkPrimary
                            )
                            Spacer(modifier = Modifier.height(9.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (subj.syllabusImageUrl.isNotBlank()) {
                                    SyllabusActionPill(
                                        icon = Icons.Rounded.Image,
                                        label = "সিলেবাস দেখুন",
                                        containerColor = AcademicTealDeep,
                                        onClick = { previewImage = subj.syllabusImageUrl to subj.subjectName },
                                        modifier = Modifier.weight(1f)
                                    )
                                    SyllabusActionPill(
                                        icon = Icons.Rounded.Download,
                                        label = "ডাউনলোড",
                                        containerColor = SuccessEmerald,
                                        onClick = {
                                            ExternalLinks.downloadFileUserInitiated(
                                                context = context,
                                                rawUrl = subj.syllabusImageUrl,
                                                title = "${subj.subjectCode}_${subj.subjectName}",
                                                mimeType = "image/jpeg"
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                } else if (subj.indexLink.isNotBlank()) {
                                    SyllabusActionPill(
                                        icon = Icons.Rounded.Visibility,
                                        label = "সিলেবাস দেখুন",
                                        containerColor = AcademicTealDeep,
                                        onClick = { onOpenAttachment(subj.indexLink, subj.subjectName) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (staticPdfs.isEmpty() && syncedSheets.isEmpty()) {
                item(key = "syllabus_empty_state") {
                    EmptyAcademicStateCard(
                        icon = Icons.Rounded.MenuBook,
                        titleEn = "No Matching Syllabus Found",
                        titleBn = "কোনো সিলেবাস বা নথি পাওয়া যায়নি",
                        actionLabel = "সকল সিলেবাস দেখুন",
                        onActionClick = {
                            query = ""
                            selectedYear = "all"
                        }
                    )
                }
            }

            item(key = "syllabus_bottom_spacer") { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun CompactSyllabusStatTile(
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
                        fontSize = 12.sp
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
private fun SyllabusPdfCard(
    indexNumber: Int,
    item: SyllabusPdfItem,
    onPreview: () -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit
) {
    val bnIndex = AcademicScheduleLogic.toBengaliDigits(indexNumber.toString())
    val sessionHint = if (item.academicYear == "1st") {
        "২০২৪-২৫ শিক্ষাবর্ষ"
    } else {
        "জাতীয় বিশ্ববিদ্যালয় পাঠ্যসূচি"
    }

    Surface(
        shape = RoundedCornerShape(15.dp),
        color = CardSurface,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("syllabus_pdf_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AcademicTealTint,
                    border = BorderStroke(0.8.dp, AcademicTeal.copy(alpha = 0.25f)),
                    modifier = Modifier.size(26.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = bnIndex,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            color = AcademicTealInk
                        )
                    }
                }
                if (item.categoryLabel.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = AcademicTealTint.copy(alpha = 0.7f),
                        border = BorderStroke(0.8.dp, AcademicTeal.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = item.categoryLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.5.sp
                            ),
                            color = AcademicTealInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CardSurfaceTinted,
                    border = BorderStroke(0.8.dp, SlateBorder)
                ) {
                    Text(
                        text = yearPillLabel(item.academicYear),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.5.sp
                        ),
                        color = InkPrimary,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(7.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Rounded.Description,
                    contentDescription = null,
                    tint = AcademicTealDeep,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bilingualText(item.title),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        ),
                        color = InkPrimary
                    )
                    Text(
                        text = sessionHint,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 10.5.sp
                        ),
                        color = InkMuted
                    )
                }
            }

            if (item.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = bilingualText(item.description),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    ),
                    color = InkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(9.dp))
            HorizontalDivider(color = SlateBorder.copy(alpha = 0.65f))
            Spacer(modifier = Modifier.height(6.dp))

            // Single crisp action row: Preview + Download + Share icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SyllabusActionPill(
                    icon = Icons.Rounded.Visibility,
                    label = "পিডিএফ দেখুন",
                    containerColor = AcademicTealDeep,
                    onClick = onPreview,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("syllabus_preview_${item.id}")
                )
                SyllabusActionPill(
                    icon = Icons.Rounded.Download,
                    label = "ডাউনলোড",
                    containerColor = SuccessEmerald,
                    onClick = onDownload,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("syllabus_download_${item.id}")
                )
                IconButton(
                    onClick = onShare,
                    modifier = Modifier.testTag("syllabus_share_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "শেয়ার",
                        tint = AcademicTealDeep,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SyllabusActionPill(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = containerColor,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = label,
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

private fun yearPillLabel(academicYear: String): String = when (academicYear.lowercase()) {
    "1st" -> "অনার্স ১ম বর্ষ"
    "2nd" -> "অনার্স ২য় বর্ষ"
    "3rd" -> "অনার্স ৩য় বর্ষ"
    "4th" -> "অনার্স ৪র্থ বর্ষ"
    "masters" -> "মাস্টার্স"
    else -> "অনার্স সিলেবাস"
}

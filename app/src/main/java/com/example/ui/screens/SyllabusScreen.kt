package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
            SyllabusYearFilterOption("1st", "১ম বর্ষ (২০২৪-২৫)", allStaticPdfs.count { it.academicYear == "1st" }),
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
                        tint = Color.White
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "syllabus_stats_cards") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SyllabusStatCard(
                        icon = Icons.Rounded.Description,
                        iconTint = AcademicTealDeep,
                        iconBg = AcademicTealTint,
                        title = "${AcademicScheduleLogic.toBengaliDigits(allStaticPdfs.size.toString())}টি নথি",
                        subtitle = "সিলেবাস ${AcademicScheduleLogic.toBengaliDigits(syllabusDocCount.toString())}টি • প্রশ্ন ${AcademicScheduleLogic.toBengaliDigits(questionCount.toString())}টি",
                        highlightedBorder = AcademicTeal.copy(alpha = 0.55f)
                    )
                    SyllabusStatCard(
                        icon = Icons.Rounded.Layers,
                        iconTint = PracticalIndigo,
                        iconBg = PracticalIndigoTint,
                        title = "৪টি বর্ষ",
                        subtitle = "অনার্স ১ম থেকে ৪র্থ বর্ষ"
                    )
                    SyllabusStatCard(
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        iconTint = SuccessEmerald,
                        iconBg = SuccessEmeraldTint,
                        title = "অনলাইন ও পিডিএফ",
                        subtitle = "সিলেবাস পোর্টাল শেয়ার করুন",
                        trailingAction = {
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
                                    tint = InkMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    )
                }
            }

            item(key = "syllabus_filter_search_card") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CardSurface,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CardSurfaceTinted,
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = InkMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(vertical = 8.dp)
                                ) {
                                    if (query.isEmpty()) {
                                        Text(
                                            text = "সিলেবাস, কোর্স বা বর্ষের নাম দিয়ে খুঁজুন",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AnekBanglaFont),
                                            color = InkMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    BasicTextField(
                                        value = query,
                                        onValueChange = { query = it },
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = AnekBanglaFont,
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
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            onClick = onNavigateSubjectIndex,
                            shape = RoundedCornerShape(14.dp),
                            color = CardSurface,
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("syllabus_subject_index_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = AcademicTealDeep,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "বিষয়ের সূচিপত্র",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = InkPrimary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            yearFilterOptions.forEach { option ->
                                val selected = selectedYear == option.code
                                Surface(
                                    onClick = { selectedYear = option.code },
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) AcademicTealDeep else CardSurface,
                                    border = if (selected) null else BorderStroke(1.dp, SlateBorder),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("syllabus_year_filter_${option.code}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = option.label,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = AnekBanglaFont,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = if (selected) Color.White else InkPrimary
                                        )
                                        Spacer(modifier = Modifier.width(7.dp))
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (selected) Color.White.copy(alpha = 0.22f) else CardSurfaceTinted
                                        ) {
                                            Text(
                                                text = AcademicScheduleLogic.toBengaliDigits(option.count.toString()),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = AnekBanglaFont,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = if (selected) Color.White else InkSecondary,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = SlateBorder)

                        val displayedCount = staticPdfs.size + syncedSheets.size
                        Text(
                            text = buildAnnotatedString {
                                append("প্রদর্শিত হচ্ছে: ")
                                withStyle(
                                    SpanStyle(
                                        color = AcademicTealDeep,
                                        fontWeight = FontWeight.Bold
                                    )
                                ) {
                                    append("${AcademicScheduleLogic.toBengaliDigits(displayedCount.toString())}টি")
                                }
                                append(" সিলেবাস ও নথি")
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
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
                        shape = RoundedCornerShape(18.dp),
                        color = CardSurface,
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = AcademicTealTint
                                ) {
                                    Text(
                                        text = subj.yearGroupLabel.ifBlank { yearPillLabel(subj.academicYear) },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = AcademicTealInk,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                if (subj.subjectCode.isNotBlank()) {
                                    Text(
                                        text = subj.subjectCode,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                        color = AcademicNavy
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = bilingualText(subj.subjectName),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (subj.syllabusImageUrl.isNotBlank()) {
                                    Button(
                                        onClick = { previewImage = subj.syllabusImageUrl to subj.subjectName },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = AcademicTealDeep),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "সিলেবাস দেখুন",
                                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = AnekBanglaFont)
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            ExternalLinks.downloadFileUserInitiated(
                                                context = context,
                                                rawUrl = subj.syllabusImageUrl,
                                                title = "${subj.subjectCode}_${subj.subjectName}",
                                                mimeType = "image/jpeg"
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessEmerald),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "ডাউনলোড",
                                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = AnekBanglaFont)
                                        )
                                    }
                                } else if (subj.indexLink.isNotBlank()) {
                                    Button(
                                        onClick = { onOpenAttachment(subj.indexLink, subj.subjectName) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = AcademicTealDeep),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "সিলেবাস দেখুন",
                                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = AnekBanglaFont)
                                        )
                                    }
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

            item(key = "syllabus_bottom_spacer") { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun SyllabusStatCard(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    highlightedBorder: Color? = null,
    trailingAction: (@Composable () -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        shadowElevation = 2.dp,
        border = BorderStroke(
            width = if (highlightedBorder != null) 1.5.dp else 1.dp,
            color = highlightedBorder ?: SlateBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bilingualText(title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Bold
                    ),
                    color = InkPrimary
                )
                Text(
                    text = bilingualText(subtitle),
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                    color = InkSecondary
                )
            }
            if (trailingAction != null) {
                trailingAction()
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
        "জাতীয় বিশ্ববিদ্যালয় অনুমোদিত পাঠ্যসূচি"
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardSurface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("syllabus_pdf_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AcademicTealTint,
                    border = BorderStroke(1.dp, AcademicTeal.copy(alpha = 0.25f)),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = bnIndex,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold
                            ),
                            color = AcademicTealInk
                        )
                    }
                }
                if (item.categoryLabel.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = AcademicTealTint.copy(alpha = 0.75f),
                        border = BorderStroke(1.dp, AcademicTeal.copy(alpha = 0.28f))
                    ) {
                        Text(
                            text = item.categoryLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = AcademicTealInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CardSurfaceTinted,
                    border = BorderStroke(1.dp, SlateBorder)
                ) {
                    Text(
                        text = yearPillLabel(item.academicYear),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = InkPrimary,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = sessionHint,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = AnekBanglaFont),
                color = InkSecondary
            )

            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Rounded.Description,
                    contentDescription = null,
                    tint = AcademicTealDeep,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = bilingualText(item.title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Bold
                    ),
                    color = InkPrimary
                )
            }

            if (item.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = bilingualText(item.description),
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AnekBanglaFont),
                    color = InkSecondary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = SlateBorder)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onPreview,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AcademicTealDeep,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("syllabus_preview_${item.id}")
                ) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "পিডিএফ দেখুন",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = onDownload,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SuccessEmerald,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("syllabus_download_${item.id}")
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ডাউনলোড",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onShare,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SlateBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CardSurfaceTinted,
                    contentColor = InkPrimary
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("syllabus_share_${item.id}")
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "শেয়ার",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold
                    )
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

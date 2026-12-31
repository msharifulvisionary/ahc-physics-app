package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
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
import com.example.domain.model.PracticalSubjectItem
import com.example.domain.model.PracticalYearItem
import com.example.ui.components.EmptyAcademicStateCard
import com.example.ui.components.FullScreenImageViewerDialog
import com.example.ui.components.MoreModuleTopBar
import com.example.ui.theme.AcademicCyan
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceTinted
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NewsViolet
import com.example.ui.theme.NewsVioletTint
import com.example.ui.theme.PracticalIndigo
import com.example.ui.theme.PracticalIndigoTint
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCanvas
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessEmeraldTint
import com.example.ui.theme.bilingualText
import com.example.util.ExternalLinks

private val defaultPracticalYears = listOf(
    PracticalYearItem("first", "1st-year", "১ম বর্ষ (অনার্স)", "1st Year Honours", "B.Sc Honours"),
    PracticalYearItem("second", "2nd-year", "২য় বর্ষ (অনার্স)", "2nd Year Honours", "B.Sc Honours"),
    PracticalYearItem("third", "3rd-year", "৩য় বর্ষ (অনার্স)", "3rd Year Honours", "B.Sc Honours"),
    PracticalYearItem("fourth", "4th-year", "৪র্থ বর্ষ (অনার্স)", "4th Year Honours", "B.Sc Honours"),
    PracticalYearItem("masters", "masters", "মাস্টার্স (এম.এসসি)", "Masters (M.Sc)", "M.Sc Physics")
)

private fun accentForPracticalYear(slug: String): Pair<Color, Color> = when (slug) {
    "1st-year" -> PracticalIndigo to PracticalIndigoTint
    "2nd-year" -> SuccessEmerald to SuccessEmeraldTint
    "3rd-year" -> AmberWarm to Color(0xFFFFF7ED)
    "4th-year" -> NewsViolet to NewsVioletTint
    else -> AcademicCyan to Color(0xFFECFEFF)
}

/**
 * 3-Level Practical Info screen matching the website's PRACTICAL_YEARS_DATA schema:
 * Level 1: Year selection grid (/practical-info)
 * Level 2: Year subject list (/practical-info/:yearSlug)
 * Level 3: Subject detail dashboard with PDFs & filterable image gallery (/practical-info/:yearSlug/:subjectSlug)
 *
 * Note: Practical Info on the website is stored as static TypeScript data (no Supabase table),
 * so unpopulated years link directly to the canonical website route.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PracticalInfoScreen(
    onBack: () -> Unit,
    onOpenAttachment: (String, String) -> Unit,
    modifier: Modifier = Modifier,
    yearsData: List<PracticalYearItem> = defaultPracticalYears
) {
    val context = LocalContext.current
    var selectedYearSlug by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedSubjectSlug by rememberSaveable { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var filterKey by rememberSaveable { mutableStateOf("all") }
    var imageFilter by rememberSaveable { mutableStateOf("all") }
    var previewImage by remember { mutableStateOf<Pair<String, String>?>(null) }

    val activeYear = remember(selectedYearSlug, yearsData) {
        yearsData.firstOrNull { it.slug == selectedYearSlug }
    }
    val activeSubject = remember(activeYear, selectedSubjectSlug) {
        activeYear?.subjects?.firstOrNull { it.slug == selectedSubjectSlug }
    }

    BackHandler(enabled = selectedSubjectSlug != null || selectedYearSlug != null) {
        if (selectedSubjectSlug != null) {
            selectedSubjectSlug = null
            imageFilter = "all"
        } else {
            selectedYearSlug = null
            searchQuery = ""
            filterKey = "all"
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

    val totalCourses = remember(yearsData) { yearsData.sumOf { it.subjects.size } }
    val totalDocs = remember(yearsData) {
        yearsData.sumOf { y -> y.subjects.sumOf { it.images.size + it.pdfResources.size } }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateCanvas)
    ) {
        MoreModuleTopBar(
            titleEn = when {
                activeSubject != null -> activeSubject.nameEn
                activeYear != null -> activeYear.labelEn
                else -> "Practical Info"
            },
            titleBn = when {
                activeSubject != null -> activeSubject.name
                activeYear != null -> activeYear.labelBn
                else -> "প্র্যাকটিক্যাল তথ্য ও গাইড"
            },
            onBack = {
                when {
                    selectedSubjectSlug != null -> {
                        selectedSubjectSlug = null
                        imageFilter = "all"
                    }
                    selectedYearSlug != null -> {
                        selectedYearSlug = null
                        searchQuery = ""
                        filterKey = "all"
                    }
                    else -> onBack()
                }
            },
            actions = {
                val targetUrl = when {
                    activeSubject != null && activeYear != null ->
                        AppEndpoints.practicalSubjectUrl(activeYear.slug, activeSubject.slug)
                    activeYear != null -> AppEndpoints.practicalUrlForYear(activeYear.slug)
                    else -> AppEndpoints.WEBSITE_PRACTICAL_INFO_URL
                }
                IconButton(
                    onClick = {
                        ExternalLinks.shareContent(
                            context = context,
                            title = activeSubject?.name ?: activeYear?.labelBn ?: "প্র্যাকটিক্যাল তথ্য",
                            url = targetUrl
                        )
                    },
                    modifier = Modifier.testTag("practical_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "শেয়ার করুন",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(
                    onClick = { onOpenAttachment(targetUrl, "প্র্যাকটিক্যাল ইনফো") },
                    modifier = Modifier.testTag("practical_website_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "ওয়েবসাইটে দেখুন",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        )

        when {
            activeYear == null -> {
                // Level 1: Year Selector Grid
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 840.dp)
                        .align(Alignment.CenterHorizontally)
                        .testTag("practical_years_list"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    item(key = "practical_overview_stats") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PracticalStatChip(
                                label = "শিক্ষাবর্ষ",
                                value = "${AcademicScheduleLogic.toBengaliDigits(yearsData.size.toString())} টি",
                                accent = PracticalIndigo,
                                tint = PracticalIndigoTint,
                                modifier = Modifier.weight(1f)
                            )
                            PracticalStatChip(
                                label = "কোর্স",
                                value = if (totalCourses > 0) "${AcademicScheduleLogic.toBengaliDigits(totalCourses.toString())} টি" else "ওয়েব সিঙ্ক",
                                accent = SuccessEmerald,
                                tint = SuccessEmeraldTint,
                                modifier = Modifier.weight(1f)
                            )
                            PracticalStatChip(
                                label = "নথি ও ছবি",
                                value = if (totalDocs > 0) "${AcademicScheduleLogic.toBengaliDigits(totalDocs.toString())} টি" else "PDF ও ছবি",
                                accent = AcademicTealDeep,
                                tint = AcademicTealTint,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item(key = "practical_info_note") {
                        Surface(
                            shape = RoundedCornerShape(13.dp),
                            color = CardSurface,
                            border = BorderStroke(1.dp, PracticalIndigo.copy(alpha = 0.22f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = PracticalIndigoTint,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Science,
                                            contentDescription = null,
                                            tint = PracticalIndigo,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "বর্ষভিত্তিক ব্যবহারিক গাইড ও রিসোর্স",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.5.sp
                                        ),
                                        color = AcademicNavy
                                    )
                                    Text(
                                        text = "১ম বর্ষ থেকে মাস্টার্সের নম্বর বণ্টন, পরীক্ষণ তালিকা, পিডিএফ নথি এবং নমুনা প্রশ্ন দেখুন।",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontSize = 11.5.sp,
                                            lineHeight = 16.sp
                                        ),
                                        color = InkMuted
                                    )
                                }
                            }
                        }
                    }

                    items(yearsData, key = { it.slug }) { year ->
                        val (accent, tint) = accentForPracticalYear(year.slug)
                        Surface(
                            onClick = { selectedYearSlug = year.slug },
                            shape = RoundedCornerShape(14.dp),
                            color = CardSurface,
                            border = BorderStroke(1.dp, SlateBorder),
                            shadowElevation = 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("practical_year_card_${year.slug}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = tint,
                                    border = BorderStroke(0.8.dp, accent.copy(alpha = 0.28f)),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Biotech,
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = year.labelBn,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.5.sp
                                        ),
                                        color = AcademicNavy
                                    )
                                    Text(
                                        text = "${year.labelEn} • ${year.academicLevel}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.sp
                                        ),
                                        color = InkMuted
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (year.subjects.isNotEmpty()) tint else CardSurfaceTinted,
                                    border = BorderStroke(0.7.dp, if (year.subjects.isNotEmpty()) accent.copy(alpha = 0.25f) else SlateBorder)
                                ) {
                                    val badge = if (year.subjects.isNotEmpty()) {
                                        "${AcademicScheduleLogic.toBengaliDigits(year.subjects.size.toString())} কোর্স"
                                    } else if (year.slug == "1st-year") {
                                        "ওয়েবসাইটে দেখুন"
                                    } else {
                                        "শীঘ্রই আসছে"
                                    }
                                    Text(
                                        text = badge,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 10.5.sp
                                        ),
                                        color = if (year.subjects.isNotEmpty()) accent else InkMuted,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(10.dp)) }
                }
            }

            activeSubject == null -> {
                // Level 2: Year Subject List
                val (accent, tint) = accentForPracticalYear(activeYear.slug)
                val filteredSubjects = remember(activeYear, searchQuery, filterKey) {
                    val q = searchQuery.trim().lowercase()
                    activeYear.subjects.filter { s ->
                        val matchesQuery = q.isEmpty() ||
                            s.name.lowercase().contains(q) ||
                            s.nameEn.lowercase().contains(q) ||
                            s.subjectCode.lowercase().contains(q) ||
                            s.credits.lowercase().contains(q)
                        val matchesFilter = when (filterKey) {
                            "has_pdf" -> s.pdfResources.isNotEmpty()
                            "has_guide" -> s.hasSessionGuide
                            else -> true
                        }
                        matchesQuery && matchesFilter
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 840.dp)
                        .align(Alignment.CenterHorizontally)
                        .testTag("practical_subject_list"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    if (activeYear.subjects.isNotEmpty()) {
                        item(key = "practical_search_filter") {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = CardSurface,
                                    border = BorderStroke(1.dp, SlateBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Search, null, tint = accent, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(modifier = Modifier.weight(1f)) {
                                            if (searchQuery.isEmpty()) {
                                                Text(
                                                    text = "বিষয়ের নাম, কোড বা ক্রেডিট খুঁজুন...",
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontFamily = AnekBanglaFont,
                                                        fontSize = 12.sp
                                                    ),
                                                    color = InkMuted
                                                )
                                            }
                                            BasicTextField(
                                                value = searchQuery,
                                                onValueChange = { searchQuery = it },
                                                singleLine = true,
                                                textStyle = MaterialTheme.typography.bodySmall.copy(
                                                    fontFamily = AnekBanglaFont,
                                                    fontSize = 12.sp,
                                                    color = InkPrimary
                                                ),
                                                cursorBrush = SolidColor(accent),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { searchQuery = "" }) {
                                                Icon(Icons.Rounded.Clear, "Clear", tint = InkMuted, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "all" to "সব বিষয়",
                                        "has_pdf" to "পিডিএফ নথিসহ",
                                        "has_guide" to "সেশন গাইডসহ"
                                    ).forEach { (key, label) ->
                                        val selected = filterKey == key
                                        Surface(
                                            onClick = { filterKey = key },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (selected) accent else CardSurface,
                                            border = BorderStroke(1.dp, if (selected) accent else SlateBorder),
                                            modifier = Modifier
                                                .heightIn(min = 40.dp)
                                                .minimumInteractiveComponentSize()
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = AnekBanglaFont,
                                                        fontWeight = FontWeight.Medium,
                                                        fontSize = 11.5.sp
                                                    ),
                                                    color = if (selected) Color.White else InkPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (filteredSubjects.isEmpty()) {
                        item(key = "practical_empty_year") {
                            val isFirstYear = activeYear.slug == "1st-year"
                            EmptyAcademicStateCard(
                                icon = Icons.Rounded.Science,
                                titleEn = if (isFirstYear) "${activeYear.labelBn} প্র্যাকটিক্যাল নথি" else "শীঘ্রই আসছে",
                                titleBn = if (isFirstYear) {
                                    "মূল ওয়েবসাইটে ১ম বর্ষের প্র্যাকটিক্যাল (Physics, Chemistry, ICT) পিডিএফ ও ইমেজগুলো সাজানো রয়েছে।"
                                } else {
                                    "${activeYear.labelBn}-এর প্র্যাকটিক্যাল তথ্য এখনো ওয়েবসাইটে যুক্ত হয়নি।"
                                },
                                actionLabel = "ওয়েবসাইটে খুলুন",
                                onActionClick = {
                                    onOpenAttachment(AppEndpoints.practicalUrlForYear(activeYear.slug), activeYear.labelBn)
                                }
                            )
                        }
                    } else {
                        items(filteredSubjects, key = { it.id }) { subject ->
                            Surface(
                                onClick = { selectedSubjectSlug = subject.slug },
                                shape = RoundedCornerShape(14.dp),
                                color = CardSurface,
                                border = BorderStroke(1.dp, SlateBorder),
                                shadowElevation = 1.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("practical_subject_card_${subject.slug}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (subject.subjectCode.isNotBlank()) {
                                            Surface(shape = RoundedCornerShape(6.dp), color = tint) {
                                                Text(
                                                    text = subject.subjectCode,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono, fontSize = 10.sp),
                                                    color = accent,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        if (subject.credits.isNotBlank()) {
                                            Text(
                                                text = "ক্রেডিট ${subject.credits}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont, fontSize = 10.5.sp),
                                                color = InkMuted
                                            )
                                        }
                                        Spacer(modifier = Modifier.weight(1f))
                                        Text(
                                            text = "${subject.totalMarks} নম্বর",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont, fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
                                            color = accent
                                        )
                                    }
                                    Text(
                                        text = bilingualText(subject.name),
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = AnekBanglaFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                                        color = AcademicNavy
                                    )
                                    Text(
                                        text = subject.nameEn,
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = InkMuted
                                    )
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        if (subject.pdfResources.isNotEmpty()) {
                                            PracticalMiniPill(Icons.Rounded.PictureAsPdf, "${subject.pdfResources.size} PDF", Color(0xFFDC2626))
                                        }
                                        if (subject.images.isNotEmpty()) {
                                            PracticalMiniPill(Icons.Rounded.Image, "${subject.images.size} ছবি", AcademicCyan)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(10.dp)) }
                }
            }

            else -> {
                // Level 3: Subject Detail Dashboard
                val (accent, tint) = accentForPracticalYear(activeYear.slug)
                val filteredImages = remember(activeSubject, imageFilter) {
                    if (imageFilter == "all") activeSubject.images
                    else activeSubject.images.filter { it.category == imageFilter }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 840.dp)
                        .align(Alignment.CenterHorizontally)
                        .testTag("practical_subject_detail"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "detail_stats") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PracticalStatChip("পূর্ণমান", activeSubject.totalMarks.toString(), accent, tint, Modifier.weight(1f))
                            PracticalStatChip("সময়", activeSubject.duration.ifBlank { "—" }, AcademicTealDeep, AcademicTealTint, Modifier.weight(1f))
                            PracticalStatChip(
                                "নথি/ছবি",
                                "${activeSubject.pdfResources.size + activeSubject.images.size}",
                                NewsViolet,
                                NewsVioletTint,
                                Modifier.weight(1f)
                            )
                        }
                    }

                    if (activeSubject.pdfResources.isNotEmpty()) {
                        item(key = "detail_pdfs") {
                            Text(
                                text = "পিডিএফ নথিসমূহ",
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = AnekBanglaFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                                color = AcademicNavy
                            )
                        }
                        items(activeSubject.pdfResources, key = { it.id }) { pdf ->
                            Surface(
                                shape = RoundedCornerShape(13.dp),
                                color = CardSurface,
                                border = BorderStroke(1.dp, SlateBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFFEE2E2), modifier = Modifier.size(38.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.PictureAsPdf, null, tint = Color(0xFFDC2626), modifier = Modifier.size(20.dp))
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = bilingualText(pdf.title),
                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = AnekBanglaFont, fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
                                            color = AcademicNavy
                                        )
                                        if (pdf.description.isNotBlank()) {
                                            Text(
                                                text = bilingualText(pdf.description),
                                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont, fontSize = 11.sp),
                                                color = InkMuted,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    IconButton(onClick = { onOpenAttachment(pdf.url, pdf.title) }) {
                                        Icon(Icons.Rounded.Visibility, "প্রিভিউ", tint = accent)
                                    }
                                    IconButton(
                                        onClick = {
                                            ExternalLinks.downloadFileUserInitiated(context, pdf.url, pdf.title, "application/pdf", "pdf")
                                        }
                                    ) {
                                        Icon(Icons.Rounded.Download, "ডাউনলোড", tint = AcademicTealDeep)
                                    }
                                }
                            }
                        }
                    }

                    if (activeSubject.images.isNotEmpty()) {
                        item(key = "detail_images_header") {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "চিত্র ও নমুনা প্রশ্ন গ্যালারি",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = AnekBanglaFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                                    color = AcademicNavy
                                )
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "all" to "সবগুলো",
                                        "sample_question" to "নমুনা প্রশ্ন",
                                        "marks" to "নম্বর বণ্টন",
                                        "experiments" to "পরীক্ষণ",
                                        "topics" to "টপিকস"
                                    ).forEach { (key, label) ->
                                        val selected = imageFilter == key
                                        Surface(
                                            onClick = { imageFilter = key },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (selected) accent else CardSurface,
                                            border = BorderStroke(1.dp, if (selected) accent else SlateBorder),
                                            modifier = Modifier
                                                .heightIn(min = 40.dp)
                                                .minimumInteractiveComponentSize()
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont, fontSize = 11.sp),
                                                    color = if (selected) Color.White else InkPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        items(filteredImages, key = { it.id }) { img ->
                            Surface(
                                onClick = { previewImage = img.imageUrl to img.title },
                                shape = RoundedCornerShape(14.dp),
                                color = CardSurface,
                                border = BorderStroke(1.dp, SlateBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    SubcomposeAsyncImage(
                                        model = img.imageUrl,
                                        contentDescription = img.title,
                                        contentScale = ContentScale.FillWidth,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                                    )
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = bilingualText(img.title),
                                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = AnekBanglaFont, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp),
                                                color = AcademicNavy
                                            )
                                            if (img.categoryLabel.isNotBlank()) {
                                                Text(
                                                    text = img.categoryLabel,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont, fontSize = 10.5.sp),
                                                    color = accent
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = {
                                                ExternalLinks.downloadFileUserInitiated(context, img.imageUrl, img.title, "image/jpeg", "jpg")
                                            }
                                        ) {
                                            Icon(Icons.Rounded.Download, "ডাউনলোড", tint = AcademicTealDeep)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(10.dp)) }
                }
            }
        }
    }
}

@Composable
private fun PracticalStatChip(
    label: String,
    value: String,
    accent: Color,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.24f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                ),
                color = accent,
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
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PracticalMiniPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color
) {
    Surface(
        shape = RoundedCornerShape(7.dp),
        color = color.copy(alpha = 0.1f),
        border = BorderStroke(0.6.dp, color.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont, fontSize = 10.sp),
                color = color
            )
        }
    }
}

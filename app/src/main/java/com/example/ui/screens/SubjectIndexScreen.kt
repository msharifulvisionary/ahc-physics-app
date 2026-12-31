package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Topic
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.remote.AppEndpoints
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.AcademicYear
import com.example.domain.model.SyllabusSubjectItem
import com.example.ui.components.EmptyAcademicStateCard
import com.example.ui.components.FullScreenImageViewerDialog
import com.example.ui.components.MoreModuleTopBar
import com.example.ui.theme.AcademicCyan
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicNavyTint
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
import com.example.ui.theme.SkyHighlight
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCanvas
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessEmeraldTint
import com.example.ui.theme.bilingualText
import com.example.ui.viewmodel.AppUiState
import com.example.util.ExternalLinks

private data class IndexYearConfig(
    val code: String,
    val titleEn: String,
    val titleBn: String,
    val subtitleEn: String,
    val accentColor: Color,
    val tintColor: Color,
    val borderColor: Color,
    val icon: ImageVector
)

private enum class IndexFilterMode(val key: String, val labelBn: String) {
    ALL("all", "সব বিষয়"),
    WITH_CHAPTERS("chapters", "অধ্যায়সহ"),
    WITH_LINKS("links", "শীট/লিংকসহ")
}

private val SubjectIndexYearConfigs = listOf(
    IndexYearConfig(
        code = AcademicYear.FIRST.code,
        titleEn = "1st Year",
        titleBn = "১ম বর্ষ",
        subtitleEn = "HONOURS 1ST YEAR INDEX",
        accentColor = Color(0xFF2563EB),
        tintColor = Color(0xFFEFF6FF),
        borderColor = Color(0xFFBFDBFE),
        icon = Icons.Rounded.MenuBook
    ),
    IndexYearConfig(
        code = AcademicYear.SECOND.code,
        titleEn = "2nd Year",
        titleBn = "২য় বর্ষ",
        subtitleEn = "HONOURS 2ND YEAR INDEX",
        accentColor = SuccessEmerald,
        tintColor = SuccessEmeraldTint,
        borderColor = Color(0xFFA7F3D0),
        icon = Icons.Rounded.WorkspacePremium
    ),
    IndexYearConfig(
        code = AcademicYear.THIRD.code,
        titleEn = "3rd Year",
        titleBn = "৩য় বর্ষ",
        subtitleEn = "HONOURS 3RD YEAR INDEX",
        accentColor = AmberWarm,
        tintColor = Color(0xFFFFF7ED),
        borderColor = Color(0xFFFED7AA),
        icon = Icons.Rounded.AutoStories
    ),
    IndexYearConfig(
        code = AcademicYear.FOURTH.code,
        titleEn = "4th Year",
        titleBn = "৪র্থ বর্ষ",
        subtitleEn = "HONOURS 4TH YEAR INDEX",
        accentColor = NewsViolet,
        tintColor = NewsVioletTint,
        borderColor = Color(0xFFDDD6FE),
        icon = Icons.Rounded.Book
    ),
    IndexYearConfig(
        code = AcademicYear.MASTERS.code,
        titleEn = "Masters",
        titleBn = "মাস্টার্স",
        subtitleEn = "MASTERS DEGREE INDEX",
        accentColor = Color(0xFFE11D48),
        tintColor = Color(0xFFFFF1F2),
        borderColor = Color(0xFFFECDD3),
        icon = Icons.Rounded.School
    )
)

@Composable
fun SubjectIndexScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onSyncNow: () -> Unit,
    onOpenAttachment: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedYearCode by rememberSaveable { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var filterKey by rememberSaveable { mutableStateOf(IndexFilterMode.ALL.key) }
    var previewImage by remember { mutableStateOf<Pair<String, String>?>(null) }

    BackHandler(enabled = selectedYearCode != null) {
        selectedYearCode = null
        searchQuery = ""
        filterKey = IndexFilterMode.ALL.key
    }

    val activeConfig = remember(selectedYearCode) {
        when (selectedYearCode) {
            null -> null
            "all" -> IndexYearConfig(
                code = "all",
                titleEn = "All Years",
                titleBn = "সকল বর্ষ",
                subtitleEn = "ALL SUBJECT INDEXES",
                accentColor = AcademicTealDeep,
                tintColor = AcademicTealTint,
                borderColor = AcademicTealDeep.copy(alpha = 0.3f),
                icon = Icons.Rounded.FormatListBulleted
            )
            else -> SubjectIndexYearConfigs.firstOrNull { it.code.equals(selectedYearCode, ignoreCase = true) }
        }
    }

    val yearSubjects = remember(uiState.syllabusSubjects, selectedYearCode) {
        when (selectedYearCode) {
            null -> emptyList()
            "all" -> uiState.syllabusSubjects
            else -> uiState.syllabusSubjects.filter {
                it.academicYear.equals(selectedYearCode, ignoreCase = true)
            }
        }
    }

    val filteredSubjects = remember(yearSubjects, searchQuery, filterKey) {
        val q = searchQuery.trim().lowercase()
        yearSubjects.filter { subj ->
            val filterMatches = when (filterKey) {
                IndexFilterMode.WITH_CHAPTERS.key -> subj.chapters.isNotEmpty()
                IndexFilterMode.WITH_LINKS.key -> subj.syllabusImageUrl.isNotBlank() || subj.indexLink.isNotBlank()
                else -> true
            }
            val queryMatches = q.isEmpty() ||
                subj.subjectName.lowercase().contains(q) ||
                subj.subjectCode.lowercase().contains(q) ||
                subj.yearGroupLabel.lowercase().contains(q) ||
                subj.chapters.any { ch ->
                    ch.title.lowercase().contains(q) ||
                        ch.topics.any { t -> t.lowercase().contains(q) }
                }
            filterMatches && queryMatches
        }
    }

    val totalChapters = remember(yearSubjects) {
        yearSubjects.sumOf { it.chapters.size }
    }
    val totalTopics = remember(yearSubjects) {
        yearSubjects.sumOf { s -> s.chapters.sumOf { it.topics.size } }
    }
    val uncategorizedCount = remember(uiState.syllabusSubjects) {
        val knownCodes = SubjectIndexYearConfigs.map { it.code }.toSet()
        uiState.syllabusSubjects.count { it.academicYear !in knownCodes }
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
            titleEn = activeConfig?.let { "${it.titleEn} • Index" } ?: "Subject Index",
            titleBn = activeConfig?.let { "${it.titleBn} বিষয়ের সূচিপত্র" } ?: "বিষয়ের সূচিপত্র ও অধ্যায়",
            onBack = {
                if (selectedYearCode != null) {
                    selectedYearCode = null
                    searchQuery = ""
                    filterKey = IndexFilterMode.ALL.key
                } else {
                    onBack()
                }
            },
            actions = {
                IconButton(
                    onClick = onSyncNow,
                    modifier = Modifier.testTag("subject_index_sync_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_sync_now),
                        tint = SkyHighlight,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = {
                        onOpenAttachment(
                            AppEndpoints.subjectIndexUrlForYear(selectedYearCode ?: "all"),
                            activeConfig?.let { "${it.titleBn} বিষয়ের সূচিপত্র" } ?: "Subject Index"
                        )
                    },
                    modifier = Modifier.testTag("subject_index_website_button")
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

        if (activeConfig == null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
                    .align(Alignment.CenterHorizontally)
                    .testTag("subject_index_year_selector_list"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                item(key = "index_intro_header") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, SlateBorder),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = AcademicTealTint,
                                border = BorderStroke(0.8.dp, AcademicTealDeep.copy(alpha = 0.22f)),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.FormatListBulleted,
                                        contentDescription = null,
                                        tint = AcademicTealDeep,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "আপনার বর্ষ বা ডিগ্রী নির্বাচন করুন",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp
                                    ),
                                    color = AcademicNavy
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "বুক লিস্টের মতো সাজানো সকল বিষয়ের সূচিপত্র, অধ্যায় ও টপিক।",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp
                                    ),
                                    color = InkMuted
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .width(44.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Brush.horizontalGradient(listOf(AcademicTealDeep, AcademicCyan)))
                                )
                            }
                        }
                    }
                }

                items(
                    items = SubjectIndexYearConfigs,
                    key = { "idx_year_${it.code}" }
                ) { config ->
                    val subjectsInYear = uiState.syllabusSubjects.filter {
                        it.academicYear.equals(config.code, ignoreCase = true)
                    }
                    val chapterCount = subjectsInYear.sumOf { it.chapters.size }
                    IndexYearSelectionCard(
                        config = config,
                        subjectCount = subjectsInYear.size,
                        chapterCount = chapterCount,
                        onClick = {
                            selectedYearCode = config.code
                            searchQuery = ""
                            filterKey = IndexFilterMode.ALL.key
                        }
                    )
                }

                if (uncategorizedCount > 0 || uiState.syllabusSubjects.isNotEmpty()) {
                    item(key = "idx_all_years_card") {
                        IndexYearSelectionCard(
                            config = IndexYearConfig(
                                code = "all",
                                titleEn = "All Years",
                                titleBn = "সকল বর্ষ একত্রে",
                                subtitleEn = "ALL SUBJECT INDEXES",
                                accentColor = AcademicNavy,
                                tintColor = AcademicNavyTint,
                                borderColor = SlateBorder,
                                icon = Icons.AutoMirrored.Rounded.FormatListBulleted
                            ),
                            subjectCount = uiState.syllabusSubjects.size,
                            chapterCount = uiState.syllabusSubjects.sumOf { it.chapters.size },
                            onClick = {
                                selectedYearCode = "all"
                                searchQuery = ""
                                filterKey = IndexFilterMode.ALL.key
                            }
                        )
                    }
                }

                if (uiState.syllabusSubjects.isEmpty()) {
                    item(key = "idx_empty_landing_notice") {
                        EmptyAcademicStateCard(
                            icon = Icons.Rounded.FormatListBulleted,
                            titleEn = "বিষয়ের সূচিপত্র ডেটা পাওয়া যায়নি",
                            titleBn = "সিঙ্ক বাটনে চাপ দিন অথবা মূল ওয়েবসাইটে দেখুন",
                            actionLabel = "ওয়েবসাইটে দেখুন",
                            onActionClick = {
                                onOpenAttachment(AppEndpoints.WEBSITE_SUBJECT_INDEX_BASE, "Subject Index")
                            }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
                    .align(Alignment.CenterHorizontally)
                    .testTag("subject_index_year_dashboard"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Back + Share + Year switcher chips
                item(key = "idx_year_switcher") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        selectedYearCode = null
                                        searchQuery = ""
                                        filterKey = IndexFilterMode.ALL.key
                                    }
                                    .testTag("subject_index_back_to_years_button")
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = CardSurface,
                                    border = BorderStroke(1.dp, SlateBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = null,
                                            tint = AcademicNavy,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "বর্ষ তালিকা",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = AnekBanglaFont,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 12.sp
                                            ),
                                            color = AcademicNavy
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = {
                                    ExternalLinks.shareContent(
                                        context = context,
                                        title = "${activeConfig.titleBn} বিষয়ের সূচিপত্র",
                                        body = "${activeConfig.titleEn} (${activeConfig.titleBn}) বিষয়ের সূচিপত্র ও অধ্যায়সমূহ — পদার্থবিজ্ঞান বিভাগ, সরকারি আজিজুল হক কলেজ, বগুড়া।",
                                        url = AppEndpoints.subjectIndexUrlForYear(activeConfig.code)
                                    )
                                },
                                modifier = Modifier.testTag("subject_index_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "শেয়ার করুন",
                                    tint = AcademicTealDeep,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SubjectIndexYearConfigs.forEach { cfg ->
                                val isSelected = cfg.code == activeConfig.code
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            selectedYearCode = cfg.code
                                            searchQuery = ""
                                            filterKey = IndexFilterMode.ALL.key
                                        }
                                        .testTag("subject_index_year_tab_${cfg.code}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isSelected) cfg.accentColor else CardSurface,
                                        border = if (isSelected) null else BorderStroke(1.dp, SlateBorder)
                                    ) {
                                        Text(
                                            text = cfg.titleBn,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = AnekBanglaFont,
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                                fontSize = 12.sp
                                            ),
                                            color = if (isSelected) Color.White else AcademicNavy,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                            val allSelected = activeConfig.code == "all"
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        selectedYearCode = "all"
                                        searchQuery = ""
                                        filterKey = IndexFilterMode.ALL.key
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (allSelected) AcademicNavy else CardSurface,
                                    border = if (allSelected) null else BorderStroke(1.dp, SlateBorder)
                                ) {
                                    Text(
                                        text = "সব",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = if (allSelected) FontWeight.SemiBold else FontWeight.Medium,
                                            fontSize = 12.sp
                                        ),
                                        color = if (allSelected) Color.White else AcademicNavy,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Compact 3-column summary stats row
                item(key = "idx_stats_row") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactIndexStatTile(
                            icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
                            iconTint = AcademicTealDeep,
                            iconBg = AcademicTealTint,
                            borderColor = AcademicTealDeep.copy(alpha = 0.25f),
                            value = "${AcademicScheduleLogic.toBengaliDigits(yearSubjects.size.toString())}টি",
                            label = "মোট বিষয়",
                            modifier = Modifier.weight(1f)
                        )
                        CompactIndexStatTile(
                            icon = Icons.Rounded.MenuBook,
                            iconTint = PracticalIndigo,
                            iconBg = PracticalIndigoTint,
                            borderColor = SlateBorder,
                            value = "${AcademicScheduleLogic.toBengaliDigits(totalChapters.toString())}টি",
                            label = "মোট অধ্যায়",
                            modifier = Modifier.weight(1f)
                        )
                        CompactIndexStatTile(
                            icon = Icons.Rounded.Topic,
                            iconTint = NewsViolet,
                            iconBg = NewsVioletTint,
                            borderColor = SlateBorder,
                            value = "${AcademicScheduleLogic.toBengaliDigits(totalTopics.toString())}টি",
                            label = "মোট টপিক",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Compact search + filter controls card
                item(key = "idx_controls_card") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, SlateBorder),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(11.dp),
                                color = CardSurfaceTinted,
                                border = BorderStroke(0.9.dp, SlateBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = null,
                                        tint = InkMuted,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(modifier = Modifier.weight(1f)) {
                                        if (searchQuery.isEmpty()) {
                                            Text(
                                                text = "বিষয়, কোড, অধ্যায় বা টপিক খুঁজুন...",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontFamily = AnekBanglaFont,
                                                    fontSize = 12.5.sp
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
                                                fontSize = 12.5.sp,
                                                color = InkPrimary
                                            ),
                                            cursorBrush = SolidColor(AcademicTealDeep),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("subject_index_search_input")
                                        )
                                    }
                                    if (searchQuery.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .size(24.dp)
                                                .clickable { searchQuery = "" },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Clear,
                                                contentDescription = "Clear",
                                                tint = InkMuted,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                IndexFilterMode.entries.forEach { mode ->
                                    val isSelected = filterKey == mode.key
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(50))
                                            .clickable { filterKey = mode.key },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (isSelected) AcademicTealDeep else CardSurfaceTinted,
                                            border = if (isSelected) null else BorderStroke(1.dp, SlateBorder)
                                        ) {
                                            Text(
                                                text = mode.labelBn,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = AnekBanglaFont,
                                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                                    fontSize = 11.5.sp
                                                ),
                                                color = if (isSelected) Color.White else InkPrimary,
                                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (filteredSubjects.isEmpty()) {
                    item(key = "idx_filtered_empty") {
                        EmptyAcademicStateCard(
                            icon = Icons.Rounded.FormatListBulleted,
                            titleEn = "কোনো বিষয় সূচি পাওয়া যায়নি",
                            titleBn = "${activeConfig.titleBn}-এর জন্য সিঙ্ক করুন অথবা ওয়েবসাইটে দেখুন",
                            actionLabel = "ওয়েবসাইটে দেখুন",
                            onActionClick = {
                                onOpenAttachment(AppEndpoints.subjectIndexUrlForYear(activeConfig.code), "Subject Index")
                            }
                        )
                    }
                } else {
                    itemsIndexed(
                        items = filteredSubjects,
                        key = { idx, item -> "subj_idx_card_${idx}_${item.id}" }
                    ) { idx, subject ->
                        ExpandableSubjectIndexCard(
                            index = idx + 1,
                            subject = subject,
                            onViewImage = { previewImage = subject.syllabusImageUrl to subject.subjectName },
                            onDownloadImage = {
                                ExternalLinks.downloadFileUserInitiated(
                                    context = context,
                                    rawUrl = subject.syllabusImageUrl,
                                    title = listOf(subject.subjectCode, subject.subjectName)
                                        .filter { it.isNotBlank() }
                                        .joinToString("_"),
                                    mimeType = "image/jpeg"
                                )
                            },
                            onOpenIndexLink = {
                                onOpenAttachment(subject.indexLink, subject.subjectName)
                            }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(10.dp)) }
            }
        }
    }
}

@Composable
private fun IndexYearSelectionCard(
    config: IndexYearConfig,
    subjectCount: Int,
    chapterCount: Int,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, config.borderColor),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("subject_index_year_card_${config.code}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = config.tintColor,
                border = BorderStroke(0.8.dp, config.borderColor),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = config.icon,
                        contentDescription = null,
                        tint = config.accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        text = config.titleEn,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        color = AcademicNavy
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = config.tintColor
                    ) {
                        Text(
                            text = config.titleBn,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.5.sp
                            ),
                            color = config.accentColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = config.subtitleEn,
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.4.sp,
                            fontWeight = FontWeight.Normal,
                            fontSize = 10.sp
                        ),
                        color = InkMuted
                    )
                    if (subjectCount > 0) {
                        Text(
                            text = "• ${AcademicScheduleLogic.toBengaliDigits(subjectCount.toString())} বিষয় • ${AcademicScheduleLogic.toBengaliDigits(chapterCount.toString())} অধ্যায়",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.5.sp
                            ),
                            color = config.accentColor
                        )
                    }
                }
            }
            Surface(
                shape = CircleShape,
                color = config.tintColor,
                modifier = Modifier.size(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = config.accentColor,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactIndexStatTile(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    borderColor: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = iconBg,
                modifier = Modifier.size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp
                ),
                color = AcademicNavy,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 10.sp
                ),
                color = InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExpandableSubjectIndexCard(
    index: Int,
    subject: SyllabusSubjectItem,
    onViewImage: () -> Unit,
    onDownloadImage: () -> Unit,
    onOpenIndexLink: () -> Unit
) {
    var expanded by rememberSaveable(subject.id) { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, if (expanded) AcademicTealDeep.copy(alpha = 0.35f) else SlateBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("subject_index_card_${subject.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = subject.chapters.isNotEmpty()) { expanded = !expanded }
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = AcademicTealTint,
                    border = BorderStroke(0.8.dp, AcademicTealDeep.copy(alpha = 0.22f)),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = AcademicScheduleLogic.toBengaliDigits(index.toString()),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = AcademicTealDeep
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (subject.subjectCode.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = AcademicNavyTint
                            ) {
                                Text(
                                    text = subject.subjectCode,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 10.5.sp
                                    ),
                                    color = AcademicNavy,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (subject.yearGroupLabel.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = PracticalIndigoTint
                            ) {
                                Text(
                                    text = subject.yearGroupLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 10.sp
                                    ),
                                    color = PracticalIndigo,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = bilingualText(subject.subjectName),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            lineHeight = 19.sp
                        ),
                        color = AcademicNavy
                    )
                    if (subject.chapters.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        val topicCount = subject.chapters.sumOf { it.topics.size }
                        Text(
                            text = buildString {
                                append("${AcademicScheduleLogic.toBengaliDigits(subject.chapters.size.toString())}টি অধ্যায়")
                                if (topicCount > 0) {
                                    append(" • ${AcademicScheduleLogic.toBengaliDigits(topicCount.toString())}টি টপিক")
                                }
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Normal,
                                fontSize = 11.sp
                            ),
                            color = InkMuted
                        )
                    }
                }
                if (subject.chapters.isNotEmpty()) {
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "Collapse" else "Expand",
                        tint = AcademicTealDeep,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(22.dp)
                    )
                }
            }

            AnimatedVisibility(visible = expanded && subject.chapters.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAFC))
                ) {
                    HorizontalDivider(color = SlateBorder)
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        subject.chapters.forEachIndexed { chIdx, chapter ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = CardSurface,
                                border = BorderStroke(0.8.dp, SlateBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = AcademicTealTint
                                        ) {
                                            Text(
                                                text = AcademicScheduleLogic.toBengaliDigits((chIdx + 1).toString()),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = AnekBanglaFont,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 10.5.sp
                                                ),
                                                color = AcademicTealDeep,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                        Text(
                                            text = bilingualText(chapter.title),
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = AnekBanglaFont,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 12.5.sp
                                            ),
                                            color = AcademicNavy
                                        )
                                    }
                                    if (chapter.topics.isNotEmpty()) {
                                        chapter.topics.forEach { topic ->
                                            Row(
                                                modifier = Modifier.padding(start = 6.dp),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Text(
                                                    text = "•",
                                                    color = AcademicTealDeep,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    modifier = Modifier.padding(end = 6.dp)
                                                )
                                                Text(
                                                    text = bilingualText(topic),
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontFamily = AnekBanglaFont,
                                                        fontWeight = FontWeight.Normal,
                                                        fontSize = 12.sp,
                                                        lineHeight = 17.sp
                                                    ),
                                                    color = InkMuted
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

            if (subject.syllabusImageUrl.isNotBlank() || subject.indexLink.isNotBlank()) {
                HorizontalDivider(color = SlateBorder.copy(alpha = 0.7f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (subject.syllabusImageUrl.isNotBlank()) {
                        CompactIndexActionPill(
                            icon = Icons.Rounded.Image,
                            label = "শীট দেখুন",
                            containerColor = AcademicTealDeep,
                            contentColor = Color.White,
                            onClick = onViewImage,
                            modifier = Modifier.weight(1f)
                        )
                        CompactIndexActionPill(
                            icon = Icons.Rounded.Download,
                            label = "ডাউনলোড",
                            containerColor = CardSurfaceTinted,
                            contentColor = AcademicNavy,
                            border = BorderStroke(0.9.dp, SlateBorder),
                            onClick = onDownloadImage,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (subject.indexLink.isNotBlank()) {
                        CompactIndexActionPill(
                            icon = Icons.Rounded.Visibility,
                            label = "সূচিপত্র",
                            containerColor = AcademicNavy,
                            contentColor = Color.White,
                            onClick = onOpenIndexLink,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactIndexActionPill(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    border: BorderStroke? = null
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        border = border,
        modifier = modifier
            .heightIn(min = 48.dp)
            .minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

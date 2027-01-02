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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.remote.AppEndpoints
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.AcademicYear
import com.example.domain.model.BookImageItem
import com.example.domain.model.SubjectSyllabusItem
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

private data class YearCardThemeConfig(
    val year: AcademicYear,
    val titleEn: String,
    val titleBn: String,
    val subtitleEn: String,
    val accentColor: Color,
    val tintColor: Color,
    val borderColor: Color,
    val icon: ImageVector
)

private data class SubjectEvaluationValues(
    val finalExamMarks: String,
    val finalExamDuration: String,
    val finalExamQuestions: String,
    val continuousMarks: String,
    val assignmentMarks: String,
    val attendanceMarks: String,
    val incourseMarks: String
)

private enum class CreditFilterOption(val key: String, val labelBn: String) {
    ALL("all", "সব বিষয়"),
    FOUR("4", "৪ ক্রেডিট"),
    THREE("3", "৩ ক্রেডিট"),
    OTHER("other", "অন্যান্য")
}

private val BookYearConfigs = listOf(
    YearCardThemeConfig(
        year = AcademicYear.FIRST,
        titleEn = "1st Year",
        titleBn = "১ম বর্ষ",
        subtitleEn = "HONOURS 1ST YEAR",
        accentColor = Color(0xFF2563EB),
        tintColor = Color(0xFFEFF6FF),
        borderColor = Color(0xFFBFDBFE),
        icon = Icons.Rounded.MenuBook
    ),
    YearCardThemeConfig(
        year = AcademicYear.SECOND,
        titleEn = "2nd Year",
        titleBn = "২য় বর্ষ",
        subtitleEn = "HONOURS 2ND YEAR",
        accentColor = SuccessEmerald,
        tintColor = SuccessEmeraldTint,
        borderColor = Color(0xFFA7F3D0),
        icon = Icons.Rounded.WorkspacePremium
    ),
    YearCardThemeConfig(
        year = AcademicYear.THIRD,
        titleEn = "3rd Year",
        titleBn = "৩য় বর্ষ",
        subtitleEn = "HONOURS 3RD YEAR",
        accentColor = AmberWarm,
        tintColor = Color(0xFFFFF7ED),
        borderColor = Color(0xFFFED7AA),
        icon = Icons.Rounded.AutoStories
    ),
    YearCardThemeConfig(
        year = AcademicYear.FOURTH,
        titleEn = "4th Year",
        titleBn = "৪র্থ বর্ষ",
        subtitleEn = "HONOURS 4TH YEAR",
        accentColor = NewsViolet,
        tintColor = NewsVioletTint,
        borderColor = Color(0xFFDDD6FE),
        icon = Icons.Rounded.Book
    ),
    YearCardThemeConfig(
        year = AcademicYear.MASTERS,
        titleEn = "Masters",
        titleBn = "মাস্টার্স",
        subtitleEn = "MASTERS DEGREE",
        accentColor = Color(0xFFE11D48),
        tintColor = Color(0xFFFFF1F2),
        borderColor = Color(0xFFFECDD3),
        icon = Icons.Rounded.School
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BooksGalleryScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onSyncNow: () -> Unit,
    onOpenInAppLink: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedYearCode by rememberSaveable { mutableStateOf<String?>(null) }
    var activeSubTab by rememberSaveable { mutableIntStateOf(0) } // 0 = সাবজেক্ট লিস্ট, 1 = বুক লিস্ট
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var creditFilterKey by rememberSaveable { mutableStateOf(CreditFilterOption.ALL.key) }
    var previewBook by remember { mutableStateOf<BookImageItem?>(null) }

    BackHandler(enabled = selectedYearCode != null) {
        selectedYearCode = null
        searchQuery = ""
        creditFilterKey = CreditFilterOption.ALL.key
        activeSubTab = 0
    }

    val activeConfig = remember(selectedYearCode) {
        BookYearConfigs.firstOrNull { it.year.code.equals(selectedYearCode, ignoreCase = true) }
    }

    val yearSubjects = remember(uiState.bookListSubjects, selectedYearCode) {
        if (selectedYearCode == null) emptyList()
        else uiState.bookListSubjects.filter {
            it.academicYear.equals(selectedYearCode, ignoreCase = true)
        }
    }

    val yearImages = remember(uiState.bookImages, selectedYearCode) {
        if (selectedYearCode == null) emptyList()
        else uiState.bookImages.filter {
            it.academicYear.equals(selectedYearCode, ignoreCase = true)
        }
    }

    val countFour = remember(yearSubjects) {
        yearSubjects.count { (it.credits.toDoubleOrNull() ?: 4.0) >= 4.0 }
    }
    val countThree = remember(yearSubjects) {
        yearSubjects.count { (it.credits.toDoubleOrNull() ?: 4.0) == 3.0 }
    }
    val countOther = remember(yearSubjects) {
        yearSubjects.count {
            val c = it.credits.toDoubleOrNull() ?: 4.0
            c < 4.0 && c != 3.0
        }
    }

    val filteredSubjects = remember(yearSubjects, searchQuery, creditFilterKey) {
        val q = searchQuery.trim().lowercase()
        yearSubjects.filter { item ->
            val creditNum = item.credits.toDoubleOrNull() ?: 4.0
            val creditMatches = when (creditFilterKey) {
                CreditFilterOption.FOUR.key -> creditNum >= 4.0
                CreditFilterOption.THREE.key -> creditNum == 3.0
                CreditFilterOption.OTHER.key -> creditNum < 4.0 && creditNum != 3.0
                else -> true
            }
            val queryMatches = q.isEmpty() ||
                item.subjectName.lowercase().contains(q) ||
                item.subjectCode.lowercase().contains(q) ||
                item.credits.lowercase().contains(q) ||
                item.marks.lowercase().contains(q)
            creditMatches && queryMatches
        }
    }

    val totalCreditsFormatted = remember(yearSubjects) {
        val sum = yearSubjects.sumOf { it.credits.toDoubleOrNull() ?: 0.0 }
        val text = if (sum % 1.0 == 0.0) sum.toInt().toString() else String.format(java.util.Locale.US, "%.1f", sum)
        AcademicScheduleLogic.toBengaliDigits(text)
    }

    val totalMarksFormatted = remember(yearSubjects) {
        val sum = yearSubjects.sumOf { it.marks.toIntOrNull() ?: 0 }
        AcademicScheduleLogic.toBengaliDigits(sum.toString())
    }

    previewBook?.let { book ->
        FullScreenImageViewerDialog(
            imageUrl = book.imageUrl,
            title = book.title,
            onDismiss = { previewBook = null },
            onDownload = {
                ExternalLinks.downloadFileUserInitiated(
                    context = context,
                    rawUrl = book.imageUrl,
                    title = book.title,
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
            titleEn = activeConfig?.let { "${it.titleEn} • Book List" } ?: "Book List",
            titleBn = activeConfig?.let { "${it.titleBn} বুক লিস্ট ও মান বণ্টন" } ?: "বইয়ের তালিকা ও মান বণ্টন",
            onBack = {
                if (selectedYearCode != null) {
                    selectedYearCode = null
                    searchQuery = ""
                    creditFilterKey = CreditFilterOption.ALL.key
                    activeSubTab = 0
                } else {
                    onBack()
                }
            },
            actions = {
                IconButton(
                    onClick = onSyncNow,
                    modifier = Modifier.testTag("books_sync_button")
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
                        onOpenInAppLink(
                            AppEndpoints.booksUrlForYear(selectedYearCode ?: "all"),
                            "বুক লিস্ট ও মান বণ্টন"
                        )
                    },
                    modifier = Modifier.testTag("books_website_button")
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
                    .testTag("books_year_selector_list"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                item(key = "books_landing_header") {
                    BooksPageIntroHeader(
                        title = "আপনার বর্ষ বা ডিগ্রী নির্বাচন করুন",
                        subtitle = "অনার্স ও মাস্টার্স কোর্সের সিলেবাস, বুক লিস্ট এবং নম্বর মূল্যায়ন পদ্ধতি।",
                        accentColor = NewsViolet,
                        iconTint = NewsViolet,
                        iconBg = NewsVioletTint
                    )
                }

                items(
                    items = BookYearConfigs,
                    key = { "year_card_${it.year.code}" }
                ) { config ->
                    val subjectCount = uiState.bookListSubjects.count {
                        it.academicYear.equals(config.year.code, ignoreCase = true)
                    }
                    val imageCount = uiState.bookImages.count {
                        it.academicYear.equals(config.year.code, ignoreCase = true)
                    }
                    YearSelectionCard(
                        config = config,
                        subjectCount = subjectCount,
                        imageCount = imageCount,
                        onClick = {
                            selectedYearCode = config.year.code
                            activeSubTab = 0
                            searchQuery = ""
                            creditFilterKey = CreditFilterOption.ALL.key
                        }
                    )
                }

                item(key = "books_landing_footer_space") {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        } else {
            val bookRows = remember(yearImages) { yearImages.chunked(2) }
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
                    .align(Alignment.CenterHorizontally)
                    .testTag("books_year_dashboard"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Compact top bar: Back to years + quick year switcher row
                item(key = "year_switcher_row") {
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
                                        creditFilterKey = CreditFilterOption.ALL.key
                                        activeSubTab = 0
                                    }
                                    .testTag("books_back_to_years_button")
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
                                    val shareText = "${activeConfig.titleEn} (${activeConfig.titleBn}) বুক লিস্ট, সিলেবাস ও মান বণ্টন দেখুন — সরকারি আজিজুল হক কলেজ, বগুড়া (পদার্থবিজ্ঞান বিভাগ)"
                                    ExternalLinks.shareContent(
                                        context = context,
                                        title = "${activeConfig.titleEn} বুক লিস্ট ও মান বণ্টন",
                                        body = shareText,
                                        url = AppEndpoints.booksUrlForYear(activeConfig.year.code)
                                    )
                                },
                                modifier = Modifier.testTag("books_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "শেয়ার করুন",
                                    tint = NewsViolet,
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
                            BookYearConfigs.forEach { cfg ->
                                val isSelected = cfg.year.code == activeConfig.year.code
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            selectedYearCode = cfg.year.code
                                            searchQuery = ""
                                            creditFilterKey = CreditFilterOption.ALL.key
                                        }
                                        .testTag("books_year_tab_${cfg.year.code}"),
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
                        }
                    }
                }

                // Compact 3-column summary row
                item(key = "stat_cards_row") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactBooksStatTile(
                            icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
                            iconTint = NewsViolet,
                            iconBg = NewsVioletTint,
                            borderColor = NewsViolet.copy(alpha = 0.28f),
                            value = "${AcademicScheduleLogic.toBengaliDigits(yearSubjects.size.toString())}টি",
                            label = "মোট বিষয়",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("books_stat_subjects")
                        )
                        CompactBooksStatTile(
                            icon = Icons.Rounded.WorkspacePremium,
                            iconTint = PracticalIndigo,
                            iconBg = PracticalIndigoTint,
                            borderColor = SlateBorder,
                            value = totalCreditsFormatted,
                            label = "ক্রেডিট ($totalMarksFormatted)",
                            modifier = Modifier
                                .weight(1.15f)
                                .testTag("books_stat_credits")
                        )
                        CompactBooksStatTile(
                            icon = Icons.Rounded.Image,
                            iconTint = AcademicTealDeep,
                            iconBg = AcademicTealTint,
                            borderColor = SlateBorder,
                            value = "${AcademicScheduleLogic.toBengaliDigits(yearImages.size.toString())}টি",
                            label = "বুক লিস্ট ছবি",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("books_stat_images")
                        )
                    }
                }

                // Compact dashboard controls card
                item(key = "dashboard_controls_card") {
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
                            // Sleek Segmented Toggle: Subject List | Book List
                            Surface(
                                shape = RoundedCornerShape(11.dp),
                                color = CardSurfaceTinted,
                                border = BorderStroke(0.8.dp, SlateBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(3.dp)) {
                                    val isSubjectTab = activeSubTab == 0
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(9.dp))
                                            .clickable { activeSubTab = 0 }
                                            .testTag("books_subtab_subjects"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(9.dp),
                                            color = if (isSubjectTab) CardSurface else Color.Transparent,
                                            shadowElevation = if (isSubjectTab) 1.dp else 0.dp,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(vertical = 8.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
                                                    contentDescription = null,
                                                    tint = if (isSubjectTab) NewsViolet else InkMuted,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Spacer(modifier = Modifier.width(5.dp))
                                                Text(
                                                    text = "সাবজেক্ট লিস্ট",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontFamily = AnekBanglaFont,
                                                        fontWeight = if (isSubjectTab) FontWeight.SemiBold else FontWeight.Medium,
                                                        fontSize = 12.sp
                                                    ),
                                                    color = if (isSubjectTab) NewsViolet else InkMuted
                                                )
                                            }
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(9.dp))
                                            .clickable { activeSubTab = 1 }
                                            .testTag("books_subtab_gallery"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(9.dp),
                                            color = if (!isSubjectTab) CardSurface else Color.Transparent,
                                            shadowElevation = if (!isSubjectTab) 1.dp else 0.dp,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(vertical = 8.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Image,
                                                    contentDescription = null,
                                                    tint = if (!isSubjectTab) NewsViolet else InkMuted,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Spacer(modifier = Modifier.width(5.dp))
                                                Text(
                                                    text = "বুক লিস্ট (${AcademicScheduleLogic.toBengaliDigits(yearImages.size.toString())})",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontFamily = AnekBanglaFont,
                                                        fontWeight = if (!isSubjectTab) FontWeight.SemiBold else FontWeight.Medium,
                                                        fontSize = 12.sp
                                                    ),
                                                    color = if (!isSubjectTab) NewsViolet else InkMuted
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (activeSubTab == 0) {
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
                                            if (searchQuery.isEmpty()) {
                                                Text(
                                                    text = "বিষয়ের নাম বা কোড খুঁজুন...",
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
                                                value = searchQuery,
                                                onValueChange = { searchQuery = it },
                                                singleLine = true,
                                                textStyle = MaterialTheme.typography.bodySmall.copy(
                                                    fontFamily = AnekBanglaFont,
                                                    fontSize = 13.sp,
                                                    color = InkPrimary
                                                ),
                                                cursorBrush = SolidColor(NewsViolet),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("books_subject_search_input")
                                            )
                                        }
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { searchQuery = "" }) {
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

                                val visibleCredits = buildList {
                                    add(CreditFilterOption.ALL)
                                    if (countFour > 0) add(CreditFilterOption.FOUR)
                                    if (countThree > 0) add(CreditFilterOption.THREE)
                                    if (countOther > 0) add(CreditFilterOption.OTHER)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    visibleCredits.forEach { opt ->
                                        val isSelected = creditFilterKey == opt.key
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(50))
                                                .clickable { creditFilterKey = opt.key }
                                                .testTag("books_credit_filter_${opt.key}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = if (isSelected) NewsViolet else CardSurfaceTinted,
                                                border = if (isSelected) null else BorderStroke(1.dp, SlateBorder)
                                            ) {
                                                Text(
                                                    text = opt.labelBn,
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

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "প্রদর্শিত: ${AcademicScheduleLogic.toBengaliDigits(filteredSubjects.size.toString())}টি বিষয়",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.5.sp
                                        ),
                                        color = NewsViolet
                                    )
                                    if (searchQuery.isNotBlank() || creditFilterKey != CreditFilterOption.ALL.key) {
                                        Text(
                                            text = "ফিল্টার মুছুন",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = AnekBanglaFont,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 11.sp
                                            ),
                                            color = InkMuted,
                                            modifier = Modifier
                                                .clickable {
                                                    searchQuery = ""
                                                    creditFilterKey = CreditFilterOption.ALL.key
                                                }
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (activeSubTab == 0) {
                    if (filteredSubjects.isEmpty()) {
                        item(key = "books_subjects_empty") {
                            EmptyAcademicStateCard(
                                icon = Icons.Rounded.LibraryBooks,
                                titleEn = "কোনো বিষয় পাওয়া যায়নি",
                                titleBn = "${activeConfig.titleBn}-এর জন্য সিঙ্ক করুন অথবা ওয়েবসাইট দেখুন",
                                actionLabel = "ওয়েবসাইটে দেখুন",
                                onActionClick = {
                                    onOpenInAppLink(
                                        AppEndpoints.booksUrlForYear(activeConfig.year.code),
                                        "${activeConfig.titleEn} বুক লিস্ট"
                                    )
                                }
                            )
                        }
                    } else {
                        itemsIndexed(
                            items = filteredSubjects,
                            key = { idx, item -> "subject_eval_${idx}_${item.id}" }
                        ) { idx, subject ->
                            SubjectEvaluationCard(
                                index = idx + 1,
                                subject = subject
                            )
                        }
                    }
                } else {
                    if (bookRows.isEmpty()) {
                        item(key = "books_gallery_empty") {
                            EmptyAcademicStateCard(
                                icon = Icons.Rounded.Image,
                                titleEn = "অফিশিয়াল বুক লিস্ট ছবি পাওয়া যায়নি",
                                titleBn = "ওয়েবসাইটে এই বর্ষের বুক লিস্ট দেখুন",
                                actionLabel = "বুক লিস্ট দেখুন",
                                onActionClick = {
                                    onOpenInAppLink(
                                        AppEndpoints.booksUrlForYear(activeConfig.year.code),
                                        "${activeConfig.titleEn} বুক লিস্ট"
                                    )
                                }
                            )
                        }
                    } else {
                        itemsIndexed(
                            items = bookRows,
                            key = { idx, pair -> "book_img_row_${idx}_${pair.first().id}" }
                        ) { _, pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                pair.forEach { book ->
                                    BookImageGridCard(
                                        book = book,
                                        onClick = { previewBook = book },
                                        onDownload = {
                                            ExternalLinks.downloadFileUserInitiated(
                                                context = context,
                                                rawUrl = book.imageUrl,
                                                title = book.title,
                                                mimeType = "image/jpeg"
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                item(key = "books_bottom_spacer") {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun BooksPageIntroHeader(
    title: String,
    subtitle: String,
    accentColor: Color,
    iconTint: Color,
    iconBg: Color
) {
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
                color = iconBg,
                border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.22f)),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.LibraryBooks,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bilingualText(title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.5.sp
                    ),
                    color = AcademicNavy
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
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
                        .background(Brush.horizontalGradient(listOf(accentColor, AcademicCyan)))
                )
            }
        }
    }
}

@Composable
private fun YearSelectionCard(
    config: YearCardThemeConfig,
    subjectCount: Int,
    imageCount: Int,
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
            .testTag("books_year_card_${config.year.code}")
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
                            letterSpacing = 0.5.sp,
                            fontWeight = FontWeight.Normal,
                            fontSize = 10.sp
                        ),
                        color = InkMuted
                    )
                    if (subjectCount > 0 || imageCount > 0) {
                        Text(
                            text = "• ${AcademicScheduleLogic.toBengaliDigits(subjectCount.toString())} বিষয় • ${AcademicScheduleLogic.toBengaliDigits(imageCount.toString())} ছবি",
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
private fun CompactBooksStatTile(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    borderColor: Color,
    value: String,
    label: String,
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
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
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
                    color = AcademicNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = bilingualText(label),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontSize = 9.8.sp
                    ),
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SubjectEvaluationCard(
    index: Int,
    subject: SubjectSyllabusItem
) {
    var expanded by rememberSaveable("eval_${subject.id}") { mutableStateOf(false) }
    val eval = remember(subject) { resolveSubjectEvaluationValues(subject) }
    val creditDisplay = subject.credits.ifBlank { "4" }
    val marksDisplay = subject.marks.ifBlank { "100" }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, if (expanded) NewsViolet.copy(alpha = 0.4f) else SlateBorder),
        shadowElevation = if (expanded) 2.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .testTag("book_subject_card_${subject.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = NewsVioletTint,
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
                            color = NewsViolet
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = PracticalIndigoTint
                        ) {
                            Text(
                                text = "$creditDisplay ক্রেডিট",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 10.5.sp
                                ),
                                color = PracticalIndigo,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = AcademicTealTint
                        ) {
                            Text(
                                text = "$marksDisplay নম্বর",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 10.5.sp
                                ),
                                color = AcademicTealDeep,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = bilingualText(subject.subjectName),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            lineHeight = 19.sp
                        ),
                        color = AcademicNavy
                    )
                }
                IconButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.testTag("book_subject_expand_${subject.id}")
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "সংক্ষিপ্ত করুন" else "বিস্তারিত দেখুন",
                        tint = NewsViolet,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = SlateBorder.copy(alpha = 0.7f))

                    // Final Exam Section (80%)
                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = Color(0xFFEEF2FF),
                        border = BorderStroke(0.8.dp, Color(0xFFC7D2FE)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = PracticalIndigo,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "ফাইনাল পরীক্ষা (৮০%)",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        ),
                                        color = PracticalIndigo
                                    )
                                }
                                Text(
                                    text = "${AcademicScheduleLogic.toBengaliDigits(eval.finalExamMarks)} নম্বর",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    color = AcademicNavy
                                )
                            }
                            Text(
                                text = "সময়কাল: ${eval.finalExamDuration}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 11.5.sp
                                ),
                                color = AcademicNavy
                            )
                            Text(
                                text = eval.finalExamQuestions,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 11.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Continuous Assessment Section (20%)
                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = SuccessEmeraldTint.copy(alpha = 0.65f),
                        border = BorderStroke(0.8.dp, Color(0xFFA7F3D0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.WorkspacePremium,
                                        contentDescription = null,
                                        tint = SuccessEmerald,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "ধারাবাহিক মূল্যায়ন (২০%)",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        ),
                                        color = AcademicTealDeep
                                    )
                                }
                                Text(
                                    text = "${AcademicScheduleLogic.toBengaliDigits(eval.continuousMarks)} নম্বর",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    color = AcademicNavy
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                ContinuousSubBox(
                                    label = "অ্যাসাইনমেন্ট",
                                    marks = AcademicScheduleLogic.toBengaliDigits(eval.assignmentMarks),
                                    modifier = Modifier.weight(1f)
                                )
                                ContinuousSubBox(
                                    label = "উপস্থিতি",
                                    marks = AcademicScheduleLogic.toBengaliDigits(eval.attendanceMarks),
                                    modifier = Modifier.weight(1f)
                                )
                                ContinuousSubBox(
                                    label = "ইনকোর্স",
                                    marks = AcademicScheduleLogic.toBengaliDigits(eval.incourseMarks),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Text(
                        text = "* প্রয়োজনে প্রতিটি প্রশ্নে সর্বোচ্চ ৩টি অংশে (ক, খ, গ)-এ বিভক্ত করা যেতে পারে।",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 10.5.sp
                        ),
                        color = InkMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun ContinuousSubBox(
    label: String,
    marks: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = CardSurface,
        border = BorderStroke(0.8.dp, Color(0xFFA7F3D0)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = marks,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp
                ),
                color = AcademicNavy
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

private fun resolveSubjectEvaluationValues(subject: SubjectSyllabusItem): SubjectEvaluationValues {
    val creditNum = subject.credits.toDoubleOrNull() ?: 4.0
    val defaults = when {
        creditNum >= 4.0 -> SubjectEvaluationValues(
            finalExamMarks = "80",
            finalExamDuration = "৪ ঘণ্টা",
            finalExamQuestions = "১২টি প্রশ্নের মধ্যে ৮টি প্রশ্নের উত্তর দিতে হবে (৮×১০=৮০)",
            continuousMarks = "20",
            assignmentMarks = "5",
            attendanceMarks = "5",
            incourseMarks = "10"
        )
        creditNum == 3.0 -> SubjectEvaluationValues(
            finalExamMarks = "60",
            finalExamDuration = "৩ ঘণ্টা",
            finalExamQuestions = "৯টি প্রশ্নের মধ্যে ৬টি প্রশ্নের উত্তর দিতে হবে (৬×১০=৬০)",
            continuousMarks = "15",
            assignmentMarks = "04",
            attendanceMarks = "03",
            incourseMarks = "08"
        )
        else -> SubjectEvaluationValues(
            finalExamMarks = "40",
            finalExamDuration = "২ ঘণ্টা",
            finalExamQuestions = "৬টি প্রশ্নের মধ্যে ৪টি প্রশ্নের উত্তর দিতে হবে (৪×১০=৪০)",
            continuousMarks = "10",
            assignmentMarks = "03",
            attendanceMarks = "02",
            incourseMarks = "05"
        )
    }
    return SubjectEvaluationValues(
        finalExamMarks = subject.finalExamMarks.trim().ifBlank { defaults.finalExamMarks },
        finalExamDuration = subject.finalExamDuration.trim().ifBlank { defaults.finalExamDuration },
        finalExamQuestions = subject.finalExamQuestions.trim().ifBlank { defaults.finalExamQuestions },
        continuousMarks = subject.continuousMarks.trim().ifBlank { defaults.continuousMarks },
        assignmentMarks = subject.assignmentMarks.trim().ifBlank { defaults.assignmentMarks },
        attendanceMarks = subject.attendanceMarks.trim().ifBlank { defaults.attendanceMarks },
        incourseMarks = subject.incourseMarks.trim().ifBlank { defaults.incourseMarks }
    )
}

@Composable
private fun BookImageGridCard(
    book: BookImageItem,
    onClick: () -> Unit,
    onDownload: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(13.dp),
        color = CardSurface,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = modifier.testTag("book_card_${book.id}")
    ) {
        Column {
            AsyncImage(
                model = ExternalLinks.normalizeDirectDownloadUrl(book.imageUrl) ?: book.imageUrl,
                contentDescription = book.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)
                    .clip(RoundedCornerShape(topStart = 13.dp, topEnd = 13.dp))
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 9.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bilingualText(book.title),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp
                        ),
                        color = AcademicNavy,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (book.yearGroupLabel.isNotBlank()) {
                        Text(
                            text = book.yearGroupLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = AcademicTealDeep,
                            maxLines = 1
                        )
                    }
                }
                IconButton(onClick = onDownload) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = stringResource(R.string.cd_download),
                        tint = AcademicTealDeep,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

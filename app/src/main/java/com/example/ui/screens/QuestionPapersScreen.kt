package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.data.remote.AppEndpoints
import com.example.domain.model.AcademicCalendarLogic
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.QuestionPaperItem
import com.example.domain.model.QuestionPaperSubjectItem
import com.example.domain.model.QuestionSessionItem
import com.example.ui.components.EmptyAcademicStateCard
import com.example.ui.components.MoreModuleTopBar
import com.example.ui.theme.AcademicCyan
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NavyAbyss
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

private val qpExamTabs = listOf(
    "incourse_1" to "১ম ইনকোর্স",
    "incourse_2" to "২য় ইনকোর্স",
    "test" to "টেস্ট",
    "final" to "ফাইনাল"
)

private val qpYearTabs = listOf(
    1 to "১ম বর্ষ",
    2 to "২য় বর্ষ",
    3 to "৩য় বর্ষ",
    4 to "৪র্থ বর্ষ"
)

private data class ResolvedQuestionRow(
    val subject: QuestionPaperSubjectItem,
    val paper: QuestionPaperItem?
)

/**
 * Full Supabase-synced Question Papers screen:
 * Level 1: Sessions directory (/questions)
 * Level 2: Year + Exam Type tabbed dashboard with sorting, exclusions, PDF preview/download,
 *          fullscreen zoomable/swipeable image viewer, and canonical share links.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuestionPapersScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onSyncNow: () -> Unit,
    onOpenAttachment: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedSessionId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedYear by rememberSaveable { mutableIntStateOf(1) }
    var selectedExamType by rememberSaveable { mutableStateOf("incourse_1") }
    var statusFilter by rememberSaveable { mutableStateOf("all") } // all | uploaded | pending
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var sessionSearch by rememberSaveable { mutableStateOf("") }
    var viewerState by remember { mutableStateOf<Pair<String, List<String>>?>(null) }

    val activeSession = remember(selectedSessionId, uiState.questionSessions) {
        uiState.questionSessions.firstOrNull { it.id == selectedSessionId }
    }

    BackHandler(enabled = selectedSessionId != null) {
        selectedSessionId = null
        searchQuery = ""
        statusFilter = "all"
    }

    viewerState?.let { (title, urls) ->
        QuestionImageGalleryViewerDialog(
            title = title,
            imageUrls = urls,
            onDismiss = { viewerState = null },
            onDownloadImage = { url, pageIdx ->
                ExternalLinks.downloadFileUserInitiated(
                    context = context,
                    rawUrl = url,
                    title = "${title}_পৃষ্ঠা_${pageIdx + 1}",
                    mimeType = "image/jpeg",
                    defaultExtension = "jpg"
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
            titleEn = activeSession?.sessionName ?: "Question Papers",
            titleBn = if (activeSession != null) "${activeSession.departmentName} • প্রশ্নপত্র" else "পূর্ববর্তী পরীক্ষার প্রশ্নপত্র",
            onBack = {
                if (selectedSessionId != null) {
                    selectedSessionId = null
                    searchQuery = ""
                    statusFilter = "all"
                } else {
                    onBack()
                }
            },
            actions = {
                IconButton(
                    onClick = onSyncNow,
                    modifier = Modifier.testTag("questions_sync_button")
                ) {
                    Icon(Icons.Rounded.Refresh, stringResource(R.string.cd_sync_now), tint = SkyHighlight, modifier = Modifier.size(20.dp))
                }
                val canonicalUrl = if (activeSession != null) {
                    AppEndpoints.questionExamUrl(activeSession.slug, selectedYear, selectedExamType)
                } else {
                    AppEndpoints.WEBSITE_QUESTIONS_URL
                }
                if (activeSession != null) {
                    IconButton(
                        onClick = {
                            ExternalLinks.shareContent(
                                context = context,
                                title = "${activeSession.sessionName} - প্রশ্নপত্র",
                                url = canonicalUrl
                            )
                        },
                        modifier = Modifier.testTag("questions_share_exam_button")
                    ) {
                        Icon(Icons.Rounded.Share, "শেয়ার করুন", tint = Color.White, modifier = Modifier.size(19.dp))
                    }
                }
                IconButton(
                    onClick = { onOpenAttachment(canonicalUrl, "প্রশ্নপত্র") },
                    modifier = Modifier.testTag("questions_website_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, "ওয়েবসাইট", tint = Color.White, modifier = Modifier.size(19.dp))
                }
            }
        )

        if (activeSession == null) {
            // Level 1: Sessions List
            val filteredSessions = remember(uiState.questionSessions, sessionSearch) {
                val q = sessionSearch.trim().lowercase()
                if (q.isEmpty()) uiState.questionSessions
                else uiState.questionSessions.filter {
                    it.sessionName.lowercase().contains(q) ||
                        it.slug.lowercase().contains(q) ||
                        it.description.lowercase().contains(q)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
                    .align(Alignment.CenterHorizontally)
                    .testTag("question_sessions_list"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                item(key = "qp_overview_stats") {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuestionStatTile(
                            label = "মোট সেশন",
                            value = "${AcademicScheduleLogic.toBengaliDigits(uiState.questionSessions.size.toString())} টি",
                            accent = AcademicCyan,
                            tint = Color(0xFFECFEFF),
                            modifier = Modifier.weight(1f)
                        )
                        QuestionStatTile(
                            label = "বর্ষ ও পরীক্ষা",
                            value = "৪ বর্ষ · ৪ পরীক্ষা",
                            accent = PracticalIndigo,
                            tint = PracticalIndigoTint,
                            modifier = Modifier.weight(1f)
                        )
                        QuestionStatTile(
                            label = "প্রিভিউ",
                            value = "ছবি ও PDF",
                            accent = NewsViolet,
                            tint = NewsVioletTint,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item(key = "qp_session_search") {
                    QuestionSearchBar(
                        query = sessionSearch,
                        onQueryChange = { sessionSearch = it },
                        placeholder = "সেশন খুঁজুন (যেমন: 24-25)...",
                        testTag = "questions_session_search_input"
                    )
                }

                if (filteredSessions.isEmpty()) {
                    item(key = "qp_sessions_empty") {
                        EmptyAcademicStateCard(
                            icon = Icons.Rounded.Quiz,
                            titleEn = "কোনো প্রশ্নপত্র সেশন পাওয়া যায়নি",
                            titleBn = "সিঙ্ক বাটনে চাপ দিন অথবা মূল ওয়েবসাইটে দেখুন",
                            actionLabel = "ওয়েবসাইটে দেখুন",
                            onActionClick = { onOpenAttachment(AppEndpoints.WEBSITE_QUESTIONS_URL, "প্রশ্নপত্র") }
                        )
                    }
                } else {
                    itemsIndexed(filteredSessions, key = { idx, s -> "qp_session_${idx}_${s.id}" }) { _, session ->
                        SessionCard(
                            session = session,
                            paperCount = uiState.questionPapers.count { it.sessionId == session.id && it.hasContent },
                            onClick = { selectedSessionId = session.id }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(10.dp)) }
            }
        } else {
            // Level 2: Session Detail Dashboard (Year + Exam Tabs + Subjects & Papers)
            val fallbackSubjects = remember(uiState.questionPaperSubjects, uiState.bookListSubjects) {
                if (uiState.questionPaperSubjects.isNotEmpty()) {
                    uiState.questionPaperSubjects
                } else {
                    uiState.bookListSubjects
                        .filter { it.yearNumber in 1..4 }
                        .map {
                            QuestionPaperSubjectItem(
                                id = it.id,
                                subjectName = it.subjectName,
                                subjectCode = it.subjectCode,
                                year = it.yearNumber,
                                yearGroup = it.yearGroupLabel,
                                marks = it.marks,
                                credits = it.credits
                            )
                        }
                }
            }

            val resolvedRows = remember(
                activeSession,
                selectedYear,
                selectedExamType,
                fallbackSubjects,
                uiState.questionPapers,
                uiState.questionExcludedSubjects
            ) {
                val matchingPapers = uiState.questionPapers.filter {
                    it.sessionId == activeSession.id &&
                        it.year == selectedYear &&
                        it.examType == selectedExamType
                }
                val excludedForExam = uiState.questionExcludedSubjects.filter { ex ->
                    (ex.sessionId == activeSession.id || ex.sessionSlug.equals(activeSession.slug, ignoreCase = true)) &&
                        ex.year == selectedYear &&
                        ex.examType == selectedExamType
                }

                val yearSubjects = fallbackSubjects.filter { it.year == selectedYear }
                val usedPaperIds = mutableSetOf<String>()

                val rowsFromSubjects = yearSubjects.mapNotNull { sub ->
                    val matchedPaper = matchingPapers.firstOrNull { p ->
                        p.subjectCode.isNotBlank() && p.subjectCode.equals(sub.subjectCode, ignoreCase = true)
                    } ?: matchingPapers.firstOrNull { p ->
                        p.subjectId.isNotBlank() && p.subjectId == sub.id
                    }
                    if (matchedPaper != null) usedPaperIds += matchedPaper.id

                    val isExcluded = excludedForExam.any { ex ->
                        (ex.subjectCode.isNotBlank() && ex.subjectCode.equals(sub.subjectCode, ignoreCase = true)) ||
                            (ex.subjectId.isNotBlank() && ex.subjectId == sub.id)
                    }
                    // Website rule: hide excluded subject ONLY when no paper content exists
                    if (isExcluded && matchedPaper?.hasContent != true) null
                    else ResolvedQuestionRow(sub, matchedPaper)
                }

                val orphanPaperRows = matchingPapers
                    .filter { it.id !in usedPaperIds }
                    .map { p ->
                        ResolvedQuestionRow(
                            subject = QuestionPaperSubjectItem(
                                id = p.subjectId.ifBlank { p.id },
                                subjectName = p.subjectName.ifBlank { "বিষয়" },
                                subjectCode = p.subjectCode,
                                year = p.year
                            ),
                            paper = p
                        )
                    }

                val combined = rowsFromSubjects + orphanPaperRows
                // Website sorting: (1) exam_date asc, (2) uploaded without exam_date, (3) pending by subject_code asc
                combined.sortedWith(
                    compareBy<ResolvedQuestionRow>(
                        { row ->
                            val hasDate = row.paper?.examDate?.isNotBlank() == true
                            val hasContent = row.paper?.hasContent == true
                            when {
                                hasDate -> 0
                                hasContent -> 1
                                else -> 2
                            }
                        },
                        { row -> row.paper?.examDate.orEmpty().ifBlank { "9999-12-31" } },
                        { row -> row.subject.subjectCode.lowercase() }
                    )
                )
            }

            val uploadedCount = remember(resolvedRows) { resolvedRows.count { it.paper?.hasContent == true } }
            val pendingCount = (resolvedRows.size - uploadedCount).coerceAtLeast(0)

            val filteredRows = remember(resolvedRows, statusFilter, searchQuery) {
                val q = searchQuery.trim().lowercase()
                resolvedRows.filter { row ->
                    val hasContent = row.paper?.hasContent == true
                    val matchesStatus = when (statusFilter) {
                        "uploaded" -> hasContent
                        "pending" -> !hasContent
                        else -> true
                    }
                    val matchesQuery = q.isEmpty() ||
                        row.subject.subjectName.lowercase().contains(q) ||
                        row.subject.subjectCode.lowercase().contains(q)
                    matchesStatus && matchesQuery
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
                    .align(Alignment.CenterHorizontally)
                    .testTag("question_session_detail_list"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                // Year selector tabs
                item(key = "qp_year_tabs") {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        qpYearTabs.forEach { (yearNum, label) ->
                            val selected = selectedYear == yearNum
                            Surface(
                                onClick = { selectedYear = yearNum },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) AcademicNavy else CardSurface,
                                border = BorderStroke(1.dp, if (selected) AcademicNavy else SlateBorder),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("qp_year_tab_$yearNum")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        ),
                                        color = if (selected) Color.White else InkPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // Exam type tabs
                item(key = "qp_exam_tabs") {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        qpExamTabs.forEach { (examType, label) ->
                            val selected = selectedExamType == examType
                            Surface(
                                onClick = { selectedExamType = examType },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) AcademicTealDeep else CardSurface,
                                border = BorderStroke(1.dp, if (selected) AcademicTealDeep else SlateBorder),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("qp_exam_tab_$examType")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(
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

                // Clickable summary stats bar (filters status)
                item(key = "qp_stats_filter") {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ClickableStatFilter(
                            label = "মোট বিষয়",
                            value = AcademicScheduleLogic.toBengaliDigits(resolvedRows.size.toString()),
                            selected = statusFilter == "all",
                            accent = AcademicCyan,
                            tint = Color(0xFFECFEFF),
                            onClick = { statusFilter = "all" },
                            modifier = Modifier.weight(1f)
                        )
                        ClickableStatFilter(
                            label = "যুক্ত আছে",
                            value = AcademicScheduleLogic.toBengaliDigits(uploadedCount.toString()),
                            selected = statusFilter == "uploaded",
                            accent = SuccessEmerald,
                            tint = SuccessEmeraldTint,
                            onClick = { statusFilter = "uploaded" },
                            modifier = Modifier.weight(1f)
                        )
                        ClickableStatFilter(
                            label = "অপেক্ষমাণ",
                            value = AcademicScheduleLogic.toBengaliDigits(pendingCount.toString()),
                            selected = statusFilter == "pending",
                            accent = AmberWarm,
                            tint = Color(0xFFFFF7ED),
                            onClick = { statusFilter = "pending" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item(key = "qp_subject_search") {
                    QuestionSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "বিষয়ের নাম বা কোড খুঁজুন...",
                        testTag = "questions_subject_search_input"
                    )
                }

                if (filteredRows.isEmpty()) {
                    item(key = "qp_rows_empty") {
                        EmptyAcademicStateCard(
                            icon = Icons.Rounded.FolderOpen,
                            titleEn = "কোনো প্রশ্নপত্র পাওয়া যায়নি",
                            titleBn = "এই বর্ষ ও পরীক্ষার জন্য এখনো প্রশ্ন যুক্ত হয়নি অথবা সিঙ্ক করুন।",
                            actionLabel = "ওয়েবসাইটে দেখুন",
                            onActionClick = {
                                onOpenAttachment(
                                    AppEndpoints.questionExamUrl(activeSession.slug, selectedYear, selectedExamType),
                                    "প্রশ্নপত্র"
                                )
                            }
                        )
                    }
                } else {
                    itemsIndexed(
                        items = filteredRows,
                        key = { idx, row -> "qp_row_${idx}_${row.subject.id}_${row.paper?.id.orEmpty()}" }
                    ) { _, row ->
                        QuestionSubjectCard(
                            row = row,
                            sessionSlug = activeSession.slug,
                            year = selectedYear,
                            examType = selectedExamType,
                            onPreviewImages = { title, urls ->
                                viewerState = title to urls
                            },
                            onOpenPdf = { url, title ->
                                onOpenAttachment(url, title)
                            },
                            onDownloadPdf = { url, title ->
                                ExternalLinks.downloadFileUserInitiated(
                                    context = context,
                                    rawUrl = url,
                                    title = "$title-question",
                                    mimeType = "application/pdf",
                                    defaultExtension = "pdf"
                                )
                            },
                            onShareSubject = { shareUrl, title ->
                                ExternalLinks.shareContent(context, title = title, url = shareUrl)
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
private fun SessionCard(
    session: QuestionSessionItem,
    paperCount: Int,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(15.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qp_session_card_${session.slug}")
    ) {
        Column {
            if (session.coverImageUrl.isNotBlank()) {
                SubcomposeAsyncImage(
                    model = session.coverImageUrl,
                    contentDescription = session.sessionName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2.2f)
                        .clip(RoundedCornerShape(topStart = 15.dp, topEnd = 15.dp))
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFECFEFF),
                    border = BorderStroke(0.8.dp, AcademicCyan.copy(alpha = 0.25f)),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Quiz, null, tint = AcademicCyan, modifier = Modifier.size(22.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = bilingualText(session.sessionName),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp
                        ),
                        color = AcademicNavy
                    )
                    Text(
                        text = bilingualText(session.departmentName),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 11.sp
                        ),
                        color = AcademicTealDeep
                    )
                    if (session.description.isNotBlank()) {
                        Text(
                            text = bilingualText(session.description),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 11.sp
                            ),
                            color = InkMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (paperCount > 0) SuccessEmeraldTint else AcademicTealTint
                ) {
                    Text(
                        text = if (paperCount > 0) "${AcademicScheduleLogic.toBengaliDigits(paperCount.toString())} টি" else "খুলুন",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.5.sp
                        ),
                        color = if (paperCount > 0) SuccessEmerald else AcademicTealDeep,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestionSubjectCard(
    row: ResolvedQuestionRow,
    sessionSlug: String,
    year: Int,
    examType: String,
    onPreviewImages: (String, List<String>) -> Unit,
    onOpenPdf: (String, String) -> Unit,
    onDownloadPdf: (String, String) -> Unit,
    onShareSubject: (String, String) -> Unit
) {
    val paper = row.paper
    val hasImages = paper?.imageUrls?.isNotEmpty() == true
    val hasPdf = paper?.pdfUrl?.isNotBlank() == true
    val isUploaded = hasImages || hasPdf
    val parsedDate = remember(paper?.examDate) {
        AcademicCalendarLogic.normalizeToLocalDate(paper?.examDate)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isUploaded) SuccessEmerald.copy(alpha = 0.28f) else SlateBorder
        ),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qp_subject_card_${row.subject.subjectCode.ifBlank { row.subject.id }}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (row.subject.subjectCode.isNotBlank()) {
                    Surface(shape = RoundedCornerShape(6.dp), color = PracticalIndigoTint) {
                        Text(
                            text = row.subject.subjectCode,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono, fontSize = 10.sp),
                            color = PracticalIndigo,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = if (isUploaded) SuccessEmeraldTint else Color(0xFFFFF7ED)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = if (isUploaded) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (isUploaded) SuccessEmerald else AmberWarm,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (isUploaded) "যুক্ত আছে" else "অপেক্ষমাণ",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont, fontWeight = FontWeight.Medium, fontSize = 10.sp),
                            color = if (isUploaded) SuccessEmerald else AmberWarm
                        )
                    }
                }
            }

            Text(
                text = bilingualText(row.subject.subjectName),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                color = AcademicNavy
            )

            if (parsedDate != null) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(Icons.Rounded.CalendarMonth, null, tint = AcademicTealDeep, modifier = Modifier.size(13.dp))
                    Text(
                        text = AcademicCalendarLogic.formatFullDateWithWeekdayBn(parsedDate),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont, fontSize = 11.sp),
                        color = InkMuted
                    )
                }
            }

            if (isUploaded) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (hasImages) {
                        val urls = paper!!.imageUrls
                        Surface(
                            onClick = { onPreviewImages(row.subject.subjectName, urls) },
                            shape = RoundedCornerShape(10.dp),
                            color = AcademicTealTint,
                            border = BorderStroke(0.8.dp, AcademicTealDeep.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Rounded.Image, null, tint = AcademicTealDeep, modifier = Modifier.size(15.dp))
                                Text(
                                    text = "ছবি (${AcademicScheduleLogic.toBengaliDigits(urls.size.toString())})",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont, fontWeight = FontWeight.Medium, fontSize = 11.5.sp),
                                    color = AcademicNavy
                                )
                            }
                        }
                    }

                    if (hasPdf) {
                        val pdfUrl = paper!!.pdfUrl
                        Surface(
                            onClick = { onOpenPdf(pdfUrl, row.subject.subjectName) },
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFFEE2E2),
                            border = BorderStroke(0.8.dp, Color(0xFFFECACA)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Rounded.Visibility, null, tint = Color(0xFFDC2626), modifier = Modifier.size(15.dp))
                                Text(
                                    text = "PDF দেখুন",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont, fontWeight = FontWeight.Medium, fontSize = 11.5.sp),
                                    color = Color(0xFF991B1B)
                                )
                            }
                        }
                        Surface(
                            onClick = { onDownloadPdf(pdfUrl, row.subject.subjectName) },
                            shape = RoundedCornerShape(10.dp),
                            color = CardSurface,
                            border = BorderStroke(0.8.dp, SlateBorder),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Download, null, tint = AcademicNavy, modifier = Modifier.size(15.dp))
                                Text(
                                    text = "ডাউনলোড",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont, fontSize = 11.sp),
                                    color = AcademicNavy
                                )
                            }
                        }
                    }

                    val shareUrl = AppEndpoints.questionSubjectShareUrl(
                        sessionSlug = sessionSlug,
                        year = year,
                        examType = examType,
                        subjectIdOrCode = row.subject.id.ifBlank { row.subject.subjectCode }
                    )
                    IconButton(
                        onClick = { onShareSubject(shareUrl, "${row.subject.subjectName} - প্রশ্নপত্র") },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Share, "শেয়ার করুন", tint = AcademicCyan, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

/**
 * Fullscreen swipeable & zoomable image gallery viewer matching QuestionImageViewerModal.tsx:
 * - Swipe left/right between pages
 * - Zoom 0.5x to 4.0x (buttons step 0.25 + pinch gesture)
 * - Reset zoom button
 * - Bengali page counter (১/৩)
 * - Direct Download button
 */
@Composable
private fun QuestionImageGalleryViewerDialog(
    title: String,
    imageUrls: List<String>,
    onDismiss: () -> Unit,
    onDownloadImage: (String, Int) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { imageUrls.size.coerceAtLeast(1) })
    var scale by remember { mutableFloatStateOf(1f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NavyAbyss)
                .testTag("question_image_gallery_viewer")
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, _, zoom, _ ->
                            scale = (scale * zoom).coerceIn(0.5f, 4.0f)
                        }
                    }
            ) { page ->
                val url = imageUrls.getOrElse(page) { "" }
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    SubcomposeAsyncImage(
                        model = url,
                        contentDescription = "$title - Page ${page + 1}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(scaleX = scale, scaleY = scale),
                        loading = {
                            CircularProgressIndicator(color = AcademicTeal)
                        }
                    )
                }
            }

            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(Color.Black.copy(alpha = 0.62f))
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, "বন্ধ করুন", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bilingualText(title),
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = AnekBanglaFont, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val pageCounter = AcademicScheduleLogic.toBengaliDigits("${pagerState.currentPage + 1}/${imageUrls.size}")
                    Text(
                        text = "পৃষ্ঠা $pageCounter",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont, fontSize = 11.sp),
                        color = SkyHighlight
                    )
                }
                IconButton(
                    onClick = {
                        val currentUrl = imageUrls.getOrNull(pagerState.currentPage) ?: return@IconButton
                        onDownloadImage(currentUrl, pagerState.currentPage)
                    }
                ) {
                    Icon(Icons.Rounded.Download, "ডাউনলোড", tint = Color.White)
                }
            }

            // Bottom Zoom Controls (0.5x – 4.0x, step 0.25)
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    IconButton(onClick = { scale = (scale - 0.25f).coerceIn(0.5f, 4.0f) }) {
                        Icon(Icons.Rounded.Remove, "জুম আউট", tint = Color.White)
                    }
                    Text(
                        text = "${(scale * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono, fontSize = 12.sp),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                    IconButton(onClick = { scale = (scale + 0.25f).coerceIn(0.5f, 4.0f) }) {
                        Icon(Icons.Rounded.Add, "জুম ইন", tint = Color.White)
                    }
                    IconButton(onClick = { scale = 1f }) {
                        Icon(Icons.Rounded.RestartAlt, "রিসেট জুম", tint = SkyHighlight)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestionStatTile(
    label: String,
    value: String,
    accent: Color,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = AnekBanglaFont, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont, fontSize = 10.sp),
                color = InkMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ClickableStatFilter(
    label: String,
    value: String,
    selected: Boolean,
    accent: Color,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) tint else CardSurface,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) accent else SlateBorder),
        modifier = modifier
            .heightIn(min = 48.dp)
            .minimumInteractiveComponentSize()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = AnekBanglaFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                color = if (selected) accent else AcademicNavy
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont, fontSize = 10.sp),
                color = if (selected) accent else InkMuted
            )
        }
    }
}

@Composable
private fun QuestionSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    testTag: String
) {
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
            Icon(Icons.Rounded.Search, null, tint = AcademicCyan, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont, fontSize = 12.sp),
                        color = InkMuted
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont, fontSize = 12.sp, color = InkPrimary),
                    cursorBrush = SolidColor(AcademicCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(testTag)
                )
            }
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Rounded.Clear, "Clear", tint = InkMuted, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

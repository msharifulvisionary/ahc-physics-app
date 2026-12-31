package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.remote.AppEndpoints
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.ExamGalleryItem
import com.example.domain.model.ExamGroup
import com.example.domain.model.ExamSubjectItem
import com.example.ui.components.BilingualSectionHeader
import com.example.ui.components.EmptyAcademicStateCard
import com.example.ui.components.ExamCountdownCard
import com.example.ui.components.FullScreenImageViewerDialog
import com.example.ui.components.MoreModuleTopBar
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicNavyTint
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.AmberWarmTint
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceTinted
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NewsViolet
import com.example.ui.theme.NewsVioletTint
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCanvas
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessEmeraldTint
import com.example.ui.theme.bilingualText
import com.example.ui.viewmodel.AppUiState
import com.example.util.ExamExportUtils
import com.example.util.ExamSubjectStatus
import com.example.util.ExternalLinks
import kotlinx.coroutines.launch

private val RoseDeep = Color(0xFFBE185D)
private val RosePrimary = Color(0xFFEC4899)
private val RoseTint = Color(0xFFFDF2F8)
private val OrangeAccent = Color(0xFFF97316)
private val OrangeTint = Color(0xFFFFF7ED)
private val BlueAccent = Color(0xFF2563EB)
private val BlueTint = Color(0xFFEFF6FF)

@Composable
fun ExamRoutineScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onSyncNow: () -> Unit,
    onOpenInAppLink: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var selectedExamId by rememberSaveable { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var previewImage by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showDiagramDialog by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }

    val showScrollTop by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 1 }
    }

    val visibleExams = remember(uiState.examGroups) {
        uiState.examGroups.filter { !it.status.equals("private", ignoreCase = true) }
    }

    val filteredExams = remember(visibleExams, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) visibleExams
        else visibleExams.filter {
            it.examName.lowercase().contains(q) ||
                it.description.lowercase().contains(q) ||
                it.slug.lowercase().contains(q)
        }
    }

    val selectedExam = remember(visibleExams, selectedExamId) {
        selectedExamId?.let { id -> visibleExams.firstOrNull { it.id == id } }
    }

    val selectedExamSubjects = remember(uiState.examSubjects, selectedExam) {
        if (selectedExam == null) emptyList()
        else uiState.examSubjects
            .filter { it.examId == selectedExam.id }
            .sortedWith(compareBy<ExamSubjectItem> { it.displayOrder }.thenBy { it.examDate })
    }

    val selectedExamGallery = remember(uiState.examGallery, selectedExam) {
        if (selectedExam == null) emptyList()
        else uiState.examGallery.filter { it.examId == selectedExam.id }
    }

    BackHandler(enabled = selectedExam != null || showDiagramDialog || showQrDialog || previewImage != null) {
        when {
            previewImage != null -> previewImage = null
            showQrDialog -> showQrDialog = false
            showDiagramDialog -> showDiagramDialog = false
            selectedExam != null -> selectedExamId = null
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

    if (showDiagramDialog && selectedExam != null) {
        ExamDiagramDialog(
            exam = selectedExam,
            subjects = selectedExamSubjects,
            onDismiss = { showDiagramDialog = false }
        )
    }

    if (showQrDialog && selectedExam != null) {
        val shareUrl = AppEndpoints.examDetailUrl(selectedExam.slug)
        ExamQrCodeDialog(
            examName = selectedExam.examName,
            examUrl = shareUrl,
            onDismiss = { showQrDialog = false },
            onOpenWebsite = {
                showQrDialog = false
                onOpenInAppLink(shareUrl, selectedExam.examName)
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateCanvas)
    ) {
        // No top bar right action buttons per user instruction
        MoreModuleTopBar(
            titleEn = selectedExam?.examName ?: "Exam Routine",
            titleBn = if (selectedExam != null) "পরীক্ষার সময়সূচী ও সিলেবাস" else "পরীক্ষার রুটিনসমূহ",
            onBack = {
                if (selectedExam != null) {
                    selectedExamId = null
                } else {
                    onBack()
                }
            },
            actions = {}
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            if (selectedExam == null) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 840.dp)
                        .align(Alignment.TopCenter)
                        .testTag("exam_list_column"),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "exam_list_hero") {
                        ExamListHeroBanner(
                            searchQuery = searchQuery,
                            onSearchChange = { searchQuery = it }
                        )
                    }

                    uiState.upcomingExamCountdown?.let { countdown ->
                        item(key = "exam_list_countdown") {
                            Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                                ExamCountdownCard(countdown = countdown)
                            }
                        }
                    }

                    if (filteredExams.isEmpty()) {
                        if (visibleExams.isEmpty() && uiState.examSubjects.isNotEmpty()) {
                            itemsIndexed(
                                items = uiState.examSubjects,
                                key = { idx, item -> "ungrouped_subj_${idx}_${item.id}" }
                            ) { _, subject ->
                                Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                                    ExamSubjectRoutineCard(subject = subject)
                                }
                            }
                        } else {
                            item(key = "exam_list_empty") {
                                Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                                    EmptyAcademicStateCard(
                                        icon = Icons.Rounded.EventNote,
                                        titleEn = "কোনো পরীক্ষার রুটিন পাওয়া যায়নি",
                                        titleBn = "সিঙ্ক করুন অথবা ওয়েবসাইট দেখুন",
                                        actionLabel = "পরীক্ষার পোর্টাল দেখুন",
                                        onActionClick = {
                                            onOpenInAppLink(AppEndpoints.WEBSITE_EXAM_ROUTINE_URL, "পরীক্ষার রুটিন")
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = filteredExams,
                            key = { idx, item -> "exam_group_${idx}_${item.id}" }
                        ) { _, exam ->
                            val examSubjects = remember(uiState.examSubjects, exam.id) {
                                uiState.examSubjects.filter { it.examId == exam.id }
                            }
                            Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                                ExamGroupOverviewCard(
                                    exam = exam,
                                    subjects = examSubjects,
                                    onOpenExam = {
                                        selectedExamId = exam.id
                                        scope.launch { listState.scrollToItem(0) }
                                    },
                                    onPreviewBanner = {
                                        if (exam.imageUrl.isNotBlank()) {
                                            previewImage = exam.imageUrl to exam.examName
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            } else {
                // Clean, simplified Exam Detail Dashboard
                val nonMajorCount = remember(selectedExamSubjects) {
                    selectedExamSubjects.count { it.subjectType.contains("non", ignoreCase = true) }
                }
                val majorCount = selectedExamSubjects.size - nonMajorCount

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 840.dp)
                        .align(Alignment.TopCenter)
                        .testTag("exam_detail_column"),
                    contentPadding = PaddingValues(bottom = 72.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "exam_detail_hero_stats") {
                        ExamDetailHeroWithStats(
                            exam = selectedExam,
                            totalCount = selectedExamSubjects.size,
                            majorCount = majorCount,
                            nonMajorCount = nonMajorCount,
                            onBackToAll = { selectedExamId = null }
                        )
                    }

                    // Keep only Diagram View & QR View buttons (no downloads, no add-all calendar!)
                    item(key = "exam_action_buttons_row") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GradientActionButton(
                                icon = Icons.Rounded.AccountTree,
                                label = "রুটিন ডায়াগ্রাম",
                                colors = listOf(Color(0xFF9333EA), Color(0xFFEC4899)),
                                onClick = { showDiagramDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("exam_diagram_button")
                            )
                            GradientActionButton(
                                icon = Icons.Rounded.QrCode2,
                                label = "QR কোড দেখুন",
                                colors = listOf(Color(0xFFF59E0B), Color(0xFFEA580C)),
                                onClick = { showQrDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("exam_qr_button")
                            )
                        }
                    }

                    // NOTE: Official notice / cover image inside Exam Detail intentionally removed per user request.

                    if (selectedExamSubjects.isEmpty()) {
                        item(key = "exam_subjects_empty") {
                            Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                                EmptyAcademicStateCard(
                                    icon = Icons.Rounded.EventNote,
                                    titleEn = "এই পরীক্ষার বিষয়সমূহ এখনো যুক্ত হয়নি",
                                    titleBn = "ওয়েবসাইটে বিস্তারিত দেখুন",
                                    actionLabel = "ওয়েবসাইটে দেখুন",
                                    onActionClick = {
                                        onOpenInAppLink(
                                            AppEndpoints.examDetailUrl(selectedExam.slug),
                                            selectedExam.examName
                                        )
                                    }
                                )
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = selectedExamSubjects,
                            key = { idx, sub -> "exam_detail_subj_${idx}_${sub.id}" }
                        ) { _, subject ->
                            Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                                ExamSubjectRoutineCard(subject = subject)
                            }
                        }
                    }

                    // Clean Exam Gallery Showcase
                    if (selectedExamGallery.isNotEmpty()) {
                        item(key = "exam_detail_gallery_header") {
                            Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)) {
                                BilingualSectionHeader(
                                    titleEn = "পরীক্ষার গ্যালারি",
                                    titleBn = "সংশ্লিষ্ট ছবি ও গ্যালারি"
                                )
                            }
                        }
                        item(key = "exam_detail_gallery_row") {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                itemsIndexed(
                                    items = selectedExamGallery,
                                    key = { idx, item -> "exam_gallery_${idx}_${item.id}" }
                                ) { _, photo ->
                                    ExamGalleryCard(
                                        item = photo,
                                        onClick = {
                                            if (photo.imageUrl.isNotBlank()) {
                                                previewImage = photo.imageUrl to photo.title.ifBlank { "পরীক্ষার ছবি" }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(14.dp)
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = showScrollTop,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        onClick = { scope.launch { listState.animateScrollToItem(0) } },
                        shape = RoundedCornerShape(50),
                        color = RoseDeep,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("exam_scroll_to_top")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = "উপরে",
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
private fun ExamListHeroBanner(
    searchQuery: String,
    onSearchChange: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF9D174D), RoseDeep, RosePrimary)
                )
            )
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.EventNote,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(9.dp))
                Column {
                    Text(
                        text = "পরীক্ষার রুটিনসমূহ",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.5.sp
                        ),
                        color = Color.White
                    )
                    Text(
                        text = "পদার্থবিজ্ঞান বিভাগ • সরকারি আজিজুল হক কলেজ",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 11.sp
                        ),
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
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
                        tint = RoseDeep,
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
                                text = "পরীক্ষা বা রুটিন খুঁজুন...",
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
                            onValueChange = onSearchChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 13.sp,
                                color = InkPrimary
                            ),
                            cursorBrush = SolidColor(RoseDeep),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("exam_search_input")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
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
        }
    }
}

@Composable
private fun ExamGroupOverviewCard(
    exam: ExamGroup,
    subjects: List<ExamSubjectItem>,
    onOpenExam: () -> Unit,
    onPreviewBanner: () -> Unit
) {
    val isCompleted = remember(subjects) { ExamExportUtils.isEntireExamCompleted(subjects) }

    Surface(
        onClick = onOpenExam,
        shape = RoundedCornerShape(15.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exam_group_card_${exam.id}")
    ) {
        Column {
            if (exam.imageUrl.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clickable { onPreviewBanner() }
                ) {
                    AsyncImage(
                        model = ExternalLinks.normalizeDirectDownloadUrl(exam.imageUrl) ?: exam.imageUrl,
                        contentDescription = exam.examName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isCompleted) SuccessEmeraldTint else RoseTint,
                        border = BorderStroke(
                            0.8.dp,
                            if (isCompleted) SuccessEmerald.copy(alpha = 0.35f) else RosePrimary.copy(alpha = 0.3f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = if (isCompleted) SuccessEmerald else RoseDeep,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isCompleted) "পরীক্ষা শেষ" else "চলমান",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 10.5.sp
                                ),
                                color = if (isCompleted) SuccessEmerald else RoseDeep
                            )
                        }
                    }

                    if (subjects.isNotEmpty()) {
                        Text(
                            text = "${AcademicScheduleLogic.toBengaliDigits(subjects.size.toString())}টি বিষয়",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.5.sp
                            ),
                            color = AcademicNavy
                        )
                    }
                }

                Text(
                    text = bilingualText(exam.examName),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        lineHeight = 21.sp
                    ),
                    color = AcademicNavy
                )

                if (exam.description.isNotBlank()) {
                    Text(
                        text = bilingualText(exam.description),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        ),
                        color = InkMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenExam)
                            .testTag("exam_open_detail_${exam.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = RoseDeep
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "বিস্তারিত দেখুন",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp
                                    ),
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamDetailHeroWithStats(
    exam: ExamGroup,
    totalCount: Int,
    majorCount: Int,
    nonMajorCount: Int,
    onBackToAll: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF9D174D), RoseDeep, RosePrimary)
                )
            )
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(9.dp))
                    .clickable(onClick = onBackToAll)
                    .testTag("exam_back_to_all_button")
            ) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = Color.White.copy(alpha = 0.2f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "সকল পরীক্ষার রুটিন",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.5.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }

            Text(
                text = bilingualText(exam.examName),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    lineHeight = 23.sp
                ),
                color = Color.White
            )
            if (exam.description.isNotBlank()) {
                Text(
                    text = bilingualText(exam.description),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    ),
                    color = Color.White.copy(alpha = 0.9f)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExamSummaryMiniStatCard(
                    count = totalCount,
                    label = "মোট বিষয়",
                    accentColor = BlueAccent,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("exam_stat_total")
                )
                ExamSummaryMiniStatCard(
                    count = majorCount,
                    label = "মেজর",
                    accentColor = NewsViolet,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("exam_stat_major")
                )
                ExamSummaryMiniStatCard(
                    count = nonMajorCount,
                    label = "নন-মেজর",
                    accentColor = OrangeAccent,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("exam_stat_non_major")
                )
            }
        }
    }
}

@Composable
private fun ExamSummaryMiniStatCard(
    count: Int,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CardSurface,
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 9.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = AcademicScheduleLogic.toBengaliDigits(count.toString()),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    ),
                    color = AcademicNavy
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.5.sp
                    ),
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(accentColor)
            )
        }
    }
}

@Composable
private fun GradientActionButton(
    icon: ImageVector,
    label: String,
    colors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 2.dp,
        color = Color.Transparent,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.horizontalGradient(colors))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.5.sp
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExamSubjectRoutineCard(
    subject: ExamSubjectItem
) {
    var expanded by rememberSaveable("exam_sub_${subject.id}") { mutableStateOf(false) }
    val status = remember(subject) { ExamExportUtils.resolveSubjectStatus(subject) }
    val remainingLabel = remember(subject) { ExamExportUtils.formatDaysRemainingLabel(subject) }
    val (dateDay, dateMonth) = remember(subject.examDate) { ExamExportUtils.formatDateBox(subject.examDate) }
    val chapters = remember(subject.syllabusJson) {
        ExamExportUtils.parseExamSyllabusChapters(subject.syllabusJson)
    }
    val isNonMajor = subject.subjectType.contains("non", ignoreCase = true)

    val cardBorder = when (status) {
        ExamSubjectStatus.ONGOING -> RosePrimary
        ExamSubjectStatus.COMPLETED -> SuccessEmerald.copy(alpha = 0.42f)
        ExamSubjectStatus.UPCOMING -> SlateBorder
    }

    val timeRange = listOfNotNull(
        subject.startTime.takeIf { it.isNotBlank() }?.let { AcademicScheduleLogic.formatShortTime(it) },
        subject.endTime.takeIf { it.isNotBlank() }?.let { AcademicScheduleLogic.formatShortTime(it) }
    ).joinToString(" - ")
    val durationHours = if (subject.durationMinutes > 0) {
        val hrs = subject.durationMinutes / 60
        val remMin = subject.durationMinutes % 60
        if (remMin == 0) "(${AcademicScheduleLogic.toBengaliDigits(hrs.toString())} ঘণ্টা)"
        else "(${AcademicScheduleLogic.toBengaliDigits(subject.durationMinutes.toString())} মিনিট)"
    } else ""

    Surface(
        shape = RoundedCornerShape(15.dp),
        color = CardSurface,
        border = BorderStroke(if (status == ExamSubjectStatus.ONGOING) 1.3.dp else 1.dp, cardBorder),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exam_subject_card_${subject.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Top Row: Badges + Subject Name on left | Date box on right (No download/calendar/separate-page buttons)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isNonMajor) OrangeTint else NewsVioletTint
                        ) {
                            Text(
                                text = subject.subjectType.ifBlank { "Major" },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 10.sp
                                ),
                                color = if (isNonMajor) OrangeAccent else NewsViolet,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                            )
                        }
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
                                        fontSize = 10.sp
                                    ),
                                    color = AcademicNavy,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = when (status) {
                                ExamSubjectStatus.COMPLETED -> SuccessEmeraldTint
                                ExamSubjectStatus.ONGOING -> RoseTint
                                ExamSubjectStatus.UPCOMING -> BlueTint
                            }
                        ) {
                            Text(
                                text = when (status) {
                                    ExamSubjectStatus.COMPLETED -> "✓ সম্পন্ন"
                                    ExamSubjectStatus.ONGOING -> "● চলমান"
                                    ExamSubjectStatus.UPCOMING -> remainingLabel
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 10.sp
                                ),
                                color = when (status) {
                                    ExamSubjectStatus.COMPLETED -> SuccessEmerald
                                    ExamSubjectStatus.ONGOING -> RoseDeep
                                    ExamSubjectStatus.UPCOMING -> BlueAccent
                                },
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = bilingualText(subject.subjectName),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp,
                            lineHeight = 20.sp
                        ),
                        color = AcademicNavy
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = RoseTint,
                    border = BorderStroke(0.8.dp, RosePrimary.copy(alpha = 0.28f)),
                    modifier = Modifier.width(56.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = dateDay,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            ),
                            color = RoseDeep
                        )
                        Text(
                            text = dateMonth,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.sp
                            ),
                            color = RosePrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(7.dp))

            // All subject schedule info neatly displayed in-card
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (subject.examDay.isNotBlank() || timeRange.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = RoseDeep,
                            modifier = Modifier.size(13.5.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = listOfNotNull(
                                subject.examDay.takeIf { it.isNotBlank() },
                                timeRange.takeIf { it.isNotBlank() },
                                durationHours.takeIf { it.isNotBlank() }
                            ).joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 11.5.sp
                            ),
                            color = AcademicNavy
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = AcademicTealDeep,
                        modifier = Modifier.size(13.5.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "হল: ${subject.roomNo.ifBlank { "নির্ধারিত নয়" }}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 11.5.sp
                        ),
                        color = InkMuted
                    )
                }
                if (subject.fullMarks.isNotBlank()) {
                    Text(
                        text = "পূর্ণমান: ${AcademicScheduleLogic.toBengaliDigits(subject.fullMarks)}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp
                        ),
                        color = NewsViolet
                    )
                }
            }

            if (subject.examDate.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "তারিখ: ${AcademicScheduleLogic.formatBengaliDate(subject.examDate)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontSize = 11.sp
                    ),
                    color = InkMuted
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = SlateBorder.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(4.dp))

            // Only inline Syllabus Expand toggle — separate page button removed!
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(9.dp))
                    .clickable { expanded = !expanded }
                    .testTag("exam_subj_syllabus_toggle_${subject.id}")
            ) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = RoseTint
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (expanded) "সিলেবাস ও বিস্তারিত লুকান" else "সিলেবাস ও বিস্তারিত দেখুন",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.5.sp
                            ),
                            color = RoseDeep
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = RoseDeep,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    if (chapters.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CardSurfaceTinted,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "সিলেবাসের অধ্যায়ভিত্তিক তালিকা এখনো যুক্ত হয়নি।",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 11.5.sp
                                ),
                                color = InkMuted,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    } else {
                        chapters.forEach { chapter ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = CardSurfaceTinted,
                                border = BorderStroke(0.8.dp, SlateBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = bilingualText(chapter.title),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.5.sp
                                        ),
                                        color = AcademicNavy
                                    )
                                    if (chapter.topics.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        chapter.topics.forEach { topic ->
                                            Row(
                                                modifier = Modifier.padding(vertical = 1.5.dp),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Text(
                                                    text = "•",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = RoseDeep,
                                                    modifier = Modifier.padding(end = 5.dp)
                                                )
                                                Text(
                                                    text = bilingualText(topic),
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontFamily = AnekBanglaFont,
                                                        fontSize = 11.5.sp,
                                                        lineHeight = 16.sp
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
    }
}

@Composable
private fun ExamDiagramDialog(
    exam: ExamGroup,
    subjects: List<ExamSubjectItem>,
    onDismiss: () -> Unit
) {
    // Clean Routine Diagram popup using app fonts ONLY — NO Share and NO PNG Download buttons!
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, SlateBorder),
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("exam_diagram_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF9333EA), RoseDeep)))
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "রুটিন ডায়াগ্রাম",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = bilingualText(exam.examName),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 11.sp
                                ),
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "বন্ধ করুন",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val uniqueDates = subjects.mapNotNull { it.examDate.take(10).takeIf(String::isNotBlank) }.distinct()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = NewsVioletTint,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = AcademicScheduleLogic.toBengaliDigits(subjects.size.toString()),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp
                                    ),
                                    color = NewsViolet
                                )
                                Text(
                                    text = "মোট পরীক্ষা",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontSize = 10.5.sp
                                    ),
                                    color = AcademicNavy
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = RoseTint,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = AcademicScheduleLogic.toBengaliDigits(uniqueDates.size.toString()),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp
                                    ),
                                    color = RoseDeep
                                )
                                Text(
                                    text = "পরীক্ষার দিন",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontSize = 10.5.sp
                                    ),
                                    color = AcademicNavy
                                )
                            }
                        }
                    }

                    subjects.forEachIndexed { idx, sub ->
                        val gap = ExamExportUtils.formatDayGapLabel(
                            previousDateStr = subjects.getOrNull(idx - 1)?.examDate,
                            currentDateStr = sub.examDate
                        )
                        val remaining = ExamExportUtils.formatDaysRemainingLabel(sub)
                        if (gap != null) {
                            Row(
                                modifier = Modifier.padding(start = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(14.dp)
                                        .background(RosePrimary)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = AmberWarmTint
                                ) {
                                    Text(
                                        text = gap,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 10.5.sp
                                        ),
                                        color = AmberWarm,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CardSurfaceTinted,
                            border = BorderStroke(0.8.dp, SlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(RoseDeep)
                                )
                                Spacer(modifier = Modifier.width(9.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${AcademicScheduleLogic.formatBengaliDate(sub.examDate)} • ${sub.examDay}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontSize = 10.5.sp
                                        ),
                                        color = RoseDeep
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (sub.subjectCode.isNotBlank()) {
                                            Text(
                                                text = "${sub.subjectCode} ",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMono,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 11.sp
                                                ),
                                                color = NewsViolet
                                            )
                                        }
                                        Text(
                                            text = bilingualText(sub.subjectName),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = if (sub.subjectName.any { it in '\u0980'..'\u09FF' }) AnekBanglaFont else FrauncesFont,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 12.5.sp
                                            ),
                                            color = AcademicNavy,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (sub.startTime.isNotBlank() || sub.roomNo.isNotBlank()) {
                                        Text(
                                            text = listOfNotNull(
                                                sub.startTime.takeIf { it.isNotBlank() }?.let { AcademicScheduleLogic.formatShortTime(it) },
                                                sub.roomNo.takeIf { it.isNotBlank() }?.let { "হল: $it" }
                                            ).joinToString(" • "),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = AnekBanglaFont,
                                                fontSize = 10.sp
                                            ),
                                            color = InkMuted
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = AcademicNavyTint
                                ) {
                                    Text(
                                        text = remaining,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontSize = 10.sp
                                        ),
                                        color = AcademicNavy,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = SlateBorder.copy(alpha = 0.7f))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoseDeep),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = "বন্ধ করুন",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamQrCodeDialog(
    examName: String,
    examUrl: String,
    onDismiss: () -> Unit,
    onOpenWebsite: () -> Unit
) {
    // QR View Dialog WITHOUT QR Download button per user instruction
    val context = LocalContext.current
    val qrBitmap = remember(examUrl) { ExamExportUtils.generateQrBitmap(examUrl, sizePx = 640) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, SlateBorder),
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("exam_qr_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "পরীক্ষার রুটিন QR কোড",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        color = AcademicNavy
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "বন্ধ করুন",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = bilingualText(examName),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp
                    ),
                    color = RoseDeep,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.size(208.dp)
                ) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "QR Code for $examName",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CardSurfaceTinted,
                    border = BorderStroke(0.8.dp, SlateBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Exam URL", examUrl))
                            Toast.makeText(context, "লিংক কপি হয়েছে", Toast.LENGTH_SHORT).show()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = examUrl,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontSize = 10.5.sp
                            ),
                            color = AcademicNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "কপি",
                            tint = NewsViolet,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenWebsite,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "ওয়েবে দেখুন",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        )
                    }
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoseDeep),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = "বন্ধ করুন",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamGalleryCard(
    item: ExamGalleryItem,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(13.dp),
        color = CardSurface,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.width(188.dp)
    ) {
        Column {
            AsyncImage(
                model = ExternalLinks.normalizeDirectDownloadUrl(item.imageUrl) ?: item.imageUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(topStart = 13.dp, topEnd = 13.dp))
            )
            Text(
                text = bilingualText(item.title.ifBlank { "পরীক্ষার ছবি" }),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp
                ),
                color = AcademicNavy,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
            )
        }
    }
}

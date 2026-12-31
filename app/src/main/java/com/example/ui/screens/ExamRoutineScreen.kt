package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.asImageBitmap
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
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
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
import com.example.ui.theme.InkMuted
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NewsViolet
import com.example.ui.theme.NewsVioletTint
import com.example.ui.theme.SkyHighlight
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
    onSyncNow: () -> Unit,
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
    var detailSubject by remember { mutableStateOf<ExamSubjectItem?>(null) }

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

    // Handle system back cleanly across dialogs and detail sub-screen
    BackHandler(enabled = selectedExam != null || showDiagramDialog || showQrDialog || detailSubject != null || previewImage != null) {
        when {
            previewImage != null -> previewImage = null
            detailSubject != null -> detailSubject = null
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
            onDismiss = { showDiagramDialog = false },
            onDownloadPng = {
                val bmp = ExamExportUtils.renderExamDiagramBitmap(selectedExam.examName, selectedExamSubjects)
                ExamExportUtils.saveBitmapPngToDownloads(context, bmp, "${selectedExam.slug.ifBlank { selectedExam.examName }}_diagram")
            },
            onShareDiagram = {
                val bmp = ExamExportUtils.renderExamDiagramBitmap(selectedExam.examName, selectedExamSubjects)
                ExamExportUtils.shareBitmapPng(context, bmp, "${selectedExam.slug}_diagram", "রুটিন ডায়াগ্রাম শেয়ার")
            },
            onOpenWebsiteDiagram = {
                showDiagramDialog = false
                onOpenInAppLink(AppEndpoints.examDiagramUrl(selectedExam.slug), "${selectedExam.examName} ডায়াগ্রাম")
            }
        )
    }

    if (showQrDialog && selectedExam != null) {
        val shareUrl = AppEndpoints.examDetailUrl(selectedExam.slug)
        ExamQrCodeDialog(
            examName = selectedExam.examName,
            examUrl = shareUrl,
            onDismiss = { showQrDialog = false },
            onDownloadQr = { bmp ->
                ExamExportUtils.saveBitmapPngToDownloads(context, bmp, "${selectedExam.slug.ifBlank { "exam" }}_qr")
            },
            onOpenWebsite = {
                showQrDialog = false
                onOpenInAppLink(shareUrl, selectedExam.examName)
            }
        )
    }

    detailSubject?.let { subject ->
        ExamSubjectDetailDialog(
            exam = selectedExam,
            subject = subject,
            onDismiss = { detailSubject = null },
            onDownloadPng = {
                val bmp = ExamExportUtils.renderHdExamRoutineBitmap(
                    examTitle = selectedExam?.examName ?: subject.subjectName,
                    subjects = listOf(subject)
                )
                ExamExportUtils.saveBitmapPngToDownloads(context, bmp, "${subject.subjectCode}_${subject.subjectName}")
            },
            onAddCalendar = {
                val url = ExamExportUtils.buildSingleGoogleCalendarUrl(
                    examTitle = selectedExam?.examName ?: "AHC Physics Exam",
                    subject = subject
                )
                ExternalLinks.openHttpsUrl(context, url)
            },
            onShare = {
                ExternalLinks.shareContent(
                    context = context,
                    title = "${subject.subjectName} (${subject.subjectCode})",
                    body = "${AcademicScheduleLogic.formatBengaliDate(subject.examDate)} • ${subject.startTime} - ${subject.endTime}\nহল: ${subject.roomNo.ifBlank { "নির্ধারিত নয়" }}",
                    url = AppEndpoints.examSubjectUrl(selectedExam?.slug, subject.subjectCode)
                )
            },
            onOpenWebsite = {
                detailSubject = null
                onOpenInAppLink(
                    AppEndpoints.examSubjectUrl(selectedExam?.slug, subject.subjectCode),
                    subject.subjectName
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
            titleEn = selectedExam?.examName ?: "পরীক্ষার রুটিনসমূহ",
            titleBn = if (selectedExam != null) "পরীক্ষার সময়সূচী ও সিলেবাস" else "পদার্থবিজ্ঞান বিভাগ • বগুড়া",
            onBack = {
                if (selectedExam != null) {
                    selectedExamId = null
                } else {
                    onBack()
                }
            },
            actions = {
                if (selectedExam != null) {
                    IconButton(
                        onClick = {
                            ExternalLinks.shareContent(
                                context = context,
                                title = selectedExam.examName,
                                body = selectedExam.description.ifBlank { "পদার্থবিজ্ঞান বিভাগের পরীক্ষার রুটিন ও সিলেবাস" },
                                url = AppEndpoints.examDetailUrl(selectedExam.slug)
                            )
                        },
                        modifier = Modifier.testTag("exam_detail_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "শেয়ার করুন",
                            tint = Color.White
                        )
                    }
                }
                IconButton(
                    onClick = onSyncNow,
                    modifier = Modifier.testTag("exam_sync_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_sync_now),
                        tint = SkyHighlight
                    )
                }
                IconButton(
                    onClick = {
                        onOpenInAppLink(
                            AppEndpoints.examDetailUrl(selectedExam?.slug),
                            selectedExam?.examName ?: "পরীক্ষার রুটিন"
                        )
                    },
                    modifier = Modifier.testTag("exam_website_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Website",
                        tint = Color.White
                    )
                }
            }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            if (selectedExam == null) {
                // LIST VIEW ("পরীক্ষার রুটিনসমূহ")
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 840.dp)
                        .align(Alignment.TopCenter)
                        .testTag("exam_list_column"),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "exam_list_hero") {
                        ExamListHeroBanner(
                            searchQuery = searchQuery,
                            onSearchChange = { searchQuery = it }
                        )
                    }

                    uiState.upcomingExamCountdown?.let { countdown ->
                        item(key = "exam_list_countdown") {
                            Box(modifier = Modifier.padding(horizontal = 14.dp)) {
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
                                Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                                    ExamSubjectRoutineCard(
                                        subject = subject,
                                        onDownloadPng = {
                                            val bmp = ExamExportUtils.renderHdExamRoutineBitmap(subject.subjectName, listOf(subject))
                                            ExamExportUtils.saveBitmapPngToDownloads(context, bmp, "${subject.subjectCode}_${subject.subjectName}")
                                        },
                                        onShare = {
                                            ExternalLinks.shareContent(
                                                context = context,
                                                title = "${subject.subjectName} (${subject.subjectCode})",
                                                body = AcademicScheduleLogic.formatBengaliDate(subject.examDate),
                                                url = AppEndpoints.WEBSITE_EXAM_ROUTINE_URL
                                            )
                                        },
                                        onAddCalendar = {
                                            ExternalLinks.openHttpsUrl(
                                                context,
                                                ExamExportUtils.buildSingleGoogleCalendarUrl("AHC Physics Exam", subject)
                                            )
                                        },
                                        onOpenDetailPage = { detailSubject = subject }
                                    )
                                }
                            }
                        } else {
                            item(key = "exam_list_empty") {
                                Box(modifier = Modifier.padding(horizontal = 14.dp)) {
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
                            Box(modifier = Modifier.padding(horizontal = 14.dp)) {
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
                // DETAIL DASHBOARD VIEW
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
                    contentPadding = PaddingValues(bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Rose/Pink Top Header + Overlapping 3 Summary Cards
                    item(key = "exam_detail_hero_stats") {
                        ExamDetailHeroWithStats(
                            exam = selectedExam,
                            totalCount = selectedExamSubjects.size,
                            majorCount = majorCount,
                            nonMajorCount = nonMajorCount,
                            onBackToAll = { selectedExamId = null }
                        )
                    }

                    // 2x2 Gradient Action Grid
                    item(key = "exam_action_buttons_grid") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                                    label = "QR কোড",
                                    colors = listOf(Color(0xFFF59E0B), Color(0xFFEA580C)),
                                    onClick = { showQrDialog = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("exam_qr_button")
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                GradientActionButton(
                                    icon = Icons.Rounded.Download,
                                    label = "রুটিন ডাউনলোড\n(HD)",
                                    colors = listOf(Color(0xFF2563EB), Color(0xFF4F46E5)),
                                    onClick = {
                                        val bmp = ExamExportUtils.renderHdExamRoutineBitmap(
                                            selectedExam.examName,
                                            selectedExamSubjects
                                        )
                                        ExamExportUtils.saveBitmapPngToDownloads(
                                            context,
                                            bmp,
                                            "${selectedExam.slug.ifBlank { "exam" }}_routine_hd"
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("exam_download_routine_hd_button")
                                )
                                GradientActionButton(
                                    icon = Icons.Rounded.MenuBook,
                                    label = "সিলেবাস\nডাউনলোড (HD)",
                                    colors = listOf(Color(0xFF059669), Color(0xFF0D9488)),
                                    onClick = {
                                        val bmp = ExamExportUtils.renderHdExamSyllabusBitmap(
                                            selectedExam.examName,
                                            selectedExamSubjects
                                        )
                                        ExamExportUtils.saveBitmapPngToDownloads(
                                            context,
                                            bmp,
                                            "${selectedExam.slug.ifBlank { "exam" }}_syllabus_hd"
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("exam_download_syllabus_hd_button")
                                )
                            }
                        }
                    }

                    // Google Calendar Integration Card
                    item(key = "exam_google_calendar_card") {
                        Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                            GoogleCalendarIntegrationCard(
                                onAddAllIcs = {
                                    ExamExportUtils.exportIcsCalendar(
                                        context = context,
                                        examTitle = selectedExam.examName,
                                        subjects = selectedExamSubjects
                                    )
                                }
                            )
                        }
                    }

                    if (selectedExam.imageUrl.isNotBlank()) {
                        item(key = "exam_official_banner_preview") {
                            Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                                Surface(
                                    onClick = { previewImage = selectedExam.imageUrl to selectedExam.examName },
                                    shape = RoundedCornerShape(16.dp),
                                    color = CardSurface,
                                    border = BorderStroke(1.dp, SlateBorder),
                                    shadowElevation = 2.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column {
                                        AsyncImage(
                                            model = ExternalLinks.normalizeDirectDownloadUrl(selectedExam.imageUrl) ?: selectedExam.imageUrl,
                                            contentDescription = selectedExam.examName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(16f / 9f)
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "অফিশিয়াল নোটিশ / রুটিন ছবি (বড় করে দেখতে ট্যাপ করুন)",
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont),
                                                color = InkMuted
                                            )
                                            Text(
                                                text = "জুম",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = AnekBanglaFont,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = RoseDeep
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (selectedExamSubjects.isEmpty()) {
                        item(key = "exam_subjects_empty") {
                            Box(modifier = Modifier.padding(horizontal = 14.dp)) {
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
                            Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                                ExamSubjectRoutineCard(
                                    subject = subject,
                                    onDownloadPng = {
                                        val bmp = ExamExportUtils.renderHdExamRoutineBitmap(
                                            selectedExam.examName,
                                            listOf(subject)
                                        )
                                        ExamExportUtils.saveBitmapPngToDownloads(
                                            context,
                                            bmp,
                                            "${subject.subjectCode}_${subject.subjectName}"
                                        )
                                    },
                                    onShare = {
                                        ExternalLinks.shareContent(
                                            context = context,
                                            title = "${subject.subjectName} (${subject.subjectCode})",
                                            body = "${AcademicScheduleLogic.formatBengaliDate(subject.examDate)} • ${subject.startTime} - ${subject.endTime}\nহল: ${subject.roomNo.ifBlank { "নির্ধারিত নয়" }}",
                                            url = AppEndpoints.examSubjectUrl(selectedExam.slug, subject.subjectCode)
                                        )
                                    },
                                    onAddCalendar = {
                                        val calUrl = ExamExportUtils.buildSingleGoogleCalendarUrl(
                                            selectedExam.examName,
                                            subject
                                        )
                                        ExternalLinks.openHttpsUrl(context, calUrl)
                                    },
                                    onOpenDetailPage = { detailSubject = subject }
                                )
                            }
                        }
                    }

                    if (selectedExamGallery.isNotEmpty()) {
                        item(key = "exam_detail_gallery_header") {
                            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                                BilingualSectionHeader(
                                    titleEn = "পরীক্ষার গ্যালারি",
                                    titleBn = "সংশ্লিষ্ট ছবি ও নোটিশ"
                                )
                            }
                        }
                        item(key = "exam_detail_gallery_row") {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                                        },
                                        onDownload = {
                                            ExternalLinks.downloadFileUserInitiated(
                                                context = context,
                                                rawUrl = photo.imageUrl,
                                                title = photo.title.ifBlank { "exam_gallery" },
                                                mimeType = "image/jpeg"
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Scroll-to-Top Floating Button (wrapped in Box inside Box — never Column)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = showScrollTop,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        onClick = { scope.launch { listState.animateScrollToItem(0) } },
                        shape = RoundedCornerShape(24.dp),
                        color = RoseDeep,
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("exam_scroll_to_top")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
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
                                    fontWeight = FontWeight.Bold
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
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.18f),
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.EventNote,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "পরীক্ষার রুটিনসমূহ",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "সরকারি আজিজুল হক কলেজ, বগুড়া — পদার্থবিজ্ঞান বিভাগ",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                singleLine = true,
                placeholder = {
                    Text(
                        text = "পরীক্ষা বা রুটিন খুঁজুন (যেমন: ১ম বর্ষ)...",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = RoseDeep
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear",
                                tint = InkMuted
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.7f),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("exam_search_input")
            )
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
        shape = RoundedCornerShape(20.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 2.dp,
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
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isCompleted) SuccessEmeraldTint else RoseTint,
                        border = BorderStroke(
                            1.dp,
                            if (isCompleted) SuccessEmerald.copy(alpha = 0.35f) else RosePrimary.copy(alpha = 0.35f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = if (isCompleted) SuccessEmerald else RoseDeep,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isCompleted) "পরীক্ষা শেষ" else "চলমান",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isCompleted) SuccessEmerald else RoseDeep
                            )
                        }
                    }

                    if (subjects.isNotEmpty()) {
                        Text(
                            text = "${AcademicScheduleLogic.toBengaliDigits(subjects.size.toString())}টি বিষয়",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold
                            ),
                            color = AcademicNavy
                        )
                    }
                }

                Text(
                    text = bilingualText(exam.examName),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = AcademicNavy
                )

                if (exam.description.isNotBlank()) {
                    Text(
                        text = bilingualText(exam.description),
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        onClick = onOpenExam,
                        shape = RoundedCornerShape(12.dp),
                        color = RoseDeep,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("exam_open_detail_${exam.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "বিস্তারিত",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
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
    Column(modifier = Modifier.fillMaxWidth()) {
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = onBackToAll,
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("exam_back_to_all_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "সকল পরীক্ষার রুটিন",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                    }
                }

                Text(
                    text = bilingualText(exam.examName),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = Color.White
                )
                if (exam.description.isNotBlank()) {
                    Text(
                        text = bilingualText(exam.description),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }

                // 3 Summary Stat Cards Row (মোট বিষয়, মেজর, নন-মেজর)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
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
}

@Composable
private fun ExamSummaryMiniStatCard(
    count: Int,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = AcademicScheduleLogic.toBengaliDigits(count.toString()),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = AcademicNavy
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Bold
                    ),
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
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
        shape = RoundedCornerShape(14.dp),
        shadowElevation = 3.dp,
        color = Color.Transparent,
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.horizontalGradient(colors))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 16.sp
                ),
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun GoogleCalendarIntegrationCard(
    onAddAllIcs: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SuccessEmeraldTint.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = SuccessEmerald,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "গুগল ক্যালেন্ডার ইন্টিগ্রেশন",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = Color(0xFF065F46)
                )
            }
            Text(
                text = "আপনি কি পরীক্ষার সকল বিষয়ের সময়সূচী আপনার ক্যালেন্ডারে যুক্ত করতে চান? এখান থেকে এক ক্লিকে সব বিষয় আপনার গুগল বা অন্য ডিভাইসের ক্যালেন্ডারে যুক্ত করুন। অথবা প্রতিটি বিষয়ের পাশে থাকা ক্যালেন্ডার আইকনে ক্লিক করে আলাদাভাবে যোগ করুন!",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = AnekBanglaFont,
                    lineHeight = 20.sp
                ),
                color = AcademicNavy,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onAddAllIcs,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SuccessEmerald,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("exam_calendar_ics_all_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "সকল বিষয় ক্যালেন্ডারে যোগ করুন (.ics)",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExamSubjectRoutineCard(
    subject: ExamSubjectItem,
    onDownloadPng: () -> Unit,
    onShare: () -> Unit,
    onAddCalendar: () -> Unit,
    onOpenDetailPage: () -> Unit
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
        ExamSubjectStatus.COMPLETED -> SuccessEmerald.copy(alpha = 0.45f)
        ExamSubjectStatus.UPCOMING -> SlateBorder
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardSurface,
        border = BorderStroke(if (status == ExamSubjectStatus.ONGOING) 1.5.dp else 1.dp, cardBorder),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exam_subject_card_${subject.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Top Header Row: Left Pills + Action Icons | Right Date Box
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isNonMajor) OrangeTint else NewsVioletTint
                        ) {
                            Text(
                                text = subject.subjectType.ifBlank { "Major" },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isNonMajor) OrangeAccent else NewsViolet,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        if (subject.subjectCode.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = AcademicNavyTint
                            ) {
                                Text(
                                    text = subject.subjectCode,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = AcademicNavy,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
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
                                    fontWeight = FontWeight.Bold
                                ),
                                color = when (status) {
                                    ExamSubjectStatus.COMPLETED -> SuccessEmerald
                                    ExamSubjectStatus.ONGOING -> RoseDeep
                                    ExamSubjectStatus.UPCOMING -> BlueAccent
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(
                            onClick = onDownloadPng,
                            modifier = Modifier.testTag("exam_subj_download_${subject.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = "কার্ড ডাউনলোড",
                                tint = InkMuted,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = onShare,
                            modifier = Modifier.testTag("exam_subj_share_${subject.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "শেয়ার",
                                tint = InkMuted,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = onAddCalendar,
                            modifier = Modifier.testTag("exam_subj_calendar_${subject.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EventAvailable,
                                contentDescription = "ক্যালেন্ডারে যোগ",
                                tint = SuccessEmerald,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Right-aligned Bold Date Block ("28 JUL")
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RoseTint,
                    border = BorderStroke(1.dp, RosePrimary.copy(alpha = 0.3f)),
                    modifier = Modifier.width(64.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = dateDay,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = RoseDeep
                        )
                        Text(
                            text = dateMonth,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = RosePrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = bilingualText(subject.subjectName),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = AcademicNavy
            )

            Spacer(modifier = Modifier.height(8.dp))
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

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (subject.examDay.isNotBlank() || timeRange.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = RoseDeep,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = listOfNotNull(
                                subject.examDay.takeIf { it.isNotBlank() },
                                timeRange.takeIf { it.isNotBlank() },
                                durationHours.takeIf { it.isNotBlank() }
                            ).joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                            color = AcademicNavy
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = AcademicTealDeep,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "হল: ${subject.roomNo.ifBlank { "নির্ধারিত নয়" }}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                        color = InkMuted
                    )
                }
                if (subject.fullMarks.isNotBlank()) {
                    Text(
                        text = "পূর্ণমান: ${AcademicScheduleLogic.toBengaliDigits(subject.fullMarks)}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Bold
                        ),
                        color = NewsViolet
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = SlateBorder.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { expanded = !expanded },
                    shape = RoundedCornerShape(10.dp),
                    color = RoseTint,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("exam_subj_syllabus_toggle_${subject.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (expanded) "সিলেবাস লুকান" else "সিলেবাস দেখুন",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold
                            ),
                            color = RoseDeep
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = RoseDeep,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Surface(
                    onClick = onOpenDetailPage,
                    shape = RoundedCornerShape(10.dp),
                    color = AcademicNavyTint,
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("exam_subj_separate_page_${subject.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "আলাদা পেজ",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold
                            ),
                            color = AcademicNavy
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = AcademicNavy,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (chapters.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CardSurfaceTinted,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "সিলেবাসের অধ্যায়ভিত্তিক তালিকা এখনো যুক্ত হয়নি।",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                                color = InkMuted,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        chapters.forEach { chapter ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CardSurfaceTinted,
                                border = BorderStroke(1.dp, SlateBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = bilingualText(chapter.title),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = AcademicNavy
                                    )
                                    if (chapter.topics.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        chapter.topics.forEach { topic ->
                                            Row(
                                                modifier = Modifier.padding(vertical = 2.dp),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Text(
                                                    text = "•",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = RoseDeep,
                                                    modifier = Modifier.padding(end = 6.dp)
                                                )
                                                Text(
                                                    text = bilingualText(topic),
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontFamily = AnekBanglaFont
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
    onDismiss: () -> Unit,
    onDownloadPng: () -> Unit,
    onShareDiagram: () -> Unit,
    onOpenWebsiteDiagram: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, SlateBorder),
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("exam_diagram_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF9333EA), RoseDeep)))
                        .padding(16.dp)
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
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = Color.White
                            )
                            Text(
                                text = exam.examName,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "বন্ধ করুন",
                                tint = Color.White
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val uniqueDates = subjects.mapNotNull { it.examDate.take(10).takeIf(String::isNotBlank) }.distinct()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = NewsVioletTint,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = AcademicScheduleLogic.toBengaliDigits(subjects.size.toString()),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = NewsViolet
                                )
                                Text(
                                    text = "মোট পরীক্ষা",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont),
                                    color = AcademicNavy
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = RoseTint,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = AcademicScheduleLogic.toBengaliDigits(uniqueDates.size.toString()),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = RoseDeep
                                )
                                Text(
                                    text = "পরীক্ষার দিন",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont),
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
                                modifier = Modifier.padding(start = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(16.dp)
                                        .background(RosePrimary)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = AmberWarmTint
                                ) {
                                    Text(
                                        text = gap,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = AmberWarm,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CardSurfaceTinted,
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(RoseDeep)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${AcademicScheduleLogic.formatBengaliDate(sub.examDate)} • ${sub.examDay}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont),
                                        color = RoseDeep
                                    )
                                    Text(
                                        text = "${sub.subjectCode} — ${sub.subjectName}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = AcademicNavy
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = AcademicNavyTint
                                ) {
                                    Text(
                                        text = remaining,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontSize = 10.sp
                                        ),
                                        color = AcademicNavy,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = SlateBorder)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onShareDiagram,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("শেয়ার", style = MaterialTheme.typography.labelMedium.copy(fontFamily = AnekBanglaFont))
                    }
                    Button(
                        onClick = onDownloadPng,
                        colors = ButtonDefaults.buttonColors(containerColor = RoseDeep),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PNG ডাউনলোড", style = MaterialTheme.typography.labelMedium.copy(fontFamily = AnekBanglaFont))
                    }
                }
                OutlinedButton(
                    onClick = onOpenWebsiteDiagram,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ওয়েবসাইটে পূর্ণ ডায়াগ্রাম দেখুন",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = AnekBanglaFont)
                    )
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
    onDownloadQr: (Bitmap) -> Unit,
    onOpenWebsite: () -> Unit
) {
    val context = LocalContext.current
    val qrBitmap = remember(examUrl) { ExamExportUtils.generateQrBitmap(examUrl, sizePx = 640) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, SlateBorder),
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("exam_qr_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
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
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = AcademicNavy
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "বন্ধ করুন")
                    }
                }

                Text(
                    text = bilingualText(examName),
                    style = MaterialTheme.typography.labelLarge,
                    color = RoseDeep,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.size(220.dp)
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
                    shape = RoundedCornerShape(12.dp),
                    color = CardSurfaceTinted,
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Exam URL", examUrl))
                            Toast.makeText(context, "লিংক কপি হয়েছে", Toast.LENGTH_SHORT).show()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = examUrl,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                            color = AcademicNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "কপি",
                            tint = NewsViolet,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenWebsite,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ওয়েবে দেখুন", style = MaterialTheme.typography.labelMedium.copy(fontFamily = AnekBanglaFont))
                    }
                    Button(
                        onClick = { onDownloadQr(qrBitmap) },
                        colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PNG সেভ", style = MaterialTheme.typography.labelMedium.copy(fontFamily = AnekBanglaFont))
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamSubjectDetailDialog(
    exam: ExamGroup?,
    subject: ExamSubjectItem,
    onDismiss: () -> Unit,
    onDownloadPng: () -> Unit,
    onAddCalendar: () -> Unit,
    onShare: () -> Unit,
    onOpenWebsite: () -> Unit
) {
    val chapters = remember(subject.syllabusJson) {
        ExamExportUtils.parseExamSyllabusChapters(subject.syllabusJson)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, SlateBorder),
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("exam_subject_detail_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(AcademicNavy, RoseDeep)))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = subject.subjectCode.ifBlank { "Subject Details" },
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                                color = SkyHighlight
                            )
                            Text(
                                text = bilingualText(subject.subjectName),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "বন্ধ করুন", tint = Color.White)
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (exam != null) {
                        Text(
                            text = exam.examName,
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = AnekBanglaFont),
                            color = RoseDeep
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CardSurfaceTinted,
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "তারিখ: ${AcademicScheduleLogic.formatBengaliDate(subject.examDate)} (${subject.examDay})",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                                color = AcademicNavy
                            )
                            Text(
                                text = "সময়: ${subject.startTime} - ${subject.endTime}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                                color = AcademicNavy
                            )
                            Text(
                                text = "হল: ${subject.roomNo.ifBlank { "নির্ধারিত নয়" }} • পূর্ণমান: ${AcademicScheduleLogic.toBengaliDigits(subject.fullMarks.ifBlank { "-" })}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                                color = InkMuted
                            )
                        }
                    }

                    Text(
                        text = "অধ্যায়ভিত্তিক সিলেবাস",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Bold
                        ),
                        color = AcademicNavy
                    )
                    if (chapters.isEmpty()) {
                        Text(
                            text = "পূর্ণাঙ্গ সিলেবাস এখনো যুক্ত হয়নি।",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                            color = InkMuted
                        )
                    } else {
                        chapters.forEach { chapter ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = RoseTint,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = bilingualText(chapter.title),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = AcademicNavy
                                    )
                                    chapter.topics.forEach { topic ->
                                        Text(
                                            text = "• $topic",
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                                            color = InkMuted,
                                            modifier = Modifier.padding(top = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = SlateBorder)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(onClick = onShare, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("শেয়ার", style = MaterialTheme.typography.labelMedium.copy(fontFamily = AnekBanglaFont))
                        }
                        OutlinedButton(onClick = onAddCalendar, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.EventAvailable, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ক্যালেন্ডার", style = MaterialTheme.typography.labelMedium.copy(fontFamily = AnekBanglaFont))
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(onClick = onOpenWebsite, modifier = Modifier.weight(1f)) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ওয়েবসাইট", style = MaterialTheme.typography.labelMedium.copy(fontFamily = AnekBanglaFont))
                        }
                        Button(
                            onClick = onDownloadPng,
                            colors = ButtonDefaults.buttonColors(containerColor = RoseDeep),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PNG", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamGalleryCard(
    item: ExamGalleryItem,
    onClick: () -> Unit,
    onDownload: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.width(204.dp)
    ) {
        Column {
            AsyncImage(
                model = ExternalLinks.normalizeDirectDownloadUrl(item.imageUrl) ?: item.imageUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = bilingualText(item.title.ifBlank { "Exam Schedule" }),
                    style = MaterialTheme.typography.labelMedium,
                    color = AcademicNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDownload) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = stringResource(R.string.cd_download),
                        tint = AcademicTealDeep,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

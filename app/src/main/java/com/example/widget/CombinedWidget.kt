package com.example.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.itemsIndexed
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.R
import com.example.domain.model.AcademicCalendarLogic
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.CalendarEventType
import com.example.domain.model.Notice
import com.example.domain.model.NoticeCategory
import com.example.util.DeepLinkContract
import com.example.util.ExamExportUtils
import com.example.util.ExamSubjectStatus
import com.example.util.ExternalLinks
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class CombinedWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(250.dp, 180.dp), // 4x3 / Compact Full Width
            DpSize(310.dp, 215.dp), // 5x3 Full Width · Half Height
            DpSize(340.dp, 290.dp)  // 5x4+ Taller Resized
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = WidgetDataLoader.loadSnapshot(context, com.example.domain.model.WidgetType.COMBINED)
        provideContent {
            @Suppress("UNUSED_VARIABLE")
            val revision = currentState<Preferences>()[WidgetDataLoader.REVISION_KEY]
            CombinedWidgetContent(context, snapshot)
        }
    }

    @Composable
    private fun CombinedWidgetContent(context: Context, snapshot: WidgetSnapshot) {
        val colors = snapshot.colors
        val widgetSize = LocalSize.current
        val isNarrow = widgetSize.width < 275.dp
        val yearSessionBadge = "${snapshot.prefs.academicYear.shortLabel} Yr · ${snapshot.prefs.academicSession}"
        val syncedLabel = if (snapshot.syncMetadata.lastSuccessEpochMs > 0L) {
            val timeStr = Instant.ofEpochMilli(snapshot.syncMetadata.lastSuccessEpochMs)
                .atZone(AcademicScheduleLogic.BST_ZONE)
                .format(DateTimeFormatter.ofPattern("h:mm a", Locale.US))
            "Synced $timeStr"
        } else {
            ""
        }

        val nowInstant = Instant.now()
        val liveExamToday = snapshot.examSubjects.firstOrNull {
            ExamExportUtils.resolveSubjectStatus(it, nowInstant) == ExamSubjectStatus.ONGOING
        }
        val spotlightExam = liveExamToday ?: snapshot.upcomingExamSubject

        val prioritizedNotices = buildList {
            val imp = snapshot.notices.firstOrNull { it.category == NoticeCategory.IMPORTANT }
            if (imp != null) add(imp)
            snapshot.notices.forEach { if (size < 3 && none { e -> e.id == it.id }) add(it) }
        }

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(colors.cp(colors.outerBg))
                .cornerRadius(24.dp)
                .padding(12.dp)
        ) {
            WidgetUnifiedHeader(
                context = context,
                subtitle = "Master Hub",
                colors = colors,
                isOffline = snapshot.isOffline,
                cacheAgeLabel = snapshot.cacheAgeLabel,
                compact = isNarrow,
                onHeaderClick = WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_DASHBOARD)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WidgetPillBadge(
                        text = yearSessionBadge,
                        bgColor = colors.brandTealTint,
                        textColor = colors.brandTealText,
                        fontSp = 8
                    )
                    if (syncedLabel.isNotEmpty() && !snapshot.isOffline && !isNarrow) {
                        Spacer(modifier = GlanceModifier.width(5.dp))
                        Text(
                            text = syncedLabel,
                            style = TextStyle(
                                color = colors.cp(colors.textMuted),
                                fontSize = 8.5.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            val autoExamActive = snapshot.prefs.autoExamModeEnabled &&
                (snapshot.isExamWeek || liveExamToday != null)

            LazyColumn(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight()
            ) {
                if (autoExamActive) {
                    // Auto Exam Mode: promote Exam Routine & countdown to the very top of Master Hub
                    item {
                        Column(modifier = GlanceModifier.fillMaxWidth()) {
                            WidgetPillBadge(
                                text = "AUTO EXAM MODE",
                                bgColor = colors.brandTeal,
                                textColor = Color.White,
                                fontSp = 8,
                                horizontalPadDp = 7,
                                verticalPadDp = 2
                            )
                            Spacer(modifier = GlanceModifier.height(5.dp))
                            ExamRoutineModule(context, snapshot, spotlightExam, nowInstant, isNarrow)
                            Spacer(modifier = GlanceModifier.height(8.dp))
                        }
                    }
                }

                // Notices Section (up to 3 latest/important notices)
                if (prioritizedNotices.isEmpty()) {
                    item {
                        Column(modifier = GlanceModifier.fillMaxWidth()) {
                            NoticeStripRow(context, snapshot, null, isNarrow)
                            Spacer(modifier = GlanceModifier.height(8.dp))
                        }
                    }
                } else {
                    itemsIndexed(prioritizedNotices) { idx, notice ->
                        Column(modifier = GlanceModifier.fillMaxWidth()) {
                            NoticeStripRow(context, snapshot, notice, isNarrow)
                            Spacer(modifier = GlanceModifier.height(if (idx == prioritizedNotices.lastIndex) 8.dp else 5.dp))
                        }
                    }
                }

                // Today's Routine / Holiday / Exam Mode Card
                item {
                    Column(modifier = GlanceModifier.fillMaxWidth()) {
                        TodayClassOrModeModule(context, snapshot, isNarrow)
                        Spacer(modifier = GlanceModifier.height(8.dp))
                    }
                }

                if (!autoExamActive) {
                    // Exam Routine Module (normal position when not in exam week)
                    item {
                        Column(modifier = GlanceModifier.fillMaxWidth()) {
                            ExamRoutineModule(context, snapshot, spotlightExam, nowInstant, isNarrow)
                            Spacer(modifier = GlanceModifier.height(8.dp))
                        }
                    }
                }

                // Academic Calendar Snapshot Card
                item {
                    CalendarStatusModule(context, snapshot, isNarrow)
                }
            }
        }
    }

    @Composable
    private fun NoticeStripRow(
        context: Context,
        snapshot: WidgetSnapshot,
        notice: Notice?,
        isNarrow: Boolean
    ) {
        val colors = snapshot.colors
        val isPdf = notice != null && ExternalLinks.isPdfUrl(notice.attachmentUrl)
        val badgeText = when {
            isPdf -> "PDF"
            notice != null && notice.attachmentUrl.isNotBlank() -> "IMG"
            notice?.category == NoticeCategory.IMPORTANT -> "URGENT"
            else -> "NOTICE"
        }
        val noticeRoute = notice?.let { DeepLinkContract.noticeDetailRoute(it.id) }
            ?: DeepLinkContract.ROUTE_NOTICES
        val dateShort = notice?.publishedAt?.let { raw ->
            AcademicScheduleLogic.parseInstant(raw)?.atZone(AcademicScheduleLogic.BST_ZONE)?.toLocalDate()
                ?.format(DateTimeFormatter.ofPattern("d MMM", Locale.US))
                ?: AcademicScheduleLogic.formatDisplayDate(raw)
        }.orEmpty()

        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(colors.cp(colors.noticeStripBg))
                .cornerRadius(12.dp)
                .padding(horizontal = 9.dp, vertical = 7.dp)
                .clickable(WidgetDataLoader.openRouteAction(context, noticeRoute)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WidgetPillBadge(
                text = badgeText,
                bgColor = colors.noticePdfBg,
                textColor = colors.noticePdfText,
                fontSp = 8,
                horizontalPadDp = 5,
                verticalPadDp = 2
            )
            Spacer(modifier = GlanceModifier.width(7.dp))
            WidgetCustomText(
                context = context,
                text = notice?.title ?: "No notices published",
                fontSp = 10.5f,
                color = colors.textPrimary,
                bold = true,
                maxWidthDp = if (isNarrow) 128 else 205,
                maxLines = 2,
                modifier = GlanceModifier.defaultWeight()
            )
            if (dateShort.isNotEmpty()) {
                Spacer(modifier = GlanceModifier.width(5.dp))
                Text(
                    text = dateShort,
                    style = TextStyle(
                        color = colors.cp(colors.textSecondary),
                        fontSize = 8.5.sp
                    ),
                    maxLines = 1
                )
            }
            Spacer(modifier = GlanceModifier.width(3.dp))
            Image(
                provider = ImageProvider(R.drawable.ic_widget_chevron_right),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.cp(colors.textSecondary)),
                modifier = GlanceModifier.size(11.dp)
            )
        }
    }

    @Composable
    private fun TodayClassOrModeModule(
        context: Context,
        snapshot: WidgetSnapshot,
        isNarrow: Boolean
    ) {
        val colors = snapshot.colors
        val galleryHint = snapshot.examGallery.firstOrNull {
            it.title.contains("seat", ignoreCase = true) ||
                it.title.contains("admit", ignoreCase = true) ||
                it.title.contains("সিট", ignoreCase = true) ||
                it.title.contains("প্রবেশ", ignoreCase = true)
        } ?: snapshot.examGallery.firstOrNull()

        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(colors.cp(colors.liveHighlightBg))
                .cornerRadius(14.dp)
                .padding(10.dp)
                .clickable(
                    WidgetDataLoader.openRouteAction(
                        context,
                        if (snapshot.isExamWeek) DeepLinkContract.ROUTE_EXAM else DeepLinkContract.ROUTE_ROUTINE
                    )
                )
        ) {
            when {
                snapshot.isExamWeek && (galleryHint != null || snapshot.examGroups.isNotEmpty()) -> {
                    val activeGroup = snapshot.examGroups.firstOrNull()
                    Text(
                        text = "EXAM MODE · ACTIVE",
                        style = TextStyle(
                            color = colors.cp(colors.brandTealText),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = GlanceModifier.height(3.dp))
                    WidgetCustomText(
                        context = context,
                        text = galleryHint?.title ?: activeGroup?.examName ?: "Exam Week Active",
                        fontSp = 12f,
                        color = colors.textPrimary,
                        bold = true,
                        maxWidthDp = if (isNarrow) 190 else 280,
                        maxLines = 2
                    )
                    Spacer(modifier = GlanceModifier.height(5.dp))
                    val seatOrHall = snapshot.upcomingExamSubject?.roomNo?.takeIf { it.isNotBlank() }
                        ?: "Admit Card · Seat Plan"
                    WidgetPillBadge(
                        text = seatOrHall,
                        bgColor = colors.cardBg,
                        textColor = colors.brandTealText,
                        fontSp = 8,
                        bold = true
                    )
                }
                snapshot.todayHolidayStatus.isClosedDay -> {
                    val nextScheduled = AcademicScheduleLogic.findNextScheduledClass(
                        allYearRoutines = snapshot.allYearRoutines,
                        holidays = snapshot.holidays,
                        fromDate = AcademicScheduleLogic.todayBst()
                    )
                    Text(
                        text = "HOLIDAY · OFF DAY",
                        style = TextStyle(
                            color = colors.cp(colors.brandTealText),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = GlanceModifier.height(3.dp))
                    WidgetCustomText(
                        context = context,
                        text = snapshot.todayHolidayStatus.homeClosureReason.ifBlank { "আজ নিয়মিত ক্লাস নেই" },
                        fontSp = 11.5f,
                        color = colors.textPrimary,
                        bold = true,
                        maxWidthDp = if (isNarrow) 190 else 280,
                        maxLines = 2
                    )
                    if (nextScheduled != null) {
                        Spacer(modifier = GlanceModifier.height(5.dp))
                        val (d, r) = nextScheduled
                        val resumeText = AcademicScheduleLogic.formatHolidayResumeCountdownBn(
                            fromDate = AcademicScheduleLogic.todayBst(),
                            nextClassDate = d
                        )
                        WidgetPillBadge(
                            text = resumeText,
                            bgColor = colors.cardBg,
                            textColor = colors.brandTealText,
                            fontSp = 8,
                            bold = true
                        )
                        Spacer(modifier = GlanceModifier.height(3.dp))
                        Text(
                            text = "${AcademicScheduleLogic.formatShortTime(r.startTime)} · ${r.subjectName}",
                            style = TextStyle(
                                color = colors.cp(colors.textSecondary),
                                fontSize = 8.5.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
                snapshot.todayRoutines.isEmpty() -> {
                    Text(
                        text = "TODAY'S CLASSES",
                        style = TextStyle(
                            color = colors.cp(colors.brandTealText),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = GlanceModifier.height(3.dp))
                    WidgetCustomText(
                        context = context,
                        text = "আজ কোনো ক্লাস নির্ধারিত নেই",
                        fontSp = 11.5f,
                        color = colors.textPrimary,
                        bold = true,
                        maxWidthDp = if (isNarrow) 190 else 280
                    )
                }
                else -> {
                    val nowInstantClass = Instant.now()
                    val todayBst = AcademicScheduleLogic.todayBst(nowInstantClass)
                    val nowEpochMs = nowInstantClass.toEpochMilli()
                    val activeFocus = snapshot.currentClass ?: snapshot.nextClass
                    val activeIsLive = snapshot.currentClass != null
                    val focusTargetMs = activeFocus?.let {
                        if (activeIsLive) AcademicScheduleLogic.classEndEpochMs(it, todayBst)
                        else AcademicScheduleLogic.classStartEpochMs(it, todayBst)
                    }
                    val countBn = snapshot.todayRoutines.size
                    val eyebrow = when {
                        snapshot.currentClass != null -> "TODAY'S CLASSES · LIVE NOW"
                        snapshot.nextClass != null -> "TODAY'S CLASSES · UP NEXT"
                        else -> "TODAY'S CLASSES ($countBn)"
                    }
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = eyebrow,
                            style = TextStyle(
                                color = colors.cp(colors.brandTealText),
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            modifier = GlanceModifier.defaultWeight()
                        )
                        if (focusTargetMs != null && focusTargetMs > nowEpochMs) {
                            WidgetCountdownChronometer(
                                context = context,
                                targetEpochMs = focusTargetMs,
                                format = if (activeIsLive) "%s" else "in %s",
                                textColor = colors.brandTealText,
                                fontSp = 8.5f
                            )
                        }
                    }
                    Spacer(modifier = GlanceModifier.height(5.dp))
                    snapshot.todayRoutines.forEachIndexed { idx, routine ->
                        val isLive = routine.id == snapshot.currentClass?.id
                        val isNext = !isLive && snapshot.currentClass == null && routine.id == snapshot.nextClass?.id
                        val badgeTxt = when {
                            isLive -> "P${idx + 1} · LIVE"
                            isNext -> "P${idx + 1} · NEXT"
                            else -> "P${idx + 1}"
                        }
                        val rowRemainingMs = when {
                            isLive -> AcademicScheduleLogic.classEndEpochMs(routine, todayBst)?.let { (it - nowEpochMs).coerceAtLeast(0L) }
                            isNext -> AcademicScheduleLogic.classStartEpochMs(routine, todayBst)?.let { (it - nowEpochMs).coerceAtLeast(0L) }
                            else -> null
                        }
                        Row(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .background(colors.cp(if (isLive) colors.cardBg else colors.subtleSurface))
                                .cornerRadius(9.dp)
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            WidgetPillBadge(
                                text = badgeTxt,
                                bgColor = if (isLive) colors.brandTeal else colors.pillBg,
                                textColor = if (isLive) Color.White else colors.textSecondary,
                                fontSp = 8,
                                horizontalPadDp = 5,
                                verticalPadDp = 2
                            )
                            Spacer(modifier = GlanceModifier.width(6.dp))
                            Column(modifier = GlanceModifier.defaultWeight()) {
                                WidgetCustomText(
                                    context = context,
                                    text = routine.subjectName,
                                    fontSp = 10.5f,
                                    color = colors.textPrimary,
                                    bold = true,
                                    maxWidthDp = if (isNarrow) 128 else 205,
                                    maxLines = 1
                                )
                                val cleanTeacher = AcademicScheduleLogic.cleanTeacherDisplayName(routine.teacherName)
                                val timeAndTeacher = buildString {
                                    append(AcademicScheduleLogic.formatTimeRange(routine.startTime, routine.endTime))
                                    if (cleanTeacher.isNotBlank() && snapshot.prefs.showTeacherAndRoom) {
                                        append(" · $cleanTeacher")
                                    }
                                    if (rowRemainingMs != null) {
                                        append(" · ")
                                        append(
                                            if (isLive) AcademicScheduleLogic.formatRemainingLabelBn(rowRemainingMs)
                                            else AcademicScheduleLogic.formatStartsInLabelBn(rowRemainingMs)
                                        )
                                    }
                                }
                                if (AcademicScheduleLogic.containsBengaliScript(timeAndTeacher)) {
                                    WidgetCustomText(
                                        context = context,
                                        text = timeAndTeacher,
                                        fontSp = 8f,
                                        color = if (isLive) colors.brandTealText else colors.textSecondary,
                                        bold = isLive,
                                        maxWidthDp = if (isNarrow) 128 else 205,
                                        maxLines = 1
                                    )
                                } else {
                                    Text(
                                        text = timeAndTeacher,
                                        style = TextStyle(
                                            color = colors.cp(colors.textSecondary),
                                            fontSize = 8.sp
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        if (idx < snapshot.todayRoutines.lastIndex) {
                            Spacer(modifier = GlanceModifier.height(4.dp))
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun ExamRoutineModule(
        context: Context,
        snapshot: WidgetSnapshot,
        subject: com.example.domain.model.ExamSubjectItem?,
        nowInstant: Instant,
        isNarrow: Boolean
    ) {
        val colors = snapshot.colors
        val examCountdown = snapshot.nextExam
        val todayBstIso = AcademicScheduleLogic.todayBst(nowInstant).toString()

        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(colors.cp(colors.examCardBg))
                .cornerRadius(14.dp)
                .padding(10.dp)
                .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_EXAM))
        ) {
            if (subject != null) {
                val (dayStr, monthStr) = ExamExportUtils.formatDateBox(subject.examDate)
                val codeSuffix = subject.subjectCode.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()
                val status = ExamExportUtils.resolveSubjectStatus(subject, nowInstant)
                val isOngoing = status == ExamSubjectStatus.ONGOING
                val isTodayExam = subject.examDate.trim().take(10) == todayBstIso
                val liveFraction = ExamExportUtils.computeLiveExamProgressFraction(subject, nowInstant)

                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isOngoing) "LIVE EXAM$codeSuffix" else "EXAM ROUTINE$codeSuffix",
                        style = TextStyle(
                            color = colors.cp(colors.brandTealText),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        modifier = GlanceModifier.defaultWeight()
                    )
                    WidgetPillBadge(
                        text = if (isOngoing) "LIVE" else "$dayStr $monthStr",
                        bgColor = if (isOngoing) colors.brandTeal else colors.brandTealTint,
                        textColor = if (isOngoing) Color.White else colors.brandTealText,
                        fontSp = 8,
                        horizontalPadDp = 5,
                        verticalPadDp = 2
                    )
                }

                Spacer(modifier = GlanceModifier.height(4.dp))

                WidgetCustomText(
                    context = context,
                    text = subject.subjectName,
                    fontSp = 12f,
                    color = colors.textPrimary,
                    bold = true,
                    maxWidthDp = if (isNarrow) 190 else 280,
                    maxLines = 2
                )

                Spacer(modifier = GlanceModifier.height(5.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (subject.startTime.isNotBlank()) {
                        WidgetPillBadge(
                            text = AcademicScheduleLogic.formatTimeRange(subject.startTime, subject.endTime),
                            bgColor = colors.cardBg,
                            textColor = colors.textPrimary,
                            fontSp = 8,
                            horizontalPadDp = 5,
                            verticalPadDp = 2
                        )
                    }
                    if (subject.fullMarks.isNotBlank()) {
                        Spacer(modifier = GlanceModifier.width(4.dp))
                        WidgetPillBadge(
                            text = "Marks: ${subject.fullMarks}",
                            bgColor = colors.cardBg,
                            textColor = colors.textPrimary,
                            fontSp = 8,
                            horizontalPadDp = 5,
                            verticalPadDp = 2
                        )
                    }
                }

                if (subject.roomNo.isNotBlank()) {
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            provider = ImageProvider(R.drawable.ic_widget_building),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.cp(colors.textSecondary)),
                            modifier = GlanceModifier.size(11.dp)
                        )
                        Spacer(modifier = GlanceModifier.width(4.dp))
                        Text(
                            text = "Hall: ${subject.roomNo}",
                            style = TextStyle(
                                color = colors.cp(colors.textSecondary),
                                fontSize = 8.5.sp
                            ),
                            maxLines = 1
                        )
                    }
                }

                if (isTodayExam) {
                    val barFraction = when {
                        liveFraction != null -> liveFraction
                        status == ExamSubjectStatus.COMPLETED -> 1.0f
                        else -> 0.1f
                    }
                    val startInstant = ExamExportUtils.parseBstExamInstant(subject.examDate, subject.startTime, 9)
                    val endInstant = ExamExportUtils.parseBstExamInstant(subject.examDate, subject.endTime, 13)
                        ?: startInstant?.plusSeconds((subject.durationMinutes.takeIf { it > 0 } ?: 240) * 60L)
                    val targetMs = when {
                        isOngoing -> endInstant?.toEpochMilli()
                        status == ExamSubjectStatus.UPCOMING -> startInstant?.toEpochMilli()
                        else -> null
                    }
                    val remainingMs = targetMs?.let { (it - nowInstant.toEpochMilli()).coerceAtLeast(0L) }
                    val labelBn = when {
                        isOngoing && remainingMs != null -> AcademicScheduleLogic.formatRemainingLabelBn(remainingMs)
                        status == ExamSubjectStatus.UPCOMING && remainingMs != null && remainingMs > 0L ->
                            AcademicScheduleLogic.formatStartsInLabelBn(remainingMs)
                        status == ExamSubjectStatus.COMPLETED -> "সম্পন্ন হয়েছে"
                        else -> ""
                    }
                    Spacer(modifier = GlanceModifier.height(6.dp))
                    if (labelBn.isNotEmpty() || (targetMs != null && targetMs > nowInstant.toEpochMilli())) {
                        Row(
                            modifier = GlanceModifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (labelBn.isNotEmpty()) {
                                WidgetCustomText(
                                    context = context,
                                    text = labelBn,
                                    fontSp = 8.5f,
                                    color = colors.brandTealText,
                                    bold = true,
                                    maxWidthDp = if (isNarrow) 115 else 170,
                                    maxLines = 1,
                                    modifier = GlanceModifier.defaultWeight()
                                )
                            } else {
                                Spacer(modifier = GlanceModifier.defaultWeight())
                            }
                            if (targetMs != null && targetMs > nowInstant.toEpochMilli()) {
                                WidgetCountdownChronometer(
                                    context = context,
                                    targetEpochMs = targetMs,
                                    format = "%s",
                                    textColor = colors.brandTealText,
                                    fontSp = 8.5f
                                )
                            }
                        }
                        Spacer(modifier = GlanceModifier.height(3.dp))
                    }
                    val trackW = if (isNarrow) 172 else 252
                    val fillW = (trackW * barFraction).toInt().coerceIn(14, trackW)
                    Row(
                        modifier = GlanceModifier
                            .width(trackW.dp)
                            .height(4.dp)
                            .background(colors.cp(colors.brandTealTint))
                            .cornerRadius(2.dp)
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .width(fillW.dp)
                                .height(4.dp)
                                .background(colors.cp(colors.brandTeal))
                                .cornerRadius(2.dp)
                        ) {}
                    }
                }
            } else {
                Text(
                    text = "EXAM ROUTINE",
                    style = TextStyle(
                        color = colors.cp(colors.brandTealText),
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Spacer(modifier = GlanceModifier.height(3.dp))
                WidgetCustomText(
                    context = context,
                    text = examCountdown?.exam?.title ?: "No exam published",
                    fontSp = 11.5f,
                    color = colors.textPrimary,
                    bold = true,
                    maxWidthDp = if (isNarrow) 190 else 280,
                    maxLines = 2
                )
                if (examCountdown != null) {
                    Spacer(modifier = GlanceModifier.height(5.dp))
                    WidgetPillBadge(
                        text = "${examCountdown.daysRemaining}d · ${examCountdown.formattedDate}",
                        bgColor = colors.brandTealTint,
                        textColor = colors.brandTealText,
                        fontSp = 8
                    )
                }
            }
        }
    }

    @Composable
    private fun CalendarStatusModule(
        context: Context,
        snapshot: WidgetSnapshot,
        isNarrow: Boolean
    ) {
        val colors = snapshot.colors
        val today = AcademicScheduleLogic.todayBst()
        val monthData = AcademicCalendarLogic.buildMonthCalendar(
            yearMonth = YearMonth.from(today),
            dbHolidays = snapshot.holidays,
            googleHolidays = snapshot.googleHolidays,
            examGroups = snapshot.examGroups,
            examSubjects = snapshot.examSubjects
        )
        val events = monthData.eventsByDate[today.toString()].orEmpty()
        val bannerInfo = AcademicCalendarLogic.resolveDayBannerSummary(
            date = today,
            events = events,
            dbHolidays = snapshot.holidays
        )
        val holidayCountBn = AcademicScheduleLogic.toBengaliDigits(monthData.holidayCount.toString())
        val accentColor = when (bannerInfo.primaryType) {
            CalendarEventType.GENERAL, CalendarEventType.GOOGLE -> ResolvedWidgetColors.DOT_GENERAL
            CalendarEventType.EXECUTIVE -> ResolvedWidgetColors.DOT_EXECUTIVE
            CalendarEventType.OPTIONAL_MUSLIM -> ResolvedWidgetColors.DOT_MUSLIM
            CalendarEventType.OPTIONAL_HINDU -> ResolvedWidgetColors.DOT_HINDU
            CalendarEventType.COLLEGE -> ResolvedWidgetColors.DOT_COLLEGE
            CalendarEventType.EXAM -> ResolvedWidgetColors.DOT_EXAM
            CalendarEventType.WEEKEND -> ResolvedWidgetColors.DOT_WEEKEND
            null -> colors.brandTeal
        }

        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(colors.cp(colors.calBannerBg))
                .cornerRadius(14.dp)
                .padding(10.dp)
                .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_DASHBOARD))
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WidgetCustomText(
                    context = context,
                    text = "ক্যালেন্ডার · ${holidayCountBn}টি ছুটি",
                    fontSp = 10f,
                    color = colors.brandTealText,
                    bold = true,
                    maxWidthDp = 128,
                    modifier = GlanceModifier.defaultWeight()
                )
                WidgetPillBadge(
                    text = bannerInfo.badgeLabel,
                    bgColor = accentColor.copy(alpha = if (colors.isDark) 0.24f else 0.14f),
                    textColor = accentColor,
                    fontSp = 8,
                    horizontalPadDp = 5,
                    verticalPadDp = 2
                )
            }
            Spacer(modifier = GlanceModifier.height(4.dp))
            WidgetCustomText(
                context = context,
                text = bannerInfo.dateHeaderBn,
                fontSp = 10.5f,
                color = colors.textPrimary,
                bold = true,
                maxWidthDp = if (isNarrow) 185 else 270
            )
            Spacer(modifier = GlanceModifier.height(2.dp))
            WidgetCustomText(
                context = context,
                text = bannerInfo.mainReasonText,
                fontSp = 9.5f,
                color = colors.textSecondary,
                bold = false,
                maxWidthDp = if (isNarrow) 185 else 270,
                maxLines = 2
            )
        }
    }
}

class CombinedWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CombinedWidget()
}

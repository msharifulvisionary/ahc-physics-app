package com.example.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.itemsIndexed
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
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
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.ExamSubjectItem
import com.example.util.DeepLinkContract
import com.example.util.ExamExportUtils
import com.example.util.ExamSubjectStatus
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class StudyWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(250.dp, 180.dp), // 4x3 / Compact Full Width
            DpSize(310.dp, 215.dp), // 5x3 Full Width · Half Height
            DpSize(340.dp, 290.dp)  // 5x4+ Taller Resized
        )
    )

    companion object {
        val EXAM_DAY_OFFSET_KEY = intPreferencesKey("study_exam_day_offset")
        private val headerDateFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.US)
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = WidgetDataLoader.loadSnapshot(context, com.example.domain.model.WidgetType.STUDY)
        provideContent {
            val prefs = currentState<Preferences>()
            @Suppress("UNUSED_VARIABLE")
            val revision = prefs[WidgetDataLoader.REVISION_KEY]
            val dayOffset = (prefs[EXAM_DAY_OFFSET_KEY] ?: 0).coerceIn(-20, 40)
            StudyWidgetContent(context, snapshot, dayOffset)
        }
    }

    @Composable
    private fun StudyWidgetContent(
        context: Context,
        snapshot: WidgetSnapshot,
        dayOffset: Int
    ) {
        val colors = snapshot.colors
        val size = LocalSize.current
        val isNarrow = size.width < 275.dp
        val nowInstant = Instant.now()
        val todayBstIso = AcademicScheduleLogic.todayBst(nowInstant).toString()

        val sortedSubjects = snapshot.examSubjects.sortedWith(
            compareBy<ExamSubjectItem>(
                { it.examDate.trim().take(10) },
                { it.displayOrder },
                { AcademicScheduleLogic.parseLocalTime(it.startTime)?.toSecondOfDay() ?: Int.MAX_VALUE }
            )
        )
        val distinctExamDates = ExamExportUtils.resolveDistinctExamDates(sortedSubjects)
        val defaultIdx = ExamExportUtils.resolveDefaultExamDateIndex(distinctExamDates, nowInstant)
        val activeIdx = if (distinctExamDates.isNotEmpty()) {
            (defaultIdx + dayOffset).coerceIn(0, distinctExamDates.lastIndex)
        } else {
            0
        }
        val selectedDateIso = distinctExamDates.getOrNull(activeIdx)
        val selectedDateObj = selectedDateIso?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        val daySubjects = if (selectedDateIso != null) {
            sortedSubjects.filter { it.examDate.trim().take(10) == selectedDateIso }
        } else {
            emptyList()
        }

        // Live exam today (always surfaced prominently when active!)
        val liveExamToday = sortedSubjects.firstOrNull {
            ExamExportUtils.resolveSubjectStatus(it, nowInstant) == ExamSubjectStatus.ONGOING
        }
        val upcomingOtherDates = if (selectedDateIso != null) {
            sortedSubjects.filter { it.examDate.trim().take(10) > selectedDateIso }
        } else {
            emptyList()
        }

        val headerBadgeText = when {
            selectedDateObj != null -> {
                val dayShort = AcademicScheduleLogic.dayShortEn(selectedDateObj.dayOfWeek).uppercase(Locale.US)
                "$dayShort · ${selectedDateObj.format(headerDateFormatter)}"
            }
            else -> "${snapshot.prefs.academicYear.shortLabel} Yr"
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
                subtitle = "Exam Routine",
                colors = colors,
                isOffline = snapshot.isOffline,
                cacheAgeLabel = snapshot.cacheAgeLabel,
                compact = isNarrow,
                onHeaderClick = WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_EXAM)
            ) {
                if (distinctExamDates.size > 1) {
                    ExamDateSwitcherPill(
                        colors = colors,
                        label = headerBadgeText,
                        compact = isNarrow
                    )
                } else {
                    WidgetPillBadge(
                        text = headerBadgeText,
                        bgColor = colors.pillBg,
                        textColor = colors.textPrimary,
                        fontSp = 9
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            when {
                sortedSubjects.isNotEmpty() -> {
                    LazyColumn(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .defaultWeight()
                    ) {
                        if (liveExamToday != null && liveExamToday.examDate.trim().take(10) != selectedDateIso) {
                            item {
                                Column(modifier = GlanceModifier.fillMaxWidth()) {
                                    ExamSubjectCard(
                                        context = context,
                                        subject = liveExamToday,
                                        isTodayExam = true,
                                        nowInstant = nowInstant,
                                        compact = isNarrow,
                                        colors = colors
                                    )
                                    Spacer(modifier = GlanceModifier.height(8.dp))
                                }
                            }
                        }

                        itemsIndexed(daySubjects) { idx, subject ->
                            val isTodayExam = subject.examDate.trim().take(10) == todayBstIso
                            Column(modifier = GlanceModifier.fillMaxWidth()) {
                                ExamSubjectCard(
                                    context = context,
                                    subject = subject,
                                    isTodayExam = isTodayExam,
                                    nowInstant = nowInstant,
                                    compact = isNarrow,
                                    colors = colors
                                )
                                if (idx < daySubjects.lastIndex || upcomingOtherDates.isNotEmpty()) {
                                    Spacer(modifier = GlanceModifier.height(8.dp))
                                }
                            }
                        }

                        if (upcomingOtherDates.isNotEmpty()) {
                            item {
                                Column(
                                    modifier = GlanceModifier
                                        .fillMaxWidth()
                                        .padding(top = 2.dp, bottom = 4.dp)
                                ) {
                                    WidgetCustomText(
                                        context = context,
                                        text = "পরবর্তী পরীক্ষার সূচি",
                                        fontSp = 10f,
                                        color = colors.brandTealText,
                                        bold = true,
                                        maxWidthDp = 220
                                    )
                                }
                            }
                            itemsIndexed(upcomingOtherDates) { idx, nextSub ->
                                Column(modifier = GlanceModifier.fillMaxWidth()) {
                                    UpcomingExamCompactRow(
                                        context = context,
                                        subject = nextSub,
                                        colors = colors
                                    )
                                    if (idx < upcomingOtherDates.lastIndex) {
                                        Spacer(modifier = GlanceModifier.height(6.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                snapshot.nextExam != null -> {
                    val fallbackExam = snapshot.nextExam
                    LazyColumn(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .defaultWeight()
                    ) {
                        item {
                            Column(
                                modifier = GlanceModifier
                                    .fillMaxWidth()
                                    .background(colors.cp(colors.cardBg))
                                    .cornerRadius(14.dp)
                                    .padding(12.dp)
                                    .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_EXAM))
                            ) {
                                WidgetPillBadge(
                                    text = "UPCOMING EXAM",
                                    bgColor = colors.brandTealTint,
                                    textColor = colors.brandTealText,
                                    fontSp = 8
                                )
                                Spacer(modifier = GlanceModifier.height(5.dp))
                                WidgetCustomText(
                                    context = context,
                                    text = fallbackExam.exam.title,
                                    fontSp = 12.5f,
                                    color = colors.textPrimary,
                                    bold = true,
                                    maxWidthDp = 220,
                                    maxLines = 2
                                )
                                Spacer(modifier = GlanceModifier.height(4.dp))
                                Text(
                                    text = "${fallbackExam.formattedDate} · ${fallbackExam.daysRemaining}d left",
                                    style = TextStyle(
                                        color = colors.cp(colors.textSecondary),
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }
                    }
                }
                else -> {
                    Column(
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .background(colors.cp(colors.cardBg))
                            .cornerRadius(14.dp)
                            .padding(12.dp)
                            .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_EXAM)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        WidgetCustomText(
                            context = context,
                            text = if (!snapshot.isBackendConfigured) {
                                "Sync exam routine to view"
                            } else {
                                "No upcoming exams"
                            },
                            fontSp = 12f,
                            color = colors.textPrimary,
                            bold = true,
                            maxWidthDp = 200
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun ExamDateSwitcherPill(
        colors: ResolvedWidgetColors,
        label: String,
        compact: Boolean
    ) {
        Row(
            modifier = GlanceModifier
                .background(colors.cp(colors.cardBg))
                .cornerRadius(12.dp)
                .padding(horizontal = 4.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = GlanceModifier
                    .size(20.dp)
                    .cornerRadius(10.dp)
                    .clickable(actionRunCallback<PrevExamDateAction>()),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_chevron_left),
                    contentDescription = "Previous exam date",
                    colorFilter = ColorFilter.tint(colors.cp(colors.textSecondary)),
                    modifier = GlanceModifier.size(12.dp)
                )
            }
            Box(
                modifier = GlanceModifier
                    .clickable(actionRunCallback<ResetExamTodayAction>())
                    .padding(horizontal = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = TextStyle(
                        color = colors.cp(colors.textPrimary),
                        fontSize = if (compact) 8.5.sp else 9.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }
            Box(
                modifier = GlanceModifier
                    .size(20.dp)
                    .cornerRadius(10.dp)
                    .clickable(actionRunCallback<NextExamDateAction>()),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_chevron_right),
                    contentDescription = "Next exam date",
                    colorFilter = ColorFilter.tint(colors.cp(colors.textSecondary)),
                    modifier = GlanceModifier.size(12.dp)
                )
            }
        }
    }

    @Composable
    private fun ExamSubjectCard(
        context: Context,
        subject: ExamSubjectItem,
        isTodayExam: Boolean,
        nowInstant: Instant,
        compact: Boolean,
        colors: ResolvedWidgetColors
    ) {
        val (dayNum, monthStr) = ExamExportUtils.formatDateBox(subject.examDate)
        val weekdayUpper = runCatching {
            LocalDate.parse(subject.examDate.trim().take(10)).dayOfWeek.name.take(3)
        }.getOrDefault(subject.examDay.take(3).uppercase(Locale.US))
        val status = ExamExportUtils.resolveSubjectStatus(subject, nowInstant)
        val liveFraction = ExamExportUtils.computeLiveExamProgressFraction(subject, nowInstant)
        val isOngoing = status == ExamSubjectStatus.ONGOING

        val statusLabel = when (status) {
            ExamSubjectStatus.ONGOING -> "LIVE · চলমান"
            ExamSubjectStatus.COMPLETED -> "সম্পন্ন"
            ExamSubjectStatus.UPCOMING -> if (isTodayExam) "আজ পরীক্ষা" else ExamExportUtils.formatDaysRemainingLabel(subject, nowInstant)
        }
        val statusBg = when {
            isOngoing -> colors.brandTeal
            isTodayExam -> colors.brandTealTint
            status == ExamSubjectStatus.COMPLETED -> colors.pillBg
            else -> colors.brandTealTint
        }
        val statusFg = when {
            isOngoing -> Color.White
            status == ExamSubjectStatus.COMPLETED -> colors.textSecondary
            else -> colors.brandTealText
        }

        val timeLine = buildString {
            append(AcademicScheduleLogic.formatTimeRange(subject.startTime, subject.endTime))
            if (subject.durationMinutes > 0) {
                val hrs = subject.durationMinutes / 60
                val mins = subject.durationMinutes % 60
                if (mins == 0) append(" (${hrs}h)") else append(" (${hrs}h ${mins}m)")
            }
            if (subject.fullMarks.isNotBlank()) {
                append(" · Marks: ${subject.fullMarks}")
            }
        }

        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(colors.cp(if (isOngoing) colors.liveHighlightBg else colors.cardBg))
                .cornerRadius(14.dp)
                .padding(10.dp)
                .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_EXAM))
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Mint Date Block
                Column(
                    modifier = GlanceModifier
                        .width(if (compact) 46.dp else 56.dp)
                        .background(colors.cp(colors.examDateBoxBg))
                        .cornerRadius(11.dp)
                        .padding(horizontal = 4.dp, vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WidgetCustomText(
                        context = context,
                        text = dayNum,
                        fontSp = if (compact) 16f else 19f,
                        color = colors.brandTealText,
                        bold = true,
                        maxWidthDp = 44
                    )
                    Text(
                        text = monthStr,
                        style = TextStyle(
                            color = colors.cp(colors.brandTealText),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    if (weekdayUpper.isNotBlank()) {
                        Text(
                            text = weekdayUpper,
                            style = TextStyle(
                                color = colors.cp(colors.brandTealText),
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = GlanceModifier.width(9.dp))

                Column(modifier = GlanceModifier.defaultWeight()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        WidgetPillBadge(
                            text = statusLabel,
                            bgColor = statusBg,
                            textColor = statusFg,
                            fontSp = 8,
                            horizontalPadDp = 6,
                            verticalPadDp = 2
                        )
                        if (subject.subjectCode.isNotBlank()) {
                            Spacer(modifier = GlanceModifier.width(4.dp))
                            WidgetPillBadge(
                                text = subject.subjectCode,
                                bgColor = colors.infoBadgeBg,
                                textColor = colors.infoBadgeText,
                                fontSp = 8,
                                horizontalPadDp = 5,
                                verticalPadDp = 2
                            )
                        }
                        if (!compact && subject.subjectType.isNotBlank()) {
                            Spacer(modifier = GlanceModifier.width(4.dp))
                            WidgetPillBadge(
                                text = subject.subjectType,
                                bgColor = colors.warnBadgeBg,
                                textColor = colors.warnBadgeText,
                                fontSp = 8,
                                horizontalPadDp = 5,
                                verticalPadDp = 2
                            )
                        }
                    }

                    Spacer(modifier = GlanceModifier.height(4.dp))

                    WidgetCustomText(
                        context = context,
                        text = subject.subjectName,
                        fontSp = if (compact) 11f else 12f,
                        color = colors.textPrimary,
                        bold = true,
                        maxWidthDp = if (compact) 128 else 210,
                        maxLines = 2
                    )

                    Spacer(modifier = GlanceModifier.height(3.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            provider = ImageProvider(R.drawable.ic_widget_clock),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.cp(colors.textSecondary)),
                            modifier = GlanceModifier.size(11.dp)
                        )
                        Spacer(modifier = GlanceModifier.width(4.dp))
                        Text(
                            text = timeLine,
                            style = TextStyle(
                                color = colors.cp(colors.textSecondary),
                                fontSize = 9.sp
                            ),
                            maxLines = 1
                        )
                    }

                    if (subject.roomNo.isNotBlank()) {
                        Spacer(modifier = GlanceModifier.height(3.dp))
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
                                    fontSize = 9.sp
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Today's Exam Timeline / Progress Bar (without Download or Add-to-Calendar buttons)
            if (isTodayExam) {
                Spacer(modifier = GlanceModifier.height(7.dp))
                val barFraction = when {
                    liveFraction != null -> liveFraction
                    status == ExamSubjectStatus.COMPLETED -> 1.0f
                    else -> 0.08f
                }
                val startShort = AcademicScheduleLogic.formatShortTime(subject.startTime).ifBlank { "Start" }
                val endShort = AcademicScheduleLogic.formatShortTime(subject.endTime).ifBlank { "End" }
                val startInstant = ExamExportUtils.parseBstExamInstant(subject.examDate, subject.startTime, 9)
                val endInstant = ExamExportUtils.parseBstExamInstant(subject.examDate, subject.endTime, 13)
                    ?: startInstant?.plusSeconds((subject.durationMinutes.takeIf { it > 0 } ?: 240) * 60L)
                val countdownTargetMs = when {
                    isOngoing -> endInstant?.toEpochMilli()
                    status == ExamSubjectStatus.UPCOMING -> startInstant?.toEpochMilli()
                    else -> null
                }
                val remainingMs = countdownTargetMs?.let { (it - nowInstant.toEpochMilli()).coerceAtLeast(0L) }
                val timelineTitle = when {
                    isOngoing && remainingMs != null ->
                        "চলমান · ${AcademicScheduleLogic.formatRemainingLabelBn(remainingMs)} (${(barFraction * 100).toInt()}%)"
                    isOngoing -> "আজকের চলমান পরীক্ষা টাইমলাইন (${(barFraction * 100).toInt()}%)"
                    status == ExamSubjectStatus.COMPLETED -> "আজকের পরীক্ষা সম্পন্ন হয়েছে"
                    remainingMs != null && remainingMs > 0L ->
                        "আজকের পরীক্ষা · ${AcademicScheduleLogic.formatStartsInLabelBn(remainingMs)}"
                    else -> "আজকের পরীক্ষা টাইমলাইন · $startShort → $endShort"
                }

                Column(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(colors.cp(colors.subtleSurface))
                        .cornerRadius(9.dp)
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WidgetCustomText(
                            context = context,
                            text = timelineTitle,
                            fontSp = 8.5f,
                            color = colors.brandTealText,
                            bold = true,
                            maxWidthDp = if (compact) 132 else 198,
                            maxLines = 1,
                            modifier = GlanceModifier.defaultWeight()
                        )
                        if (countdownTargetMs != null && countdownTargetMs > nowInstant.toEpochMilli()) {
                            Spacer(modifier = GlanceModifier.width(4.dp))
                            WidgetCountdownChronometer(
                                context = context,
                                targetEpochMs = countdownTargetMs,
                                format = "%s",
                                textColor = colors.brandTealText,
                                fontSp = 8.5f
                            )
                        }
                    }
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    val trackWidthDp = if (compact) 172 else 252
                    val fillWidthDp = (trackWidthDp * barFraction).toInt().coerceIn(14, trackWidthDp)
                    Row(
                        modifier = GlanceModifier
                            .width(trackWidthDp.dp)
                            .height(4.dp)
                            .background(colors.cp(colors.brandTealTint))
                            .cornerRadius(2.dp)
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .width(fillWidthDp.dp)
                                .height(4.dp)
                                .background(colors.cp(colors.brandTeal))
                                .cornerRadius(2.dp)
                        ) {}
                    }
                }
            }
        }
    }

    @Composable
    private fun UpcomingExamCompactRow(
        context: Context,
        subject: ExamSubjectItem,
        colors: ResolvedWidgetColors
    ) {
        val (dayNum, monthStr) = ExamExportUtils.formatDateBox(subject.examDate)
        val timeShort = AcademicScheduleLogic.formatShortTime(subject.startTime)
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(colors.cp(colors.subtleSurface))
                .cornerRadius(12.dp)
                .padding(horizontal = 10.dp, vertical = 7.dp)
                .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_EXAM)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WidgetPillBadge(
                text = "$dayNum $monthStr",
                bgColor = colors.brandTealTint,
                textColor = colors.brandTealText,
                fontSp = 8,
                horizontalPadDp = 6,
                verticalPadDp = 2
            )
            Spacer(modifier = GlanceModifier.width(8.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                WidgetCustomText(
                    context = context,
                    text = subject.subjectName,
                    fontSp = 11f,
                    color = colors.textPrimary,
                    bold = true,
                    maxWidthDp = 160,
                    maxLines = 1
                )
                val metaText = buildString {
                    if (subject.subjectCode.isNotBlank()) append(subject.subjectCode)
                    if (timeShort.isNotBlank()) {
                        if (isNotEmpty()) append(" · ")
                        append(timeShort)
                    }
                    if (subject.roomNo.isNotBlank()) {
                        if (isNotEmpty()) append(" · ")
                        append(subject.roomNo)
                    }
                }
                if (metaText.isNotBlank()) {
                    Text(
                        text = metaText,
                        style = TextStyle(
                            color = colors.cp(colors.textSecondary),
                            fontSize = 8.5.sp
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

class PrevExamDateAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        updateAppWidgetState(context, glanceId) { prefs ->
            val current = prefs[StudyWidget.EXAM_DAY_OFFSET_KEY] ?: 0
            prefs[StudyWidget.EXAM_DAY_OFFSET_KEY] = (current - 1).coerceAtLeast(-20)
        }
        StudyWidget().update(context, glanceId)
    }
}

class NextExamDateAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        updateAppWidgetState(context, glanceId) { prefs ->
            val current = prefs[StudyWidget.EXAM_DAY_OFFSET_KEY] ?: 0
            prefs[StudyWidget.EXAM_DAY_OFFSET_KEY] = (current + 1).coerceAtMost(40)
        }
        StudyWidget().update(context, glanceId)
    }
}

class ResetExamTodayAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        updateAppWidgetState(context, glanceId) { prefs ->
            prefs[StudyWidget.EXAM_DAY_OFFSET_KEY] = 0
        }
        StudyWidget().update(context, glanceId)
    }
}

class StudyWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StudyWidget()
}

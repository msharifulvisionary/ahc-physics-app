package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.AcademicCalendarLogic
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.CalendarDayEvent
import com.example.domain.model.CalendarEventType
import com.example.domain.model.ClassRoutine
import com.example.domain.model.ClassType
import com.example.domain.model.ExamSubjectItem
import com.example.domain.model.HolidayScheduleLogic
import com.example.domain.model.NoticeCategory
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.FrauncesFont
import com.example.ui.viewmodel.AppUiState
import com.example.util.ExamExportUtils
import com.example.util.ExamSubjectStatus
import com.example.util.ExternalLinks
import com.example.widget.ResolvedWidgetColors
import com.example.widget.WidgetThemeEngine
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun previewFont(text: String): FontFamily =
    if (AcademicScheduleLogic.containsBengaliScript(text)) AnekBanglaFont else FrauncesFont

@Composable
private fun rememberPreviewColors(uiState: AppUiState): ResolvedWidgetColors {
    val context = LocalContext.current
    val prefs = uiState.preferences
    return remember(prefs.widgetTheme, prefs.widgetOpacity) {
        WidgetThemeEngine.resolveColors(
            context = context,
            themeMode = prefs.widgetTheme,
            opacity = prefs.widgetOpacity
        )
    }
}

@Composable
private fun PreviewUnifiedShell(
    subtitle: String,
    colors: ResolvedWidgetColors,
    testTag: String,
    rightSlot: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.outerBg,
        border = BorderStroke(1.dp, colors.outerBorder),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Teal Atom Logo (28dp, radius 8dp)
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.brandTeal),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_widget_atom_white),
                        contentDescription = "AHC Physics",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(9.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AHC Physics",
                        color = colors.textPrimary,
                        fontFamily = FrauncesFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        color = colors.textSecondary,
                        fontFamily = previewFont(subtitle),
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                rightSlot()
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(colors.pillBg)
                        .border(0.75.dp, colors.cardBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            content()
        }
    }
}

@Composable
private fun PreviewPillBadge(
    text: String,
    bgColor: Color,
    textColor: Color,
    fontSizeSp: Float = 9f,
    bold: Boolean = true
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 7.dp, vertical = 2.5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontFamily = previewFont(text),
            fontSize = fontSizeSp.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun RoutineWidgetPreview(uiState: AppUiState) {
    val colors = rememberPreviewColors(uiState)
    val prefs = uiState.preferences
    var dayOffset by remember { mutableIntStateOf(0) }
    val selectedDate = LocalDate.now().plusDays(dayOffset.toLong())
    val dateHeader = remember { DateTimeFormatter.ofPattern("d MMM", Locale.US) }
    val dayLabel = "${AcademicScheduleLogic.dayShortEn(selectedDate.dayOfWeek).uppercase(Locale.US)} · ${selectedDate.format(dateHeader)}"

    val previewList = if (dayOffset == 0 && uiState.todayHighlight.orderedToday.isNotEmpty()) {
        uiState.todayHighlight.orderedToday
    } else {
        uiState.routines.filter { it.dayOfWeek == selectedDate.dayOfWeek.value }
            .sortedWith(compareBy<ClassRoutine>({ AcademicScheduleLogic.parseLocalTime(it.startTime) ?: LocalTime.MAX }, { it.sortOrder }))
    }
    val selectedHoliday = HolidayScheduleLogic.resolveDayHolidayStatus(selectedDate, uiState.holidays)
    val showTeacher = prefs.showTeacherAndRoom && !prefs.compactWidgetMode

    PreviewUnifiedShell(
        subtitle = "Class Routine",
        colors = colors,
        testTag = "preview_routine_widget",
        rightSlot = {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.cardBg)
                    .border(0.8.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = "Previous day",
                    tint = colors.textSecondary,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(16.dp)
                        .clickable { dayOffset = (dayOffset - 1).coerceAtLeast(-3) }
                        .testTag("preview_routine_prev_day")
                )
                Text(
                    text = dayLabel,
                    color = colors.textPrimary,
                    fontFamily = FrauncesFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Next day",
                    tint = colors.textSecondary,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(16.dp)
                        .clickable { dayOffset = (dayOffset + 1).coerceAtMost(6) }
                        .testTag("preview_routine_next_day")
                )
            }
        }
    ) {
        val sampleFallback = listOf(
            ClassRoutine("sr1", prefs.academicYear.code, prefs.academicSession, selectedDate.dayOfWeek.value, "Classical Mechanics", "PHY-201", "EA (Ebona Aziz Sohel)", "", "09:00", "09:45", ClassType.THEORY, ""),
            ClassRoutine("sr2", prefs.academicYear.code, prefs.academicSession, selectedDate.dayOfWeek.value, "Optics & Waves", "PHY-203", "MR (Motiur Rahman)", "", "10:30", "11:15", ClassType.THEORY, ""),
            ClassRoutine("sr3", prefs.academicYear.code, prefs.academicSession, selectedDate.dayOfWeek.value, "Electricity & Magnetism", "PHY-205", "RN (Rafiqun Nahar)", "", "11:15", "12:00", ClassType.THEORY, "")
        )
        val hasRealData = uiState.routines.isNotEmpty()
        val displayRows = when {
            selectedHoliday.isClosedDay && hasRealData -> emptyList()
            previewList.isNotEmpty() -> previewList.take(if (prefs.compactWidgetMode) 2 else 3)
            !hasRealData && dayOffset == 0 -> sampleFallback.take(if (prefs.compactWidgetMode) 2 else 3)
            else -> emptyList()
        }

        if (selectedHoliday.isClosedDay && hasRealData) {
            val nextClass = AcademicScheduleLogic.findNextScheduledClass(uiState.routines, uiState.holidays, selectedDate)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.subtleSurface)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PreviewPillBadge("Off Day", colors.brandTealTint, colors.brandTealText)
                Text(
                    text = selectedHoliday.homeClosureReason.ifBlank { "আজ নিয়মিত ক্লাস নেই" },
                    color = colors.textPrimary,
                    fontFamily = previewFont(selectedHoliday.homeClosureReason),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp
                )
                if (nextClass != null) {
                    val (d, r) = nextClass
                    Text(
                        text = "Next class: ${AcademicScheduleLogic.dayShortEn(d.dayOfWeek)} ${AcademicScheduleLogic.formatShortTime(r.startTime)} · ${r.subjectName}",
                        color = colors.textSecondary,
                        fontFamily = FrauncesFont,
                        fontSize = 9.5.sp
                    )
                }
            }
        } else if (displayRows.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.cardBg)
                    .border(0.8.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No classes scheduled",
                    color = colors.textSecondary,
                    fontFamily = FrauncesFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        } else {
            displayRows.forEachIndexed { idx, routine ->
                val isLive = (dayOffset == 0 && routine.id == uiState.todayHighlight.currentClass?.id) ||
                    (!hasRealData && idx == 0)
                val isNext = !isLive && dayOffset == 0 && uiState.todayHighlight.currentClass == null &&
                    routine.id == uiState.todayHighlight.nextClass?.id
                val progress = if (dayOffset == 0 && routine.id == uiState.todayHighlight.currentClass?.id) {
                    AcademicScheduleLogic.computeLiveClassProgressFraction(routine) ?: 0.55f
                } else if (!hasRealData && idx == 0) {
                    0.55f
                } else {
                    null
                }
                val cleanTeacher = AcademicScheduleLogic.cleanTeacherDisplayName(routine.teacherName)
                val initials = AcademicScheduleLogic.teacherInitials(routine.teacherName)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isLive) colors.liveHighlightBg else colors.cardBg)
                        .border(0.8.dp, if (isLive) colors.liveHighlightBorder else colors.cardBorder, RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isLive) {
                            Box(
                                modifier = Modifier
                                    .width(3.5.dp)
                                    .fillMaxHeight()
                                    .background(colors.brandTeal)
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                        } else {
                            Spacer(modifier = Modifier.width(10.dp))
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val badgeText = when {
                                isLive -> "P${idx + 1} · LIVE"
                                isNext -> "P${idx + 1} · NEXT"
                                else -> "P${idx + 1}"
                            }
                            PreviewPillBadge(
                                text = badgeText,
                                bgColor = if (isLive) colors.brandTeal else if (isNext) colors.brandTealTint else colors.pillBg,
                                textColor = if (isLive) Color.White else if (isNext) colors.brandTealText else colors.textSecondary,
                                fontSizeSp = 8.5f
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = AcademicScheduleLogic.formatTimeRange(routine.startTime, routine.endTime),
                                color = colors.textSecondary,
                                fontFamily = FrauncesFont,
                                fontSize = 9.5.sp,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = routine.subjectName,
                                color = colors.textPrimary,
                                fontFamily = previewFont(routine.subjectName),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (showTeacher && cleanTeacher.isNotBlank()) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(if (isLive) colors.brandTealTint else colors.avatarBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initials,
                                        color = if (isLive) colors.brandTealText else colors.avatarText,
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = cleanTeacher,
                                    color = colors.textSecondary,
                                    fontFamily = previewFont(cleanTeacher),
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.width(70.dp)
                                )
                            }
                        }
                    }
                    if (progress != null) {
                        LinearProgressIndicator(
                            progress = { progress },
                            color = colors.brandTeal,
                            trackColor = colors.brandTealTint,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp, end = 10.dp, bottom = 5.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NoticeWidgetPreview(uiState: AppUiState) {
    val colors = rememberPreviewColors(uiState)
    val prefs = uiState.preferences
    val notices = if (prefs.importantNoticesOnly) {
        uiState.notices.filter { it.category == NoticeCategory.IMPORTANT }.ifEmpty { uiState.notices }
    } else {
        uiState.notices
    }.take(if (prefs.compactWidgetMode) 1 else 2)

    val countPill = "${(if (uiState.notices.isNotEmpty()) uiState.notices.size else 2).coerceAtMost(9)} NEW"

    PreviewUnifiedShell(
        subtitle = "Notice Board",
        colors = colors,
        testTag = "preview_notice_widget",
        rightSlot = {
            PreviewPillBadge(
                text = countPill,
                bgColor = colors.brandTealTint,
                textColor = colors.brandTealText,
                fontSizeSp = 9f
            )
        }
    ) {
        if (notices.isEmpty()) {
            PreviewNoticeCard(
                serial = "#7",
                badgeLabel = "IMAGE",
                isPdf = false,
                isImportant = true,
                dateLabel = "15 Oct 2026",
                title = "Durga Puja class suspension & office closure notice",
                summary = "Both buildings remain closed during vacation dates.",
                hasAttachment = true,
                colors = colors
            )
            if (!prefs.compactWidgetMode) {
                PreviewNoticeCard(
                    serial = "#8",
                    badgeLabel = "PDF",
                    isPdf = true,
                    isImportant = false,
                    dateLabel = "31 Jul 2026",
                    title = "Mandatory Functional English (Paper-I) course added",
                    summary = "Effective for NU Honours 2nd Year session 2024-25.",
                    hasAttachment = true,
                    colors = colors
                )
            }
        } else {
            notices.forEachIndexed { idx, notice ->
                val isPdf = ExternalLinks.isPdfUrl(notice.attachmentUrl)
                val hasAttachment = ExternalLinks.resolveMediaUrl(notice.attachmentUrl) != null
                val isBn = AcademicScheduleLogic.containsBengaliScript(notice.title)
                val isImportant = notice.category == NoticeCategory.IMPORTANT
                val badge = when {
                    isPdf -> "PDF"
                    hasAttachment -> "IMAGE"
                    isImportant -> if (isBn) "জরুরি" else "URGENT"
                    else -> if (isBn) "নোটিশ" else "NOTICE"
                }
                val dateLabel = if (isBn) {
                    AcademicScheduleLogic.formatBengaliDate(notice.publishedAt)
                } else {
                    AcademicScheduleLogic.formatDisplayDate(notice.publishedAt)
                }
                val serial = if (isBn) "#${AcademicScheduleLogic.toBengaliDigits((idx + 1).toString())}" else "#${idx + 1}"
                PreviewNoticeCard(
                    serial = serial,
                    badgeLabel = badge,
                    isPdf = isPdf,
                    isImportant = isImportant,
                    dateLabel = dateLabel,
                    title = notice.title,
                    summary = notice.summary,
                    hasAttachment = hasAttachment,
                    colors = colors
                )
            }
        }
    }
}

@Composable
private fun PreviewNoticeCard(
    serial: String,
    badgeLabel: String,
    isPdf: Boolean,
    isImportant: Boolean,
    dateLabel: String,
    title: String,
    summary: String,
    hasAttachment: Boolean,
    colors: ResolvedWidgetColors
) {
    val isBn = AcademicScheduleLogic.containsBengaliScript(title)
    val railColor = if (isImportant) colors.urgentAccent else colors.brandTeal

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(14.dp))
            .background(colors.cardBg)
            .border(0.8.dp, colors.cardBorder, RoundedCornerShape(14.dp))
    ) {
        Box(
            modifier = Modifier
                .width(3.5.dp)
                .fillMaxHeight()
                .background(railColor)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PreviewPillBadge(serial, colors.pillBg, colors.textSecondary, 8f)
                Spacer(modifier = Modifier.width(5.dp))
                PreviewPillBadge(
                    badgeLabel,
                    if (isPdf) colors.noticePdfBg else colors.urgentBadgeBg,
                    if (isPdf) colors.noticePdfText else colors.urgentBadgeText,
                    8f
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = dateLabel,
                    color = colors.textMuted,
                    fontFamily = previewFont(dateLabel),
                    fontSize = 8.5.sp
                )
            }
            Text(
                text = title,
                color = colors.textPrimary,
                fontFamily = previewFont(title),
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (summary.isNotBlank()) {
                Text(
                    text = summary,
                    color = colors.textSecondary,
                    fontFamily = previewFont(summary),
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val viewLabel = when {
                    isPdf && isBn -> "পিডিএফ দেখুন"
                    isPdf -> "View PDF"
                    isBn -> "দেখুন"
                    else -> "View"
                }
                PreviewActionPill(
                    icon = if (isPdf) Icons.Rounded.Description else Icons.Rounded.Visibility,
                    label = viewLabel,
                    colors = colors
                )
                if (hasAttachment) {
                    PreviewActionPill(
                        icon = Icons.Rounded.Download,
                        label = if (isBn) "ডাউনলোড" else "Download",
                        colors = colors
                    )
                }
                PreviewActionPill(
                    icon = Icons.Rounded.Share,
                    label = if (isBn) "শেয়ার" else "Share",
                    colors = colors
                )
            }
        }
    }
}

@Composable
private fun PreviewActionPill(
    icon: ImageVector,
    label: String,
    colors: ResolvedWidgetColors
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(colors.subtleSurface)
            .border(0.6.dp, colors.cardBorder, RoundedCornerShape(7.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(11.dp)
        )
        Text(
            text = label,
            color = colors.textPrimary,
            fontFamily = previewFont(label),
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
fun StudyWidgetPreview(uiState: AppUiState) {
    val colors = rememberPreviewColors(uiState)
    val prefs = uiState.preferences
    val nowInstant = Instant.now()
    val subject = uiState.examSubjects.firstOrNull {
        ExamExportUtils.resolveSubjectStatus(it, nowInstant) != ExamSubjectStatus.COMPLETED
    } ?: uiState.examSubjects.lastOrNull()
    val prevSubject = uiState.examSubjects.lastOrNull {
        ExamExportUtils.resolveSubjectStatus(it, nowInstant) == ExamSubjectStatus.COMPLETED
    }?.takeIf { it.id != subject?.id }

    val displaySubject = subject ?: ExamSubjectItem(
        id = "preview_es",
        examId = "",
        subjectName = uiState.upcomingExamCountdown?.exam?.title ?: "Information & Communication Tech",
        subjectCode = "216601",
        subjectType = "Non-Major",
        examDate = "2026-08-04",
        examDay = "TUESDAY",
        startTime = "2:00 PM",
        endTime = "5:00 PM",
        durationMinutes = 180,
        roomNo = "Shah Sultan College",
        fullMarks = "60",
        syllabusJson = "",
        slug = ""
    )

    val (dayNum, monthStr) = ExamExportUtils.formatDateBox(displaySubject.examDate)
    val weekdayUpper = runCatching {
        LocalDate.parse(displaySubject.examDate.trim().take(10)).dayOfWeek.name
    }.getOrDefault(displaySubject.examDay.uppercase(Locale.US))

    val timeSummary = buildString {
        append(AcademicScheduleLogic.formatTimeRange(displaySubject.startTime, displaySubject.endTime))
        if (displaySubject.durationMinutes > 0) {
            append(" (${displaySubject.durationMinutes / 60} hr)")
        }
        if (displaySubject.fullMarks.isNotBlank()) {
            append(" · Marks: ${displaySubject.fullMarks}")
        }
    }

    PreviewUnifiedShell(
        subtitle = "Exam Routine",
        colors = colors,
        testTag = "preview_study_widget",
        rightSlot = {
            PreviewPillBadge(
                text = "${prefs.academicYear.shortLabel} Yr · ${prefs.academicSession}",
                bgColor = colors.pillBg,
                textColor = colors.textPrimary,
                fontSizeSp = 9f
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(colors.cardBg)
                .border(0.8.dp, colors.cardBorder, RoundedCornerShape(14.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Mint Left Date Block
                Column(
                    modifier = Modifier
                        .width(62.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.examDateBoxBg)
                        .border(0.8.dp, colors.examDateBoxBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 6.dp, vertical = 9.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = dayNum,
                        color = colors.brandTealText,
                        fontFamily = FrauncesFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp
                    )
                    Text(
                        text = monthStr,
                        color = colors.brandTealText,
                        fontFamily = FrauncesFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                    if (weekdayUpper.isNotBlank()) {
                        Text(
                            text = weekdayUpper,
                            color = colors.brandTealText,
                            fontFamily = FrauncesFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 7.5.sp,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (displaySubject.subjectType.isNotBlank()) {
                            PreviewPillBadge(displaySubject.subjectType, colors.warnBadgeBg, colors.warnBadgeText, 8f)
                        }
                        if (displaySubject.subjectCode.isNotBlank()) {
                            PreviewPillBadge(displaySubject.subjectCode, colors.infoBadgeBg, colors.infoBadgeText, 8f)
                        }
                        PreviewPillBadge("UPCOMING", colors.brandTealTint, colors.brandTealText, 8f)
                    }
                    Text(
                        text = displaySubject.subjectName,
                        color = colors.textPrimary,
                        fontFamily = previewFont(displaySubject.subjectName),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = timeSummary,
                            color = colors.textSecondary,
                            fontFamily = FrauncesFont,
                            fontSize = 9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (displaySubject.roomNo.isNotBlank()) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "Hall: ${displaySubject.roomNo}",
                                color = colors.textSecondary,
                                fontFamily = previewFont(displaySubject.roomNo),
                                fontSize = 9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.EventAvailable,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            if (!prefs.compactWidgetMode && prevSubject != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(colors.divider)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.subtleSurface)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EventAvailable,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = "Prev: ${prevSubject.examDate} · ${prevSubject.subjectCode} · ${prevSubject.subjectName}",
                        color = colors.textSecondary,
                        fontFamily = previewFont(prevSubject.subjectName),
                        fontSize = 8.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun CombinedWidgetPreview(uiState: AppUiState) {
    val colors = rememberPreviewColors(uiState)
    val prefs = uiState.preferences
    val latestNotice = uiState.notices.firstOrNull { it.category == NoticeCategory.IMPORTANT }
        ?: uiState.notices.firstOrNull()
    val spotlight = uiState.todayHighlight.currentClass
        ?: uiState.todayHighlight.nextClass
        ?: uiState.todayHighlight.orderedToday.firstOrNull()
    val isExamWeek = AcademicScheduleLogic.isExamWeekActive(uiState.examSubjects, uiState.exams)
    val examSubject = uiState.examSubjects.firstOrNull {
        ExamExportUtils.resolveSubjectStatus(it) != ExamSubjectStatus.COMPLETED
    } ?: uiState.examSubjects.firstOrNull()

    val syncedLabel = if (uiState.syncMetadata.lastSuccessEpochMs > 0L) {
        Instant.ofEpochMilli(uiState.syncMetadata.lastSuccessEpochMs)
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("'Synced' h:mm a", Locale.US))
    } else {
        "Synced now"
    }

    PreviewUnifiedShell(
        subtitle = "Master Hub",
        colors = colors,
        testTag = "preview_combined_widget",
        rightSlot = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PreviewPillBadge(
                    text = "${prefs.academicYear.shortLabel} Yr · ${prefs.academicSession}",
                    bgColor = colors.brandTealTint,
                    textColor = colors.brandTealText,
                    fontSizeSp = 9f
                )
                Text(
                    text = syncedLabel,
                    color = colors.textMuted,
                    fontFamily = FrauncesFont,
                    fontSize = 8.5.sp,
                    maxLines = 1
                )
            }
        }
    ) {
        // 1. Notice Bento Strip
        val isPdf = latestNotice != null && ExternalLinks.isPdfUrl(latestNotice.attachmentUrl)
        val badgeText = when {
            isPdf -> "PDF"
            latestNotice != null && latestNotice.attachmentUrl.isNotBlank() -> "IMG"
            else -> "NOTICE"
        }
        val noticeTitle = latestNotice?.title ?: "Mandatory Functional English (Paper-I) course info"
        val noticeDate = latestNotice?.let { AcademicScheduleLogic.formatDisplayDate(it.publishedAt) } ?: "31 Jul"

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.noticeStripBg)
                .border(0.8.dp, colors.noticeStripBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PreviewPillBadge(badgeText, colors.noticePdfBg, colors.noticePdfText, 8f)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = noticeTitle,
                color = colors.textPrimary,
                fontFamily = previewFont(noticeTitle),
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = noticeDate,
                color = colors.textSecondary,
                fontFamily = previewFont(noticeDate),
                fontSize = 9.sp
            )
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(13.dp)
            )
        }

        // 2. Bottom Equal-Width Split Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Left: Next Class / Exam Mode / Holiday
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.liveHighlightBg)
                    .border(0.8.dp, colors.liveHighlightBorder, RoundedCornerShape(14.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                when {
                    isExamWeek -> {
                        Text(
                            text = "EXAM MODE",
                            color = colors.brandTealText,
                            fontFamily = FrauncesFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.5.sp
                        )
                        Text(
                            text = uiState.examGallery.firstOrNull()?.title ?: "Admit Card & Seat Plan",
                            color = colors.textPrimary,
                            fontFamily = previewFont(uiState.examGallery.firstOrNull()?.title ?: "Admit"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        PreviewPillBadge(
                            text = examSubject?.roomNo?.takeIf { it.isNotBlank() } ?: "View Exam Desk",
                            bgColor = colors.cardBg,
                            textColor = colors.brandTealText,
                            fontSizeSp = 8f
                        )
                    }
                    uiState.todayHolidayStatus.isClosedDay -> {
                        val nextScheduled = AcademicScheduleLogic.findNextScheduledClass(uiState.routines, uiState.holidays)
                        Text(
                            text = "HOLIDAY",
                            color = colors.brandTealText,
                            fontFamily = FrauncesFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.5.sp
                        )
                        Text(
                            text = uiState.todayHolidayStatus.homeClosureReason.ifBlank { "Off Day" },
                            color = colors.textPrimary,
                            fontFamily = previewFont(uiState.todayHolidayStatus.homeClosureReason),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (nextScheduled != null) {
                            val (d, r) = nextScheduled
                            PreviewPillBadge(
                                text = "Next: ${AcademicScheduleLogic.dayShortEn(d.dayOfWeek)} ${AcademicScheduleLogic.formatShortTime(r.startTime)}",
                                bgColor = colors.cardBg,
                                textColor = colors.brandTealText,
                                fontSizeSp = 8f
                            )
                        }
                    }
                    else -> {
                        val periodLabel = when {
                            uiState.todayHighlight.currentClass != null -> "LIVE NOW · P1"
                            else -> "NEXT CLASS · P1"
                        }
                        val teacherClean = AcademicScheduleLogic.cleanTeacherDisplayName(
                            spotlight?.teacherName ?: "Ebona Aziz Sohel"
                        )
                        val teacherInit = AcademicScheduleLogic.teacherInitials(
                            spotlight?.teacherName ?: "Ebona Aziz Sohel"
                        )
                        Text(
                            text = periodLabel,
                            color = colors.brandTealText,
                            fontFamily = FrauncesFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.5.sp
                        )
                        Text(
                            text = spotlight?.subjectName ?: "Classical Mechanics",
                            color = colors.textPrimary,
                            fontFamily = previewFont(spotlight?.subjectName ?: "Classical"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        PreviewPillBadge(
                            text = spotlight?.let { AcademicScheduleLogic.formatTimeRange(it.startTime, it.endTime) }
                                ?: "9:00 – 9:45 AM",
                            bgColor = colors.pillBg,
                            textColor = colors.textSecondary,
                            fontSizeSp = 8f
                        )
                        if (teacherClean.isNotBlank()) {
                            PreviewPillBadge(
                                text = "$teacherInit · $teacherClean",
                                bgColor = colors.cardBg,
                                textColor = colors.brandTealText,
                                fontSizeSp = 8f
                            )
                        }
                    }
                }
            }

            // Right: Exam Routine
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.examCardBg)
                    .border(0.8.dp, colors.examCardBorder, RoundedCornerShape(14.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                val codeSuffix = examSubject?.subjectCode?.takeIf { it.isNotBlank() }?.let { " · $it" } ?: " · 216601"
                val titleText = examSubject?.subjectName
                    ?: uiState.upcomingExamCountdown?.exam?.title
                    ?: "Information & Comm. Tech"
                val (dayStr, monthStr) = ExamExportUtils.formatDateBox(examSubject?.examDate ?: "2026-08-04")
                val timeChip = examSubject?.startTime?.takeIf { it.isNotBlank() }
                    ?.let { AcademicScheduleLogic.formatShortTime(it) } ?: "2:00 PM"
                val marksChip = examSubject?.fullMarks?.takeIf { it.isNotBlank() }?.let { "Marks: $it" } ?: "Marks: 60"
                val hallText = examSubject?.roomNo?.takeIf { it.isNotBlank() } ?: "Shah Sultan College"

                Text(
                    text = "EXAM ROUTINE$codeSuffix",
                    color = colors.brandTealText,
                    fontFamily = FrauncesFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.5.sp
                )
                Text(
                    text = titleText,
                    color = colors.textPrimary,
                    fontFamily = previewFont(titleText),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    PreviewPillBadge("$dayStr $monthStr", colors.brandTealTint, colors.brandTealText, 7.5f)
                    PreviewPillBadge(timeChip, colors.cardBg, colors.textPrimary, 7.5f)
                    PreviewPillBadge(marksChip, colors.cardBg, colors.textPrimary, 7.5f)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Apartment,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = "Hall: $hallText",
                        color = colors.textSecondary,
                        fontFamily = previewFont(hallText),
                        fontSize = 8.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun previewDotColor(type: CalendarEventType): Color = when (type) {
    CalendarEventType.GENERAL, CalendarEventType.GOOGLE -> ResolvedWidgetColors.DOT_GENERAL
    CalendarEventType.EXECUTIVE -> ResolvedWidgetColors.DOT_EXECUTIVE
    CalendarEventType.OPTIONAL_MUSLIM -> ResolvedWidgetColors.DOT_MUSLIM
    CalendarEventType.OPTIONAL_HINDU -> ResolvedWidgetColors.DOT_HINDU
    CalendarEventType.COLLEGE -> ResolvedWidgetColors.DOT_COLLEGE
    CalendarEventType.EXAM -> ResolvedWidgetColors.DOT_EXAM
    CalendarEventType.WEEKEND -> ResolvedWidgetColors.DOT_WEEKEND
}

@Composable
fun CalendarWidgetPreview(uiState: AppUiState) {
    val colors = rememberPreviewColors(uiState)
    val prefs = uiState.preferences
    val todayDate = remember { LocalDate.now() }
    var monthOffset by remember { mutableIntStateOf(0) }
    val visibleMonth = remember(todayDate, monthOffset) {
        YearMonth.from(todayDate).plusMonths(monthOffset.toLong())
    }
    var selectedDateIso by androidx.compose.runtime.saveable.rememberSaveable {
        androidx.compose.runtime.mutableStateOf(todayDate.toString())
    }

    val monthData = remember(visibleMonth, uiState.holidays, uiState.googleHolidays, uiState.examGroups, uiState.examSubjects) {
        AcademicCalendarLogic.buildMonthCalendar(
            yearMonth = visibleMonth,
            dbHolidays = uiState.holidays,
            googleHolidays = uiState.googleHolidays,
            examGroups = uiState.examGroups,
            examSubjects = uiState.examSubjects
        )
    }
    val cells = remember(visibleMonth) { AcademicCalendarLogic.buildMonthCells(visibleMonth) }
    val rows = remember(cells) { cells.chunked(7).take(6) }
    val isoFormatter = remember { DateTimeFormatter.ISO_LOCAL_DATE }

    val parsedSelected = remember(selectedDateIso, visibleMonth) {
        runCatching { LocalDate.parse(selectedDateIso, isoFormatter) }.getOrNull()
    }
    val activeSelected = when {
        parsedSelected != null && YearMonth.from(parsedSelected) == visibleMonth -> parsedSelected
        YearMonth.from(todayDate) == visibleMonth -> todayDate
        else -> visibleMonth.atDay(1)
    }
    val activeSelectedIso = activeSelected.format(isoFormatter)
    val selectedEvents = monthData.eventsByDate[activeSelectedIso].orEmpty()
    val bannerInfo = AcademicCalendarLogic.resolveDayBannerSummary(
        date = activeSelected,
        events = selectedEvents,
        dbHolidays = uiState.holidays
    )

    val holidayCountBn = AcademicScheduleLogic.toBengaliDigits(monthData.holidayCount.toString())
    val subtitle = "একাডেমিক ক্যালেন্ডার · ${holidayCountBn}টি ছুটি"
    val monthTitle = AcademicCalendarLogic.formatMonthYearBn(visibleMonth)

    PreviewUnifiedShell(
        subtitle = subtitle,
        colors = colors,
        testTag = "preview_calendar_widget",
        rightSlot = {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.pillBg)
                    .border(0.75.dp, colors.cardBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = "Previous month",
                    tint = colors.textSecondary,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(15.dp)
                        .clickable {
                            monthOffset = (monthOffset - 1).coerceAtLeast(-12)
                            val target = YearMonth.from(todayDate).plusMonths(monthOffset.toLong())
                            selectedDateIso = if (monthOffset == 0) todayDate.toString() else target.atDay(1).toString()
                        }
                        .testTag("preview_calendar_prev_month")
                )
                Text(
                    text = monthTitle,
                    color = colors.textPrimary,
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    modifier = Modifier
                        .clickable {
                            monthOffset = 0
                            selectedDateIso = todayDate.toString()
                        }
                        .padding(horizontal = 4.dp)
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Next month",
                    tint = colors.textSecondary,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(15.dp)
                        .clickable {
                            monthOffset = (monthOffset + 1).coerceAtMost(24)
                            val target = YearMonth.from(todayDate).plusMonths(monthOffset.toLong())
                            selectedDateIso = if (monthOffset == 0) todayDate.toString() else target.atDay(1).toString()
                        }
                        .testTag("preview_calendar_next_month")
                )
            }
        }
    ) {
        if (!prefs.compactWidgetMode) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    PreviewCalendarLegendItem(ResolvedWidgetColors.DOT_GENERAL, "সাধারণ ছুটি", colors, Modifier.weight(1f))
                    PreviewCalendarLegendItem(ResolvedWidgetColors.DOT_EXECUTIVE, "নির্বাহী ছুটি", colors, Modifier.weight(1f))
                    PreviewCalendarLegendItem(ResolvedWidgetColors.DOT_MUSLIM, "ঐচ্ছিক · মুসলিম", colors, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    PreviewCalendarLegendItem(ResolvedWidgetColors.DOT_HINDU, "ঐচ্ছিক · হিন্দু", colors, Modifier.weight(1f))
                    PreviewCalendarLegendItem(ResolvedWidgetColors.DOT_COLLEGE, "কলেজ ছুটি", colors, Modifier.weight(1f))
                    PreviewCalendarLegendItem(ResolvedWidgetColors.DOT_EXAM, "পরীক্ষা", colors, Modifier.weight(1f))
                }
            }
        }

        // 7-Column Weekday Headers
        val headers = listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি")
        Row(modifier = Modifier.fillMaxWidth()) {
            headers.forEachIndexed { idx, label ->
                val isWeekendHeader = idx == 5 || idx == 6
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isWeekendHeader) colors.calWeekendHeader else colors.textSecondary,
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        maxLines = 1
                    )
                }
            }
        }

        // Calendar Grid
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            rows.forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    week.forEach { date ->
                        if (date == null) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(if (prefs.compactWidgetMode) 24.dp else 30.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(colors.subtleSurface)
                            )
                        } else {
                            val iso = date.format(isoFormatter)
                            val events = monthData.eventsByDate[iso].orEmpty()
                            val isToday = date == todayDate
                            val isSelected = iso == activeSelectedIso
                            val isWeekend = date.dayOfWeek == DayOfWeek.FRIDAY || date.dayOfWeek == DayOfWeek.SATURDAY
                            val nonWeekend = events.filter { it.type != CalendarEventType.WEEKEND }
                                .map { previewDotColor(it.type) }.distinct()
                            val dots = when {
                                nonWeekend.isNotEmpty() -> nonWeekend.take(3)
                                events.any { it.type == CalendarEventType.WEEKEND } -> listOf(ResolvedWidgetColors.DOT_WEEKEND)
                                else -> emptyList()
                            }

                            val borderColor = when {
                                isToday -> colors.calTodayBorder
                                isSelected -> colors.calSelectedBorder
                                else -> colors.cardBorder
                            }
                            val fillBg = when {
                                isToday -> colors.calTodayBg
                                isSelected -> colors.calSelectedBg
                                isWeekend -> colors.calWeekendBg
                                else -> colors.cardBg
                            }
                            val numColor = when {
                                isToday -> colors.calTodayText
                                isWeekend -> colors.calWeekendHeader
                                else -> colors.textPrimary
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(if (prefs.compactWidgetMode) 24.dp else 30.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(fillBg)
                                    .border(if (isToday || isSelected) 1.4.dp else 0.6.dp, borderColor, RoundedCornerShape(7.dp))
                                    .clickable { selectedDateIso = iso }
                                    .testTag("preview_cal_day_$iso"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = AcademicScheduleLogic.toBengaliDigits(date.dayOfMonth.toString()),
                                    color = numColor,
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = if (prefs.compactWidgetMode) 9.5.sp else 10.5.sp,
                                    lineHeight = 12.sp
                                )
                                if (dots.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(1.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        dots.forEach { dotColor ->
                                            Box(
                                                modifier = Modifier
                                                    .size(3.5.dp)
                                                    .clip(CircleShape)
                                                    .background(dotColor)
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

        // Bottom Selected Day Detail Banner
        val accentColor = bannerInfo.primaryType?.let { previewDotColor(it) } ?: colors.brandTeal
        val badgeTextColor = if (bannerInfo.primaryType == CalendarEventType.EXECUTIVE && !colors.isDark) {
            Color(0xFF92400E)
        } else {
            accentColor
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.calBannerBg)
                .border(0.8.dp, colors.calBannerBorder, RoundedCornerShape(12.dp)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .fillMaxHeight()
                    .background(accentColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 9.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = bannerInfo.dateHeaderBn,
                        color = colors.textPrimary,
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    PreviewPillBadge(
                        text = bannerInfo.badgeLabel,
                        bgColor = accentColor.copy(alpha = if (colors.isDark) 0.24f else 0.14f),
                        textColor = badgeTextColor,
                        fontSizeSp = 8f
                    )
                }
                val detailLine = if (!prefs.compactWidgetMode && bannerInfo.resumeLineText.isNotBlank()) {
                    "${bannerInfo.mainReasonText} — ${bannerInfo.resumeLineText}"
                } else {
                    bannerInfo.mainReasonText
                }
                Text(
                    text = detailLine,
                    color = colors.textSecondary,
                    fontFamily = previewFont(detailLine),
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("preview_calendar_detail_line")
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier
                    .padding(end = 6.dp)
                    .size(14.dp)
            )
        }
    }
}

@Composable
private fun PreviewCalendarLegendItem(
    dotColor: Color,
    label: String,
    colors: ResolvedWidgetColors,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = label,
            color = colors.textSecondary,
            fontFamily = AnekBanglaFont,
            fontSize = 8.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

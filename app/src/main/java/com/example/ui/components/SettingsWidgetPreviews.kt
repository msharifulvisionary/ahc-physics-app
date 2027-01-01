package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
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
import androidx.compose.ui.layout.ContentScale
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
import com.example.domain.model.CalendarEventType
import com.example.domain.model.ClassRoutine
import com.example.domain.model.ClassType
import com.example.domain.model.ExamSubjectItem
import com.example.domain.model.HolidayScheduleLogic
import com.example.domain.model.Notice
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
                // Official AHC Physics App Logo Badge
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF0A1428))
                        .padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_ahc_logo_square),
                        contentDescription = "AHC Physics",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(20.dp)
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
    val selectedDate = AcademicScheduleLogic.todayBst().plusDays(dayOffset.toLong())
    val nowTime = AcademicScheduleLogic.nowTimeBst()
    val dateHeader = remember { DateTimeFormatter.ofPattern("d MMM", Locale.US) }
    val dayLabel = "${AcademicScheduleLogic.dayShortEn(selectedDate.dayOfWeek).uppercase(Locale.US)} · ${selectedDate.format(dateHeader)}"

    val previewList = if (dayOffset == 0 && uiState.todayHighlight.orderedToday.isNotEmpty()) {
        uiState.todayHighlight.orderedToday
    } else {
        uiState.routines.filter { it.dayOfWeek == selectedDate.dayOfWeek.value }
            .sortedWith(compareBy<ClassRoutine>({ AcademicScheduleLogic.parseLocalTime(it.startTime) ?: LocalTime.MAX }, { it.sortOrder }))
    }
    val selectedHoliday = HolidayScheduleLogic.resolveDayHolidayStatus(selectedDate, uiState.holidays)
    val showTeacher = prefs.showTeacherAndRoom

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
            ClassRoutine("sr3", prefs.academicYear.code, prefs.academicSession, selectedDate.dayOfWeek.value, "Electricity & Magnetism", "PHY-205", "RN (Rafiqun Nahar)", "", "11:15", "12:00", ClassType.THEORY, ""),
            ClassRoutine("sr4", prefs.academicYear.code, prefs.academicSession, selectedDate.dayOfWeek.value, "Mathematical Physics", "PHY-207", "MH (Mahmudul Hasan)", "", "12:00", "12:45", ClassType.THEORY, "")
        )
        val hasRealData = uiState.routines.isNotEmpty()
        val displayRows = when {
            selectedHoliday.isClosedDay && hasRealData -> emptyList()
            previewList.isNotEmpty() -> previewList
            !hasRealData && dayOffset == 0 -> sampleFallback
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 260.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                displayRows.forEachIndexed { idx, routine ->
                    val partialHoliday = if (hasRealData) {
                        HolidayScheduleLogic.findOverlappingPartialHoliday(routine, selectedHoliday.partialHolidays)
                    } else null
                    val isCancelled = partialHoliday != null
                    val isLive = !isCancelled && ((dayOffset == 0 && routine.id == uiState.todayHighlight.currentClass?.id) ||
                        (!hasRealData && idx == 0))
                    val isNext = !isCancelled && !isLive && dayOffset == 0 &&
                        uiState.todayHighlight.currentClass == null &&
                        routine.id == uiState.todayHighlight.nextClass?.id
                    val endTime = AcademicScheduleLogic.parseLocalTime(routine.endTime)
                        ?: AcademicScheduleLogic.parseLocalTime(routine.startTime)?.plusMinutes(45)
                    val isCompleted = hasRealData && dayOffset == 0 && !isLive && !isNext && !isCancelled &&
                        (endTime != null && !nowTime.isBefore(endTime))
                    val progress = if (dayOffset == 0 && routine.id == uiState.todayHighlight.currentClass?.id) {
                        AcademicScheduleLogic.computeLiveClassProgressFraction(routine) ?: 0.55f
                    } else if (!hasRealData && idx == 0) {
                        0.55f
                    } else {
                        null
                    }
                    val cleanTeacher = AcademicScheduleLogic.cleanTeacherDisplayName(routine.teacherName)
                    val initials = AcademicScheduleLogic.teacherInitials(routine.teacherName)
                    val rowBg = when {
                        isCancelled -> colors.noticeStripBg
                        isLive -> colors.liveHighlightBg
                        isCompleted -> colors.subtleSurface
                        else -> colors.cardBg
                    }
                    val badgeText = when {
                        isCancelled -> "P${idx + 1} · OFF"
                        isLive -> "P${idx + 1} · LIVE"
                        isNext -> "P${idx + 1} · NEXT"
                        isCompleted -> "P${idx + 1} · DONE"
                        else -> "P${idx + 1}"
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(rowBg)
                            .border(0.8.dp, if (isLive) colors.liveHighlightBorder else colors.cardBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PreviewPillBadge(
                                text = badgeText,
                                bgColor = when {
                                    isLive -> colors.brandTeal
                                    isNext -> colors.brandTealTint
                                    isCancelled -> colors.noticePdfBg
                                    else -> colors.pillBg
                                },
                                textColor = when {
                                    isLive -> Color.White
                                    isNext -> colors.brandTealText
                                    isCancelled -> colors.noticePdfText
                                    else -> colors.textSecondary
                                },
                                fontSizeSp = 8.5f
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = AcademicScheduleLogic.formatTimeRange(routine.startTime, routine.endTime),
                                color = if (isLive) colors.brandTealText else colors.textSecondary,
                                fontFamily = FrauncesFont,
                                fontWeight = if (isLive) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 9.5.sp,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = routine.subjectName,
                            color = if (isCompleted) colors.textSecondary else colors.textPrimary,
                            fontFamily = previewFont(routine.subjectName),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (partialHoliday != null && partialHoliday.title.isNotBlank()) {
                            Text(
                                text = partialHoliday.title,
                                color = colors.noticePdfText,
                                fontFamily = previewFont(partialHoliday.title),
                                fontSize = 8.5.sp,
                                maxLines = 1
                            )
                        } else if (showTeacher && cleanTeacher.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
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
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = cleanTeacher,
                                    color = colors.textSecondary,
                                    fontFamily = previewFont(cleanTeacher),
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (progress != null) {
                            LinearProgressIndicator(
                                progress = { progress },
                                color = colors.brandTeal,
                                trackColor = colors.brandTealTint,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                            )
                        }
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
    }

    val countPill = "${if (notices.isNotEmpty()) notices.size else 2} NEW"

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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 270.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (notices.isEmpty()) {
                PreviewNoticeCard(
                    serial = "#1",
                    badgeLabel = "IMAGE",
                    isPdf = false,
                    isImportant = true,
                    dateLabel = "15 Oct 2026",
                    title = "Durga Puja class suspension & office closure notice",
                    summary = "Both buildings remain closed during vacation dates.",
                    hasAttachment = true,
                    colors = colors
                )
                PreviewNoticeCard(
                    serial = "#2",
                    badgeLabel = "PDF",
                    isPdf = true,
                    isImportant = false,
                    dateLabel = "31 Jul 2026",
                    title = "Mandatory Functional English (Paper-I) course added",
                    summary = "Effective for NU Honours 2nd Year session 2024-25.",
                    hasAttachment = true,
                    colors = colors
                )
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
                        summary = notice.summary.ifBlank { notice.body },
                        hasAttachment = hasAttachment,
                        colors = colors
                    )
                }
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
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            if (summary.isNotBlank()) {
                Text(
                    text = summary,
                    color = colors.textSecondary,
                    fontFamily = previewFont(summary),
                    fontSize = 9.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val viewLabel = when {
                    isPdf && isBn -> "পিডিএফ"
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
    val headerFormatter = remember { DateTimeFormatter.ofPattern("d MMM", Locale.US) }
    val todayBstIso = remember { nowInstant.atZone(ZoneId.of("Asia/Dhaka")).toLocalDate().toString() }

    val fallbackSubjects = remember(prefs.academicYear, uiState.upcomingExamCountdown) {
        listOf(
            ExamSubjectItem(
                id = "preview_es_1",
                examId = "",
                subjectName = uiState.upcomingExamCountdown?.exam?.title ?: "Information & Communication Tech",
                subjectCode = "216601",
                subjectType = "Non-Major",
                examDate = todayBstIso,
                examDay = LocalDate.now().dayOfWeek.name,
                startTime = "9:00 AM",
                endTime = "12:00 PM",
                durationMinutes = 180,
                roomNo = "Shah Sultan College",
                fullMarks = "60",
                syllabusJson = "",
                slug = ""
            ),
            ExamSubjectItem(
                id = "preview_es_2",
                examId = "",
                subjectName = "Quantum Mechanics & Relativity",
                subjectCode = "222703",
                subjectType = "Major",
                examDate = LocalDate.now().plusDays(3).toString(),
                examDay = LocalDate.now().plusDays(3).dayOfWeek.name,
                startTime = "2:00 PM",
                endTime = "5:00 PM",
                durationMinutes = 180,
                roomNo = "Science Building · 204",
                fullMarks = "80",
                syllabusJson = "",
                slug = ""
            )
        )
    }

    val sortedSubjects = remember(uiState.examSubjects, fallbackSubjects) {
        (uiState.examSubjects.ifEmpty { fallbackSubjects }).sortedWith(
            compareBy<ExamSubjectItem>(
                { it.examDate.trim().take(10) },
                { it.displayOrder },
                { AcademicScheduleLogic.parseLocalTime(it.startTime)?.toSecondOfDay() ?: Int.MAX_VALUE }
            )
        )
    }
    val distinctDates = remember(sortedSubjects) { ExamExportUtils.resolveDistinctExamDates(sortedSubjects) }
    val defaultIdx = remember(distinctDates) { ExamExportUtils.resolveDefaultExamDateIndex(distinctDates, nowInstant) }
    var dayOffset by remember { mutableIntStateOf(0) }
    val activeIdx = if (distinctDates.isNotEmpty()) {
        (defaultIdx + dayOffset).coerceIn(0, distinctDates.lastIndex)
    } else 0
    val selectedDateIso = distinctDates.getOrNull(activeIdx)
    val selectedDateObj = selectedDateIso?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    val daySubjects = if (selectedDateIso != null) {
        sortedSubjects.filter { it.examDate.trim().take(10) == selectedDateIso }
    } else {
        sortedSubjects
    }
    val upcomingAfter = if (selectedDateIso != null) {
        sortedSubjects.filter { it.examDate.trim().take(10) > selectedDateIso }
    } else emptyList()

    val headerPillLabel = if (selectedDateObj != null) {
        "${AcademicScheduleLogic.dayShortEn(selectedDateObj.dayOfWeek).uppercase(Locale.US)} · ${selectedDateObj.format(headerFormatter)}"
    } else {
        "${prefs.academicYear.shortLabel} Yr"
    }

    PreviewUnifiedShell(
        subtitle = "Exam Routine",
        colors = colors,
        testTag = "preview_study_widget",
        rightSlot = {
            if (distinctDates.size > 1) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.cardBg)
                        .border(0.8.dp, colors.cardBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = "Previous exam date",
                        tint = colors.textSecondary,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(15.dp)
                            .clickable {
                                if (activeIdx > 0) dayOffset -= 1
                            }
                            .testTag("preview_study_prev_date")
                    )
                    Text(
                        text = headerPillLabel,
                        color = colors.textPrimary,
                        fontFamily = FrauncesFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        modifier = Modifier
                            .clickable { dayOffset = 0 }
                            .padding(horizontal = 4.dp)
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Next exam date",
                        tint = colors.textSecondary,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(15.dp)
                            .clickable {
                                if (activeIdx < distinctDates.lastIndex) dayOffset += 1
                            }
                            .testTag("preview_study_next_date")
                    )
                }
            } else {
                PreviewPillBadge(
                    text = headerPillLabel,
                    bgColor = colors.pillBg,
                    textColor = colors.textPrimary,
                    fontSizeSp = 9f
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 280.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            daySubjects.forEach { displaySubject ->
                val isTodayExam = displaySubject.examDate.trim().take(10) == todayBstIso
                val (dayNum, monthStr) = ExamExportUtils.formatDateBox(displaySubject.examDate)
                val weekdayUpper = runCatching {
                    LocalDate.parse(displaySubject.examDate.trim().take(10)).dayOfWeek.name.take(3)
                }.getOrDefault(displaySubject.examDay.take(3).uppercase(Locale.US))
                val status = ExamExportUtils.resolveSubjectStatus(displaySubject, nowInstant)
                val isOngoing = status == ExamSubjectStatus.ONGOING
                val liveFraction = ExamExportUtils.computeLiveExamProgressFraction(displaySubject, nowInstant)

                val timeSummary = buildString {
                    append(AcademicScheduleLogic.formatTimeRange(displaySubject.startTime, displaySubject.endTime))
                    if (displaySubject.durationMinutes > 0) {
                        val h = displaySubject.durationMinutes / 60
                        val m = displaySubject.durationMinutes % 60
                        append(if (m == 0) " (${h}h)" else " (${h}h ${m}m)")
                    }
                    if (displaySubject.fullMarks.isNotBlank()) {
                        append(" · Marks: ${displaySubject.fullMarks}")
                    }
                }
                val statusLabel = when (status) {
                    ExamSubjectStatus.ONGOING -> "LIVE · চলমান"
                    ExamSubjectStatus.COMPLETED -> "সম্পন্ন"
                    ExamSubjectStatus.UPCOMING -> if (isTodayExam) "আজ পরীক্ষা" else ExamExportUtils.formatDaysRemainingLabel(displaySubject, nowInstant)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isOngoing) colors.liveHighlightBg else colors.cardBg)
                        .border(
                            0.8.dp,
                            if (isOngoing) colors.liveHighlightBorder else colors.cardBorder,
                            RoundedCornerShape(14.dp)
                        )
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .width(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.examDateBoxBg)
                                .border(0.8.dp, colors.examDateBoxBorder, RoundedCornerShape(12.dp))
                                .padding(horizontal = 4.dp, vertical = 7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = dayNum,
                                color = colors.brandTealText,
                                fontFamily = FrauncesFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp
                            )
                            Text(
                                text = monthStr,
                                color = colors.brandTealText,
                                fontFamily = FrauncesFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp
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
                                PreviewPillBadge(
                                    text = statusLabel,
                                    bgColor = if (isOngoing) colors.brandTeal else colors.brandTealTint,
                                    textColor = if (isOngoing) Color.White else colors.brandTealText,
                                    fontSizeSp = 8f
                                )
                                if (displaySubject.subjectCode.isNotBlank()) {
                                    PreviewPillBadge(displaySubject.subjectCode, colors.infoBadgeBg, colors.infoBadgeText, 8f)
                                }
                                if (displaySubject.subjectType.isNotBlank()) {
                                    PreviewPillBadge(displaySubject.subjectType, colors.warnBadgeBg, colors.warnBadgeText, 8f)
                                }
                            }
                            Text(
                                text = displaySubject.subjectName,
                                color = colors.textPrimary,
                                fontFamily = previewFont(displaySubject.subjectName),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 2,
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
                            if (displaySubject.roomNo.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "Hall: ${displaySubject.roomNo}",
                                        color = colors.textSecondary,
                                        fontFamily = previewFont(displaySubject.roomNo),
                                        fontSize = 9.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Today's Exam Timeline / Progress Bar (NO download or calendar buttons)
                    if (isTodayExam) {
                        val barFraction = when {
                            liveFraction != null -> liveFraction
                            status == ExamSubjectStatus.COMPLETED -> 1.0f
                            else -> 0.12f
                        }
                        val timelineText = when {
                            isOngoing -> "আজকের চলমান পরীক্ষা টাইমলাইন (${(barFraction * 100).toInt()}%)"
                            status == ExamSubjectStatus.COMPLETED -> "আজকের পরীক্ষা সম্পন্ন হয়েছে"
                            else -> "আজকের পরীক্ষা টাইমলাইন · ${AcademicScheduleLogic.formatShortTime(displaySubject.startTime)} → ${AcademicScheduleLogic.formatShortTime(displaySubject.endTime)}"
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(9.dp))
                                .background(colors.subtleSurface)
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = timelineText,
                                color = colors.brandTealText,
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            LinearProgressIndicator(
                                progress = { barFraction },
                                color = colors.brandTeal,
                                trackColor = colors.brandTealTint,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                            )
                        }
                    }
                }
            }

            if (upcomingAfter.isNotEmpty()) {
                Text(
                    text = "পরবর্তী পরীক্ষার সূচি",
                    color = colors.brandTealText,
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp
                )
                upcomingAfter.forEach { nextSub ->
                    val (d, m) = ExamExportUtils.formatDateBox(nextSub.examDate)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(11.dp))
                            .background(colors.subtleSurface)
                            .border(0.6.dp, colors.cardBorder, RoundedCornerShape(11.dp))
                            .padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PreviewPillBadge("$d $m", colors.brandTealTint, colors.brandTealText, 8f)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = nextSub.subjectName,
                                color = colors.textPrimary,
                                fontFamily = previewFont(nextSub.subjectName),
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${nextSub.subjectCode} · ${AcademicScheduleLogic.formatShortTime(nextSub.startTime)}",
                                color = colors.textSecondary,
                                fontFamily = FrauncesFont,
                                fontSize = 8.5.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CombinedWidgetPreview(uiState: AppUiState) {
    val colors = rememberPreviewColors(uiState)
    val prefs = uiState.preferences
    val nowInstant = Instant.now()
    val prioritizedNotices = remember(uiState.notices) {
        buildList {
            val imp = uiState.notices.firstOrNull { it.category == NoticeCategory.IMPORTANT }
            if (imp != null) add(imp)
            uiState.notices.forEach { if (this.size < 2 && none { e -> e.id == it.id }) add(it) }
        }
    }
    val todayClasses = uiState.todayHighlight.orderedToday
    val isExamWeek = AcademicScheduleLogic.isExamWeekActive(uiState.examSubjects, uiState.exams)
    val liveExam = uiState.examSubjects.firstOrNull {
        ExamExportUtils.resolveSubjectStatus(it, nowInstant) == ExamSubjectStatus.ONGOING
    }
    val examSubject = liveExam ?: uiState.examSubjects.firstOrNull {
        ExamExportUtils.resolveSubjectStatus(it, nowInstant) != ExamSubjectStatus.COMPLETED
    } ?: uiState.examSubjects.firstOrNull()

    val syncedLabel = if (uiState.syncMetadata.lastSuccessEpochMs > 0L) {
        Instant.ofEpochMilli(uiState.syncMetadata.lastSuccessEpochMs)
            .atZone(AcademicScheduleLogic.BST_ZONE)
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
                    fontSizeSp = 8.5f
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 290.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. Latest Notice Strips
            val noticeList: List<Notice?> = prioritizedNotices.ifEmpty { listOf(null) }
            noticeList.forEach { notice ->
                val isPdf = notice != null && ExternalLinks.isPdfUrl(notice.attachmentUrl)
                val badgeText = when {
                    isPdf -> "PDF"
                    notice != null && notice.attachmentUrl.isNotBlank() -> "IMG"
                    notice?.category == NoticeCategory.IMPORTANT -> "URGENT"
                    else -> "NOTICE"
                }
                val noticeTitle = notice?.title ?: "Mandatory Functional English (Paper-I) course info"
                val noticeDate = notice?.let { AcademicScheduleLogic.formatDisplayDate(it.publishedAt) } ?: "31 Jul"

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
                        maxLines = 2,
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
            }

            // 2. Today's Routine / Holiday / Exam Mode
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.liveHighlightBg)
                    .border(0.8.dp, colors.liveHighlightBorder, RoundedCornerShape(14.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                when {
                    isExamWeek -> {
                        Text(
                            text = "EXAM MODE · ACTIVE",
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
                            maxLines = 2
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
                            text = "HOLIDAY · OFF DAY",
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
                            fontSize = 11.sp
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
                        val eyebrow = when {
                            uiState.todayHighlight.currentClass != null -> "TODAY'S CLASSES · LIVE NOW"
                            uiState.todayHighlight.nextClass != null -> "TODAY'S CLASSES · UP NEXT"
                            else -> "TODAY'S CLASSES"
                        }
                        val classesToShow = todayClasses.ifEmpty {
                            listOf(
                                ClassRoutine("ch1", prefs.academicYear.code, prefs.academicSession, 7, "Classical Mechanics", "PHY-201", "EA (Ebona Aziz Sohel)", "", "09:00", "09:45", ClassType.THEORY, "")
                            )
                        }
                        Text(
                            text = eyebrow,
                            color = colors.brandTealText,
                            fontFamily = FrauncesFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.5.sp
                        )
                        classesToShow.forEachIndexed { idx, routine ->
                            val isLive = routine.id == uiState.todayHighlight.currentClass?.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (isLive) colors.cardBg else colors.subtleSurface)
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PreviewPillBadge(
                                    text = if (isLive) "P${idx + 1} · LIVE" else "P${idx + 1}",
                                    bgColor = if (isLive) colors.brandTeal else colors.pillBg,
                                    textColor = if (isLive) Color.White else colors.textSecondary,
                                    fontSizeSp = 8f
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = routine.subjectName,
                                        color = colors.textPrimary,
                                        fontFamily = previewFont(routine.subjectName),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = AcademicScheduleLogic.formatTimeRange(routine.startTime, routine.endTime),
                                        color = colors.textSecondary,
                                        fontFamily = FrauncesFont,
                                        fontSize = 8.5.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Exam Routine Module
            Column(
                modifier = Modifier
                    .fillMaxWidth()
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
                val isOngoing = examSubject != null && ExamExportUtils.resolveSubjectStatus(examSubject, nowInstant) == ExamSubjectStatus.ONGOING

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isOngoing) "LIVE EXAM$codeSuffix" else "EXAM ROUTINE$codeSuffix",
                        color = colors.brandTealText,
                        fontFamily = FrauncesFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                    PreviewPillBadge(
                        text = if (isOngoing) "LIVE" else "$dayStr $monthStr",
                        bgColor = if (isOngoing) colors.brandTeal else colors.brandTealTint,
                        textColor = if (isOngoing) Color.White else colors.brandTealText,
                        fontSizeSp = 8f
                    )
                }
                Text(
                    text = titleText,
                    color = colors.textPrimary,
                    fontFamily = previewFont(titleText),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    PreviewPillBadge(timeChip, colors.cardBg, colors.textPrimary, 8f)
                    PreviewPillBadge(marksChip, colors.cardBg, colors.textPrimary, 8f)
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

            // 4. Calendar Snapshot Strip
            val today = remember { LocalDate.now() }
            val monthData = remember(today, uiState.holidays, uiState.googleHolidays, uiState.examGroups, uiState.examSubjects) {
                AcademicCalendarLogic.buildMonthCalendar(
                    yearMonth = YearMonth.from(today),
                    dbHolidays = uiState.holidays,
                    googleHolidays = uiState.googleHolidays,
                    examGroups = uiState.examGroups,
                    examSubjects = uiState.examSubjects
                )
            }
            val bannerInfo = remember(today, monthData, uiState.holidays) {
                AcademicCalendarLogic.resolveDayBannerSummary(
                    date = today,
                    events = monthData.eventsByDate[today.toString()].orEmpty(),
                    dbHolidays = uiState.holidays
                )
            }
            val holidayCountBn = AcademicScheduleLogic.toBengaliDigits(monthData.holidayCount.toString())
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.calBannerBg)
                    .border(0.8.dp, colors.calBannerBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ক্যালেন্ডার · ${holidayCountBn}টি ছুটি",
                        color = colors.brandTealText,
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                    PreviewPillBadge(bannerInfo.badgeLabel, colors.brandTealTint, colors.brandTealText, 8f)
                }
                Text(
                    text = "${bannerInfo.dateHeaderBn} — ${bannerInfo.mainReasonText}",
                    color = colors.textSecondary,
                    fontFamily = AnekBanglaFont,
                    fontSize = 9.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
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
                                    .height(if (prefs.compactWidgetMode) 24.dp else 28.dp)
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
                                    .height(if (prefs.compactWidgetMode) 24.dp else 28.dp)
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

@Composable
fun MiniClassBarWidgetPreview(uiState: AppUiState) {
    val context = LocalContext.current
    val prefs = uiState.preferences
    val colors = remember(prefs.widgetThemeOverrides, prefs.widgetTheme, prefs.widgetOpacity) {
        WidgetThemeEngine.resolveColors(
            context = context,
            themeMode = prefs.themeFor(com.example.domain.model.WidgetType.MINI_BAR),
            opacity = prefs.widgetOpacity
        )
    }
    val todayBst = AcademicScheduleLogic.todayBst()
    val liveClass = uiState.todayHighlight.currentClass
    val nextClass = uiState.todayHighlight.nextClass

    val statusText: String
    val statusBg: Color
    val statusFg: Color
    val primaryText: String
    val secondaryText: String
    val countdownText: String?

    when {
        liveClass != null -> {
            val endMs = AcademicScheduleLogic.classEndEpochMs(liveClass, todayBst)
            val remMs = endMs?.let { (it - System.currentTimeMillis()).coerceAtLeast(0L) }
            statusText = "LIVE"
            statusBg = colors.brandTeal
            statusFg = Color.White
            primaryText = liveClass.subjectName
            secondaryText = remMs?.let { AcademicScheduleLogic.formatRemainingLabelBn(it) }
                ?: AcademicScheduleLogic.formatTimeRange(liveClass.startTime, liveClass.endTime)
            countdownText = "24:15"
        }
        nextClass != null -> {
            val startMs = AcademicScheduleLogic.classStartEpochMs(nextClass, todayBst)
            val remMs = startMs?.let { (it - System.currentTimeMillis()).coerceAtLeast(0L) }
            statusText = "NEXT"
            statusBg = colors.brandTealTint
            statusFg = colors.brandTealText
            primaryText = nextClass.subjectName
            secondaryText = remMs?.let { AcademicScheduleLogic.formatStartsInLabelBn(it) }
                ?: AcademicScheduleLogic.formatShortTime(nextClass.startTime)
            countdownText = "18:00"
        }
        uiState.todayHolidayStatus.isClosedDay -> {
            val nextScheduled = AcademicScheduleLogic.findNextScheduledClass(uiState.routines, uiState.holidays, todayBst)
            statusText = "OFF"
            statusBg = colors.pillBg
            statusFg = colors.textSecondary
            primaryText = uiState.todayHolidayStatus.homeClosureReason.ifBlank { "আজ ছুটির দিন" }
            secondaryText = nextScheduled?.let { (d, _) ->
                AcademicScheduleLogic.formatHolidayResumeCountdownBn(todayBst, d)
            } ?: "আজ নিয়মিত ক্লাস নেই"
            countdownText = null
        }
        else -> {
            statusText = "LIVE"
            statusBg = colors.brandTeal
            statusFg = Color.White
            primaryText = "Classical Mechanics"
            secondaryText = "২৪ মিনিট বাকি"
            countdownText = "24:00"
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.outerBg)
            .border(1.dp, colors.outerBorder, RoundedCornerShape(18.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp)
            .testTag("preview_mini_bar_widget"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF0A1428)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_ahc_logo_square),
                contentDescription = "AHC Physics",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(20.dp)
            )
        }
        PreviewPillBadge(
            text = statusText,
            bgColor = statusBg,
            textColor = statusFg,
            fontSizeSp = 8f
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = primaryText,
                color = colors.textPrimary,
                fontFamily = previewFont(primaryText),
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = secondaryText,
                color = colors.textSecondary,
                fontFamily = previewFont(secondaryText),
                fontSize = 8.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (countdownText != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.brandTealTint)
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = countdownText,
                    color = colors.brandTealText,
                    fontFamily = com.example.ui.theme.JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    maxLines = 1
                )
            }
        }
    }
}

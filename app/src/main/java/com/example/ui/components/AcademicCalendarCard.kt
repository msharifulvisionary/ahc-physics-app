package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AcademicCalendarLogic
import com.example.domain.model.AcademicHoliday
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.CalendarDayEvent
import com.example.domain.model.CalendarEventType
import com.example.domain.model.ExamGroup
import com.example.domain.model.ExamSubjectItem
import com.example.domain.model.GoogleHolidayItem
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.bilingualText
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

// Exact palette from CalendarWidget.tsx & attached screenshot
private val CalBgTop = Color(0xFFF3F1FB)
private val CalBgMid = Color(0xFFFAF9FE)
private val CalBgBottom = Color(0xFFEAE6F7)
private val CalBorder = Color(0xFFCFC6EA)
private val CalDivider = Color(0xFFDFD8F1)
private val CalBlankCell = Color(0xFFEEEBF7)
private val CalKicker = Color(0xFF4F3D9A)
private val CalGridLine = Color(0xFFD9D1EE)
private val CalDayDefaultText = Color(0xFF2B215A)

private val DotGeneral = Color(0xFFF43F5E)       // সাধারণ ছুটি / সরকারি ছুটি
private val DotExecutive = Color(0xFFF59E0B)     // নির্বাহী ছুটি
private val DotMuslim = Color(0xFF10B981)        // ঐচ্ছিক · মুসলিম
private val DotHindu = Color(0xFF0EA5E9)         // ঐচ্ছিক · হিন্দু
private val DotCollege = Color(0xFF6366F1)       // কলেজ ছুটি
private val DotExam = Color(0xFFD946EF)          // পরীক্ষা
private val DotWeekend = Color(0xFFFB7185)       // সাপ্তাহিক ছুটি

private val CellTodayBg = Color(0xFFFFFBEB)
private val CellHighlightBg = Color(0xFFFEF3C7)
private val CellTodayRing = Color(0xFFFBBF24)
private val TodayPillBg = Color(0xFFFCD34D)
private val TodayPillText = Color(0xFF020617)
private val CellExamBg = Color(0xFFFDF4FF)
private val ExamPillBg = Color(0xFFC026D3)
private val CellMandatoryBg = Color(0xFFFFF1F2)
private val MandatoryText = Color(0xFFBE123C)
private val CellWeekendBg = Color(0x99FFF1F2)
private val WeekendText = Color(0xFFE11D48)
private val CellOptionalBg = Color(0xFFECFDF5)
private val OptionalText = Color(0xFF047857)

private fun dotColorFor(type: CalendarEventType): Color = when (type) {
    CalendarEventType.GENERAL, CalendarEventType.GOOGLE -> DotGeneral
    CalendarEventType.EXECUTIVE -> DotExecutive
    CalendarEventType.OPTIONAL_MUSLIM -> DotMuslim
    CalendarEventType.OPTIONAL_HINDU -> DotHindu
    CalendarEventType.COLLEGE -> DotCollege
    CalendarEventType.EXAM -> DotExam
    CalendarEventType.WEEKEND -> DotWeekend
}

/**
 * Home Academic Calendar widget closely matching the website's CalendarWidget.tsx design:
 * - Soft lavender card with faint graph-paper grid texture
 * - Month switcher + conditional "আজ" reset button
 * - 6-category legend dots (2 compact rows)
 * - Sunday–Saturday Bengali grid with exact tint priority & multi-dot indicators
 * - Tap any date to view full holiday/exam details in AcademicStyledDialog
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AcademicCalendarCard(
    dbHolidays: List<AcademicHoliday>,
    googleHolidays: List<GoogleHolidayItem>,
    examGroups: List<ExamGroup>,
    examSubjects: List<ExamSubjectItem>,
    onMonthChanged: (year: Int, month: Int) -> Unit,
    modifier: Modifier = Modifier,
    todayDate: LocalDate = LocalDate.now()
) {
    val currentMonth = remember(todayDate) { YearMonth.from(todayDate) }
    var visibleYear by rememberSaveable { mutableStateOf(todayDate.year) }
    var visibleMonth by rememberSaveable { mutableStateOf(todayDate.monthValue) }
    var highlightToday by remember { mutableStateOf(false) }
    var selectedDateForDialog by remember { mutableStateOf<LocalDate?>(null) }

    val activeYearMonth = remember(visibleYear, visibleMonth) {
        YearMonth.of(visibleYear, visibleMonth)
    }

    LaunchedEffect(activeYearMonth) {
        onMonthChanged(activeYearMonth.year, activeYearMonth.monthValue)
    }

    val calendarData = remember(activeYearMonth, dbHolidays, googleHolidays, examGroups, examSubjects) {
        AcademicCalendarLogic.buildMonthCalendar(
            yearMonth = activeYearMonth,
            dbHolidays = dbHolidays,
            googleHolidays = googleHolidays,
            examGroups = examGroups,
            examSubjects = examSubjects
        )
    }

    val cells = remember(activeYearMonth) {
        AcademicCalendarLogic.buildMonthCells(activeYearMonth)
    }
    val rows = remember(cells) { cells.chunked(7) }
    val isoFormatter = remember { DateTimeFormatter.ISO_LOCAL_DATE }

    // Date detail popup dialog
    selectedDateForDialog?.let { date ->
        val iso = date.format(isoFormatter)
        val events = calendarData.eventsByDate[iso].orEmpty()
        CalendarDayDetailDialog(
            date = date,
            events = events,
            onDismiss = { selectedDateForDialog = null }
        )
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, CalBorder),
        shadowElevation = 2.dp,
        color = CalBgMid,
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_academic_calendar_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(CalBgTop, CalBgMid, CalBgBottom))
                )
                .drawBehind {
                    // Subtle graph-paper background texture matching the screenshot
                    val stepPx = 22.dp.toPx()
                    var x = 0f
                    while (x <= size.width) {
                        drawLine(
                            color = CalGridLine.copy(alpha = 0.36f),
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = 1f
                        )
                        x += stepPx
                    }
                    var y = 0f
                    while (y <= size.height) {
                        drawLine(
                            color = CalGridLine.copy(alpha = 0.36f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1f
                        )
                        y += stepPx
                    }
                }
        ) {
            // 1. Header: Kicker, Holiday/Exam counts, Title & Month Switcher
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val holidayBn = AcademicScheduleLogic.toBengaliDigits(calendarData.holidayCount.toString())
                        Text(
                            text = "একাডেমিক সময়সূচী · এ মাসে ${holidayBn}টি ছুটি",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.5.sp
                            ),
                            color = CalKicker,
                            modifier = Modifier.testTag("calendar_month_holiday_count")
                        )
                        if (calendarData.examDateCount > 0) {
                            val examBn = AcademicScheduleLogic.toBengaliDigits(calendarData.examDateCount.toString())
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = CellExamBg,
                                border = BorderStroke(0.7.dp, DotExam.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "${examBn}টি পরীক্ষা",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 9.5.sp
                                    ),
                                    color = ExamPillBg,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "একাডেমিক ক্যালেন্ডার",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp
                        ),
                        color = CalDayDefaultText
                    )
                }

                // Month navigation pill + conditional "আজ" reset button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, CalBorder),
                        shadowElevation = 1.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    val prev = activeYearMonth.minusMonths(1)
                                    visibleYear = prev.year
                                    visibleMonth = prev.monthValue
                                    highlightToday = false
                                },
                                modifier = Modifier.testTag("calendar_prev_month_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = "আগের মাস",
                                    tint = CalDayDefaultText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Text(
                                text = AcademicCalendarLogic.formatMonthYearBn(activeYearMonth),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp
                                ),
                                color = CalDayDefaultText,
                                modifier = Modifier
                                    .padding(horizontal = 8.dp)
                                    .testTag("calendar_month_label")
                            )

                            IconButton(
                                onClick = {
                                    val next = activeYearMonth.plusMonths(1)
                                    visibleYear = next.year
                                    visibleMonth = next.monthValue
                                    highlightToday = false
                                },
                                modifier = Modifier.testTag("calendar_next_month_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "পরের মাস",
                                    tint = CalDayDefaultText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    if (activeYearMonth != currentMonth) {
                        Surface(
                            onClick = {
                                visibleYear = currentMonth.year
                                visibleMonth = currentMonth.monthValue
                                highlightToday = true
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = TodayPillBg,
                            border = BorderStroke(1.dp, CellTodayRing),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("calendar_today_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = "আজ",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    color = TodayPillText
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = CalDivider, thickness = 1.dp)

            // 2. 6-Category Legend Dots (2 compact rows matching screenshot)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CalBgTop.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LegendDotItem(color = DotGeneral, label = "সাধারণ ছুটি")
                    LegendDotItem(color = DotExecutive, label = "নির্বাহী ছুটি")
                    LegendDotItem(color = DotMuslim, label = "ঐচ্ছিক · মুসলিম")
                    LegendDotItem(color = DotHindu, label = "ঐচ্ছিক · হিন্দু")
                    LegendDotItem(color = DotCollege, label = "কলেজ ছুটি")
                    LegendDotItem(color = DotExam, label = "পরীক্ষা")
                }
            }

            HorizontalDivider(color = CalDivider, thickness = 1.dp)

            // 3. Weekday Header Row (রবি .. শনি)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSurface.copy(alpha = 0.85f))
            ) {
                AcademicCalendarLogic.dayHeadersBn.forEachIndexed { idx, label ->
                    val isWeekendHeader = idx == 5 || idx == 6
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .border(0.35.dp, CalDivider)
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            color = if (isWeekendHeader) WeekendText else CalDayDefaultText,
                            maxLines = 1
                        )
                    }
                }
            }

            // 4. Calendar Date Grid
            rows.forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { date ->
                        if (date == null) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .background(CalBlankCell.copy(alpha = 0.55f))
                                    .border(0.35.dp, CalDivider)
                            )
                        } else {
                            val iso = date.format(isoFormatter)
                            val events = calendarData.eventsByDate[iso].orEmpty()
                            val isToday = date == todayDate
                            val isExam = events.any { it.type == CalendarEventType.EXAM }
                            val isMandatory = events.any { it.type.isMandatoryHoliday }
                            val isOptional = events.any { it.type.isOptionalHoliday }
                            val isWeekend = date.dayOfWeek == DayOfWeek.FRIDAY || date.dayOfWeek == DayOfWeek.SATURDAY

                            val cellBg = when {
                                isToday && highlightToday -> CellHighlightBg
                                isToday -> CellTodayBg
                                isExam -> CellExamBg
                                isMandatory -> CellMandatoryBg
                                isWeekend -> CellWeekendBg
                                isOptional -> CellOptionalBg
                                else -> CardSurface.copy(alpha = 0.85f)
                            }
                            val dayTextColor = when {
                                isMandatory -> MandatoryText
                                isWeekend -> WeekendText
                                isOptional -> OptionalText
                                else -> CalDayDefaultText
                            }
                            // Collect distinct category dots excluding weekend dot when another event exists
                            val displayDots = remember(events) {
                                val nonWeekend = events
                                    .filter { it.type != CalendarEventType.WEEKEND }
                                    .map { dotColorFor(it.type) }
                                    .distinct()
                                if (nonWeekend.isNotEmpty()) {
                                    nonWeekend.take(3)
                                } else if (events.any { it.type == CalendarEventType.WEEKEND }) {
                                    listOf(DotWeekend)
                                } else emptyList()
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .background(cellBg)
                                    .border(
                                        width = if (isToday) 1.6.dp else 0.35.dp,
                                        color = if (isToday) CellTodayRing else CalDivider
                                    )
                                    .minimumInteractiveComponentSize()
                                    .clickable { selectedDateForDialog = date }
                                    .padding(horizontal = 4.dp, vertical = 4.dp)
                                    .testTag("calendar_day_$iso")
                            ) {
                                val dayBn = AcademicScheduleLogic.toBengaliDigits(date.dayOfMonth.toString())
                                if (isToday || isExam) {
                                    val pillBg = if (isToday) TodayPillBg else ExamPillBg
                                    val pillFg = if (isToday) TodayPillText else Color.White
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(pillBg)
                                            .padding(horizontal = 5.dp, vertical = 1.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = dayBn,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = AnekBanglaFont,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.5.sp
                                            ),
                                            color = pillFg,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                } else {
                                    Text(
                                        text = dayBn,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp
                                        ),
                                        color = dayTextColor,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(start = 2.dp, top = 1.dp)
                                    )
                                }

                                if (displayDots.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(start = 2.dp, bottom = 1.dp),
                                        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        displayDots.forEach { dotColor ->
                                            Box(
                                                modifier = Modifier
                                                    .size(5.5.dp)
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

            HorizontalDivider(color = CalDivider, thickness = 1.dp)

            // 5. Bottom Hint Footer Bar matching screenshot
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedDateForDialog = todayDate }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = CalKicker,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = "যেকোনো তারিখে ক্লিক করে দিনের বিস্তারিত সূচি দেখুন",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Normal,
                        fontSize = 11.sp
                    ),
                    color = CalDayDefaultText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = AcademicCalendarLogic.formatDayMonthBn(todayDate),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp
                    ),
                    color = CalKicker,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun LegendDotItem(
    color: Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = AnekBanglaFont,
                fontWeight = FontWeight.Normal,
                fontSize = 10.5.sp
            ),
            color = CalDayDefaultText
        )
    }
}

@Composable
private fun CalendarDayDetailDialog(
    date: LocalDate,
    events: List<CalendarDayEvent>,
    onDismiss: () -> Unit
) {
    AcademicStyledDialog(
        onDismissRequest = onDismiss,
        icon = Icons.Rounded.CalendarMonth,
        title = AcademicCalendarLogic.formatFullDateWithWeekdayBn(date),
        subtitle = "দিনের বিস্তারিত সময়সূচী ও ছুটির তথ্য",
        iconContainerColor = CalKicker.copy(alpha = 0.4f),
        dialogTestTag = "calendar_day_detail_dialog",
        footer = {
            AcademicDialogActionRow(
                primaryText = "বন্ধ করুন",
                onPrimaryClick = onDismiss,
                primaryColor = CalKicker,
                primaryTestTag = "calendar_day_detail_close_button"
            )
        },
        content = {
            if (events.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EventBusy,
                            contentDescription = null,
                            tint = InkMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "আজ কোনো নির্ধারিত ছুটি নেই। ক্লাস ও পরীক্ষা যথারীতি চলবে।",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp
                            ),
                            color = InkPrimary
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    events.forEach { ev ->
                        val badgeColor = dotColorFor(ev.type)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = badgeColor.copy(alpha = 0.08f),
                            border = BorderStroke(0.9.dp, badgeColor.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = badgeColor.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = ev.type.badgeLabelBn,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 10.sp
                                        ),
                                        color = if (ev.type == CalendarEventType.EXECUTIVE) Color(0xFF92400E) else badgeColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = bilingualText(ev.title),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = AcademicNavy
                                )
                                if (ev.type == CalendarEventType.EXAM) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        if (ev.examName.isNotBlank()) {
                                            CalendarMetaRow("পরীক্ষা:", ev.examName)
                                        }
                                        if (ev.subjectCode.isNotBlank()) {
                                            CalendarMetaRow("বিষয় কোড:", ev.subjectCode)
                                        }
                                        if (ev.startTime.isNotBlank()) {
                                            CalendarMetaRow("সময়:", ev.startTime)
                                        }
                                        if (ev.roomNo.isNotBlank()) {
                                            CalendarMetaRow("রুম নং:", ev.roomNo)
                                        }
                                        if (ev.fullMarks.isNotBlank()) {
                                            CalendarMetaRow("পূর্ণমান:", ev.fullMarks)
                                        }
                                    }
                                } else if (ev.description.isNotBlank()) {
                                    Text(
                                        text = bilingualText(ev.description),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 11.5.sp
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
    )
}

@Composable
private fun CalendarMetaRow(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = AnekBanglaFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            ),
            color = InkMuted
        )
        Text(
            text = bilingualText(value),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = AnekBanglaFont,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp
            ),
            color = InkPrimary
        )
    }
}

package com.example.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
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
import com.example.R
import com.example.domain.model.AcademicCalendarLogic
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.CalendarDayEvent
import com.example.domain.model.CalendarEventType
import com.example.util.DeepLinkContract
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

class CalendarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CalendarWidget()
}

class CalendarWidget : GlanceAppWidget() {

    companion object {
        val MONTH_OFFSET_KEY = intPreferencesKey("calendar_month_offset")
        val SELECTED_DATE_ISO_KEY = stringPreferencesKey("calendar_selected_date_iso")
        val SELECTED_DAY_PARAM = ActionParameters.Key<String>("calendar_selected_day_param")
    }

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(250.dp, 235.dp), // 4x4 / Compact Full Width
            DpSize(310.dp, 285.dp), // 5x4 Full Width · Half+1 Height
            DpSize(340.dp, 340.dp)  // 5x4+ / 5x5 Expanded
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = WidgetDataLoader.loadSnapshot(context, com.example.domain.model.WidgetType.CALENDAR)
        provideContent {
            val glancePrefs = currentState<Preferences>()
            val monthOffset = (glancePrefs[MONTH_OFFSET_KEY] ?: 0).coerceIn(-12, 24)
            val savedSelectedIso = glancePrefs[SELECTED_DATE_ISO_KEY]
            CalendarWidgetContent(
                context = context,
                snapshot = snapshot,
                monthOffset = monthOffset,
                savedSelectedIso = savedSelectedIso
            )
        }
    }
}

private fun dotColorFor(type: CalendarEventType): Color = when (type) {
    CalendarEventType.GENERAL, CalendarEventType.GOOGLE -> ResolvedWidgetColors.DOT_GENERAL
    CalendarEventType.EXECUTIVE -> ResolvedWidgetColors.DOT_EXECUTIVE
    CalendarEventType.OPTIONAL_MUSLIM -> ResolvedWidgetColors.DOT_MUSLIM
    CalendarEventType.OPTIONAL_HINDU -> ResolvedWidgetColors.DOT_HINDU
    CalendarEventType.COLLEGE -> ResolvedWidgetColors.DOT_COLLEGE
    CalendarEventType.EXAM -> ResolvedWidgetColors.DOT_EXAM
    CalendarEventType.WEEKEND -> ResolvedWidgetColors.DOT_WEEKEND
}

@Composable
private fun CalendarWidgetContent(
    context: Context,
    snapshot: WidgetSnapshot,
    monthOffset: Int,
    savedSelectedIso: String?
) {
    val size = LocalSize.current
    val isNarrow = size.width < 275.dp
    val colors = snapshot.colors

    val todayDate = AcademicScheduleLogic.todayBst()
    val visibleMonth = YearMonth.from(todayDate).plusMonths(monthOffset.toLong())
    val monthData = AcademicCalendarLogic.buildMonthCalendar(
        yearMonth = visibleMonth,
        dbHolidays = snapshot.holidays,
        googleHolidays = snapshot.googleHolidays,
        examGroups = snapshot.examGroups,
        examSubjects = snapshot.examSubjects
    )
    val cells = AcademicCalendarLogic.buildMonthCells(visibleMonth)
    val weekRows = cells.chunked(7).take(6)
    val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    val parsedSelected = savedSelectedIso?.let { raw ->
        runCatching { LocalDate.parse(raw, isoFormatter) }.getOrNull()
    }
    val selectedDate = when {
        parsedSelected != null && YearMonth.from(parsedSelected) == visibleMonth -> parsedSelected
        YearMonth.from(todayDate) == visibleMonth -> todayDate
        else -> visibleMonth.atDay(1)
    }
    val selectedIso = selectedDate.format(isoFormatter)
    val selectedEvents = monthData.eventsByDate[selectedIso].orEmpty()
    val bannerInfo = AcademicCalendarLogic.resolveDayBannerSummary(
        date = selectedDate,
        events = selectedEvents,
        dbHolidays = snapshot.holidays
    )

    val holidayCountBn = AcademicScheduleLogic.toBengaliDigits(monthData.holidayCount.toString())
    val subtitle = "ক্যালেন্ডার · ${holidayCountBn}টি ছুটি"
    val monthTitle = AcademicCalendarLogic.formatMonthYearBn(visibleMonth)
    val openHomeAction = WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_DASHBOARD)

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(24.dp)
            .background(colors.cp(colors.outerBorder))
            .padding(1.dp)
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .cornerRadius(23.dp)
                .background(colors.cp(colors.outerBg))
                .padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            // 1. Unified Slim Brand Header
            WidgetUnifiedHeader(
                context = context,
                subtitle = subtitle,
                colors = colors,
                isOffline = snapshot.isOffline,
                cacheAgeLabel = snapshot.cacheAgeLabel,
                compact = isNarrow,
                onHeaderClick = openHomeAction
            ) {
                // < ডিসেম্বর ২০২৬ > Month Switcher Pill
                Row(
                    modifier = GlanceModifier
                        .background(colors.cp(colors.pillBg))
                        .cornerRadius(12.dp)
                        .padding(horizontal = 3.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = GlanceModifier
                            .size(18.dp)
                            .cornerRadius(9.dp)
                            .clickable(actionRunCallback<PrevCalendarMonthAction>()),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            provider = ImageProvider(R.drawable.ic_widget_chevron_left),
                            contentDescription = "Previous month",
                            colorFilter = ColorFilter.tint(colors.cp(colors.textSecondary)),
                            modifier = GlanceModifier.size(12.dp)
                        )
                    }
                    Box(
                        modifier = GlanceModifier
                            .clickable(actionRunCallback<ResetCalendarTodayAction>())
                            .padding(horizontal = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        WidgetCustomText(
                            context = context,
                            text = monthTitle,
                            fontSp = if (isNarrow) 9.5f else 10.5f,
                            color = colors.textPrimary,
                            bold = true,
                            maxWidthDp = if (isNarrow) 74 else 94,
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = GlanceModifier
                            .size(18.dp)
                            .cornerRadius(9.dp)
                            .clickable(actionRunCallback<NextCalendarMonthAction>()),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            provider = ImageProvider(R.drawable.ic_widget_chevron_right),
                            contentDescription = "Next month",
                            colorFilter = ColorFilter.tint(colors.cp(colors.textSecondary)),
                            modifier = GlanceModifier.size(12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = GlanceModifier.height(6.dp))

            // 2. Scrollable 3x5 Body (Legend + 7-col Calendar Grid + Selected Day Banner)
            LazyColumn(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight()
            ) {
                item {
                    Column(modifier = GlanceModifier.fillMaxWidth()) {
                        CalendarLegendSection(context = context, colors = colors, isNarrow = isNarrow)
                        Spacer(modifier = GlanceModifier.height(5.dp))
                    }
                }

                item {
                    // Weekday Header Row (রবি – শনি)
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val shortHeaders = listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি")
                        shortHeaders.forEachIndexed { idx, label ->
                            val isWeekendHeader = idx == 5 || idx == 6
                            Box(
                                modifier = GlanceModifier
                                    .defaultWeight()
                                    .padding(vertical = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                WidgetCustomText(
                                    context = context,
                                    text = label,
                                    fontSp = if (isNarrow) 8.5f else 9.5f,
                                    color = if (isWeekendHeader) colors.calWeekendHeader else colors.textSecondary,
                                    bold = true,
                                    maxWidthDp = 32,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                item {
                    val cellHeight = if (isNarrow) 26.dp else 28.dp
                    Column(modifier = GlanceModifier.fillMaxWidth()) {
                        weekRows.forEach { week ->
                            Row(
                                modifier = GlanceModifier
                                    .fillMaxWidth()
                                    .padding(vertical = 1.5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                week.forEach { date ->
                                    Box(
                                        modifier = GlanceModifier
                                            .defaultWeight()
                                            .padding(horizontal = 1.dp)
                                    ) {
                                        if (date == null) {
                                            Box(
                                                modifier = GlanceModifier
                                                    .fillMaxWidth()
                                                    .height(cellHeight)
                                                    .cornerRadius(6.dp)
                                                    .background(colors.cp(colors.subtleSurface))
                                            ) {}
                                        } else {
                                            val iso = date.format(isoFormatter)
                                            val events = monthData.eventsByDate[iso].orEmpty()
                                            val isToday = date == todayDate
                                            val isSelected = iso == selectedIso
                                            val isWeekend = date.dayOfWeek == DayOfWeek.FRIDAY || date.dayOfWeek == DayOfWeek.SATURDAY
                                            val dotColors = resolveDisplayDots(events)

                                            val borderColor = when {
                                                isToday -> colors.calTodayBorder
                                                isSelected -> colors.calSelectedBorder
                                                else -> colors.cardBorder
                                            }
                                            val borderPad = if (isToday || isSelected) 1.4.dp else 0.6.dp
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

                                            Box(
                                                modifier = GlanceModifier
                                                    .fillMaxWidth()
                                                    .height(cellHeight)
                                                    .cornerRadius(6.dp)
                                                    .background(colors.cp(borderColor))
                                                    .padding(borderPad)
                                                    .clickable(
                                                        actionRunCallback<SelectCalendarDayAction>(
                                                            actionParametersOf(CalendarWidget.SELECTED_DAY_PARAM to iso)
                                                        )
                                                    )
                                            ) {
                                                Column(
                                                    modifier = GlanceModifier
                                                        .fillMaxSize()
                                                        .cornerRadius(5.dp)
                                                        .background(colors.cp(fillBg)),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    WidgetCustomText(
                                                        context = context,
                                                        text = AcademicScheduleLogic.toBengaliDigits(date.dayOfMonth.toString()),
                                                        fontSp = if (isNarrow) 9.5f else 10.5f,
                                                        color = numColor,
                                                        bold = isToday || isSelected,
                                                        maxWidthDp = 22,
                                                        maxLines = 1
                                                    )
                                                    if (dotColors.isNotEmpty()) {
                                                        Spacer(modifier = GlanceModifier.height(1.dp))
                                                        Row(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            dotColors.forEachIndexed { dotIdx, dotColor ->
                                                                if (dotIdx > 0) {
                                                                    Spacer(modifier = GlanceModifier.width(1.5.dp))
                                                                }
                                                                Box(
                                                                    modifier = GlanceModifier
                                                                        .size(3.5.dp)
                                                                        .cornerRadius(2.dp)
                                                                        .background(colors.cp(dotColor))
                                                                ) {}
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

                item {
                    Spacer(modifier = GlanceModifier.height(6.dp))
                    val accentColor = bannerInfo.primaryType?.let { dotColorFor(it) } ?: colors.brandTeal
                    val badgeTextColor = if (bannerInfo.primaryType == CalendarEventType.EXECUTIVE && !colors.isDark) {
                        Color(0xFF92400E)
                    } else {
                        accentColor
                    }
                    Box(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .cornerRadius(13.dp)
                            .background(colors.cp(colors.calBannerBorder))
                            .padding(1.dp)
                            .clickable(openHomeAction)
                    ) {
                        Row(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .cornerRadius(12.dp)
                                .background(colors.cp(colors.calBannerBg))
                                .padding(end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = GlanceModifier
                                    .width(3.5.dp)
                                    .height(42.dp)
                                    .background(colors.cp(accentColor))
                            ) {}
                            Spacer(modifier = GlanceModifier.width(8.dp))
                            Column(
                                modifier = GlanceModifier
                                    .defaultWeight()
                                    .padding(vertical = 5.dp)
                            ) {
                                Row(
                                    modifier = GlanceModifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    WidgetCustomText(
                                        context = context,
                                        text = bannerInfo.dateHeaderBn,
                                        fontSp = 9.5f,
                                        color = colors.textPrimary,
                                        bold = true,
                                        maxWidthDp = if (isNarrow) 105 else 136,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = GlanceModifier.width(5.dp))
                                    Box(
                                        modifier = GlanceModifier
                                            .cornerRadius(6.dp)
                                            .background(colors.cp(accentColor.copy(alpha = if (colors.isDark) 0.24f else 0.14f)))
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        WidgetCustomText(
                                            context = context,
                                            text = bannerInfo.badgeLabel,
                                            fontSp = 8f,
                                            color = badgeTextColor,
                                            bold = true,
                                            maxWidthDp = 76,
                                            maxLines = 1
                                        )
                                    }
                                }
                                Spacer(modifier = GlanceModifier.height(2.dp))
                                val detailLine = if (bannerInfo.resumeLineText.isNotBlank()) {
                                    "${bannerInfo.mainReasonText} — ${bannerInfo.resumeLineText}"
                                } else {
                                    bannerInfo.mainReasonText
                                }
                                WidgetCustomText(
                                    context = context,
                                    text = detailLine,
                                    fontSp = 9f,
                                    color = colors.textSecondary,
                                    bold = false,
                                    maxWidthDp = if (isNarrow) 175 else 248,
                                    maxLines = 2
                                )
                            }
                            Image(
                                provider = ImageProvider(R.drawable.ic_widget_chevron_right),
                                contentDescription = "Open Calendar",
                                colorFilter = ColorFilter.tint(colors.cp(colors.textSecondary)),
                                modifier = GlanceModifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarLegendSection(
    context: Context,
    colors: ResolvedWidgetColors,
    isNarrow: Boolean
) {
    Column(modifier = GlanceModifier.fillMaxWidth()) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendItem(context, colors, ResolvedWidgetColors.DOT_GENERAL, "সাধারণ ছুটি", isNarrow, GlanceModifier.defaultWeight())
            LegendItem(context, colors, ResolvedWidgetColors.DOT_EXECUTIVE, "নির্বাহী ছুটি", isNarrow, GlanceModifier.defaultWeight())
            LegendItem(context, colors, ResolvedWidgetColors.DOT_MUSLIM, "ঐচ্ছিক · মুসলিম", isNarrow, GlanceModifier.defaultWeight())
        }
        Spacer(modifier = GlanceModifier.height(3.dp))
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendItem(context, colors, ResolvedWidgetColors.DOT_HINDU, "ঐচ্ছিক · হিন্দু", isNarrow, GlanceModifier.defaultWeight())
            LegendItem(context, colors, ResolvedWidgetColors.DOT_COLLEGE, "কলেজ ছুটি", isNarrow, GlanceModifier.defaultWeight())
            LegendItem(context, colors, ResolvedWidgetColors.DOT_EXAM, "পরীক্ষা", isNarrow, GlanceModifier.defaultWeight())
        }
    }
}

@Composable
private fun LegendItem(
    context: Context,
    colors: ResolvedWidgetColors,
    dotColor: Color,
    label: String,
    isNarrow: Boolean,
    modifier: GlanceModifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = GlanceModifier
                .size(5.5.dp)
                .cornerRadius(3.dp)
                .background(colors.cp(dotColor))
        ) {}
        Spacer(modifier = GlanceModifier.width(3.dp))
        WidgetCustomText(
            context = context,
            text = label,
            fontSp = if (isNarrow) 8f else 9f,
            color = colors.textSecondary,
            bold = false,
            maxWidthDp = if (isNarrow) 58 else 80,
            maxLines = 1
        )
    }
}

private fun resolveDisplayDots(events: List<CalendarDayEvent>): List<Color> {
    val nonWeekend = events
        .filter { it.type != CalendarEventType.WEEKEND }
        .map { dotColorFor(it.type) }
        .distinct()
    return when {
        nonWeekend.isNotEmpty() -> nonWeekend.take(3)
        events.any { it.type == CalendarEventType.WEEKEND } -> listOf(ResolvedWidgetColors.DOT_WEEKEND)
        else -> emptyList()
    }
}

class PrevCalendarMonthAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        updateAppWidgetState(context, glanceId) { prefs ->
            val current = prefs[CalendarWidget.MONTH_OFFSET_KEY] ?: 0
            val next = (current - 1).coerceAtLeast(-12)
            prefs[CalendarWidget.MONTH_OFFSET_KEY] = next
            val todayBst = AcademicScheduleLogic.todayBst()
            val targetMonth = YearMonth.from(todayBst).plusMonths(next.toLong())
            prefs[CalendarWidget.SELECTED_DATE_ISO_KEY] = if (next == 0) {
                todayBst.toString()
            } else {
                targetMonth.atDay(1).toString()
            }
        }
        CalendarWidget().update(context, glanceId)
    }
}

class NextCalendarMonthAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        updateAppWidgetState(context, glanceId) { prefs ->
            val current = prefs[CalendarWidget.MONTH_OFFSET_KEY] ?: 0
            val next = (current + 1).coerceAtMost(24)
            prefs[CalendarWidget.MONTH_OFFSET_KEY] = next
            val todayBst = AcademicScheduleLogic.todayBst()
            val targetMonth = YearMonth.from(todayBst).plusMonths(next.toLong())
            prefs[CalendarWidget.SELECTED_DATE_ISO_KEY] = if (next == 0) {
                todayBst.toString()
            } else {
                targetMonth.atDay(1).toString()
            }
        }
        CalendarWidget().update(context, glanceId)
    }
}

class ResetCalendarTodayAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        updateAppWidgetState(context, glanceId) { prefs ->
            prefs[CalendarWidget.MONTH_OFFSET_KEY] = 0
            prefs[CalendarWidget.SELECTED_DATE_ISO_KEY] = AcademicScheduleLogic.todayBst().toString()
        }
        CalendarWidget().update(context, glanceId)
    }
}

class SelectCalendarDayAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val selectedIso = parameters[CalendarWidget.SELECTED_DAY_PARAM] ?: return
        updateAppWidgetState(context, glanceId) { prefs ->
            prefs[CalendarWidget.SELECTED_DATE_ISO_KEY] = selectedIso
        }
        CalendarWidget().update(context, glanceId)
    }
}

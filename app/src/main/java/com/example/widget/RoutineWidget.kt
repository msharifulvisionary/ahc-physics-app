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
import com.example.domain.model.ClassRoutine
import com.example.domain.model.HolidayScheduleLogic
import com.example.util.DeepLinkContract
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class RoutineWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(250.dp, 180.dp), // 4x3 / Compact Full Width
            DpSize(310.dp, 215.dp), // 5x3 Full Width · Half Height
            DpSize(340.dp, 290.dp)  // 5x4+ Taller Resized
        )
    )

    companion object {
        val DAY_OFFSET_KEY = intPreferencesKey("routine_day_offset")
        private val headerDateFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.US)
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = WidgetDataLoader.loadSnapshot(context, com.example.domain.model.WidgetType.ROUTINE)
        provideContent {
            val prefs = currentState<Preferences>()
            @Suppress("UNUSED_VARIABLE")
            val revision = prefs[WidgetDataLoader.REVISION_KEY]
            val dayOffset = (prefs[DAY_OFFSET_KEY] ?: 0).coerceIn(-6, 6)
            RoutineWidgetContent(context, snapshot, dayOffset)
        }
    }

    @Composable
    private fun RoutineWidgetContent(
        context: Context,
        snapshot: WidgetSnapshot,
        dayOffset: Int
    ) {
        val colors = snapshot.colors
        val size = LocalSize.current
        val isNarrow = size.width < 275.dp
        val nowInstant = Instant.now()
        val todayDate = AcademicScheduleLogic.todayBst(nowInstant)
        val nowTime = AcademicScheduleLogic.nowTimeBst(nowInstant)
        val selectedDate = todayDate.plusDays(dayOffset.toLong())
        val isToday = dayOffset == 0
        val dayLabel = "${AcademicScheduleLogic.dayShortEn(selectedDate.dayOfWeek).uppercase(Locale.US)} · ${selectedDate.format(headerDateFormatter)}"

        val dayRoutines = snapshot.allYearRoutines
            .filter { it.dayOfWeek == selectedDate.dayOfWeek.value }
            .sortedWith(
                compareBy<ClassRoutine>(
                    { AcademicScheduleLogic.parseLocalTime(it.startTime) ?: LocalTime.MAX },
                    { it.sortOrder },
                    { it.id }
                )
            )
        val selectedHolidayStatus = HolidayScheduleLogic.resolveDayHolidayStatus(selectedDate, snapshot.holidays)
        val highlight = if (isToday) {
            AcademicScheduleLogic.resolveTodayHighlight(dayRoutines, nowTime)
        } else {
            null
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
                subtitle = "Class Routine",
                colors = colors,
                isOffline = snapshot.isOffline,
                cacheAgeLabel = snapshot.cacheAgeLabel,
                compact = isNarrow,
                onHeaderClick = WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_ROUTINE)
            ) {
                DaySwitcherPill(colors = colors, label = dayLabel, compact = isNarrow)
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            when {
                selectedHolidayStatus.isClosedDay -> {
                    SereneHolidayCard(
                        context = context,
                        snapshot = snapshot,
                        closureReason = selectedHolidayStatus.homeClosureReason,
                        selectedDate = selectedDate
                    )
                }
                dayRoutines.isEmpty() -> {
                    EmptyRoutineCard(context = context, snapshot = snapshot)
                }
                else -> {
                    LazyColumn(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .defaultWeight()
                    ) {
                        itemsIndexed(dayRoutines) { idx, routine ->
                            val partialHoliday = HolidayScheduleLogic.findOverlappingPartialHoliday(
                                routine,
                                selectedHolidayStatus.partialHolidays
                            )
                            val isCancelled = partialHoliday != null
                            val isLive = isToday && !isCancelled && routine.id == highlight?.currentClass?.id
                            val isNext = isToday && !isCancelled && highlight?.currentClass == null &&
                                routine.id == highlight?.nextClass?.id
                            val endTime = AcademicScheduleLogic.parseLocalTime(routine.endTime)
                                ?: AcademicScheduleLogic.parseLocalTime(routine.startTime)?.plusMinutes(45)
                            val isCompleted = isToday && !isLive && !isNext && !isCancelled &&
                                (endTime != null && !nowTime.isBefore(endTime))

                            Column(
                                modifier = GlanceModifier
                                    .fillMaxWidth()
                                    .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_ROUTINE))
                            ) {
                                RoutineClassRow(
                                    context = context,
                                    routine = routine,
                                    todayDateBst = todayDate,
                                    nowTimeBst = nowTime,
                                    nowEpochMs = nowInstant.toEpochMilli(),
                                    periodNumber = idx + 1,
                                    isLive = isLive,
                                    isNext = isNext,
                                    isCompleted = isCompleted,
                                    isCancelled = isCancelled,
                                    cancelledReason = partialHoliday?.title,
                                    compact = isNarrow,
                                    showTeacher = snapshot.prefs.showTeacherAndRoom,
                                    colors = colors
                                )
                                if (idx < dayRoutines.lastIndex) {
                                    Spacer(modifier = GlanceModifier.height(7.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun DaySwitcherPill(
        colors: ResolvedWidgetColors,
        label: String,
        compact: Boolean
    ) {
        Row(
            modifier = GlanceModifier
                .background(colors.cp(colors.cardBg))
                .cornerRadius(12.dp)
                .padding(horizontal = 4.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = GlanceModifier
                    .size(20.dp)
                    .cornerRadius(10.dp)
                    .clickable(actionRunCallback<PrevRoutineDayAction>()),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_chevron_left),
                    contentDescription = "Previous day",
                    colorFilter = ColorFilter.tint(colors.cp(colors.textSecondary)),
                    modifier = GlanceModifier.size(12.dp)
                )
            }
            Spacer(modifier = GlanceModifier.width(2.dp))
            Text(
                text = label,
                style = TextStyle(
                    color = colors.cp(colors.textPrimary),
                    fontSize = if (compact) 8.5.sp else 9.5.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
            Spacer(modifier = GlanceModifier.width(2.dp))
            Box(
                modifier = GlanceModifier
                    .size(20.dp)
                    .cornerRadius(10.dp)
                    .clickable(actionRunCallback<NextRoutineDayAction>()),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_chevron_right),
                    contentDescription = "Next day",
                    colorFilter = ColorFilter.tint(colors.cp(colors.textSecondary)),
                    modifier = GlanceModifier.size(12.dp)
                )
            }
        }
    }

    @Composable
    private fun RoutineClassRow(
        context: Context,
        routine: ClassRoutine,
        todayDateBst: LocalDate,
        nowTimeBst: LocalTime,
        nowEpochMs: Long,
        periodNumber: Int,
        isLive: Boolean,
        isNext: Boolean,
        isCompleted: Boolean,
        isCancelled: Boolean = false,
        cancelledReason: String? = null,
        compact: Boolean,
        showTeacher: Boolean,
        colors: ResolvedWidgetColors
    ) {
        val bgColor = when {
            isCancelled -> colors.noticeStripBg
            isLive -> colors.liveHighlightBg
            isCompleted -> colors.subtleSurface
            else -> colors.cardBg
        }
        val periodText = when {
            isCancelled -> "P$periodNumber · OFF"
            isLive -> "P$periodNumber · LIVE"
            isNext -> "P$periodNumber · NEXT"
            isCompleted -> "P$periodNumber · DONE"
            else -> "P$periodNumber"
        }
        val progressFraction = if (isLive) {
            AcademicScheduleLogic.computeLiveClassProgressFraction(routine, nowTimeBst)
        } else {
            null
        }
        val targetEpochMs = when {
            isLive -> AcademicScheduleLogic.classEndEpochMs(routine, todayDateBst)
            isNext -> AcademicScheduleLogic.classStartEpochMs(routine, todayDateBst)
            else -> null
        }
        val remainingMs = targetEpochMs?.let { (it - nowEpochMs).coerceAtLeast(0L) }
        val timeRange = AcademicScheduleLogic.formatTimeRange(routine.startTime, routine.endTime)
        val initials = AcademicScheduleLogic.teacherInitials(routine.teacherName)
        val cleanTeacher = AcademicScheduleLogic.cleanTeacherDisplayName(routine.teacherName)

        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(colors.cp(bgColor))
                .cornerRadius(14.dp)
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isLive) {
                    Box(
                        modifier = GlanceModifier
                            .width(3.5.dp)
                            .height(22.dp)
                            .background(colors.cp(colors.brandTeal))
                            .cornerRadius(2.dp)
                    ) {}
                    Spacer(modifier = GlanceModifier.width(7.dp))
                }

                // Period Pill
                Box(
                    modifier = GlanceModifier
                        .background(
                            colors.cp(
                                when {
                                    isLive -> colors.brandTeal
                                    isNext -> colors.brandTealTint
                                    isCancelled -> colors.noticePdfBg
                                    else -> colors.pillBg
                                }
                            )
                        )
                        .cornerRadius(8.dp)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = periodText,
                        style = TextStyle(
                            color = colors.cp(
                                when {
                                    isLive -> Color.White
                                    isNext -> colors.brandTealText
                                    isCancelled -> colors.noticePdfText
                                    else -> colors.textSecondary
                                }
                            ),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }

                Spacer(modifier = GlanceModifier.width(7.dp))

                Text(
                    text = timeRange,
                    style = TextStyle(
                        color = colors.cp(if (isLive) colors.brandTealText else colors.textSecondary),
                        fontSize = 9.sp,
                        fontWeight = if (isLive) FontWeight.Bold else FontWeight.Medium
                    ),
                    maxLines = 1
                )
            }

            Spacer(modifier = GlanceModifier.height(4.dp))

            WidgetCustomText(
                context = context,
                text = routine.subjectName,
                fontSp = if (compact) 11f else 12f,
                color = if (isCompleted) colors.textSecondary else colors.textPrimary,
                bold = true,
                maxWidthDp = if (compact) 185 else 270,
                maxLines = 2
            )

            if (isCancelled && !cancelledReason.isNullOrBlank()) {
                Spacer(modifier = GlanceModifier.height(2.dp))
                Text(
                    text = cancelledReason,
                    style = TextStyle(
                        color = colors.cp(colors.noticePdfText),
                        fontSize = 8.5.sp
                    ),
                    maxLines = 1
                )
            } else if (showTeacher && cleanTeacher.isNotBlank()) {
                Spacer(modifier = GlanceModifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = GlanceModifier
                            .size(18.dp)
                            .cornerRadius(9.dp)
                            .background(colors.cp(if (isLive) colors.brandTealTint else colors.avatarBg)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = TextStyle(
                                color = colors.cp(if (isLive) colors.brandTealText else colors.avatarText),
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = GlanceModifier.width(5.dp))
                    Text(
                        text = cleanTeacher,
                        style = TextStyle(
                            color = colors.cp(colors.textSecondary),
                            fontSize = 9.sp
                        ),
                        maxLines = 1
                    )
                }
            }

            if (isLive && progressFraction != null) {
                Spacer(modifier = GlanceModifier.height(5.dp))
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (remainingMs != null) {
                        WidgetCustomText(
                            context = context,
                            text = AcademicScheduleLogic.formatRemainingLabelBn(remainingMs),
                            fontSp = 8.5f,
                            color = colors.brandTealText,
                            bold = true,
                            maxWidthDp = if (compact) 105 else 155,
                            maxLines = 1,
                            modifier = GlanceModifier.defaultWeight()
                        )
                    } else {
                        Spacer(modifier = GlanceModifier.defaultWeight())
                    }
                    if (targetEpochMs != null && targetEpochMs > nowEpochMs) {
                        WidgetCountdownChronometer(
                            context = context,
                            targetEpochMs = targetEpochMs,
                            format = "%s",
                            textColor = colors.brandTealText,
                            fontSp = 9f
                        )
                    }
                }
                Spacer(modifier = GlanceModifier.height(3.dp))
                val trackW = if (compact) 172 else 252
                val fillW = (trackW * progressFraction).toInt().coerceIn(14, trackW)
                Row(
                    modifier = GlanceModifier
                        .width(trackW.dp)
                        .height(3.dp)
                        .background(colors.cp(colors.brandTealTint))
                        .cornerRadius(2.dp)
                ) {
                    Box(
                        modifier = GlanceModifier
                            .width(fillW.dp)
                            .height(3.dp)
                            .background(colors.cp(colors.brandTeal))
                            .cornerRadius(2.dp)
                    ) {}
                }
            } else if (isNext && targetEpochMs != null && targetEpochMs > nowEpochMs) {
                val nextRemainingMs = targetEpochMs - nowEpochMs
                Spacer(modifier = GlanceModifier.height(5.dp))
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(colors.cp(colors.subtleSurface))
                        .cornerRadius(8.dp)
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WidgetCustomText(
                        context = context,
                        text = AcademicScheduleLogic.formatStartsInLabelBn(nextRemainingMs),
                        fontSp = 8.5f,
                        color = colors.brandTealText,
                        bold = true,
                        maxWidthDp = if (compact) 105 else 160,
                        maxLines = 1,
                        modifier = GlanceModifier.defaultWeight()
                    )
                    WidgetCountdownChronometer(
                        context = context,
                        targetEpochMs = targetEpochMs,
                        format = "%s",
                        textColor = colors.brandTealText,
                        fontSp = 8.5f
                    )
                }
            }
        }
    }

    @Composable
    private fun SereneHolidayCard(
        context: Context,
        snapshot: WidgetSnapshot,
        closureReason: String,
        selectedDate: LocalDate
    ) {
        val colors = snapshot.colors
        val nextScheduled = AcademicScheduleLogic.findNextScheduledClass(
            allYearRoutines = snapshot.allYearRoutines,
            holidays = snapshot.holidays,
            fromDate = selectedDate
        )
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(colors.cp(colors.subtleSurface))
                .cornerRadius(14.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_ROUTINE)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WidgetPillBadge(
                text = "Off Day",
                bgColor = colors.brandTealTint,
                textColor = colors.brandTealText,
                fontSp = 9
            )
            Spacer(modifier = GlanceModifier.height(5.dp))
            WidgetCustomText(
                context = context,
                text = closureReason.ifBlank { "আজ নিয়মিত ক্লাস নেই" },
                fontSp = 12.5f,
                color = colors.textPrimary,
                bold = true,
                maxWidthDp = 210,
                maxLines = 2
            )
            if (nextScheduled != null) {
                Spacer(modifier = GlanceModifier.height(5.dp))
                val (nextDate, nextRoutine) = nextScheduled
                val resumeCountdownBn = AcademicScheduleLogic.formatHolidayResumeCountdownBn(selectedDate, nextDate)
                val nextTime = AcademicScheduleLogic.formatShortTime(nextRoutine.startTime)
                WidgetPillBadge(
                    text = resumeCountdownBn,
                    bgColor = colors.cardBg,
                    textColor = colors.brandTealText,
                    fontSp = 8
                )
                Spacer(modifier = GlanceModifier.height(3.dp))
                Text(
                    text = "${nextTime} · ${nextRoutine.subjectName}",
                    style = TextStyle(
                        color = colors.cp(colors.textSecondary),
                        fontSize = 9.5.sp
                    ),
                    maxLines = 1
                )
            }
        }
    }

    @Composable
    private fun EmptyRoutineCard(context: Context, snapshot: WidgetSnapshot) {
        val colors = snapshot.colors
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(colors.cp(colors.cardBg))
                .cornerRadius(14.dp)
                .padding(12.dp)
                .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_ROUTINE)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WidgetCustomText(
                context = context,
                text = if (!snapshot.isBackendConfigured) {
                    "Sync needed for routines"
                } else {
                    "No classes scheduled"
                },
                fontSp = 12f,
                color = colors.textPrimary,
                bold = true,
                maxWidthDp = 200,
                maxLines = 1
            )
        }
    }
}

class PrevRoutineDayAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        updateAppWidgetState(context, glanceId) { prefs ->
            val current = prefs[RoutineWidget.DAY_OFFSET_KEY] ?: 0
            prefs[RoutineWidget.DAY_OFFSET_KEY] = (current - 1).coerceAtLeast(-3)
        }
        RoutineWidget().update(context, glanceId)
    }
}

class NextRoutineDayAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        updateAppWidgetState(context, glanceId) { prefs ->
            val current = prefs[RoutineWidget.DAY_OFFSET_KEY] ?: 0
            prefs[RoutineWidget.DAY_OFFSET_KEY] = (current + 1).coerceAtMost(6)
        }
        RoutineWidget().update(context, glanceId)
    }
}

class RoutineWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = RoutineWidget()
}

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
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class RoutineWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(160.dp, 110.dp), // 2x2
            DpSize(260.dp, 72.dp),  // 4x1
            DpSize(260.dp, 155.dp), // 4x2
            DpSize(320.dp, 230.dp)  // 4x3
        )
    )

    companion object {
        val DAY_OFFSET_KEY = intPreferencesKey("routine_day_offset")
        private val headerDateFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.US)
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = WidgetDataLoader.loadSnapshot(context)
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
        val tier = WidgetSizeTier.resolve(size)
        val todayDate = LocalDate.now()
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
            AcademicScheduleLogic.resolveTodayHighlight(dayRoutines)
        } else {
            null
        }

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(colors.cp(colors.outerBg))
                .cornerRadius(24.dp)
                .padding(14.dp)
                .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_ROUTINE))
        ) {
            WidgetUnifiedHeader(
                context = context,
                subtitle = "Class Routine",
                colors = colors,
                isOffline = snapshot.isOffline,
                cacheAgeLabel = snapshot.cacheAgeLabel,
                compact = tier == WidgetSizeTier.COMPACT_4X1 || tier == WidgetSizeTier.COMPACT_2X2,
                onHeaderClick = WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_ROUTINE)
            ) {
                if (tier != WidgetSizeTier.COMPACT_2X2) {
                    DaySwitcherPill(colors = colors, label = dayLabel)
                }
            }

            if (tier == WidgetSizeTier.COMPACT_2X2) {
                Spacer(modifier = GlanceModifier.height(6.dp))
                DaySwitcherPill(colors = colors, label = dayLabel, fullWidth = true)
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
                tier == WidgetSizeTier.COMPACT_4X1 -> {
                    val spotlight = highlight?.currentClass ?: highlight?.nextClass ?: dayRoutines.first()
                    val index = dayRoutines.indexOfFirst { it.id == spotlight.id }.coerceAtLeast(0)
                    RoutineClassRow(
                        context = context,
                        routine = spotlight,
                        periodNumber = index + 1,
                        isLive = isToday && spotlight.id == highlight?.currentClass?.id,
                        isNext = isToday && highlight?.currentClass == null && spotlight.id == highlight?.nextClass?.id,
                        compact = true,
                        showTeacher = snapshot.prefs.showTeacherAndRoom && !snapshot.prefs.compactWidgetMode,
                        colors = colors
                    )
                }
                else -> {
                    val maxRows = when {
                        snapshot.prefs.compactWidgetMode -> 2
                        tier == WidgetSizeTier.COMPACT_2X2 -> 2
                        tier == WidgetSizeTier.MEDIUM_4X2 -> 3
                        else -> 4
                    }
                    val visible = dayRoutines.take(maxRows)
                    Column(modifier = GlanceModifier.fillMaxWidth()) {
                        visible.forEachIndexed { idx, routine ->
                            val partialHoliday = HolidayScheduleLogic.findOverlappingPartialHoliday(
                                routine,
                                selectedHolidayStatus.partialHolidays
                            )
                            val isCancelled = partialHoliday != null
                            val isLive = isToday && !isCancelled && routine.id == highlight?.currentClass?.id
                            val isNext = isToday && !isCancelled && highlight?.currentClass == null &&
                                routine.id == highlight?.nextClass?.id

                            RoutineClassRow(
                                context = context,
                                routine = routine,
                                periodNumber = idx + 1,
                                isLive = isLive,
                                isNext = isNext,
                                isCancelled = isCancelled,
                                cancelledReason = partialHoliday?.title,
                                compact = tier == WidgetSizeTier.COMPACT_2X2,
                                showTeacher = snapshot.prefs.showTeacherAndRoom && !snapshot.prefs.compactWidgetMode,
                                colors = colors
                            )
                            if (idx < visible.lastIndex) {
                                Spacer(modifier = GlanceModifier.height(7.dp))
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
        fullWidth: Boolean = false
    ) {
        Row(
            modifier = (if (fullWidth) GlanceModifier.fillMaxWidth() else GlanceModifier)
                .background(colors.cp(colors.cardBg))
                .cornerRadius(14.dp)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = GlanceModifier
                    .size(22.dp)
                    .cornerRadius(11.dp)
                    .clickable(actionRunCallback<PrevRoutineDayAction>()),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_chevron_left),
                    contentDescription = "Previous day",
                    colorFilter = ColorFilter.tint(colors.cp(colors.textSecondary)),
                    modifier = GlanceModifier.size(13.dp)
                )
            }
            Spacer(modifier = GlanceModifier.width(4.dp))
            Text(
                text = label,
                style = TextStyle(
                    color = colors.cp(colors.textPrimary),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
            Spacer(modifier = GlanceModifier.width(4.dp))
            Box(
                modifier = GlanceModifier
                    .size(22.dp)
                    .cornerRadius(11.dp)
                    .clickable(actionRunCallback<NextRoutineDayAction>()),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_chevron_right),
                    contentDescription = "Next day",
                    colorFilter = ColorFilter.tint(colors.cp(colors.textSecondary)),
                    modifier = GlanceModifier.size(13.dp)
                )
            }
        }
    }

    @Composable
    private fun RoutineClassRow(
        context: Context,
        routine: ClassRoutine,
        periodNumber: Int,
        isLive: Boolean,
        isNext: Boolean,
        isCancelled: Boolean = false,
        cancelledReason: String? = null,
        compact: Boolean,
        showTeacher: Boolean,
        colors: ResolvedWidgetColors
    ) {
        val bgColor = when {
            isCancelled -> colors.noticeStripBg
            isLive -> colors.liveHighlightBg
            else -> colors.cardBg
        }
        val periodText = when {
            isCancelled -> "P$periodNumber"
            isLive -> "P$periodNumber · LIVE"
            isNext -> "P$periodNumber · NEXT"
            else -> "P$periodNumber"
        }
        val progressFraction = if (isLive) {
            AcademicScheduleLogic.computeLiveClassProgressFraction(routine)
        } else {
            null
        }
        val timeRange = AcademicScheduleLogic.formatTimeRange(routine.startTime, routine.endTime)
        val initials = AcademicScheduleLogic.teacherInitials(routine.teacherName)
        val cleanTeacher = AcademicScheduleLogic.cleanTeacherDisplayName(routine.teacherName)

        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(colors.cp(bgColor))
                .cornerRadius(14.dp)
        ) {
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .padding(start = if (isLive) 0.dp else 10.dp, end = 10.dp, top = 7.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isLive) {
                    Box(
                        modifier = GlanceModifier
                            .width(4.dp)
                            .height(26.dp)
                            .background(colors.cp(colors.brandTeal))
                            .cornerRadius(2.dp)
                    ) {}
                    Spacer(modifier = GlanceModifier.width(7.dp))
                }

                // Period Badge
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
                        .cornerRadius(10.dp)
                        .padding(horizontal = 7.dp, vertical = 3.dp),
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
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }

                if (!compact) {
                    Spacer(modifier = GlanceModifier.width(8.dp))
                    Text(
                        text = timeRange,
                        style = TextStyle(
                            color = colors.cp(colors.textSecondary),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                }

                Spacer(modifier = GlanceModifier.width(8.dp))

                Column(modifier = GlanceModifier.defaultWeight()) {
                    WidgetCustomText(
                        context = context,
                        text = routine.subjectName,
                        fontSp = if (compact) 11f else 12f,
                        color = colors.textPrimary,
                        bold = true,
                        maxWidthDp = if (compact) 110 else 135,
                        maxLines = 1
                    )
                    if (isCancelled && !cancelledReason.isNullOrBlank()) {
                        Text(
                            text = cancelledReason,
                            style = TextStyle(
                                color = colors.cp(colors.noticePdfText),
                                fontSize = 8.5.sp
                            ),
                            maxLines = 1
                        )
                    } else if (compact) {
                        Text(
                            text = timeRange,
                            style = TextStyle(
                                color = colors.cp(colors.textMuted),
                                fontSize = 8.5.sp
                            ),
                            maxLines = 1
                        )
                    }
                }

                if (showTeacher && !compact && cleanTeacher.isNotBlank()) {
                    Spacer(modifier = GlanceModifier.width(6.dp))
                    Box(
                        modifier = GlanceModifier
                            .size(22.dp)
                            .cornerRadius(11.dp)
                            .background(colors.cp(if (isLive) colors.brandTealTint else colors.avatarBg)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = TextStyle(
                                color = colors.cp(if (isLive) colors.brandTealText else colors.avatarText),
                                fontSize = 8.sp,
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
                            fontSize = 9.5.sp
                        ),
                        maxLines = 1,
                        modifier = GlanceModifier.width(74.dp)
                    )
                }
            }

            // Live class progress bar
            if (progressFraction != null) {
                val fillSteps = (progressFraction * 100).toInt().coerceIn(8, 98)
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .padding(start = 11.dp, end = 10.dp, bottom = 5.dp)
                        .height(3.dp)
                        .background(colors.cp(colors.brandTealTint))
                        .cornerRadius(2.dp)
                ) {
                    Box(
                        modifier = GlanceModifier
                            .width((fillSteps * 2.2f).toInt().coerceAtLeast(16).dp)
                            .height(3.dp)
                            .background(colors.cp(colors.brandTeal))
                            .cornerRadius(2.dp)
                    ) {}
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
                .padding(horizontal = 12.dp, vertical = 10.dp),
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
                maxWidthDp = 240,
                maxLines = 1
            )
            if (nextScheduled != null) {
                Spacer(modifier = GlanceModifier.height(4.dp))
                val (nextDate, nextRoutine) = nextScheduled
                val nextDayShort = AcademicScheduleLogic.dayShortEn(nextDate.dayOfWeek)
                val nextTime = AcademicScheduleLogic.formatShortTime(nextRoutine.startTime)
                Text(
                    text = "Next class: $nextDayShort $nextTime · ${nextRoutine.subjectName}",
                    style = TextStyle(
                        color = colors.cp(colors.textSecondary),
                        fontSize = 10.sp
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
                .padding(12.dp),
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
                maxWidthDp = 220,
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

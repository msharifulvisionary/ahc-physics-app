package com.example.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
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
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.ClassRoutine
import com.example.domain.model.ClassType
import com.example.domain.model.HolidayScheduleLogic
import com.example.util.DeepLinkContract
import java.time.LocalDate

class RoutineWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(180.dp, 110.dp),
            DpSize(250.dp, 160.dp),
            DpSize(320.dp, 240.dp)
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = WidgetDataLoader.loadSnapshot(context)
        provideContent {
            @Suppress("UNUSED_VARIABLE")
            val revision = currentState<Preferences>()[WidgetDataLoader.REVISION_KEY]
            RoutineWidgetContent(context, snapshot)
        }
    }

    @Composable
    private fun RoutineWidgetContent(context: Context, snapshot: WidgetSnapshot) {
        val size = LocalSize.current
        val showExtended = size.height >= 150.dp
        val today = LocalDate.now().dayOfWeek

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(WidgetPalette.surfaceBg)
                .cornerRadius(22.dp)
                .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_ROUTINE))
        ) {
            WidgetBrandHeader(
                title = "Routine • রুটিন (${snapshot.prefs.academicYear.shortLabel})",
                subtitle = AcademicScheduleLogic.dayFullBilingual(today),
                onHeaderClick = WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_ROUTINE)
            )

            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(10.dp)
            ) {
                when {
                    snapshot.todayHolidayStatus.isClosedDay -> {
                        HolidayRoutineWidgetState(snapshot)
                    }
                    snapshot.todayRoutines.isEmpty() -> {
                        EmptyRoutineWidgetState(snapshot)
                    }
                    else -> {
                        val maxItems = if (showExtended) 5 else 2
                        val list = snapshot.todayRoutines.take(maxItems)
                        LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                            itemsIndexed(list) { _, routine ->
                                val overlappingHoliday = HolidayScheduleLogic.findOverlappingPartialHoliday(
                                    routine,
                                    snapshot.todayHolidayStatus.partialHolidays
                                )
                                val isHighlighted = overlappingHoliday == null && (
                                    routine.id == snapshot.currentClass?.id ||
                                        (snapshot.currentClass == null && routine.id == snapshot.nextClass?.id)
                                    )
                                Column(modifier = GlanceModifier.fillMaxWidth()) {
                                    RoutineWidgetRow(
                                        routine = routine,
                                        isCurrent = overlappingHoliday == null && routine.id == snapshot.currentClass?.id,
                                        isNext = isHighlighted && routine.id != snapshot.currentClass?.id,
                                        showDetails = snapshot.prefs.showTeacherAndRoom && !snapshot.prefs.compactWidgetMode,
                                        cancelledReason = overlappingHoliday?.title
                                    )
                                    Spacer(modifier = GlanceModifier.height(6.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun RoutineWidgetRow(
        routine: ClassRoutine,
        isCurrent: Boolean,
        isNext: Boolean,
        showDetails: Boolean,
        cancelledReason: String? = null
    ) {
        val isCancelled = !cancelledReason.isNullOrBlank()
        val bg = when {
            isCancelled -> WidgetPalette.urgentCardBg
            isCurrent || isNext -> WidgetPalette.highlightCardBg
            else -> WidgetPalette.cardBg
        }
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(bg)
                .cornerRadius(14.dp)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = GlanceModifier.width(68.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = AcademicScheduleLogic.formatShortTime(routine.startTime),
                    style = TextStyle(
                        color = when {
                            isCancelled -> WidgetPalette.urgentText
                            isCurrent || isNext -> WidgetPalette.accentCyan
                            else -> WidgetPalette.textPrimary
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Spacer(modifier = GlanceModifier.height(2.dp))
                when {
                    isCancelled -> {
                        Box(
                            modifier = GlanceModifier
                                .background(WidgetPalette.urgentBadgeBg)
                                .cornerRadius(5.dp)
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "বন্ধ",
                                style = TextStyle(
                                    color = WidgetPalette.onHeader,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                    isCurrent || isNext -> {
                        Box(
                            modifier = GlanceModifier
                                .background(WidgetPalette.liveBadgeBg)
                                .cornerRadius(5.dp)
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = if (isCurrent) "NOW" else "NEXT",
                                style = TextStyle(
                                    color = WidgetPalette.onHeader,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                    routine.classType == ClassType.PRACTICAL -> {
                        Box(
                            modifier = GlanceModifier
                                .background(WidgetPalette.badgePracticalBg)
                                .cornerRadius(5.dp)
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "LAB",
                                style = TextStyle(
                                    color = WidgetPalette.badgePracticalText,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
            Spacer(modifier = GlanceModifier.width(8.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = routine.subjectName,
                    style = TextStyle(
                        color = WidgetPalette.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                if (isCancelled) {
                    Text(
                        text = "ক্লাস বন্ধ: $cancelledReason",
                        style = TextStyle(
                            color = WidgetPalette.urgentText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                } else if (showDetails) {
                    val meta = listOfNotNull(
                        routine.teacherName.takeIf { it.isNotBlank() },
                        routine.roomNumber.takeIf { it.isNotBlank() }?.let { "Room $it" }
                    ).joinToString(" • ")
                    if (meta.isNotEmpty()) {
                        Text(
                            text = meta,
                            style = TextStyle(
                                color = WidgetPalette.textSecondary,
                                fontSize = 10.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun HolidayRoutineWidgetState(snapshot: WidgetSnapshot) {
        val status = snapshot.todayHolidayStatus
        val badgeText = if (status.fullDayReasons.isNotEmpty()) {
            "ছুটির দিন • HOLIDAY"
        } else {
            "সাপ্তাহিক ছুটি • OFF DAY"
        }
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(WidgetPalette.urgentCardBg)
                .cornerRadius(14.dp)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = badgeText,
                style = TextStyle(
                    color = WidgetPalette.urgentText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
            Spacer(modifier = GlanceModifier.height(3.dp))
            Text(
                text = "আজ বিভাগীয় ক্লাস বন্ধ",
                style = TextStyle(
                    color = WidgetPalette.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
            if (status.homeClosureReason.isNotBlank()) {
                Spacer(modifier = GlanceModifier.height(2.dp))
                Text(
                    text = status.homeClosureReason,
                    style = TextStyle(
                        color = WidgetPalette.textSecondary,
                        fontSize = 10.sp
                    ),
                    maxLines = 3
                )
            }
        }
    }

    @Composable
    private fun EmptyRoutineWidgetState(snapshot: WidgetSnapshot) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(WidgetPalette.cardBg)
                .cornerRadius(14.dp)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (!snapshot.isBackendConfigured) {
                    "Connect Supabase to sync routines"
                } else {
                    "No classes scheduled today"
                },
                style = TextStyle(
                    color = WidgetPalette.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.height(2.dp))
            Text(
                text = if (!snapshot.isBackendConfigured) {
                    "রুটিন দেখতে সুপাবেজ সংযুক্ত করুন"
                } else {
                    "আজ কোনো ক্লাস নির্ধারিত নেই"
                },
                style = TextStyle(
                    color = WidgetPalette.textSecondary,
                    fontSize = 10.sp
                )
            )
        }
    }
}

class RoutineWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = RoutineWidget()
}

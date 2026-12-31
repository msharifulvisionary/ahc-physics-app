package com.example.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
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
import com.example.domain.model.HolidayScheduleLogic
import com.example.domain.model.NoticeCategory
import com.example.util.DeepLinkContract

class CombinedWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(250.dp, 180.dp),
            DpSize(320.dp, 260.dp)
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = WidgetDataLoader.loadSnapshot(context)
        provideContent {
            @Suppress("UNUSED_VARIABLE")
            val revision = currentState<Preferences>()[WidgetDataLoader.REVISION_KEY]
            CombinedWidgetContent(context, snapshot)
        }
    }

    @Composable
    private fun CombinedWidgetContent(context: Context, snapshot: WidgetSnapshot) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(WidgetPalette.surfaceBg)
                .cornerRadius(22.dp)
        ) {
            WidgetBrandHeader(
                title = "AHC Physics • পদার্থবিজ্ঞান",
                subtitle = "${snapshot.prefs.academicYear.shortLabel} • ${snapshot.prefs.academicSession}",
                onHeaderClick = WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_DASHBOARD)
            )

            // Three Structured Cards
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Next Class / Routine or Holiday Closure
                val holidayStatus = snapshot.todayHolidayStatus
                if (holidayStatus.isClosedDay) {
                    val headerLabel = if (holidayStatus.fullDayReasons.isNotEmpty()) {
                        "HOLIDAY • ছুটির দিন"
                    } else {
                        "WEEKEND • সাপ্তাহিক ছুটি"
                    }
                    Column(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .background(WidgetPalette.urgentCardBg)
                            .cornerRadius(14.dp)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_ROUTINE))
                    ) {
                        Text(
                            text = headerLabel,
                            style = TextStyle(
                                color = WidgetPalette.urgentText,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = "আজ বিভাগীয় ক্লাস বন্ধ",
                            style = TextStyle(
                                color = WidgetPalette.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                        if (holidayStatus.homeClosureReason.isNotBlank()) {
                            Text(
                                text = holidayStatus.homeClosureReason,
                                style = TextStyle(
                                    color = WidgetPalette.textSecondary,
                                    fontSize = 10.sp
                                ),
                                maxLines = 1
                            )
                        }
                    }
                } else {
                    val spotlight = snapshot.currentClass ?: snapshot.nextClass ?: snapshot.todayRoutines.firstOrNull()
                    val partialHoliday = spotlight?.let {
                        HolidayScheduleLogic.findOverlappingPartialHoliday(it, holidayStatus.partialHolidays)
                    }
                    val isCancelled = partialHoliday != null
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .background(
                                when {
                                    isCancelled -> WidgetPalette.urgentCardBg
                                    spotlight != null -> WidgetPalette.highlightCardBg
                                    else -> WidgetPalette.cardBg
                                }
                            )
                            .cornerRadius(14.dp)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_ROUTINE)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                text = when {
                                    isCancelled -> "CANCELLED • ক্লাস বন্ধ (${partialHoliday?.title})"
                                    snapshot.currentClass != null -> "NOW IN CLASS • চলমান ক্লাস"
                                    snapshot.nextClass != null -> "NEXT CLASS • পরবর্তী ক্লাস"
                                    else -> "TODAY'S ROUTINE • আজকের রুটিন"
                                },
                                style = TextStyle(
                                    color = if (isCancelled) WidgetPalette.urgentText else WidgetPalette.accentCyan,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = spotlight?.subjectName
                                    ?: if (!snapshot.isBackendConfigured) "Connect Supabase to sync"
                                    else "No classes scheduled today",
                                style = TextStyle(
                                    color = WidgetPalette.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                        }
                        if (spotlight != null) {
                            Spacer(modifier = GlanceModifier.width(6.dp))
                            Box(
                                modifier = GlanceModifier
                                    .background(if (isCancelled) WidgetPalette.urgentBadgeBg else WidgetPalette.liveBadgeBg)
                                    .cornerRadius(7.dp)
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (isCancelled) "বন্ধ" else AcademicScheduleLogic.formatShortTime(spotlight.startTime),
                                    style = TextStyle(
                                        color = WidgetPalette.onHeader,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = GlanceModifier.height(6.dp))

                // 2. Latest Important Notice
                val latestNotice = snapshot.notices.firstOrNull { it.category == NoticeCategory.IMPORTANT }
                    ?: snapshot.notices.firstOrNull()
                val noticeRoute = if (latestNotice != null) {
                    DeepLinkContract.noticeDetailRoute(latestNotice.id)
                } else {
                    DeepLinkContract.ROUTE_NOTICES
                }
                val isUrgent = latestNotice?.category == NoticeCategory.IMPORTANT
                Column(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(if (isUrgent) WidgetPalette.urgentCardBg else WidgetPalette.cardBg)
                        .cornerRadius(14.dp)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .clickable(WidgetDataLoader.openRouteAction(context, noticeRoute))
                ) {
                    Text(
                        text = if (isUrgent) {
                            "URGENT NOTICE • জরুরি নোটিশ"
                        } else {
                            "LATEST NOTICE • সর্বশেষ নোটিশ"
                        },
                        style = TextStyle(
                            color = if (isUrgent) WidgetPalette.urgentText else WidgetPalette.accentCyan,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = latestNotice?.title
                            ?: if (!snapshot.isBackendConfigured) "Add Supabase keys in Secrets"
                            else "No published notices",
                        style = TextStyle(
                            color = WidgetPalette.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                }

                Spacer(modifier = GlanceModifier.height(6.dp))

                // 3. Upcoming Exam Countdown
                val exam = snapshot.nextExam
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(WidgetPalette.cardBg)
                        .cornerRadius(14.dp)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_STUDY)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = "UPCOMING EXAM • পরীক্ষা",
                            style = TextStyle(
                                color = WidgetPalette.accentCyan,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = exam?.exam?.title ?: "No upcoming exam published",
                            style = TextStyle(
                                color = WidgetPalette.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    }
                    if (exam != null) {
                        Spacer(modifier = GlanceModifier.width(8.dp))
                        Box(
                            modifier = GlanceModifier
                                .background(WidgetPalette.navyBadgeBg)
                                .cornerRadius(7.dp)
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "${exam.daysRemaining}d left",
                                style = TextStyle(
                                    color = WidgetPalette.onHeader,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

class CombinedWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CombinedWidget()
}

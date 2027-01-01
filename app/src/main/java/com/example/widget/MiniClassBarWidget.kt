package com.example.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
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
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.R
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.WidgetType
import com.example.util.DeepLinkContract
import com.example.util.ExamExportUtils
import com.example.util.ExamSubjectStatus
import java.time.Instant

/**
 * Compact 4x1 single-line Live Class Bar widget designed to sit neatly at the top
 * or bottom of a student's home screen with real-time Chronometer countdown,
 * holiday resume countdown, and Bengali offline sync badge.
 */
class MiniClassBarWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(220.dp, 48.dp),
            DpSize(310.dp, 56.dp),
            DpSize(380.dp, 64.dp)
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = WidgetDataLoader.loadSnapshot(context, WidgetType.MINI_BAR)
        provideContent {
            @Suppress("UNUSED_VARIABLE")
            val revision = currentState<Preferences>()[WidgetDataLoader.REVISION_KEY]
            MiniClassBarContent(context, snapshot)
        }
    }

    @Composable
    private fun MiniClassBarContent(context: Context, snapshot: WidgetSnapshot) {
        val colors = snapshot.colors
        val size = LocalSize.current
        val isNarrow = size.width < 270.dp
        val nowInstant = Instant.now()
        val nowEpochMs = nowInstant.toEpochMilli()
        val todayBst = AcademicScheduleLogic.todayBst(nowInstant)

        val liveExam = snapshot.examSubjects.firstOrNull {
            ExamExportUtils.resolveSubjectStatus(it, nowInstant) == ExamSubjectStatus.ONGOING
        }

        val statusLabel: String
        val statusBg: Color
        val statusFg: Color
        val primaryText: String
        val secondaryText: String
        val countdownTargetMs: Long?
        val targetRoute: String

        when {
            liveExam != null -> {
                val endInstant = ExamExportUtils.parseBstExamInstant(liveExam.examDate, liveExam.endTime, 13)
                    ?: ExamExportUtils.parseBstExamInstant(liveExam.examDate, liveExam.startTime, 9)
                        ?.plusSeconds((liveExam.durationMinutes.takeIf { it > 0 } ?: 240) * 60L)
                countdownTargetMs = endInstant?.toEpochMilli()
                statusLabel = "EXAM"
                statusBg = colors.brandTeal
                statusFg = Color.White
                primaryText = liveExam.subjectName
                secondaryText = liveExam.roomNo.takeIf { it.isNotBlank() }?.let { "Hall: $it" }
                    ?: countdownTargetMs?.let { AcademicScheduleLogic.formatRemainingLabelBn(it - nowEpochMs) }
                    ?: "চলমান পরীক্ষা"
                targetRoute = DeepLinkContract.ROUTE_EXAM
            }
            snapshot.currentClass != null && !snapshot.todayHolidayStatus.isClosedDay -> {
                val cls = snapshot.currentClass
                countdownTargetMs = AcademicScheduleLogic.classEndEpochMs(cls, todayBst)
                statusLabel = "LIVE"
                statusBg = colors.brandTeal
                statusFg = Color.White
                primaryText = cls.subjectName
                secondaryText = countdownTargetMs?.let {
                    AcademicScheduleLogic.formatRemainingLabelBn((it - nowEpochMs).coerceAtLeast(0L))
                } ?: AcademicScheduleLogic.formatTimeRange(cls.startTime, cls.endTime)
                targetRoute = DeepLinkContract.ROUTE_ROUTINE
            }
            snapshot.nextClass != null && !snapshot.todayHolidayStatus.isClosedDay -> {
                val cls = snapshot.nextClass
                countdownTargetMs = AcademicScheduleLogic.classStartEpochMs(cls, todayBst)
                statusLabel = "NEXT"
                statusBg = colors.brandTealTint
                statusFg = colors.brandTealText
                primaryText = cls.subjectName
                secondaryText = countdownTargetMs?.let {
                    AcademicScheduleLogic.formatStartsInLabelBn((it - nowEpochMs).coerceAtLeast(0L))
                } ?: AcademicScheduleLogic.formatShortTime(cls.startTime)
                targetRoute = DeepLinkContract.ROUTE_ROUTINE
            }
            snapshot.todayHolidayStatus.isClosedDay -> {
                val nextScheduled = AcademicScheduleLogic.findNextScheduledClass(
                    allYearRoutines = snapshot.allYearRoutines,
                    holidays = snapshot.holidays,
                    fromDate = todayBst
                )
                countdownTargetMs = null
                statusLabel = "OFF"
                statusBg = colors.pillBg
                statusFg = colors.textSecondary
                primaryText = snapshot.todayHolidayStatus.homeClosureReason.ifBlank { "আজ ছুটির দিন" }
                secondaryText = nextScheduled?.let { (d, _) ->
                    AcademicScheduleLogic.formatHolidayResumeCountdownBn(todayBst, d)
                } ?: "আজ নিয়মিত ক্লাস নেই"
                targetRoute = DeepLinkContract.ROUTE_ROUTINE
            }
            else -> {
                val nextScheduled = AcademicScheduleLogic.findNextScheduledClass(
                    allYearRoutines = snapshot.allYearRoutines,
                    holidays = snapshot.holidays,
                    fromDate = todayBst.plusDays(1)
                )
                countdownTargetMs = null
                statusLabel = "DONE"
                statusBg = colors.pillBg
                statusFg = colors.textSecondary
                primaryText = "আজকের সব ক্লাস সম্পন্ন"
                secondaryText = nextScheduled?.let { (d, _) ->
                    AcademicScheduleLogic.formatHolidayResumeCountdownBn(todayBst, d)
                } ?: "AHC Physics"
                targetRoute = DeepLinkContract.ROUTE_ROUTINE
            }
        }

        val offlineLabel = if (snapshot.isOffline) {
            AcademicScheduleLogic.formatOfflineStatusBadgeBn(snapshot.syncMetadata.lastSuccessEpochMs)
        } else {
            ""
        }

        Row(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(colors.cp(colors.outerBg))
                .cornerRadius(18.dp)
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .clickable(WidgetDataLoader.openRouteAction(context, targetRoute)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // App logo badge
            Box(
                modifier = GlanceModifier
                    .size(26.dp)
                    .cornerRadius(8.dp)
                    .background(colors.cp(Color(0xFF0A1428)))
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_ahc_logo_square),
                    contentDescription = "AHC Physics",
                    contentScale = ContentScale.Fit,
                    modifier = GlanceModifier.size(20.dp)
                )
            }

            Spacer(modifier = GlanceModifier.width(8.dp))

            WidgetPillBadge(
                text = statusLabel,
                bgColor = statusBg,
                textColor = statusFg,
                fontSp = 8,
                horizontalPadDp = 6,
                verticalPadDp = 2
            )

            Spacer(modifier = GlanceModifier.width(8.dp))

            Column(modifier = GlanceModifier.defaultWeight()) {
                WidgetCustomText(
                    context = context,
                    text = primaryText,
                    fontSp = if (isNarrow) 10.5f else 11.5f,
                    color = colors.textPrimary,
                    bold = true,
                    maxWidthDp = if (isNarrow) 110 else 190,
                    maxLines = 1
                )
                val subLine = if (offlineLabel.isNotEmpty()) {
                    "$secondaryText · $offlineLabel"
                } else {
                    secondaryText
                }
                if (AcademicScheduleLogic.containsBengaliScript(subLine)) {
                    WidgetCustomText(
                        context = context,
                        text = subLine,
                        fontSp = 8f,
                        color = if (snapshot.isOffline) colors.warnBadgeText else colors.textSecondary,
                        bold = false,
                        maxWidthDp = if (isNarrow) 110 else 190,
                        maxLines = 1
                    )
                } else {
                    Text(
                        text = subLine,
                        style = TextStyle(
                            color = colors.cp(colors.textSecondary),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                }
            }

            if (countdownTargetMs != null && countdownTargetMs > nowEpochMs) {
                Spacer(modifier = GlanceModifier.width(6.dp))
                Box(
                    modifier = GlanceModifier
                        .background(colors.cp(colors.brandTealTint))
                        .cornerRadius(8.dp)
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    WidgetCountdownChronometer(
                        context = context,
                        targetEpochMs = countdownTargetMs,
                        format = "%s",
                        textColor = colors.brandTealText,
                        fontSp = 9f
                    )
                }
            }
        }
    }
}

class MiniClassBarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MiniClassBarWidget()
}

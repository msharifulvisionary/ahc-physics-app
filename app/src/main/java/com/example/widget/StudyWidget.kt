package com.example.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.ColorFilter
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
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class StudyWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(160.dp, 110.dp), // 2x2
            DpSize(260.dp, 72.dp),  // 4x1
            DpSize(260.dp, 155.dp), // 4x2
            DpSize(320.dp, 225.dp)  // 4x3
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = WidgetDataLoader.loadSnapshot(context)
        provideContent {
            @Suppress("UNUSED_VARIABLE")
            val revision = currentState<Preferences>()[WidgetDataLoader.REVISION_KEY]
            StudyWidgetContent(context, snapshot)
        }
    }

    @Composable
    private fun StudyWidgetContent(context: Context, snapshot: WidgetSnapshot) {
        val colors = snapshot.colors
        val size = LocalSize.current
        val tier = WidgetSizeTier.resolve(size)
        val yearSessionBadge = "${snapshot.prefs.academicYear.shortLabel} Yr · ${snapshot.prefs.academicSession}"

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(colors.cp(colors.outerBg))
                .cornerRadius(24.dp)
                .padding(14.dp)
                .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_EXAM))
        ) {
            WidgetUnifiedHeader(
                context = context,
                subtitle = "Exam Routine",
                colors = colors,
                isOffline = snapshot.isOffline,
                cacheAgeLabel = snapshot.cacheAgeLabel,
                compact = tier == WidgetSizeTier.COMPACT_4X1 || tier == WidgetSizeTier.COMPACT_2X2,
                onHeaderClick = WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_EXAM)
            ) {
                if (tier != WidgetSizeTier.COMPACT_2X2) {
                    WidgetPillBadge(
                        text = yearSessionBadge,
                        bgColor = colors.pillBg,
                        textColor = colors.textPrimary,
                        fontSp = 9
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            val subject = snapshot.upcomingExamSubject
            val fallbackExam = snapshot.nextExam

            when {
                subject != null && tier == WidgetSizeTier.COMPACT_4X1 -> {
                    CompactExamStrip(context, subject, colors)
                }
                subject != null -> {
                    MainExamSubjectCard(
                        context = context,
                        subject = subject,
                        compact = tier == WidgetSizeTier.COMPACT_2X2,
                        colors = colors
                    )
                    if (tier != WidgetSizeTier.COMPACT_2X2 && !snapshot.prefs.compactWidgetMode) {
                        snapshot.previousExamSubject?.let { prev ->
                            Spacer(modifier = GlanceModifier.height(7.dp))
                            PreviousExamFooterStrip(context, prev, colors)
                        }
                    }
                }
                fallbackExam != null -> {
                    Column(
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .background(colors.cp(colors.cardBg))
                            .cornerRadius(14.dp)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WidgetPillBadge(
                            text = "UPCOMING",
                            bgColor = colors.brandTealTint,
                            textColor = colors.brandTealText,
                            fontSp = 8
                        )
                        Spacer(modifier = GlanceModifier.height(4.dp))
                        WidgetCustomText(
                            context = context,
                            text = fallbackExam.exam.title,
                            fontSp = 12.5f,
                            color = colors.textPrimary,
                            bold = true,
                            maxWidthDp = 230
                        )
                        Spacer(modifier = GlanceModifier.height(3.dp))
                        Text(
                            text = "${fallbackExam.formattedDate} · ${fallbackExam.daysRemaining}d left",
                            style = TextStyle(
                                color = colors.cp(colors.textSecondary),
                                fontSize = 10.sp
                            )
                        )
                    }
                }
                else -> {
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
                                "Sync exam routine to view"
                            } else {
                                "No upcoming exams"
                            },
                            fontSp = 12f,
                            color = colors.textPrimary,
                            bold = true,
                            maxWidthDp = 220
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun MainExamSubjectCard(
        context: Context,
        subject: ExamSubjectItem,
        compact: Boolean,
        colors: ResolvedWidgetColors
    ) {
        val (dayNum, monthStr) = ExamExportUtils.formatDateBox(subject.examDate)
        val weekdayUpper = runCatching {
            LocalDate.parse(subject.examDate.trim().take(10))
                .dayOfWeek
                .name
        }.getOrDefault(subject.examDay.uppercase(Locale.US))
        val status = ExamExportUtils.resolveSubjectStatus(subject)
        val isBengali = AcademicScheduleLogic.containsBengaliScript(subject.subjectName)
        val statusText = when (status) {
            ExamSubjectStatus.ONGOING -> if (isBengali) "চলমান" else "ONGOING"
            ExamSubjectStatus.COMPLETED -> if (isBengali) "সম্পন্ন" else "COMPLETED"
            ExamSubjectStatus.UPCOMING -> if (isBengali) "আসন্ন" else "UPCOMING"
        }

        val timeLine = buildString {
            val range = AcademicScheduleLogic.formatTimeRange(subject.startTime, subject.endTime)
            append(range)
            if (subject.durationMinutes > 0) {
                val hrs = subject.durationMinutes / 60
                val mins = subject.durationMinutes % 60
                if (mins == 0) append(" ($hrs hr)") else append(" (${hrs}h ${mins}m)")
            }
            if (subject.fullMarks.isNotBlank()) {
                append(" · Marks: ${subject.fullMarks}")
            }
        }

        val groupImageOrPage = "https://ahcphysics.pro.bd/exam-routine"

        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(colors.cp(colors.cardBg))
                .cornerRadius(14.dp)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left mint Date Block
            Column(
                modifier = GlanceModifier
                    .width(if (compact) 52.dp else 64.dp)
                    .background(colors.cp(colors.examDateBoxBg))
                    .cornerRadius(12.dp)
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalAlignment = Alignment.CenterVertically
            ) {
                WidgetCustomText(
                    context = context,
                    text = dayNum,
                    fontSp = if (compact) 18f else 22f,
                    color = colors.brandTealText,
                    bold = true,
                    maxWidthDp = 52
                )
                Text(
                    text = monthStr,
                    style = TextStyle(
                        color = colors.cp(colors.brandTealText),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                if (!compact && weekdayUpper.isNotBlank()) {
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

            Spacer(modifier = GlanceModifier.width(10.dp))

            // Right details column
            Column(modifier = GlanceModifier.defaultWeight()) {
                // Badges row: Subject Type + Subject Code + Status
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (subject.subjectType.isNotBlank()) {
                        WidgetPillBadge(
                            text = subject.subjectType,
                            bgColor = colors.warnBadgeBg,
                            textColor = colors.warnBadgeText,
                            fontSp = 8,
                            horizontalPadDp = 6,
                            verticalPadDp = 2
                        )
                        Spacer(modifier = GlanceModifier.width(4.dp))
                    }
                    if (subject.subjectCode.isNotBlank()) {
                        WidgetPillBadge(
                            text = subject.subjectCode,
                            bgColor = colors.infoBadgeBg,
                            textColor = colors.infoBadgeText,
                            fontSp = 8,
                            horizontalPadDp = 6,
                            verticalPadDp = 2
                        )
                        Spacer(modifier = GlanceModifier.width(4.dp))
                    }
                    if (!compact) {
                        WidgetPillBadge(
                            text = statusText,
                            bgColor = colors.brandTealTint,
                            textColor = colors.brandTealText,
                            fontSp = 8,
                            horizontalPadDp = 6,
                            verticalPadDp = 2
                        )
                    }
                }

                Spacer(modifier = GlanceModifier.height(4.dp))

                WidgetCustomText(
                    context = context,
                    text = subject.subjectName,
                    fontSp = if (compact) 11.5f else 12.5f,
                    color = colors.textPrimary,
                    bold = true,
                    maxWidthDp = if (compact) 110 else 185,
                    maxLines = 1
                )

                Spacer(modifier = GlanceModifier.height(4.dp))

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

                if (!compact) {
                    Spacer(modifier = GlanceModifier.height(5.dp))
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (subject.roomNo.isNotBlank()) {
                            Image(
                                provider = ImageProvider(R.drawable.ic_widget_pin),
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
                                maxLines = 1,
                                modifier = GlanceModifier.defaultWeight()
                            )
                        } else {
                            Spacer(modifier = GlanceModifier.defaultWeight())
                        }

                        // 3 quick action icons: Download, Share, Add to Calendar
                        Box(
                            modifier = GlanceModifier
                                .size(22.dp)
                                .cornerRadius(6.dp)
                                .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_EXAM)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                provider = ImageProvider(R.drawable.ic_widget_download),
                                contentDescription = "Open exam export",
                                colorFilter = ColorFilter.tint(colors.cp(colors.textSecondary)),
                                modifier = GlanceModifier.size(13.dp)
                            )
                        }
                        Spacer(modifier = GlanceModifier.width(4.dp))
                        Box(
                            modifier = GlanceModifier
                                .size(22.dp)
                                .cornerRadius(6.dp)
                                .clickable(
                                    WidgetDataLoader.shareAction(
                                        context = context,
                                        title = "${subject.subjectName} (${subject.subjectCode})",
                                        body = "${subject.examDate} · $timeLine\nHall: ${subject.roomNo}",
                                        url = groupImageOrPage
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                provider = ImageProvider(R.drawable.ic_widget_share),
                                contentDescription = "Share exam",
                                colorFilter = ColorFilter.tint(colors.cp(colors.textSecondary)),
                                modifier = GlanceModifier.size(13.dp)
                            )
                        }
                        Spacer(modifier = GlanceModifier.width(4.dp))
                        Box(
                            modifier = GlanceModifier
                                .size(22.dp)
                                .cornerRadius(6.dp)
                                .clickable(WidgetDataLoader.calendarAction(context, subject)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                provider = ImageProvider(R.drawable.ic_widget_calendar_add),
                                contentDescription = "Add to Calendar",
                                colorFilter = ColorFilter.tint(colors.cp(colors.textSecondary)),
                                modifier = GlanceModifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun PreviousExamFooterStrip(
        context: Context,
        prev: ExamSubjectItem,
        colors: ResolvedWidgetColors
    ) {
        val dateText = runCatching {
            LocalDate.parse(prev.examDate.trim().take(10))
                .format(DateTimeFormatter.ofPattern("dd MMM", Locale.US))
        }.getOrDefault(prev.examDate)
        val marksPart = prev.fullMarks.takeIf { it.isNotBlank() }?.let { " (Marks: $it)" }.orEmpty()
        val codePart = prev.subjectCode.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()

        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(colors.cp(colors.subtleSurface))
                .cornerRadius(10.dp)
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                provider = ImageProvider(R.drawable.ic_widget_calendar_add),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.cp(colors.textSecondary)),
                modifier = GlanceModifier.size(11.dp)
            )
            Spacer(modifier = GlanceModifier.width(5.dp))
            Text(
                text = "Prev: $dateText$codePart · ${prev.subjectName}$marksPart",
                style = TextStyle(
                    color = colors.cp(colors.textSecondary),
                    fontSize = 9.sp
                ),
                maxLines = 1
            )
        }
    }

    @Composable
    private fun CompactExamStrip(
        context: Context,
        subject: ExamSubjectItem,
        colors: ResolvedWidgetColors
    ) {
        val (dayNum, monthStr) = ExamExportUtils.formatDateBox(subject.examDate)
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(colors.cp(colors.cardBg))
                .cornerRadius(12.dp)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WidgetPillBadge(
                text = "$dayNum $monthStr",
                bgColor = colors.brandTealTint,
                textColor = colors.brandTealText,
                fontSp = 9
            )
            Spacer(modifier = GlanceModifier.width(8.dp))
            WidgetCustomText(
                context = context,
                text = subject.subjectName,
                fontSp = 11f,
                color = colors.textPrimary,
                bold = true,
                maxWidthDp = 155,
                modifier = GlanceModifier.defaultWeight()
            )
            if (subject.startTime.isNotBlank()) {
                Text(
                    text = AcademicScheduleLogic.formatShortTime(subject.startTime),
                    style = TextStyle(
                        color = colors.cp(colors.textSecondary),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

class StudyWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StudyWidget()
}

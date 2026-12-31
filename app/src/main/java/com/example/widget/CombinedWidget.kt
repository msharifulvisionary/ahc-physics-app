package com.example.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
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
import com.example.domain.model.NoticeCategory
import com.example.util.DeepLinkContract
import com.example.util.ExamExportUtils
import com.example.util.ExternalLinks
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class CombinedWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(160.dp, 110.dp), // 2x2
            DpSize(260.dp, 72.dp),  // 4x1
            DpSize(260.dp, 155.dp), // 4x2
            DpSize(320.dp, 235.dp)  // 4x3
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
        val colors = snapshot.colors
        val size = LocalSize.current
        val tier = WidgetSizeTier.resolve(size)
        val yearSessionBadge = "${snapshot.prefs.academicYear.shortLabel} Yr · ${snapshot.prefs.academicSession}"
        val syncedLabel = if (snapshot.syncMetadata.lastSuccessEpochMs > 0L) {
            val timeStr = Instant.ofEpochMilli(snapshot.syncMetadata.lastSuccessEpochMs)
                .atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("h:mm a", Locale.US))
            "Synced $timeStr"
        } else {
            ""
        }

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(colors.cp(colors.outerBg))
                .cornerRadius(24.dp)
                .padding(14.dp)
        ) {
            WidgetUnifiedHeader(
                context = context,
                subtitle = "Master Hub",
                colors = colors,
                isOffline = snapshot.isOffline,
                cacheAgeLabel = snapshot.cacheAgeLabel,
                compact = tier == WidgetSizeTier.COMPACT_4X1 || tier == WidgetSizeTier.COMPACT_2X2,
                onHeaderClick = WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_DASHBOARD)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WidgetPillBadge(
                        text = yearSessionBadge,
                        bgColor = colors.brandTealTint,
                        textColor = colors.brandTealText,
                        fontSp = 9
                    )
                    if (syncedLabel.isNotEmpty() && !snapshot.isOffline && tier == WidgetSizeTier.EXPANDED_4X3) {
                        Spacer(modifier = GlanceModifier.width(6.dp))
                        Text(
                            text = syncedLabel,
                            style = TextStyle(
                                color = colors.cp(colors.textMuted),
                                fontSize = 9.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            when (tier) {
                WidgetSizeTier.COMPACT_4X1 -> {
                    // Single compact summary strip combining spotlight class/exam + notice
                    CompactBannerHub(context, snapshot)
                }
                WidgetSizeTier.COMPACT_2X2 -> {
                    // Stacked Class/Exam + Latest Notice
                    NoticeStrip(context, snapshot, compact = true)
                    Spacer(modifier = GlanceModifier.height(6.dp))
                    NextClassOrExamModeTile(context, snapshot, modifier = GlanceModifier.fillMaxWidth())
                }
                else -> {
                    // 3-Module Bento Grid: Notice Strip Top + 2 Equal Side-by-Side Subcards Bottom
                    NoticeStrip(context, snapshot, compact = false)
                    Spacer(modifier = GlanceModifier.height(8.dp))
                    Row(
                        modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                        verticalAlignment = Alignment.Top
                    ) {
                        NextClassOrExamModeTile(
                            context = context,
                            snapshot = snapshot,
                            modifier = GlanceModifier.defaultWeight()
                        )
                        Spacer(modifier = GlanceModifier.width(8.dp))
                        ExamRoutineBentoTile(
                            context = context,
                            snapshot = snapshot,
                            modifier = GlanceModifier.defaultWeight()
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun NoticeStrip(context: Context, snapshot: WidgetSnapshot, compact: Boolean) {
        val colors = snapshot.colors
        val latestNotice = snapshot.notices.firstOrNull { it.category == NoticeCategory.IMPORTANT }
            ?: snapshot.notices.firstOrNull()
        val isPdf = latestNotice != null && ExternalLinks.isPdfUrl(latestNotice.attachmentUrl)
        val badgeText = when {
            isPdf -> "PDF"
            latestNotice != null && latestNotice.attachmentUrl.isNotBlank() -> "IMG"
            else -> "NOTICE"
        }
        val noticeRoute = latestNotice?.let { DeepLinkContract.noticeDetailRoute(it.id) }
            ?: DeepLinkContract.ROUTE_NOTICES
        val dateShort = latestNotice?.publishedAt?.let { raw ->
            AcademicScheduleLogic.parseInstant(raw)?.atZone(ZoneId.systemDefault())?.toLocalDate()
                ?.format(DateTimeFormatter.ofPattern("d MMM", Locale.US))
                ?: AcademicScheduleLogic.formatDisplayDate(raw)
        }.orEmpty()

        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(colors.cp(colors.noticeStripBg))
                .cornerRadius(12.dp)
                .padding(horizontal = 10.dp, vertical = if (compact) 6.dp else 8.dp)
                .clickable(WidgetDataLoader.openRouteAction(context, noticeRoute)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WidgetPillBadge(
                text = badgeText,
                bgColor = colors.noticePdfBg,
                textColor = colors.noticePdfText,
                fontSp = 8,
                horizontalPadDp = 6,
                verticalPadDp = 2
            )
            Spacer(modifier = GlanceModifier.width(8.dp))
            WidgetCustomText(
                context = context,
                text = latestNotice?.title ?: "No notices published",
                fontSp = if (compact) 10.5f else 11.5f,
                color = colors.textPrimary,
                bold = true,
                maxWidthDp = if (compact) 140 else 195,
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight()
            )
            if (!compact && dateShort.isNotEmpty()) {
                Spacer(modifier = GlanceModifier.width(6.dp))
                Text(
                    text = dateShort,
                    style = TextStyle(
                        color = colors.cp(colors.textSecondary),
                        fontSize = 9.5.sp
                    ),
                    maxLines = 1
                )
            }
            Spacer(modifier = GlanceModifier.width(4.dp))
            Image(
                provider = ImageProvider(R.drawable.ic_widget_chevron_right),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.cp(colors.textSecondary)),
                modifier = GlanceModifier.size(12.dp)
            )
        }
    }

    @Composable
    private fun NextClassOrExamModeTile(
        context: Context,
        snapshot: WidgetSnapshot,
        modifier: GlanceModifier = GlanceModifier
    ) {
        val colors = snapshot.colors
        val galleryHint = snapshot.examGallery.firstOrNull {
            it.title.contains("seat", ignoreCase = true) ||
                it.title.contains("admit", ignoreCase = true) ||
                it.title.contains("সিট", ignoreCase = true) ||
                it.title.contains("প্রবেশ", ignoreCase = true)
        } ?: snapshot.examGallery.firstOrNull()

        Column(
            modifier = modifier
                .background(colors.cp(colors.liveHighlightBg))
                .cornerRadius(14.dp)
                .padding(10.dp)
                .clickable(
                    WidgetDataLoader.openRouteAction(
                        context,
                        if (snapshot.isExamWeek) DeepLinkContract.ROUTE_EXAM else DeepLinkContract.ROUTE_ROUTINE
                    )
                )
        ) {
            when {
                snapshot.isExamWeek && (galleryHint != null || snapshot.examGroups.isNotEmpty()) -> {
                    val activeGroup = snapshot.examGroups.firstOrNull()
                    Text(
                        text = "EXAM MODE",
                        style = TextStyle(
                            color = colors.cp(colors.brandTealText),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = GlanceModifier.height(3.dp))
                    WidgetCustomText(
                        context = context,
                        text = galleryHint?.title ?: activeGroup?.examName ?: "Exam Week Active",
                        fontSp = 12f,
                        color = colors.textPrimary,
                        bold = true,
                        maxWidthDp = 120,
                        maxLines = 1
                    )
                    Spacer(modifier = GlanceModifier.height(5.dp))
                    val seatOrHall = snapshot.upcomingExamSubject?.roomNo?.takeIf { it.isNotBlank() }
                        ?: "Admit Card · Seat Plan"
                    Box(
                        modifier = GlanceModifier
                            .background(colors.cp(colors.cardBg))
                            .cornerRadius(8.dp)
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = seatOrHall,
                            style = TextStyle(
                                color = colors.cp(colors.brandTealText),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }
                }
                snapshot.todayHolidayStatus.isClosedDay -> {
                    val nextScheduled = AcademicScheduleLogic.findNextScheduledClass(
                        allYearRoutines = snapshot.allYearRoutines,
                        holidays = snapshot.holidays,
                        fromDate = LocalDate.now()
                    )
                    Text(
                        text = "HOLIDAY",
                        style = TextStyle(
                            color = colors.cp(colors.brandTealText),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = GlanceModifier.height(3.dp))
                    WidgetCustomText(
                        context = context,
                        text = snapshot.todayHolidayStatus.homeClosureReason.ifBlank { "Off Day" },
                        fontSp = 11.5f,
                        color = colors.textPrimary,
                        bold = true,
                        maxWidthDp = 120,
                        maxLines = 1
                    )
                    Spacer(modifier = GlanceModifier.height(5.dp))
                    if (nextScheduled != null) {
                        val (d, r) = nextScheduled
                        val pillText = "Next: ${AcademicScheduleLogic.dayShortEn(d.dayOfWeek)} ${AcademicScheduleLogic.formatShortTime(r.startTime)}"
                        WidgetPillBadge(
                            text = pillText,
                            bgColor = colors.cardBg,
                            textColor = colors.brandTealText,
                            fontSp = 8,
                            bold = true
                        )
                    }
                }
                else -> {
                    val spotlight = snapshot.currentClass ?: snapshot.nextClass ?: snapshot.todayRoutines.firstOrNull()
                    val periodNum = spotlight?.let { s ->
                        (snapshot.todayRoutines.indexOfFirst { it.id == s.id }.takeIf { it >= 0 } ?: 0) + 1
                    } ?: 1
                    val eyebrow = when {
                        snapshot.currentClass != null -> "LIVE NOW · P$periodNum"
                        snapshot.nextClass != null -> "NEXT CLASS · P$periodNum"
                        else -> "CLASS · P$periodNum"
                    }
                    Text(
                        text = eyebrow,
                        style = TextStyle(
                            color = colors.cp(colors.brandTealText),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = GlanceModifier.height(3.dp))
                    WidgetCustomText(
                        context = context,
                        text = spotlight?.subjectName ?: "No classes today",
                        fontSp = 12f,
                        color = colors.textPrimary,
                        bold = true,
                        maxWidthDp = 122,
                        maxLines = 1
                    )
                    if (spotlight != null) {
                        Spacer(modifier = GlanceModifier.height(5.dp))
                        WidgetPillBadge(
                            text = AcademicScheduleLogic.formatTimeRange(spotlight.startTime, spotlight.endTime),
                            bgColor = colors.pillBg,
                            textColor = colors.textSecondary,
                            fontSp = 8,
                            bold = true
                        )
                        val cleanTeacher = AcademicScheduleLogic.cleanTeacherDisplayName(spotlight.teacherName)
                        if (cleanTeacher.isNotBlank() && snapshot.prefs.showTeacherAndRoom) {
                            Spacer(modifier = GlanceModifier.height(4.dp))
                            val initials = AcademicScheduleLogic.teacherInitials(spotlight.teacherName)
                            WidgetPillBadge(
                                text = "$initials · $cleanTeacher",
                                bgColor = colors.cardBg,
                                textColor = colors.brandTealText,
                                fontSp = 8,
                                bold = true
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun ExamRoutineBentoTile(
        context: Context,
        snapshot: WidgetSnapshot,
        modifier: GlanceModifier = GlanceModifier
    ) {
        val colors = snapshot.colors
        val subject = snapshot.upcomingExamSubject
        val examCountdown = snapshot.nextExam

        Column(
            modifier = modifier
                .background(colors.cp(colors.examCardBg))
                .cornerRadius(14.dp)
                .padding(10.dp)
                .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_EXAM))
        ) {
            if (subject != null) {
                val (dayStr, monthStr) = ExamExportUtils.formatDateBox(subject.examDate)
                val codeSuffix = subject.subjectCode.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()
                Text(
                    text = "EXAM ROUTINE$codeSuffix",
                    style = TextStyle(
                        color = colors.cp(colors.brandTealText),
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Spacer(modifier = GlanceModifier.height(3.dp))
                WidgetCustomText(
                    context = context,
                    text = subject.subjectName,
                    fontSp = 12f,
                    color = colors.textPrimary,
                    bold = true,
                    maxWidthDp = 122,
                    maxLines = 1
                )
                Spacer(modifier = GlanceModifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WidgetPillBadge(
                        text = "$dayStr $monthStr",
                        bgColor = colors.brandTealTint,
                        textColor = colors.brandTealText,
                        fontSp = 8,
                        horizontalPadDp = 5,
                        verticalPadDp = 2
                    )
                    if (subject.startTime.isNotBlank()) {
                        Spacer(modifier = GlanceModifier.width(4.dp))
                        WidgetPillBadge(
                            text = AcademicScheduleLogic.formatShortTime(subject.startTime),
                            bgColor = colors.cardBg,
                            textColor = colors.textPrimary,
                            fontSp = 8,
                            horizontalPadDp = 5,
                            verticalPadDp = 2
                        )
                    }
                    if (subject.fullMarks.isNotBlank()) {
                        Spacer(modifier = GlanceModifier.width(4.dp))
                        WidgetPillBadge(
                            text = "Marks: ${subject.fullMarks}",
                            bgColor = colors.cardBg,
                            textColor = colors.textPrimary,
                            fontSp = 8,
                            horizontalPadDp = 5,
                            verticalPadDp = 2
                        )
                    }
                }
                if (subject.roomNo.isNotBlank()) {
                    Spacer(modifier = GlanceModifier.height(5.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            provider = ImageProvider(R.drawable.ic_widget_building),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.cp(colors.textSecondary)),
                            modifier = GlanceModifier.size(11.dp)
                        )
                        Spacer(modifier = GlanceModifier.width(4.dp))
                        Text(
                            text = "Hall: ${subject.roomNo}",
                            style = TextStyle(
                                color = colors.cp(colors.textSecondary),
                                fontSize = 8.5.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            } else {
                Text(
                    text = "EXAM ROUTINE",
                    style = TextStyle(
                        color = colors.cp(colors.brandTealText),
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Spacer(modifier = GlanceModifier.height(3.dp))
                WidgetCustomText(
                    context = context,
                    text = examCountdown?.exam?.title ?: "No exam published",
                    fontSp = 11.5f,
                    color = colors.textPrimary,
                    bold = true,
                    maxWidthDp = 122,
                    maxLines = 1
                )
                if (examCountdown != null) {
                    Spacer(modifier = GlanceModifier.height(5.dp))
                    WidgetPillBadge(
                        text = "${examCountdown.daysRemaining}d · ${examCountdown.formattedDate}",
                        bgColor = colors.brandTealTint,
                        textColor = colors.brandTealText,
                        fontSp = 8
                    )
                }
            }
        }
    }

    @Composable
    private fun CompactBannerHub(context: Context, snapshot: WidgetSnapshot) {
        val colors = snapshot.colors
        val spotlight = snapshot.currentClass ?: snapshot.nextClass ?: snapshot.todayRoutines.firstOrNull()
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(colors.cp(colors.liveHighlightBg))
                .cornerRadius(12.dp)
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_DASHBOARD)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WidgetCustomText(
                context = context,
                text = spotlight?.subjectName
                    ?: snapshot.upcomingExamSubject?.subjectName
                    ?: "Open AHC Physics",
                fontSp = 11f,
                color = colors.textPrimary,
                bold = true,
                maxWidthDp = 175,
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight()
            )
            val rightText = spotlight?.let { AcademicScheduleLogic.formatShortTime(it.startTime) }
                ?: snapshot.upcomingExamSubject?.let {
                    val (d, m) = ExamExportUtils.formatDateBox(it.examDate)
                    "$d $m"
                }
                ?: "Hub"
            WidgetPillBadge(
                text = rightText,
                bgColor = colors.brandTeal,
                textColor = Color.White,
                fontSp = 8
            )
        }
    }
}

class CombinedWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CombinedWidget()
}

package com.example.widget

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.SystemClock
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.unit.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.layout.wrapContentSize
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.AHCPhysicsApplication
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.local.toDomain
import com.example.domain.model.AcademicHoliday
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.ClassRoutine
import com.example.domain.model.DayHolidayStatus
import com.example.domain.model.ExamCountdown
import com.example.domain.model.ExamGalleryItem
import com.example.domain.model.ExamGroup
import com.example.domain.model.ExamInfo
import com.example.domain.model.ExamSubjectItem
import com.example.domain.model.GoogleHolidayItem
import com.example.domain.model.HolidayScheduleLogic
import com.example.domain.model.Notice
import com.example.domain.model.SyncMetadata
import com.example.domain.model.SyncStatus
import com.example.domain.model.UserPreferences
import com.example.domain.model.WidgetType
import com.example.util.DeepLinkContract
import com.example.util.ExamExportUtils
import com.example.util.ExamSubjectStatus
import com.example.util.ExternalLinks
import com.example.worker.SyncScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate

enum class WidgetSizeTier {
    COMPACT_4X1,
    COMPACT_2X2,
    MEDIUM_4X2,
    EXPANDED_4X3;

    companion object {
        fun resolve(size: DpSize): WidgetSizeTier = when {
            size.height < 95.dp -> COMPACT_4X1
            size.width < 225.dp -> COMPACT_2X2
            size.height < 195.dp -> MEDIUM_4X2
            else -> EXPANDED_4X3
        }
    }
}

data class WidgetSnapshot(
    val prefs: UserPreferences,
    val colors: ResolvedWidgetColors,
    val allYearRoutines: List<ClassRoutine>,
    val todayRoutines: List<ClassRoutine>,
    val currentClass: ClassRoutine?,
    val nextClass: ClassRoutine?,
    val holidays: List<AcademicHoliday>,
    val googleHolidays: List<GoogleHolidayItem>,
    val todayHolidayStatus: DayHolidayStatus,
    val notices: List<Notice>,
    val totalRecentNoticeCount: Int,
    val nextExam: ExamCountdown?,
    val examGroups: List<ExamGroup>,
    val examSubjects: List<ExamSubjectItem>,
    val examGallery: List<ExamGalleryItem>,
    val upcomingExamSubject: ExamSubjectItem?,
    val previousExamSubject: ExamSubjectItem?,
    val isExamWeek: Boolean,
    val syncMetadata: SyncMetadata,
    val isBackendConfigured: Boolean,
    val isOffline: Boolean,
    val cacheAgeLabel: String
)

object WidgetDataLoader {
    val REVISION_KEY = longPreferencesKey("widget_revision_ms")
    val LAST_RENDERED_DATE_KEY = stringPreferencesKey("widget_last_rendered_bst_date")

    suspend fun loadSnapshot(
        context: Context,
        widgetType: WidgetType? = null
    ): WidgetSnapshot = withContext(Dispatchers.IO) {
        val db = AppDatabase.getInstance(context)
        val dao = db.academicDao()
        val prefsRepo = PreferencesRepository(context)
        val prefs = prefsRepo.getSnapshot()
        val resolvedTheme = if (widgetType != null) prefs.themeFor(widgetType) else prefs.widgetTheme
        val colors = WidgetThemeEngine.resolveColors(
            context = context,
            themeMode = resolvedTheme,
            opacity = prefs.widgetOpacity
        )

        val app = context.applicationContext as? AHCPhysicsApplication
        val isConfigured = app?.container?.academicRepository?.isBackendConfigured ?: false

        val nowInstant = Instant.now()
        val todayDate = AcademicScheduleLogic.todayBst(nowInstant)
        val nowTimeBst = AcademicScheduleLogic.nowTimeBst(nowInstant)
        val holidays = dao.getHolidaysSnapshot().map { it.toDomain() }
        val googleHolidays = dao.getGoogleHolidaysSnapshot().map { it.toDomain() }
        val todayHolidayStatus = HolidayScheduleLogic.resolveDayHolidayStatus(todayDate, holidays)

        val allRoutines = dao.getAllRoutinesSnapshot().map { it.toDomain() }
        val allYearRoutines = allRoutines.filter { item ->
            val yearMatches = item.academicYear.equals(prefs.academicYear.code, ignoreCase = true) ||
                item.academicYear.equals("all", ignoreCase = true)
            val sessionMatches = prefs.academicSession.equals("All", ignoreCase = true) ||
                item.session.isBlank() ||
                item.session.equals(prefs.academicSession, ignoreCase = true)
            yearMatches && sessionMatches
        }
        val todayList = allYearRoutines.filter { it.dayOfWeek == todayDate.dayOfWeek.value }
        val highlight = AcademicScheduleLogic.resolveTodayHighlight(todayList, nowTimeBst)

        val allNotices = dao.getLatestNoticesSnapshot(25).map { it.toDomain() }
        val filteredNotices = if (prefs.importantNoticesOnly) {
            allNotices.filter { it.category.code == "important" }.ifEmpty { allNotices }
        } else {
            allNotices
        }

        val exams = dao.getExamsSnapshot().map { it.toDomain() }.filter { exam ->
            exam.academicYear.equals(prefs.academicYear.code, ignoreCase = true) ||
                exam.academicYear.equals("all", ignoreCase = true) ||
                exam.academicYear.isBlank()
        }
        val nextExam = AcademicScheduleLogic.nextUpcomingExam(exams)

        val examGroups = dao.getExamGroupsSnapshot().map { it.toDomain() }
        val examSubjects = dao.getExamSubjectsSnapshot().map { it.toDomain() }
        val examGallery = dao.getExamGallerySnapshot().map { it.toDomain() }

        val upcomingSubject = examSubjects.firstOrNull {
            ExamExportUtils.resolveSubjectStatus(it, nowInstant) != ExamSubjectStatus.COMPLETED
        } ?: examSubjects.lastOrNull()

        val previousSubject = examSubjects.lastOrNull {
            ExamExportUtils.resolveSubjectStatus(it, nowInstant) == ExamSubjectStatus.COMPLETED
        }?.takeIf { it.id != upcomingSubject?.id }

        val isExamWeek = AcademicScheduleLogic.isExamWeekActive(examSubjects, exams, todayDate)

        val syncMeta = dao.getSyncMetadataSnapshot("global")?.toDomain() ?: SyncMetadata(
            entityKey = "global",
            lastSuccessEpochMs = 0L,
            lastStatus = if (isConfigured) SyncStatus.NEVER else SyncStatus.UNCONFIGURED,
            lastMessage = if (isConfigured) "Not synced yet" else "Setup required"
        )

        val networkConnected = isNetworkConnected(context)
        val isOffline = !networkConnected || syncMeta.lastStatus == SyncStatus.OFFLINE
        val cacheAge = AcademicScheduleLogic.formatCacheAgeLabelBn(syncMeta.lastSuccessEpochMs)

        WidgetSnapshot(
            prefs = prefs,
            colors = colors,
            allYearRoutines = allYearRoutines,
            todayRoutines = highlight.orderedToday,
            currentClass = highlight.currentClass,
            nextClass = highlight.nextClass,
            holidays = holidays,
            googleHolidays = googleHolidays,
            todayHolidayStatus = todayHolidayStatus,
            notices = filteredNotices,
            totalRecentNoticeCount = filteredNotices.size,
            nextExam = nextExam,
            examGroups = examGroups,
            examSubjects = examSubjects,
            examGallery = examGallery,
            upcomingExamSubject = upcomingSubject,
            previousExamSubject = previousSubject,
            isExamWeek = isExamWeek,
            syncMetadata = syncMeta,
            isBackendConfigured = isConfigured,
            isOffline = isOffline,
            cacheAgeLabel = cacheAge
        )
    }

    private fun isNetworkConnected(context: Context): Boolean {
        return runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return true
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }.getOrDefault(true)
    }

    fun openRouteAction(context: Context, route: String): Action {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(DeepLinkContract.EXTRA_ROUTE, route)
        }
        return actionStartActivity(intent)
    }

    fun openNoticeAttachmentAction(context: Context, notice: Notice): Action {
        val resolvedUrl = ExternalLinks.resolveMediaUrl(notice.attachmentUrl)
        val route = when {
            resolvedUrl != null && ExternalLinks.isPdfUrl(notice.attachmentUrl) ->
                DeepLinkContract.pdfViewerRoute(resolvedUrl, notice.title)
            resolvedUrl != null ->
                DeepLinkContract.attachmentViewerRoute(resolvedUrl, notice.title)
            else -> DeepLinkContract.noticeDetailRoute(notice.id)
        }
        return openRouteAction(context, route)
    }

    fun downloadAction(context: Context, url: String, title: String): Action {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(DeepLinkContract.EXTRA_WIDGET_ACTION, DeepLinkContract.WIDGET_ACTION_DOWNLOAD)
            putExtra(DeepLinkContract.EXTRA_ACTION_URL, url)
            putExtra(DeepLinkContract.EXTRA_ACTION_TITLE, title)
        }
        return actionStartActivity(intent)
    }

    fun shareAction(context: Context, title: String, body: String, url: String): Action {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(DeepLinkContract.EXTRA_WIDGET_ACTION, DeepLinkContract.WIDGET_ACTION_SHARE)
            putExtra(DeepLinkContract.EXTRA_ACTION_TITLE, title)
            putExtra(DeepLinkContract.EXTRA_ACTION_BODY, body)
            putExtra(DeepLinkContract.EXTRA_ACTION_URL, url)
        }
        return actionStartActivity(intent)
    }

    fun calendarAction(context: Context, subject: ExamSubjectItem): Action {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(DeepLinkContract.EXTRA_WIDGET_ACTION, DeepLinkContract.WIDGET_ACTION_CALENDAR)
            putExtra(DeepLinkContract.EXTRA_ACTION_TITLE, "${subject.subjectName} (${subject.subjectCode})")
            putExtra(DeepLinkContract.EXTRA_ACTION_DATE, subject.examDate)
            putExtra(DeepLinkContract.EXTRA_ACTION_START_TIME, subject.startTime)
            putExtra(DeepLinkContract.EXTRA_ACTION_END_TIME, subject.endTime)
            putExtra(DeepLinkContract.EXTRA_ACTION_DURATION_MIN, subject.durationMinutes)
            putExtra(DeepLinkContract.EXTRA_ACTION_LOCATION, subject.roomNo.ifBlank { "Dept. of Physics, AHC" })
            putExtra(DeepLinkContract.EXTRA_ACTION_BODY, "${subject.subjectType} • Marks: ${subject.fullMarks}")
        }
        return actionStartActivity(intent)
    }
}

@Composable
fun WidgetCustomText(
    context: Context,
    text: String,
    fontSp: Float,
    color: Color,
    bold: Boolean = false,
    maxWidthDp: Int = 240,
    maxLines: Int = 1,
    modifier: GlanceModifier = GlanceModifier
) {
    val bmp = if (maxLines <= 1) {
        WidgetTextBitmapRenderer.renderSingleLine(context, text, fontSp, color, bold, maxWidthDp)
    } else {
        WidgetTextBitmapRenderer.renderMultiLine(context, text, fontSp, color, bold, maxWidthDp, maxLines)
    }
    Image(
        provider = ImageProvider(bmp),
        contentDescription = text,
        contentScale = ContentScale.Fit,
        modifier = modifier.wrapContentSize()
    )
}

/**
 * Unified Slim Brand Header shared by all 4 AHC Physics home-screen widgets:
 * 28dp rounded-square Teal (#0F766E) atom badge + Fraunces "AHC Physics" + subtitle,
 * right contextual slot, optional offline badge, and 18dp refresh icon.
 */
@Composable
fun WidgetUnifiedHeader(
    context: Context,
    subtitle: String,
    colors: ResolvedWidgetColors,
    isOffline: Boolean,
    cacheAgeLabel: String,
    compact: Boolean = false,
    onHeaderClick: Action,
    rightBadgeContent: @Composable () -> Unit
) {
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .clickable(onHeaderClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Official AHC Physics App Logo Badge
        Box(
            modifier = GlanceModifier
                .size(if (compact) 24.dp else 26.dp)
                .cornerRadius(8.dp)
                .background(colors.cp(Color(0xFF0A1428)))
                .padding(2.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                provider = ImageProvider(R.drawable.ic_ahc_logo_square),
                contentDescription = "AHC Physics",
                contentScale = ContentScale.Fit,
                modifier = GlanceModifier.size(if (compact) 19.dp else 21.dp)
            )
        }

        Spacer(modifier = GlanceModifier.width(9.dp))

        Column(modifier = GlanceModifier.defaultWeight()) {
            WidgetCustomText(
                context = context,
                text = "AHC Physics",
                fontSp = if (compact) 12.5f else 14f,
                color = colors.textPrimary,
                bold = true,
                maxWidthDp = 128,
                maxLines = 1
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (AcademicScheduleLogic.containsBengaliScript(subtitle)) {
                    WidgetCustomText(
                        context = context,
                        text = subtitle,
                        fontSp = if (compact) 9.5f else 10.5f,
                        color = colors.textSecondary,
                        bold = false,
                        maxWidthDp = if (isOffline && !compact) 114 else 132,
                        maxLines = 1
                    )
                } else {
                    Text(
                        text = subtitle,
                        style = TextStyle(
                            color = colors.cp(colors.textSecondary),
                            fontSize = if (compact) 9.5.sp else 10.5.sp
                        ),
                        maxLines = 1
                    )
                }
                if (isOffline && !compact) {
                    Spacer(modifier = GlanceModifier.width(5.dp))
                    Box(
                        modifier = GlanceModifier
                            .background(colors.cp(colors.warnBadgeBg))
                            .cornerRadius(6.dp)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        WidgetCustomText(
                            context = context,
                            text = "অফলাইন · $cacheAgeLabel",
                            fontSp = 7.5f,
                            color = colors.warnBadgeText,
                            bold = true,
                            maxWidthDp = 126,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        rightBadgeContent()

        Spacer(modifier = GlanceModifier.width(6.dp))

        // Minimal Refresh Icon Button
        Box(
            modifier = GlanceModifier
                .size(28.dp)
                .cornerRadius(14.dp)
                .background(colors.cp(colors.pillBg))
                .clickable(actionRunCallback<RefreshWidgetsAction>()),
            contentAlignment = Alignment.Center
        ) {
            Image(
                provider = ImageProvider(R.drawable.ic_widget_refresh_vec),
                contentDescription = "Refresh widget",
                colorFilter = ColorFilter.tint(colors.cp(colors.textSecondary)),
                modifier = GlanceModifier.size(16.dp)
            )
        }
    }
}

@Composable
fun WidgetPillBadge(
    text: String,
    bgColor: Color,
    textColor: Color,
    fontSp: Int = 9,
    horizontalPadDp: Int = 7,
    verticalPadDp: Int = 2,
    bold: Boolean = true,
    onClick: Action? = null
) {
    val mod = GlanceModifier
        .background(ColorProvider(bgColor))
        .cornerRadius(8.dp)
        .padding(horizontal = horizontalPadDp.dp, vertical = verticalPadDp.dp)
        .let { if (onClick != null) it.clickable(onClick) else it }
    Box(
        modifier = mod,
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = TextStyle(
                color = ColorProvider(textColor),
                fontSize = fontSp.sp,
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium
            ),
            maxLines = 1
        )
    }
}

@Composable
fun WidgetThinDivider(color: Color, verticalPadDp: Dp = 6.dp) {
    Spacer(modifier = GlanceModifier.height(verticalPadDp))
    Box(
        modifier = GlanceModifier
            .fillMaxWidth()
            .height(1.dp)
            .background(ColorProvider(color))
    ) {}
    Spacer(modifier = GlanceModifier.height(verticalPadDp))
}

/**
 * Native Android RemoteViews Chronometer countdown embedded inside Glance.
 * Ticks every second on the launcher surface with zero CPU wakeups or battery drain.
 */
@Composable
fun WidgetCountdownChronometer(
    context: Context,
    targetEpochMs: Long,
    format: String,
    textColor: Color,
    fontSp: Float = 9f,
    modifier: GlanceModifier = GlanceModifier
) {
    val remainingMs = (targetEpochMs - System.currentTimeMillis()).coerceAtLeast(0L)
    val baseElapsed = SystemClock.elapsedRealtime() + remainingMs
    val remoteViews = RemoteViews(context.packageName, R.layout.widget_chronometer).apply {
        setChronometer(R.id.widget_chronometer, baseElapsed, format, true)
        setChronometerCountDown(R.id.widget_chronometer, true)
        setTextColor(R.id.widget_chronometer, textColor.toArgb())
        setTextViewTextSize(R.id.widget_chronometer, android.util.TypedValue.COMPLEX_UNIT_SP, fontSp)
    }
    AndroidRemoteViews(remoteViews = remoteViews, modifier = modifier)
}

class RefreshWidgetsAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: androidx.glance.GlanceId,
        parameters: ActionParameters
    ) {
        val appContext = context.applicationContext
        // Always refresh widgets offline first & reschedule boundary alarms immediately,
        // while online data sync runs separately in WorkManager.
        WidgetUpdater.updateAllWidgets(appContext, rescheduleAlarm = true)
        SyncScheduler.enqueueManualSync(appContext)
    }
}

object WidgetUpdater {
    suspend fun updateAllWidgets(
        context: Context,
        resetOffsetsOnNewDay: Boolean = true,
        forceResetOffsets: Boolean = false,
        rescheduleAlarm: Boolean = true
    ) {
        val appContext = context.applicationContext
        val now = System.currentTimeMillis()
        val todayBstIso = AcademicScheduleLogic.todayBst(Instant.ofEpochMilli(now)).toString()
        val manager = GlanceAppWidgetManager(appContext)

        val widgets = listOf(
            RoutineWidget(),
            NoticeWidget(),
            StudyWidget(),
            CombinedWidget(),
            CalendarWidget(),
            MiniClassBarWidget()
        )

        for (widget in widgets) {
            runCatching {
                val ids = manager.getGlanceIds(widget::class.java)
                for (id in ids) {
                    updateAppWidgetState(appContext, id) { prefs ->
                        val lastDate = prefs[WidgetDataLoader.LAST_RENDERED_DATE_KEY]
                        val shouldReset = forceResetOffsets ||
                            (resetOffsetsOnNewDay && !lastDate.isNullOrBlank() && lastDate != todayBstIso)
                        if (shouldReset) {
                            when (widget) {
                                is RoutineWidget -> prefs[RoutineWidget.DAY_OFFSET_KEY] = 0
                                is StudyWidget -> prefs[StudyWidget.EXAM_DAY_OFFSET_KEY] = 0
                                is CalendarWidget -> {
                                    prefs[CalendarWidget.MONTH_OFFSET_KEY] = 0
                                    prefs[CalendarWidget.SELECTED_DATE_ISO_KEY] = todayBstIso
                                }
                            }
                        }
                        prefs[WidgetDataLoader.LAST_RENDERED_DATE_KEY] = todayBstIso
                        prefs[WidgetDataLoader.REVISION_KEY] = now
                    }
                }
                widget.updateAll(appContext)
            }
        }

        // Sync lightweight ongoing live class/exam notification (auto-dismisses when not live)
        runCatching {
            val snapshot = WidgetDataLoader.loadSnapshot(appContext)
            LiveClassNotificationManager.syncNotification(appContext, snapshot)
        }

        if (rescheduleAlarm) {
            runCatching { WidgetRealtimeAlarmScheduler.scheduleNext(appContext) }
        }
    }
}

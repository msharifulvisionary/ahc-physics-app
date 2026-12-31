package com.example.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.AHCPhysicsApplication
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.local.toDomain
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.ClassRoutine
import com.example.domain.model.DayHolidayStatus
import com.example.domain.model.ExamCountdown
import com.example.domain.model.HolidayScheduleLogic
import com.example.domain.model.Notice
import com.example.domain.model.StudyResource
import com.example.domain.model.SyncMetadata
import com.example.domain.model.SyncStatus
import com.example.domain.model.UserPreferences
import com.example.util.DeepLinkContract
import com.example.worker.SyncScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * Rich Cool Slate + Midnight Navy + Oceanic Teal palette for Glance Home Screen widgets.
 */
object WidgetPalette {
    val surfaceBg = ColorProvider(
        day = Color(0xFFE6EEF8),
        night = Color(0xFF091628)
    )
    val headerBg = ColorProvider(
        day = Color(0xFF0B2244),
        night = Color(0xFF07162C)
    )
    val headerActionBg = ColorProvider(
        day = Color(0xFF143666),
        night = Color(0xFF16325C)
    )
    val cardBg = ColorProvider(
        day = Color(0xFFFCFDFE),
        night = Color(0xFF142A4A)
    )
    val highlightCardBg = ColorProvider(
        day = Color(0xFFD1FAF5),
        night = Color(0xFF0D444B)
    )
    val urgentCardBg = ColorProvider(
        day = Color(0xFFFEE2E2),
        night = Color(0xFF450A0A)
    )
    val accentCyan = ColorProvider(
        day = Color(0xFF0F766E),
        night = Color(0xFF38BDF8)
    )
    val navyBadgeBg = ColorProvider(
        day = Color(0xFF0B2244),
        night = Color(0xFF1D4ED8)
    )
    val liveBadgeBg = ColorProvider(
        day = Color(0xFF0D9488),
        night = Color(0xFF0F766E)
    )
    val urgentBadgeBg = ColorProvider(
        day = Color(0xFFDC2626),
        night = Color(0xFF991B1B)
    )
    val urgentText = ColorProvider(
        day = Color(0xFFDC2626),
        night = Color(0xFFFCA5A5)
    )
    val onHeader = ColorProvider(
        day = Color(0xFFFFFFFF),
        night = Color(0xFFF8FAFC)
    )
    val onHeaderMuted = ColorProvider(
        day = Color(0xFF38BDF8),
        night = Color(0xFF7DD3FC)
    )
    val textPrimary = ColorProvider(
        day = Color(0xFF0B172A),
        night = Color(0xFFF1F5F9)
    )
    val textSecondary = ColorProvider(
        day = Color(0xFF3E526D),
        night = Color(0xFF94A3B8)
    )
    val badgePracticalBg = ColorProvider(
        day = Color(0xFFE0E7FF),
        night = Color(0xFF312E81)
    )
    val badgePracticalText = ColorProvider(
        day = Color(0xFF4338CA),
        night = Color(0xFFC7D2FE)
    )
}

@Composable
fun WidgetBrandHeader(
    title: String,
    subtitle: String,
    onHeaderClick: Action
) {
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(WidgetPalette.headerBg)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .clickable(onHeaderClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = GlanceModifier
                .size(28.dp)
                .cornerRadius(8.dp)
                .background(WidgetPalette.headerActionBg),
            contentAlignment = Alignment.Center
        ) {
            Image(
                provider = ImageProvider(R.drawable.img_ahc_logo),
                contentDescription = "AHC Physics",
                contentScale = ContentScale.Crop,
                modifier = GlanceModifier
                    .size(24.dp)
                    .cornerRadius(6.dp)
            )
        }
        Spacer(modifier = GlanceModifier.width(9.dp))
        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = title,
                style = TextStyle(
                    color = WidgetPalette.onHeader,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = TextStyle(
                    color = WidgetPalette.onHeaderMuted,
                    fontSize = 10.sp
                ),
                maxLines = 1
            )
        }
        Box(
            modifier = GlanceModifier
                .size(32.dp)
                .cornerRadius(16.dp)
                .background(WidgetPalette.headerActionBg)
                .clickable(actionRunCallback<RefreshWidgetsAction>()),
            contentAlignment = Alignment.Center
        ) {
            Image(
                provider = ImageProvider(R.drawable.ic_widget_refresh),
                contentDescription = "Refresh widget",
                modifier = GlanceModifier.size(16.dp)
            )
        }
    }
}

data class WidgetSnapshot(
    val prefs: UserPreferences,
    val todayRoutines: List<ClassRoutine>,
    val currentClass: ClassRoutine?,
    val nextClass: ClassRoutine?,
    val todayHolidayStatus: DayHolidayStatus,
    val notices: List<Notice>,
    val nextExam: ExamCountdown?,
    val latestStudyUpdates: List<StudyResource>,
    val syncMetadata: SyncMetadata,
    val isBackendConfigured: Boolean
)

object WidgetDataLoader {
    val REVISION_KEY = longPreferencesKey("widget_revision_ms")

    suspend fun loadSnapshot(context: Context): WidgetSnapshot = withContext(Dispatchers.IO) {
        val db = AppDatabase.getInstance(context)
        val dao = db.academicDao()
        val prefsRepo = PreferencesRepository(context)
        val prefs = prefsRepo.getSnapshot()

        val app = context.applicationContext as? AHCPhysicsApplication
        val isConfigured = app?.container?.academicRepository?.isBackendConfigured ?: false

        val todayDate = LocalDate.now()
        val todayDow = todayDate.dayOfWeek.value
        val holidays = dao.getHolidaysSnapshot().map { it.toDomain() }
        val todayHolidayStatus = HolidayScheduleLogic.resolveDayHolidayStatus(todayDate, holidays)

        val allToday = dao.getRoutinesForDaySnapshot(todayDow).map { it.toDomain() }
        val filteredToday = allToday.filter { item ->
            val yearMatches = item.academicYear.equals(prefs.academicYear.code, ignoreCase = true) ||
                item.academicYear.equals("all", ignoreCase = true)
            val sessionMatches = prefs.academicSession.equals("All", ignoreCase = true) ||
                item.session.isBlank() ||
                item.session.equals(prefs.academicSession, ignoreCase = true)
            yearMatches && sessionMatches
        }
        val highlight = AcademicScheduleLogic.resolveTodayHighlight(filteredToday)

        val allNotices = dao.getLatestNoticesSnapshot(10).map { it.toDomain() }
        val filteredNotices = if (prefs.importantNoticesOnly) {
            allNotices.filter { it.category.code == "important" }.ifEmpty { allNotices }
        } else {
            allNotices
        }.take(3)

        val exams = dao.getExamsSnapshot().map { it.toDomain() }.filter { exam ->
            exam.academicYear.equals(prefs.academicYear.code, ignoreCase = true) ||
                exam.academicYear.equals("all", ignoreCase = true) ||
                exam.academicYear.isBlank()
        }
        val nextExam = AcademicScheduleLogic.nextUpcomingExam(exams)

        val study = dao.getStudyResourcesSnapshot(5).map { it.toDomain() }

        val syncMeta = dao.getSyncMetadataSnapshot("global")?.toDomain() ?: SyncMetadata(
            entityKey = "global",
            lastSuccessEpochMs = 0L,
            lastStatus = if (isConfigured) SyncStatus.NEVER else SyncStatus.UNCONFIGURED,
            lastMessage = if (isConfigured) "Not synced yet" else "Setup required"
        )

        WidgetSnapshot(
            prefs = prefs,
            todayRoutines = highlight.orderedToday,
            currentClass = highlight.currentClass,
            nextClass = highlight.nextClass,
            todayHolidayStatus = todayHolidayStatus,
            notices = filteredNotices,
            nextExam = nextExam,
            latestStudyUpdates = study,
            syncMetadata = syncMeta,
            isBackendConfigured = isConfigured
        )
    }

    fun openRouteAction(context: Context, route: String): Action {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(DeepLinkContract.EXTRA_ROUTE, route)
        }
        return actionStartActivity(intent)
    }
}

/**
 * Zero-argument ActionCallback required by Glance RunCallbackAction.
 * Triggers immediate background refresh and updates all widget states.
 */
class RefreshWidgetsAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: androidx.glance.GlanceId,
        parameters: ActionParameters
    ) {
        SyncScheduler.enqueueManualSync(context.applicationContext)
        WidgetUpdater.updateAllWidgets(context.applicationContext)
    }
}

object WidgetUpdater {
    suspend fun updateAllWidgets(context: Context) {
        val appContext = context.applicationContext
        val now = System.currentTimeMillis()
        val manager = GlanceAppWidgetManager(appContext)

        val widgets = listOf(
            RoutineWidget(),
            NoticeWidget(),
            StudyWidget(),
            CombinedWidget()
        )

        for (widget in widgets) {
            runCatching {
                val ids = manager.getGlanceIds(widget::class.java)
                for (id in ids) {
                    updateAppWidgetState(appContext, id) { prefs ->
                        prefs[WidgetDataLoader.REVISION_KEY] = now
                    }
                }
                widget.updateAll(appContext)
            }
        }
    }
}

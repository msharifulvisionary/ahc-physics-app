package com.example.widget

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.example.MainActivity
import com.example.domain.model.AcademicScheduleLogic
import com.example.util.DeepLinkContract
import com.example.util.ExamExportUtils
import com.example.util.ExamSubjectStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.time.Instant

/**
 * Quick Settings Panel Tile (TileService) giving students one-tap access to their
 * live/next class, active exam, or latest notice directly from the notification shade.
 * Reads strictly from local Room DB (works 100% offline).
 */
class AcademicQuickTileService : TileService() {

    private var serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onStartListening() {
        super.onStartListening()
        refreshTileState()
    }

    override fun onClick() {
        super.onClick()
        serviceScope.launch {
            val targetRoute = runCatching {
                val snapshot = WidgetDataLoader.loadSnapshot(applicationContext)
                resolveTargetRoute(snapshot)
            }.getOrDefault(DeepLinkContract.ROUTE_ROUTINE)

            val launchIntent = Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(DeepLinkContract.EXTRA_ROUTE, targetRoute)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val pendingIntent = PendingIntent.getActivity(
                    applicationContext,
                    7201,
                    launchIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                runCatching { startActivityAndCollapse(pendingIntent) }
            } else {
                launchLegacyActivityAndCollapse(launchIntent)
            }
        }
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    @Suppress("DEPRECATION")
    private fun launchLegacyActivityAndCollapse(intent: Intent) {
        runCatching { startActivityAndCollapse(intent) }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun refreshTileState() {
        serviceScope.launch {
            val tile = qsTile ?: return@launch
            val snapshot = runCatching { WidgetDataLoader.loadSnapshot(applicationContext) }.getOrNull()
            if (snapshot == null) {
                tile.label = "AHC Physics"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = "রুটিন ও নোটিশ"
                }
                tile.state = Tile.STATE_INACTIVE
                tile.updateTile()
                return@launch
            }

            val nowInstant = Instant.now()
            val liveExam = snapshot.examSubjects.firstOrNull {
                ExamExportUtils.resolveSubjectStatus(it, nowInstant) == ExamSubjectStatus.ONGOING
            }
            val todayBst = AcademicScheduleLogic.todayBst(nowInstant)

            when {
                liveExam != null -> {
                    tile.label = liveExam.subjectName.take(24)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        tile.subtitle = "LIVE পরীক্ষা"
                    }
                    tile.state = Tile.STATE_ACTIVE
                }
                snapshot.currentClass != null && !snapshot.todayHolidayStatus.isClosedDay -> {
                    val cls = snapshot.currentClass
                    val endMs = AcademicScheduleLogic.classEndEpochMs(cls, todayBst)
                    val rem = endMs?.let { AcademicScheduleLogic.formatRemainingLabelBn(it - nowInstant.toEpochMilli()) } ?: "চলমান"
                    tile.label = cls.subjectName.take(24)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        tile.subtitle = "LIVE · $rem"
                    }
                    tile.state = Tile.STATE_ACTIVE
                }
                snapshot.nextClass != null && !snapshot.todayHolidayStatus.isClosedDay -> {
                    val cls = snapshot.nextClass
                    val time = AcademicScheduleLogic.formatShortTime(cls.startTime)
                    tile.label = cls.subjectName.take(24)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        tile.subtitle = "পরবর্তী · $time"
                    }
                    tile.state = Tile.STATE_INACTIVE
                }
                snapshot.todayHolidayStatus.isClosedDay -> {
                    val nextScheduled = AcademicScheduleLogic.findNextScheduledClass(
                        allYearRoutines = snapshot.allYearRoutines,
                        holidays = snapshot.holidays,
                        fromDate = todayBst
                    )
                    tile.label = "ছুটির দিন"
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        tile.subtitle = nextScheduled?.let { (d, _) ->
                            AcademicScheduleLogic.formatHolidayResumeCountdownBn(todayBst, d)
                        } ?: "আজ নিয়মিত ক্লাস নেই"
                    }
                    tile.state = Tile.STATE_INACTIVE
                }
                snapshot.notices.isNotEmpty() -> {
                    tile.label = "নোটিশ বোর্ড"
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        tile.subtitle = "${AcademicScheduleLogic.toBengaliDigits(snapshot.notices.size.toString())}টি সাম্প্রতিক নোটিশ"
                    }
                    tile.state = Tile.STATE_INACTIVE
                }
                else -> {
                    tile.label = "AHC Physics"
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        tile.subtitle = "রুটিন ও নোটিশ দেখুন"
                    }
                    tile.state = Tile.STATE_INACTIVE
                }
            }
            tile.updateTile()
        }
    }

    private fun resolveTargetRoute(snapshot: WidgetSnapshot): String {
        val nowInstant = Instant.now()
        val hasLiveExam = snapshot.examSubjects.any {
            ExamExportUtils.resolveSubjectStatus(it, nowInstant) == ExamSubjectStatus.ONGOING
        }
        return when {
            hasLiveExam -> DeepLinkContract.ROUTE_EXAM
            snapshot.currentClass != null || snapshot.nextClass != null -> DeepLinkContract.ROUTE_ROUTINE
            snapshot.notices.isNotEmpty() -> DeepLinkContract.ROUTE_NOTICES
            else -> DeepLinkContract.ROUTE_DASHBOARD
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AddBox
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.launch
import com.example.domain.model.WidgetType
import com.example.ui.components.MiniClassBarWidgetPreview
import com.example.widget.LiveClassNotificationManager
import com.example.widget.MiniClassBarWidgetReceiver
import com.example.widget.WidgetRealtimeAlarmScheduler
import com.example.widget.WidgetUpdater
import com.example.ui.components.AcademicDialogActionRow
import com.example.ui.components.AcademicStyledDialog
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.UrgentCrimsonTint
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.data.remote.AppEndpoints
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.AcademicYear
import com.example.domain.model.UpdateCheckResult
import com.example.domain.model.UserPreferences
import com.example.domain.model.WidgetThemeMode
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import com.example.ui.components.CalendarWidgetPreview
import com.example.ui.components.CombinedWidgetPreview
import com.example.ui.components.MidnightHeaderBanner
import com.example.ui.components.NoticeWidgetPreview
import com.example.ui.components.RoutineWidgetPreview
import com.example.ui.components.StudyWidgetPreview
import com.example.ui.components.SyncStatusChip
import com.example.ui.theme.AcademicCyan
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicNavyTint
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PracticalIndigo
import com.example.ui.theme.SkyHighlight
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCanvas
import com.example.ui.theme.UrgentCrimson
import com.example.ui.theme.bilingualText
import com.example.ui.viewmodel.AppUiState
import com.example.util.ExternalLinks
import com.example.widget.CalendarWidgetReceiver
import com.example.widget.CombinedWidgetReceiver
import com.example.widget.NoticeWidgetReceiver
import com.example.widget.RoutineWidgetReceiver
import com.example.widget.StudyWidgetReceiver
import com.example.widget.WidgetThemeEngine

@Composable
fun SettingsScreen(
    uiState: AppUiState,
    onSelectYear: (AcademicYear) -> Unit,
    onSelectSession: (String) -> Unit,
    onTogglePracticalSeparately: (Boolean) -> Unit,
    onToggleTeacherAndRoom: (Boolean) -> Unit,
    onToggleImportantOnly: (Boolean) -> Unit,
    onToggleAutoSync: (Boolean) -> Unit,
    onSelectSyncInterval: (Int) -> Unit,
    onToggleCompactWidgets: (Boolean) -> Unit,
    onSelectWidgetTheme: (WidgetThemeMode) -> Unit = {},
    onChangeWidgetOpacity: (Float) -> Unit = {},
    onToggleLiveClassNotification: (Boolean) -> Unit = {},
    onToggleAutoExamMode: (Boolean) -> Unit = {},
    onSelectWidgetThemeOverride: (WidgetType, WidgetThemeMode?) -> Unit = { _, _ -> },
    onSyncNow: () -> Unit,
    onPinWidget: (Class<*>, String) -> Unit,
    onCheckUpdates: () -> Unit,
    onToggleAutoUpdateCheck: (Boolean) -> Unit = {},
    onDownloadUpdate: (UpdateCheckResult.UpdateAvailable) -> Unit = {},
    onCancelUpdateDownload: () -> Unit = {},
    onOpenUpdateDownloads: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = uiState.preferences
    val scope = rememberCoroutineScope()
    var selectedOverrideWidget by rememberSaveable { mutableStateOf(WidgetType.ROUTINE) }
    var notifPermissionDeniedHint by rememberSaveable { mutableStateOf(false) }
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            notifPermissionDeniedHint = false
            onToggleLiveClassNotification(true)
        } else {
            notifPermissionDeniedHint = true
            onToggleLiveClassNotification(false)
        }
    }
    var realtimeStatus by remember {
        mutableStateOf(WidgetRealtimeAlarmScheduler.readRealtimeStatus(context))
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        realtimeStatus = WidgetRealtimeAlarmScheduler.readRealtimeStatus(context)
        if (LiveClassNotificationManager.hasNotificationPermission(context)) {
            notifPermissionDeniedHint = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SlateCanvas),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .testTag("settings_lazy_column"),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                MidnightHeaderBanner(
                    titleEn = "Settings",
                    titleBn = "সেটিংস, উইজেট ও আপডেট",
                    trailing = {
                        SyncStatusChip(
                            metadata = uiState.syncMetadata,
                            isSyncing = uiState.isSyncing,
                            onClick = onSyncNow,
                            onDarkBanner = true
                        )
                    },
                    footerContent = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${prefs.academicYear.shortLabel} • ${prefs.academicSession}",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = AnekBanglaFont),
                                color = Color.White
                            )
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SkyHighlight
                            )
                        }
                    }
                )
            }

            // 1. Academic Profile
            item {
                SettingsCard(
                    icon = Icons.Rounded.School,
                    iconTint = AcademicNavy,
                    title = "Academic Profile • শিক্ষাবর্ষ"
                ) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Academic Year",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = FrauncesFont),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AcademicYear.entries.forEach { year ->
                            val selected = prefs.academicYear == year
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectYear(year) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AcademicNavy,
                                    selectedLabelColor = Color.White,
                                    containerColor = CardSurface
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = SlateBorder
                                ),
                                label = {
                                    Text(
                                        text = year.shortLabel,
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = AnekBanglaFont)
                                    )
                                },
                                modifier = Modifier.testTag("settings_year_${year.code}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Session",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = FrauncesFont),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UserPreferences.AVAILABLE_SESSIONS.forEach { session ->
                            val selected = prefs.academicSession == session
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectSession(session) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AcademicTealDeep,
                                    selectedLabelColor = Color.White,
                                    containerColor = CardSurface
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = SlateBorder
                                ),
                                label = { Text(session, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("settings_session_$session")
                            )
                        }
                    }
                }
            }

            // 2. Home Screen Widgets (lazily composed per widget for smooth scrolling)
            item(key = "widgets_header") {
                SettingsCard(
                    icon = Icons.Rounded.Widgets,
                    iconTint = AcademicTealDeep,
                    title = "Home Screen Widgets • হোম স্ক্রিন উইজেট"
                ) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "স্ক্রল করে প্রতিটি উইজেটের প্রিভিউ দেখে হোম স্ক্রিনে পিন করুন।",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item(key = "widget_preview_routine") {
                WidgetPreviewLazyCard {
                    WidgetPinRow(
                        icon = Icons.Rounded.CalendarMonth,
                        iconBg = AcademicNavy,
                        title = "Routine Widget",
                        subtitle = "রুটিন উইজেট · ৫×৩ (ফুল প্রস্থ · অর্ধেক দৈর্ঘ্য)",
                        onPin = { onPinWidget(RoutineWidgetReceiver::class.java, "AHC Class Routine") },
                        testTag = "pin_routine_widget"
                    )
                    RoutineWidgetPreview(uiState = uiState)
                }
            }
            item(key = "widget_preview_notice") {
                WidgetPreviewLazyCard {
                    WidgetPinRow(
                        icon = Icons.Rounded.Campaign,
                        iconBg = AcademicTealDeep,
                        title = "Notice Widget",
                        subtitle = "নোটিশ উইজেট · ৫×৩ (ফুল প্রস্থ · অর্ধেক দৈর্ঘ্য)",
                        onPin = { onPinWidget(NoticeWidgetReceiver::class.java, "AHC Notices") },
                        testTag = "pin_notice_widget"
                    )
                    NoticeWidgetPreview(uiState = uiState)
                }
            }
            item(key = "widget_preview_study") {
                WidgetPreviewLazyCard {
                    WidgetPinRow(
                        icon = Icons.Rounded.School,
                        iconBg = PracticalIndigo,
                        title = "Exam & Study Widget",
                        subtitle = "পরীক্ষা উইজেট · ৫×৩ (ফুল প্রস্থ · অর্ধেক দৈর্ঘ্য)",
                        onPin = { onPinWidget(StudyWidgetReceiver::class.java, "AHC Study & Exams") },
                        testTag = "pin_study_widget"
                    )
                    StudyWidgetPreview(uiState = uiState)
                }
            }
            item(key = "widget_preview_combined") {
                WidgetPreviewLazyCard {
                    WidgetPinRow(
                        icon = Icons.Rounded.Dashboard,
                        iconBg = AcademicCyan,
                        title = "Combined Hub Widget",
                        subtitle = "সমন্বিত উইজেট · ৫×৩ (ফুল প্রস্থ · অর্ধেক দৈর্ঘ্য)",
                        onPin = { onPinWidget(CombinedWidgetReceiver::class.java, "AHC Academic Hub") },
                        testTag = "pin_combined_widget"
                    )
                    CombinedWidgetPreview(uiState = uiState)
                }
            }
            item(key = "widget_preview_calendar") {
                WidgetPreviewLazyCard {
                    WidgetPinRow(
                        icon = Icons.Rounded.CalendarMonth,
                        iconBg = PracticalIndigo,
                        title = "Academic Calendar Widget",
                        subtitle = "একাডেমিক ক্যালেন্ডার · ৫×৪ (ফুল প্রস্থ · অর্ধেক+১)",
                        onPin = { onPinWidget(CalendarWidgetReceiver::class.java, "AHC Academic Calendar") },
                        testTag = "pin_calendar_widget"
                    )
                    CalendarWidgetPreview(uiState = uiState)
                }
            }
            item(key = "widget_preview_mini_bar") {
                WidgetPreviewLazyCard {
                    WidgetPinRow(
                        icon = Icons.Rounded.ViewAgenda,
                        iconBg = AcademicNavy,
                        title = "Mini Live Class Bar",
                        subtitle = "মিনি লাইভ ক্লাস বার · ৪×১ (এক লাইনের কমপ্যাক্ট)",
                        onPin = { onPinWidget(MiniClassBarWidgetReceiver::class.java, "AHC Live Class Bar") },
                        testTag = "pin_mini_bar_widget"
                    )
                    MiniClassBarWidgetPreview(uiState = uiState)
                }
            }

            // 2b. Widget Appearance (Theme & Opacity)
            item {
                SettingsCard(
                    icon = Icons.Rounded.Palette,
                    iconTint = AcademicTealDeep,
                    title = "Widget Appearance • উইজেট থিম"
                ) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Widget Theme",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = FrauncesFont),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WidgetThemeMode.entries.forEach { mode ->
                            val selected = prefs.widgetTheme == mode
                            val swatch = WidgetThemeEngine.swatchColor(mode)
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectWidgetTheme(mode) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AcademicTealDeep,
                                    selectedLabelColor = Color.White,
                                    containerColor = CardSurface
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = SlateBorder
                                ),
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .background(swatch, shape = androidx.compose.foundation.shape.CircleShape)
                                    )
                                },
                                label = {
                                    Text(
                                        text = mode.labelEn,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FrauncesFont)
                                    )
                                },
                                modifier = Modifier.testTag("widget_theme_chip_${mode.code}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Widget Opacity",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = FrauncesFont),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${(prefs.widgetOpacity * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = AcademicTealDeep
                        )
                    }
                    Slider(
                        value = prefs.widgetOpacity,
                        onValueChange = { onChangeWidgetOpacity(it) },
                        valueRange = 0.40f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = AcademicTealDeep,
                            activeTrackColor = AcademicTealDeep,
                            inactiveTrackColor = AcademicTealTint
                        ),
                        modifier = Modifier.testTag("widget_opacity_slider")
                    )
                    HorizontalDivider(color = SlateBorder)
                    SettingsToggleRow(
                        title = "Compact Widget Layout",
                        subtitle = "সংক্ষিপ্ত উইজেট ভিউ",
                        checked = prefs.compactWidgetMode,
                        onCheckedChange = onToggleCompactWidgets,
                        testTag = "toggle_compact_widgets"
                    )
                    HorizontalDivider(color = SlateBorder)
                    SettingsToggleRow(
                        title = "Auto Exam Mode (Master Hub)",
                        subtitle = "পরীক্ষার সপ্তাহে মাস্টার হাবে এক্সাম কাউন্টডাউন সবার উপরে দেখাবে",
                        checked = prefs.autoExamModeEnabled,
                        onCheckedChange = onToggleAutoExamMode,
                        testTag = "toggle_auto_exam_mode"
                    )
                }
            }

            // 2c. Per-Widget Theme Override
            item {
                SettingsCard(
                    icon = Icons.Rounded.Widgets,
                    iconTint = AcademicNavy,
                    title = "Per-Widget Theme • আলাদা উইজেট থিম"
                ) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WidgetType.entries.forEach { wType ->
                            val isSelected = selectedOverrideWidget == wType
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedOverrideWidget = wType },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AcademicNavy,
                                    selectedLabelColor = Color.White,
                                    containerColor = CardSurface
                                ),
                                label = {
                                    val hasOverride = prefs.widgetThemeOverrides.containsKey(wType)
                                    Text(
                                        text = if (hasOverride) "${wType.labelBn} • কাস্টম" else wType.labelBn,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont)
                                    )
                                },
                                modifier = Modifier.testTag("per_widget_select_${wType.key}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    val activeOverride = prefs.widgetThemeOverrides[selectedOverrideWidget]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = activeOverride == null,
                            onClick = { onSelectWidgetThemeOverride(selectedOverrideWidget, null) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AcademicTealDeep,
                                selectedLabelColor = Color.White,
                                containerColor = CardSurface
                            ),
                            label = {
                                Text(
                                    text = "Global ডিফল্ট",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont)
                                )
                            },
                            modifier = Modifier.testTag("per_widget_theme_global")
                        )
                        WidgetThemeMode.entries.forEach { mode ->
                            val isPicked = activeOverride == mode
                            val swatch = WidgetThemeEngine.swatchColor(mode)
                            FilterChip(
                                selected = isPicked,
                                onClick = { onSelectWidgetThemeOverride(selectedOverrideWidget, mode) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AcademicTealDeep,
                                    selectedLabelColor = Color.White,
                                    containerColor = CardSurface
                                ),
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(swatch, shape = androidx.compose.foundation.shape.CircleShape)
                                    )
                                },
                                label = {
                                    Text(
                                        text = mode.labelEn,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FrauncesFont)
                                    )
                                },
                                modifier = Modifier.testTag("per_widget_theme_${mode.code}")
                            )
                        }
                    }
                }
            }

            // 3. Routine & Notice Preferences
            item {
                SettingsCard(
                    icon = Icons.Rounded.Tune,
                    iconTint = PracticalIndigo,
                    title = "Display Preferences • প্রদর্শন"
                ) {
                    Spacer(modifier = Modifier.height(4.dp))
                    SettingsToggleRow(
                        title = "Separate Theory & Practical",
                        subtitle = "তত্ত্বীয় ও ব্যবহারিক আলাদা দেখান",
                        checked = prefs.showPracticalSeparately,
                        onCheckedChange = onTogglePracticalSeparately,
                        testTag = "toggle_practical_separate"
                    )
                    HorizontalDivider(color = SlateBorder)
                    SettingsToggleRow(
                        title = "Show Teacher Name",
                        subtitle = "শিক্ষকের নাম দেখান",
                        checked = prefs.showTeacherAndRoom,
                        onCheckedChange = onToggleTeacherAndRoom,
                        testTag = "toggle_teacher_room"
                    )
                    HorizontalDivider(color = SlateBorder)
                    SettingsToggleRow(
                        title = "Important Notices First in Widget",
                        subtitle = "উইজেটে জরুরি নোটিশ আগে",
                        checked = prefs.importantNoticesOnly,
                        onCheckedChange = onToggleImportantOnly,
                        testTag = "toggle_important_notices"
                    )
                }
            }

            // 4. Synchronization
            item {
                SettingsCard(
                    icon = Icons.Rounded.Sync,
                    iconTint = AcademicCyan,
                    title = "Background Sync • সিঙ্ক"
                ) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Last sync: ${AcademicScheduleLogic.formatSyncTimestamp(uiState.syncMetadata.lastSuccessEpochMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AcademicTealDeep
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    SettingsToggleRow(
                        title = "Automatic Sync",
                        subtitle = "স্বয়ংক্রিয় ব্যাকগ্রাউন্ড সিঙ্ক",
                        checked = prefs.autoSyncEnabled,
                        onCheckedChange = onToggleAutoSync,
                        testTag = "toggle_auto_sync"
                    )
                    if (prefs.autoSyncEnabled) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Interval:",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            UserPreferences.SYNC_INTERVAL_OPTIONS.forEach { hrs ->
                                val selected = prefs.syncIntervalHours == hrs
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectSyncInterval(hrs) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AcademicNavy,
                                        selectedLabelColor = Color.White,
                                        containerColor = CardSurface
                                    ),
                                    label = { Text("${hrs}h") },
                                    modifier = Modifier.testTag("sync_interval_${hrs}h")
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onSyncNow,
                        enabled = !uiState.isSyncing,
                        colors = ButtonDefaults.buttonColors(containerColor = AcademicNavy),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_sync_now_button")
                    ) {
                        if (uiState.isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(bilingualText("Sync Now • এখনই সিঙ্ক"))
                    }
                }
            }

            // 4b. Realtime Offline Widget & Battery Optimization Guide
            item {
                SettingsCard(
                    icon = Icons.Rounded.Schedule,
                    iconTint = AcademicTealDeep,
                    title = "Realtime Widget • রিয়েলটাইম ও ব্যাটারি"
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "ইন্টারনেট না থাকলেও ক্লাস ও পরীক্ষার শুরু, শেষ এবং রাত ১২:০১-এ (BST) উইজেট নিজে থেকেই আপডেট হবে।",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Next Scheduled Alarm Chip
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AcademicTealTint,
                        border = BorderStroke(0.8.dp, AcademicTeal.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("realtime_next_alarm_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = AcademicTealDeep,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "পরবর্তী অটো আপডেট: ${realtimeStatus.nextTriggerLabelBn}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = AcademicNavy
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = SlateBorder)
                    Spacer(modifier = Modifier.height(4.dp))

                    // Live Class Ongoing Notification Toggle (auto-dismisses when class ends)
                    SettingsToggleRow(
                        title = "Live Class Notification",
                        subtitle = "ক্লাস/পরীক্ষা চলাকালীন লকস্ক্রিন ও নোটিফিকেশন বারে বাকি সময় দেখাবে, শেষ হলে অটো চলে যাবে",
                        checked = prefs.liveClassNotificationEnabled,
                        onCheckedChange = { wantEnabled ->
                            if (wantEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !LiveClassNotificationManager.hasNotificationPermission(context)
                            ) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                notifPermissionDeniedHint = false
                                onToggleLiveClassNotification(wantEnabled)
                            }
                        },
                        testTag = "toggle_live_class_notification"
                    )
                    if (notifPermissionDeniedHint) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = UrgentCrimson,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "লাইভ নোটিফিকেশনের জন্য Notification পারমিশন অনুমতি দিন।",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont),
                                color = UrgentCrimson
                            )
                        }
                    }

                    HorizontalDivider(color = SlateBorder)
                    Spacer(modifier = Modifier.height(8.dp))

                    // Status 1: Battery Optimization
                    RealtimeStatusRow(
                        icon = if (realtimeStatus.isIgnoringBatteryOptimizations) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.BatteryChargingFull
                        },
                        iconTint = if (realtimeStatus.isIgnoringBatteryOptimizations) AcademicTealDeep else UrgentCrimson,
                        title = "Battery Optimization",
                        subtitle = if (realtimeStatus.isIgnoringBatteryOptimizations) {
                            "অনিয়ন্ত্রিত (Unrestricted) — ব্যাকগ্রাউন্ডে নিরাপদ"
                        } else {
                            "সীমাবদ্ধ (Optimized) — উইজেট থেমে যেতে পারে"
                        },
                        isPositive = realtimeStatus.isIgnoringBatteryOptimizations,
                        testTag = "realtime_battery_status_row"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Status 2: Exact Alarm Permission (Android 12+)
                    RealtimeStatusRow(
                        icon = if (realtimeStatus.canScheduleExactAlarms) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.Schedule
                        },
                        iconTint = if (realtimeStatus.canScheduleExactAlarms) AcademicTealDeep else PracticalIndigo,
                        title = "Exact Class Alarm",
                        subtitle = if (realtimeStatus.canScheduleExactAlarms) {
                            "সক্রিয় — ঠিক সময়মতো NEXT থেকে LIVE হবে"
                        } else {
                            "উইন্ডো মোড (সেফ ফলব্যাক) — প্রায় ১ মিনিট ব্যবধান"
                        },
                        isPositive = realtimeStatus.canScheduleExactAlarms,
                        testTag = "realtime_exact_alarm_status_row"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Primary one-tap button to allow unrestricted background execution
                    Button(
                        onClick = { WidgetRealtimeAlarmScheduler.openBatteryOptimizationSettings(context) },
                        colors = ButtonDefaults.buttonColors(containerColor = AcademicTealDeep),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("realtime_allow_battery_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BatteryChargingFull,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "উইজেট রিয়েলটাইম রাখতে এলাউ করুন",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = AnekBanglaFont)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!realtimeStatus.canScheduleExactAlarms) {
                            OutlinedButton(
                                onClick = { WidgetRealtimeAlarmScheduler.openExactAlarmSettings(context) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("realtime_exact_alarm_button")
                            ) {
                                Text(
                                    text = "Exact Alarm",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = FrauncesFont)
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    WidgetUpdater.updateAllWidgets(
                                        context = context,
                                        resetOffsetsOnNewDay = true,
                                        forceResetOffsets = false,
                                        rescheduleAlarm = true
                                    )
                                    realtimeStatus = WidgetRealtimeAlarmScheduler.readRealtimeStatus(context)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("realtime_reschedule_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "অ্যালার্ম রিসেট",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = AnekBanglaFont)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Subtle OEM note for Xiaomi, Realme, OPPO, Vivo, Samsung
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(0.8.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Xiaomi/Redmi, Realme, OPPO, Vivo বা Samsung ফোনে Settings → Apps → AHC Physics → Battery থেকে \"Unrestricted\" এবং প্রয়োজনে \"Autostart\" চালু রাখুন।",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                lineHeight = androidx.compose.ui.unit.TextUnit(18f, androidx.compose.ui.unit.TextUnitType.Sp)
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            // 5. App Info, Updates & Website
            item {
                SettingsCard(
                    icon = Icons.Rounded.SystemUpdate,
                    iconTint = AcademicNavy,
                    title = "App & Updates • আপডেট"
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    com.example.ui.components.AppUpdateCardContent(
                        updateCheckResult = uiState.updateCheckResult,
                        autoUpdateCheckEnabled = uiState.autoUpdateCheckEnabled,
                        lastUpdateCheckEpochMs = uiState.lastUpdateCheckEpochMs,
                        downloadState = uiState.updateDownloadState,
                        onToggleAutoUpdateCheck = onToggleAutoUpdateCheck,
                        onCheckUpdates = onCheckUpdates,
                        onDownloadUpdate = onDownloadUpdate,
                        onCancelDownload = onCancelUpdateDownload,
                        onOpenDownloadsFolder = onOpenUpdateDownloads
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun WidgetPreviewLazyCard(
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            content()
        }
    }
}

@Composable
private fun SettingsCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AcademicNavyTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Spacer(modifier = Modifier.width(9.dp))
                Text(
                    text = bilingualText(title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = AcademicNavy
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontFamily = FrauncesFont),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun WidgetPinRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String,
    onPin: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = FrauncesFont),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        FilledTonalButton(
            onClick = onPin,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = AcademicTealTint,
                contentColor = AcademicTealDeep
            ),
            modifier = Modifier.testTag(testTag)
        ) {
            Icon(
                imageVector = Icons.Rounded.AddBox,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Add")
        }
    }
}

@Composable
private fun RealtimeStatusRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    isPositive: Boolean,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = FrauncesFont,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                color = if (isPositive) AcademicTealDeep else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

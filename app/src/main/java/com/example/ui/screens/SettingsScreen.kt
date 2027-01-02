package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddBox
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.Widgets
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.BuildConfig
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.AcademicYear
import com.example.domain.model.UpdateCheckResult
import com.example.domain.model.UserPreferences
import com.example.domain.model.WidgetThemeMode
import com.example.domain.model.WidgetType
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Storage
import com.example.ui.components.AppIconPickerContent
import com.example.ui.components.AppUpdateCardContent
import com.example.ui.components.CalendarWidgetPreview
import com.example.ui.components.CombinedWidgetPreview
import com.example.ui.components.MidnightHeaderBanner
import com.example.ui.components.MiniClassBarWidgetPreview
import com.example.ui.components.NoticeWidgetPreview
import com.example.ui.components.NotificationFiltersCardContent
import com.example.ui.components.RemindersAndDndCardContent
import com.example.ui.components.RoutineWidgetPreview
import com.example.ui.components.SettingsBackupCardContent
import com.example.ui.components.StorageAndCacheCardContent
import com.example.ui.components.StudyWidgetPreview
import com.example.ui.components.SyncStatusChip
import com.example.util.OfflineDownloadRepository
import com.example.ui.theme.AcademicCyan
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicNavyTint
import com.example.ui.theme.AcademicTeal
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
import com.example.util.AppIconStyle
import com.example.widget.CalendarWidgetReceiver
import com.example.widget.CombinedWidgetReceiver
import com.example.widget.LiveClassNotificationManager
import com.example.widget.MiniClassBarWidgetReceiver
import com.example.widget.NoticeWidgetReceiver
import com.example.widget.RoutineWidgetReceiver
import com.example.widget.StudyWidgetReceiver
import com.example.widget.WidgetRealtimeAlarmScheduler
import com.example.widget.WidgetThemeEngine
import com.example.widget.WidgetUpdater
import kotlinx.coroutines.launch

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
    onSelectAppIcon: (AppIconStyle) -> Unit = {},
    onToggleNotifyUrgent: (Boolean) -> Unit = {},
    onToggleNotifyGeneral: (Boolean) -> Unit = {},
    onToggleNotifyExam: (Boolean) -> Unit = {},
    onToggleNotifyBlood: (Boolean) -> Unit = {},
    onSelectClassReminderMinutes: (Int) -> Unit = {},
    onToggleExamReminder3h: (Boolean) -> Unit = {},
    onToggleExamReminder1d: (Boolean) -> Unit = {},
    onToggleAutoDnd: (Boolean) -> Unit = {},
    onSelectAutoDndMode: (String) -> Unit = {},
    onClearAppCache: () -> Unit = {},
    onOpenOfflineDownloads: () -> Unit = {},
    onExportBackup: (android.net.Uri) -> Unit = {},
    onImportBackup: (android.net.Uri) -> Unit = {},
    onSyncNow: () -> Unit,
    onPinWidget: (Class<*>, String) -> Unit,
    onCheckUpdates: () -> Unit,
    onToggleAutoUpdateCheck: (Boolean) -> Unit = {},
    onDownloadUpdate: (UpdateCheckResult.UpdateAvailable) -> Unit = {},
    onCancelUpdateDownload: () -> Unit = {},
    onOpenUpdateDownloads: () -> Unit = {},
    onDismissJustUpdated: () -> Unit = {},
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

    val activeAppIcon = remember(prefs.appIconStyleCode) {
        AppIconStyle.fromCode(prefs.appIconStyleCode)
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
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            item(key = "settings_header") {
                MidnightHeaderBanner(
                    titleEn = "Settings",
                    titleBn = "সেটিংস ও উইজেট",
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
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 11.5.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                color = SkyHighlight
                            )
                        }
                    }
                )
            }

            // 1. Academic Profile
            item(key = "settings_profile") {
                SettingsCard(
                    icon = Icons.Rounded.School,
                    iconTint = AcademicNavy,
                    title = "Academic Profile • শিক্ষাবর্ষ"
                ) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Academic Year",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FrauncesFont,
                            fontSize = 10.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontSize = 11.sp
                                        )
                                    )
                                },
                                modifier = Modifier.testTag("settings_year_${year.code}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Session",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FrauncesFont,
                            fontSize = 10.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                label = {
                                    Text(
                                        text = session,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp)
                                    )
                                },
                                modifier = Modifier.testTag("settings_session_$session")
                            )
                        }
                    }
                }
            }

            // 2. App Icon Switcher
            item(key = "settings_app_icon") {
                SettingsCard(
                    icon = Icons.Rounded.Apps,
                    iconTint = AcademicTealDeep,
                    title = "App Icon • অ্যাপ আইকন"
                ) {
                    AppIconPickerContent(
                        activeStyle = activeAppIcon,
                        onApplyIcon = onSelectAppIcon
                    )
                }
            }

            // 3. Home Screen Widgets Section Header
            item(key = "widgets_header") {
                SettingsSectionHeader(
                    icon = Icons.Rounded.Widgets,
                    iconTint = AcademicTealDeep,
                    title = "Home Screen Widgets • হোম স্ক্রিন উইজেট"
                )
            }

            item(key = "widget_preview_routine") {
                WidgetPreviewLazyCard(
                    icon = Icons.Rounded.CalendarMonth,
                    iconBg = AcademicNavy,
                    title = "Routine Widget",
                    subtitleBn = "রুটিন উইজেট",
                    sizeBadge = "৫×৩",
                    onPin = { onPinWidget(RoutineWidgetReceiver::class.java, "AHC Class Routine") },
                    pinTestTag = "pin_routine_widget",
                    previewMinWidth = 340.dp,
                    previewMaxHeight = 360.dp
                ) {
                    RoutineWidgetPreview(uiState = uiState)
                }
            }

            item(key = "widget_preview_notice") {
                WidgetPreviewLazyCard(
                    icon = Icons.Rounded.Campaign,
                    iconBg = AcademicTealDeep,
                    title = "Notice Widget",
                    subtitleBn = "নোটিশ উইজেট",
                    sizeBadge = "৫×৩",
                    onPin = { onPinWidget(NoticeWidgetReceiver::class.java, "AHC Notices") },
                    pinTestTag = "pin_notice_widget",
                    previewMinWidth = 340.dp,
                    previewMaxHeight = 360.dp
                ) {
                    NoticeWidgetPreview(uiState = uiState)
                }
            }

            item(key = "widget_preview_study") {
                WidgetPreviewLazyCard(
                    icon = Icons.Rounded.School,
                    iconBg = PracticalIndigo,
                    title = "Exam & Study Widget",
                    subtitleBn = "পরীক্ষা উইজেট",
                    sizeBadge = "৫×৩",
                    onPin = { onPinWidget(StudyWidgetReceiver::class.java, "AHC Study & Exams") },
                    pinTestTag = "pin_study_widget",
                    previewMinWidth = 340.dp,
                    previewMaxHeight = 380.dp
                ) {
                    StudyWidgetPreview(uiState = uiState)
                }
            }

            item(key = "widget_preview_combined") {
                WidgetPreviewLazyCard(
                    icon = Icons.Rounded.Dashboard,
                    iconBg = AcademicCyan,
                    title = "Combined Hub Widget",
                    subtitleBn = "মাস্টার হাব উইজেট",
                    sizeBadge = "৫×৩",
                    onPin = { onPinWidget(CombinedWidgetReceiver::class.java, "AHC Academic Hub") },
                    pinTestTag = "pin_combined_widget",
                    previewMinWidth = 340.dp,
                    previewMaxHeight = 400.dp
                ) {
                    CombinedWidgetPreview(uiState = uiState)
                }
            }

            item(key = "widget_preview_calendar") {
                WidgetPreviewLazyCard(
                    icon = Icons.Rounded.CalendarMonth,
                    iconBg = PracticalIndigo,
                    title = "Academic Calendar Widget",
                    subtitleBn = "একাডেমিক ক্যালেন্ডার",
                    sizeBadge = "৫×৪",
                    onPin = { onPinWidget(CalendarWidgetReceiver::class.java, "AHC Academic Calendar") },
                    pinTestTag = "pin_calendar_widget",
                    previewMinWidth = 344.dp,
                    previewMaxHeight = 440.dp
                ) {
                    CalendarWidgetPreview(uiState = uiState)
                }
            }

            item(key = "widget_preview_mini_bar") {
                WidgetPreviewLazyCard(
                    icon = Icons.Rounded.ViewAgenda,
                    iconBg = AcademicNavy,
                    title = "Mini Live Class Bar",
                    subtitleBn = "মিনি লাইভ ক্লাস বার",
                    sizeBadge = "৪×১",
                    onPin = { onPinWidget(MiniClassBarWidgetReceiver::class.java, "AHC Live Class Bar") },
                    pinTestTag = "pin_mini_bar_widget",
                    previewMinWidth = 320.dp,
                    previewMaxHeight = 110.dp
                ) {
                    MiniClassBarWidgetPreview(uiState = uiState)
                }
            }

            // 4. Widget Appearance
            item(key = "settings_widget_appearance") {
                SettingsCard(
                    icon = Icons.Rounded.Palette,
                    iconTint = AcademicTealDeep,
                    title = "Widget Appearance • উইজেট থিম"
                ) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Global Theme",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FrauncesFont,
                            fontSize = 10.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                            .size(10.dp)
                                            .background(swatch, shape = CircleShape)
                                    )
                                },
                                label = {
                                    Text(
                                        text = mode.labelEn,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = FrauncesFont,
                                            fontSize = 10.5.sp
                                        )
                                    )
                                },
                                modifier = Modifier.testTag("widget_theme_chip_${mode.code}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Opacity",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FrauncesFont,
                                fontSize = 10.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${(prefs.widgetOpacity * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            ),
                            color = AcademicTealDeep
                        )
                    }
                    Slider(
                        value = prefs.widgetOpacity,
                        onValueChange = onChangeWidgetOpacity,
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
                        title = "Compact Layout",
                        subtitle = "সংক্ষিপ্ত উইজেট ভিউ",
                        checked = prefs.compactWidgetMode,
                        onCheckedChange = onToggleCompactWidgets,
                        testTag = "toggle_compact_widgets"
                    )
                    HorizontalDivider(color = SlateBorder)
                    SettingsToggleRow(
                        title = "Auto Exam Mode",
                        subtitle = "পরীক্ষার সপ্তাহে মাস্টার হাবে এক্সাম কাউন্টডাউন",
                        checked = prefs.autoExamModeEnabled,
                        onCheckedChange = onToggleAutoExamMode,
                        testTag = "toggle_auto_exam_mode"
                    )
                }
            }

            // 5. Per-Widget Theme Override
            item(key = "settings_per_widget_theme") {
                SettingsCard(
                    icon = Icons.Rounded.Widgets,
                    iconTint = AcademicNavy,
                    title = "Per-Widget Theme • আলাদা থিম"
                ) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        WidgetType.entries.forEach { wType ->
                            val isSelected = selectedOverrideWidget == wType
                            val hasOverride = prefs.widgetThemeOverrides.containsKey(wType)
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedOverrideWidget = wType },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AcademicNavy,
                                    selectedLabelColor = Color.White,
                                    containerColor = CardSurface
                                ),
                                label = {
                                    Text(
                                        text = if (hasOverride) "${wType.labelBn} • কাস্টম" else wType.labelBn,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontSize = 10.5.sp
                                        )
                                    )
                                },
                                modifier = Modifier.testTag("per_widget_select_${wType.key}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    val activeOverride = prefs.widgetThemeOverrides[selectedOverrideWidget]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                    text = "ডিফল্ট",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontSize = 10.5.sp
                                    )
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
                                            .size(9.dp)
                                            .background(swatch, shape = CircleShape)
                                    )
                                },
                                label = {
                                    Text(
                                        text = mode.labelEn,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = FrauncesFont,
                                            fontSize = 10.5.sp
                                        )
                                    )
                                },
                                modifier = Modifier.testTag("per_widget_theme_${mode.code}")
                            )
                        }
                    }
                }
            }

            // 6. Display Preferences
            item(key = "settings_display") {
                SettingsCard(
                    icon = Icons.Rounded.Tune,
                    iconTint = PracticalIndigo,
                    title = "Display • প্রদর্শন"
                ) {
                    Spacer(modifier = Modifier.height(2.dp))
                    SettingsToggleRow(
                        title = "Separate Theory & Practical",
                        subtitle = "তত্ত্বীয় ও ব্যবহারিক আলাদা",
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
                        title = "Important Notices First",
                        subtitle = "উইজেটে জরুরি নোটিশ আগে",
                        checked = prefs.importantNoticesOnly,
                        onCheckedChange = onToggleImportantOnly,
                        testTag = "toggle_important_notices"
                    )
                }
            }

            // 7. Background Sync
            item(key = "settings_sync") {
                SettingsCard(
                    icon = Icons.Rounded.Sync,
                    iconTint = AcademicCyan,
                    title = "Background Sync • সিঙ্ক"
                ) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Last sync: ${AcademicScheduleLogic.formatSyncTimestamp(uiState.syncMetadata.lastSuccessEpochMs)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = AcademicTealDeep
                    )
                    Spacer(modifier = Modifier.height(2.dp))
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
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Interval:",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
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
                                    label = {
                                        Text(
                                            text = "${hrs}h",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp)
                                        )
                                    },
                                    modifier = Modifier.testTag("sync_interval_${hrs}h")
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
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
                                modifier = Modifier.size(15.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = bilingualText("Sync Now • এখনই সিঙ্ক"),
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp)
                        )
                    }
                }
            }

            // 8. Realtime & Battery
            item(key = "settings_realtime") {
                SettingsCard(
                    icon = Icons.Rounded.Schedule,
                    iconTint = AcademicTealDeep,
                    title = "Realtime & Battery • রিয়েলটাইম"
                ) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AcademicTealTint,
                        border = BorderStroke(0.8.dp, AcademicTeal.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("realtime_next_alarm_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = AcademicTealDeep,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "পরবর্তী আপডেট: ${realtimeStatus.nextTriggerLabelBn}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = AcademicNavy
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    SettingsToggleRow(
                        title = "Live Class Notification",
                        subtitle = "চলমান ক্লাসের বাকি সময় নোটিফিকেশনে দেখাবে",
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
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = UrgentCrimson,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Notification পারমিশন অনুমতি দিন।",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 10.5.sp
                                ),
                                color = UrgentCrimson
                            )
                        }
                    }

                    HorizontalDivider(color = SlateBorder)
                    Spacer(modifier = Modifier.height(7.dp))

                    RealtimeStatusRow(
                        icon = if (realtimeStatus.isIgnoringBatteryOptimizations) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.BatteryChargingFull
                        },
                        iconTint = if (realtimeStatus.isIgnoringBatteryOptimizations) AcademicTealDeep else UrgentCrimson,
                        title = "Battery",
                        subtitle = if (realtimeStatus.isIgnoringBatteryOptimizations) {
                            "Unrestricted • নিরাপদ"
                        } else {
                            "Optimized • সীমাবদ্ধ"
                        },
                        isPositive = realtimeStatus.isIgnoringBatteryOptimizations,
                        testTag = "realtime_battery_status_row"
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    RealtimeStatusRow(
                        icon = if (realtimeStatus.canScheduleExactAlarms) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.Schedule
                        },
                        iconTint = if (realtimeStatus.canScheduleExactAlarms) AcademicTealDeep else PracticalIndigo,
                        title = "Exact Alarm",
                        subtitle = if (realtimeStatus.canScheduleExactAlarms) {
                            "সক্রিয়"
                        } else {
                            "উইন্ডো মোড (ফলব্যাক)"
                        },
                        isPositive = realtimeStatus.canScheduleExactAlarms,
                        testTag = "realtime_exact_alarm_status_row"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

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
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "রিয়েলটাইম রাখতে এলাউ করুন",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 11.5.sp
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "App Info -> Battery usage -> Allow background usage / Unrestricted চালু করুন।",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 10.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("realtime_battery_guide_hint")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = FrauncesFont,
                                        fontSize = 11.sp
                                    )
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
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "অ্যালার্ম রিসেট",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }
            }

            // 8b. Notifications Filter
            item(key = "settings_notification_filters") {
                SettingsCard(
                    icon = Icons.Rounded.Notifications,
                    iconTint = AcademicTealDeep,
                    title = "Notifications • নোটিফিকেশন ফিল্টার"
                ) {
                    NotificationFiltersCardContent(
                        prefs = prefs,
                        onToggleUrgentNotices = onToggleNotifyUrgent,
                        onToggleGeneralNotices = onToggleNotifyGeneral,
                        onToggleExamUpdates = onToggleNotifyExam,
                        onToggleBloodRequests = onToggleNotifyBlood
                    )
                }
            }

            // 8c. Class & Exam Reminders + Auto Silent/Vibrate (DND)
            item(key = "settings_reminders_dnd") {
                SettingsCard(
                    icon = Icons.Rounded.NotificationsActive,
                    iconTint = PracticalIndigo,
                    title = "Reminders & Auto-DND • রিমাইন্ডার"
                ) {
                    RemindersAndDndCardContent(
                        prefs = prefs,
                        onSelectClassReminderMinutes = onSelectClassReminderMinutes,
                        onToggleExamReminder3h = onToggleExamReminder3h,
                        onToggleExamReminder1d = onToggleExamReminder1d,
                        onToggleAutoDnd = onToggleAutoDnd,
                        onSelectAutoDndMode = onSelectAutoDndMode
                    )
                }
            }

            // 8d. Cache & Offline Storage Manager
            item(key = "settings_storage_cache") {
                var storageStats by remember {
                    mutableStateOf(OfflineDownloadRepository.getStorageStats(context))
                }
                LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                    storageStats = OfflineDownloadRepository.getStorageStats(context)
                }
                SettingsCard(
                    icon = Icons.Rounded.Storage,
                    iconTint = AcademicCyan,
                    title = "Storage & Offline • স্টোরেজ ও ক্যাশ"
                ) {
                    StorageAndCacheCardContent(
                        stats = storageStats,
                        onClearCache = {
                            scope.launch {
                                onClearAppCache()
                                kotlinx.coroutines.delay(200L)
                                storageStats = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                    OfflineDownloadRepository.getStorageStats(context)
                                }
                            }
                        },
                        onOpenOfflineDownloads = onOpenOfflineDownloads
                    )
                }
            }

            // 8e. Settings Backup & Restore
            item(key = "settings_backup_restore") {
                SettingsCard(
                    icon = Icons.Rounded.Backup,
                    iconTint = AcademicNavy,
                    title = "Backup & Restore • ব্যাকআপ"
                ) {
                    SettingsBackupCardContent(
                        onExportBackup = onExportBackup,
                        onImportBackup = onImportBackup
                    )
                }
            }

            // 9. App & Updates
            item(key = "settings_updates") {
                SettingsCard(
                    icon = Icons.Rounded.SystemUpdate,
                    iconTint = AcademicNavy,
                    title = "App & Updates • আপডেট"
                ) {
                    Spacer(modifier = Modifier.height(6.dp))
                    AppUpdateCardContent(
                        updateCheckResult = uiState.updateCheckResult,
                        autoUpdateCheckEnabled = uiState.autoUpdateCheckEnabled,
                        lastUpdateCheckEpochMs = uiState.lastUpdateCheckEpochMs,
                        downloadState = uiState.updateDownloadState,
                        onToggleAutoUpdateCheck = onToggleAutoUpdateCheck,
                        onCheckUpdates = onCheckUpdates,
                        onDownloadUpdate = onDownloadUpdate,
                        onCancelDownload = onCancelUpdateDownload,
                        onOpenDownloadsFolder = onOpenUpdateDownloads,
                        justUpdatedToVersion = uiState.justUpdatedToVersion,
                        onDismissJustUpdated = onDismissJustUpdated
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(
    icon: ImageVector,
    iconTint: Color,
    title: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(AcademicNavyTint),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(14.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = bilingualText(title),
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            ),
            color = AcademicNavy
        )
    }
}

@Composable
private fun WidgetPreviewLazyCard(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitleBn: String,
    sizeBadge: String,
    onPin: () -> Unit,
    pinTestTag: String,
    previewMinWidth: Dp,
    previewMaxHeight: Dp,
    previewContent: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(modifier = Modifier.padding(11.dp)) {
            WidgetPinRow(
                icon = icon,
                iconBg = iconBg,
                title = title,
                subtitleBn = subtitleBn,
                sizeBadge = sizeBadge,
                onPin = onPin,
                testTag = pinTestTag
            )

            Spacer(modifier = Modifier.height(6.dp))

            WidgetPreviewViewport(
                minContentWidth = previewMinWidth,
                maxContentHeight = previewMaxHeight,
                content = previewContent
            )
        }
    }
}

@Composable
private fun WidgetPreviewViewport(
    minContentWidth: Dp,
    maxContentHeight: Dp,
    content: @Composable () -> Unit
) {
    val hScroll = rememberScrollState()
    val vScroll = rememberScrollState()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF1F5F9),
        border = BorderStroke(0.8.dp, SlateBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp)
            ) {
                val targetWidth = maxOf(maxWidth, minContentWidth)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxContentHeight)
                        .verticalScroll(vScroll)
                        .horizontalScroll(hScroll)
                ) {
                    Box(modifier = Modifier.width(targetWidth)) {
                        content()
                    }
                }
            }

            if (hScroll.maxValue > 0) {
                val fraction = (hScroll.value.toFloat() / hScroll.maxValue.toFloat()).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 6.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(SlateBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.38f + fraction * 0.62f)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(AcademicTealDeep.copy(alpha = 0.55f))
                    )
                }
            }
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
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(25.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(AcademicNavyTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = bilingualText(title),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    ),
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
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FrauncesFont,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 16.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontSize = 10.5.sp,
                    lineHeight = 14.sp
                ),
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
    subtitleBn: String,
    sizeBadge: String,
    onPin: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(15.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = FrauncesFont,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 15.5.sp
                ),
                color = AcademicNavy
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = subtitleBn,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontSize = 10.5.sp,
                        lineHeight = 13.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = AcademicNavyTint
                ) {
                    Text(
                        text = sizeBadge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 12.sp
                        ),
                        color = AcademicNavy,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(6.dp))
        FilledTonalButton(
            onClick = onPin,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = AcademicTealTint,
                contentColor = AcademicTealDeep
            ),
            modifier = Modifier.testTag(testTag)
        ) {
            Icon(
                imageVector = Icons.Rounded.AddBox,
                contentDescription = null,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "Add",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FrauncesFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )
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
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = FrauncesFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontSize = 10.5.sp
                ),
                color = if (isPositive) AcademicTealDeep else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

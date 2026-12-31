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
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Warning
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
    onSyncNow: () -> Unit,
    onPinWidget: (Class<*>, String) -> Unit,
    onCheckUpdates: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = uiState.preferences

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

            // 2. Home Screen Widgets
            item {
                SettingsCard(
                    icon = Icons.Rounded.Widgets,
                    iconTint = AcademicTealDeep,
                    title = "Home Screen Widgets • হোম স্ক্রিন উইজেট"
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    WidgetPinRow(
                        icon = Icons.Rounded.CalendarMonth,
                        iconBg = AcademicNavy,
                        title = "Routine Widget",
                        subtitle = "রুটিন উইজেট · ৫×৩ (ফুল প্রস্থ · অর্ধেক দৈর্ঘ্য)",
                        onPin = { onPinWidget(RoutineWidgetReceiver::class.java, "AHC Class Routine") },
                        testTag = "pin_routine_widget"
                    )
                    RoutineWidgetPreview(uiState = uiState)
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = SlateBorder)
                    WidgetPinRow(
                        icon = Icons.Rounded.Campaign,
                        iconBg = AcademicTealDeep,
                        title = "Notice Widget",
                        subtitle = "নোটিশ উইজেট · ৫×৩ (ফুল প্রস্থ · অর্ধেক দৈর্ঘ্য)",
                        onPin = { onPinWidget(NoticeWidgetReceiver::class.java, "AHC Notices") },
                        testTag = "pin_notice_widget"
                    )
                    NoticeWidgetPreview(uiState = uiState)
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = SlateBorder)
                    WidgetPinRow(
                        icon = Icons.Rounded.School,
                        iconBg = PracticalIndigo,
                        title = "Exam & Study Widget",
                        subtitle = "পরীক্ষা উইজেট · ৫×৩ (ফুল প্রস্থ · অর্ধেক দৈর্ঘ্য)",
                        onPin = { onPinWidget(StudyWidgetReceiver::class.java, "AHC Study & Exams") },
                        testTag = "pin_study_widget"
                    )
                    StudyWidgetPreview(uiState = uiState)
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = SlateBorder)
                    WidgetPinRow(
                        icon = Icons.Rounded.Dashboard,
                        iconBg = AcademicCyan,
                        title = "Combined Hub Widget",
                        subtitle = "সমন্বিত উইজেট · ৫×৩ (ফুল প্রস্থ · অর্ধেক দৈর্ঘ্য)",
                        onPin = { onPinWidget(CombinedWidgetReceiver::class.java, "AHC Academic Hub") },
                        testTag = "pin_combined_widget"
                    )
                    CombinedWidgetPreview(uiState = uiState)
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = SlateBorder)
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

            // 5. App Info, Updates & Website
            item {
                SettingsCard(
                    icon = Icons.Rounded.SystemUpdate,
                    iconTint = AcademicNavy,
                    title = "App & Updates • আপডেট"
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "AHC Physics",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = FrauncesFont),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${BuildConfig.APPLICATION_ID} • v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val updateAvailable = uiState.updateCheckResult as? UpdateCheckResult.UpdateAvailable
                    var dismissedVersionCode by rememberSaveable { mutableStateOf(0) }
                    if (updateAvailable != null && (updateAvailable.forceUpdate || dismissedVersionCode != updateAvailable.latestVersionCode)) {
                        AcademicStyledDialog(
                            onDismissRequest = {
                                if (!updateAvailable.forceUpdate) {
                                    dismissedVersionCode = updateAvailable.latestVersionCode
                                }
                            },
                            title = "নতুন আপডেট পাওয়া গেছে",
                            subtitle = "ভার্সন ${updateAvailable.latestVersionName} • AHC Physics",
                            icon = Icons.Rounded.SystemUpdate,
                            showCloseButton = !updateAvailable.forceUpdate,
                            dismissOnBackPress = !updateAvailable.forceUpdate,
                            dismissOnClickOutside = !updateAvailable.forceUpdate,
                            dialogTestTag = "app_update_dialog",
                            footer = {
                                AcademicDialogActionRow(
                                    primaryText = "ডাউনলোড করুন",
                                    primaryIcon = Icons.Rounded.Download,
                                    primaryColor = AcademicNavy,
                                    primaryTestTag = "dialog_download_update_button",
                                    onPrimaryClick = {
                                        ExternalLinks.downloadApkUserInitiated(
                                            context = context,
                                            rawUrl = updateAvailable.apkUrl,
                                            versionName = updateAvailable.latestVersionName
                                        )
                                        if (!updateAvailable.forceUpdate) {
                                            dismissedVersionCode = updateAvailable.latestVersionCode
                                        }
                                    },
                                    secondaryText = if (!updateAvailable.forceUpdate) "পরে" else null,
                                    secondaryTestTag = if (!updateAvailable.forceUpdate) "dialog_later_update_button" else null,
                                    onSecondaryClick = if (!updateAvailable.forceUpdate) {
                                        { dismissedVersionCode = updateAvailable.latestVersionCode }
                                    } else null
                                )
                            }
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = AcademicTealTint,
                                    border = BorderStroke(0.8.dp, AcademicTeal.copy(alpha = 0.25f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "v${BuildConfig.VERSION_NAME}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMono,
                                                fontWeight = FontWeight.Medium
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "→",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AcademicTealDeep
                                        )
                                        Text(
                                            text = updateAvailable.latestVersionName,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMono,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = AcademicTealDeep
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFFF8FAFC),
                                    border = BorderStroke(1.dp, SlateBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = bilingualText(
                                            updateAvailable.releaseNotes.ifBlank {
                                                "ahcphysics.pro.bd থেকে AHC Physics-এর নতুন সংস্করণ ডাউনলোড করুন।"
                                            }
                                        ),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.Normal,
                                            lineHeight = androidx.compose.ui.unit.TextUnit(19f, androidx.compose.ui.unit.TextUnitType.Sp)
                                        ),
                                        color = AcademicNavy,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }

                                if (updateAvailable.forceUpdate) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = UrgentCrimsonTint,
                                        border = BorderStroke(0.8.dp, UrgentCrimson.copy(alpha = 0.28f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Warning,
                                                contentDescription = null,
                                                tint = UrgentCrimson,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "এই আপডেটটি ইনস্টল করা আবশ্যক।",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = AnekBanglaFont,
                                                    fontWeight = FontWeight.Medium
                                                ),
                                                color = UrgentCrimson
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    when (val result = uiState.updateCheckResult) {
                        is UpdateCheckResult.Idle -> Unit
                        is UpdateCheckResult.Checking -> Text(
                            text = "Checking for updates…",
                            style = MaterialTheme.typography.bodySmall,
                            color = AcademicTealDeep
                        )
                        is UpdateCheckResult.NotConfigured -> Text(
                            text = "Update manifest URL not configured.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        is UpdateCheckResult.UpToDate -> Text(
                            text = "Up to date (v${result.currentVersionName})",
                            style = MaterialTheme.typography.bodySmall,
                            color = AcademicTealDeep
                        )
                        is UpdateCheckResult.UpdateAvailable -> {
                            Column {
                                Text(
                                    text = "Update available: ${result.latestVersionName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (result.forceUpdate) UrgentCrimson else AcademicTealDeep
                                )
                                if (result.releaseNotes.isNotBlank()) {
                                    Text(
                                        text = bilingualText(result.releaseNotes),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            ExternalLinks.downloadApkUserInitiated(
                                                context = context,
                                                rawUrl = result.apkUrl,
                                                versionName = result.latestVersionName
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = AcademicTealDeep),
                                        modifier = Modifier.testTag("download_update_apk_button")
                                    ) {
                                        Text("Download APK")
                                    }
                                    OutlinedButton(
                                        onClick = { ExternalLinks.openHttpsUrl(context, result.apkUrl) }
                                    ) {
                                        Text("Browser")
                                    }
                                }
                            }
                        }
                        is UpdateCheckResult.Error -> Text(
                            text = "Update check failed: ${result.message}",
                            style = MaterialTheme.typography.bodySmall,
                            color = UrgentCrimson
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onCheckUpdates,
                            colors = ButtonDefaults.buttonColors(containerColor = AcademicTealDeep),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("check_updates_button")
                        ) {
                            Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Check Updates")
                        }
                        OutlinedButton(
                            onClick = { ExternalLinks.openHttpsUrl(context, AppEndpoints.WEBSITE_BASE_URL) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_open_website_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Website")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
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
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        shadowElevation = 2.dp,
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

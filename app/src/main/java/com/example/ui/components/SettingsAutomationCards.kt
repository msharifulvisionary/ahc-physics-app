package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.UserPreferences
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicNavyTint
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.UrgentCrimson
import com.example.util.ClassExamAutomationManager
import com.example.util.OfflineDownloadRepository
import com.example.util.StorageUsageStats

@Composable
private fun CompactToggleLine(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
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
                    fontFamily = AnekBanglaFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 15.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontSize = 10.sp,
                    lineHeight = 13.sp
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
fun NotificationFiltersCardContent(
    prefs: UserPreferences,
    onToggleUrgentNotices: (Boolean) -> Unit,
    onToggleGeneralNotices: (Boolean) -> Unit,
    onToggleExamUpdates: (Boolean) -> Unit,
    onToggleBloodRequests: (Boolean) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(2.dp))
        CompactToggleLine(
            title = "জরুরি নোটিশ",
            subtitle = "গুরুত্বপূর্ণ ও জরুরি ঘোষণা",
            checked = prefs.notifyUrgentNotices,
            onCheckedChange = onToggleUrgentNotices,
            testTag = "toggle_notify_urgent"
        )
        HorizontalDivider(color = SlateBorder)
        CompactToggleLine(
            title = "সাধারণ নোটিশ",
            subtitle = "নিয়মিত বিভাগীয় নোটিশ",
            checked = prefs.notifyGeneralNotices,
            onCheckedChange = onToggleGeneralNotices,
            testTag = "toggle_notify_general"
        )
        HorizontalDivider(color = SlateBorder)
        CompactToggleLine(
            title = "পরীক্ষার আপডেট",
            subtitle = "নতুন পরীক্ষার রুটিন ও পরিবর্তন",
            checked = prefs.notifyExamUpdates,
            onCheckedChange = onToggleExamUpdates,
            testTag = "toggle_notify_exam"
        )
        HorizontalDivider(color = SlateBorder)
        CompactToggleLine(
            title = "রক্তদানের আবেদন",
            subtitle = "জরুরি রক্তদান ক্যাম্পেইন ও আপডেট",
            checked = prefs.notifyBloodRequests,
            onCheckedChange = onToggleBloodRequests,
            testTag = "toggle_notify_blood"
        )
    }
}

@Composable
fun RemindersAndDndCardContent(
    prefs: UserPreferences,
    onSelectClassReminderMinutes: (Int) -> Unit,
    onToggleExamReminder3h: (Boolean) -> Unit,
    onToggleExamReminder1d: (Boolean) -> Unit,
    onToggleAutoDnd: (Boolean) -> Unit,
    onSelectAutoDndMode: (String) -> Unit
) {
    val context = LocalContext.current
    var hasDndAccess by remember { mutableStateOf(ClassExamAutomationManager.hasDndPolicyAccess(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasDndAccess = ClassExamAutomationManager.hasDndPolicyAccess(context)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "ক্লাস শুরুর আগে রিমাইন্ডার",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = AnekBanglaFont,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = AcademicNavy
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            UserPreferences.CLASS_REMINDER_OPTIONS.forEach { mins ->
                val selected = prefs.classReminderMinutes == mins
                val label = if (mins == 0) {
                    "বন্ধ"
                } else {
                    "${AcademicScheduleLogic.toBengaliDigits(mins.toString())} মি. আগে"
                }
                FilterChip(
                    selected = selected,
                    onClick = { onSelectClassReminderMinutes(mins) },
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
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 10.5.sp
                            )
                        )
                    },
                    modifier = Modifier.testTag("reminder_class_$mins")
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        HorizontalDivider(color = SlateBorder)
        CompactToggleLine(
            title = "পরীক্ষার ৩ ঘণ্টা আগে অ্যালার্ট",
            subtitle = "পরীক্ষা শুরুর ৩ ঘণ্টা আগে নোটিফিকেশন",
            checked = prefs.examReminder3hEnabled,
            onCheckedChange = onToggleExamReminder3h,
            testTag = "toggle_exam_reminder_3h"
        )
        HorizontalDivider(color = SlateBorder)
        CompactToggleLine(
            title = "পরীক্ষার ১ দিন আগে অ্যালার্ট",
            subtitle = "পরীক্ষার আগের দিন একই সময়ে নোটিফিকেশন",
            checked = prefs.examReminder1dEnabled,
            onCheckedChange = onToggleExamReminder1d,
            testTag = "toggle_exam_reminder_1d"
        )
        HorizontalDivider(color = SlateBorder)

        CompactToggleLine(
            title = "ক্লাস চলাকালীন অটো সাইলেন্ট/ভাইব্রেট",
            subtitle = "ক্লাস শেষ হলে আগের মোডে অটো ফিরে যাবে",
            checked = prefs.autoDndEnabled,
            onCheckedChange = onToggleAutoDnd,
            testTag = "toggle_auto_dnd"
        )

        if (prefs.autoDndEnabled) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    UserPreferences.DND_MODE_VIBRATE to "ভাইব্রেট",
                    UserPreferences.DND_MODE_SILENT to "সাইলেন্ট (DND)"
                ).forEach { (code, label) ->
                    val selected = prefs.autoDndMode == code
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectAutoDndMode(code) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AcademicNavy,
                            selectedLabelColor = Color.White,
                            containerColor = CardSurface
                        ),
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 10.5.sp
                                )
                            )
                        },
                        modifier = Modifier.testTag("dnd_mode_$code")
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            if (!hasDndAccess) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = UrgentCrimson.copy(alpha = 0.08f),
                    border = BorderStroke(0.8.dp, UrgentCrimson.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DoNotDisturbOn,
                                    contentDescription = null,
                                    tint = UrgentCrimson,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Do Not Disturb অনুমতি প্রয়োজন",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp
                                    ),
                                    color = UrgentCrimson
                                )
                            }
                            FilledTonalButton(
                                onClick = { ClassExamAutomationManager.openDndPolicySettings(context) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = UrgentCrimson,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.testTag("grant_dnd_permission_button")
                            ) {
                                Text("অনুমতি", fontFamily = AnekBanglaFont, fontSize = 10.5.sp)
                            }
                        }
                        Text(
                            text = "অ্যান্ড্রয়েড ১৩+ বা ColorOS/Realme ফোনে টগল বন্ধ দেখালে: App Info -> উপরে ডানে (⋮) -> Allow restricted settings চালু করে আবার \"অনুমতি\" দিন।",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 10.sp,
                                lineHeight = 14.sp
                            ),
                            color = AcademicNavy
                        )
                        OutlinedButton(
                            onClick = { ClassExamAutomationManager.openAppInfoSettings(context) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            border = BorderStroke(0.8.dp, UrgentCrimson.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_dnd_app_info_button")
                        ) {
                            Text(
                                text = "App Info খুলুন (Restricted Settings)",
                                fontFamily = AnekBanglaFont,
                                fontSize = 10.5.sp,
                                color = UrgentCrimson
                            )
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AcademicTealTint,
                    border = BorderStroke(0.8.dp, AcademicTeal.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dnd_permission_active_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = AcademicTealDeep,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Do Not Disturb অনুমতি সক্রিয় — ক্লাসের সময় স্বয়ংক্রিয় মোড কাজ করবে",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 10.5.sp
                            ),
                            color = AcademicTealDeep
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StorageAndCacheCardContent(
    stats: StorageUsageStats,
    onClearCache: () -> Unit,
    onOpenOfflineDownloads: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = AcademicTealTint.copy(alpha = 0.55f),
            border = BorderStroke(0.8.dp, AcademicTeal.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                StorageStatRow("ইমেজ ও অ্যাপ ক্যাশ", OfflineDownloadRepository.formatBytes(stats.cacheBytes))
                StorageStatRow(
                    "অফলাইন ফাইল (${stats.offlineFileCount}টি)",
                    OfflineDownloadRepository.formatBytes(stats.offlineDownloadsBytes)
                )
                HorizontalDivider(color = SlateBorder)
                StorageStatRow(
                    "মোট জায়গা",
                    OfflineDownloadRepository.formatBytes(stats.totalBytes),
                    highlight = true
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onClearCache,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("clear_cache_button")
            ) {
                Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("ক্যাশ ক্লিয়ার", fontFamily = AnekBanglaFont, fontSize = 11.sp)
            }
            FilledTonalButton(
                onClick = onOpenOfflineDownloads,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = AcademicNavyTint,
                    contentColor = AcademicNavy
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("open_offline_downloads_button")
            ) {
                Icon(Icons.Rounded.DownloadDone, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("অফলাইন ফাইল", fontFamily = AnekBanglaFont, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun StorageStatRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = AnekBanglaFont,
                fontSize = 11.sp,
                fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal
            ),
            color = if (highlight) AcademicNavy else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FrauncesFont,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            ),
            color = if (highlight) AcademicTealDeep else AcademicNavy
        )
    }
}

@Composable
fun SettingsBackupCardContent(
    onExportBackup: (android.net.Uri) -> Unit,
    onImportBackup: (android.net.Uri) -> Unit
) {
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) onExportBackup(uri)
    }
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportBackup(uri)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = { exportLauncher.launch("ahc_physics_settings_backup.json") },
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AcademicNavy),
            modifier = Modifier
                .weight(1f)
                .testTag("backup_export_button")
        ) {
            Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text("ব্যাকআপ সেভ", fontFamily = AnekBanglaFont, fontSize = 11.sp)
        }
        OutlinedButton(
            onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("backup_import_button")
        ) {
            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text("রিস্টোর করুন", fontFamily = AnekBanglaFont, fontSize = 11.sp)
        }
    }
}

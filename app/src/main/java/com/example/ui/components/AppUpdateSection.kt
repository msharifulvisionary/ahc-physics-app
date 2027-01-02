package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.util.ApkInstallLaunchResult
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.remote.AppEndpoints
import com.example.domain.model.AppUpdateDownloadState
import com.example.domain.model.Sha256Status
import com.example.domain.model.UpdateCheckResult
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.SkyHighlight
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.UrgentCrimson
import com.example.ui.theme.UrgentCrimsonTint
import com.example.ui.theme.bilingualText
import com.example.util.AppUpdateDownloadManager
import com.example.util.AppUpdateNotificationManager
import com.example.util.ExternalLinks

@Composable
fun AppUpdateCardContent(
    updateCheckResult: UpdateCheckResult,
    autoUpdateCheckEnabled: Boolean,
    lastUpdateCheckEpochMs: Long,
    downloadState: AppUpdateDownloadState,
    onToggleAutoUpdateCheck: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onDownloadUpdate: (UpdateCheckResult.UpdateAvailable) -> Unit,
    onCancelDownload: () -> Unit,
    onOpenDownloadsFolder: () -> Unit,
    justUpdatedToVersion: String? = null,
    onDismissJustUpdated: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var dismissedDialogVersion by rememberSaveable { mutableStateOf(0) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        onToggleAutoUpdateCheck(true)
    }

    val updateAvailable = updateCheckResult as? UpdateCheckResult.UpdateAvailable
    val showModalDialog = updateAvailable != null &&
        downloadState is AppUpdateDownloadState.Idle &&
        (updateAvailable.forceUpdate || dismissedDialogVersion != updateAvailable.latestVersionCode)

    if (showModalDialog) {
        AcademicStyledDialog(
            onDismissRequest = {
                if (!updateAvailable.forceUpdate) {
                    dismissedDialogVersion = updateAvailable.latestVersionCode
                }
            },
            title = "নতুন আপডেট পাওয়া গেছে",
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
                        if (updateAvailable.isTrustedHost) {
                            onDownloadUpdate(updateAvailable)
                        } else {
                            ExternalLinks.openHttpsUrl(context, updateAvailable.apkUrl)
                        }
                        if (!updateAvailable.forceUpdate) {
                            dismissedDialogVersion = updateAvailable.latestVersionCode
                        }
                    },
                    secondaryText = if (!updateAvailable.forceUpdate) "পরে" else null,
                    secondaryTestTag = if (!updateAvailable.forceUpdate) "dialog_later_update_button" else null,
                    onSecondaryClick = if (!updateAvailable.forceUpdate) {
                        { dismissedDialogVersion = updateAvailable.latestVersionCode }
                    } else null
                )
            }
        ) {
            UpdateDialogBody(updateAvailable = updateAvailable)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Current version & last checked info
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, SlateBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "AHC Physics",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = FrauncesFont),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AcademicTealTint
                    ) {
                        Text(
                            text = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = AcademicTealDeep,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(
                    text = "প্যাকেজ: ${BuildConfig.APPLICATION_ID}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "শেষ চেক: ${AppUpdateDownloadManager.formatLastCheckedLabelBn(lastUpdateCheckEpochMs)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("update_last_checked_label")
                )
            }
        }

        // Auto update check toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = "অটো আপডেট চেক ও নোটিফিকেশন",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "নতুন ভার্সন এলে অটোমেটিক নোটিফিকেশন ও ব্যাজ দেখাবে",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = autoUpdateCheckEnabled,
                onCheckedChange = { enabled ->
                    if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        !AppUpdateNotificationManager.hasNotificationPermission(context)
                    ) {
                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        onToggleAutoUpdateCheck(enabled)
                    }
                },
                modifier = Modifier.testTag("toggle_auto_update_check")
            )
        }

        HorizontalDivider(color = SlateBorder)

        if (!justUpdatedToVersion.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = AcademicTealTint,
                border = BorderStroke(1.dp, AcademicTeal.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_success_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = AcademicTealDeep,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "আপডেট সফলভাবে সম্পন্ন হয়েছে (v$justUpdatedToVersion)",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold
                            ),
                            color = AcademicTealDeep
                        )
                        Text(
                            text = "নতুন সংস্করণ ইনস্টল হয়েছে এবং সব ডাটা সুরক্ষিত আছে।",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont),
                            color = AcademicNavy
                        )
                    }
                    TextButton(
                        onClick = onDismissJustUpdated,
                        modifier = Modifier.testTag("dismiss_update_success_button")
                    ) {
                        Text(
                            text = "ঠিক আছে",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = AcademicTealDeep
                        )
                    }
                }
            }
        }

        // Check result status
        when (updateCheckResult) {
            is UpdateCheckResult.Idle -> Unit
            is UpdateCheckResult.Checking -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = AcademicTealDeep
                    )
                    Text(
                        text = "আপডেট চেক করা হচ্ছে...",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                        color = AcademicTealDeep
                    )
                }
            }
            is UpdateCheckResult.NotConfigured -> {
                Text(
                    text = "আপডেট ম্যানিফেস্ট লিংক সেট করা হয়নি।",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            is UpdateCheckResult.UpToDate -> {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AcademicTealTint,
                    border = BorderStroke(0.8.dp, AcademicTeal.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = AcademicTealDeep,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "আপনার অ্যাপটি সর্বশেষ ভার্সনে আছে (v${updateCheckResult.currentVersionName})",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Medium
                            ),
                            color = AcademicTealDeep
                        )
                    }
                }
            }
            is UpdateCheckResult.UpdateAvailable -> {
                UpdateAvailableCard(
                    update = updateCheckResult,
                    downloadState = downloadState,
                    onDownloadClick = {
                        if (updateCheckResult.isTrustedHost) {
                            onDownloadUpdate(updateCheckResult)
                        } else {
                            ExternalLinks.openHttpsUrl(context, updateCheckResult.apkUrl)
                        }
                    },
                    onBrowserClick = { ExternalLinks.openHttpsUrl(context, updateCheckResult.apkUrl) },
                    onCancelDownload = onCancelDownload,
                    onOpenDownloadsFolder = onOpenDownloadsFolder
                )
            }
            is UpdateCheckResult.Error -> {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = UrgentCrimsonTint,
                    border = BorderStroke(0.8.dp, UrgentCrimson.copy(alpha = 0.25f)),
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
                            text = "আপডেট চেক ব্যর্থ: ${updateCheckResult.message}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                            color = UrgentCrimson
                        )
                    }
                }
            }
        }

        // Show standalone download status even if user returned while download was active
        if (updateCheckResult !is UpdateCheckResult.UpdateAvailable && downloadState !is AppUpdateDownloadState.Idle) {
            DownloadProgressPanel(
                state = downloadState,
                onCancel = onCancelDownload,
                onRetry = {},
                onOpenDownloads = onOpenDownloadsFolder,
                onBrowserFallback = {}
            )
        }

        // Main Check Updates & Website row
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onCheckUpdates,
                colors = ButtonDefaults.buttonColors(containerColor = AcademicTealDeep),
                modifier = Modifier
                    .weight(1f)
                    .testTag("check_updates_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Check Updates",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(
                onClick = { ExternalLinks.openHttpsUrl(context, AppEndpoints.WEBSITE_BASE_URL) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("settings_open_website_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Website",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Brief user-facing note
        Text(
            text = "আগের অ্যাপ uninstall করতে হবে না — ডাউনলোড শেষে সরাসরি Package Installer দিয়ে আপডেট হবে।",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("update_inplace_hint")
        )
    }
}

@Composable
private fun UpdateDialogBody(updateAvailable: UpdateCheckResult.UpdateAvailable) {
    val sizeText = AppUpdateDownloadManager.formatFileSizeMb(updateAvailable.fileSizeBytes)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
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
                    Text("→", style = MaterialTheme.typography.labelSmall, color = AcademicTealDeep)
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
            if (sizeText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF1F5F9)
                ) {
                    Text(
                        text = sizeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                        color = AcademicNavy,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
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
                    lineHeight = TextUnit(19f, TextUnitType.Sp)
                ),
                color = AcademicNavy,
                modifier = Modifier.padding(12.dp)
            )
        }

        Text(
            text = "আগের অ্যাপ uninstall করতে হবে না। ডাউনলোড শেষে নোটিফিকেশনে ট্যাপ করলেই সরাসরি উপরে আপডেট হবে।",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont),
            color = AcademicTealDeep
        )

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

@Composable
private fun UpdateAvailableCard(
    update: UpdateCheckResult.UpdateAvailable,
    downloadState: AppUpdateDownloadState,
    onDownloadClick: () -> Unit,
    onBrowserClick: () -> Unit,
    onCancelDownload: () -> Unit,
    onOpenDownloadsFolder: () -> Unit
) {
    val sizeText = AppUpdateDownloadManager.formatFileSizeMb(update.fileSizeBytes)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (update.forceUpdate) UrgentCrimsonTint else AcademicTealTint,
        border = BorderStroke(
            1.dp,
            if (update.forceUpdate) UrgentCrimson.copy(alpha = 0.35f) else AcademicTeal.copy(alpha = 0.35f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("update_available_card")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (update.forceUpdate) {
                        "জরুরি আপডেট: ${update.latestVersionName}"
                    } else {
                        "নতুন আপডেট: ${update.latestVersionName}"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (update.forceUpdate) UrgentCrimson else AcademicTealDeep
                )
                Text(
                    text = "Build ${update.latestVersionCode}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                    color = AcademicNavy
                )
            }

            if (sizeText.isNotBlank() || update.publishedAt.isNotBlank()) {
                val metaParts = listOfNotNull(
                    sizeText.takeIf { it.isNotBlank() }?.let { "সাইজ: $it" },
                    update.publishedAt.takeIf { it.isNotBlank() }?.let { "প্রকাশ: $it" }
                )
                Text(
                    text = metaParts.joinToString(" • "),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (update.releaseNotes.isNotBlank()) {
                Text(
                    text = bilingualText(update.releaseNotes),
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                    color = AcademicNavy
                )
            }

            if (!update.isTrustedHost) {
                Text(
                    text = "সতর্কতা: ডাউনলোড লিংকটি GitHub বা ahcphysics.pro.bd ডোমেইনের বাইরে — ব্রাউজারে যাচাই করে খুলুন।",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont),
                    color = UrgentCrimson
                )
            }

            if (downloadState !is AppUpdateDownloadState.Idle) {
                DownloadProgressPanel(
                    state = downloadState,
                    onCancel = onCancelDownload,
                    onRetry = onDownloadClick,
                    onOpenDownloads = onOpenDownloadsFolder,
                    onBrowserFallback = onBrowserClick
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onDownloadClick,
                        colors = ButtonDefaults.buttonColors(containerColor = AcademicNavy),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("download_update_apk_button")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ডাউনলোড APK",
                            fontFamily = AnekBanglaFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = onBrowserClick,
                        modifier = Modifier.testTag("browser_update_apk_button")
                    ) {
                        Text("Browser")
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadProgressPanel(
    state: AppUpdateDownloadState,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onOpenDownloads: () -> Unit,
    onBrowserFallback: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("update_download_panel")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (state) {
                is AppUpdateDownloadState.Idle -> Unit
                is AppUpdateDownloadState.Downloading -> {
                    val downloadedMb = AppUpdateDownloadManager.formatFileSizeMb(state.bytesDownloaded)
                    val totalMb = AppUpdateDownloadManager.formatFileSizeMb(state.totalBytes)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ডাউনলোড হচ্ছে (${state.versionName})...",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = AcademicNavy
                        )
                        Text(
                            text = if (state.totalBytes > 0L) "${state.progressPercent}%" else downloadedMb,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = AcademicTealDeep
                        )
                    }
                    if (state.totalBytes > 0L) {
                        LinearProgressIndicator(
                            progress = { (state.progressPercent / 100f).coerceIn(0f, 1f) },
                            color = AcademicTealDeep,
                            trackColor = AcademicTealTint,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    } else {
                        LinearProgressIndicator(
                            color = AcademicTealDeep,
                            trackColor = AcademicTealTint,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (totalMb.isNotBlank()) "$downloadedMb / $totalMb" else "সংযোগ চলছে...",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = onCancel) {
                            Text(
                                text = "বাতিল",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont),
                                color = UrgentCrimson
                            )
                        }
                    }
                }
                is AppUpdateDownloadState.Completed -> {
                    val context = LocalContext.current
                    var canInstallUnknown by remember(state.localApkPath) {
                        mutableStateOf(AppUpdateDownloadManager.canRequestPackageInstalls(context))
                    }
                    var lastAutoLaunchedId by rememberSaveable { mutableStateOf(0L) }

                    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                        canInstallUnknown = AppUpdateDownloadManager.canRequestPackageInstalls(context)
                    }

                    val unknownSourcesLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.StartActivityForResult()
                    ) {
                        val granted = AppUpdateDownloadManager.canRequestPackageInstalls(context)
                        canInstallUnknown = granted
                        if (granted && state.localApkPath.isNotBlank()) {
                            AppUpdateDownloadManager.launchApkInstaller(
                                context = context,
                                localApkPath = state.localApkPath,
                                sha256Status = state.sha256Status
                            )
                        }
                    }

                    val handleInstallClick = {
                        if (state.localApkPath.isBlank()) {
                            onOpenDownloads()
                        } else {
                            when (
                                AppUpdateDownloadManager.launchApkInstaller(
                                    context = context,
                                    localApkPath = state.localApkPath,
                                    sha256Status = state.sha256Status
                                )
                            ) {
                                ApkInstallLaunchResult.NEEDS_UNKNOWN_SOURCE_PERMISSION -> {
                                    unknownSourcesLauncher.launch(
                                        AppUpdateDownloadManager.createUnknownAppSourcesIntent(context)
                                    )
                                }
                                ApkInstallLaunchResult.FILE_MISSING -> {
                                    onRetry()
                                }
                                else -> Unit
                            }
                        }
                    }

                    LaunchedEffect(state.downloadId, state.localApkPath, canInstallUnknown) {
                        if (state.downloadId > 0L &&
                            lastAutoLaunchedId != state.downloadId &&
                            state.localApkPath.isNotBlank() &&
                            state.sha256Status != Sha256Status.MISMATCH &&
                            canInstallUnknown
                        ) {
                            lastAutoLaunchedId = state.downloadId
                            AppUpdateDownloadManager.launchApkInstaller(
                                context = context,
                                localApkPath = state.localApkPath,
                                sha256Status = state.sha256Status
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = if (state.sha256Status == Sha256Status.MISMATCH) UrgentCrimson else AcademicTealDeep,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ডাউনলোড সম্পন্ন: ${state.fileName}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = AcademicNavy
                            )
                            val checksumText = when (state.sha256Status) {
                                Sha256Status.VERIFIED -> "ফাইল যাচাইকৃত (SHA-256 মিলেছে) — সরাসরি ইনস্টল করুন"
                                Sha256Status.MISMATCH -> "সতর্কতা: SHA-256 মেলেনি — ইনস্টল করবেন না, আবার ডাউনলোড করুন"
                                Sha256Status.UNAVAILABLE -> "ফাইল প্রস্তুত — নিচের বাটনে ট্যাপ করে ইনস্টল করুন"
                                Sha256Status.NOT_PROVIDED -> if (!canInstallUnknown && state.localApkPath.isNotBlank()) {
                                    "ইনস্টলের জন্য 'Install unknown apps' অনুমতি দিন (uninstall করতে হবে না)"
                                } else {
                                    "আগের অ্যাপ uninstall করতে হবে না — নিচের বাটনে ট্যাপ করলেই আপডেট হবে"
                                }
                            }
                            Text(
                                text = checksumText,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont),
                                color = if (state.sha256Status == Sha256Status.MISMATCH) UrgentCrimson else AcademicTealDeep
                            )
                        }
                    }
                    Button(
                        onClick = handleInstallClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.sha256Status == Sha256Status.MISMATCH) UrgentCrimson else AcademicTealDeep
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_downloads_install_button")
                    ) {
                        Icon(Icons.Rounded.InstallMobile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                state.sha256Status == Sha256Status.MISMATCH -> "ডাউনলোড যাচাই ব্যর্থ"
                                !canInstallUnknown && state.localApkPath.isNotBlank() -> "অনুমতি দিন ও ইনস্টল করুন"
                                else -> "এখনই ইনস্টল করুন (Package Installer)"
                            },
                            fontFamily = AnekBanglaFont
                        )
                    }
                }
                is AppUpdateDownloadState.Failed -> {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                        color = UrgentCrimson
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(containerColor = AcademicNavy),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("আবার চেষ্টা", fontFamily = AnekBanglaFont)
                        }
                        OutlinedButton(onClick = onBrowserFallback) {
                            Text("Browser")
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact banner shown above app content when an update is detected outside the Settings tab.
 */
@Composable
fun AppUpdateBannerOverlay(
    update: UpdateCheckResult.UpdateAvailable,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NavyAbyss,
        border = BorderStroke(1.dp, SkyHighlight.copy(alpha = 0.28f)),
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("app_update_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(AcademicTeal.copy(alpha = 0.22f), shape = RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = null,
                    tint = SkyHighlight,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "নতুন আপডেট পাওয়া গেছে (${update.latestVersionName})",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Uninstall না করেই সরাসরি আপডেট করুন",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont),
                    color = Color.White.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TextButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("app_update_banner_action")
            ) {
                Text(
                    text = "দেখুন",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Bold
                    ),
                    color = SkyHighlight
                )
            }
            if (!update.forceUpdate) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

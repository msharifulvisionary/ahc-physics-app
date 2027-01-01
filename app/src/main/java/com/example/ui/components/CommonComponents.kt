package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.ClassRoutine
import com.example.domain.model.ClassType
import com.example.domain.model.ExamCountdown
import com.example.domain.model.Notice
import com.example.domain.model.NoticeCategory
import com.example.domain.model.SyncMetadata
import com.example.domain.model.SyncStatus
import com.example.ui.theme.AcademicCyan
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicNavyMid
import com.example.ui.theme.AcademicNavyTint
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealInk
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.AmberWarmTint
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceTinted
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.PracticalIndigo
import com.example.ui.theme.PracticalIndigoTint
import com.example.ui.theme.SkyHighlight
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateBorderStrong
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.UrgentCrimson
import com.example.ui.theme.UrgentCrimsonTint
import com.example.ui.theme.academicFontFor
import com.example.ui.theme.bilingualText
import com.example.util.ExternalLinks

@Composable
fun MidnightHeaderBanner(
    titleEn: String,
    titleBn: String,
    modifier: Modifier = Modifier,
    showLogo: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
    footerContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AcademicNavy,
        shadowElevation = 3.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(NavyAbyss, AcademicNavy, AcademicNavyMid)
                    )
                )
                .drawBehind {
                    val center = Offset(size.width * 0.92f, size.height * 0.22f)
                    drawCircle(
                        color = SkyHighlight.copy(alpha = 0.08f),
                        radius = size.height * 0.85f,
                        center = center,
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                    drawCircle(
                        color = AcademicTeal.copy(alpha = 0.14f),
                        radius = size.height * 0.55f,
                        center = center,
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
                .padding(horizontal = 12.dp, vertical = 10.dp)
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
                    if (leading != null) {
                        leading()
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    if (showLogo) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(0.8.dp, SkyHighlight.copy(alpha = 0.3f)),
                            modifier = Modifier.size(26.dp)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.img_ahc_logo),
                                contentDescription = stringResource(R.string.cd_app_logo),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Column {
                        Text(
                            text = bilingualText(titleEn),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.5.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (titleBn.isNotBlank()) {
                            Text(
                                text = bilingualText(titleBn),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 11.sp
                                ),
                                color = SkyHighlight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (trailing != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    trailing()
                }
            }
            if (footerContent != null) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                Spacer(modifier = Modifier.height(8.dp))
                footerContent()
            }
        }
    }
}

@Composable
fun BilingualSectionHeader(
    titleEn: String,
    titleBn: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(22.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(AcademicNavy, AcademicTeal)
                        )
                    )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = bilingualText(titleEn),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = AcademicNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (titleBn.isNotBlank()) {
                    Text(
                        text = titleBn,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Normal,
                            fontSize = 11.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (actionLabel != null && onActionClick != null) {
            Surface(
                onClick = onActionClick,
                shape = RoundedCornerShape(16.dp),
                color = AcademicNavyTint,
                border = BorderStroke(1.dp, SlateBorderStrong.copy(alpha = 0.55f)),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = academicFontFor(actionLabel),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ),
                        color = AcademicNavy
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = AcademicTealDeep,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MoreModuleTopBar(
    titleEn: String,
    titleBn: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Surface(
        color = AcademicNavy,
        shadowElevation = 4.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(NavyAbyss, AcademicNavy, AcademicNavyMid)
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("module_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp)
                ) {
                    Text(
                        text = bilingualText(titleEn),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (titleBn.isNotBlank()) {
                        Text(
                            text = titleBn,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Normal,
                                fontSize = 11.sp
                            ),
                            color = SkyHighlight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                actions()
            }
        }
    }
}

@Composable
fun SetupRequiredCard(
    onOpenWebsite: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = AmberWarmTint,
        border = BorderStroke(1.dp, AmberWarm.copy(alpha = 0.45f)),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.SettingsEthernet,
                    contentDescription = null,
                    tint = AmberWarm,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sync Setup Needed",
                    style = MaterialTheme.typography.titleSmall,
                    color = AmberWarm
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Add your Supabase Project URL and Publishable Key in AI Studio Secrets to sync live department data.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onOpenWebsite,
                    modifier = Modifier.testTag("setup_open_website_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Website")
                }
                Button(
                    onClick = onOpenSettings,
                    colors = ButtonDefaults.buttonColors(containerColor = AcademicNavy),
                    modifier = Modifier.testTag("setup_open_settings_button")
                ) {
                    Text("Settings")
                }
            }
        }
    }
}

@Composable
fun EmptyAcademicStateCard(
    icon: ImageVector,
    titleEn: String,
    titleBn: String,
    description: String = "",
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(AcademicNavyTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AcademicNavy,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = bilingualText(titleEn),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = AcademicNavy,
                textAlign = TextAlign.Center
            )
            if (titleBn.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = titleBn,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Normal,
                        fontSize = 11.5.sp
                    ),
                    color = AcademicTealDeep,
                    textAlign = TextAlign.Center
                )
            }
            if (description.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = bilingualText(description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
            if (actionLabel != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onActionClick,
                    colors = ButtonDefaults.buttonColors(containerColor = AcademicNavy),
                    modifier = Modifier.testTag("empty_state_action_button")
                ) {
                    Text(
                        text = bilingualText(actionLabel),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun SyncStatusChip(
    metadata: SyncMetadata,
    isSyncing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onDarkBanner: Boolean = false
) {
    val (icon, tint, label) = when {
        isSyncing -> Triple(Icons.Rounded.Refresh, if (onDarkBanner) SkyHighlight else AcademicTeal, "Syncing")
        metadata.lastStatus == SyncStatus.SUCCESS -> Triple(Icons.Rounded.CheckCircle, if (onDarkBanner) Color(0xFF34D399) else SuccessEmerald, "Synced")
        metadata.lastStatus == SyncStatus.OFFLINE -> Triple(Icons.Rounded.CloudOff, AmberWarm, "Offline")
        metadata.lastStatus == SyncStatus.ERROR -> Triple(Icons.Rounded.ErrorOutline, UrgentCrimson, "Retry")
        metadata.lastStatus == SyncStatus.UNCONFIGURED -> Triple(Icons.Rounded.SettingsEthernet, AmberWarm, "Setup")
        else -> Triple(Icons.Rounded.Refresh, if (onDarkBanner) SkyHighlight else AcademicTeal, "Sync")
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = if (onDarkBanner) Color.White.copy(alpha = 0.14f) else CardSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (onDarkBanner) Color.White.copy(alpha = 0.25f) else SlateBorder
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("sync_status_chip")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSyncing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(12.dp),
                    strokeWidth = 1.8.dp,
                    color = tint
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = stringResource(R.string.cd_sync_now),
                    tint = tint,
                    modifier = Modifier.size(13.dp)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.5.sp
                ),
                color = if (onDarkBanner) Color.White else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun TeacherAvatar(
    teacherName: String,
    teacherImageUrl: String,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp
) {
    val resolvedUrl = ExternalLinks.resolveMediaUrl(teacherImageUrl)
    val initials = rememberTeacherInitials(teacherName)

    Surface(
        shape = CircleShape,
        color = AcademicNavyTint,
        border = BorderStroke(1.5.dp, AcademicTeal.copy(alpha = 0.45f)),
        modifier = modifier.size(size)
    ) {
        if (!resolvedUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = resolvedUrl,
                contentDescription = teacherName.ifBlank { "Course Teacher" },
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape),
                loading = {
                    TeacherInitialsFallback(initials = initials)
                },
                error = {
                    TeacherInitialsFallback(initials = initials)
                }
            )
        } else {
            TeacherInitialsFallback(initials = initials)
        }
    }
}

@Composable
private fun TeacherInitialsFallback(initials: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    listOf(AcademicNavy, AcademicTealDeep)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (initials.isNotBlank()) {
            Text(
                text = initials,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White,
                maxLines = 1
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private fun rememberTeacherInitials(teacherName: String): String {
    val trimmed = teacherName.trim()
    if (trimmed.isEmpty()) return ""
    val prefix = trimmed.substringBefore("(").trim()
    val asciiWords = prefix.split(Regex("\\s+")).filter { it.isNotBlank() }
    if (asciiWords.size == 1 && asciiWords[0].length in 2..3 && asciiWords[0].all { it.isLetter() }) {
        return asciiWords[0].uppercase()
    }
    return asciiWords
        .take(2)
        .mapNotNull { it.firstOrNull { ch -> ch.isLetter() }?.uppercaseChar() }
        .joinToString("")
}

@Composable
fun RoutineClassCard(
    routine: ClassRoutine,
    isCurrent: Boolean,
    isNext: Boolean,
    showTeacherAndRoom: Boolean,
    modifier: Modifier = Modifier,
    periodNumber: Int? = null,
    cancelledReason: String? = null,
    onClick: (() -> Unit)? = null
) {
    val isPractical = routine.classType == ClassType.PRACTICAL
    val isCancelled = !cancelledReason.isNullOrBlank()
    val isHighlighted = !isCancelled && (isCurrent || isNext)
    val timeText = AcademicScheduleLogic.formatTimeRange(routine.startTime, routine.endTime)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .let { if (onClick != null) it.clickable(onClick = onClick) else it },
        shape = RoundedCornerShape(14.dp),
        color = if (isCancelled) UrgentCrimsonTint.copy(alpha = 0.45f) else CardSurface,
        shadowElevation = if (isHighlighted) 2.dp else 1.dp,
        border = BorderStroke(
            width = if (isHighlighted || isCancelled) 1.3.dp else 1.dp,
            color = when {
                isCancelled -> UrgentCrimson.copy(alpha = 0.45f)
                isHighlighted -> AcademicTeal
                isPractical -> PracticalIndigo.copy(alpha = 0.35f)
                else -> SlateBorder
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 9.dp)
        ) {
            // Top Row: Time range & Period / Live status pills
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
                        imageVector = Icons.Rounded.AccessTime,
                        contentDescription = null,
                        tint = when {
                            isCancelled -> UrgentCrimson
                            isHighlighted -> AcademicTealDeep
                            else -> AcademicNavy
                        },
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ),
                        color = if (isCancelled) UrgentCrimson else AcademicNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isCancelled) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = UrgentCrimson
                        ) {
                            Text(
                                text = "ক্লাস বন্ধ",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    } else if (isHighlighted) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = AcademicTealDeep
                        ) {
                            Text(
                                text = if (isCurrent) "চলমান" else "পরবর্তী",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (isPractical) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = PracticalIndigoTint
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Science,
                                    contentDescription = null,
                                    tint = PracticalIndigo,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "ব্যবহারিক",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 9.5.sp
                                    ),
                                    color = PracticalIndigo
                                )
                            }
                        }
                    }
                    if (periodNumber != null) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = AcademicTealTint
                        ) {
                            Text(
                                text = "পিরিয়ড ${AcademicScheduleLogic.toBengaliDigits(periodNumber.toString())}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 9.5.sp
                                ),
                                color = AcademicTealDeep,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            if (isCancelled && !cancelledReason.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "বন্ধের কারণ: $cancelledReason",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Normal,
                        fontSize = 11.sp
                    ),
                    color = UrgentCrimson
                )
            }

            Spacer(modifier = Modifier.height(7.dp))

            // Subject Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.MenuBook,
                    contentDescription = null,
                    tint = if (isPractical) PracticalIndigo else AcademicTealDeep,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bilingualText(routine.subjectName),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.8.sp
                        ),
                        color = AcademicNavy,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (routine.subjectCode.isNotBlank()) {
                        Text(
                            text = routine.subjectCode,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = AcademicCyan
                        )
                    }
                }
            }

            // Teacher Profile Row (compact)
            if (showTeacherAndRoom && (routine.teacherName.isNotBlank() || routine.roomNumber.isNotBlank())) {
                Spacer(modifier = Modifier.height(7.dp))
                HorizontalDivider(color = SlateBorder.copy(alpha = 0.65f))
                Spacer(modifier = Modifier.height(7.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TeacherAvatar(
                        teacherName = routine.teacherName,
                        teacherImageUrl = routine.teacherImageUrl,
                        size = 32.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = bilingualText(routine.teacherName.ifBlank { "Course Teacher" }),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.8.sp
                            ),
                            color = AcademicNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "কোর্স শিক্ষক",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 10.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (routine.roomNumber.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = AcademicCyan,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = routine.roomNumber,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = AcademicCyan
                                    )
                                }
                            }
                        }
                    }
                    if (onClick != null) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Details",
                            tint = AcademicTealDeep,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TeacherClassDetailDialog(
    routine: ClassRoutine,
    periodNumber: Int?,
    onDismiss: () -> Unit
) {
    AcademicStyledDialog(
        onDismissRequest = onDismiss,
        title = routine.teacherName.ifBlank { "Course Teacher" },
        subtitle = "কোর্স শিক্ষক • পদার্থবিজ্ঞান বিভাগ",
        icon = Icons.Rounded.Person,
        footer = {
            AcademicDialogActionRow(
                primaryText = "বন্ধ করুন",
                primaryColor = AcademicNavy,
                onPrimaryClick = onDismiss
            )
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TeacherAvatar(
                teacherName = routine.teacherName,
                teacherImageUrl = routine.teacherImageUrl,
                size = 76.dp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = bilingualText(routine.teacherName.ifBlank { "Course Teacher" }),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                ),
                color = AcademicNavy,
                textAlign = TextAlign.Center
            )
            Text(
                text = "পদার্থবিজ্ঞান বিভাগ • সরকারি আজিজুল হক কলেজ",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.5.sp
                ),
                color = AcademicTealDeep,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardSurfaceTinted,
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = bilingualText(routine.subjectName),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = AcademicNavy
                    )
                    val metaLine = buildList {
                        if (periodNumber != null) {
                            add("পিরিয়ড ${AcademicScheduleLogic.toBengaliDigits(periodNumber.toString())}")
                        }
                        add(AcademicScheduleLogic.formatTimeRange(routine.startTime, routine.endTime))
                        add(routine.classType.labelBn)
                    }.joinToString(" • ")
                    Text(
                        text = metaLine,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Normal
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (routine.roomNumber.isNotBlank()) {
                        Text(
                            text = "কক্ষ নং: ${AcademicScheduleLogic.toBengaliDigits(routine.roomNumber)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Medium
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
fun NoticeListCard(
    notice: Notice,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    indexNumber: Int? = null
) {
    val isImportant = notice.category == NoticeCategory.IMPORTANT
    val hasAttachment = notice.attachmentUrl.isNotBlank()
    val isPdf = ExternalLinks.isPdfUrl(notice.attachmentUrl)
    val isImage = !isPdf && ExternalLinks.isLikelyImageUrl(notice.attachmentUrl)

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("notice_card_${notice.id}"),
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        shadowElevation = 1.dp,
        border = BorderStroke(
            width = if (isImportant) 1.3.dp else 1.dp,
            color = if (isImportant) UrgentCrimson.copy(alpha = 0.4f) else SlateBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top
        ) {
            if (indexNumber != null) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = if (isImportant) UrgentCrimsonTint else AcademicTealTint,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isImportant) UrgentCrimson.copy(alpha = 0.3f) else AcademicTeal.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = AcademicScheduleLogic.toBengaliDigits(indexNumber.toString()),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = if (isImportant) UrgentCrimson else AcademicTealDeep
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(44.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (isImportant) UrgentCrimson else AcademicTeal)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bilingualText(notice.title),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.8.sp,
                        lineHeight = 17.5.sp
                    ),
                    color = AcademicNavy,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(5.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isImportant) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = UrgentCrimsonTint,
                            border = BorderStroke(1.dp, UrgentCrimson.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PriorityHigh,
                                    contentDescription = null,
                                    tint = UrgentCrimson,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "জরুরি",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontSize = 10.sp
                                    ),
                                    color = UrgentCrimson
                                )
                            }
                        }
                    }
                    if (hasAttachment) {
                        val badgeColor = when {
                            isPdf -> UrgentCrimsonTint
                            isImage -> AcademicTealTint
                            else -> AcademicNavyTint
                        }
                        val badgeTextColor = when {
                            isPdf -> UrgentCrimson
                            isImage -> AcademicTealDeep
                            else -> AcademicNavy
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = badgeColor,
                            border = BorderStroke(1.dp, badgeTextColor.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = when {
                                        isPdf -> Icons.Rounded.PictureAsPdf
                                        isImage -> Icons.Rounded.Image
                                        else -> Icons.Rounded.AttachFile
                                    },
                                    contentDescription = null,
                                    tint = badgeTextColor,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = when {
                                        isPdf -> "পিডিএফ"
                                        isImage -> "ছবি"
                                        else -> "ফাইল"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontSize = 10.sp
                                    ),
                                    color = badgeTextColor
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = AcademicTealDeep,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = AcademicScheduleLogic.formatBengaliDate(notice.publishedAt),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (notice.summary.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = bilingualText(notice.summary),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun ExamCountdownCard(
    countdown: ExamCountdown,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .let { if (onClick != null) it.clickable(onClick = onClick) else it },
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, SlateBorderStrong)
    ) {
        Column {
            // Midnight Navy Gradient Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(NavyAbyss, AcademicNavyMid)
                        )
                    )
                    .padding(horizontal = 11.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (countdown.isPast) Color.White.copy(alpha = 0.16f) else AcademicTeal
                ) {
                    Text(
                        text = if (countdown.isPast) "সমাপ্ত" else "আসন্ন • UPCOMING",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AccessTime,
                        contentDescription = null,
                        tint = SkyHighlight,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = countdown.formattedDate,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = Color.White
                    )
                }
            }

            Column(modifier = Modifier.padding(11.dp)) {
                Text(
                    text = bilingualText(countdown.exam.title),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = AcademicNavy
                )
                if (countdown.exam.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = bilingualText(countdown.exam.description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!countdown.isPast) {
                    Spacer(modifier = Modifier.height(9.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        CountdownBox(
                            value = countdown.daysRemaining.toString(),
                            label = "DAYS",
                            accent = AcademicNavy,
                            modifier = Modifier.weight(1f)
                        )
                        CountdownBox(
                            value = countdown.hoursRemaining.toString().padStart(2, '0'),
                            label = "HOURS",
                            accent = AcademicTealDeep,
                            modifier = Modifier.weight(1f)
                        )
                        CountdownBox(
                            value = countdown.minutesRemaining.toString().padStart(2, '0'),
                            label = "MINS",
                            accent = PracticalIndigo,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CountdownBox(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = CardSurfaceTinted,
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

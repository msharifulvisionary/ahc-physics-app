package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.graphics.Bitmap
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AcademicYear
import com.example.domain.model.StudentProfile
import com.example.domain.model.StudyTargetPlan
import com.example.domain.model.SuggestedTopicItem
import com.example.domain.model.TopicProgressStatus
import com.example.ui.components.MoreModuleTopBar
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicNavyMid
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.AmberWarmTint
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceTinted
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.SkyHighlight
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCanvas
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessEmeraldTint
import com.example.ui.viewmodel.StudentPortalUiState
import kotlin.math.roundToInt

@Composable
fun StudentPortalScreen(
    uiState: StudentPortalUiState,
    defaultYear: AcademicYear,
    defaultSession: String,
    onBack: () -> Unit,
    onClearAuthError: () -> Unit,
    onClearStatusMessage: () -> Unit,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, AcademicYear, String, String, String, String, String) -> Unit,
    onLogout: () -> Unit,
    onUpdateProfile: (String, String, AcademicYear, String, String) -> Unit,
    onSetTopicStatus: (String, String, Int, Int, TopicProgressStatus) -> Unit,
    onBulkSetChapterCompleted: (String, Int, List<String>, Boolean) -> Unit,
    onSaveChapterNote: (String, String) -> Unit,
    onSaveTarget: (StudyTargetPlan) -> Unit,
    onSyncPortal: () -> Unit,
    onUploadCroppedAvatar: (Bitmap) -> Unit = {},
    onUpdateAvatarUrl: (String) -> Unit = {},
    onSaveCloudinaryConfig: (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Dashboard, 1 = Syllabus, 2 = Target, 3 = Settings/Profile
    var focusedSubjectId by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(uiState.portalStatusMessage) {
        if (!uiState.portalStatusMessage.isNullOrBlank()) {
            kotlinx.coroutines.delay(3500L)
            onClearStatusMessage()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateCanvas)
    ) {
        MoreModuleTopBar(
            titleEn = "Student Portal",
            titleBn = if (uiState.isLoggedIn) {
                "প্রোফাইল, সিলেবাস ট্র্যাকার ও ড্যাশবোর্ড"
            } else {
                "স্টুডেন্ট লগইন ও রেজিস্ট্রেশন"
            },
            onBack = onBack,
            actions = {
                if (uiState.isLoggedIn) {
                    IconButton(
                        onClick = onSyncPortal,
                        modifier = Modifier.testTag("portal_sync_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Sync syllabus & progress",
                            tint = Color.White
                        )
                    }
                }
            }
        )

        if (!uiState.portalStatusMessage.isNullOrBlank()) {
            Surface(
                color = SuccessEmeraldTint,
                border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = uiState.portalStatusMessage,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp
                    ),
                    color = SuccessEmerald,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        val profile = uiState.profile
        if (!uiState.isLoggedIn || profile == null) {
            StudentPortalAuthSection(
                defaultYear = defaultYear,
                defaultSession = defaultSession,
                isLoading = uiState.isAuthLoading,
                errorMessage = uiState.authErrorMessage,
                onClearError = onClearAuthError,
                onLogin = onLogin,
                onRegister = onRegister
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 840.dp)
                        .testTag("portal_dashboard_lazy_column"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Virtual Student ID Banner
                    item {
                        StudentVirtualIdHeaderCard(
                            profile = profile,
                            overallPercent = uiState.analytics.overallPercent,
                            hasPendingSync = uiState.hasPendingSync,
                            isSyncing = uiState.isPortalSyncing,
                            onEditProfile = { selectedTab = 3 }
                        )
                    }

                    // 4 Portal Section Tabs: Dashboard, Syllabus, Target, Settings/Profile
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CardSurface,
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                PortalSectionTabPill(
                                    icon = Icons.Rounded.Dashboard,
                                    label = "ড্যাশবোর্ড",
                                    selected = selectedTab == 0,
                                    onClick = { selectedTab = 0 },
                                    testTag = "portal_tab_dashboard",
                                    modifier = Modifier.weight(1f)
                                )
                                PortalSectionTabPill(
                                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                                    label = "সিলেবাস",
                                    selected = selectedTab == 1,
                                    onClick = { selectedTab = 1 },
                                    testTag = "portal_tab_syllabus",
                                    modifier = Modifier.weight(1f)
                                )
                                PortalSectionTabPill(
                                    icon = Icons.Rounded.Flag,
                                    label = "টার্গেট",
                                    selected = selectedTab == 2,
                                    onClick = { selectedTab = 2 },
                                    testTag = "portal_tab_target",
                                    modifier = Modifier.weight(1f)
                                )
                                PortalSectionTabPill(
                                    icon = Icons.Rounded.Settings,
                                    label = "সেটিংস",
                                    selected = selectedTab == 3,
                                    onClick = { selectedTab = 3 },
                                    testTag = "portal_tab_settings",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    when (selectedTab) {
                        0 -> {
                            item {
                                SyllabusDonutProgressCard(analytics = uiState.analytics)
                            }
                            item {
                                ExamCountdownPaceCard(
                                    analytics = uiState.analytics,
                                    examTitle = uiState.targetPlan.targetExamTitle,
                                    examDateIso = uiState.targetPlan.targetExamDateIso,
                                    onOpenPlanner = { selectedTab = 2 }
                                )
                            }
                            item {
                                TodayFocusChecklistCard(
                                    suggestions = uiState.analytics.nextSuggestedTopics,
                                    todayCompleted = uiState.analytics.todayCompletedCount,
                                    dailyGoal = uiState.analytics.dailyGoal,
                                    onToggleSuggestedTopic = { item ->
                                        onSetTopicStatus(
                                            item.topicKey,
                                            item.subjectId,
                                            item.chapterIndex,
                                            item.topicIndex,
                                            TopicProgressStatus.COMPLETED
                                        )
                                    },
                                    onOpenAllSyllabus = { selectedTab = 1 }
                                )
                            }
                            item {
                                WeeklyActivityBarChartCard(analytics = uiState.analytics)
                            }
                            item {
                                SubjectProgressBarListCard(
                                    summaries = uiState.analytics.subjectSummaries,
                                    onSelectSubject = { subjId ->
                                        focusedSubjectId = subjId
                                        selectedTab = 1
                                    }
                                )
                            }
                        }
                        1 -> {
                            item {
                                StudentSyllabusTrackerContent(
                                    subjectSummaries = uiState.analytics.subjectSummaries,
                                    focusedSubjectId = focusedSubjectId,
                                    onSetTopicStatus = onSetTopicStatus,
                                    onBulkSetChapterCompleted = onBulkSetChapterCompleted,
                                    onSaveChapterNote = onSaveChapterNote,
                                    onSyncSyllabus = onSyncPortal
                                )
                            }
                        }
                        2 -> {
                            item {
                                StudentTargetAndProfileContent(
                                    profile = profile,
                                    targetPlan = uiState.targetPlan,
                                    upcomingExams = uiState.upcomingExams,
                                    onSaveTarget = onSaveTarget,
                                    onUpdateProfile = onUpdateProfile,
                                    onLogout = onLogout
                                )
                            }
                        }
                        else -> {
                            item {
                                StudentPortalProfileSettingsTab(
                                    profile = profile,
                                    cloudinaryConfig = uiState.cloudinaryConfig,
                                    isAvatarUploading = uiState.isAvatarUploading,
                                    onUploadCroppedAvatar = onUploadCroppedAvatar,
                                    onUpdateAvatarUrl = onUpdateAvatarUrl,
                                    onSaveCloudinaryConfig = onSaveCloudinaryConfig,
                                    onUpdateProfile = onUpdateProfile,
                                    onLogout = onLogout
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentVirtualIdHeaderCard(
    profile: StudentProfile,
    overallPercent: Float,
    hasPendingSync: Boolean,
    isSyncing: Boolean,
    onEditProfile: () -> Unit
) {
    val initials = profile.fullName
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "ST" }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = AcademicNavy,
        border = BorderStroke(1.dp, SkyHighlight.copy(alpha = 0.28f)),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("portal_student_id_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(NavyAbyss, AcademicNavy, AcademicNavyMid)
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = AcademicTeal.copy(alpha = 0.26f),
                    border = BorderStroke(1.5.dp, SkyHighlight.copy(alpha = 0.55f)),
                    modifier = Modifier.size(52.dp)
                ) {
                    if (profile.avatarUrl.isNotBlank()) {
                        AsyncImage(
                            model = profile.avatarUrl,
                            contentDescription = profile.fullName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = FrauncesFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = Color.White
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.fullName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.5.sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "রোল: ${profile.rollNumber} • রেজিঃ ${profile.registrationNumber}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 12.sp
                        ),
                        color = SkyHighlight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${profile.academicYear.labelBn} • সেশন ${profile.academicSession}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 11.5.sp
                        ),
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                Surface(
                    onClick = onEditProfile,
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.24f)),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${(overallPercent * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = FrauncesFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = when {
                                isSyncing -> "সিঙ্ক হচ্ছে"
                                hasPendingSync -> "অপেক্ষমান"
                                profile.isCloudSynced -> "সিঙ্কড"
                                else -> "অফলাইন"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 10.sp
                            ),
                            color = SkyHighlight
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PortalSectionTabPill(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) AcademicNavy else Color.Transparent,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else InkMuted,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                ),
                color = if (selected) Color.White else InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TodayFocusChecklistCard(
    suggestions: List<SuggestedTopicItem>,
    todayCompleted: Int,
    dailyGoal: Int,
    onToggleSuggestedTopic: (SuggestedTopicItem) -> Unit,
    onOpenAllSyllabus: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("portal_today_focus_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SuccessEmeraldTint,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.TaskAlt,
                            contentDescription = "Today's focus",
                            tint = SuccessEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "আজকের টার্গেট টপিক",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        ),
                        color = AcademicNavy
                    )
                    Text(
                        text = "আজকের অগ্রগতি: $todayCompleted/$dailyGoal টপিক সম্পন্ন",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 11.5.sp
                        ),
                        color = InkMuted
                    )
                }
                Surface(
                    onClick = onOpenAllSyllabus,
                    shape = RoundedCornerShape(50),
                    color = AcademicTealTint,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = "সব দেখুন",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = AcademicTealDeep,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (suggestions.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardSurfaceTinted,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = SuccessEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "এই মুহূর্তে কোনো বাকি টপিক নেই অথবা সিলেবাস সিঙ্ক করুন।",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                            color = InkPrimary
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    suggestions.forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CardSurfaceTinted,
                            border = BorderStroke(0.8.dp, SlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(end = 10.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = false,
                                    onCheckedChange = { onToggleSuggestedTopic(item) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = SuccessEmerald,
                                        uncheckedColor = AcademicTealDeep
                                    ),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.topicTitle,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        ),
                                        color = AcademicNavy,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${item.subjectName} • ${item.chapterTitle}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontSize = 11.sp
                                        ),
                                        color = InkMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (item.status == TopicProgressStatus.REVIEW) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = AmberWarmTint
                                    ) {
                                        Text(
                                            text = "রিভিশন",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = AnekBanglaFont,
                                                fontSize = 10.sp
                                            ),
                                            color = AmberWarm,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

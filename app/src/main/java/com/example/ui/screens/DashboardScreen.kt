package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import com.example.ui.components.AcademicDialogActionRow
import com.example.ui.components.AcademicStyledDialog
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessEmeraldTint
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import com.example.BuildConfig
import com.example.R
import com.example.data.remote.AppEndpoints
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.AcademicYear
import com.example.domain.model.BoguraWeatherInfo
import com.example.domain.model.ClassRoutine
import com.example.domain.model.HeroSlide
import com.example.domain.model.HolidayScheduleLogic
import com.example.domain.model.Notice
import com.example.domain.model.ScrollingUpdate
import com.example.domain.model.StudentProfile
import com.example.domain.model.StudyNote
import com.example.domain.model.SyncStatus
import com.example.domain.model.WeatherConditionKind
import com.example.ui.components.AcademicCalendarCard
import com.example.ui.components.BilingualSectionHeader
import com.example.ui.components.CampusAndLocationCard
import com.example.ui.components.ContactUsCard
import com.example.ui.components.DailyScienceQuoteCard
import com.example.ui.components.EmptyAcademicStateCard
import com.example.ui.components.ExamCountdownCard
import com.example.ui.components.FullScreenImageViewerDialog
import com.example.ui.components.LeadershipSectionCard
import com.example.ui.components.MidnightHeaderBanner
import com.example.ui.components.NoticeListCard
import com.example.ui.components.RoutineClassCard
import com.example.ui.components.SetupRequiredCard
import com.example.ui.components.SyncStatusChip
import com.example.ui.components.TeacherClassDetailDialog
import com.example.ui.components.UsefulLinksCard
import com.example.ui.theme.AcademicCyan
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.AmberWarmTint
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceTinted
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.PracticalIndigo
import com.example.ui.theme.SkyHighlight
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCanvas
import com.example.ui.theme.UrgentCrimson
import com.example.ui.theme.UrgentCrimsonTint
import com.example.ui.theme.bilingualText
import com.example.ui.viewmodel.AppUiState
import com.example.util.ExternalLinks
import kotlinx.coroutines.delay
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    uiState: AppUiState,
    onSyncNow: () -> Unit,
    onPreviewHomeYear: (AcademicYear) -> Unit,
    onSaveDefaultYear: (AcademicYear) -> Unit,
    onNavigateRoutine: () -> Unit,
    onNavigateNotices: () -> Unit,
    onNavigateNoticeDetail: (Notice) -> Unit,
    onNavigateExam: () -> Unit,
    onNavigateMore: () -> Unit,
    onNavigateSettings: () -> Unit,
    onOpenInAppLink: (String, String) -> Unit,
    modifier: Modifier = Modifier,
    onNavigateMaterials: () -> Unit = {},
    onNavigateTeachers: () -> Unit = {},
    onNavigateStaff: () -> Unit = {},
    onCalendarMonthChanged: (Int, Int) -> Unit = { _, _ -> },
    onRefreshWeather: () -> Unit = {},
    onOpenVideoLink: (String, String) -> Unit = onOpenInAppLink,
    onNavigateSearch: () -> Unit = {},
    studentProfile: StudentProfile? = null,
    studentOverallPercent: Float = 0f,
    onNavigateStudentPortal: () -> Unit = {}
) {
    val context = LocalContext.current
    val todayDate = LocalDate.now()
    val todayList = uiState.todayHighlight.orderedToday
    var selectedRoutineDetail by remember { mutableStateOf<Pair<ClassRoutine, Int>?>(null) }
    var previewSlideImage by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showUpdatesDialog by remember { mutableStateOf(false) }

    selectedRoutineDetail?.let { (routine, periodNo) ->
        TeacherClassDetailDialog(
            routine = routine,
            periodNumber = periodNo,
            onDismiss = { selectedRoutineDetail = null }
        )
    }

    previewSlideImage?.let { (url, title) ->
        FullScreenImageViewerDialog(
            imageUrl = url,
            title = title,
            onDismiss = { previewSlideImage = null },
            onDownload = {
                ExternalLinks.downloadFileUserInitiated(
                    context = context,
                    rawUrl = url,
                    title = title.ifBlank { "ahc_slide" },
                    mimeType = "image/jpeg"
                )
            }
        )
    }

    if (showUpdatesDialog && uiState.scrollingUpdates.isNotEmpty()) {
        ScrollingUpdatesDialog(
            updates = uiState.scrollingUpdates,
            onDismiss = { showUpdatesDialog = false },
            onOpenLink = { url, title ->
                showUpdatesDialog = false
                onOpenInAppLink(url, title)
            }
        )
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
                .testTag("dashboard_lazy_column"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Clean & Compact Top Header
            item {
                MidnightHeaderBanner(
                    titleEn = stringResource(R.string.app_name),
                    titleBn = "পদার্থবিজ্ঞান বিভাগ • সরকারি আজিজুল হক কলেজ",
                    showLogo = true,
                    trailing = {
                        SyncStatusChip(
                            metadata = uiState.syncMetadata,
                            isSyncing = uiState.isSyncing,
                            onClick = onSyncNow,
                            onDarkBanner = true
                        )
                    }
                )
            }

            // 1b. Quick Universal Search Bar
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, SlateBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateSearch() }
                        .testTag("dashboard_quick_search_bar")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = AcademicTealDeep,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "নোটিশ, শিক্ষক, রুটিন, প্রশ্নপত্র বা বই খুঁজুন...",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 12.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 1c. Compact Student Portal Quick Access Banner
            item {
                val pct = (studentOverallPercent * 100f).roundToInt()
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, AcademicTeal.copy(alpha = 0.35f)),
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable { onNavigateStudentPortal() }
                        .testTag("dashboard_student_portal_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = AcademicTealTint,
                            border = if (!studentProfile?.avatarUrl.isNullOrBlank()) {
                                BorderStroke(1.2.dp, AcademicTeal)
                            } else {
                                null
                            },
                            modifier = Modifier.size(38.dp)
                        ) {
                            val avatarUrl = studentProfile?.avatarUrl.orEmpty()
                            if (avatarUrl.isNotBlank()) {
                                AsyncImage(
                                    model = avatarUrl,
                                    contentDescription = studentProfile?.fullName ?: "Student profile photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            } else {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountCircle,
                                        contentDescription = "Student Portal",
                                        tint = AcademicTealDeep,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (studentProfile != null) {
                                    studentProfile.fullName
                                } else {
                                    "স্টুডেন্ট পোর্টাল ও সিলেবাস ট্র্যাকার"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                ),
                                color = AcademicNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (studentProfile != null) {
                                    "রোল: ${studentProfile.rollNumber} • ${studentProfile.academicYear.labelBn} • সিলেবাস সম্পন্ন: $pct%"
                                } else {
                                    "লগইন বা রেজিস্ট্রেশন করে নিজের সিলেবাস ও টার্গেট ট্র্যাক করুন"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 11.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = AcademicNavy
                        ) {
                            Text(
                                text = if (studentProfile != null) "ড্যাশবোর্ড" else "প্রবেশ করুন",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // 2. Live Updates Ticker ("আপডেট" strip matching website Marquee)
            if (uiState.scrollingUpdates.isNotEmpty()) {
                item {
                    ScrollingUpdatesTickerStrip(
                        updates = uiState.scrollingUpdates,
                        durationSeconds = uiState.marqueeDurationSeconds,
                        onClick = { showUpdatesDialog = true }
                    )
                }
            }

            // 3. Sliding Hero Image Gallery ("২/৯" counter, caption, dots & 6s progress bar)
            item {
                if (uiState.heroSlides.isNotEmpty()) {
                    HeroImageSliderCard(
                        slides = uiState.heroSlides,
                        onSlideClick = { slide ->
                            if (slide.videoUrl.isNotBlank()) {
                                val resolved = resolveWebsiteOrHttpLink(slide.videoUrl)
                                onOpenVideoLink(resolved, slide.title.ifBlank { "ভিডিও" })
                            } else {
                                previewSlideImage = slide.imageUrl to slide.title.ifBlank { "গ্যালারি ছবি" }
                            }
                        }
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CardSurface,
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.dp, Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_campus_banner),
                            contentDescription = stringResource(R.string.cd_campus_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        )
                    }
                }
            }

            // 4. Unified "আজকের সারসংক্ষেপ + আজকের ক্লাস + বগুড়া আবহাওয়া" Card
            item {
                HomeHeroSummaryCard(
                    todayDate = todayDate,
                    activeYear = uiState.homeActiveYear,
                    savedDefaultYear = uiState.preferences.academicYear,
                    todayHolidayStatus = uiState.todayHolidayStatus,
                    todayClasses = todayList,
                    currentClassId = uiState.todayHighlight.currentClass?.id,
                    nextClassId = uiState.todayHighlight.nextClass?.id,
                    showTeacherAndRoom = uiState.preferences.showTeacherAndRoom,
                    weather = uiState.boguraWeather,
                    onSelectYear = onPreviewHomeYear,
                    onSaveDefaultYear = { onSaveDefaultYear(uiState.homeActiveYear) },
                    onNavigateRoutine = onNavigateRoutine,
                    onSelectClass = { routine, periodNo ->
                        selectedRoutineDetail = routine to periodNo
                    },
                    onRefreshWeather = onRefreshWeather
                )
            }

            // Honest Backend Setup / Sync Notice (only shown if unconfigured or error)
            if (!uiState.isBackendConfigured) {
                item {
                    SetupRequiredCard(
                        onOpenWebsite = { onOpenInAppLink(AppEndpoints.WEBSITE_BASE_URL, "AHC Physics Portal") },
                        onOpenSettings = onNavigateSettings
                    )
                }
            } else if (uiState.syncMetadata.lastStatus == SyncStatus.ERROR ||
                uiState.syncMetadata.lastStatus == SyncStatus.OFFLINE
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = UrgentCrimsonTint,
                        border = BorderStroke(1.dp, UrgentCrimson.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = uiState.syncMetadata.lastMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = UrgentCrimson,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            // 5. Vibrant 4-Tile Quick Access Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    QuickModuleTile(
                        icon = Icons.Rounded.CalendarMonth,
                        titleEn = "Routine",
                        titleBn = "রুটিন",
                        accentColor = AcademicNavy,
                        onClick = onNavigateRoutine,
                        testTag = "quick_routine_tile",
                        modifier = Modifier.weight(1f)
                    )
                    QuickModuleTile(
                        icon = Icons.Rounded.Campaign,
                        titleEn = "Notices",
                        titleBn = "নোটিশ",
                        accentColor = AcademicTealDeep,
                        onClick = onNavigateNotices,
                        testTag = "quick_notices_tile",
                        modifier = Modifier.weight(1f)
                    )
                    QuickModuleTile(
                        icon = Icons.AutoMirrored.Rounded.EventNote,
                        titleEn = "Exam",
                        titleBn = "পরীক্ষা",
                        accentColor = PracticalIndigo,
                        onClick = onNavigateExam,
                        testTag = "quick_exam_tile",
                        modifier = Modifier.weight(1f)
                    )
                    QuickModuleTile(
                        icon = Icons.Rounded.GridView,
                        titleEn = "More",
                        titleBn = "আরও",
                        accentColor = AcademicCyan,
                        onClick = onNavigateMore,
                        testTag = "quick_more_tile",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    CompactDirectoryPillButton(
                        icon = Icons.Rounded.Groups,
                        label = "শিক্ষক তালিকা",
                        subtitle = "Teachers",
                        accentColor = SuccessEmerald,
                        tintBg = SuccessEmeraldTint,
                        onClick = onNavigateTeachers,
                        testTag = "home_teachers_button",
                        modifier = Modifier.weight(1f)
                    )
                    CompactDirectoryPillButton(
                        icon = Icons.Rounded.Badge,
                        label = "কর্মচারী তালিকা",
                        subtitle = "Staff",
                        accentColor = AmberWarm,
                        tintBg = Color(0xFFFFF7ED),
                        onClick = onNavigateStaff,
                        testTag = "home_staff_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 6. Upcoming Exam Countdown
            item {
                BilingualSectionHeader(
                    titleEn = "Upcoming Exam",
                    titleBn = "আসন্ন পরীক্ষা",
                    actionLabel = "পরীক্ষা",
                    onActionClick = onNavigateExam
                )
            }

            item {
                val countdown = uiState.upcomingExamCountdown
                if (countdown != null) {
                    ExamCountdownCard(
                        countdown = countdown,
                        onClick = onNavigateExam
                    )
                } else {
                    EmptyAcademicStateCard(
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        titleEn = "No Upcoming Exam",
                        titleBn = "আসন্ন পরীক্ষার তারিখ নেই",
                        actionLabel = "পরীক্ষার সূচি",
                        onActionClick = onNavigateExam
                    )
                }
            }

            // 6b. Academic Calendar (below Upcoming Exam, synced with Holidays, Exams & optional Google Calendar)
            item {
                AcademicCalendarCard(
                    dbHolidays = uiState.holidays,
                    googleHolidays = uiState.googleHolidays,
                    examGroups = uiState.examGroups,
                    examSubjects = uiState.examSubjects,
                    onMonthChanged = onCalendarMonthChanged,
                    todayDate = todayDate
                )
            }

            // 7. Latest Notices
            item {
                BilingualSectionHeader(
                    titleEn = "Latest Notices",
                    titleBn = "সর্বশেষ নোটিশ বোর্ড",
                    actionLabel = "সব নোটিশ",
                    onActionClick = onNavigateNotices
                )
            }

            if (uiState.notices.isEmpty()) {
                item {
                    EmptyAcademicStateCard(
                        icon = Icons.Rounded.Campaign,
                        titleEn = "No Published Notices",
                        titleBn = "কোনো প্রকাশিত নোটিশ নেই",
                        actionLabel = "নোটিশ পোর্টাল",
                        onActionClick = {
                            onOpenInAppLink(AppEndpoints.WEBSITE_NOTICES_URL, "AHC Notices")
                        }
                    )
                }
            } else {
                itemsIndexed(
                    items = uiState.notices.take(3),
                    key = { index, item -> "dash_notice_${index}_${item.id}" }
                ) { index, notice ->
                    NoticeListCard(
                        notice = notice,
                        indexNumber = index + 1,
                        onClick = { onNavigateNoticeDetail(notice) }
                    )
                }
            }

            // 7b. Compact Latest Study Notes Section
            item {
                BilingualSectionHeader(
                    titleEn = "Study Notes",
                    titleBn = "সর্বশেষ নোট ও ম্যাটেরিয়ালস",
                    actionLabel = "সব নোট",
                    onActionClick = onNavigateMaterials
                )
            }

            if (uiState.studyNotes.isEmpty()) {
                item {
                    EmptyAcademicStateCard(
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        titleEn = "No Study Notes Yet",
                        titleBn = "কোনো নোট যুক্ত হয়নি",
                        actionLabel = "নোটস পাতা",
                        onActionClick = onNavigateMaterials
                    )
                }
            } else {
                itemsIndexed(
                    items = uiState.studyNotes.take(2),
                    key = { index, item -> "dash_note_${index}_${item.id}" }
                ) { index, note ->
                    CompactHomeStudyNoteCard(
                        note = note,
                        indexNumber = index + 1,
                        onClick = onNavigateMaterials
                    )
                }
            }

            // 7c. Today's Science Quote (আজকের বিজ্ঞান উক্তি — calm inspiring pause after Study Notes)
            item(key = "home_daily_quote") {
                DailyScienceQuoteCard(
                    quotes = uiState.physicsQuotes
                )
            }

            // 7d. College Leadership & Welcome Messages (কলেজ নেতৃত্ব ও শুভেচ্ছা বার্তা)
            item(key = "home_leadership") {
                LeadershipSectionCard(
                    profiles = uiState.leadershipProfiles,
                    onOpenVideoLink = onOpenVideoLink
                )
            }

            // 7e. Campus & Location (ক্যাম্পাস ও অবস্থান)
            item(key = "home_campus_location") {
                CampusAndLocationCard(
                    locations = uiState.campusLocations,
                    onOpenInAppLink = onOpenInAppLink,
                    onPreviewImage = { url, title ->
                        previewSlideImage = url to title
                    }
                )
            }

            // 7f. Useful Links (প্রয়োজনীয় লিংক — static 6 portals)
            item(key = "home_useful_links") {
                UsefulLinksCard()
            }

            // 7g. Contact Us (আমাদের সাথে যোগাযোগ করুন — static 3 tabs)
            item(key = "home_contact_us") {
                ContactUsCard()
            }

            // 8. Styled Compact Midnight Navy Department Footer Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AcademicNavy,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_website_footer")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(NavyAbyss, AcademicNavy, AcademicTealDeep.copy(alpha = 0.9f))
                                )
                            )
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = Color.White.copy(alpha = 0.12f),
                                border = BorderStroke(0.8.dp, SkyHighlight.copy(alpha = 0.28f)),
                                modifier = Modifier.size(22.dp)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.img_ahc_logo),
                                    contentDescription = stringResource(R.string.cd_app_logo),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(7.dp))
                                )
                            }
                            Spacer(modifier = Modifier.width(9.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AHC Physics • পদার্থবিজ্ঞান বিভাগ",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "সরকারি আজিজুল হক কলেজ, বগুড়া",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 10.5.sp
                                    ),
                                    color = SkyHighlight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color.White.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "v${BuildConfig.VERSION_NAME}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontSize = 9.5.sp
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(9.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FooterQuickChip(
                                icon = Icons.Rounded.CalendarMonth,
                                label = "রুটিন",
                                onClick = onNavigateRoutine,
                                modifier = Modifier.weight(1f)
                            )
                            FooterQuickChip(
                                icon = Icons.Rounded.Campaign,
                                label = "নোটিশ",
                                onClick = onNavigateNotices,
                                modifier = Modifier.weight(1f)
                            )
                            FooterQuickChip(
                                icon = Icons.AutoMirrored.Rounded.MenuBook,
                                label = "নোটস",
                                onClick = onNavigateMaterials,
                                modifier = Modifier.weight(1f)
                            )
                            FooterQuickChip(
                                icon = Icons.Rounded.Settings,
                                label = "সেটিংস",
                                onClick = onNavigateSettings,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(9.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                        Spacer(modifier = Modifier.height(8.dp))

                        Surface(
                            onClick = { onOpenInAppLink(AppEndpoints.WEBSITE_BASE_URL, "AHC Physics Website") },
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(AcademicTeal.copy(alpha = 0.35f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Language,
                                        contentDescription = null,
                                        tint = SkyHighlight,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "ahcphysics.pro.bd",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp
                                        ),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "মূল ওয়েবসাইট • অ্যাপ থেকেই দেখুন",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 10.sp
                                        ),
                                        color = SkyHighlight
                                    )
                                }
                                IconButton(
                                    onClick = { ExternalLinks.openHttpsUrl(context, AppEndpoints.WEBSITE_BASE_URL) }
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = "Open in Browser",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun ScrollingUpdatesTickerStrip(
    updates: List<ScrollingUpdate>,
    durationSeconds: Int,
    onClick: () -> Unit
) {
    val combinedTicker = remember(updates) {
        updates.joinToString("     •     ") { it.text }
    }
    val velocityDp = remember(durationSeconds) {
        ((45f / durationSeconds.coerceAtLeast(10)) * 38f).coerceIn(22f, 75f).dp
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = CardSurface,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, AcademicTeal.copy(alpha = 0.24f)),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("home_updates_ticker")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = AcademicTealDeep
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "আপডেট",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        ),
                        color = Color.White
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(AcademicTeal)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = bilingualText(combinedTicker),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.5.sp
                ),
                color = AcademicNavy,
                maxLines = 1,
                modifier = Modifier
                    .weight(1f)
                    .basicMarquee(
                        iterations = Int.MAX_VALUE,
                        repeatDelayMillis = 300,
                        velocity = velocityDp
                    )
            )
        }
    }
}

@Composable
private fun HeroImageSliderCard(
    slides: List<HeroSlide>,
    onSlideClick: (HeroSlide) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { slides.size })
    val progress = remember { Animatable(0f) }

    LaunchedEffect(pagerState.currentPage, slides.size) {
        if (slides.size <= 1) {
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 6000, easing = LinearEasing)
        )
        val next = (pagerState.currentPage + 1) % slides.size
        pagerState.animateScrollToPage(next)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = NavyAbyss,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_hero_slider")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val slide = slides[page]
                val resolvedUrl = ExternalLinks.resolveMediaUrl(slide.imageUrl) ?: slide.imageUrl
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { onSlideClick(slide) }
                ) {
                    SubcomposeAsyncImage(
                        model = resolvedUrl,
                        contentDescription = slide.title.ifBlank { "Department Slide ${page + 1}" },
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        loading = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(NavyAbyss)
                            )
                        },
                        error = {
                            Image(
                                painter = painterResource(R.drawable.img_campus_banner),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    )

                    // Bottom readability scrim
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )

                    if (slide.videoUrl.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(alpha = 0.62f),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "ভিডিও",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White
                                )
                            }
                        }
                    }

                    if (slide.title.isNotBlank()) {
                        Text(
                            text = bilingualText(slide.title),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            ),
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 12.dp, end = 96.dp, bottom = 10.dp)
                        )
                    }
                }
            }

            // Top-right Bengali counter badge ("২/৯")
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.Black.copy(alpha = 0.58f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            ) {
                val counterText = AcademicScheduleLogic.toBengaliDigits(
                    "${pagerState.currentPage + 1}/${slides.size}"
                )
                Text(
                    text = counterText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            // Bottom-right indicator dots
            if (slides.size > 1) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 14.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val visibleDotCount = slides.size.coerceAtMost(10)
                    for (idx in 0 until visibleDotCount) {
                        val active = idx == (pagerState.currentPage % visibleDotCount)
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 22.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) AcademicTeal else Color.White.copy(alpha = 0.55f)
                                )
                        )
                    }
                }
            }

            // Bottom edge 6s progress bar
            if (slides.size > 1) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.5.dp)
                        .align(Alignment.BottomCenter)
                        .background(Color.Black.copy(alpha = 0.35f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress.value.coerceIn(0f, 1f))
                            .background(AcademicTeal)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeHeroSummaryCard(
    todayDate: LocalDate,
    activeYear: AcademicYear,
    savedDefaultYear: AcademicYear,
    todayHolidayStatus: com.example.domain.model.DayHolidayStatus,
    todayClasses: List<ClassRoutine>,
    currentClassId: String?,
    nextClassId: String?,
    showTeacherAndRoom: Boolean,
    weather: BoguraWeatherInfo,
    onSelectYear: (AcademicYear) -> Unit,
    onSaveDefaultYear: () -> Unit,
    onNavigateRoutine: () -> Unit,
    onSelectClass: (ClassRoutine, Int) -> Unit,
    onRefreshWeather: () -> Unit = {}
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, AcademicTeal.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_summary_weather_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Section: আজকের সারসংক্ষেপ + Date + Year Pill Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                AcademicTealTint.copy(alpha = 0.4f),
                                CardSurface
                            )
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "আজকের সারসংক্ষেপ",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            ),
                            color = AcademicTealDeep
                        )
                        Text(
                            text = AcademicScheduleLogic.dayOnlyBn(todayDate.dayOfWeek),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 18.sp
                            ),
                            color = AcademicNavy
                        )
                        Text(
                            text = AcademicScheduleLogic.formatBengaliFullDate(todayDate),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Normal,
                                fontSize = 11.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        onClick = onNavigateRoutine,
                        shape = RoundedCornerShape(10.dp),
                        color = AcademicTealTint,
                        border = BorderStroke(1.dp, AcademicTeal.copy(alpha = 0.3f)),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Box(
                            modifier = Modifier.padding(9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = "Open Routine",
                                tint = AcademicTealDeep,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(9.dp))

                // Compact Segmented Year Selector inside Summary Card
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AcademicTealTint.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, AcademicTeal.copy(alpha = 0.22f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AcademicYear.entries.forEach { year ->
                            val selected = year == activeYear
                            Surface(
                                onClick = { onSelectYear(year) },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) AcademicTealDeep else Color.Transparent,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_year_pill_${year.code}")
                            ) {
                                Text(
                                    text = year.labelBn,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        fontSize = 11.sp
                                    ),
                                    color = if (selected) Color.White else AcademicNavy,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                if (activeYear != savedDefaultYear) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ডিফল্ট বর্ষ: ${savedDefaultYear.labelBn}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            onClick = onSaveDefaultYear,
                            shape = RoundedCornerShape(10.dp),
                            color = AcademicTealTint,
                            border = BorderStroke(1.dp, AcademicTeal.copy(alpha = 0.35f)),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = "${activeYear.labelBn} ডিফল্ট সেভ করুন",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = AcademicTealDeep,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = AcademicTeal.copy(alpha = 0.18f))

            // Middle Section: আজকের ক্লাস + পূর্ণ রুটিন ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSurface)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = AcademicTealDeep,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "আজকের ক্লাস রুটিন • ${activeYear.labelBn}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = AcademicNavy
                        )
                    }

                    Surface(
                        onClick = onNavigateRoutine,
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Transparent,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "পূর্ণ রুটিন",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ),
                                color = AcademicTealDeep
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = AcademicTealDeep,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(7.dp))

                if (todayHolidayStatus.isClosedDay) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = UrgentCrimsonTint.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, UrgentCrimson.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_holiday_closed_banner")
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "আজ বিভাগীয় ক্লাস বন্ধ",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp
                                ),
                                color = UrgentCrimson
                            )
                            if (todayHolidayStatus.homeClosureReason.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = todayHolidayStatus.homeClosureReason,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.Normal,
                                        lineHeight = 16.sp
                                    ),
                                    color = AcademicNavy
                                )
                            }
                        }
                    }
                } else {
                    todayHolidayStatus.optionalHolidayNote?.let { note ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AmberWarmTint,
                            border = BorderStroke(1.dp, AmberWarm.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Normal
                                ),
                                color = AcademicNavy,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(7.dp))
                    }

                    if (todayClasses.isEmpty()) {
                        Text(
                            text = "আজ ${activeYear.labelBn}-এর কোনো নির্ধারিত ক্লাস নেই।",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Normal
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            todayClasses.take(4).forEachIndexed { idx, routine ->
                                val periodNo = idx + 1
                                val partialMatch = HolidayScheduleLogic.findOverlappingPartialHoliday(
                                    routine,
                                    todayHolidayStatus.partialHolidays
                                )
                                RoutineClassCard(
                                    routine = routine,
                                    isCurrent = routine.id == currentClassId,
                                    isNext = currentClassId == null && routine.id == nextClassId,
                                    showTeacherAndRoom = showTeacherAndRoom,
                                    periodNumber = periodNo,
                                    cancelledReason = partialMatch?.title,
                                    onClick = { onSelectClass(routine, periodNo) }
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = AcademicTeal.copy(alpha = 0.16f))

            // Bottom Section: বগুড়া আবহাওয়া (compact)
            BoguraWeatherStrip(
                weather = weather,
                onRefreshWeather = onRefreshWeather
            )
        }
    }
}

@Composable
private fun BoguraWeatherStrip(
    weather: BoguraWeatherInfo,
    onRefreshWeather: () -> Unit = {}
) {
    val meta = HolidayScheduleLogic.getWeatherMeta(weather.weatherCode)
    val weatherIcon = when (meta.kind) {
        WeatherConditionKind.SUNNY -> Icons.Rounded.WbSunny
        WeatherConditionKind.CLOUDY -> Icons.Rounded.Cloud
        WeatherConditionKind.RAINY -> Icons.Rounded.WaterDrop
    }
    val updatedLabel = remember(weather.updatedAtEpochMs) {
        if (weather.updatedAtEpochMs > 0L) {
            val formatted = java.time.Instant.ofEpochMilli(weather.updatedAtEpochMs)
                .atZone(java.time.ZoneId.systemDefault())
                .format(java.time.format.DateTimeFormatter.ofPattern("h:mm a", java.util.Locale.US))
            "আপডেট: ${AcademicScheduleLogic.toBengaliDigits(formatted)}"
        } else {
            "ট্যাপ করে আপডেট করুন"
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AcademicTealTint.copy(alpha = 0.58f))
            .clickable(onClick = onRefreshWeather)
            .padding(horizontal = 12.dp, vertical = 9.dp)
            .testTag("home_bogura_weather"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = AcademicTealDeep,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "বগুড়া আবহাওয়া",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    ),
                    color = AcademicNavy
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "• $updatedLabel",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontSize = 9.5.sp
                    ),
                    color = AcademicTealDeep,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("home_weather_updated_label")
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "আবহাওয়া রিফ্রেশ করুন",
                    tint = AcademicTealDeep,
                    modifier = Modifier.size(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = weatherIcon,
                    contentDescription = meta.labelBn,
                    tint = AcademicTealDeep,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    val tempStr = if (weather.hasData) {
                        "${AcademicScheduleLogic.toBengaliDigits(weather.temperatureC.roundToInt().toString())}°C"
                    } else {
                        "--°C"
                    }
                    Text(
                        text = tempStr,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp
                        ),
                        color = AcademicNavy
                    )
                    Text(
                        text = if (weather.hasData) meta.labelBn else "আবহাওয়া লোড হচ্ছে...",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Normal,
                            fontSize = 10.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            val windStr = if (weather.hasData) {
                "${AcademicScheduleLogic.toBengaliDigits(String.format(java.util.Locale.US, "%.1f", weather.windSpeedKmh))} কিমি/ঘ"
            } else {
                "-- কিমি/ঘ"
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Air,
                    contentDescription = "Wind speed",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = windStr,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.WbTwilight,
                    contentDescription = "Sunrise",
                    tint = AmberWarm,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (weather.hasData) HolidayScheduleLogic.formatSunTimeBn(weather.sunriseIso) else "--:--",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                    color = AcademicNavy
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.NightsStay,
                    contentDescription = "Sunset",
                    tint = UrgentCrimson,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (weather.hasData) HolidayScheduleLogic.formatSunTimeBn(weather.sunsetIso) else "--:--",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                    color = AcademicNavy
                )
            }
        }
    }
}

@Composable
private fun CompactDirectoryPillButton(
    icon: ImageVector,
    label: String,
    subtitle: String,
    accentColor: Color,
    tintBg: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(13.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
        shadowElevation = 1.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = tintBg,
                border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.22f)),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp
                    ),
                    color = AcademicNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Normal,
                        fontSize = 10.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun ScrollingUpdatesDialog(
    updates: List<ScrollingUpdate>,
    onDismiss: () -> Unit,
    onOpenLink: (String, String) -> Unit
) {
    AcademicStyledDialog(
        onDismissRequest = onDismiss,
        title = "সর্বশেষ আপডেটসমূহ",
        subtitle = "বিভাগীয় ঘোষণা ও জরুরি তথ্য",
        icon = Icons.Rounded.Campaign,
        footer = {
            AcademicDialogActionRow(
                primaryText = "বন্ধ করুন",
                primaryColor = AcademicNavy,
                onPrimaryClick = onDismiss
            )
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            updates.forEachIndexed { idx, item ->
                val hasLink = item.link.isNotBlank()
                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = CardSurfaceTinted,
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .let { m ->
                            if (hasLink) {
                                m.clickable {
                                    onOpenLink(resolveWebsiteOrHttpLink(item.link), "আপডেট")
                                }
                            } else m
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = AcademicTealTint,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = AcademicScheduleLogic.toBengaliDigits((idx + 1).toString()),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp
                                    ),
                                    color = AcademicTealDeep
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = bilingualText(item.text),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp
                            ),
                            color = AcademicNavy,
                            modifier = Modifier.weight(1f)
                        )
                        if (hasLink) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "Open link",
                                tint = AcademicTealDeep,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun resolveWebsiteOrHttpLink(raw: String): String {
    val trimmed = raw.trim()
    return when {
        trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true) -> trimmed
        trimmed.startsWith("/") -> "${AppEndpoints.WEBSITE_BASE_URL}$trimmed"
        else -> "${AppEndpoints.WEBSITE_BASE_URL}/$trimmed"
    }
}

@Composable
private fun FooterQuickChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(9.dp),
        color = Color.White.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = SkyHighlight,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 10.sp
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickModuleTile(
    icon: ImageVector,
    titleEn: String,
    titleBn: String,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag),
        shape = RoundedCornerShape(13.dp),
        color = CardSurface,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 9.dp, horizontal = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = titleEn,
                    tint = Color.White,
                    modifier = Modifier.size(17.dp)
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = titleEn,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = FrauncesFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                ),
                color = AcademicNavy,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = titleBn,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 10.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CompactHomeStudyNoteCard(
    note: StudyNote,
    indexNumber: Int,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(13.dp),
        color = CardSurface,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_study_note_${note.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = AcademicTealTint,
                border = BorderStroke(1.dp, AcademicTeal.copy(alpha = 0.28f)),
                modifier = Modifier.size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = AcademicScheduleLogic.toBengaliDigits(indexNumber.toString()),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ),
                        color = AcademicTealDeep
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bilingualText(note.title),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp
                    ),
                    color = AcademicNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val isPdf = ExternalLinks.isPdfUrl(note.downloadLink)
                val isImage = !isPdf && ExternalLinks.isLikelyImageUrl(note.downloadLink)
                val typeLabel = when {
                    isImage -> "ছবি"
                    isPdf -> "পিডিএফ"
                    else -> "নোট"
                }
                val dateLabel = AcademicScheduleLogic.formatBengaliDate(note.date.ifBlank { note.createdAt })
                val metaText = listOf(typeLabel, dateLabel).filter { it.isNotBlank() }.joinToString(" • ")
                if (metaText.isNotBlank()) {
                    Text(
                        text = bilingualText(metaText),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Normal,
                            fontSize = 10.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Open Notes",
                tint = AcademicTealDeep,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}


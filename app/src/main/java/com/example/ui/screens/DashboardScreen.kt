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
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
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
import com.example.domain.model.SyncStatus
import com.example.domain.model.WeatherConditionKind
import com.example.ui.components.BilingualSectionHeader
import com.example.ui.components.EmptyAcademicStateCard
import com.example.ui.components.ExamCountdownCard
import com.example.ui.components.FullScreenImageViewerDialog
import com.example.ui.components.MidnightHeaderBanner
import com.example.ui.components.NoticeListCard
import com.example.ui.components.RoutineClassCard
import com.example.ui.components.SetupRequiredCard
import com.example.ui.components.SyncStatusChip
import com.example.ui.components.TeacherClassDetailDialog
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
    modifier: Modifier = Modifier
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
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                onOpenInAppLink(resolved, slide.title.ifBlank { "ভিডিও" })
                            } else {
                                previewSlideImage = slide.imageUrl to slide.title.ifBlank { "গ্যালারি ছবি" }
                            }
                        }
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = CardSurface,
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.5.dp, Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_campus_banner),
                            contentDescription = stringResource(R.string.cd_campus_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 10f)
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
                    }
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

            // 8. Styled Midnight Navy Department Footer Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = AcademicNavy,
                    shadowElevation = 4.dp,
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
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, SkyHighlight.copy(alpha = 0.35f)),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.img_ahc_logo),
                                    contentDescription = stringResource(R.string.cd_app_logo),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AHC Physics • পদার্থবিজ্ঞান বিভাগ",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = "সরকারি আজিজুল হক কলেজ, বগুড়া",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                                    color = SkyHighlight
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "v${BuildConfig.VERSION_NAME}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontSize = 10.sp
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                icon = Icons.Rounded.GridView,
                                label = "মডিউল",
                                onClick = onNavigateMore,
                                modifier = Modifier.weight(1f)
                            )
                            FooterQuickChip(
                                icon = Icons.Rounded.Settings,
                                label = "সেটিংস",
                                onClick = onNavigateSettings,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.16f))
                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            onClick = { onOpenInAppLink(AppEndpoints.WEBSITE_BASE_URL, "AHC Physics Website") },
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(AcademicTeal.copy(alpha = 0.35f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Language,
                                        contentDescription = null,
                                        tint = SkyHighlight,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "ahcphysics.pro.bd",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "মূল ওয়েবসাইট • অ্যাপ থেকেই দেখুন",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontSize = 11.sp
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
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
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
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, AcademicTeal.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("home_updates_ticker")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = AcademicTealDeep
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "আপডেট",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(AcademicTeal)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = bilingualText(combinedTicker),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.Medium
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
        shape = RoundedCornerShape(20.dp),
        color = NavyAbyss,
        shadowElevation = 5.dp,
        border = BorderStroke(1.5.dp, Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_hero_slider")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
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
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 14.dp, end = 110.dp, bottom = 14.dp)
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
    onSelectClass: (ClassRoutine, Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CardSurface,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, AcademicTeal.copy(alpha = 0.32f)),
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
                                AcademicTealTint.copy(alpha = 0.45f),
                                CardSurface
                            )
                        )
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "আজকের সারসংক্ষেপ",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold
                            ),
                            color = AcademicTealDeep
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = AcademicScheduleLogic.dayOnlyBn(todayDate.dayOfWeek),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp
                            ),
                            color = AcademicNavy
                        )
                        Text(
                            text = AcademicScheduleLogic.formatBengaliFullDate(todayDate),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = AnekBanglaFont
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        onClick = onNavigateRoutine,
                        shape = RoundedCornerShape(14.dp),
                        color = AcademicTealTint,
                        border = BorderStroke(1.dp, AcademicTeal.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = "Open Routine",
                                tint = AcademicTealDeep,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Segmented Year Selector inside Summary Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AcademicTealTint.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, AcademicTeal.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AcademicYear.entries.forEach { year ->
                            val selected = year == activeYear
                            Surface(
                                onClick = { onSelectYear(year) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) AcademicTealDeep else Color.Transparent,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_year_pill_${year.code}")
                            ) {
                                Text(
                                    text = year.labelBn,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                                    ),
                                    color = if (selected) Color.White else AcademicNavy,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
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

            // Middle Section: আজকের ক্লাস • ২য় বর্ষ + পূর্ণ রুটিন ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSurface)
                    .padding(16.dp)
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
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "আজকের ক্লাস • ${activeYear.labelBn}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold
                            ),
                            color = AcademicNavy
                        )
                    }

                    Surface(
                        onClick = onNavigateRoutine,
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Transparent,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "পূর্ণ রুটিন",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = AcademicTealDeep
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = AcademicTealDeep,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (todayHolidayStatus.isClosedDay) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = UrgentCrimsonTint.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, UrgentCrimson.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_holiday_closed_banner")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "আজ বিভাগীয় ক্লাস বন্ধ",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = UrgentCrimson
                            )
                            if (todayHolidayStatus.homeClosureReason.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = todayHolidayStatus.homeClosureReason,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = AnekBanglaFont,
                                        lineHeight = 21.sp
                                    ),
                                    color = AcademicNavy
                                )
                            }
                        }
                    }
                } else {
                    todayHolidayStatus.optionalHolidayNote?.let { note ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AmberWarmTint,
                            border = BorderStroke(1.dp, AmberWarm.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = AcademicNavy,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    if (todayClasses.isEmpty()) {
                        Text(
                            text = "আজ ${activeYear.labelBn}-এর কোনো নির্ধারিত ক্লাস নেই।",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AnekBanglaFont),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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

            HorizontalDivider(color = AcademicTeal.copy(alpha = 0.18f))

            // Bottom Section: বগুড়া আবহাওয়া (matching Screenshot 3)
            BoguraWeatherStrip(weather = weather)
        }
    }
}

@Composable
private fun BoguraWeatherStrip(weather: BoguraWeatherInfo) {
    val meta = HolidayScheduleLogic.getWeatherMeta(weather.weatherCode)
    val weatherIcon = when (meta.kind) {
        WeatherConditionKind.SUNNY -> Icons.Rounded.WbSunny
        WeatherConditionKind.CLOUDY -> Icons.Rounded.Cloud
        WeatherConditionKind.RAINY -> Icons.Rounded.WaterDrop
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AcademicTealTint.copy(alpha = 0.65f))
            .padding(horizontal = 16.dp, vertical = 14.dp)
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
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "বগুড়া আবহাওয়া",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Bold
                    ),
                    color = AcademicNavy
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = weatherIcon,
                    contentDescription = meta.labelBn,
                    tint = AcademicTealDeep,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    val tempStr = if (weather.hasData) {
                        "${AcademicScheduleLogic.toBengaliDigits(weather.temperatureC.roundToInt().toString())}°C"
                    } else {
                        "--°C"
                    }
                    Text(
                        text = tempStr,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        ),
                        color = AcademicNavy
                    )
                    Text(
                        text = if (weather.hasData) meta.labelBn else "আবহাওয়া লোড হচ্ছে...",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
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
private fun ScrollingUpdatesDialog(
    updates: List<ScrollingUpdate>,
    onDismiss: () -> Unit,
    onOpenLink: (String, String) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, SlateBorder),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AcademicTealDeep
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Campaign,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.padding(7.dp).size(18.dp)
                        )
                    }
                    Text(
                        text = "সর্বশেষ আপডেটসমূহ",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Bold
                        ),
                        color = AcademicNavy
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    updates.forEachIndexed { idx, item ->
                        val hasLink = item.link.isNotBlank()
                        Surface(
                            shape = RoundedCornerShape(14.dp),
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
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${AcademicScheduleLogic.toBengaliDigits((idx + 1).toString())}.",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = AcademicTealDeep
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = bilingualText(item.text),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AnekBanglaFont),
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
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = AcademicNavy),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "বন্ধ করুন",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = AnekBanglaFont)
                    )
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
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = SkyHighlight,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontSize = 11.sp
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
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = titleEn,
                    tint = Color.White,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = titleEn,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = FrauncesFont,
                    fontWeight = FontWeight.Bold
                ),
                color = AcademicNavy,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = titleBn,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

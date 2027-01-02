package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.domain.model.UpdateCheckResult
import com.example.ui.components.AppUpdateBannerOverlay
import com.example.ui.components.InAppAttachmentScreen
import com.example.ui.components.PdfPreviewScreen
import com.example.ui.screens.BloodSearchScreen
import com.example.ui.screens.BooksGalleryScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExamRoutineScreen
import com.example.ui.screens.MaterialsNotesScreen
import com.example.ui.screens.MoreMenuFloatingOverlay
import com.example.ui.screens.PracticalInfoScreen
import com.example.ui.screens.QuestionPapersScreen
import com.example.ui.screens.NewsDetailScreen
import com.example.ui.screens.NewsUpdatesScreen
import com.example.ui.screens.NoticeDetailScreen
import com.example.ui.screens.NoticesScreen
import com.example.ui.screens.OfflineDownloadsScreen
import com.example.ui.screens.PdfBooksScreen
import com.example.ui.screens.RoutineScreen
import com.example.ui.screens.SettingsScreen
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ripple
import com.example.ui.screens.StaffScreen
import com.example.ui.screens.StudentPortalScreen
import com.example.ui.screens.SubjectIndexScreen
import com.example.ui.screens.SyllabusScreen
import com.example.ui.screens.TeachersScreen
import com.example.ui.screens.UniversalSearchScreen
import com.example.ui.theme.AHCPhysicsTheme
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.SkyHighlight
import com.example.ui.theme.SlateCanvas
import com.example.ui.viewmodel.AppUiState
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.StudentPortalUiState
import com.example.ui.viewmodel.StudentPortalViewModel
import com.example.util.DeepLinkContract
import com.example.util.ExternalLinks
import kotlinx.coroutines.delay

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
    val isMoreTrigger: Boolean = false
)

private val bottomDestinations = listOf(
    NavDestination(
        route = DeepLinkContract.ROUTE_DASHBOARD,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_tab_home"
    ),
    NavDestination(
        route = DeepLinkContract.ROUTE_ROUTINE,
        labelRes = R.string.nav_routine,
        selectedIcon = Icons.Rounded.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_tab_routine"
    ),
    NavDestination(
        route = DeepLinkContract.ROUTE_NOTICES,
        labelRes = R.string.nav_notices,
        selectedIcon = Icons.Rounded.Campaign,
        unselectedIcon = Icons.Outlined.Campaign,
        testTag = "nav_tab_notices"
    ),
    NavDestination(
        route = DeepLinkContract.ROUTE_STUDENT_PORTAL,
        labelRes = R.string.nav_login,
        selectedIcon = Icons.Rounded.AccountCircle,
        unselectedIcon = Icons.Outlined.AccountCircle,
        testTag = "nav_tab_login"
    ),
    NavDestination(
        route = "more_menu",
        labelRes = R.string.nav_more,
        selectedIcon = Icons.Rounded.GridView,
        unselectedIcon = Icons.Outlined.GridView,
        testTag = "nav_tab_more",
        isMoreTrigger = true
    )
)

class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels {
        AppViewModel.factory(application as AHCPhysicsApplication)
    }

    private val studentPortalViewModel: StudentPortalViewModel by viewModels {
        StudentPortalViewModel.factory(application as AHCPhysicsApplication)
    }

    private val pendingDeepLinkRoute = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIncomingIntent(intent)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val portalUiState by studentPortalViewModel.uiState.collectAsStateWithLifecycle()
            val deepLink by pendingDeepLinkRoute

            AHCPhysicsTheme {
                var showBrandSplash by rememberSaveable { mutableStateOf(true) }
                LaunchedEffect(Unit) {
                    delay(120L)
                    showBrandSplash = false
                }
                Box(modifier = Modifier.fillMaxSize()) {
                    AHCPhysicsAppShell(
                        uiState = uiState,
                        portalUiState = portalUiState,
                        viewModel = viewModel,
                        studentPortalViewModel = studentPortalViewModel,
                        deepLinkRoute = deepLink,
                        onConsumeDeepLink = { pendingDeepLinkRoute.value = null }
                    )
                    AnimatedVisibility(
                        visible = showBrandSplash,
                        exit = fadeOut(animationSpec = tween(durationMillis = 140))
                    ) {
                        BrandSplashOverlay()
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val route = intent.getStringExtra(DeepLinkContract.EXTRA_ROUTE)
        if (!route.isNullOrBlank()) {
            pendingDeepLinkRoute.value = route
            intent.removeExtra(DeepLinkContract.EXTRA_ROUTE)
        }
        val widgetAction = intent.getStringExtra(DeepLinkContract.EXTRA_WIDGET_ACTION) ?: return
        intent.removeExtra(DeepLinkContract.EXTRA_WIDGET_ACTION)
        val url = intent.getStringExtra(DeepLinkContract.EXTRA_ACTION_URL).orEmpty()
        val title = intent.getStringExtra(DeepLinkContract.EXTRA_ACTION_TITLE).orEmpty()
        val body = intent.getStringExtra(DeepLinkContract.EXTRA_ACTION_BODY).orEmpty()
        when (widgetAction) {
            DeepLinkContract.WIDGET_ACTION_DOWNLOAD -> {
                ExternalLinks.downloadFileUserInitiated(
                    context = this,
                    rawUrl = url,
                    title = title
                )
            }
            DeepLinkContract.WIDGET_ACTION_SHARE -> {
                ExternalLinks.shareContent(
                    context = this,
                    title = title,
                    body = body,
                    url = url
                )
            }
            DeepLinkContract.WIDGET_ACTION_CALENDAR -> {
                ExternalLinks.addExamToCalendar(
                    context = this,
                    title = title,
                    dateIso = intent.getStringExtra(DeepLinkContract.EXTRA_ACTION_DATE).orEmpty(),
                    startTime = intent.getStringExtra(DeepLinkContract.EXTRA_ACTION_START_TIME).orEmpty(),
                    endTime = intent.getStringExtra(DeepLinkContract.EXTRA_ACTION_END_TIME).orEmpty(),
                    durationMinutes = intent.getIntExtra(DeepLinkContract.EXTRA_ACTION_DURATION_MIN, 180),
                    location = intent.getStringExtra(DeepLinkContract.EXTRA_ACTION_LOCATION).orEmpty(),
                    description = body
                )
            }
        }
    }
}

@Composable
private fun AHCPhysicsAppShell(
    uiState: AppUiState,
    portalUiState: StudentPortalUiState,
    viewModel: AppViewModel,
    studentPortalViewModel: StudentPortalViewModel,
    deepLinkRoute: String?,
    onConsumeDeepLink: () -> Unit
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    var moreSheetVisible by rememberSaveable { mutableStateOf(false) }
    var dismissedBannerVersion by rememberSaveable { mutableStateOf(0) }
    val pendingUpdate = uiState.updateCheckResult as? UpdateCheckResult.UpdateAvailable
    val hasUpdateBadge = pendingUpdate != null

    LaunchedEffect(uiState.lastSyncToastMessage) {
        uiState.lastSyncToastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToastMessage()
        }
    }

    LaunchedEffect(deepLinkRoute) {
        if (!deepLinkRoute.isNullOrBlank()) {
            moreSheetVisible = false
            navController.navigate(deepLinkRoute) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
            onConsumeDeepLink()
        }
    }

    val navigateToTab: (String) -> Unit = { route ->
        moreSheetVisible = false
        val startId = navController.graph.findStartDestination().id
        val isOnMoreChild = currentRoute in DeepLinkContract.moreChildRoutes
        if (currentRoute != route) {
            if (route == DeepLinkContract.ROUTE_DASHBOARD) {
                val popped = navController.popBackStack(
                    route = DeepLinkContract.ROUTE_DASHBOARD,
                    inclusive = false,
                    saveState = !isOnMoreChild
                )
                if (!popped) {
                    navController.navigate(route) {
                        popUpTo(startId) {
                            inclusive = false
                            saveState = false
                        }
                        launchSingleTop = true
                    }
                }
            } else {
                navController.navigate(route) {
                    popUpTo(startId) {
                        saveState = !isOnMoreChild
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    }

    val navigateToMoreModule: (String) -> Unit = { route ->
        moreSheetVisible = false
        if (currentRoute != route) {
            val startId = navController.graph.findStartDestination().id
            navController.navigate(route) {
                popUpTo(startId) {
                    inclusive = false
                    saveState = false
                }
                launchSingleTop = true
                restoreState = false
            }
        }
    }

    val openAttachmentViewer: (String, String) -> Unit = { url, title ->
        navController.navigate(DeepLinkContract.attachmentViewerRoute(url, title, isVideoHint = false))
    }

    val openVideoViewer: (String, String) -> Unit = { url, title ->
        navController.navigate(DeepLinkContract.attachmentViewerRoute(url, title, isVideoHint = true))
    }

    val isDetailOrViewer = currentRoute?.startsWith(DeepLinkContract.ROUTE_NOTICE_DETAIL_PREFIX) == true ||
        currentRoute?.startsWith(DeepLinkContract.ROUTE_NEWS_DETAIL_PREFIX) == true ||
        currentRoute?.startsWith(DeepLinkContract.ROUTE_PDF_VIEWER_BASE) == true ||
        currentRoute?.startsWith(DeepLinkContract.ROUTE_ATTACHMENT_VIEWER_BASE) == true
    val showChrome = !isDetailOrViewer

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = SlateCanvas,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = NavyAbyss,
                        border = BorderStroke(1.dp, SkyHighlight.copy(alpha = 0.28f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("app_snackbar_surface")
                    ) {
                        Text(
                            text = data.visuals.message,
                            color = Color.White,
                            fontFamily = com.example.ui.theme.AnekBanglaFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showChrome && !useRail) {
                    AhcFloatingBottomBar(
                        currentRoute = currentRoute,
                        moreSheetVisible = moreSheetVisible,
                        hasUpdateBadge = hasUpdateBadge,
                        studentAvatarUrl = portalUiState.profile?.avatarUrl.orEmpty(),
                        onSelectDestination = { dest ->
                            if (dest.isMoreTrigger) {
                                moreSheetVisible = !moreSheetVisible
                            } else {
                                navigateToTab(dest.route)
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && useRail) {
                    val railAvatarUrl = portalUiState.profile?.avatarUrl.orEmpty()
                    NavigationRail(
                        containerColor = NavyAbyss,
                        modifier = Modifier.statusBarsPadding()
                    ) {
                        bottomDestinations.forEach { dest ->
                            val selected = if (dest.isMoreTrigger) {
                                moreSheetVisible || (currentRoute in DeepLinkContract.moreChildRoutes)
                            } else {
                                !moreSheetVisible && currentRoute == dest.route
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (dest.isMoreTrigger) {
                                        moreSheetVisible = !moreSheetVisible
                                    } else {
                                        navigateToTab(dest.route)
                                    }
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = SkyHighlight,
                                    indicatorColor = AcademicTealDeep,
                                    unselectedIconColor = Color.White.copy(alpha = 0.72f),
                                    unselectedTextColor = Color.White.copy(alpha = 0.72f)
                                ),
                                icon = {
                                    Box(contentAlignment = Alignment.TopEnd) {
                                        if (dest.route == DeepLinkContract.ROUTE_STUDENT_PORTAL && railAvatarUrl.isNotBlank()) {
                                            coil.compose.AsyncImage(
                                                model = railAvatarUrl,
                                                contentDescription = stringResource(dest.labelRes),
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .border(
                                                        width = if (selected) 1.5.dp else 1.dp,
                                                        color = if (selected) SkyHighlight else Color.White.copy(alpha = 0.6f),
                                                        shape = CircleShape
                                                    )
                                            )
                                        } else {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes)
                                            )
                                        }
                                        if (hasUpdateBadge && dest.isMoreTrigger) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(AcademicTeal)
                                            )
                                        }
                                    }
                                },
                                label = { Text(stringResource(dest.labelRes), fontFamily = FrauncesFont) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = DeepLinkContract.ROUTE_DASHBOARD,
                        enterTransition = { fadeIn(animationSpec = tween(durationMillis = 110)) },
                        exitTransition = { fadeOut(animationSpec = tween(durationMillis = 80)) },
                        popEnterTransition = { fadeIn(animationSpec = tween(durationMillis = 110)) },
                        popExitTransition = { fadeOut(animationSpec = tween(durationMillis = 80)) }
                    ) {
                        composable(DeepLinkContract.ROUTE_DASHBOARD) {
                            LaunchedEffect(Unit) {
                                viewModel.refreshWeatherNow(force = false)
                            }
                            DashboardScreen(
                                uiState = uiState,
                                onSyncNow = viewModel::triggerManualSync,
                                onPreviewHomeYear = viewModel::previewHomeYear,
                                onSaveDefaultYear = { year -> viewModel.saveDefaultAcademicYear(year) },
                                onNavigateRoutine = { navigateToTab(DeepLinkContract.ROUTE_ROUTINE) },
                                onNavigateNotices = { navigateToTab(DeepLinkContract.ROUTE_NOTICES) },
                                onNavigateNoticeDetail = { notice ->
                                    navController.navigate(DeepLinkContract.noticeDetailRoute(notice.id))
                                },
                                onNavigateExam = { navigateToMoreModule(DeepLinkContract.ROUTE_EXAM) },
                                onNavigateMaterials = { navigateToMoreModule(DeepLinkContract.ROUTE_MATERIALS) },
                                onNavigateTeachers = { navigateToMoreModule(DeepLinkContract.ROUTE_TEACHERS) },
                                onNavigateStaff = { navigateToMoreModule(DeepLinkContract.ROUTE_STAFF) },
                                onCalendarMonthChanged = viewModel::loadGoogleHolidaysForMonth,
                                onRefreshWeather = { viewModel.refreshWeatherNow(force = true) },
                                onNavigateMore = { moreSheetVisible = true },
                                onNavigateSettings = { navigateToMoreModule(DeepLinkContract.ROUTE_SETTINGS) },
                                onOpenInAppLink = openAttachmentViewer,
                                onOpenVideoLink = openVideoViewer,
                                onNavigateSearch = { navigateToMoreModule(DeepLinkContract.ROUTE_SEARCH) },
                                studentProfile = portalUiState.profile,
                                studentOverallPercent = portalUiState.analytics.overallPercent,
                                onNavigateStudentPortal = { navigateToTab(DeepLinkContract.ROUTE_STUDENT_PORTAL) }
                            )
                        }
                        composable(DeepLinkContract.ROUTE_ROUTINE) {
                            RoutineScreen(
                                uiState = uiState,
                                onPreviewYear = viewModel::previewRoutineYear,
                                onSaveDefaultYear = { year -> viewModel.saveDefaultAcademicYear(year) },
                                onTogglePracticalSeparately = viewModel::setShowPracticalSeparately,
                                onToggleTeacherAndRoom = viewModel::setShowTeacherAndRoom,
                                onSelectDate = viewModel::selectDate,
                                onSelectDay = viewModel::selectDay,
                                onSyncNow = viewModel::triggerManualSync,
                                onOpenInAppLink = openAttachmentViewer
                            )
                        }
                        composable(DeepLinkContract.ROUTE_NOTICES) {
                            NoticesScreen(
                                uiState = uiState,
                                onNoticeClick = { notice ->
                                    navController.navigate(DeepLinkContract.noticeDetailRoute(notice.id))
                                },
                                onSyncNow = viewModel::triggerManualSync,
                                onOpenInAppLink = openAttachmentViewer
                            )
                        }
                        composable(
                            route = "${DeepLinkContract.ROUTE_NOTICE_DETAIL_PREFIX}{noticeId}",
                            arguments = listOf(navArgument("noticeId") { type = NavType.StringType })
                        ) { entry ->
                            val noticeId = Uri.decode(entry.arguments?.getString("noticeId").orEmpty())
                            val notice by viewModel.observeNoticeById(noticeId).collectAsState(initial = null)
                            NoticeDetailScreen(
                                notice = notice,
                                onBack = { navController.popBackStack() },
                                onOpenAttachment = openAttachmentViewer
                            )
                        }
                        composable(DeepLinkContract.ROUTE_SETTINGS) {
                            SettingsScreen(
                                uiState = uiState,
                                onSelectYear = viewModel::setAcademicYear,
                                onSelectSession = viewModel::setAcademicSession,
                                onTogglePracticalSeparately = viewModel::setShowPracticalSeparately,
                                onToggleTeacherAndRoom = viewModel::setShowTeacherAndRoom,
                                onToggleImportantOnly = viewModel::setImportantNoticesOnly,
                                onToggleAutoSync = viewModel::setAutoSyncEnabled,
                                onSelectSyncInterval = viewModel::setSyncIntervalHours,
                                onToggleCompactWidgets = viewModel::setCompactWidgetMode,
                                onSelectWidgetTheme = viewModel::setWidgetTheme,
                                onChangeWidgetOpacity = viewModel::setWidgetOpacity,
                                onToggleLiveClassNotification = viewModel::setLiveClassNotificationEnabled,
                                onToggleAutoExamMode = viewModel::setAutoExamModeEnabled,
                                onSelectWidgetThemeOverride = viewModel::setWidgetThemeOverride,
                                onSelectAppIcon = viewModel::setAppIconStyle,
                                onToggleNotifyUrgent = viewModel::setNotifyUrgentNotices,
                                onToggleNotifyGeneral = viewModel::setNotifyGeneralNotices,
                                onToggleNotifyExam = viewModel::setNotifyExamUpdates,
                                onToggleNotifyBlood = viewModel::setNotifyBloodRequests,
                                onSelectClassReminderMinutes = viewModel::setClassReminderMinutes,
                                onToggleExamReminder3h = viewModel::setExamReminder3hEnabled,
                                onToggleExamReminder1d = viewModel::setExamReminder1dEnabled,
                                onToggleAutoDnd = viewModel::setAutoDndEnabled,
                                onSelectAutoDndMode = viewModel::setAutoDndMode,
                                onClearAppCache = viewModel::clearAppCache,
                                onOpenOfflineDownloads = { navigateToMoreModule(DeepLinkContract.ROUTE_OFFLINE_DOWNLOADS) },
                                onExportBackup = viewModel::exportSettingsBackup,
                                onImportBackup = viewModel::importSettingsBackup,
                                onSyncNow = viewModel::triggerManualSync,
                                onPinWidget = viewModel::requestPinWidget,
                                onCheckUpdates = viewModel::checkForUpdates,
                                onToggleAutoUpdateCheck = viewModel::setAutoUpdateCheckEnabled,
                                onDownloadUpdate = viewModel::startUpdateDownload,
                                onCancelUpdateDownload = viewModel::cancelUpdateDownload,
                                onOpenUpdateDownloads = viewModel::openUpdateDownloadsFolder,
                                onDismissJustUpdated = viewModel::dismissJustUpdatedBanner
                            )
                        }

                        // 7 More Academic Module Destinations
                        composable(DeepLinkContract.ROUTE_EXAM) {
                            ExamRoutineScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onSyncNow = viewModel::triggerManualSync,
                                onOpenInAppLink = openAttachmentViewer
                            )
                        }
                        composable(DeepLinkContract.ROUTE_UPDATES) {
                            NewsUpdatesScreen(
                                uiState = uiState,
                                onNewsClick = { article ->
                                    navController.navigate(DeepLinkContract.newsDetailRoute(article.id))
                                },
                                onBack = { navController.popBackStack() },
                                onSyncNow = viewModel::triggerManualSync,
                                onOpenInAppLink = openAttachmentViewer
                            )
                        }
                        composable(
                            route = "${DeepLinkContract.ROUTE_NEWS_DETAIL_PREFIX}{newsId}",
                            arguments = listOf(navArgument("newsId") { type = NavType.StringType })
                        ) { entry ->
                            val newsId = Uri.decode(entry.arguments?.getString("newsId").orEmpty())
                            val article by viewModel.observeNewsById(newsId).collectAsState(initial = null)
                            NewsDetailScreen(
                                article = article,
                                onBack = { navController.popBackStack() },
                                onOpenInAppLink = openAttachmentViewer
                            )
                        }
                        composable(DeepLinkContract.ROUTE_MATERIALS) {
                            MaterialsNotesScreen(
                                uiState = uiState,
                                onOpenAttachment = openAttachmentViewer,
                                onBack = { navController.popBackStack() },
                                onSyncNow = viewModel::triggerManualSync
                            )
                        }
                        composable(DeepLinkContract.ROUTE_SYLLABUS) {
                            SyllabusScreen(
                                uiState = uiState,
                                onOpenAttachment = openAttachmentViewer,
                                onBack = { navController.popBackStack() },
                                onNavigateSubjectIndex = { navigateToMoreModule(DeepLinkContract.ROUTE_SUBJECT_INDEX) }
                            )
                        }
                        composable(DeepLinkContract.ROUTE_SUBJECT_INDEX) {
                            SubjectIndexScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onSyncNow = viewModel::triggerManualSync,
                                onOpenAttachment = openAttachmentViewer
                            )
                        }
                        composable(DeepLinkContract.ROUTE_BOOKS) {
                            BooksGalleryScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onSyncNow = viewModel::triggerManualSync,
                                onOpenInAppLink = openAttachmentViewer
                            )
                        }
                        composable(DeepLinkContract.ROUTE_PDF_BOOKS) {
                            PdfBooksScreen(
                                onOpenAttachment = openAttachmentViewer,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(DeepLinkContract.ROUTE_TEACHERS) {
                            TeachersScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onSyncNow = viewModel::triggerManualSync,
                                onOpenInAppLink = openAttachmentViewer
                            )
                        }
                        composable(DeepLinkContract.ROUTE_STAFF) {
                            StaffScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onSyncNow = viewModel::triggerManualSync,
                                onOpenInAppLink = openAttachmentViewer
                            )
                        }
                        composable(DeepLinkContract.ROUTE_PRACTICAL_INFO) {
                            PracticalInfoScreen(
                                onBack = { navController.popBackStack() },
                                onOpenAttachment = openAttachmentViewer
                            )
                        }
                        composable(DeepLinkContract.ROUTE_QUESTION_PAPERS) {
                            QuestionPapersScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onSyncNow = viewModel::triggerManualSync,
                                onOpenAttachment = openAttachmentViewer
                            )
                        }
                        composable(DeepLinkContract.ROUTE_BLOOD_SEARCH) {
                            BloodSearchScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onSyncNow = viewModel::triggerManualSync,
                                onOpenInAppLink = openAttachmentViewer
                            )
                        }
                        composable(DeepLinkContract.ROUTE_SEARCH) {
                            UniversalSearchScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onNavigateRoute = { route ->
                                    if (route in DeepLinkContract.moreChildRoutes) {
                                        navigateToMoreModule(route)
                                    } else {
                                        navigateToTab(route)
                                    }
                                },
                                onNavigateNotice = { notice ->
                                    navController.navigate(DeepLinkContract.noticeDetailRoute(notice.id))
                                }
                            )
                        }
                        composable(DeepLinkContract.ROUTE_OFFLINE_DOWNLOADS) {
                            OfflineDownloadsScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(DeepLinkContract.ROUTE_STUDENT_PORTAL) {
                            StudentPortalScreen(
                                uiState = portalUiState,
                                defaultYear = uiState.preferences.academicYear,
                                defaultSession = uiState.preferences.academicSession,
                                onBack = {
                                    if (!navController.popBackStack()) {
                                        navigateToTab(DeepLinkContract.ROUTE_DASHBOARD)
                                    }
                                },
                                onClearAuthError = studentPortalViewModel::clearAuthError,
                                onClearStatusMessage = studentPortalViewModel::clearPortalStatusMessage,
                                onLogin = studentPortalViewModel::loginStudent,
                                onRegister = studentPortalViewModel::registerStudent,
                                onLogout = studentPortalViewModel::logoutStudent,
                                onUpdateProfile = studentPortalViewModel::updateProfile,
                                onSetTopicStatus = studentPortalViewModel::setTopicStatus,
                                onBulkSetChapterCompleted = studentPortalViewModel::setChapterAllCompleted,
                                onSaveChapterNote = studentPortalViewModel::saveChapterNote,
                                onSaveTarget = studentPortalViewModel::updateStudyTarget,
                                onSyncPortal = studentPortalViewModel::syncPortalAndSyllabus,
                                onUploadCroppedAvatar = studentPortalViewModel::uploadCroppedAvatar,
                                onUpdateAvatarUrl = studentPortalViewModel::updateAvatarUrl,
                                onSaveCloudinaryConfig = studentPortalViewModel::saveCloudinaryConfig
                            )
                        }
                        composable(
                            route = DeepLinkContract.ROUTE_PDF_VIEWER_PATTERN,
                            arguments = listOf(
                                navArgument("url") { type = NavType.StringType; defaultValue = "" },
                                navArgument("title") { type = NavType.StringType; defaultValue = "PDF Document" }
                            )
                        ) { entry ->
                            val pdfUrl = Uri.decode(entry.arguments?.getString("url").orEmpty())
                            val title = Uri.decode(entry.arguments?.getString("title").orEmpty())
                            PdfPreviewScreen(
                                pdfUrl = pdfUrl,
                                title = title,
                                onBack = { navController.popBackStack() },
                                onDownload = {
                                    ExternalLinks.downloadFileUserInitiated(
                                        context = context,
                                        rawUrl = pdfUrl,
                                        title = title,
                                        mimeType = "application/pdf"
                                    )
                                },
                                onOpenExternal = {
                                    ExternalLinks.openHttpsUrl(context, pdfUrl)
                                }
                            )
                        }
                        composable(
                            route = DeepLinkContract.ROUTE_ATTACHMENT_VIEWER_PATTERN,
                            arguments = listOf(
                                navArgument("url") { type = NavType.StringType; defaultValue = "" },
                                navArgument("title") { type = NavType.StringType; defaultValue = "Document" },
                                navArgument("video") { type = NavType.BoolType; defaultValue = false }
                            )
                        ) { entry ->
                            val targetUrl = Uri.decode(entry.arguments?.getString("url").orEmpty())
                            val title = Uri.decode(entry.arguments?.getString("title").orEmpty())
                            val isVideoHint = entry.arguments?.getBoolean("video") ?: false
                            InAppAttachmentScreen(
                                url = targetUrl,
                                title = title,
                                isVideoHint = isVideoHint,
                                onBack = { navController.popBackStack() },
                                onDownload = {
                                    ExternalLinks.downloadFileUserInitiated(
                                        context = context,
                                        rawUrl = targetUrl,
                                        title = title
                                    )
                                },
                                onOpenExternal = {
                                    ExternalLinks.openHttpsUrl(context, targetUrl)
                                }
                            )
                        }
                    }

                    // Compact top update banner when a newer version is available outside Settings
                    val showUpdateBanner = pendingUpdate != null &&
                        showChrome &&
                        currentRoute != DeepLinkContract.ROUTE_SETTINGS &&
                        (pendingUpdate.forceUpdate || dismissedBannerVersion != pendingUpdate.latestVersionCode)
                    if (showUpdateBanner) {
                        AppUpdateBannerOverlay(
                            update = pendingUpdate,
                            onOpenSettings = { navigateToMoreModule(DeepLinkContract.ROUTE_SETTINGS) },
                            onDismiss = { dismissedBannerVersion = pendingUpdate.latestVersionCode },
                            modifier = Modifier.align(Alignment.TopCenter)
                        )
                    }

                    // Anchored Floating Popup for More menu
                    MoreMenuFloatingOverlay(
                        visible = moreSheetVisible,
                        activeRoute = currentRoute,
                        studentProfile = portalUiState.profile,
                        preferences = uiState.preferences,
                        examCount = uiState.examSubjects.size,
                        hasUpdateBadge = hasUpdateBadge,
                        onSelectRoute = { route ->
                            if (route == DeepLinkContract.ROUTE_STUDENT_PORTAL) {
                                navigateToTab(route)
                            } else {
                                navigateToMoreModule(route)
                            }
                        },
                        onDismiss = { moreSheetVisible = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun AhcFloatingBottomBar(
    currentRoute: String?,
    moreSheetVisible: Boolean,
    hasUpdateBadge: Boolean = false,
    studentAvatarUrl: String = "",
    onSelectDestination: (NavDestination) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(SlateCanvas)
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = NavyAbyss,
            border = BorderStroke(1.dp, SkyHighlight.copy(alpha = 0.16f)),
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF07162C), NavyAbyss, Color(0xFF0E2546))
                        )
                    )
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                bottomDestinations.forEach { dest ->
                    val selected = if (dest.isMoreTrigger) {
                        moreSheetVisible || (currentRoute in DeepLinkContract.moreChildRoutes)
                    } else {
                        !moreSheetVisible && currentRoute == dest.route
                    }
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) AcademicTeal.copy(alpha = 0.24f) else Color.Transparent,
                        animationSpec = tween(220),
                        label = "nav_pill_bg"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (selected) Color.White else Color.White.copy(alpha = 0.62f),
                        animationSpec = tween(220),
                        label = "nav_icon_tint"
                    )
                    val textTint by animateColorAsState(
                        targetValue = if (selected) SkyHighlight else Color.White.copy(alpha = 0.62f),
                        animationSpec = tween(220),
                        label = "nav_text_tint"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.08f else 0.96f,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.72f),
                        label = "nav_icon_scale"
                    )
                    val interactionSource = remember { MutableInteractionSource() }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(pillColor)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(color = SkyHighlight.copy(alpha = 0.35f)),
                                onClick = { onSelectDestination(dest) }
                            )
                            .padding(vertical = 5.dp, horizontal = 2.dp)
                            .testTag(dest.testTag),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Box(contentAlignment = Alignment.TopCenter) {
                                if (dest.route == DeepLinkContract.ROUTE_STUDENT_PORTAL && studentAvatarUrl.isNotBlank()) {
                                    coil.compose.AsyncImage(
                                        model = studentAvatarUrl,
                                        contentDescription = stringResource(dest.labelRes),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(21.dp)
                                            .scale(iconScale)
                                            .clip(CircleShape)
                                            .border(
                                                width = if (selected) 1.5.dp else 1.dp,
                                                color = if (selected) SkyHighlight else Color.White.copy(alpha = 0.55f),
                                                shape = CircleShape
                                            )
                                            .testTag("bottom_nav_student_avatar")
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                        tint = iconTint,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .scale(iconScale)
                                    )
                                }
                                if (dest.isMoreTrigger && currentRoute in DeepLinkContract.moreChildRoutes && !moreSheetVisible && !hasUpdateBadge) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(AcademicTeal)
                                    )
                                }
                                if (hasUpdateBadge && dest.isMoreTrigger) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(AcademicTeal)
                                            .testTag("settings_update_badge_dot")
                                    )
                                }
                            }
                            Text(
                                text = stringResource(dest.labelRes),
                                fontFamily = AnekBanglaFont,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = textTint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Box(
                                modifier = Modifier
                                    .width(if (selected) 16.dp else 0.dp)
                                    .height(2.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) AcademicTeal else Color.Transparent)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandSplashOverlay() {
    val scale = remember { Animatable(0.84f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(durationMillis = 360))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF07162C), NavyAbyss, AcademicNavy)
                )
            )
            .testTag("brand_splash_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .alpha(alpha.value)
                .scale(scale.value)
                .padding(horizontal = 28.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(15.dp),
                color = Color.White.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, SkyHighlight.copy(alpha = 0.35f)),
                shadowElevation = 6.dp,
                modifier = Modifier.size(52.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_ahc_logo_square),
                        contentDescription = stringResource(R.string.cd_app_logo),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(9.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "AHC Physics",
                fontFamily = FrauncesFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "পদার্থবিজ্ঞান বিভাগ",
                fontFamily = AnekBanglaFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                color = SkyHighlight
            )

            Text(
                text = "সরকারি আজিজুল হক কলেজ, বগুড়া",
                fontFamily = AnekBanglaFont,
                fontWeight = FontWeight.Normal,
                fontSize = 11.5.sp,
                color = Color.White.copy(alpha = 0.72f)
            )

            Spacer(modifier = Modifier.height(22.dp))

            LinearProgressIndicator(
                color = AcademicTeal,
                trackColor = Color.White.copy(alpha = 0.14f),
                modifier = Modifier
                    .width(96.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }
    }
}


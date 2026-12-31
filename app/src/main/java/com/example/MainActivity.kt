package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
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
import com.example.ui.components.InAppAttachmentScreen
import com.example.ui.components.PdfPreviewScreen
import com.example.ui.screens.BooksGalleryScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExamRoutineScreen
import com.example.ui.screens.MaterialsNotesScreen
import com.example.ui.screens.MoreMenuFloatingOverlay
import com.example.ui.screens.NewsDetailScreen
import com.example.ui.screens.NewsUpdatesScreen
import com.example.ui.screens.NoticeDetailScreen
import com.example.ui.screens.NoticesScreen
import com.example.ui.screens.PdfBooksScreen
import com.example.ui.screens.RoutineScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SubjectIndexScreen
import com.example.ui.screens.SyllabusScreen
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
        route = DeepLinkContract.ROUTE_SETTINGS,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_tab_settings"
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

    private val pendingDeepLinkRoute = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingDeepLinkRoute.value = intent?.getStringExtra(DeepLinkContract.EXTRA_ROUTE)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val deepLink by pendingDeepLinkRoute

            AHCPhysicsTheme {
                var showBrandSplash by rememberSaveable { mutableStateOf(true) }
                LaunchedEffect(Unit) {
                    delay(850L)
                    showBrandSplash = false
                }
                Box(modifier = Modifier.fillMaxSize()) {
                    AHCPhysicsAppShell(
                        uiState = uiState,
                        viewModel = viewModel,
                        deepLinkRoute = deepLink,
                        onConsumeDeepLink = { pendingDeepLinkRoute.value = null }
                    )
                    AnimatedVisibility(
                        visible = showBrandSplash,
                        exit = fadeOut(animationSpec = tween(durationMillis = 320))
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
        val route = intent.getStringExtra(DeepLinkContract.EXTRA_ROUTE)
        if (!route.isNullOrBlank()) {
            pendingDeepLinkRoute.value = route
        }
    }
}

@Composable
private fun AHCPhysicsAppShell(
    uiState: AppUiState,
    viewModel: AppViewModel,
    deepLinkRoute: String?,
    onConsumeDeepLink: () -> Unit
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    var moreSheetVisible by rememberSaveable { mutableStateOf(false) }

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
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navigateToMoreModule: (String) -> Unit = { route ->
        moreSheetVisible = false
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    val openAttachmentViewer: (String, String) -> Unit = { url, title ->
        navController.navigate(DeepLinkContract.attachmentViewerRoute(url, title))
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
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar(
                        containerColor = NavyAbyss,
                        tonalElevation = 0.dp,
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        bottomDestinations.forEach { dest ->
                            val selected = if (dest.isMoreTrigger) {
                                moreSheetVisible || (currentRoute in DeepLinkContract.moreChildRoutes)
                            } else {
                                !moreSheetVisible && currentRoute == dest.route
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (dest.isMoreTrigger) {
                                        moreSheetVisible = !moreSheetVisible
                                    } else {
                                        navigateToTab(dest.route)
                                    }
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = SkyHighlight,
                                    indicatorColor = AcademicTealDeep,
                                    unselectedIconColor = Color.White.copy(alpha = 0.7f),
                                    unselectedTextColor = Color.White.copy(alpha = 0.7f)
                                ),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                        modifier = Modifier.size(21.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        fontFamily = FrauncesFont,
                                        fontSize = 10.5.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && useRail) {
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
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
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
                        startDestination = DeepLinkContract.ROUTE_DASHBOARD
                    ) {
                        composable(DeepLinkContract.ROUTE_DASHBOARD) {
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
                                onNavigateMore = { moreSheetVisible = true },
                                onNavigateSettings = { navigateToTab(DeepLinkContract.ROUTE_SETTINGS) },
                                onOpenInAppLink = openAttachmentViewer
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
                                onSyncNow = viewModel::triggerManualSync,
                                onPinWidget = viewModel::requestPinWidget,
                                onCheckUpdates = viewModel::checkForUpdates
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
                                navArgument("title") { type = NavType.StringType; defaultValue = "Document" }
                            )
                        ) { entry ->
                            val targetUrl = Uri.decode(entry.arguments?.getString("url").orEmpty())
                            val title = Uri.decode(entry.arguments?.getString("title").orEmpty())
                            InAppAttachmentScreen(
                                url = targetUrl,
                                title = title,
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

                    // Anchored Floating Grid Overlay for More menu
                    MoreMenuFloatingOverlay(
                        visible = moreSheetVisible,
                        activeRoute = currentRoute,
                        onSelectRoute = navigateToMoreModule,
                        onDismiss = { moreSheetVisible = false }
                    )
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
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, SkyHighlight.copy(alpha = 0.35f)),
                shadowElevation = 8.dp,
                modifier = Modifier.size(72.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_ahc_logo_square),
                        contentDescription = stringResource(R.string.cd_app_logo),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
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


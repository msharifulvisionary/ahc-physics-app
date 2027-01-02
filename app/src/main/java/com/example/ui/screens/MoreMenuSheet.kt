package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.StudentProfile
import com.example.domain.model.UserPreferences
import com.example.ui.theme.AcademicCyan
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicNavyMid
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.BloodCrimsonSoft
import com.example.ui.theme.CardSurface
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.InkMuted
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NewsViolet
import com.example.ui.theme.PracticalIndigo
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SuccessEmerald
import com.example.util.DeepLinkContract

private data class MoreMenuOption(
    val route: String,
    val titleEn: String,
    val titleBn: String,
    val icon: ImageVector,
    val accentBg: Color,
    val tintBg: Color
)

private val moreGridOptions = listOf(
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_MATERIALS,
        titleEn = "Materials",
        titleBn = "নোটস ও শিট",
        icon = Icons.Rounded.Description,
        accentBg = PracticalIndigo,
        tintBg = Color(0xFFEEF2FF)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_SUBJECT_INDEX,
        titleEn = "Index",
        titleBn = "বিষয় সূচি",
        icon = Icons.Rounded.FormatListBulleted,
        accentBg = AcademicTealDeep,
        tintBg = Color(0xFFE6F7F7)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_BOOKS,
        titleEn = "Book List",
        titleBn = "বুক লিস্ট",
        icon = Icons.Rounded.LibraryBooks,
        accentBg = NewsViolet,
        tintBg = Color(0xFFF5F3FF)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_PDF_BOOKS,
        titleEn = "PDF Books",
        titleBn = "পিডিএফ বই",
        icon = Icons.Rounded.PictureAsPdf,
        accentBg = AcademicNavyMid,
        tintBg = Color(0xFFF1F5F9)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_PRACTICAL_INFO,
        titleEn = "Practical",
        titleBn = "প্র্যাকটিক্যাল",
        icon = Icons.Rounded.Science,
        accentBg = PracticalIndigo,
        tintBg = Color(0xFFEEF2FF)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_QUESTION_PAPERS,
        titleEn = "Questions",
        titleBn = "প্রশ্নপত্র",
        icon = Icons.Rounded.Quiz,
        accentBg = AcademicCyan,
        tintBg = Color(0xFFECFEFF)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_TEACHERS,
        titleEn = "Teachers",
        titleBn = "শিক্ষক তালিকা",
        icon = Icons.Rounded.Groups,
        accentBg = SuccessEmerald,
        tintBg = Color(0xFFECFDF5)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_STAFF,
        titleEn = "Staff",
        titleBn = "কর্মচারী",
        icon = Icons.Rounded.Badge,
        accentBg = AmberWarm,
        tintBg = Color(0xFFFFF7ED)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_BLOOD_SEARCH,
        titleEn = "Blood Search",
        titleBn = "ব্লাড সার্চ",
        icon = Icons.Rounded.Bloodtype,
        accentBg = BloodCrimson,
        tintBg = BloodCrimsonSoft
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_OFFLINE_DOWNLOADS,
        titleEn = "Offline",
        titleBn = "অফলাইন ফাইল",
        icon = Icons.Rounded.DownloadDone,
        accentBg = AcademicTealDeep,
        tintBg = Color(0xFFE6F7F7)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_SEARCH,
        titleEn = "Search",
        titleBn = "দ্রুত সার্চ",
        icon = Icons.Rounded.Search,
        accentBg = AcademicNavy,
        tintBg = Color(0xFFEFF4FF)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_STUDENT_PORTAL,
        titleEn = "Portal",
        titleBn = "স্টুডেন্ট পোর্টাল",
        icon = Icons.Rounded.AccountCircle,
        accentBg = AcademicTealDeep,
        tintBg = Color(0xFFE6F7F7)
    )
)

/**
 * Floating popup sheet anchored above the bottom navigation bar with:
 * - Floating circular close button centered above the sheet
 * - Department & student profile hero card
 * - Featured 2-column split cards (Settings & Exam)
 * - Highlight accent pair (Syllabus & News)
 * - Balanced 2-column centered-icon cards for all remaining academic & department modules
 */
@Composable
fun MoreMenuFloatingOverlay(
    visible: Boolean,
    activeRoute: String?,
    onSelectRoute: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    studentProfile: StudentProfile? = null,
    preferences: UserPreferences = UserPreferences(),
    examCount: Int = 0,
    hasUpdateBadge: Boolean = false
) {
    BackHandler(enabled = visible, onBack = onDismiss)

    val scrollState = rememberScrollState()
    val routePositions = remember { mutableStateMapOf<String, Int>() }

    LaunchedEffect(visible, activeRoute) {
        if (visible && !activeRoute.isNullOrBlank()) {
            // Wait one frame for layout measurements inside AnimatedVisibility
            kotlinx.coroutines.delay(90L)
            val targetY = routePositions[activeRoute]
            if (targetY != null) {
                val padded = (targetY - 120).coerceAtLeast(0)
                scrollState.animateScrollTo(padded)
            }
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NavyAbyss.copy(alpha = 0.46f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically(
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.86f)
                ) { it / 2 } + fadeIn(),
                exit = slideOutVertically { it / 2 } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .statusBarsPadding()
                    .padding(top = 8.dp, start = 10.dp, end = 10.dp, bottom = 0.dp)
                    .widthIn(max = 500.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Floating circular close button centered above the popup sheet
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("more_sheet_close_button")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(1.dp, SlateBorder),
                            shadowElevation = 6.dp,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_close),
                                    tint = NavyAbyss,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Surface(
                        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
                        color = Color(0xFFF4F6FA),
                        border = BorderStroke(1.dp, SlateBorder),
                        shadowElevation = 14.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {}
                            )
                            .testTag("more_floating_sheet")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(scrollState)
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // 1. Compact Hero Campus + Student / Brand Identity Card
                            MoreHeroProfileCard(
                                studentProfile = studentProfile,
                                preferences = preferences,
                                onClick = { onSelectRoute(DeepLinkContract.ROUTE_STUDENT_PORTAL) },
                                modifier = Modifier.onGloballyPositioned { coords ->
                                    routePositions[DeepLinkContract.ROUTE_STUDENT_PORTAL] =
                                        coords.positionInParent().y.toInt()
                                }
                            )

                            // 2. Featured 2-Column Split Cards (Settings & Exam)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onGloballyPositioned { coords ->
                                        val rowY = coords.positionInParent().y.toInt()
                                        routePositions[DeepLinkContract.ROUTE_SETTINGS] = rowY
                                        routePositions[DeepLinkContract.ROUTE_EXAM] = rowY
                                    },
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MoreFeaturedWhiteCard(
                                    title = "সেটিংস",
                                    subtitle = "উইজেট, আইকন ও অ্যাপ",
                                    badgeText = if (hasUpdateBadge) "আপডেট আছে" else "সেটআপ",
                                    badgeHighlighted = hasUpdateBadge,
                                    icon = Icons.Rounded.Settings,
                                    selected = activeRoute == DeepLinkContract.ROUTE_SETTINGS,
                                    onClick = { onSelectRoute(DeepLinkContract.ROUTE_SETTINGS) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("more_tile_${DeepLinkContract.ROUTE_SETTINGS}")
                                )
                                MoreFeaturedWarmCard(
                                    title = "পরীক্ষা",
                                    subtitle = "রুটিন ও আসন বিন্যাস",
                                    pillText = if (examCount > 0) {
                                        "${AcademicScheduleLogic.toBengaliDigits(examCount.toString())}টি"
                                    } else {
                                        "সূচি"
                                    },
                                    icon = Icons.Rounded.EventNote,
                                    selected = activeRoute == DeepLinkContract.ROUTE_EXAM,
                                    onClick = { onSelectRoute(DeepLinkContract.ROUTE_EXAM) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("more_tile_${DeepLinkContract.ROUTE_EXAM}")
                                )
                            }

                            // 3. Highlight Horizontal Cards Row (Syllabus & News)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onGloballyPositioned { coords ->
                                        val rowY = coords.positionInParent().y.toInt()
                                        routePositions[DeepLinkContract.ROUTE_SYLLABUS] = rowY
                                        routePositions[DeepLinkContract.ROUTE_UPDATES] = rowY
                                    },
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MoreHighlightHorizontalCard(
                                    title = "সিলেবাস",
                                    subtitle = "বর্ষভিত্তিক অধ্যায়",
                                    icon = Icons.Rounded.MenuBook,
                                    containerColor = Color(0xFFC3F9D0),
                                    borderColor = Color(0xFF8BE2A3),
                                    iconBoxColor = Color(0xFF007A3D),
                                    titleColor = Color(0xFF064E29),
                                    subtitleColor = Color(0xFF0E683B),
                                    selected = activeRoute == DeepLinkContract.ROUTE_SYLLABUS,
                                    onClick = { onSelectRoute(DeepLinkContract.ROUTE_SYLLABUS) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("more_tile_${DeepLinkContract.ROUTE_SYLLABUS}")
                                )
                                MoreHighlightHorizontalCard(
                                    title = "নিউজ ও ব্লগ",
                                    subtitle = "ক্যাম্পাস ও গাইড",
                                    icon = Icons.Rounded.Newspaper,
                                    containerColor = Color(0xFFE7EAF4),
                                    borderColor = Color(0xFFCDD4E8),
                                    iconBoxColor = AcademicNavy,
                                    titleColor = NavyAbyss,
                                    subtitleColor = InkMuted,
                                    selected = activeRoute == DeepLinkContract.ROUTE_UPDATES,
                                    onClick = { onSelectRoute(DeepLinkContract.ROUTE_UPDATES) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("more_tile_${DeepLinkContract.ROUTE_UPDATES}")
                                )
                            }

                            // 4. Compact 2-Column Centered-Icon Card Grid (12 modules in 6 balanced rows)
                            moreGridOptions.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onGloballyPositioned { coords ->
                                            val rowY = coords.positionInParent().y.toInt()
                                            pair.forEach { opt ->
                                                if (opt.route != DeepLinkContract.ROUTE_STUDENT_PORTAL) {
                                                    routePositions[opt.route] = rowY
                                                }
                                            }
                                        },
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { option ->
                                        MoreCenteredGridCard(
                                            option = option,
                                            selected = activeRoute == option.route,
                                            onClick = { onSelectRoute(option.route) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("more_tile_${option.route}")
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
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

@Composable
private fun MoreHeroProfileCard(
    studentProfile: StudentProfile?,
    preferences: UserPreferences,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayTitle = studentProfile?.fullName?.takeIf { it.isNotBlank() }?.uppercase()
        ?: "AHC PHYSICS PORTAL"
    val displaySub = if (studentProfile != null) {
        val roll = studentProfile.rollNumber.takeIf { it.isNotBlank() } ?: studentProfile.username
        "ID: $roll • ${studentProfile.academicYear.shortLabel}"
    } else {
        "${preferences.academicYear.shortLabel} • ${preferences.academicSession} • লগইন"
    }
    val avatarUrl = studentProfile?.avatarUrl?.trim().orEmpty()
    val initials = remember(studentProfile?.fullName) {
        studentProfile?.fullName
            ?.trim()
            ?.split(Regex("\\s+"))
            ?.filter { it.isNotBlank() }
            ?.take(2)
            ?.mapNotNull { it.firstOrNull()?.uppercaseChar() }
            ?.joinToString("")
            .orEmpty()
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("more_hero_portal_card")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Compact Top Campus Cover Strip with Brand Pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_campus_banner),
                        contentDescription = stringResource(R.string.cd_campus_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0x99071732),
                                        Color(0xCC0D2850)
                                    )
                                )
                            )
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White,
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_ahc_logo_square),
                                contentDescription = stringResource(R.string.cd_app_logo),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(15.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "AHC PHYSICS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FrauncesFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.4.sp
                                ),
                                color = NavyAbyss
                            )
                        }
                    }
                }

                // Compact Bottom White Identity Area
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, top = 26.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayTitle,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = FrauncesFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp
                            ),
                            color = NavyAbyss,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = displaySub,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.5.sp
                            ),
                            color = InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = AcademicNavy,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Open student portal",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Overlapping Circular Avatar on Left Edge
            Surface(
                shape = CircleShape,
                color = Color.White,
                border = BorderStroke(2.5.dp, Color.White),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .padding(start = 12.dp, top = 44.dp)
                    .size(50.dp)
            ) {
                when {
                    avatarUrl.isNotBlank() -> {
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = studentProfile?.fullName ?: "Student profile photo",
                            contentScale = ContentScale.Crop,
                            error = painterResource(R.drawable.img_ahc_logo),
                            placeholder = painterResource(R.drawable.img_ahc_logo),
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }
                    initials.isNotBlank() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(AcademicNavy, AcademicTealDeep)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = FrauncesFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                color = Color.White
                            )
                        }
                    }
                    else -> {
                        Image(
                            painter = painterResource(R.drawable.img_ahc_logo),
                            contentDescription = stringResource(R.string.cd_app_logo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreFeaturedWhiteCard(
    title: String,
    subtitle: String,
    badgeText: String,
    badgeHighlighted: Boolean,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(15.dp),
        color = if (selected) AcademicTealTint else CardSurface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) AcademicTeal else SlateBorder
        ),
        shadowElevation = 1.dp,
        modifier = modifier.heightIn(min = 82.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFEDF1F7),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = AcademicNavy,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                if (badgeHighlighted) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = AcademicTealTint
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 9.5.sp
                            ),
                            color = AcademicTealDeep,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                } else {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        ),
                        color = AcademicNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = NavyAbyss,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Normal,
                        fontSize = 10.sp
                    ),
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MoreFeaturedWarmCard(
    title: String,
    subtitle: String,
    pillText: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val warmAccent = Color(0xFF9F2B00)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(15.dp),
        color = Color(0xFFFFEFE6),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) AcademicTeal else Color(0xFFF3C8B5)
        ),
        shadowElevation = 1.dp,
        modifier = modifier.heightIn(min = 82.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = warmAccent,
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White
                ) {
                    Text(
                        text = pillText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        ),
                        color = warmAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = Color(0xFF631900),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Normal,
                        fontSize = 10.sp
                    ),
                    color = Color(0xFF8C3B1E),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MoreHighlightHorizontalCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    borderColor: Color,
    iconBoxColor: Color,
    titleColor: Color,
    subtitleColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) AcademicTeal else borderColor
        ),
        modifier = modifier.heightIn(min = 54.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = iconBoxColor,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(7.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    ),
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Normal,
                        fontSize = 9.5.sp
                    ),
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MoreCenteredGridCard(
    option: MoreMenuOption,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) AcademicTealTint else CardSurface,
        border = BorderStroke(
            width = if (selected) 1.8.dp else 1.dp,
            color = if (selected) AcademicTeal else SlateBorder
        ),
        shadowElevation = if (selected) 2.dp else 0.5.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 66.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = if (selected) option.accentBg else option.tintBg,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = option.icon,
                        contentDescription = option.titleEn,
                        tint = if (selected) Color.White else option.accentBg,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = option.titleBn,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 11.5.sp
                ),
                color = if (selected) AcademicTealDeep else NavyAbyss,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

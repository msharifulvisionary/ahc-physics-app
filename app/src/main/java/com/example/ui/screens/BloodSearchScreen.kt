package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.remote.AppEndpoints
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.BloodBannerSlideItem
import com.example.domain.model.BloodDonorItem
import com.example.domain.model.BloodMonthlyActivityPoint
import com.example.domain.model.BloodSearchLogic
import com.example.ui.components.BloodGuidelinesTabContent
import com.example.ui.components.BloodLeaderboardTabContent
import com.example.ui.components.FullScreenImageViewerDialog
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.BloodBronzeBg
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.BloodCrimsonBorder
import com.example.ui.theme.BloodCrimsonDeep
import com.example.ui.theme.BloodCrimsonSoft
import com.example.ui.theme.BloodCrimsonTint
import com.example.ui.theme.BloodGoldBg
import com.example.ui.theme.BloodGoldInk
import com.example.ui.theme.BloodSilverBg
import com.example.ui.theme.BloodSilverInk
import com.example.ui.theme.BloodVerifiedBlue
import com.example.ui.theme.BloodVerifiedTint
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceTinted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCanvas
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessEmeraldTint
import com.example.ui.viewmodel.AppUiState
import com.example.util.ExternalLinks
import kotlinx.coroutines.delay

private enum class BloodTab(val key: String, val labelBn: String, val icon: ImageVector) {
    SEARCH("search", "রক্ত খুঁজুন", Icons.Rounded.Search),
    LEADERBOARD("leaderboard", "লিডারবোর্ড", Icons.Rounded.EmojiEvents),
    GUIDELINES("guidelines", "গাইডলাইন", Icons.Rounded.MenuBook)
}

@Composable
fun BloodSearchScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onSyncNow: () -> Unit,
    onOpenInAppLink: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    BackHandler(onBack = onBack)

    var activeTab by remember { mutableStateOf(BloodTab.SEARCH) }
    var previewImage by remember { mutableStateOf<Pair<String, String>?>(null) }

    val bannerSlides = remember(uiState.bloodBannerSlides) {
        if (uiState.bloodBannerSlides.isNotEmpty()) uiState.bloodBannerSlides
        else BloodSearchLogic.FALLBACK_BANNER_SLIDES
    }
    val hasActiveCampaign = remember(uiState.bloodCampaigns) {
        uiState.bloodCampaigns.any { it.isActive }
    }

    previewImage?.let { (url, title) ->
        FullScreenImageViewerDialog(
            imageUrl = url,
            title = title,
            onDismiss = { previewImage = null },
            onDownload = {
                ExternalLinks.downloadFileUserInitiated(
                    context = context,
                    rawUrl = url,
                    title = title.ifBlank { "ahc_blood_image" },
                    mimeType = "image/jpeg"
                )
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
                .testTag("blood_search_screen"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Header bar
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BloodCrimsonDeep,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(NavyAbyss, BloodCrimsonDeep, BloodCrimson)
                                )
                            )
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("blood_search_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "ফিরুন",
                                tint = Color.White
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Bloodtype,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AHC BLOOD FINDER",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                ),
                                color = Color.White,
                                maxLines = 1
                            )
                            Text(
                                text = "শিক্ষার্থী ও কলেজের রক্তদান অনুসন্ধান প্ল্যাটফর্ম",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 10.sp
                                ),
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onSyncNow,
                            modifier = Modifier.testTag("blood_search_sync_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sync,
                                contentDescription = "ডেটা সিঙ্ক করুন",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // 2. Banner slider (5s auto-slide, tap to zoom)
            item {
                BloodBannerCarousel(
                    slides = bannerSlides,
                    pauseAutoSlide = previewImage != null,
                    onTapSlide = { slide ->
                        previewImage = slide.imageUrl to slide.title.ifBlank { "AHC Blood Finder" }
                    }
                )
            }

            // 3. 3-Tab Segmented Bar (Search, Leaderboard, Guidelines)
            item {
                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, BloodCrimsonBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        BloodTab.entries.forEach { tab ->
                            val isSelected = activeTab == tab
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) BloodCrimson else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { activeTab = tab }
                                    .testTag("blood_tab_${tab.key}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.labelBn,
                                        tint = if (isSelected) Color.White else BloodCrimsonDeep,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = tab.labelBn,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp
                                        ),
                                        color = if (isSelected) Color.White else BloodCrimsonDeep,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (tab == BloodTab.LEADERBOARD && hasActiveCampaign) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) Color(0xFF86EFAC) else SuccessEmerald)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Hero card + safe link to web portal for donor profile edits / claims
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BloodCrimsonSoft,
                    border = BorderStroke(1.dp, BloodCrimsonBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = BloodCrimson
                            ) {
                                Text(
                                    text = "রক্তদান জীবনদান",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.sp
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, BloodCrimsonBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        onOpenInAppLink(
                                            AppEndpoints.WEBSITE_BLOOD_PROFILE_URL,
                                            "রক্তদাতা প্রোফাইল ও আবেদন"
                                        )
                                    }
                                    .testTag("blood_web_portal_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "ওয়েব পোর্টাল",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 10.sp
                                        ),
                                        color = BloodCrimsonDeep
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = "রক্তদাতা তথ্য হালনাগাদ করতে ওয়েব পোর্টাল খুলুন",
                                        tint = BloodCrimsonDeep,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "আপনার এক ফোঁটা রক্ত, বাঁচাতে পারে একটি জীবন।",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            ),
                            color = BloodCrimsonDeep
                        )
                        Text(
                            text = "জরুরি প্রয়োজনে রক্তদাতা খুঁজুন; নিজের রক্তদানের তথ্য হালনাগাদ ও আবেদনের জন্য ওয়েব পোর্টাল ব্যবহার করুন।",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 10.5.sp
                            ),
                            color = InkSecondary
                        )
                    }
                }
            }

            // 5. Active Tab Content
            item {
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "blood_tab_transition"
                ) { tab ->
                    when (tab) {
                        BloodTab.SEARCH -> BloodSearchDirectoryTab(
                            donors = uiState.bloodDonors,
                            donations = uiState.bloodDonations
                        )
                        BloodTab.LEADERBOARD -> BloodLeaderboardTabContent(
                            donors = uiState.bloodDonors,
                            campaigns = uiState.bloodCampaigns,
                            donations = uiState.bloodDonations,
                            onPreviewPrizeImage = { url, title -> previewImage = url to title }
                        )
                        BloodTab.GUIDELINES -> BloodGuidelinesTabContent()
                    }
                }
            }
        }
    }
}

@Composable
private fun BloodBannerCarousel(
    slides: List<BloodBannerSlideItem>,
    pauseAutoSlide: Boolean,
    onTapSlide: (BloodBannerSlideItem) -> Unit
) {
    if (slides.isEmpty()) return
    val pagerState = rememberPagerState(pageCount = { slides.size })
    LaunchedEffect(slides.size, pauseAutoSlide) {
        if (slides.size <= 1 || pauseAutoSlide) return@LaunchedEffect
        while (true) {
            delay(5000L)
            val next = (pagerState.currentPage + 1) % slides.size
            if (next in slides.indices) {
                try {
                    pagerState.animateScrollToPage(next)
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // Ignore transient pager layout race if slides updated mid-scroll.
                }
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = BloodCrimsonDeep,
        border = BorderStroke(1.dp, BloodCrimsonBorder),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 8f)
            .testTag("blood_banner_slider")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val slide = slides.getOrNull(page) ?: return@HorizontalPager
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { onTapSlide(slide) }
                ) {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(slide.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = slide.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.68f)),
                                    startY = 80f
                                )
                            )
                    )
                    if (slide.title.isNotBlank()) {
                        Text(
                            text = slide.title,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 12.dp, end = 12.dp, bottom = 18.dp)
                        )
                    }
                }
            }
            if (slides.size > 1) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    repeat(slides.size) { idx ->
                        val active = idx == pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .height(5.dp)
                                .width(if (active) 16.dp else 5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (active) Color.White else Color.White.copy(alpha = 0.45f))
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BloodSearchDirectoryTab(
    donors: List<BloodDonorItem>,
    donations: List<com.example.domain.model.BloodDonationItem>
) {
    val context = LocalContext.current
    var searchTerm by remember { mutableStateOf("") }
    var locationSearch by remember { mutableStateOf("") }
    var bloodFilter by remember { mutableStateOf("") }
    var availabilityFilter by remember { mutableStateOf("all") }
    var showAll by remember { mutableStateOf(false) }

    val totalDonors = remember(donors) {
        donors.count { BloodSearchLogic.cleanBloodGroup(it.bloodGroup).isNotEmpty() }
    }
    val eligibleCount = remember(donors) {
        donors.count {
            BloodSearchLogic.cleanBloodGroup(it.bloodGroup).isNotEmpty() &&
                BloodSearchLogic.isEligibleToDonate(it.lastDonationDate, it.willingToDonate)
        }
    }
    val filteredDonors = remember(donors, searchTerm, locationSearch, bloodFilter, availabilityFilter) {
        BloodSearchLogic.filterDonors(
            donors = donors,
            searchTerm = searchTerm,
            locationSearch = locationSearch,
            bloodFilter = bloodFilter,
            availabilityFilter = availabilityFilter
        )
    }
    val monthlyActivity = remember(donors, donations) {
        BloodSearchLogic.buildMonthlyActivity(donors, donations, monthsBack = 6)
    }
    val visibleDonors = if (showAll) filteredDonors else filteredDonors.take(4)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("blood_search_tab_content"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Two summary stat cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BloodStatCard(
                label = "মোট নিবন্ধিত রক্তদাতা",
                value = "${AcademicScheduleLogic.toBengaliDigits(totalDonors.toString())} জন",
                accent = BloodCrimson,
                tint = BloodCrimsonSoft,
                modifier = Modifier.weight(1f)
            )
            BloodStatCard(
                label = "রক্ত দিতে প্রস্তুত (১২০ দিন)",
                value = "${AcademicScheduleLogic.toBengaliDigits(eligibleCount.toString())} জন",
                accent = SuccessEmerald,
                tint = SuccessEmeraldTint,
                modifier = Modifier.weight(1f)
            )
        }

        // 2. Search & Filter panel
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, SlateBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchTerm,
                    onValueChange = {
                        searchTerm = it
                        showAll = false
                    },
                    placeholder = {
                        Text(
                            "নাম, রোল বা মোবাইল দিয়ে খুঁজুন...",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont)
                        )
                    },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BloodCrimson,
                        unfocusedBorderColor = SlateBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("blood_search_input")
                )

                OutlinedTextField(
                    value = locationSearch,
                    onValueChange = {
                        locationSearch = it
                        showAll = false
                    },
                    placeholder = {
                        Text(
                            "ঠিকানা/এলাকা (যেমন: বগুড়া/হল)...",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont)
                        )
                    },
                    leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BloodCrimson,
                        unfocusedBorderColor = SlateBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("blood_location_input")
                )

                // Availability filter pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "all" to "সকল স্ট্যাটাস",
                        "available" to "প্রস্তুত",
                        "eligible" to "রক্তদানে সক্ষম (১২০ দিন)"
                    ).forEach { (key, label) ->
                        val active = availabilityFilter == key
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = if (active) AcademicNavy else CardSurfaceTinted,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(9.dp))
                                .clickable {
                                    availabilityFilter = key
                                    showAll = false
                                }
                                .testTag("blood_avail_filter_$key")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ),
                                color = if (active) Color.White else AcademicNavy,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // 8 Blood Group Pills + All
                Text(
                    text = "ব্লাড গ্রুপ:",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = InkSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (listOf("" to "সকল গ্রুপ") + BloodSearchLogic.ALL_BLOOD_GROUPS.map { it to it }).forEach { (key, label) ->
                        val selected = bloodFilter == key
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) BloodCrimson else BloodCrimsonSoft,
                            border = BorderStroke(1.dp, if (selected) BloodCrimson else BloodCrimsonBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    bloodFilter = key
                                    showAll = false
                                }
                                .testTag("blood_filter_pill_${key.ifEmpty { "all" }}")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ),
                                color = if (selected) Color.White else BloodCrimsonDeep,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Live result counter + Reset
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "রিয়েল-টাইমে ফিল্টারকৃত রক্তদাতা: ${AcademicScheduleLogic.toBengaliDigits(filteredDonors.size.toString())} জন",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ),
                        color = InkPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CardSurfaceTinted,
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                searchTerm = ""
                                locationSearch = ""
                                bloodFilter = ""
                                availabilityFilter = "all"
                                showAll = false
                            }
                            .testTag("blood_filter_reset_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "ফিল্টার রিসেট", modifier = Modifier.size(13.dp))
                            Text(
                                text = "ফিল্টার রিসেট",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp
                                ),
                                color = AcademicNavy
                            )
                        }
                    }
                }
            }
        }

        // 3. Donor Profile Cards List
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "নিবন্ধিত রক্তদাতাগণ",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                color = AcademicNavy
            )
            Text(
                text = if (showAll || filteredDonors.size <= 4) {
                    "সকল (${AcademicScheduleLogic.toBengaliDigits(filteredDonors.size.toString())})"
                } else {
                    "প্রদর্শন: প্রথম ৪ জন"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont),
                color = InkSecondary
            )
        }

        if (filteredDonors.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = null,
                        tint = BloodCrimson.copy(alpha = 0.55f),
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        text = "কোনো রক্তদাতা পাওয়া যায়নি",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = InkPrimary
                    )
                    Text(
                        text = "অন্য কোনো গ্রুপ, স্থান বা নাম দিয়ে সন্ধান করার চেষ্টা করুন।",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                        color = InkSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            visibleDonors.forEach { donor ->
                BloodDonorCard(
                    donor = donor,
                    onCallDonor = { ExternalLinks.dialPhoneNumber(context, donor.mobile) },
                    onCallAdmin = { ExternalLinks.dialPhoneNumber(context, BloodSearchLogic.ADMIN_PHONE_DISPLAY) },
                    onWhatsAppAdmin = { ExternalLinks.openWebUrl(context, BloodSearchLogic.ADMIN_WHATSAPP_URL) }
                )
            }
            if (filteredDonors.size > 4) {
                Button(
                    onClick = { showAll = !showAll },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (showAll) AcademicNavy else BloodCrimson,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("blood_toggle_show_all_button")
                ) {
                    val remaining = AcademicScheduleLogic.toBengaliDigits((filteredDonors.size - 4).toString())
                    Text(
                        text = if (showAll) "কম দেখুন" else "আরও ${remaining} জনের প্রোফাইল কার্ড দেখুন",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    )
                }
            }
        }

        // 4. Native Compose Monthly Donation Activity Chart
        MonthlyDonationActivityCard(points = monthlyActivity)

        // 5. Motivational Quran & Hadith cards
        MotivationalQuoteMiniCard(
            title = "পবিত্র কুরআনের বাণী",
            quote = "“যে ব্যক্তি একজন মানুষের জীবন রক্ষা করল, সে যেন সমগ্র মানবজাতির জীবন রক্ষা করল।”",
            source = "সূরা আল-মায়িদাহ, আয়াত ৩২"
        )
        MotivationalQuoteMiniCard(
            title = "মানবতার আহ্বান",
            quote = "“সর্বোত্তম মানুষ সেই, যে মানুষের অধিক উপকার করে।”",
            source = "হাদিস শরীফ"
        )
    }
}

@Composable
private fun BloodStatCard(
    label: String,
    value: String,
    accent: Color,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = tint,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                ),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontSize = 10.5.sp
                ),
                color = InkPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BloodDonorCard(
    donor: BloodDonorItem,
    onCallDonor: () -> Unit,
    onCallAdmin: () -> Unit,
    onWhatsAppAdmin: () -> Unit
) {
    val eligible = BloodSearchLogic.isEligibleToDonate(donor.lastDonationDate, donor.willingToDonate)
    val nextEligibleDate = BloodSearchLogic.getNextDonationDate(donor.lastDonationDate)
    val tier = BloodSearchLogic.donorTierLabel(donor.totalDonations)
    val availColor = when (donor.availabilityStatus.lowercase()) {
        "out_of_city" -> AmberWarm
        "sick" -> BloodCrimson
        else -> SuccessEmerald
    }
    val initial = donor.name.trim().firstOrNull()?.toString() ?: "D"

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("blood_donor_card_${donor.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Eligible / Not-eligible top border bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(if (eligible) SuccessEmerald else BloodCrimson)
            )
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Avatar with uniform crimson blood group badge
                    Box(modifier = Modifier.size(54.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = BloodCrimsonSoft,
                            border = BorderStroke(1.5.dp, BloodCrimsonBorder),
                            modifier = Modifier.size(48.dp)
                        ) {
                            if (donor.imageUrl.isNotBlank()) {
                                SubcomposeAsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(donor.imageUrl)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = donor.name,
                                    contentScale = ContentScale.Crop,
                                    error = {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(initial, fontWeight = FontWeight.Bold, color = BloodCrimsonDeep)
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            } else {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = initial,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = BloodCrimsonDeep
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = BloodCrimson,
                            border = BorderStroke(1.5.dp, Color.White),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(26.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = BloodSearchLogic.cleanBloodGroup(donor.bloodGroup),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
                                    ),
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = donor.name,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            ),
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = BloodVerifiedTint,
                                border = BorderStroke(0.8.dp, BloodVerifiedBlue.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = "যাচাইকৃত রক্তদাতা",
                                        tint = BloodVerifiedBlue,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "যাচাইকৃত",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 9.sp
                                        ),
                                        color = BloodVerifiedBlue
                                    )
                                }
                            }
                            if (tier != null) {
                                val (tBg, tInk) = when (tier) {
                                    "গোল্ড" -> BloodGoldBg to BloodGoldInk
                                    "সিলভার" -> BloodSilverBg to BloodSilverInk
                                    else -> BloodBronzeBg to Color.White
                                }
                                Surface(shape = RoundedCornerShape(6.dp), color = tBg) {
                                    Text(
                                        text = tier,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 9.sp
                                        ),
                                        color = tInk,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = listOfNotNull(
                                donor.roll.takeIf(String::isNotBlank)?.let { "রোল: $it" },
                                donor.session.takeIf(String::isNotBlank)?.let { "সেশন: $it" }
                            ).joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 10.5.sp
                            ),
                            color = InkSecondary
                        )
                    }
                }

                // Address + availability + eligibility info
                if (donor.addressPresent.isNotBlank() || donor.addressPerm.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = BloodCrimson,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = donor.addressPresent.ifBlank { donor.addressPerm },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 11.sp
                            ),
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = CardSurfaceTinted,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (eligible) SuccessEmerald else BloodCrimson)
                                )
                                Text(
                                    text = if (eligible) "রক্তদানে সক্ষম" else "এখন দিতে পারবেন না",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.5.sp
                                    ),
                                    color = if (eligible) SuccessEmerald else BloodCrimson
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(availColor)
                                )
                                Text(
                                    text = BloodSearchLogic.availabilityLabelBn(donor.availabilityStatus),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.5.sp
                                    ),
                                    color = availColor
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "শেষ দান: ${BloodSearchLogic.formatDateBn(donor.lastDonationDate)}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 10.sp
                                ),
                                color = InkSecondary
                            )
                            Text(
                                text = "পরবর্তী: ${if (nextEligibleDate == null || eligible) "যেকোনো সময়" else BloodSearchLogic.formatDateBn(nextEligibleDate.toString())}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 10.sp
                                ),
                                color = InkSecondary
                            )
                        }
                    }
                }

                // Strict hide_phone privacy handling
                if (donor.hidePhone) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BloodCrimsonSoft,
                        border = BorderStroke(1.dp, BloodCrimsonBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("blood_hidden_phone_box_${donor.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(9.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "মোবাইল নাম্বার হাইড করা আছে। যোগাযোগ করতে এডমিনকে কল করুন:",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 10.5.sp
                                ),
                                color = BloodCrimsonDeep
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = BloodCrimson,
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(onClick = onCallAdmin)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(Icons.Rounded.Call, contentDescription = "এডমিন কল", tint = Color.White, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "কল করুন",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = AnekBanglaFont,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = SuccessEmerald,
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(onClick = onWhatsAppAdmin)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(Icons.Rounded.Chat, contentDescription = "হোয়াটসঅ্যাপ", tint = Color.White, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "হোয়াটসঅ্যাপ",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = AnekBanglaFont,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else if (donor.mobile.isNotBlank()) {
                    Button(
                        onClick = onCallDonor,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BloodCrimson,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("blood_call_donor_${donor.id}")
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = "কল করুন", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "কল করুন",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlyDonationActivityCard(points: List<BloodMonthlyActivityPoint>) {
    val maxVal = (points.maxOfOrNull { it.count } ?: 0).coerceAtLeast(1)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.VolunteerActivism,
                    contentDescription = null,
                    tint = BloodCrimson,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "মাসিক রক্তদান কার্যক্রম (গত ৬ মাস)",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    ),
                    color = AcademicNavy
                )
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                if (points.isEmpty()) return@Canvas
                val slotWidth = size.width / points.size
                val barWidth = slotWidth * 0.48f
                val baseY = size.height - 8f
                points.forEachIndexed { idx, point ->
                    val ratio = point.count.toFloat() / maxVal.toFloat()
                    val barHeight = (ratio * (baseY - 12f)).coerceAtLeast(8f)
                    val x = slotWidth * idx + (slotWidth - barWidth) / 2f
                    drawRoundRect(
                        color = BloodCrimsonTint,
                        topLeft = Offset(x, 8f),
                        size = Size(barWidth, baseY - 8f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(BloodCrimson, BloodCrimsonDeep)),
                        topLeft = Offset(x, baseY - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                points.forEach { pt ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = AcademicScheduleLogic.toBengaliDigits(pt.count.toString()),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = BloodCrimsonDeep
                        )
                        Text(
                            text = pt.labelBn,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 9.5.sp
                            ),
                            color = InkSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MotivationalQuoteMiniCard(
    title: String,
    quote: String,
    source: String
) {
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = BloodCrimsonSoft,
        border = BorderStroke(1.dp, BloodCrimsonBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.5.sp
                ),
                color = BloodCrimson
            )
            Text(
                text = quote,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                ),
                color = InkPrimary
            )
            Text(
                text = "— $source",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontSize = 10.5.sp
                ),
                color = InkSecondary
            )
        }
    }
}

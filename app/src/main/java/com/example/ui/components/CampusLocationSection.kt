package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.remote.AppEndpoints
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.CampusLocationCategory
import com.example.domain.model.CampusLocationItem
import com.example.domain.model.DefaultCampusLocations
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CampusEmeraldBorder
import com.example.ui.theme.CampusEmeraldEnd
import com.example.ui.theme.CampusEmeraldInk
import com.example.ui.theme.CampusEmeraldMid
import com.example.ui.theme.CampusEmeraldStart
import com.example.ui.theme.CardSurface
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MarkerAcademic
import com.example.ui.theme.MarkerAdmin
import com.example.ui.theme.MarkerFacility
import com.example.ui.theme.MarkerLandmark
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SuccessEmerald
import com.example.util.ExternalLinks
import kotlin.math.roundToInt

private enum class CampusMapTab(val key: String, val labelBn: String, val icon: ImageVector) {
    CAMPUS("campus", "ক্যাম্পাস ম্যাপ", Icons.Rounded.Explore),
    LOCATION("location", "অবস্থান ও ঠিকানা", Icons.Rounded.LocationOn),
    BOGRA("bogra", "বগুড়া জেলা ম্যাপ", Icons.Rounded.Map)
}

private const val COLLEGE_PHONE_DISPLAY = "০২৫৮৮৮১৩১৬১"
private const val COLLEGE_EMAIL = "physics.ahcbogra@gmail.com"
private const val COLLEGE_MAPS_SHORT_URL = "https://maps.app.goo.gl/QmGyRi7eHFbyXQRQA"
private const val BOGRA_MAP_DOWNLOAD_TITLE = "Bogra_District_Map_AHC_Physics"

private fun CampusLocationCategory.markerColor(): Color = when (this) {
    CampusLocationCategory.ACADEMIC -> MarkerAcademic
    CampusLocationCategory.ADMIN -> MarkerAdmin
    CampusLocationCategory.FACILITY -> MarkerFacility
    CampusLocationCategory.LANDMARK -> MarkerLandmark
}

private fun CampusLocationCategory.markerIcon(): ImageVector = when (this) {
    CampusLocationCategory.ACADEMIC -> Icons.Rounded.Science
    CampusLocationCategory.ADMIN -> Icons.Rounded.AccountBalance
    CampusLocationCategory.FACILITY -> Icons.Rounded.Place
    CampusLocationCategory.LANDMARK -> Icons.Rounded.LocationOn
}

@Composable
fun CampusAndLocationCard(
    locations: List<CampusLocationItem>,
    onOpenInAppLink: (String, String) -> Unit,
    onPreviewImage: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resolvedLocations = remember(locations) {
        if (locations.isNotEmpty()) locations else DefaultCampusLocations.items
    }
    var activeTab by remember { mutableStateOf(CampusMapTab.CAMPUS) }
    var selectedLocationId by remember(resolvedLocations) {
        mutableStateOf(resolvedLocations.firstOrNull { it.id == "physics" }?.id ?: resolvedLocations.firstOrNull()?.id)
    }
    val selectedLocation = resolvedLocations.firstOrNull { it.id == selectedLocationId }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CampusEmeraldMid,
        border = BorderStroke(1.dp, CampusEmeraldBorder),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_campus_location_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(CampusEmeraldStart, CampusEmeraldMid, CampusEmeraldEnd)
                    )
                )
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Section header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SuccessEmerald.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.28f)),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = "ক্যাম্পাস ও অবস্থান",
                            tint = CampusEmeraldInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "মানচিত্র ও দিকনির্দেশনা",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.5.sp
                        ),
                        color = AcademicTealDeep,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "ক্যাম্পাস ও অবস্থান",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        ),
                        color = CampusEmeraldInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Segmented Tabs
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, CampusEmeraldBorder.copy(alpha = 0.9f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CampusMapTab.entries.forEach { tab ->
                        val isSelected = activeTab == tab
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = if (isSelected) CampusEmeraldInk else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(9.dp))
                                .clickable { activeTab = tab }
                                .testTag("campus_tab_${tab.key}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.labelBn,
                                    tint = if (isSelected) Color.White else CampusEmeraldInk,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = tab.labelBn,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        fontSize = 10.sp
                                    ),
                                    color = if (isSelected) Color.White else CampusEmeraldInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Tab Content
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "campus_map_tab_transition"
            ) { tab ->
                when (tab) {
                    CampusMapTab.CAMPUS -> CampusInteractiveMapTab(
                        locations = resolvedLocations,
                        selectedLocation = selectedLocation,
                        onSelectLocation = { selectedLocationId = it.id },
                        onResetSelection = {
                            selectedLocationId = resolvedLocations.firstOrNull { it.id == "physics" }?.id
                                ?: resolvedLocations.firstOrNull()?.id
                        },
                        onOpenFullMap = {
                            onOpenInAppLink(AppEndpoints.WEBSITE_CAMPUS_MAP_URL, "ক্যাম্পাস ম্যাপ")
                        },
                        onOpenDirections = { item ->
                            val dirUrl = "https://www.google.com/maps/dir/?api=1&destination=${item.latitude},${item.longitude}"
                            ExternalLinks.openWebUrl(context, dirUrl)
                        }
                    )

                    CampusMapTab.LOCATION -> CampusAddressTab(
                        onCall = { ExternalLinks.dialPhoneNumber(context, COLLEGE_PHONE_DISPLAY) },
                        onEmail = { ExternalLinks.sendEmail(context, COLLEGE_EMAIL) },
                        onDirections = { ExternalLinks.openWebUrl(context, COLLEGE_MAPS_SHORT_URL) }
                    )

                    CampusMapTab.BOGRA -> BograDistrictMapTab(
                        onPreviewFullScreen = {
                            onPreviewImage(AppEndpoints.BOGRA_MAP_IMAGE_URL, "বগুড়া জেলা ম্যাপ")
                        },
                        onDownloadMap = {
                            ExternalLinks.downloadFileUserInitiated(
                                context = context,
                                rawUrl = AppEndpoints.BOGRA_MAP_IMAGE_URL,
                                title = BOGRA_MAP_DOWNLOAD_TITLE,
                                mimeType = "image/jpeg",
                                defaultExtension = "jpg"
                            )
                        }
                    )
                }
            }

            // Footer strip
            HorizontalDivider(color = CampusEmeraldBorder.copy(alpha = 0.7f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Place,
                        contentDescription = null,
                        tint = AcademicTealDeep,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "নিউ ক্যাম্পাস, কলেজ রোড, বগুড়া সদর - ৫৮০০",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 10.5.sp
                        ),
                        color = CampusEmeraldInk.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, CampusEmeraldBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            onOpenInAppLink(AppEndpoints.WEBSITE_CAMPUS_MAP_URL, "সম্পূর্ণ ক্যাম্পাস ম্যাপ")
                        }
                        .testTag("campus_footer_full_map_link")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "সম্পূর্ণ ম্যাপ",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.5.sp
                            ),
                            color = CampusEmeraldInk
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "সম্পূর্ণ ম্যাপ খুলুন",
                            tint = CampusEmeraldInk,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CampusInteractiveMapTab(
    locations: List<CampusLocationItem>,
    selectedLocation: CampusLocationItem?,
    onSelectLocation: (CampusLocationItem) -> Unit,
    onResetSelection: () -> Unit,
    onOpenFullMap: () -> Unit,
    onOpenDirections: (CampusLocationItem) -> Unit
) {
    val countBn = AcademicScheduleLogic.toBengaliDigits(locations.size.toString())

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Count + action pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "ক্যাম্পাসের মোট ${countBn}টি গুরুত্বপূর্ণ স্থান চিহ্নিত",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                ),
                color = CampusEmeraldInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, CampusEmeraldBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onResetSelection)
                        .testTag("campus_map_reset_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "রিসেট",
                            tint = CampusEmeraldInk,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "রিসেট",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            ),
                            color = CampusEmeraldInk
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CampusEmeraldInk,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenFullMap)
                        .testTag("campus_map_full_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fullscreen,
                            contentDescription = "পূর্ণাঙ্গ ম্যাপ",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "পূর্ণাঙ্গ ম্যাপ",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Offline-safe native Compose coordinate map
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, CampusEmeraldBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .testTag("campus_interactive_map_canvas")
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val minLat = locations.minOfOrNull { it.latitude } ?: (DefaultCampusLocations.CENTER_LATITUDE - 0.001)
                val maxLat = locations.maxOfOrNull { it.latitude } ?: (DefaultCampusLocations.CENTER_LATITUDE + 0.001)
                val minLng = locations.minOfOrNull { it.longitude } ?: (DefaultCampusLocations.CENTER_LONGITUDE - 0.001)
                val maxLng = locations.maxOfOrNull { it.longitude } ?: (DefaultCampusLocations.CENTER_LONGITUDE + 0.001)
                val latSpan = (maxLat - minLat).coerceAtLeast(0.0008)
                val lngSpan = (maxLng - minLng).coerceAtLeast(0.0008)

                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Subtle campus lawn & path canvas
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                CampusEmeraldStart,
                                Color(0xFFF6FBF8),
                                CampusEmeraldEnd.copy(alpha = 0.75f)
                            )
                        )
                    )

                    // Grid lines
                    val gridStroke = Stroke(width = 1f)
                    val cols = 6
                    val rows = 4
                    for (i in 1 until cols) {
                        val x = size.width * i / cols
                        drawLine(
                            color = CampusEmeraldBorder.copy(alpha = 0.45f),
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = 1f
                        )
                    }
                    for (j in 1 until rows) {
                        val y = size.height * j / rows
                        drawLine(
                            color = CampusEmeraldBorder.copy(alpha = 0.45f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1f
                        )
                    }

                    // Stylized campus boundary & main walkways
                    drawRoundRect(
                        color = CampusEmeraldBorder.copy(alpha = 0.75f),
                        topLeft = Offset(size.width * 0.08f, size.height * 0.1f),
                        size = Size(size.width * 0.84f, size.height * 0.8f),
                        cornerRadius = CornerRadius(24f, 24f),
                        style = Stroke(
                            width = 2.5f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                        )
                    )

                    drawLine(
                        color = Color.White.copy(alpha = 0.88f),
                        start = Offset(size.width * 0.14f, size.height * 0.78f),
                        end = Offset(size.width * 0.86f, size.height * 0.24f),
                        strokeWidth = 8f
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.78f),
                        start = Offset(size.width * 0.5f, size.height * 0.12f),
                        end = Offset(size.width * 0.5f, size.height * 0.88f),
                        strokeWidth = 5f
                    )

                    // Subtle campus center ring
                    val cx = (((DefaultCampusLocations.CENTER_LONGITUDE - minLng) / lngSpan).toFloat().coerceIn(0.15f, 0.85f)) * size.width
                    val cy = (1f - ((DefaultCampusLocations.CENTER_LATITUDE - minLat) / latSpan).toFloat().coerceIn(0.15f, 0.85f)) * size.height
                    drawCircle(
                        color = SuccessEmerald.copy(alpha = 0.14f),
                        radius = 44f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = SuccessEmerald.copy(alpha = 0.35f),
                        radius = 44f,
                        center = Offset(cx, cy),
                        style = gridStroke
                    )
                }

                // North compass badge
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, CampusEmeraldBorder),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "N",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = CampusEmeraldInk
                        )
                    }
                }

                // Category label pill top-left
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, CampusEmeraldBorder),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Navigation,
                            contentDescription = null,
                            tint = SuccessEmerald,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = "নিউ ক্যাম্পাস",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 9.5.sp
                            ),
                            color = CampusEmeraldInk
                        )
                    }
                }

                // Interactive plotted location pins
                val density = androidx.compose.ui.platform.LocalDensity.current
                val widthPx = with(density) { maxWidth.toPx() }
                val heightPx = with(density) { maxHeight.toPx() }
                val padX = widthPx * 0.14f
                val padY = heightPx * 0.22f
                val pinHalfPx = with(density) { 24.dp.toPx() }

                locations.forEach { loc ->
                    val normX = ((loc.longitude - minLng) / lngSpan).toFloat().coerceIn(0f, 1f)
                    val normY = (1f - ((loc.latitude - minLat) / latSpan).toFloat().coerceIn(0f, 1f))
                    val px = (padX + normX * (widthPx - padX * 2f) - pinHalfPx).roundToInt()
                    val py = (padY + normY * (heightPx - padY * 1.85f) - pinHalfPx).roundToInt()
                    val isSelected = loc.id == selectedLocation?.id
                    val pinColor = loc.category.markerColor()

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset { IntOffset(px, py) }
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { onSelectLocation(loc) }
                            .testTag("campus_map_pin_${loc.id}")
                    ) {
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(pinColor.copy(alpha = 0.22f))
                                    .border(1.5.dp, pinColor.copy(alpha = 0.7f), CircleShape)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = pinColor,
                            border = BorderStroke(2.dp, Color.White),
                            shadowElevation = if (isSelected) 4.dp else 2.dp,
                            modifier = Modifier.size(if (isSelected) 28.dp else 22.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = loc.category.markerIcon(),
                                    contentDescription = loc.name,
                                    tint = Color.White,
                                    modifier = Modifier.size(if (isSelected) 15.dp else 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Category legend
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CampusLocationCategory.entries.forEach { cat ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(cat.markerColor())
                    )
                    Text(
                        text = cat.labelBn,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 10.sp
                        ),
                        color = InkSecondary
                    )
                }
            }
        }

        // Quick-location bar (first 6 items)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "দ্রুত অবস্থান:",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.5.sp
                ),
                color = CampusEmeraldInk
            )
            locations.take(6).forEach { loc ->
                val isSelected = loc.id == selectedLocation?.id
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) CampusEmeraldInk else Color.White.copy(alpha = 0.9f),
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) CampusEmeraldInk else CampusEmeraldBorder
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onSelectLocation(loc) }
                        .testTag("campus_quick_chip_${loc.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) Color.White else loc.category.markerColor())
                        )
                        Text(
                            text = loc.name,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = 10.5.sp
                            ),
                            color = if (isSelected) Color.White else CampusEmeraldInk,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Selected Pin Detail Card
        selectedLocation?.let { item ->
            val catColor = item.category.markerColor()
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, CampusEmeraldBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("campus_selected_pin_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = catColor.copy(alpha = 0.14f),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = item.category.markerIcon(),
                                contentDescription = item.category.labelBn,
                                tint = catColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp
                                ),
                                color = InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = catColor.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = item.category.labelBn,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 9.sp
                                    ),
                                    color = catColor,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (item.description.isNotBlank()) {
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 10.5.sp
                                ),
                                color = InkSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = SuccessEmerald.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(9.dp))
                            .clickable { onOpenDirections(item) }
                            .testTag("campus_pin_directions_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Directions,
                                contentDescription = "ডিরেকশন",
                                tint = CampusEmeraldInk,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "ডিরেকশন",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp
                                ),
                                color = CampusEmeraldInk
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CampusAddressTab(
    onCall: () -> Unit,
    onEmail: () -> Unit,
    onDirections: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CampusEmeraldBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("campus_address_tab_content")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AddressInfoRow(
                icon = Icons.Rounded.School,
                label = "শিক্ষাপ্রতিষ্ঠান",
                value = "সরকারি আজিজুল হক কলেজ",
                subValue = "পদার্থবিজ্ঞান বিভাগ (বিজ্ঞান ভবন)"
            )
            HorizontalDivider(color = SlateBorder.copy(alpha = 0.55f))
            AddressInfoRow(
                icon = Icons.Rounded.LocationOn,
                label = "অফিসিয়াল ঠিকানা",
                value = "নিউ ক্যাম্পাস, কলেজ রোড, কামারগড়ি,\nবগুড়া সদর, বগুড়া - ৫৮০০, বাংলাদেশ।"
            )
            HorizontalDivider(color = SlateBorder.copy(alpha = 0.55f))
            AddressInfoRow(
                icon = Icons.Rounded.Schedule,
                label = "অফিস সময়",
                value = "রবিবার - বৃহস্পতিবার: সকাল ৯:০০ – বিকাল ৪:০০ (শুক্র ও শনি ছুটি)"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCall,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CampusEmeraldBorder),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("campus_address_call_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "কল করুন",
                        tint = CampusEmeraldInk,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = COLLEGE_PHONE_DISPLAY,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ),
                        color = CampusEmeraldInk,
                        maxLines = 1
                    )
                }
                OutlinedButton(
                    onClick = onEmail,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CampusEmeraldBorder),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("campus_address_email_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Email,
                        contentDescription = "ইমেইল",
                        tint = CampusEmeraldInk,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "ইমেইল",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ),
                        color = CampusEmeraldInk,
                        maxLines = 1
                    )
                }
            }

            Button(
                onClick = onDirections,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CampusEmeraldInk,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("campus_address_directions_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Directions,
                    contentDescription = "গুগল ম্যাপে ডিরেকশন",
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "গুগল ম্যাপে ডিরেকশন",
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

@Composable
private fun AddressInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    subValue: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(9.dp),
            color = SuccessEmerald.copy(alpha = 0.12f),
            modifier = Modifier.size(32.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = CampusEmeraldInk,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp
                ),
                color = AcademicTealDeep
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp
                ),
                color = InkPrimary
            )
            if (!subValue.isNullOrBlank()) {
                Text(
                    text = subValue,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontSize = 11.sp
                    ),
                    color = InkSecondary
                )
            }
        }
    }
}

@Composable
private fun BograDistrictMapTab(
    onPreviewFullScreen: () -> Unit,
    onDownloadMap: () -> Unit
) {
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CampusEmeraldBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("campus_bogra_map_tab_content")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CampusEmeraldStart)
                    .clickable(onClick = onPreviewFullScreen)
                    .testTag("campus_bogra_map_image")
            ) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(AppEndpoints.BOGRA_MAP_IMAGE_URL)
                        .crossfade(true)
                        .build(),
                    contentDescription = "বগুড়া জেলার প্রশাসনিক মানচিত্র",
                    contentScale = ContentScale.Fit,
                    loading = {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = CampusEmeraldInk,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    },
                    error = {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Map,
                                contentDescription = null,
                                tint = CampusEmeraldInk.copy(alpha = 0.6f),
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "মানচিত্র লোড করা যায়নি",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = CampusEmeraldInk
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CampusEmeraldInk.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ZoomIn,
                            contentDescription = "বড় করে দেখুন",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "জুম করুন",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 10.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "বগুড়া জেলার প্রশাসনিক মানচিত্র ও উপজেলাভিত্তিক বিন্যাস",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontSize = 11.sp
                    ),
                    color = InkSecondary,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Button(
                    onClick = onDownloadMap,
                    shape = RoundedCornerShape(9.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CampusEmeraldInk,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("campus_bogra_map_download_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = "ম্যাপ ডাউনলোড",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "ম্যাপ ডাউনলোড",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.5.sp
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

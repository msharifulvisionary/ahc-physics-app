package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.domain.model.CampusLocationCategory
import com.example.domain.model.CampusLocationItem
import com.example.domain.model.DefaultCampusLocations
import com.example.ui.theme.CampusEmeraldBorder
import com.example.ui.theme.CampusEmeraldInk
import com.example.ui.theme.MarkerAcademic
import com.example.ui.theme.MarkerAdmin
import com.example.ui.theme.MarkerFacility
import com.example.ui.theme.MarkerLandmark
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sinh

private const val OSM_USER_AGENT = "AHCPhysicsAndroid/1.0 (+https://ahcphysics.pro.bd)"
private const val OSM_DEFAULT_ZOOM = 17
private const val OSM_MIN_ZOOM = 15
private const val OSM_MAX_ZOOM = 19
private val OSM_TILE_SIZE_DP = 256.dp

private fun CampusLocationCategory.osmPinColor(): Color = when (this) {
    CampusLocationCategory.ACADEMIC -> MarkerAcademic
    CampusLocationCategory.FACILITY -> MarkerFacility
    CampusLocationCategory.ADMIN -> MarkerAdmin
    CampusLocationCategory.LANDMARK -> MarkerLandmark
}

private fun latLngToWorldPx(
    lat: Double,
    lng: Double,
    zoom: Int,
    tileSizePx: Double
): Pair<Double, Double> {
    val scale = tileSizePx * 2.0.pow(zoom)
    val clampedLat = lat.coerceIn(-85.05112878, 85.05112878)
    val sinLat = sin(clampedLat * PI / 180.0)
    val x = ((lng + 180.0) / 360.0) * scale
    val y = (0.5 - ln((1.0 + sinLat) / (1.0 - sinLat)) / (4.0 * PI)) * scale
    return x to y
}

private fun worldPxToLatLng(
    worldX: Double,
    worldY: Double,
    zoom: Int,
    tileSizePx: Double
): Pair<Double, Double> {
    val scale = tileSizePx * 2.0.pow(zoom)
    val lng = ((worldX / scale) * 360.0 - 180.0).coerceIn(-180.0, 180.0)
    val m = PI - 2.0 * PI * (worldY / scale)
    val lat = ((180.0 / PI) * atan(sinh(m))).coerceIn(-85.05112878, 85.05112878)
    return lat to lng
}

/**
 * Pure Jetpack Compose OpenStreetMap slippy-tile renderer.
 * Fetches authentic OSM map tiles from https://tile.openstreetmap.org/{z}/{x}/{y}.png via Coil
 * without spawning a Chromium WebView renderer process, eliminating WebView renderer crashes.
 */
@Composable
fun CampusOpenStreetMapView(
    locations: List<CampusLocationItem>,
    selectedLocationId: String?,
    resetTrigger: Int,
    onPinSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    var centerLat by remember { mutableStateOf(DefaultCampusLocations.CENTER_LATITUDE) }
    var centerLng by remember { mutableStateOf(DefaultCampusLocations.CENTER_LONGITUDE) }
    var zoom by remember { mutableIntStateOf(OSM_DEFAULT_ZOOM) }
    var pinchAccum by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(selectedLocationId) {
        if (!selectedLocationId.isNullOrBlank()) {
            locations.firstOrNull { it.id == selectedLocationId }?.let { loc ->
                centerLat = loc.latitude
                centerLng = loc.longitude
            }
        }
    }

    LaunchedEffect(resetTrigger) {
        if (resetTrigger > 0) {
            centerLat = DefaultCampusLocations.CENTER_LATITUDE
            centerLng = DefaultCampusLocations.CENTER_LONGITUDE
            zoom = OSM_DEFAULT_ZOOM
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF2F4EE),
        border = BorderStroke(1.dp, CampusEmeraldBorder),
        modifier = modifier
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
        ) {
            val widthPx = with(density) { maxWidth.toPx().toDouble() }.coerceAtLeast(1.0)
            val heightPx = with(density) { maxHeight.toPx().toDouble() }.coerceAtLeast(1.0)
            val tileSizePx = with(density) { OSM_TILE_SIZE_DP.toPx().toDouble() }.coerceAtLeast(64.0)

            val (centerWorldX, centerWorldY) = latLngToWorldPx(centerLat, centerLng, zoom, tileSizePx)
            val topLeftX = centerWorldX - widthPx / 2.0
            val topLeftY = centerWorldY - heightPx / 2.0
            val maxTileCount = 1 shl zoom

            val minTx = floor(topLeftX / tileSizePx).toInt()
            val maxTx = floor((topLeftX + widthPx) / tileSizePx).toInt()
            val minTy = floor(topLeftY / tileSizePx).toInt()
            val maxTy = floor((topLeftY + heightPx) / tileSizePx).toInt()

            // Subtle base grid visible while tiles download or when offline
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(color = Color(0xFFEEEFE9))
                val step = 48.dp.toPx()
                var gx = step
                while (gx < size.width) {
                    drawLine(
                        color = Color(0xFFE1E5DC),
                        start = Offset(gx, 0f),
                        end = Offset(gx, size.height),
                        strokeWidth = 1f
                    )
                    gx += step
                }
                var gy = step
                while (gy < size.height) {
                    drawLine(
                        color = Color(0xFFE1E5DC),
                        start = Offset(0f, gy),
                        end = Offset(size.width, gy),
                        strokeWidth = 1f
                    )
                    gy += step
                }
            }

            // Interactive OSM slippy tile + pan/pinch gesture layer
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(zoom, tileSizePx) {
                        detectTransformGestures { _, pan, zoomChange, _ ->
                            if (pan != Offset.Zero) {
                                val (curX, curY) = latLngToWorldPx(centerLat, centerLng, zoom, tileSizePx)
                                val (nextLat, nextLng) = worldPxToLatLng(
                                    worldX = curX - pan.x.toDouble(),
                                    worldY = curY - pan.y.toDouble(),
                                    zoom = zoom,
                                    tileSizePx = tileSizePx
                                )
                                centerLat = nextLat
                                centerLng = nextLng
                            }
                            if (zoomChange != 1f) {
                                pinchAccum *= zoomChange
                                if (pinchAccum > 1.32f && zoom < OSM_MAX_ZOOM) {
                                    zoom = (zoom + 1).coerceAtMost(OSM_MAX_ZOOM)
                                    pinchAccum = 1f
                                } else if (pinchAccum < 0.74f && zoom > OSM_MIN_ZOOM) {
                                    zoom = (zoom - 1).coerceAtLeast(OSM_MIN_ZOOM)
                                    pinchAccum = 1f
                                }
                            }
                        }
                    }
            ) {
                for (tx in minTx..maxTx) {
                    for (ty in minTy..maxTy) {
                        if (ty < 0 || ty >= maxTileCount) continue
                        val wrappedX = ((tx % maxTileCount) + maxTileCount) % maxTileCount
                        val tileOffsetX = (tx * tileSizePx - topLeftX).roundToInt()
                        val tileOffsetY = (ty * tileSizePx - topLeftY).roundToInt()
                        val tileKey = "osm_${zoom}_${wrappedX}_$ty"
                        val tileUrl = "https://tile.openstreetmap.org/$zoom/$wrappedX/$ty.png"

                        val request = remember(tileKey, context) {
                            ImageRequest.Builder(context)
                                .data(tileUrl)
                                .addHeader("User-Agent", OSM_USER_AGENT)
                                .memoryCacheKey(tileKey)
                                .diskCacheKey(tileKey)
                                .crossfade(false)
                                .build()
                        }

                        AsyncImage(
                            model = request,
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier
                                .offset { IntOffset(tileOffsetX, tileOffsetY) }
                                .size(OSM_TILE_SIZE_DP)
                        )
                    }
                }
            }

            // Plotted clickable location pins matching OpenStreetMap style
            val pinBoxHalfPx = with(density) { 24.dp.toPx() }
            locations.forEach { loc ->
                val (pxWorld, pyWorld) = latLngToWorldPx(loc.latitude, loc.longitude, zoom, tileSizePx)
                val sx = (pxWorld - topLeftX).toFloat()
                val sy = (pyWorld - topLeftY).toFloat()
                if (sx >= -pinBoxHalfPx && sx <= widthPx + pinBoxHalfPx &&
                    sy >= -pinBoxHalfPx && sy <= heightPx + pinBoxHalfPx
                ) {
                    val isSelected = loc.id == selectedLocationId
                    val pinColor = loc.category.osmPinColor()
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (sx - pinBoxHalfPx).roundToInt(),
                                    (sy - pinBoxHalfPx).roundToInt()
                                )
                            }
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable {
                                centerLat = loc.latitude
                                centerLng = loc.longitude
                                onPinSelected(loc.id)
                            }
                            .testTag("campus_map_pin_${loc.id}")
                    ) {
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(CampusEmeraldInk.copy(alpha = 0.22f))
                                    .border(1.5.dp, CampusEmeraldInk.copy(alpha = 0.55f), CircleShape)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = pinColor,
                            border = BorderStroke(2.5.dp, Color.White),
                            shadowElevation = if (isSelected) 5.dp else 3.dp,
                            modifier = Modifier.size(if (isSelected) 28.dp else 22.dp)
                        ) {}
                    }
                }
            }

            // Top-left Leaflet-style Zoom Controls (+ / -) with full 48.dp touch targets
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Column {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(enabled = zoom < OSM_MAX_ZOOM) {
                                zoom = (zoom + 1).coerceAtMost(OSM_MAX_ZOOM)
                            }
                            .testTag("campus_osm_zoom_in")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "জুম ইন",
                            tint = if (zoom < OSM_MAX_ZOOM) Color(0xFF0F172A) else Color(0xFF94A3B8),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    HorizontalDivider(
                        color = Color(0xFFE2E8F0),
                        modifier = Modifier.size(width = 48.dp, height = 1.dp)
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(enabled = zoom > OSM_MIN_ZOOM) {
                                zoom = (zoom - 1).coerceAtLeast(OSM_MIN_ZOOM)
                            }
                            .testTag("campus_osm_zoom_out")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "জুম আউট",
                            tint = if (zoom > OSM_MIN_ZOOM) Color(0xFF0F172A) else Color(0xFF94A3B8),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Bottom-right OpenStreetMap attribution strip
            Surface(
                shape = RoundedCornerShape(topStart = 6.dp),
                color = Color.White.copy(alpha = 0.88f),
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "© OpenStreetMap",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = Color(0xFF0369A1)
                    )
                }
            }
        }
    }
}

package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.graphics.Paint
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.RotateLeft
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.SkyHighlight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Computes a square cropped bitmap matching the exact circular viewport preview with
 * user-applied pan offset, zoom scale, and rotation (multiples of 90 degrees).
 */
fun cropBitmapFromTransform(
    source: Bitmap,
    viewportPx: Float,
    cropDiameterPx: Float,
    zoom: Float,
    offsetX: Float,
    offsetY: Float,
    rotationDegrees: Int,
    outputSizePx: Int = 512
): Bitmap {
    val safeOut = outputSizePx.coerceIn(128, 1024)
    val safeViewport = viewportPx.coerceAtLeast(1f)
    val safeCrop = cropDiameterPx.coerceAtLeast(1f)

    // Rotate source into upright oriented bitmap
    val normalizedRot = ((rotationDegrees % 360) + 360) % 360
    val rotated = if (normalizedRot != 0) {
        val m = Matrix().apply { postRotate(normalizedRot.toFloat()) }
        Bitmap.createBitmap(source, 0, 0, source.width, source.height, m, true)
    } else {
        source
    }

    val baseFitScale = max(
        safeCrop / rotated.width.toFloat(),
        safeCrop / rotated.height.toFloat()
    )
    val displayScale = baseFitScale * zoom.coerceIn(1f, 4f)

    // Ratio converting preview coordinates -> final output pixels
    val outFactor = safeOut.toFloat() / safeCrop
    val cropOriginX = (safeViewport - safeCrop) / 2f
    val cropOriginY = (safeViewport - safeCrop) / 2f

    val drawCenterX = safeViewport / 2f + offsetX
    val drawCenterY = safeViewport / 2f + offsetY
    val drawWidth = rotated.width * displayScale
    val drawHeight = rotated.height * displayScale
    val drawLeft = drawCenterX - drawWidth / 2f
    val drawTop = drawCenterY - drawHeight / 2f

    val result = Bitmap.createBitmap(safeOut, safeOut, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(result)
    canvas.drawColor(android.graphics.Color.WHITE)

    val matrix = Matrix().apply {
        postScale(displayScale * outFactor, displayScale * outFactor)
        postTranslate((drawLeft - cropOriginX) * outFactor, (drawTop - cropOriginY) * outFactor)
    }
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    canvas.drawBitmap(rotated, matrix, paint)

    if (rotated !== source) {
        rotated.recycle()
    }
    return result
}

private suspend fun loadOrientedBitmap(context: Context, uri: Uri, maxDimPx: Int = 1440): Bitmap? =
    withContext(Dispatchers.IO) {
        runCatching {
            val rawBitmap: Bitmap? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    decoder.isMutableRequired = false
                    val w = info.size.width
                    val h = info.size.height
                    val longest = max(w, h)
                    if (longest > maxDimPx) {
                        val factor = maxDimPx.toFloat() / longest.toFloat()
                        decoder.setTargetSize(
                            (w * factor).roundToInt().coerceAtLeast(1),
                            (h * factor).roundToInt().coerceAtLeast(1)
                        )
                    }
                }
            } else {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, bounds)
                }
                var sample = 1
                while (max(bounds.outWidth / sample, bounds.outHeight / sample) > maxDimPx) {
                    sample *= 2
                }
                val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                val decoded = context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, opts)
                } ?: return@runCatching null

                val rotation = context.contentResolver.openInputStream(uri)?.use { stream ->
                    when (ExifInterface(stream).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                        else -> 0f
                    }
                } ?: 0f

                if (rotation != 0f) {
                    val m = Matrix().apply { postRotate(rotation) }
                    val rot = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, m, true)
                    if (rot !== decoded) decoded.recycle()
                    rot
                } else {
                    decoded
                }
            }
            rawBitmap
        }.getOrNull()
    }

@Composable
fun ProfileImageCropDialog(
    imageUri: Uri,
    onDismiss: () -> Unit,
    onConfirmCrop: (Bitmap) -> Unit
) {
    val context = LocalContext.current
    var loadedBitmap by remember(imageUri) { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember(imageUri) { mutableStateOf(true) }
    var loadError by remember(imageUri) { mutableStateOf<String?>(null) }

    var zoom by remember(imageUri) { mutableFloatStateOf(1f) }
    var offsetX by remember(imageUri) { mutableFloatStateOf(0f) }
    var offsetY by remember(imageUri) { mutableFloatStateOf(0f) }
    var rotationDeg by remember(imageUri) { mutableIntStateOf(0) }
    var viewportSizePx by remember { mutableFloatStateOf(600f) }

    LaunchedEffect(imageUri) {
        isLoading = true
        loadError = null
        val bmp = loadOrientedBitmap(context, imageUri)
        if (bmp != null) {
            loadedBitmap = bmp
        } else {
            loadError = "ছবি লোড করা যায়নি। অন্য ছবি নির্বাচন করুন।"
        }
        isLoading = false
    }

    val cropDiameterPx = viewportSizePx * 0.80f

    fun clampOffsets(bmp: Bitmap, targetZoom: Float, rawX: Float, rawY: Float, rot: Int): Offset {
        val swapped = ((rot % 180) + 180) % 180 == 90
        val effW = (if (swapped) bmp.height else bmp.width).toFloat()
        val effH = (if (swapped) bmp.width else bmp.height).toFloat()
        val baseFit = max(cropDiameterPx / effW, cropDiameterPx / effH)
        val drawW = effW * baseFit * targetZoom
        val drawH = effH * baseFit * targetZoom
        val maxPanX = ((drawW - cropDiameterPx) / 2f).coerceAtLeast(0f)
        val maxPanY = ((drawH - cropDiameterPx) / 2f).coerceAtLeast(0f)
        return Offset(
            x = rawX.coerceIn(-maxPanX, maxPanX),
            y = rawY.coerceIn(-maxPanY, maxPanY)
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = NavyAbyss,
            border = BorderStroke(1.dp, SkyHighlight.copy(alpha = 0.25f)),
            modifier = Modifier
                .padding(16.dp)
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .testTag("profile_crop_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "ছবি ক্রপ ও অ্যাডজাস্ট",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.5.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "ড্র্যাগ, জুম বা ঘুরিয়ে বৃত্তে সুন্দরভাবে বসান",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 11.5.sp
                            ),
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("crop_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close crop editor",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Interactive circular crop viewport
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF060E1B))
                        .onSizeChanged { size ->
                            viewportSizePx = size.width.toFloat().coerceAtLeast(1f)
                        }
                        .pointerInput(loadedBitmap, rotationDeg, cropDiameterPx) {
                            detectTransformGestures { _, pan, gestureZoom, _ ->
                                val bmp = loadedBitmap ?: return@detectTransformGestures
                                val nextZoom = (zoom * gestureZoom).coerceIn(1f, 4f)
                                val clamped = clampOffsets(
                                    bmp = bmp,
                                    targetZoom = nextZoom,
                                    rawX = offsetX + pan.x,
                                    rawY = offsetY + pan.y,
                                    rot = rotationDeg
                                )
                                zoom = nextZoom
                                offsetX = clamped.x
                                offsetY = clamped.y
                            }
                        }
                        .testTag("crop_viewport_box"),
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = loadedBitmap
                    when {
                        isLoading -> {
                            CircularProgressIndicator(color = AcademicTeal)
                        }
                        loadError != null || bmp == null -> {
                            Text(
                                text = loadError ?: "ছবি পাওয়া যায়নি",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AnekBanglaFont),
                                color = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                        else -> {
                            val imageBitmap = remember(bmp) { bmp.asImageBitmap() }
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val vpW = size.width
                                val vpH = size.height
                                val diam = vpW * 0.80f
                                val swapped = ((rotationDeg % 180) + 180) % 180 == 90
                                val effW = (if (swapped) bmp.height else bmp.width).toFloat()
                                val effH = (if (swapped) bmp.width else bmp.height).toFloat()
                                val baseFit = max(diam / effW, diam / effH)
                                val drawW = bmp.width * baseFit * zoom
                                val drawH = bmp.height * baseFit * zoom

                                withTransform({
                                    translate(left = vpW / 2f + offsetX, top = vpH / 2f + offsetY)
                                    rotate(degrees = rotationDeg.toFloat(), pivot = Offset.Zero)
                                }) {
                                    drawImage(
                                        image = imageBitmap,
                                        dstOffset = IntOffset(
                                            x = (-drawW / 2f).roundToInt(),
                                            y = (-drawH / 2f).roundToInt()
                                        ),
                                        dstSize = IntSize(
                                            width = drawW.roundToInt().coerceAtLeast(1),
                                            height = drawH.roundToInt().coerceAtLeast(1)
                                        )
                                    )
                                }

                                // Translucent overlay mask outside the circular avatar crop area
                                val circleRect = Rect(
                                    left = (vpW - diam) / 2f,
                                    top = (vpH - diam) / 2f,
                                    right = (vpW + diam) / 2f,
                                    bottom = (vpH + diam) / 2f
                                )
                                val circlePath = Path().apply { addOval(circleRect) }
                                clipPath(circlePath, clipOp = ClipOp.Difference) {
                                    drawRect(color = Color.Black.copy(alpha = 0.62f))
                                }

                                // Subtle grid lines inside circle
                                clipPath(circlePath) {
                                    val thirdX = diam / 3f
                                    val thirdY = diam / 3f
                                    val guideColor = Color.White.copy(alpha = 0.25f)
                                    drawLine(
                                        color = guideColor,
                                        start = Offset(circleRect.left + thirdX, circleRect.top),
                                        end = Offset(circleRect.left + thirdX, circleRect.bottom),
                                        strokeWidth = 1f
                                    )
                                    drawLine(
                                        color = guideColor,
                                        start = Offset(circleRect.left + thirdX * 2f, circleRect.top),
                                        end = Offset(circleRect.left + thirdX * 2f, circleRect.bottom),
                                        strokeWidth = 1f
                                    )
                                    drawLine(
                                        color = guideColor,
                                        start = Offset(circleRect.left, circleRect.top + thirdY),
                                        end = Offset(circleRect.right, circleRect.top + thirdY),
                                        strokeWidth = 1f
                                    )
                                    drawLine(
                                        color = guideColor,
                                        start = Offset(circleRect.left, circleRect.top + thirdY * 2f),
                                        end = Offset(circleRect.right, circleRect.top + thirdY * 2f),
                                        strokeWidth = 1f
                                    )
                                }

                                // Crisp avatar ring border
                                drawOval(
                                    color = SkyHighlight,
                                    topLeft = Offset(circleRect.left, circleRect.top),
                                    size = androidx.compose.ui.geometry.Size(diam, diam),
                                    style = Stroke(width = 3f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Zoom Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "জুম",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = SkyHighlight
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Slider(
                        value = zoom,
                        onValueChange = { next ->
                            val bmp = loadedBitmap
                            zoom = next
                            if (bmp != null) {
                                val clamped = clampOffsets(bmp, next, offsetX, offsetY, rotationDeg)
                                offsetX = clamped.x
                                offsetY = clamped.y
                            }
                        },
                        valueRange = 1f..4f,
                        colors = SliderDefaults.colors(
                            thumbColor = SkyHighlight,
                            activeTrackColor = AcademicTeal,
                            inactiveTrackColor = Color.White.copy(alpha = 0.24f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("crop_zoom_slider")
                    )
                    Text(
                        text = String.format(java.util.Locale.US, "%.1fx", zoom),
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White),
                        modifier = Modifier.width(34.dp)
                    )
                }

                // Rotate Left / Right / Reset buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            rotationDeg -= 90
                            loadedBitmap?.let { bmp ->
                                val c = clampOffsets(bmp, zoom, offsetX, offsetY, rotationDeg)
                                offsetX = c.x
                                offsetY = c.y
                            }
                        },
                        modifier = Modifier.testTag("crop_rotate_left_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.RotateLeft,
                            contentDescription = "Rotate left",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = {
                            rotationDeg += 90
                            loadedBitmap?.let { bmp ->
                                val c = clampOffsets(bmp, zoom, offsetX, offsetY, rotationDeg)
                                offsetX = c.x
                                offsetY = c.y
                            }
                        },
                        modifier = Modifier.testTag("crop_rotate_right_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.RotateRight,
                            contentDescription = "Rotate right",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = {
                            zoom = 1f
                            offsetX = 0f
                            offsetY = 0f
                            rotationDeg = 0
                        },
                        modifier = Modifier.testTag("crop_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = "Reset transform",
                            tint = SkyHighlight
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("crop_cancel_button")
                    ) {
                        Text("বাতিল", fontFamily = AnekBanglaFont)
                    }
                    Button(
                        onClick = {
                            val bmp = loadedBitmap ?: return@Button
                            val cropped = cropBitmapFromTransform(
                                source = bmp,
                                viewportPx = viewportSizePx,
                                cropDiameterPx = cropDiameterPx,
                                zoom = zoom,
                                offsetX = offsetX,
                                offsetY = offsetY,
                                rotationDegrees = rotationDeg,
                                outputSizePx = 512
                            )
                            onConfirmCrop(cropped)
                        },
                        enabled = loadedBitmap != null && !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AcademicTealDeep,
                            contentColor = Color.White,
                            disabledContainerColor = AcademicNavy
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("crop_save_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("সেভ ও আপলোড", fontFamily = AnekBanglaFont, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

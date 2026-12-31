package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.domain.model.AcademicScheduleLogic
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicNavyMid
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.SkyHighlight
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCanvas
import com.example.ui.theme.academicFontFor
import com.example.ui.theme.bilingualText
import com.example.util.ExternalLinks
import com.example.util.VideoTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/**
 * Full-screen zoomable & pannable image viewer dialog with one-tap download.
 */
@Composable
fun FullScreenImageViewerDialog(
    imageUrl: String,
    title: String,
    onDismiss: () -> Unit,
    onDownload: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = NavyAbyss
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(NavyAbyss, AcademicNavy)
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("image_viewer_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = Color.White
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                    ) {
                        Text(
                            text = bilingualText(title.ifBlank { "Image Preview • ছবি প্রিভিউ" }),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Double-tap or pinch to zoom • জুম করুন",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                            color = SkyHighlight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDownload,
                        modifier = Modifier.testTag("image_viewer_download_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = stringResource(R.string.cd_download),
                            tint = SkyHighlight
                        )
                    }
                }

                ZoomableImageCanvas(
                    imageModel = ExternalLinks.resolveMediaUrl(imageUrl) ?: imageUrl,
                    contentDescription = title,
                    darkBackdrop = true,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun ZoomableImageCanvas(
    imageModel: Any,
    contentDescription: String,
    darkBackdrop: Boolean,
    modifier: Modifier = Modifier
) {
    var scale by remember(imageModel) { mutableFloatStateOf(1f) }
    var offset by remember(imageModel) { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .clipToBounds()
            .pointerInput(imageModel) {
                detectTapGestures(
                    onDoubleTap = {
                        if (scale > 1.2f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            scale = 2.6f
                        }
                    }
                )
            }
            .pointerInput(imageModel) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val newScale = (scale * zoom).coerceIn(1f, 5f)
                    scale = newScale
                    offset = if (newScale > 1f) {
                        offset + pan
                    } else {
                        Offset.Zero
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        SubcomposeAsyncImage(
            model = imageModel,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                },
            loading = {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        color = if (darkBackdrop) SkyHighlight else AcademicTeal
                    )
                }
            },
            error = {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Could not load image",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (darkBackdrop) Color.White else AcademicNavy
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "ছবিটি লোড করা যায়নি",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                        color = if (darkBackdrop) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
    }
}

private sealed class AttachmentLoadState {
    data object Loading : AttachmentLoadState()
    data class PdfReady(val file: File) : AttachmentLoadState()
    data class ImageReady(val file: File) : AttachmentLoadState()
    data class VideoReady(val target: VideoTarget) : AttachmentLoadState()
    data class WebPreview(val previewUrl: String) : AttachmentLoadState()
    data class Error(val message: String) : AttachmentLoadState()
}

/**
 * Legacy entry point retained for existing callers; delegates to [InAppAttachmentScreen]
 * which supports native PdfRenderer, cached zoomable images, video playback, and HTTPS web preview.
 */
@Composable
fun PdfPreviewScreen(
    pdfUrl: String,
    title: String,
    onBack: () -> Unit,
    onDownload: () -> Unit,
    onOpenExternal: () -> Unit,
    modifier: Modifier = Modifier
) {
    InAppAttachmentScreen(
        url = pdfUrl,
        title = title,
        onBack = onBack,
        onDownload = onDownload,
        onOpenExternal = onOpenExternal,
        modifier = modifier
    )
}

/**
 * Unified in-app viewer for PDFs, images, videos (YouTube / Google Drive / MP4), and HTTPS document links.
 */
@Composable
fun InAppAttachmentScreen(
    url: String,
    title: String,
    onBack: () -> Unit,
    onDownload: () -> Unit,
    onOpenExternal: () -> Unit,
    modifier: Modifier = Modifier,
    isVideoHint: Boolean = false
) {
    val context = LocalContext.current
    var reloadKey by remember { mutableIntStateOf(0) }
    val videoTarget = remember(url, isVideoHint) { ExternalLinks.resolveVideoTarget(url, isVideoHint) }
    var loadState by remember {
        mutableStateOf<AttachmentLoadState>(
            if (videoTarget != null) AttachmentLoadState.VideoReady(videoTarget) else AttachmentLoadState.Loading
        )
    }

    LaunchedEffect(url, reloadKey, isVideoHint) {
        if (videoTarget != null) {
            loadState = AttachmentLoadState.VideoReady(videoTarget)
        } else {
            loadState = AttachmentLoadState.Loading
            loadState = fetchAndClassifyAttachment(context.cacheDir, url)
        }
    }

    var rendererHandle by remember { mutableStateOf<PdfRendererHandle?>(null) }
    val renderMutex = remember { Mutex() }

    DisposableEffect(loadState) {
        val handle = (loadState as? AttachmentLoadState.PdfReady)?.let { ready ->
            runCatching {
                val pfd = ParcelFileDescriptor.open(ready.file, ParcelFileDescriptor.MODE_READ_ONLY)
                val renderer = PdfRenderer(pfd)
                PdfRendererHandle(pfd, renderer)
            }.getOrNull()
        }
        rendererHandle = handle
        if (loadState is AttachmentLoadState.PdfReady && handle == null) {
            val fallbackUrl = ExternalLinks.toInAppWebPreviewUrl(url)
            loadState = if (fallbackUrl != null) {
                AttachmentLoadState.WebPreview(fallbackUrl)
            } else {
                AttachmentLoadState.Error("This link did not return a readable PDF document.")
            }
        }
        onDispose {
            runCatching { handle?.renderer?.close() }
            runCatching { handle?.pfd?.close() }
            rendererHandle = null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateCanvas)
    ) {
        // Sleek compact header bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(NavyAbyss, AcademicNavy, AcademicNavyMid)
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("pdf_viewer_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = bilingualText(title.ifBlank { "Document Preview" }),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val count = rendererHandle?.renderer?.pageCount ?: 0
                    val subtitle = when (loadState) {
                        is AttachmentLoadState.PdfReady -> if (count > 0) "মোট ${AcademicScheduleLogic.toBengaliDigits(count.toString())} পৃষ্ঠা • পিডিএফ রিডার" else "পিডিএফ ডকুমেন্ট"
                        is AttachmentLoadState.ImageReady -> "ছবি প্রিভিউ • জুম করতে পিঞ্চ করুন"
                        is AttachmentLoadState.VideoReady -> "ভিডিও প্লেয়ার"
                        is AttachmentLoadState.WebPreview -> "ইন-অ্যাপ ভিউয়ার"
                        is AttachmentLoadState.Loading -> "ডকুমেন্ট লোড হচ্ছে…"
                        is AttachmentLoadState.Error -> "প্রিভিউ লোড হয়নি"
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Normal
                        ),
                        color = SkyHighlight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDownload,
                    modifier = Modifier.testTag("pdf_viewer_download_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = stringResource(R.string.cd_download),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onOpenExternal,
                    modifier = Modifier.testTag("pdf_viewer_external_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Browser",
                        tint = SkyHighlight,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        when (val state = loadState) {
            is AttachmentLoadState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = AcademicTeal)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = bilingualText("Loading document… • ডকুমেন্ট লোড হচ্ছে"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            is AttachmentLoadState.ImageReady -> {
                Surface(
                    color = NavyAbyss,
                    modifier = Modifier.fillMaxSize()
                ) {
                    ZoomableImageCanvas(
                        imageModel = state.file,
                        contentDescription = title,
                        darkBackdrop = true,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            is AttachmentLoadState.VideoReady -> {
                InAppVideoPlayerContent(
                    target = state.target,
                    onOpenExternal = onOpenExternal,
                    onRetry = { reloadKey++ },
                    modifier = Modifier.fillMaxSize()
                )
            }
            is AttachmentLoadState.WebPreview -> {
                InAppHttpsWebView(
                    url = state.previewUrl,
                    onOpenExternal = onOpenExternal,
                    modifier = Modifier.fillMaxSize()
                )
            }
            is AttachmentLoadState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, SlateBorder),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PictureAsPdf,
                                contentDescription = null,
                                tint = AcademicTeal,
                                modifier = Modifier.size(38.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "In-app Preview Unavailable",
                                style = MaterialTheme.typography.titleMedium,
                                color = AcademicNavy,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = bilingualText(state.message),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { reloadKey++ },
                                    modifier = Modifier.testTag("pdf_retry_button")
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Retry")
                                }
                                Button(
                                    onClick = onOpenExternal,
                                    colors = ButtonDefaults.buttonColors(containerColor = AcademicNavy),
                                    modifier = Modifier.testTag("pdf_open_external_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Browser")
                                }
                            }
                        }
                    }
                }
            }
            is AttachmentLoadState.PdfReady -> {
                val handle = rendererHandle
                if (handle != null) {
                    val pageCount = handle.renderer.pageCount
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(pageCount) { index ->
                            PdfPageCard(
                                pageIndex = index,
                                totalPages = pageCount,
                                renderer = handle.renderer,
                                mutex = renderMutex
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InAppVideoPlayerContent(
    target: VideoTarget,
    onOpenExternal: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (target) {
        is VideoTarget.DirectStream -> {
            InAppDirectVideoPlayer(
                streamUrl = target.streamUrl,
                onOpenExternal = onOpenExternal,
                onRetry = onRetry,
                modifier = modifier
            )
        }
        is VideoTarget.YouTube -> {
            val html = remember(target.embedUrl) {
                """
                <!DOCTYPE html>
                <html>
                <head>
                  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
                  <style>
                    html, body { margin: 0; padding: 0; width: 100%; height: 100%; background: #000; overflow: hidden; }
                    iframe { width: 100%; height: 100%; border: 0; }
                  </style>
                </head>
                <body>
                  <iframe
                    src="${target.embedUrl}"
                    allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; fullscreen"
                    allowfullscreen>
                  </iframe>
                </body>
                </html>
                """.trimIndent()
            }
            InAppHttpsWebView(
                url = target.watchUrl,
                inlineHtml = html,
                baseUrl = "https://www.youtube-nocookie.com",
                allowMediaPlayback = true,
                onOpenExternal = onOpenExternal,
                modifier = modifier
            )
        }
        is VideoTarget.GoogleDrive -> {
            InAppHttpsWebView(
                url = target.previewUrl,
                allowMediaPlayback = true,
                onOpenExternal = onOpenExternal,
                modifier = modifier
            )
        }
        is VideoTarget.WebPage -> {
            InAppHttpsWebView(
                url = target.pageUrl,
                allowMediaPlayback = true,
                onOpenExternal = onOpenExternal,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun InAppDirectVideoPlayer(
    streamUrl: String,
    onOpenExternal: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isBuffering by remember(streamUrl) { mutableStateOf(true) }
    var hasError by remember(streamUrl) { mutableStateOf(false) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { videoViewRef?.stopPlayback() }
            videoViewRef = null
        }
    }

    Box(
        modifier = modifier.background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        if (hasError) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ভিডিওটি প্লে করা যায়নি",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = AnekBanglaFont),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = {
                        hasError = false
                        isBuffering = true
                        onRetry()
                    }) {
                        Text("আবার চেষ্টা", fontFamily = AnekBanglaFont, color = Color.White)
                    }
                    Button(
                        onClick = onOpenExternal,
                        colors = ButtonDefaults.buttonColors(containerColor = AcademicTeal)
                    ) {
                        Text("ব্রাউজারে দেখুন", fontFamily = AnekBanglaFont)
                    }
                }
            }
        } else {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    VideoView(ctx).apply {
                        val controller = MediaController(ctx).also {
                            it.setAnchorView(this)
                        }
                        setMediaController(controller)
                        setOnPreparedListener { mp ->
                            isBuffering = false
                            mp.isLooping = false
                            start()
                        }
                        setOnErrorListener { _, _, _ ->
                            isBuffering = false
                            hasError = true
                            true
                        }
                        setOnInfoListener { _, what, _ ->
                            when (what) {
                                android.media.MediaPlayer.MEDIA_INFO_BUFFERING_START -> isBuffering = true
                                android.media.MediaPlayer.MEDIA_INFO_BUFFERING_END,
                                android.media.MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START -> isBuffering = false
                            }
                            false
                        }
                        setVideoURI(Uri.parse(streamUrl))
                        requestFocus()
                        videoViewRef = this
                    }
                }
            )
            if (isBuffering) {
                CircularProgressIndicator(color = SkyHighlight)
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun InAppHttpsWebView(
    url: String,
    modifier: Modifier = Modifier,
    inlineHtml: String? = null,
    baseUrl: String = "https://ahcphysics.pro.bd",
    allowMediaPlayback: Boolean = false,
    onOpenExternal: (() -> Unit)? = null
) {
    var progress by remember { mutableIntStateOf(0) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var customFullscreenView by remember { mutableStateOf<View?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }
    var rendererCrashed by remember { mutableStateOf(false) }
    var retryNonce by remember { mutableIntStateOf(0) }

    DisposableEffect(retryNonce) {
        onDispose {
            runCatching {
                customViewCallback?.onCustomViewHidden()
                webViewRef?.let { wv ->
                    wv.onPause()
                    wv.stopLoading()
                    wv.webChromeClient = null
                    wv.removeAllViews()
                    (wv.parent as? ViewGroup)?.removeView(wv)
                    wv.destroy()
                }
            }
            customFullscreenView = null
            customViewCallback = null
            webViewRef = null
        }
    }

    if (rendererCrashed) {
        Box(
            modifier = modifier
                .background(SlateCanvas)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, SlateBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "প্রিভিউ সাময়িকভাবে বন্ধ হয়েছে",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = AnekBanglaFont),
                        color = AcademicNavy,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "আবার চেষ্টা করুন অথবা ব্রাউজারে খুলুন।",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AnekBanglaFont),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                rendererCrashed = false
                                progress = 0
                                retryNonce++
                            },
                            modifier = Modifier.testTag("webview_retry_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("আবার চেষ্টা", fontFamily = AnekBanglaFont)
                        }
                        if (onOpenExternal != null) {
                            Button(
                                onClick = onOpenExternal,
                                colors = ButtonDefaults.buttonColors(containerColor = AcademicNavy),
                                modifier = Modifier.testTag("webview_open_external_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ব্রাউজার", fontFamily = AnekBanglaFont)
                            }
                        }
                    }
                }
            }
        }
        return
    }

    Box(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (progress in 1..99) {
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    color = AcademicTeal,
                    trackColor = SlateBorder,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            androidx.compose.runtime.key(retryNonce) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            runCatching {
                                CookieManager.getInstance().setAcceptCookie(true)
                                CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                            }
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.builtInZoomControls = !allowMediaPlayback
                            settings.displayZoomControls = false
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true
                            settings.allowFileAccess = false
                            settings.allowContentAccess = false
                            settings.mediaPlaybackRequiresUserGesture = !allowMediaPlayback
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                            settings.userAgentString =
                                "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    progress = newProgress
                                }

                                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                    if (view != null) {
                                        customFullscreenView = view
                                        customViewCallback = callback
                                    }
                                }

                                override fun onHideCustomView() {
                                    runCatching { customViewCallback?.onCustomViewHidden() }
                                    customFullscreenView = null
                                    customViewCallback = null
                                }
                            }
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val nextUrl = request?.url?.toString().orEmpty()
                                    return !nextUrl.startsWith("https://", ignoreCase = true)
                                }

                                override fun onRenderProcessGone(
                                    view: WebView?,
                                    detail: RenderProcessGoneDetail?
                                ): Boolean {
                                    runCatching {
                                        view?.let { deadView ->
                                            (deadView.parent as? ViewGroup)?.removeView(deadView)
                                            deadView.destroy()
                                        }
                                    }
                                    webViewRef = null
                                    customFullscreenView = null
                                    customViewCallback = null
                                    rendererCrashed = true
                                    return true
                                }
                            }
                            if (inlineHtml != null) {
                                loadDataWithBaseURL(baseUrl, inlineHtml, "text/html", "UTF-8", null)
                            } else {
                                val safeUrl = AcademicScheduleLogic.safeHttpsUrlOrNull(url)
                                if (safeUrl != null) {
                                    loadUrl(safeUrl)
                                }
                            }
                            webViewRef = this
                        }
                    },
                    update = { view ->
                        if (!rendererCrashed && inlineHtml == null) {
                            val safeUrl = AcademicScheduleLogic.safeHttpsUrlOrNull(url)
                            if (safeUrl != null && view.url != safeUrl) {
                                view.loadUrl(safeUrl)
                            }
                        }
                    }
                )
            }
        }

        val fsView = customFullscreenView
        if (fsView != null) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                factory = { ctx ->
                    FrameLayout(ctx).apply {
                        (fsView.parent as? ViewGroup)?.removeView(fsView)
                        addView(
                            fsView,
                            FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun PdfPageCard(
    pageIndex: Int,
    totalPages: Int,
    renderer: PdfRenderer,
    mutex: Mutex
) {
    val bitmapState by produceState<ImageBitmap?>(initialValue = null, pageIndex, renderer) {
        value = withContext(Dispatchers.IO) {
            mutex.withLock {
                runCatching {
                    renderer.openPage(pageIndex).use { page ->
                        val targetWidth = 1080
                        val scale = targetWidth.toFloat() / page.width.coerceAtLeast(1)
                        val targetHeight = (page.height * scale).toInt().coerceIn(300, 2200)
                        val bmp = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(android.graphics.Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bmp.asImageBitmap()
                    }
                }.getOrNull()
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SlateBorder.copy(alpha = 0.85f)),
        shadowElevation = 1.5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            val bmp = bitmapState
            if (bmp != null) {
                val ratio = (bmp.width.toFloat() / bmp.height.coerceAtLeast(1)).coerceIn(0.4f, 2.2f)
                Image(
                    bitmap = bmp,
                    contentDescription = "Page ${pageIndex + 1} of $totalPages",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(ratio)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(26.dp),
                        color = AcademicTeal,
                        strokeWidth = 2.5.dp
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SlateCanvas.copy(alpha = 0.65f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "পৃষ্ঠা ${AcademicScheduleLogic.toBengaliDigits((pageIndex + 1).toString())} / ${AcademicScheduleLogic.toBengaliDigits(totalPages.toString())}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

private data class PdfRendererHandle(
    val pfd: ParcelFileDescriptor,
    val renderer: PdfRenderer
)

private val sharedPdfHttpClient by lazy {
    OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .addInterceptor { chain ->
            val req = chain.request().newBuilder()
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                )
                .build()
            chain.proceed(req)
        }
        .build()
}

private suspend fun fetchAndClassifyAttachment(cacheDir: File, rawUrl: String): AttachmentLoadState =
    withContext(Dispatchers.IO) {
        val detectedVideo = ExternalLinks.resolveVideoTarget(rawUrl)
        if (detectedVideo != null) {
            return@withContext AttachmentLoadState.VideoReady(detectedVideo)
        }

        val normalizedUrl = ExternalLinks.normalizeDirectDownloadUrl(rawUrl)
            ?: return@withContext AttachmentLoadState.Error("Only HTTPS links can be previewed safely.")

        val dir = File(cacheDir, "attachment_preview_cache").apply { mkdirs() }
        val key = sha256Short(normalizedUrl)
        val cachedPdf = File(dir, "$key.pdf")
        if (cachedPdf.exists() && cachedPdf.length() > 100 && hasPdfHeader(cachedPdf)) {
            return@withContext AttachmentLoadState.PdfReady(cachedPdf)
        }
        val cachedImg = File(dir, "$key.img")
        if (cachedImg.exists() && cachedImg.length() > 64 && hasImageHeader(cachedImg)) {
            return@withContext AttachmentLoadState.ImageReady(cachedImg)
        }

        val request = Request.Builder().url(normalizedUrl).build()
        runCatching {
            sharedPdfHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val webFallback = ExternalLinks.toInAppWebPreviewUrl(rawUrl)
                    return@withContext if (webFallback != null) {
                        AttachmentLoadState.WebPreview(webFallback)
                    } else {
                        AttachmentLoadState.Error("Server returned HTTP ${response.code}.")
                    }
                }
                val contentType = response.header("Content-Type").orEmpty().lowercase()
                val body = response.body
                if (body == null) {
                    val webFallback = ExternalLinks.toInAppWebPreviewUrl(rawUrl)
                    return@withContext if (webFallback != null) {
                        AttachmentLoadState.WebPreview(webFallback)
                    } else {
                        AttachmentLoadState.Error("Empty response.")
                    }
                }

                // If server explicitly declares video stream, play directly without downloading
                if (contentType.startsWith("video/")) {
                    return@withContext AttachmentLoadState.VideoReady(VideoTarget.DirectStream(normalizedUrl))
                }

                // If server explicitly declares HTML web page, open cleanly inside HTTPS WebView
                if (contentType.contains("text/html")) {
                    val webPreview = ExternalLinks.toInAppWebPreviewUrl(rawUrl) ?: normalizedUrl
                    return@withContext AttachmentLoadState.WebPreview(webPreview)
                }

                val tmp = File(dir, "$key.tmp")
                body.byteStream().use { input ->
                    FileOutputStream(tmp).use { output ->
                        input.copyTo(output)
                    }
                }

                when {
                    hasPdfHeader(tmp) || contentType.contains("application/pdf") -> {
                        if (hasPdfHeader(tmp)) {
                            if (cachedPdf.exists()) cachedPdf.delete()
                            tmp.renameTo(cachedPdf)
                            AttachmentLoadState.PdfReady(cachedPdf)
                        } else {
                            tmp.delete()
                            val webPreview = ExternalLinks.toInAppWebPreviewUrl(rawUrl) ?: normalizedUrl
                            AttachmentLoadState.WebPreview(webPreview)
                        }
                    }
                    hasImageHeader(tmp) || contentType.startsWith("image/") -> {
                        if (cachedImg.exists()) cachedImg.delete()
                        tmp.renameTo(cachedImg)
                        AttachmentLoadState.ImageReady(cachedImg)
                    }
                    else -> {
                        tmp.delete()
                        val webPreview = ExternalLinks.toInAppWebPreviewUrl(rawUrl) ?: normalizedUrl
                        AttachmentLoadState.WebPreview(webPreview)
                    }
                }
            }
        }.getOrElse { err ->
            val webFallback = ExternalLinks.toInAppWebPreviewUrl(rawUrl)
            if (webFallback != null) {
                AttachmentLoadState.WebPreview(webFallback)
            } else {
                AttachmentLoadState.Error(err.localizedMessage?.take(120) ?: "Network error loading attachment.")
            }
        }
    }

private fun hasPdfHeader(file: File): Boolean = runCatching {
    file.inputStream().use { stream ->
        val header = ByteArray(5)
        val read = stream.read(header)
        read >= 4 && String(header, 0, read, Charsets.US_ASCII).startsWith("%PDF")
    }
}.getOrDefault(false)

private fun hasImageHeader(file: File): Boolean = runCatching {
    file.inputStream().use { stream ->
        val b = ByteArray(12)
        val read = stream.read(b)
        if (read < 4) return@use false
        val isJpeg = (b[0].toInt() and 0xFF) == 0xFF && (b[1].toInt() and 0xFF) == 0xD8 && (b[2].toInt() and 0xFF) == 0xFF
        val isPng = (b[0].toInt() and 0xFF) == 0x89 && b[1].toInt() == 0x50 && b[2].toInt() == 0x4E && b[3].toInt() == 0x47
        val isGif = b[0].toInt() == 0x47 && b[1].toInt() == 0x49 && b[2].toInt() == 0x46
        val isWebp = read >= 12 &&
            b[0].toInt() == 0x52 && b[1].toInt() == 0x49 && b[2].toInt() == 0x46 && b[3].toInt() == 0x46 &&
            b[8].toInt() == 0x57 && b[9].toInt() == 0x45 && b[10].toInt() == 0x42 && b[11].toInt() == 0x50
        val isIsoBmffImage = read >= 12 &&
            b[4].toInt() == 0x66 && b[5].toInt() == 0x74 && b[6].toInt() == 0x79 && b[7].toInt() == 0x70 &&
            String(b, 8, 4, Charsets.US_ASCII) in setOf(
                "heic", "heix", "hevc", "hevx", "mif1", "msf1", "avif", "avis"
            )
        isJpeg || isPng || isGif || isWebp || isIsoBmffImage
    }
}.getOrDefault(false)

private fun sha256Short(input: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
    return digest.take(12).joinToString("") { "%02x".format(it) }
}

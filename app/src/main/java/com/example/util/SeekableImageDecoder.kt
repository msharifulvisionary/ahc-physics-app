package com.example.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import coil.ImageLoader
import coil.decode.DecodeResult
import coil.decode.DecodeUtils
import coil.decode.Decoder
import coil.decode.ImageSource
import coil.fetch.SourceResult
import coil.request.Options
import coil.size.Dimension
import coil.size.Scale
import coil.size.Size
import java.io.File
import java.io.FileInputStream
import kotlin.math.roundToInt

/**
 * Custom Coil [Decoder] that always decodes from a seekable disk [File] via
 * [ImageDecoder.createSource] on API 28+ (and [BitmapFactory.decodeFile] on API 26-27).
 *
 * Passing an unseekable Okio `InputStream` to `BitmapFactory.decodeStream` causes Android's
 * native `SkHeifCodec` / `HeifDecoderImpl` to log `E/HeifDecoderImpl: getSize: not supported!`
 * because `HeifDataSource::getSize` requires `mStream->hasLength()`. Materializing to a disk
 * file via `source.file()` provides a real seekable file descriptor with a known byte length.
 */
class SeekableImageDecoder(
    private val source: ImageSource,
    private val options: Options
) : Decoder {

    override suspend fun decode(): DecodeResult {
        val file = source.file().toFile()
        if (!file.exists() || file.length() <= 0L) {
            throw IllegalStateException("Empty image source")
        }
        if (looksLikeMarkupText(file)) {
            throw IllegalStateException("Response is markup text rather than binary image")
        }

        var isSampled = false
        val bitmap: Bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val imageSource = ImageDecoder.createSource(file)
            runCatching {
                ImageDecoder.decodeBitmap(imageSource) { decoder, info, _ ->
                    val srcWidth = info.size.width
                    val srcHeight = info.size.height
                    val requestedMultiplier = computeScaleMultiplier(srcWidth, srcHeight, options.size, options.scale)
                    val maxEdge = maxOf(srcWidth, srcHeight)
                    val capMultiplier = if (maxEdge > 1600) 1600.0 / maxEdge.toDouble() else 1.0
                    val multiplier = minOf(requestedMultiplier, capMultiplier)
                    isSampled = multiplier < 1.0
                    if (isSampled && srcWidth > 0 && srcHeight > 0) {
                        val targetWidth = (srcWidth * multiplier).roundToInt().coerceAtLeast(1)
                        val targetHeight = (srcHeight * multiplier).roundToInt().coerceAtLeast(1)
                        decoder.setTargetSize(targetWidth, targetHeight)
                    }
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    decoder.isUnpremultipliedRequired = !options.premultipliedAlpha
                    options.colorSpace?.let { decoder.setTargetColorSpace(it) }
                }
            }.getOrElse {
                BitmapFactory.decodeFile(file.absolutePath)
                    ?: throw IllegalStateException("Failed to decode HEIF/AVIF image")
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            val srcWidth = bounds.outWidth
            val srcHeight = bounds.outHeight
            if (srcWidth <= 0 || srcHeight <= 0) {
                throw IllegalStateException("Unable to determine image dimensions")
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inPreferredConfig = if (options.config == Bitmap.Config.HARDWARE) {
                    Bitmap.Config.ARGB_8888
                } else {
                    options.config
                }
                inPremultiplied = options.premultipliedAlpha
                if (options.size != Size.ORIGINAL) {
                    val dstWidth = (options.size.width as? Dimension.Pixels)?.px ?: srcWidth
                    val dstHeight = (options.size.height as? Dimension.Pixels)?.px ?: srcHeight
                    inSampleSize = DecodeUtils.calculateInSampleSize(
                        srcWidth = srcWidth,
                        srcHeight = srcHeight,
                        dstWidth = dstWidth,
                        dstHeight = dstHeight,
                        scale = options.scale
                    )
                    isSampled = inSampleSize > 1
                }
            }
            BitmapFactory.decodeFile(file.absolutePath, decodeOpts)
                ?: throw IllegalStateException("BitmapFactory failed to decode file")
        }

        return DecodeResult(
            drawable = BitmapDrawable(options.context.resources, bitmap),
            isSampled = isSampled
        )
    }

    private fun computeScaleMultiplier(
        srcWidth: Int,
        srcHeight: Int,
        targetSize: Size,
        scale: Scale
    ): Double {
        if (srcWidth <= 0 || srcHeight <= 0 || targetSize == Size.ORIGINAL) return 1.0
        val dstWidth = (targetSize.width as? Dimension.Pixels)?.px
        val dstHeight = (targetSize.height as? Dimension.Pixels)?.px
        val multiplier = when {
            dstWidth != null && dstHeight != null -> {
                val widthRatio = dstWidth.toDouble() / srcWidth.toDouble()
                val heightRatio = dstHeight.toDouble() / srcHeight.toDouble()
                when (scale) {
                    Scale.FILL -> maxOf(widthRatio, heightRatio)
                    Scale.FIT -> minOf(widthRatio, heightRatio)
                }
            }
            dstWidth != null -> dstWidth.toDouble() / srcWidth.toDouble()
            dstHeight != null -> dstHeight.toDouble() / srcHeight.toDouble()
            else -> 1.0
        }
        return multiplier.coerceAtMost(1.0)
    }

    private fun looksLikeMarkupText(file: File): Boolean = runCatching {
        FileInputStream(file).use { input ->
            val buf = ByteArray(64)
            val read = input.read(buf)
            if (read <= 0) return@use true
            val prefix = String(buf, 0, read, Charsets.UTF_8).trimStart().lowercase()
            prefix.startsWith("<!doctype") ||
                prefix.startsWith("<html") ||
                prefix.startsWith("<head") ||
                prefix.startsWith("<?xml") ||
                prefix.startsWith("<svg") ||
                prefix.startsWith("{")
        }
    }.getOrDefault(false)

    class Factory : Decoder.Factory {
        override fun create(
            result: SourceResult,
            options: Options,
            imageLoader: ImageLoader
        ): Decoder? {
            val mime = result.mimeType?.lowercase().orEmpty()
            val isHeifFamily = mime in setOf("image/heic", "image/heif", "image/avif")
            if (!isHeifFamily) {
                return null
            }
            return SeekableImageDecoder(result.source, options)
        }
    }
}

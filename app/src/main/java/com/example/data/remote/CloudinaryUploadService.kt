package com.example.data.remote

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class CloudinaryConfig(
    val cloudName: String,
    val uploadPreset: String
) {
    val isConfigured: Boolean
        get() = cloudName.isNotBlank() &&
            uploadPreset.isNotBlank() &&
            !cloudName.startsWith("YOUR_", ignoreCase = true) &&
            !uploadPreset.startsWith("YOUR_", ignoreCase = true)

    companion object {
        fun fromBuildConfig(): CloudinaryConfig {
            val cloud = runCatching { BuildConfig.CLOUDINARY_CLOUD_NAME }
                .getOrDefault("")
                .trim()
                .trim('"', '\'')
                .takeIf { !it.startsWith("YOUR_", ignoreCase = true) }
                .orEmpty()
            val preset = runCatching { BuildConfig.CLOUDINARY_UPLOAD_PRESET }
                .getOrDefault("")
                .trim()
                .trim('"', '\'')
                .takeIf { !it.startsWith("YOUR_", ignoreCase = true) }
                .orEmpty()
            return CloudinaryConfig(cloudName = cloud, uploadPreset = preset)
        }
    }
}

sealed class CloudinaryUploadResult {
    data class Success(val secureUrl: String, val publicId: String) : CloudinaryUploadResult()
    data class Error(val message: String) : CloudinaryUploadResult()
}

/**
 * Handles unsigned image uploads directly to Cloudinary without storing any private API secret
 * in the client app. Uses OkHttp multipart/form-data upload against the official upload endpoint.
 */
object CloudinaryUploadService {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
            .build()
    }

    fun isValidImageUrl(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return false
        return trimmed.startsWith("https://", ignoreCase = true) &&
            !trimmed.contains(' ') &&
            trimmed.length >= 12
    }

    suspend fun uploadAvatarJpeg(
        jpegBytes: ByteArray,
        config: CloudinaryConfig,
        folder: String = "ahc_physics/avatars"
    ): CloudinaryUploadResult = withContext(Dispatchers.IO) {
        if (!config.isConfigured) {
            return@withContext CloudinaryUploadResult.Error(
                "Cloudinary Cloud Name ও Unsigned Upload Preset সেট করা হয়নি"
            )
        }
        val cleanCloud = config.cloudName.trim()
        val cleanPreset = config.uploadPreset.trim()
        if (!Regex("^[a-zA-Z0-9_-]{2,80}$").matches(cleanCloud)) {
            return@withContext CloudinaryUploadResult.Error("সঠিক Cloudinary Cloud Name দিন")
        }

        val endpoint = "https://api.cloudinary.com/v1_1/$cleanCloud/image/upload"
        val fileBody = jpegBytes.toRequestBody("image/jpeg".toMediaType())
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("upload_preset", cleanPreset)
            .addFormDataPart("folder", folder)
            .addFormDataPart("file", "student_avatar.jpg", fileBody)
            .build()

        val request = Request.Builder()
            .url(endpoint)
            .post(requestBody)
            .build()

        runCatching {
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val serverError = runCatching {
                        JSONObject(raw).optJSONObject("error")?.optString("message").orEmpty()
                    }.getOrDefault("")
                    val msg = serverError.ifBlank { "Cloudinary আপলোড ব্যর্থ (${response.code})" }
                    return@withContext CloudinaryUploadResult.Error(msg)
                }
                val obj = JSONObject(raw)
                val secureUrl = obj.optString("secure_url", "").trim()
                val publicId = obj.optString("public_id", "").trim()
                if (secureUrl.startsWith("https://", ignoreCase = true)) {
                    CloudinaryUploadResult.Success(secureUrl = secureUrl, publicId = publicId)
                } else {
                    CloudinaryUploadResult.Error("আপলোড সম্পন্ন হয়েছে কিন্তু ছবির লিংক পাওয়া যায়নি")
                }
            }
        }.getOrElse { ex ->
            CloudinaryUploadResult.Error(
                ex.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "ইন্টারনেট সংযোগ সমস্যা, পরে আবার চেষ্টা করুন"
            )
        }
    }
}

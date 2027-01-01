package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import com.example.di.AppContainer
import com.example.util.SeekableImageDecoder
import com.example.worker.SyncScheduler
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class AHCPhysicsApplication : Application(), ImageLoaderFactory {

    lateinit var container: AppContainer
        private set

    private val backgroundErrorHandler = CoroutineExceptionHandler { _, _ ->
        // Prevent non-fatal background sync/scheduling failures from crashing the app process.
    }

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO + backgroundErrorHandler)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        applicationScope.launch {
            runCatching {
                val prefs = container.preferencesRepository.getSnapshot()
                SyncScheduler.schedulePeriodicSync(
                    context = this@AHCPhysicsApplication,
                    enabled = prefs.autoSyncEnabled,
                    intervalHours = prefs.syncIntervalHours
                )
            }
            // Offline realtime widget alarms run independently of network connectivity.
            runCatching {
                com.example.widget.WidgetRealtimeAlarmScheduler.scheduleNext(this@AHCPhysicsApplication)
            }
        }
    }

    override fun newImageLoader(): ImageLoader {
        val imageHttpClient = OkHttpClient.Builder()
            .connectionPool(okhttp3.ConnectionPool(8, 5, TimeUnit.MINUTES))
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .followRedirects(true)
            .followSslRedirects(true)
            .addInterceptor { chain ->
                val req = chain.request()
                val builder = req.newBuilder()
                if (req.header("Accept") == null) {
                    builder.header("Accept", "image/avif,image/webp,image/apng,image/jpeg,image/png,image/*;q=0.8")
                }
                if (req.header("User-Agent") == null) {
                    builder.header(
                        "User-Agent",
                        "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                    )
                }
                chain.proceed(builder.build())
            }
            .build()

        return ImageLoader.Builder(this)
            .okHttpClient(imageHttpClient)
            .allowRgb565(true)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .respectCacheHeaders(false)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("coil_image_cache"))
                    .maxSizeBytes(120L * 1024L * 1024L)
                    .build()
            }
            .components {
                add(SeekableImageDecoder.Factory())
            }
            .crossfade(false)
            .build()
    }
}

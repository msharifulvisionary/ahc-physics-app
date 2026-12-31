package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.di.AppContainer
import com.example.util.SeekableImageDecoder
import com.example.worker.SyncScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class AHCPhysicsApplication : Application(), ImageLoaderFactory {

    lateinit var container: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        applicationScope.launch {
            val prefs = container.preferencesRepository.getSnapshot()
            SyncScheduler.schedulePeriodicSync(
                context = this@AHCPhysicsApplication,
                enabled = prefs.autoSyncEnabled,
                intervalHours = prefs.syncIntervalHours
            )
        }
    }

    override fun newImageLoader(): ImageLoader {
        val imageHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .followRedirects(true)
            .addInterceptor { chain ->
                val req = chain.request()
                val updated = if (req.header("Accept") == null) {
                    req.newBuilder()
                        .header("Accept", "image/jpeg, image/png, image/webp, image/*;q=0.8")
                        .build()
                } else {
                    req
                }
                chain.proceed(updated)
            }
            .build()

        return ImageLoader.Builder(this)
            .okHttpClient(imageHttpClient)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("coil_image_cache"))
                    .maxSizeBytes(80L * 1024L * 1024L)
                    .build()
            }
            .components {
                add(SeekableImageDecoder.Factory())
            }
            .crossfade(true)
            .build()
    }
}

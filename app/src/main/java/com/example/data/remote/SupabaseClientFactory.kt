package com.example.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object SupabaseClientFactory {

    private val sharedMoshi: Moshi by lazy {
        Moshi.Builder()
            .add(FlexibleIdAdapter())
            .add(RawJsonStringAdapter())
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val sharedPool: okhttp3.ConnectionPool by lazy {
        okhttp3.ConnectionPool(8, 5, TimeUnit.MINUTES)
    }

    private fun buildMoshi(): Moshi = sharedMoshi

    fun createSupabaseApi(config: SupabaseConfig, debugLogging: Boolean): SupabaseApiService? {
        if (!config.isSupabaseConfigured) return null

        val okHttp = OkHttpClient.Builder()
            .connectionPool(sharedPool)
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("apikey", config.publishableKey)
                    .header("Authorization", "Bearer ${config.publishableKey}")
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(req)
            }
            .apply {
                if (debugLogging) {
                    addInterceptor(HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BASIC
                    })
                }
            }
            .build()

        return Retrofit.Builder()
            .baseUrl(config.restBaseUrl)
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(buildMoshi()))
            .build()
            .create(SupabaseApiService::class.java)
    }

    fun createUpdateCheckApi(): UpdateCheckApiService {
        val okHttp = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("Cache-Control", "no-cache, no-store, must-revalidate")
                    .header("Pragma", "no-cache")
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(req)
            }
            .build()

        return Retrofit.Builder()
            .baseUrl(AppEndpoints.WEBSITE_BASE_URL)
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(buildMoshi()))
            .build()
            .create(UpdateCheckApiService::class.java)
    }

    fun createWeatherApi(): WeatherApiService {
        val okHttp = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("Accept", "application/json")
                    .header("User-Agent", "AHCPhysicsAndroid/1.0")
                    .build()
                chain.proceed(req)
            }
            .build()

        return Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(buildMoshi()))
            .build()
            .create(WeatherApiService::class.java)
    }

    fun createGoogleCalendarApi(): GoogleCalendarApiService {
        val okHttp = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(AppEndpoints.GOOGLE_CALENDAR_BASE_URL)
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(buildMoshi()))
            .build()
            .create(GoogleCalendarApiService::class.java)
    }
}

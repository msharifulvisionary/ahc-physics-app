package com.example.di

import android.content.Context
import com.example.BuildConfig
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.remote.SupabaseClientFactory
import com.example.data.remote.SupabaseConfig
import com.example.data.repository.AcademicRepository
import com.example.data.repository.OfflineFirstAcademicRepository
import com.example.data.repository.StudentPortalRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val supabaseConfig: SupabaseConfig = SupabaseConfig.fromBuildConfig()
    val database: AppDatabase = AppDatabase.getInstance(appContext)
    val preferencesRepository: PreferencesRepository = PreferencesRepository(appContext)

    private val supabaseApi = SupabaseClientFactory.createSupabaseApi(
        config = supabaseConfig,
        debugLogging = BuildConfig.DEBUG
    )
    private val updateCheckApi = SupabaseClientFactory.createUpdateCheckApi()
    private val weatherApi = SupabaseClientFactory.createWeatherApi()
    private val googleCalendarApi = SupabaseClientFactory.createGoogleCalendarApi()

    val academicRepository: AcademicRepository = OfflineFirstAcademicRepository(
        context = appContext,
        dao = database.academicDao(),
        preferencesRepository = preferencesRepository,
        supabaseConfig = supabaseConfig,
        supabaseApi = supabaseApi,
        updateCheckApi = updateCheckApi,
        weatherApi = weatherApi,
        googleCalendarApi = googleCalendarApi
    )

    val studentPortalRepository: StudentPortalRepository = StudentPortalRepository(
        context = appContext,
        dao = database.academicDao(),
        supabaseConfig = supabaseConfig,
        supabaseApi = supabaseApi
    )
}

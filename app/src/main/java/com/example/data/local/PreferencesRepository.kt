package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AcademicYear
import com.example.domain.model.BoguraWeatherInfo
import com.example.domain.model.UserPreferences
import com.example.domain.model.WidgetThemeMode
import com.example.domain.model.WidgetType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.ahcPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ahc_physics_preferences"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val ACADEMIC_YEAR = stringPreferencesKey("academic_year")
        val ACADEMIC_SESSION = stringPreferencesKey("academic_session")
        val SHOW_PRACTICAL_SEPARATELY = booleanPreferencesKey("show_practical_separately")
        val SHOW_TEACHER_AND_ROOM = booleanPreferencesKey("show_teacher_and_room")
        val IMPORTANT_NOTICES_ONLY = booleanPreferencesKey("important_notices_only")
        val AUTO_SYNC_ENABLED = booleanPreferencesKey("auto_sync_enabled")
        val SYNC_INTERVAL_HOURS = intPreferencesKey("sync_interval_hours")
        val COMPACT_WIDGET_MODE = booleanPreferencesKey("compact_widget_mode")
        val WIDGET_THEME_MODE = stringPreferencesKey("widget_theme_mode")
        val WIDGET_OPACITY = doublePreferencesKey("widget_opacity")
        val LIVE_CLASS_NOTIFICATION_ENABLED = booleanPreferencesKey("live_class_notification_enabled")
        val AUTO_EXAM_MODE_ENABLED = booleanPreferencesKey("auto_exam_mode_enabled")
        val MARQUEE_DURATION_SEC = intPreferencesKey("marquee_duration_sec")

        fun widgetThemeOverrideKey(type: WidgetType) =
            stringPreferencesKey("widget_theme_override_${type.key}")

        val WEATHER_TEMP_C = doublePreferencesKey("weather_temp_c")
        val WEATHER_CODE = intPreferencesKey("weather_code")
        val WEATHER_WIND_KMH = doublePreferencesKey("weather_wind_kmh")
        val WEATHER_SUNRISE = stringPreferencesKey("weather_sunrise")
        val WEATHER_SUNSET = stringPreferencesKey("weather_sunset")
        val WEATHER_UPDATED_AT = longPreferencesKey("weather_updated_at")

        val AUTO_UPDATE_CHECK_ENABLED = booleanPreferencesKey("auto_update_check_enabled")
        val LAST_UPDATE_CHECK_EPOCH_MS = longPreferencesKey("last_update_check_epoch_ms")
        val LAST_NOTIFIED_UPDATE_VERSION_CODE = intPreferencesKey("last_notified_update_version_code")
        val ACTIVE_UPDATE_DOWNLOAD_ID = longPreferencesKey("active_update_download_id")
        val ACTIVE_UPDATE_DOWNLOAD_VERSION = stringPreferencesKey("active_update_download_version")
        val ACTIVE_UPDATE_DOWNLOAD_SHA256 = stringPreferencesKey("active_update_download_sha256")
        val ACTIVE_UPDATE_DOWNLOAD_FILENAME = stringPreferencesKey("active_update_download_filename")
    }

    val autoUpdateCheckEnabledFlow: Flow<Boolean> = context.ahcPreferencesDataStore.data.map { prefs ->
        prefs[Keys.AUTO_UPDATE_CHECK_ENABLED] ?: true
    }

    val lastUpdateCheckEpochMsFlow: Flow<Long> = context.ahcPreferencesDataStore.data.map { prefs ->
        prefs[Keys.LAST_UPDATE_CHECK_EPOCH_MS] ?: 0L
    }

    val preferencesFlow: Flow<UserPreferences> = context.ahcPreferencesDataStore.data.map { prefs ->
        UserPreferences(
            academicYear = AcademicYear.fromCode(prefs[Keys.ACADEMIC_YEAR] ?: AcademicYear.FIRST.code),
            academicSession = prefs[Keys.ACADEMIC_SESSION] ?: UserPreferences.DEFAULT_SESSION,
            showPracticalSeparately = prefs[Keys.SHOW_PRACTICAL_SEPARATELY] ?: true,
            showTeacherAndRoom = prefs[Keys.SHOW_TEACHER_AND_ROOM] ?: true,
            importantNoticesOnly = prefs[Keys.IMPORTANT_NOTICES_ONLY] ?: false,
            autoSyncEnabled = prefs[Keys.AUTO_SYNC_ENABLED] ?: true,
            syncIntervalHours = prefs[Keys.SYNC_INTERVAL_HOURS] ?: 2,
            compactWidgetMode = prefs[Keys.COMPACT_WIDGET_MODE] ?: false,
            widgetTheme = WidgetThemeMode.fromCode(prefs[Keys.WIDGET_THEME_MODE]),
            widgetOpacity = (prefs[Keys.WIDGET_OPACITY]?.toFloat() ?: 0.96f).coerceIn(0.40f, 1.0f),
            liveClassNotificationEnabled = prefs[Keys.LIVE_CLASS_NOTIFICATION_ENABLED] ?: false,
            autoExamModeEnabled = prefs[Keys.AUTO_EXAM_MODE_ENABLED] ?: true,
            widgetThemeOverrides = buildMap {
                WidgetType.entries.forEach { type ->
                    val raw = prefs[Keys.widgetThemeOverrideKey(type)]
                    if (!raw.isNullOrBlank()) {
                        put(type, WidgetThemeMode.fromCode(raw))
                    }
                }
            }
        )
    }

    val marqueeDurationFlow: Flow<Int> = context.ahcPreferencesDataStore.data.map { prefs ->
        (prefs[Keys.MARQUEE_DURATION_SEC] ?: 45).coerceIn(10, 180)
    }

    val weatherFlow: Flow<BoguraWeatherInfo> = context.ahcPreferencesDataStore.data.map { prefs ->
        BoguraWeatherInfo(
            temperatureC = prefs[Keys.WEATHER_TEMP_C] ?: 0.0,
            weatherCode = prefs[Keys.WEATHER_CODE],
            windSpeedKmh = prefs[Keys.WEATHER_WIND_KMH] ?: 0.0,
            sunriseIso = prefs[Keys.WEATHER_SUNRISE].orEmpty(),
            sunsetIso = prefs[Keys.WEATHER_SUNSET].orEmpty(),
            updatedAtEpochMs = prefs[Keys.WEATHER_UPDATED_AT] ?: 0L
        )
    }

    suspend fun getSnapshot(): UserPreferences = preferencesFlow.first()

    suspend fun isAutoUpdateCheckEnabled(): Boolean = autoUpdateCheckEnabledFlow.first()

    suspend fun getLastUpdateCheckEpochMs(): Long = lastUpdateCheckEpochMsFlow.first()

    suspend fun getLastNotifiedUpdateVersionCode(): Int =
        context.ahcPreferencesDataStore.data.first()[Keys.LAST_NOTIFIED_UPDATE_VERSION_CODE] ?: 0

    suspend fun setAutoUpdateCheckEnabled(enabled: Boolean) {
        context.ahcPreferencesDataStore.edit { it[Keys.AUTO_UPDATE_CHECK_ENABLED] = enabled }
    }

    suspend fun setLastUpdateCheckEpochMs(epochMs: Long) {
        context.ahcPreferencesDataStore.edit { it[Keys.LAST_UPDATE_CHECK_EPOCH_MS] = epochMs }
    }

    suspend fun setLastNotifiedUpdateVersionCode(versionCode: Int) {
        context.ahcPreferencesDataStore.edit { it[Keys.LAST_NOTIFIED_UPDATE_VERSION_CODE] = versionCode }
    }

    data class PersistedUpdateDownload(
        val downloadId: Long,
        val versionName: String,
        val expectedSha256: String,
        val fileName: String
    )

    suspend fun getActiveUpdateDownload(): PersistedUpdateDownload? {
        val prefs = context.ahcPreferencesDataStore.data.first()
        val id = prefs[Keys.ACTIVE_UPDATE_DOWNLOAD_ID] ?: -1L
        if (id <= 0L) return null
        return PersistedUpdateDownload(
            downloadId = id,
            versionName = prefs[Keys.ACTIVE_UPDATE_DOWNLOAD_VERSION].orEmpty(),
            expectedSha256 = prefs[Keys.ACTIVE_UPDATE_DOWNLOAD_SHA256].orEmpty(),
            fileName = prefs[Keys.ACTIVE_UPDATE_DOWNLOAD_FILENAME].orEmpty()
        )
    }

    suspend fun setActiveUpdateDownload(
        downloadId: Long,
        versionName: String,
        expectedSha256: String,
        fileName: String
    ) {
        context.ahcPreferencesDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_UPDATE_DOWNLOAD_ID] = downloadId
            prefs[Keys.ACTIVE_UPDATE_DOWNLOAD_VERSION] = versionName
            prefs[Keys.ACTIVE_UPDATE_DOWNLOAD_SHA256] = expectedSha256
            prefs[Keys.ACTIVE_UPDATE_DOWNLOAD_FILENAME] = fileName
        }
    }

    suspend fun clearActiveUpdateDownload() {
        context.ahcPreferencesDataStore.edit { prefs ->
            prefs.remove(Keys.ACTIVE_UPDATE_DOWNLOAD_ID)
            prefs.remove(Keys.ACTIVE_UPDATE_DOWNLOAD_VERSION)
            prefs.remove(Keys.ACTIVE_UPDATE_DOWNLOAD_SHA256)
            prefs.remove(Keys.ACTIVE_UPDATE_DOWNLOAD_FILENAME)
        }
    }

    suspend fun setAcademicYear(year: AcademicYear) {
        context.ahcPreferencesDataStore.edit { it[Keys.ACADEMIC_YEAR] = year.code }
    }

    suspend fun setAcademicSession(session: String) {
        context.ahcPreferencesDataStore.edit { it[Keys.ACADEMIC_SESSION] = session }
    }

    suspend fun setShowPracticalSeparately(enabled: Boolean) {
        context.ahcPreferencesDataStore.edit { it[Keys.SHOW_PRACTICAL_SEPARATELY] = enabled }
    }

    suspend fun setShowTeacherAndRoom(enabled: Boolean) {
        context.ahcPreferencesDataStore.edit { it[Keys.SHOW_TEACHER_AND_ROOM] = enabled }
    }

    suspend fun setImportantNoticesOnly(enabled: Boolean) {
        context.ahcPreferencesDataStore.edit { it[Keys.IMPORTANT_NOTICES_ONLY] = enabled }
    }

    suspend fun setAutoSyncEnabled(enabled: Boolean) {
        context.ahcPreferencesDataStore.edit { it[Keys.AUTO_SYNC_ENABLED] = enabled }
    }

    suspend fun setSyncIntervalHours(hours: Int) {
        context.ahcPreferencesDataStore.edit { it[Keys.SYNC_INTERVAL_HOURS] = hours }
    }

    suspend fun setCompactWidgetMode(compact: Boolean) {
        context.ahcPreferencesDataStore.edit { it[Keys.COMPACT_WIDGET_MODE] = compact }
    }

    suspend fun setWidgetTheme(theme: WidgetThemeMode) {
        context.ahcPreferencesDataStore.edit { it[Keys.WIDGET_THEME_MODE] = theme.code }
    }

    suspend fun setWidgetOpacity(opacity: Float) {
        context.ahcPreferencesDataStore.edit {
            it[Keys.WIDGET_OPACITY] = opacity.coerceIn(0.40f, 1.0f).toDouble()
        }
    }

    suspend fun setLiveClassNotificationEnabled(enabled: Boolean) {
        context.ahcPreferencesDataStore.edit {
            it[Keys.LIVE_CLASS_NOTIFICATION_ENABLED] = enabled
        }
    }

    suspend fun setAutoExamModeEnabled(enabled: Boolean) {
        context.ahcPreferencesDataStore.edit {
            it[Keys.AUTO_EXAM_MODE_ENABLED] = enabled
        }
    }

    suspend fun setWidgetThemeOverride(type: WidgetType, theme: WidgetThemeMode?) {
        context.ahcPreferencesDataStore.edit { prefs ->
            val key = Keys.widgetThemeOverrideKey(type)
            if (theme == null) {
                prefs.remove(key)
            } else {
                prefs[key] = theme.code
            }
        }
    }

    suspend fun setMarqueeDurationSeconds(seconds: Int) {
        context.ahcPreferencesDataStore.edit {
            it[Keys.MARQUEE_DURATION_SEC] = seconds.coerceIn(10, 180)
        }
    }

    suspend fun saveBoguraWeather(info: BoguraWeatherInfo) {
        context.ahcPreferencesDataStore.edit { prefs ->
            prefs[Keys.WEATHER_TEMP_C] = info.temperatureC
            if (info.weatherCode != null) {
                prefs[Keys.WEATHER_CODE] = info.weatherCode
            } else {
                prefs.remove(Keys.WEATHER_CODE)
            }
            prefs[Keys.WEATHER_WIND_KMH] = info.windSpeedKmh
            prefs[Keys.WEATHER_SUNRISE] = info.sunriseIso
            prefs[Keys.WEATHER_SUNSET] = info.sunsetIso
            prefs[Keys.WEATHER_UPDATED_AT] = info.updatedAtEpochMs
        }
    }
}

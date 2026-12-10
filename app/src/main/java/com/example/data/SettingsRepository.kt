package com.example.data

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.calendar.CalendarSystem
import com.example.i18n.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sk_calendar_prefs")

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class WeekStart(val dayOfWeekIndex: Int) {
    SATURDAY(0),
    SUNDAY(1),
    MONDAY(2)
}

enum class BackgroundPreset {
    MOTION_AURORA,
    MOTION_STARS,
    MOTION_DAWN,
    PHOTO_HINDUKUSH,
    PHOTO_EMERALD,
    PHOTO_MEADOW,
    CLEAN_SOLID,
    CUSTOM_PHOTO,
    CUSTOM_VIDEO
}

data class UserSettings(
    val language: AppLanguage = AppLanguage.PASHTO,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val primaryCalendar: CalendarSystem = CalendarSystem.SHAMSI,
    val weekStart: WeekStart = WeekStart.SATURDAY,
    val hijriOffsetDays: Int = 0,
    val is24HourClock: Boolean = false,
    val showAnalogClock: Boolean = true,
    val backgroundPreset: BackgroundPreset = BackgroundPreset.MOTION_AURORA,
    val customMediaPath: String = "",
    val backgroundDim: Float = 0.42f,
    val dailyNotifEnabled: Boolean = true,
    val dailyNotifHour: Int = 7,
    val dailyNotifMinute: Int = 0,
    val persistentNotifEnabled: Boolean = false
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PRIMARY_CALENDAR = stringPreferencesKey("primary_calendar")
        val WEEK_START = stringPreferencesKey("week_start")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val IS_24_HOUR = booleanPreferencesKey("is_24_hour")
        val SHOW_ANALOG = booleanPreferencesKey("show_analog")
        val BG_PRESET = stringPreferencesKey("bg_preset")
        val CUSTOM_MEDIA_PATH = stringPreferencesKey("custom_media_path")
        val BG_DIM = floatPreferencesKey("bg_dim")
        val DAILY_NOTIF_ENABLED = booleanPreferencesKey("daily_notif_enabled")
        val DAILY_NOTIF_HOUR = intPreferencesKey("daily_notif_hour")
        val DAILY_NOTIF_MINUTE = intPreferencesKey("daily_notif_minute")
        val PERSISTENT_NOTIF = booleanPreferencesKey("persistent_notif")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            language = prefs[Keys.LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() } ?: AppLanguage.PASHTO,
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            primaryCalendar = prefs[Keys.PRIMARY_CALENDAR]?.let { runCatching { CalendarSystem.valueOf(it) }.getOrNull() } ?: CalendarSystem.SHAMSI,
            weekStart = prefs[Keys.WEEK_START]?.let { runCatching { WeekStart.valueOf(it) }.getOrNull() } ?: WeekStart.SATURDAY,
            hijriOffsetDays = (prefs[Keys.HIJRI_OFFSET] ?: 0).coerceIn(-2, 2),
            is24HourClock = prefs[Keys.IS_24_HOUR] ?: false,
            showAnalogClock = prefs[Keys.SHOW_ANALOG] ?: true,
            backgroundPreset = prefs[Keys.BG_PRESET]?.let { runCatching { BackgroundPreset.valueOf(it) }.getOrNull() } ?: BackgroundPreset.MOTION_AURORA,
            customMediaPath = prefs[Keys.CUSTOM_MEDIA_PATH] ?: "",
            backgroundDim = (prefs[Keys.BG_DIM] ?: 0.42f).coerceIn(0.15f, 0.85f),
            dailyNotifEnabled = prefs[Keys.DAILY_NOTIF_ENABLED] ?: true,
            dailyNotifHour = (prefs[Keys.DAILY_NOTIF_HOUR] ?: 7).coerceIn(0, 23),
            dailyNotifMinute = (prefs[Keys.DAILY_NOTIF_MINUTE] ?: 0).coerceIn(0, 59),
            persistentNotifEnabled = prefs[Keys.PERSISTENT_NOTIF] ?: false
        )
    }

    suspend fun getSettingsOnce(): UserSettings = settingsFlow.first()

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setPrimaryCalendar(system: CalendarSystem) {
        context.dataStore.edit { it[Keys.PRIMARY_CALENDAR] = system.name }
    }

    suspend fun setWeekStart(start: WeekStart) {
        context.dataStore.edit { it[Keys.WEEK_START] = start.name }
    }

    suspend fun setHijriOffset(offset: Int) {
        context.dataStore.edit { it[Keys.HIJRI_OFFSET] = offset.coerceIn(-2, 2) }
    }

    suspend fun set24HourClock(enabled: Boolean) {
        context.dataStore.edit { it[Keys.IS_24_HOUR] = enabled }
    }

    suspend fun setShowAnalogClock(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_ANALOG] = show }
    }

    suspend fun setBackgroundPreset(preset: BackgroundPreset) {
        context.dataStore.edit { it[Keys.BG_PRESET] = preset.name }
    }

    suspend fun setBackgroundDim(dim: Float) {
        context.dataStore.edit { it[Keys.BG_DIM] = dim.coerceIn(0.15f, 0.85f) }
    }

    suspend fun setDailyNotif(enabled: Boolean, hour: Int? = null, minute: Int? = null) {
        context.dataStore.edit {
            it[Keys.DAILY_NOTIF_ENABLED] = enabled
            if (hour != null) it[Keys.DAILY_NOTIF_HOUR] = hour.coerceIn(0, 23)
            if (minute != null) it[Keys.DAILY_NOTIF_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setPersistentNotif(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PERSISTENT_NOTIF] = enabled }
    }

    suspend fun saveCustomMedia(uri: Uri, isVideo: Boolean): Boolean = withContext(Dispatchers.IO) {
        try {
            val fileName = if (isVideo) "custom_bg_video.mp4" else "custom_bg_image.jpg"
            val destFile = File(context.filesDir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext false

            context.dataStore.edit {
                it[Keys.CUSTOM_MEDIA_PATH] = destFile.absolutePath
                it[Keys.BG_PRESET] = if (isVideo) {
                    BackgroundPreset.CUSTOM_VIDEO.name
                } else {
                    BackgroundPreset.CUSTOM_PHOTO.name
                }
            }
            true
        } catch (_: Exception) {
            false
        }
    }
}

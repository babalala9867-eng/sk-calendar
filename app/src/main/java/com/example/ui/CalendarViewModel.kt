package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.calendar.CalendarSystem
import com.example.calendar.TripleCalendar
import com.example.data.AppDatabase
import com.example.data.BackgroundPreset
import com.example.data.CalendarEventEntity
import com.example.data.EventRepository
import com.example.data.SettingsRepository
import com.example.data.ThemeMode
import com.example.data.UserSettings
import com.example.data.WeekStart
import com.example.i18n.AppLanguage
import com.example.notifications.NotificationHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepo = SettingsRepository(application)
    private val eventRepo = EventRepository(AppDatabase.getInstance(application).calendarEventDao())

    val settings: StateFlow<UserSettings> = settingsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    private val _selectedJdn = MutableStateFlow(TripleCalendar.todayJdn())
    val selectedJdn: StateFlow<Int> = _selectedJdn

    // (year, month) currently displayed for the active primaryCalendar
    private val _viewedYearMonth = MutableStateFlow(
        TripleCalendar.fromJdn(TripleCalendar.todayJdn(), 0)
            .dateFor(CalendarSystem.SHAMSI)
            .let { it.year to it.month }
    )
    val viewedYearMonth: StateFlow<Pair<Int, Int>> = _viewedYearMonth

    val eventsForSelectedDay: StateFlow<List<CalendarEventEntity>> = _selectedJdn
        .flatMapLatest { jdn -> eventRepo.getEventsForJdn(jdn) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val eventsForViewedMonth: StateFlow<Map<Int, List<CalendarEventEntity>>> = combine(
        _viewedYearMonth,
        settings
    ) { (year, month), currentSettings ->
        val sys = currentSettings.primaryCalendar
        val offset = currentSettings.hijriOffsetDays
        val len = TripleCalendar.monthLength(sys, year, month)
        val startJdn = TripleCalendar.toJdn(sys, year, month, 1, offset)
        val endJdn = startJdn + len - 1
        startJdn to endJdn
    }.flatMapLatest { (startJdn, endJdn) ->
        eventRepo.getEventsBetweenJdn(startJdn, endJdn).map { list ->
            list.groupBy { it.jdn }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val upcomingEvents: StateFlow<List<CalendarEventEntity>> =
        eventRepo.getUpcomingEvents(TripleCalendar.todayJdn())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            val initialSettings = settingsRepo.getSettingsOnce()
            val today = TripleCalendar.fromJdn(TripleCalendar.todayJdn(), initialSettings.hijriOffsetDays)
            val d = today.dateFor(initialSettings.primaryCalendar)
            _viewedYearMonth.value = d.year to d.month
        }
    }

    fun selectDay(jdn: Int) {
        _selectedJdn.value = jdn
    }

    fun jumpToDate(jdn: Int) {
        _selectedJdn.value = jdn
        val s = settings.value
        val d = TripleCalendar.fromJdn(jdn, s.hijriOffsetDays).dateFor(s.primaryCalendar)
        _viewedYearMonth.value = d.year to d.month
    }

    fun jumpToToday() {
        jumpToDate(TripleCalendar.todayJdn())
    }

    fun previousMonth() {
        val (y, m) = _viewedYearMonth.value
        _viewedYearMonth.value = if (m <= 1) (y - 1) to 12 else y to (m - 1)
    }

    fun nextMonth() {
        val (y, m) = _viewedYearMonth.value
        _viewedYearMonth.value = if (m >= 12) (y + 1) to 1 else y to (m + 1)
    }

    fun setPrimaryCalendar(system: CalendarSystem) {
        viewModelScope.launch {
            settingsRepo.setPrimaryCalendar(system)
            val currentTriple = TripleCalendar.fromJdn(_selectedJdn.value, settings.value.hijriOffsetDays)
            val d = currentTriple.dateFor(system)
            _viewedYearMonth.value = d.year to d.month
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            settingsRepo.setLanguage(language)
            val updated = settingsRepo.getSettingsOnce()
            NotificationHelper.syncPersistentDateNotification(getApplication(), updated)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepo.setThemeMode(mode) }
    }

    fun toggleQuickNightMode(currentlyDark: Boolean) {
        viewModelScope.launch {
            settingsRepo.setThemeMode(if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK)
        }
    }

    fun setWeekStart(weekStart: WeekStart) {
        viewModelScope.launch { settingsRepo.setWeekStart(weekStart) }
    }

    fun setHijriOffset(offset: Int) {
        viewModelScope.launch {
            settingsRepo.setHijriOffset(offset)
            val updated = settingsRepo.getSettingsOnce()
            if (updated.primaryCalendar == CalendarSystem.QAMARI) {
                val d = TripleCalendar.fromJdn(_selectedJdn.value, updated.hijriOffsetDays).qamari
                _viewedYearMonth.value = d.year to d.month
            }
            NotificationHelper.syncPersistentDateNotification(getApplication(), updated)
        }
    }

    fun set24HourClock(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.set24HourClock(enabled) }
    }

    fun setShowAnalogClock(show: Boolean) {
        viewModelScope.launch { settingsRepo.setShowAnalogClock(show) }
    }

    fun setBackgroundPreset(preset: BackgroundPreset) {
        viewModelScope.launch { settingsRepo.setBackgroundPreset(preset) }
    }

    fun setBackgroundDim(dim: Float) {
        viewModelScope.launch { settingsRepo.setBackgroundDim(dim) }
    }

    fun saveCustomMedia(uri: Uri, isVideo: Boolean) {
        viewModelScope.launch {
            settingsRepo.saveCustomMedia(uri, isVideo)
        }
    }

    fun updateDailyNotification(enabled: Boolean, hour: Int? = null, minute: Int? = null) {
        viewModelScope.launch {
            settingsRepo.setDailyNotif(enabled, hour, minute)
            val updated = settingsRepo.getSettingsOnce()
            NotificationHelper.scheduleDailyAlarm(getApplication(), updated)
        }
    }

    fun updatePersistentNotification(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setPersistentNotif(enabled)
            val updated = settingsRepo.getSettingsOnce()
            NotificationHelper.syncPersistentDateNotification(getApplication(), updated)
        }
    }

    fun sendTestNotification() {
        viewModelScope.launch {
            val current = settingsRepo.getSettingsOnce()
            NotificationHelper.showDailyDateNotification(getApplication(), current, notificationId = 1999)
        }
    }

    fun addEvent(
        jdn: Int,
        title: String,
        note: String,
        hour: Int,
        minute: Int,
        notifyEnabled: Boolean,
        colorIndex: Int
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val entity = CalendarEventEntity(
                jdn = jdn,
                title = title.trim(),
                note = note.trim(),
                hour = hour,
                minute = minute,
                notifyEnabled = notifyEnabled,
                colorIndex = colorIndex
            )
            val id = eventRepo.insert(entity)
            if (notifyEnabled) {
                NotificationHelper.scheduleEventAlarm(getApplication(), entity.copy(id = id))
            }
        }
    }

    fun deleteEvent(eventId: Long) {
        viewModelScope.launch {
            eventRepo.deleteById(eventId)
            NotificationHelper.cancelEventAlarm(getApplication(), eventId)
        }
    }
}

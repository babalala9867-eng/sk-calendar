package com.example

import android.app.Application
import com.example.data.SettingsRepository
import com.example.notifications.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SkCalendarApp : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
        appScope.launch {
            val settings = SettingsRepository(this@SkCalendarApp).getSettingsOnce()
            NotificationHelper.scheduleDailyAlarm(this@SkCalendarApp, settings)
            NotificationHelper.syncPersistentDateNotification(this@SkCalendarApp, settings)
        }
    }
}

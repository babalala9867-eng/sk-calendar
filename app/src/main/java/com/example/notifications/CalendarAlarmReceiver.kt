package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CalendarAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val type = intent.getStringExtra(NotificationHelper.EXTRA_TYPE)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = SettingsRepository(context).getSettingsOnce()
                when (type) {
                    NotificationHelper.TYPE_DAILY -> {
                        if (settings.dailyNotifEnabled) {
                            NotificationHelper.showDailyDateNotification(context, settings)
                            NotificationHelper.scheduleDailyAlarm(context, settings)
                        }
                        if (settings.persistentNotifEnabled) {
                            NotificationHelper.syncPersistentDateNotification(context, settings)
                        }
                    }
                    NotificationHelper.TYPE_EVENT -> {
                        val eventId = intent.getLongExtra(NotificationHelper.EXTRA_EVENT_ID, 0L)
                        val title = intent.getStringExtra(NotificationHelper.EXTRA_TITLE).orEmpty()
                        val note = intent.getStringExtra(NotificationHelper.EXTRA_NOTE).orEmpty()
                        if (title.isNotBlank()) {
                            NotificationHelper.showEventNotification(context, eventId, title, note)
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

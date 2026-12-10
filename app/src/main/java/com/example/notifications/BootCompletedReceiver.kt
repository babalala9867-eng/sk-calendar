package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.calendar.TripleCalendar
import com.example.data.AppDatabase
import com.example.data.EventRepository
import com.example.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = SettingsRepository(context).getSettingsOnce()
                NotificationHelper.scheduleDailyAlarm(context, settings)
                NotificationHelper.syncPersistentDateNotification(context, settings)

                val repo = EventRepository(AppDatabase.getInstance(context).calendarEventDao())
                val upcoming = repo.getAllNotifiableEventsOnce(TripleCalendar.todayJdn())
                upcoming.forEach { NotificationHelper.scheduleEventAlarm(context, it) }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

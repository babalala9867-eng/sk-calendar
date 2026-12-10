package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.calendar.CalendarSystem
import com.example.calendar.TripleCalendar
import com.example.data.CalendarEventEntity
import com.example.data.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import java.util.Calendar

object NotificationHelper {
    const val CHANNEL_DAILY_DATE = "sk_daily_date"
    const val CHANNEL_EVENT_REMINDER = "sk_event_reminder"
    const val CHANNEL_PERSISTENT_DATE = "sk_persistent_date"

    const val DAILY_NOTIFICATION_ID = 1001
    const val PERSISTENT_NOTIFICATION_ID = 1002
    private const val DAILY_ALARM_REQUEST_CODE = 5001

    const val EXTRA_TYPE = "notif_type"
    const val TYPE_DAILY = "daily"
    const val TYPE_EVENT = "event"
    const val EXTRA_EVENT_ID = "event_id"
    const val EXTRA_TITLE = "event_title"
    const val EXTRA_NOTE = "event_note"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val dailyChannel = NotificationChannel(
                CHANNEL_DAILY_DATE,
                "Daily Date Summary",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily Shamsi, Qamari, and Gregorian date notification"
            }

            val eventChannel = NotificationChannel(
                CHANNEL_EVENT_REMINDER,
                "Event & Note Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Scheduled calendar event reminders"
            }

            val persistentChannel = NotificationChannel(
                CHANNEL_PERSISTENT_DATE,
                "Status Bar Today Date",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows today's date in the notification shade"
                setShowBadge(false)
            }

            manager.createNotificationChannels(listOf(dailyChannel, eventChannel, persistentChannel))
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun openAppPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun showDailyDateNotification(context: Context, settings: UserSettings, notificationId: Int = DAILY_NOTIFICATION_ID) {
        if (!hasNotificationPermission(context)) return
        createChannels(context)

        val today = TripleCalendar.fromJdn(TripleCalendar.todayJdn(), settings.hijriOffsetDays)
        val lang = settings.language
        val weekday = AppStrings.weekdayFull(today.dayOfWeekIndex, lang)
        val primaryDate = AppStrings.formatDate(today.dateFor(settings.primaryCalendar), settings.primaryCalendar, lang)
        val title = if (lang == AppLanguage.PASHTO) {
            "نن: $weekday، $primaryDate"
        } else {
            "Today: $weekday, $primaryDate"
        }
        val body = buildString {
            append(AppStrings.formatDate(today.shamsi, CalendarSystem.SHAMSI, lang))
            append("  •  ")
            append(AppStrings.formatDate(today.qamari, CalendarSystem.QAMARI, lang))
            append("  •  ")
            append(AppStrings.formatDate(today.gregorian, CalendarSystem.GREGORIAN, lang))
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_DAILY_DATE)
            .setSmallIcon(R.drawable.ic_stat_calendar)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(openAppPendingIntent(context))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    fun syncPersistentDateNotification(context: Context, settings: UserSettings) {
        val nm = NotificationManagerCompat.from(context)
        if (!settings.persistentNotifEnabled || !hasNotificationPermission(context)) {
            nm.cancel(PERSISTENT_NOTIFICATION_ID)
            return
        }
        createChannels(context)

        val today = TripleCalendar.fromJdn(TripleCalendar.todayJdn(), settings.hijriOffsetDays)
        val lang = settings.language
        val weekday = AppStrings.weekdayFull(today.dayOfWeekIndex, lang)
        val shamsi = AppStrings.formatDate(today.shamsi, CalendarSystem.SHAMSI, lang)
        val qamari = AppStrings.formatDate(today.qamari, CalendarSystem.QAMARI, lang)
        val greg = AppStrings.formatDate(today.gregorian, CalendarSystem.GREGORIAN, lang)

        val notification = NotificationCompat.Builder(context, CHANNEL_PERSISTENT_DATE)
            .setSmallIcon(R.drawable.ic_stat_calendar)
            .setContentTitle("$weekday  •  $shamsi")
            .setContentText("$qamari  |  $greg")
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(openAppPendingIntent(context))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        nm.notify(PERSISTENT_NOTIFICATION_ID, notification)
    }

    fun showEventNotification(context: Context, eventId: Long, title: String, note: String) {
        if (!hasNotificationPermission(context)) return
        createChannels(context)

        val notification = NotificationCompat.Builder(context, CHANNEL_EVENT_REMINDER)
            .setSmallIcon(R.drawable.ic_stat_calendar)
            .setContentTitle(title)
            .setContentText(note.ifBlank { "SK Calendar" })
            .setContentIntent(openAppPendingIntent(context))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        NotificationManagerCompat.from(context).notify(2000 + (eventId.toInt() and 0x7FFF), notification)
    }

    fun scheduleDailyAlarm(context: Context, settings: UserSettings) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, CalendarAlarmReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, TYPE_DAILY)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            DAILY_ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
        if (!settings.dailyNotifEnabled) return

        val triggerCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, settings.dailyNotifHour)
            set(Calendar.MINUTE, settings.dailyNotifMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }

        scheduleAt(alarmManager, triggerCal.timeInMillis, pendingIntent)
    }

    fun scheduleEventAlarm(context: Context, event: CalendarEventEntity) {
        if (!event.notifyEnabled || event.id <= 0L) return
        val greg = TripleCalendar.jdnToGregorian(event.jdn)
        val triggerCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, greg.year)
            set(Calendar.MONTH, greg.month - 1)
            set(Calendar.DAY_OF_MONTH, greg.day)
            set(Calendar.HOUR_OF_DAY, event.hour)
            set(Calendar.MINUTE, event.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (triggerCal.timeInMillis <= System.currentTimeMillis()) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, CalendarAlarmReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, TYPE_EVENT)
            putExtra(EXTRA_EVENT_ID, event.id)
            putExtra(EXTRA_TITLE, event.title)
            putExtra(EXTRA_NOTE, event.note)
        }
        val requestCode = 10000 + (event.id.toInt() and 0x7FFF)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleAt(alarmManager, triggerCal.timeInMillis, pendingIntent)
    }

    fun cancelEventAlarm(context: Context, eventId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, CalendarAlarmReceiver::class.java)
        val requestCode = 10000 + (eventId.toInt() and 0x7FFF)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    private fun scheduleAt(alarmManager: AlarmManager, triggerAtMillis: Long, pendingIntent: PendingIntent) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }
}

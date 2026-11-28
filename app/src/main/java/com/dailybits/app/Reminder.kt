package com.dailybits.app

import android.app.*
import android.content.*
import android.os.Build
import java.util.Calendar

const val CHANNEL_ID = "daily_bits_review"
const val PREFS = "daily_bits_settings"
const val PREF_HOUR = "reminder_hour"
const val PREF_MINUTE = "reminder_minute"

object Reminder {
    fun schedule(context: Context, hour: Int, minute: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt(PREF_HOUR, hour).putInt(PREF_MINUTE, minute).apply()
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context, 100, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        if (Build.VERSION.SDK_INT >= 23) alarm.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP, next.timeInMillis, pending
        ) else alarm.set(AlarmManager.RTC_WAKEUP, next.timeInMillis, pending)
    }

    fun rescheduleSaved(context: Context) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        schedule(context, p.getInt(PREF_HOUR, 21), p.getInt(PREF_MINUTE, 30))
    }

    fun notifications(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Daily review", NotificationManager.IMPORTANCE_DEFAULT)
        )
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        Reminder.notifications(context)
        val open = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_review", true)
        }
        val pending = PendingIntent.getActivity(
            context, 101, open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_edit)
            .setContentTitle("Daily Bits is ready")
            .setContentText("Take a moment to review what you learned today.")
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(101, notification)
        Reminder.rescheduleSaved(context)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        Reminder.rescheduleSaved(context)
    }
}

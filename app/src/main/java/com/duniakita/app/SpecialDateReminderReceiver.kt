package com.duniakita.app

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import org.json.JSONArray
import java.util.Calendar

private const val SPECIAL_DATE_PREFS = "dunia_kita_special_dates"
private const val SPECIAL_DATE_ITEMS_KEY = "saved_dates"
private const val SPECIAL_DATE_REMINDERS_KEY = "reminders_enabled"
private const val SPECIAL_DATE_CHANNEL_ID = "dunia_kita_special_dates_reminders"
private const val ACTION_SPECIAL_DATE_DAILY_CHECK = "com.duniakita.app.SPECIAL_DATE_DAILY_CHECK"
private const val SPECIAL_DATE_ALARM_REQUEST = 82104

/**
 * Local-only reminder schedule. Inexact repeating alarms cooperate with Android
 * battery optimizations; delivery is around 09:00, not guaranteed to the minute.
 */
object SpecialDateReminderScheduler {
    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(SPECIAL_DATE_PREFS, Context.MODE_PRIVATE)
            .getBoolean(SPECIAL_DATE_REMINDERS_KEY, false)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(SPECIAL_DATE_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(SPECIAL_DATE_REMINDERS_KEY, enabled)
            .apply()
        schedule(context)
    }

    fun schedule(context: Context) {
        val prefs = context.getSharedPreferences(SPECIAL_DATE_PREFS, Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean(SPECIAL_DATE_REMINDERS_KEY, false)
        val savedDates = try {
            JSONArray(prefs.getString(SPECIAL_DATE_ITEMS_KEY, "[]") ?: "[]")
        } catch (_: Exception) {
            JSONArray()
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = dailyPendingIntent(context)

        if (!enabled || savedDates.length() == 0) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
            return
        }

        val now = System.currentTimeMillis()
        val firstCheck = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now) add(Calendar.DAY_OF_YEAR, 1)
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            firstCheck.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    private fun dailyPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, SpecialDateReminderReceiver::class.java)
            .setAction(ACTION_SPECIAL_DATE_DAILY_CHECK)
        return PendingIntent.getBroadcast(
            context,
            SPECIAL_DATE_ALARM_REQUEST,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class SpecialDateReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                SpecialDateReminderScheduler.schedule(context)
                return
            }
            ACTION_SPECIAL_DATE_DAILY_CHECK -> sendDueReminders(context)
            else -> return
        }
    }

    private fun sendDueReminders(context: Context) {
        if (!SpecialDateReminderScheduler.isEnabled(context)) return
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        val prefs = context.getSharedPreferences(SPECIAL_DATE_PREFS, Context.MODE_PRIVATE)
        val savedDates = try {
            JSONArray(prefs.getString(SPECIAL_DATE_ITEMS_KEY, "[]") ?: "[]")
        } catch (_: Exception) {
            JSONArray()
        }
        if (savedDates.length() == 0) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(
                    SPECIAL_DATE_CHANNEL_ID,
                    "Pengingat tanggal penting",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Pengingat lokal untuk tanggal penting yang disimpan."
                }
            )
        }

        for (index in 0 until savedDates.length()) {
            val item = savedDates.optJSONObject(index) ?: continue
            val title = item.optString("title").trim()
            val dateMillis = item.optLong("dateMillis")
            if (title.isBlank() || dateMillis <= 0L) continue

            val days = daysUntilNextOccurrence(dateMillis)
            if (days !in 0L..1L) continue

            val notificationTitle = if (days == 0L) "Hari ini: $title" else "Besok: $title"
            val notificationText = if (days == 0L) {
                "Ada momen penting yang sudah tiba."
            } else {
                "Momen penting kalian tinggal satu hari lagi."
            }
            val notificationId = (title.hashCode() * 31 + dateMillis.hashCode() + days.toInt())
                .and(0x7fffffff)

            val notification = NotificationCompat.Builder(context, SPECIAL_DATE_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle(notificationTitle)
                .setContentText(notificationText)
                .setStyle(NotificationCompat.BigTextStyle().bigText(notificationText))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()

            try {
                manager.notify(notificationId, notification)
            } catch (_: SecurityException) {
                return
            }
        }
    }

    private fun daysUntilNextOccurrence(dateMillis: Long): Long {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val source = Calendar.getInstance().apply { timeInMillis = dateMillis }
        val next = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, today.get(Calendar.YEAR))
            set(Calendar.MONTH, source.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, 1)
            set(
                Calendar.DAY_OF_MONTH,
                minOf(source.get(Calendar.DAY_OF_MONTH), getActualMaximum(Calendar.DAY_OF_MONTH))
            )
        }
        if (next.before(today)) next.add(Calendar.YEAR, 1)
        return ((next.timeInMillis - today.timeInMillis) / 86_400_000L).coerceAtLeast(0L)
    }
}

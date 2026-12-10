package com.example.holidaycalendar.reminders

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.example.holidaycalendar.MainActivity
import com.example.holidaycalendar.R
import com.example.holidaycalendar.data.AppLanguage
import com.example.holidaycalendar.data.Note
import com.example.holidaycalendar.data.NoteStore
import com.example.holidaycalendar.data.Strings
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/** How a reminder alerts. Everything off = notes are only highlighted in the calendar. */
data class AlertSettings(
    val push: Boolean = false,
    val vibrate: Boolean = true,
    val lockScreenText: Boolean = false,
    val todayDot: Boolean = false,
) {
    val needsAlarms: Boolean get() = push || vibrate
    val needsNotificationPermission: Boolean get() = push || todayDot

    companion object {
        private const val PREFS = "settings"

        fun load(context: Context): AlertSettings {
            val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            return AlertSettings(
                push = p.getBoolean("alert_push", false),
                vibrate = p.getBoolean("alert_vibrate", true),
                lockScreenText = p.getBoolean("alert_lockscreen", false),
                todayDot = p.getBoolean("alert_today_dot", false),
            )
        }

        fun save(context: Context, s: AlertSettings) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit {
                putBoolean("alert_push", s.push)
                putBoolean("alert_vibrate", s.vibrate)
                putBoolean("alert_lockscreen", s.lockScreenText)
                putBoolean("alert_today_dot", s.todayDot)
            }
        }
    }
}

private fun language(context: Context): AppLanguage =
    AppLanguage.fromCode(
        context.getSharedPreferences("settings", Context.MODE_PRIVATE).getString("language", null),
    ) ?: AppLanguage.system()

object Scheduler {
    private const val ACTION_NOTE = "dev.halch.calendar.NOTE"
    private const val ACTION_DAY = "dev.halch.calendar.DAY"
    const val EXTRA_ID = "id"
    private const val DAY_REQUEST = -1

    fun canNotify(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled() &&
            (Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED)

    fun canExact(context: Context): Boolean =
        Build.VERSION.SDK_INT < 31 || context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    /** Cancels and re-creates every alarm; also refreshes the "today" indicator. */
    fun refresh(context: Context, notes: List<Note> = NoteStore.load(context)) {
        val am = context.getSystemService(AlarmManager::class.java)
        val settings = AlertSettings.load(context)
        val known = context.getSharedPreferences("alarms", Context.MODE_PRIVATE)
        known.getStringSet("ids", emptySet())!!.forEach { am.cancel(pending(context, ACTION_NOTE, it.toInt())) }
        am.cancel(pending(context, ACTION_DAY, DAY_REQUEST))

        val scheduled = mutableSetOf<String>()
        val now = LocalDateTime.now()
        if (settings.needsAlarms) {
            notes.forEach { note ->
                val at = note.nextAlarm(now) ?: return@forEach
                set(context, am, at, pending(context, ACTION_NOTE, note.id))
                scheduled += note.id.toString()
            }
        }
        known.edit { putStringSet("ids", scheduled) }

        Notifier.updateToday(context, notes, settings)
        if (settings.todayDot) {
            // wake shortly after midnight to move the indicator to the new day
            val midnight = LocalDate.now().plusDays(1).atStartOfDay().plusMinutes(1)
            val millis = midnight.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pending(context, ACTION_DAY, DAY_REQUEST))
        }
    }

    private fun set(context: Context, am: AlarmManager, at: LocalDateTime, pi: PendingIntent) {
        val millis = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        if (canExact(context)) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
        } else {
            // without the exact-alarm grant Android may deliver it a few minutes late
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
        }
    }

    private fun pending(context: Context, action: String, request: Int): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).setAction(action).putExtra(EXTRA_ID, request)
        return PendingIntent.getBroadcast(
            context, request, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    internal fun isNoteAction(action: String?) = action == ACTION_NOTE
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val notes = NoteStore.load(context)
        if (Scheduler.isNoteAction(intent.action)) {
            val note = notes.firstOrNull { it.id == intent.getIntExtra(Scheduler.EXTRA_ID, 0) }
            if (note != null) Notifier.alert(context, note, AlertSettings.load(context))
        }
        // midnight tick or a fired reminder: schedule the next ones
        Scheduler.refresh(context, notes)
    }
}

/** Exported: boot, clock/zone change, app update, exact-alarm grant. Only re-creates alarms. */
class SystemEventsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Scheduler.refresh(context)
    }
}

object Notifier {
    private const val CH_REMINDERS = "reminders"
    private const val CH_TODAY = "today"
    private const val TODAY_ID = Int.MAX_VALUE

    fun createChannels(context: Context) {
        val lang = language(context)
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CH_REMINDERS, Strings.get("reminders", lang), NotificationManager.IMPORTANCE_DEFAULT).apply {
                enableVibration(false) // vibration is controlled by the app setting
                lockscreenVisibility = NotificationCompat.VISIBILITY_PRIVATE
            },
        )
        nm.createNotificationChannel(
            NotificationChannel(CH_TODAY, Strings.get("alert_today_dot", lang), NotificationManager.IMPORTANCE_LOW).apply {
                setShowBadge(true)
                enableVibration(false)
                setSound(null, null)
            },
        )
    }

    private fun openApp(context: Context): PendingIntent = PendingIntent.getActivity(
        context, 0,
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
        PendingIntent.FLAG_IMMUTABLE,
    )

    fun alert(context: Context, note: Note, s: AlertSettings) {
        if (s.vibrate) vibrate(context)
        if (!s.push || !Scheduler.canNotify(context)) return
        createChannels(context)
        val lang = language(context)
        val title = Strings.get("reminder", lang)
        val public = NotificationCompat.Builder(context, CH_REMINDERS)
            .setSmallIcon(R.drawable.ic_stat_dot)
            .setContentTitle(title)
            .build()
        val n = NotificationCompat.Builder(context, CH_REMINDERS)
            .setSmallIcon(R.drawable.ic_stat_dot)
            .setColor(GREEN)
            .setContentTitle(title + (note.time?.let { " · $it" } ?: ""))
            .setContentText(note.text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(note.text))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(if (s.lockScreenText) NotificationCompat.VISIBILITY_PUBLIC else NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(public)
            .setSilent(false)
            .setContentIntent(openApp(context))
            .setAutoCancel(true)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(note.id, n) }
    }

    /** Quiet ongoing notification: a dot in the status bar and on the launcher icon while today has reminders. */
    fun updateToday(context: Context, notes: List<Note>, s: AlertSettings) {
        val nm = NotificationManagerCompat.from(context)
        val today = LocalDate.now()
        val todays = notes.filter { it.occursOn(today) }
        if (!s.todayDot || todays.isEmpty() || !Scheduler.canNotify(context)) {
            nm.cancel(TODAY_ID)
            return
        }
        createChannels(context)
        val lang = language(context)
        val lines = todays.sortedBy { it.time }.joinToString("\n") { n -> (n.time?.let { "$it  " } ?: "") + n.text }
        val n = NotificationCompat.Builder(context, CH_TODAY)
            .setSmallIcon(R.drawable.ic_stat_dot)
            .setColor(GREEN)
            .setContentTitle("${Strings.get("today_notes", lang)}: ${todays.size}")
            .setContentText(if (s.lockScreenText) lines else "")
            .setStyle(NotificationCompat.BigTextStyle().bigText(lines))
            .setVisibility(if (s.lockScreenText) NotificationCompat.VISIBILITY_PUBLIC else NotificationCompat.VISIBILITY_PRIVATE)
            .setNumber(todays.size)
            .setOngoing(true)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openApp(context))
            .build()
        runCatching { nm.notify(TODAY_ID, n) }
    }

    private fun vibrate(context: Context) {
        val vibrator = if (Build.VERSION.SDK_INT >= 31) {
            context.getSystemService(VibratorManager::class.java).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }
        val effect = VibrationEffect.createWaveform(longArrayOf(0, 400, 200, 400, 200, 400), -1)
        // background vibrations are only allowed for alarm-type usage on recent Android versions
        if (Build.VERSION.SDK_INT >= 33) {
            vibrator.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(effect, AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build())
        }
    }

    private const val GREEN = 0xFF2E7D32.toInt()
}

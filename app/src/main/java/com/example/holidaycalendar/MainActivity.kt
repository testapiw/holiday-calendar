package com.example.holidaycalendar

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import com.example.holidaycalendar.data.AppLanguage
import com.example.holidaycalendar.data.Country
import com.example.holidaycalendar.data.Note
import com.example.holidaycalendar.data.NoteStore
import com.example.holidaycalendar.reminders.AlertSettings
import com.example.holidaycalendar.reminders.Scheduler
import com.example.holidaycalendar.ui.CalendarScreen
import com.example.holidaycalendar.ui.CalendarTheme
import com.example.holidaycalendar.ui.SettingsDialog
import java.time.LocalDate

class MainActivity : ComponentActivity() {

    /** Bumped in onResume so permission state changed in system settings is re-read. */
    private var resumeTick by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = getSharedPreferences("settings", Context.MODE_PRIVATE)
        val detectedCountry = Country.detect(this)

        setContent {
            // null = automatic
            var countryCode by remember { mutableStateOf(prefs.getString(KEY_COUNTRY, null)) }
            var languageCode by remember { mutableStateOf(prefs.getString(KEY_LANGUAGE, null)) }
            var notes by remember { mutableStateOf(NoteStore.load(this)) }
            var alerts by remember { mutableStateOf(AlertSettings.load(this)) }

            fun updateNotes(new: List<Note>) {
                notes = new
                NoteStore.save(this, new)
                Scheduler.refresh(this, new)
            }

            val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
                resumeTick++
                Scheduler.refresh(this, notes)
            }

            fun updateAlerts(new: AlertSettings) {
                alerts = new
                AlertSettings.save(this, new)
                if (new.needsNotificationPermission && Build.VERSION.SDK_INT >= 33 && !Scheduler.canNotify(this)) {
                    permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                Scheduler.refresh(this, notes)
            }

            val language = AppLanguage.fromCode(languageCode) ?: AppLanguage.system()

            CalendarTheme {
                CalendarScreen(
                    country = Country.fromCode(countryCode) ?: detectedCountry,
                    language = language,
                    notes = notes,
                    onSaveNote = { note ->
                        updateNotes(
                            if (note.id == 0) {
                                notes + note.copy(id = NoteStore.nextId(notes))
                            } else {
                                notes.map { if (it.id == note.id) note else it }
                            },
                        )
                    },
                    onDeleteNote = { note -> updateNotes(notes.filter { it.id != note.id }) },
                    settingsDialog = { dismiss ->
                        val tick = resumeTick // re-read system state after returning from settings
                        val today = LocalDate.now()
                        SettingsDialog(
                            language = language,
                            detectedCountry = detectedCountry,
                            countryChoice = Country.fromCode(countryCode),
                            languageChoice = AppLanguage.fromCode(languageCode),
                            onCountryChoice = {
                                countryCode = it?.code
                                prefs.edit { putString(KEY_COUNTRY, it?.code) }
                            },
                            onLanguageChoice = {
                                languageCode = it?.code
                                prefs.edit { putString(KEY_LANGUAGE, it?.code) }
                            },
                            alerts = alerts,
                            onAlerts = ::updateAlerts,
                            notificationsBlocked = remember(tick, alerts) { !Scheduler.canNotify(this) },
                            exactAlarmsDenied = remember(tick) { !Scheduler.canExact(this) },
                            onOpenNotificationSettings = ::openNotificationSettings,
                            onOpenExactAlarmSettings = ::openExactAlarmSettings,
                            pastNotes = notes.count { it.isPast(today) },
                            allNotes = notes.size,
                            onClearPast = { updateNotes(notes.filterNot { it.isPast(today) }) },
                            onClearAll = { updateNotes(emptyList()) },
                            onDismiss = dismiss,
                        )
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        resumeTick++
        // keeps the status-bar indicator and alarms in sync (e.g. after the date changed)
        Scheduler.refresh(this)
    }

    private fun openNotificationSettings() {
        startActivity(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName),
        )
    }

    private fun openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= 31) {
            startActivity(
                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")),
            )
        }
    }

    private companion object {
        const val KEY_COUNTRY = "country"
        const val KEY_LANGUAGE = "language"
    }
}

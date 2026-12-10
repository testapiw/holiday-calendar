package com.example.holidaycalendar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.holidaycalendar.data.AppLanguage
import com.example.holidaycalendar.data.Country
import com.example.holidaycalendar.data.Strings
import com.example.holidaycalendar.reminders.AlertSettings

@Composable
fun SettingsDialog(
    language: AppLanguage,
    detectedCountry: Country,
    countryChoice: Country?,
    languageChoice: AppLanguage?,
    onCountryChoice: (Country?) -> Unit,
    onLanguageChoice: (AppLanguage?) -> Unit,
    alerts: AlertSettings,
    onAlerts: (AlertSettings) -> Unit,
    notificationsBlocked: Boolean,
    exactAlarmsDenied: Boolean,
    onOpenNotificationSettings: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    pastNotes: Int,
    allNotes: Int,
    onClearPast: () -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    val locale = language.locale
    fun s(key: String) = Strings.get(key, language)
    var confirm by remember { mutableStateOf<Pair<Int, () -> Unit>?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RectangleShape,
        title = { Text(Strings.get("settings", language)) },
        confirmButton = {
            TextButton(onClick = onDismiss, shape = RectangleShape) {
                Text(Strings.get("close", language))
            }
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                SectionTitle(Strings.get("country", language))
                Option(
                    label = "${Strings.get("auto", language)} — ${detectedCountry.flag} ${detectedCountry.displayName(locale)}",
                    selected = countryChoice == null,
                ) { onCountryChoice(null) }
                Country.entries.forEach { c ->
                    Option("${c.flag} ${c.displayName(locale)}", countryChoice == c) { onCountryChoice(c) }
                }

                HorizontalDivider(Modifier.padding(vertical = 8.dp))

                SectionTitle(Strings.get("language", language))
                Option(
                    label = "${Strings.get("auto", language)} — ${AppLanguage.system().nativeName}",
                    selected = languageChoice == null,
                ) { onLanguageChoice(null) }
                AppLanguage.entries.forEach { l ->
                    Option(l.nativeName, languageChoice == l) { onLanguageChoice(l) }
                }

                HorizontalDivider(Modifier.padding(vertical = 8.dp))

                SectionTitle(s("reminders"))
                CheckRow(s("alert_vibrate"), alerts.vibrate) { onAlerts(alerts.copy(vibrate = it)) }
                CheckRow(s("alert_push"), alerts.push) { onAlerts(alerts.copy(push = it)) }
                CheckRow(s("alert_lockscreen"), alerts.lockScreenText, enabled = alerts.push || alerts.todayDot) {
                    onAlerts(alerts.copy(lockScreenText = it))
                }
                CheckRow(s("alert_today_dot"), alerts.todayDot) { onAlerts(alerts.copy(todayDot = it)) }
                if (alerts.needsNotificationPermission && notificationsBlocked) {
                    Warning(s("notif_blocked"), onOpenNotificationSettings)
                }
                if (alerts.needsAlarms && exactAlarmsDenied) {
                    Warning(s("exact_off"), onOpenExactAlarmSettings)
                }
                Text(
                    s("alert_hint"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 6.dp),
                )

                HorizontalDivider(Modifier.padding(vertical = 8.dp))

                SectionTitle(s("data"))
                ActionRow("${s("clear_past")} ($pastNotes)", pastNotes > 0) { confirm = pastNotes to onClearPast }
                ActionRow("${s("clear_all")} ($allNotes)", allNotes > 0) { confirm = allNotes to onClearAll }
            }
        },
    )

    confirm?.let { (n, action) ->
        AlertDialog(
            onDismissRequest = { confirm = null },
            shape = RectangleShape,
            title = { Text("${s("confirm_delete")}: $n") },
            confirmButton = {
                TextButton(onClick = { action(); confirm = null }, shape = RectangleShape) {
                    Text(s("delete"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirm = null }, shape = RectangleShape) { Text(s("cancel")) }
            },
        )
    }
}

@Composable
private fun Warning(text: String, onClick: () -> Unit) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
    )
}

@Composable
private fun ActionRow(label: String, enabled: Boolean, onClick: () -> Unit) {
    Text(
        label,
        style = MaterialTheme.typography.bodyLarge,
        color = if (enabled) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 10.dp),
    )
}

/** Square checkbox row. */
@Composable
internal fun CheckRow(label: String, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    val color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onChange(!checked) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(20.dp)
                .border(2.dp, if (checked) color else MaterialTheme.colorScheme.outline)
                .then(if (checked) Modifier.background(color) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) Text("✓", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelMedium)
        }
        Spacer(Modifier.width(12.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
        )
    }
}

@Composable
internal fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(vertical = 6.dp),
    )
}

/** Selectable row with a square indicator instead of a round radio button. */
@Composable
private fun Option(label: String, selected: Boolean, onClick: () -> Unit) {
    val color = MaterialTheme.colorScheme.primary
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(20.dp)
                .border(2.dp, if (selected) color else MaterialTheme.colorScheme.outline),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) Box(Modifier.size(10.dp).background(color))
        }
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.holidaycalendar.data.AppLanguage
import com.example.holidaycalendar.data.Country
import com.example.holidaycalendar.data.Strings

@Composable
fun SettingsDialog(
    language: AppLanguage,
    detectedCountry: Country,
    countryChoice: Country?,
    languageChoice: AppLanguage?,
    onCountryChoice: (Country?) -> Unit,
    onLanguageChoice: (AppLanguage?) -> Unit,
    onDismiss: () -> Unit,
) {
    val locale = language.locale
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
            }
        },
    )
}

@Composable
private fun SectionTitle(text: String) {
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

package com.example.holidaycalendar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.holidaycalendar.data.AppLanguage
import com.example.holidaycalendar.data.Note
import com.example.holidaycalendar.data.Repeat
import com.example.holidaycalendar.data.Strings
import java.time.LocalDate
import java.time.LocalTime

/** Creates ([initial] has id 0) or edits a note. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteDialog(
    initial: Note,
    language: AppLanguage,
    onSave: (Note) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    fun s(key: String) = Strings.get(key, language)

    var text by remember { mutableStateOf(initial.text) }
    var withTime by remember { mutableStateOf(initial.time != null) }
    val defaultTime = initial.time ?: LocalTime.now().plusHours(1).withMinute(0)
    val timeState = rememberTimePickerState(defaultTime.hour, defaultTime.minute, is24Hour = true)
    var repeat by remember { mutableStateOf(initial.repeat) }
    var interval by remember { mutableStateOf(initial.interval.toString()) }
    var count by remember { mutableStateOf(initial.count.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RectangleShape,
        title = { Text(s(if (initial.id == 0) "add_note" else "edit_note")) },
        confirmButton = {
            TextButton(
                enabled = text.isNotBlank(),
                shape = RectangleShape,
                onClick = {
                    onSave(
                        initial.copy(
                            text = text.trim(),
                            time = if (withTime) LocalTime.of(timeState.hour, timeState.minute) else null,
                            repeat = repeat,
                            interval = interval.toIntOrNull()?.coerceIn(1, 999) ?: 1,
                            count = count.toIntOrNull()?.coerceIn(0, 9999) ?: 0,
                        ),
                    )
                },
            ) { Text(s("save")) }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete, shape = RectangleShape) {
                        Text(s("delete"), color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss, shape = RectangleShape) { Text(s("cancel")) }
            }
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(s("note_text")) },
                    shape = RectangleShape,
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))

                CheckRow(s("remind_at"), withTime) { withTime = it }
                if (withTime) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        TimeInput(timeState)
                    }
                }

                SectionTitle(s("repeat"))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Repeat.entries.forEach { r ->
                        Segment(s(r.key), repeat == r, Modifier.weight(1f)) { repeat = r }
                    }
                }
                if (repeat != Repeat.NONE) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NumberField(s("interval"), interval, Modifier.weight(1f)) { interval = it }
                        Spacer(Modifier.width(8.dp))
                        NumberField(s("times"), count, Modifier.weight(1.4f)) { count = it }
                    }
                }
            }
        },
    )
}

@Composable
private fun Segment(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier
            .background(if (selected) primary else androidx.compose.ui.graphics.Color.Transparent)
            .border(1.dp, if (selected) primary else MaterialTheme.colorScheme.outline)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun NumberField(label: String, value: String, modifier: Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { v -> onChange(v.filter(Char::isDigit).take(4)) },
        label = { Text(label, maxLines = 1) },
        singleLine = true,
        shape = RectangleShape,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier,
    )
}

/** A blank note for [date]. */
fun newNote(date: LocalDate) = Note(id = 0, date = date, text = "")

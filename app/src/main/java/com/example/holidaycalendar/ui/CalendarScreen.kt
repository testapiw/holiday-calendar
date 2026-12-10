package com.example.holidaycalendar.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.holidaycalendar.data.AppLanguage
import com.example.holidaycalendar.data.Country
import com.example.holidaycalendar.data.Holiday
import com.example.holidaycalendar.data.Holidays
import com.example.holidaycalendar.data.Note
import com.example.holidaycalendar.data.Repeat
import com.example.holidaycalendar.data.Strings
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

private const val PAGE_COUNT = 2401
private const val START_PAGE = 1200

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    country: Country,
    language: AppLanguage,
    notes: List<Note>,
    onSaveNote: (Note) -> Unit,
    onDeleteNote: (Note) -> Unit,
    settingsDialog: @Composable (onDismiss: () -> Unit) -> Unit,
) {
    val locale = language.locale
    val today = remember { LocalDate.now() }
    val baseMonth = remember { YearMonth.from(today) }
    val pager = rememberPagerState(initialPage = START_PAGE) { PAGE_COUNT }
    val scope = rememberCoroutineScope()
    val month = baseMonth.plusMonths((pager.currentPage - START_PAGE).toLong())

    var selected by remember { mutableStateOf(today) }
    var showSettings by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Note?>(null) }

    fun goTo(target: YearMonth) {
        val page = START_PAGE + (target.year - baseMonth.year) * 12 + (target.monthValue - baseMonth.monthValue)
        scope.launch { pager.animateScrollToPage(page.coerceIn(0, PAGE_COUNT - 1)) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column(
                        Modifier.clickable {
                            selected = today
                            goTo(baseMonth)
                        },
                    ) {
                        Text(monthTitle(month, language), fontWeight = FontWeight.Bold)
                        Text(
                            "${country.flag} ${country.displayName(locale)}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                },
                actions = {
                    SquareIconButton(Icons.AutoMirrored.Filled.KeyboardArrowLeft, Strings.get("prev", language)) {
                        goTo(month.minusMonths(1))
                    }
                    SquareIconButton(Icons.AutoMirrored.Filled.KeyboardArrowRight, Strings.get("next", language)) {
                        goTo(month.plusMonths(1))
                    }
                    SquareIconButton(Icons.Filled.Settings, Strings.get("settings", language)) {
                        showSettings = true
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            WeekdayHeader(country, locale)
            HorizontalPager(
                state = pager,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(7f / 6f),
                beyondViewportPageCount = 1,
            ) { page ->
                val pageMonth = baseMonth.plusMonths((page - START_PAGE).toLong())
                val holidays = remember(country, pageMonth) { Holidays.mapAround(country, pageMonth) }
                val noteDays = remember(notes, pageMonth, country) { noteDaysInGrid(notes, pageMonth, country) }
                MonthGrid(
                    month = pageMonth,
                    country = country,
                    holidays = holidays,
                    noteDays = noteDays,
                    today = today,
                    selected = selected,
                    onSelect = { date ->
                        selected = date
                        val ym = YearMonth.from(date)
                        if (ym != pageMonth) goTo(ym)
                    },
                    onLongPress = { date ->
                        selected = date
                        editing = newNote(date)
                    },
                )
            }

            Legend(language)
            HorizontalDivider()

            if (YearMonth.from(selected) == month) {
                SelectedDayInfo(selected, country, language)
                DayNotes(
                    notes = remember(notes, selected) { notes.filter { it.occursOn(selected) }.sortedBy { it.time } },
                    language = language,
                    onEdit = { editing = it },
                    onAdd = { editing = newNote(selected) },
                )
                HorizontalDivider()
            }

            MonthHolidayList(month, country, language)

            Strings.note(country, language)?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }

    if (showSettings) settingsDialog { showSettings = false }

    editing?.let { note ->
        NoteDialog(
            initial = note,
            language = language,
            onSave = {
                onSaveNote(it)
                editing = null
            },
            onDelete = if (note.id == 0) null else ({
                onDeleteNote(note)
                editing = null
            }),
            onDismiss = { editing = null },
        )
    }
}

fun monthTitle(month: YearMonth, language: AppLanguage): String {
    if (language == AppLanguage.ZH) return "${month.year}年${month.monthValue}月"
    val locale = language.locale
    val name = month.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
        .replaceFirstChar { it.titlecase(locale) }
    return "$name ${month.year}"
}

/** Square-ripple icon button (the Material one has a circular state layer). */
@Composable
private fun SquareIconButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(48.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = description)
    }
}

private fun orderedWeek(start: DayOfWeek): List<DayOfWeek> = (0L until 7L).map { start.plus(it) }

@Composable
private fun WeekdayHeader(country: Country, locale: Locale) {
    val colors = LocalDayColors.current
    Row(Modifier.fillMaxWidth()) {
        orderedWeek(country.weekStart).forEach { dow ->
            Text(
                text = dow.getDisplayName(TextStyle.SHORT_STANDALONE, locale).uppercase(locale),
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (dow in country.weekend) colors.weekendText else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MonthGrid(
    month: YearMonth,
    country: Country,
    holidays: Map<LocalDate, List<Holiday>>,
    noteDays: Set<LocalDate>,
    today: LocalDate,
    selected: LocalDate,
    onSelect: (LocalDate) -> Unit,
    onLongPress: (LocalDate) -> Unit,
) {
    val start = gridStart(month, country)

    Column(Modifier.fillMaxSize()) {
        for (week in 0 until 6) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                for (dayIndex in 0 until 7) {
                    val date = start.plusDays((week * 7 + dayIndex).toLong())
                    DayCell(
                        date = date,
                        inMonth = YearMonth.from(date) == month,
                        isWeekend = date.dayOfWeek in country.weekend,
                        holidays = holidays[date].orEmpty(),
                        hasNote = date in noteDays,
                        isToday = date == today,
                        isSelected = date == selected,
                        onClick = { onSelect(date) },
                        onLongClick = { onLongPress(date) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DayCell(
    date: LocalDate,
    inMonth: Boolean,
    isWeekend: Boolean,
    holidays: List<Holiday>,
    hasNote: Boolean,
    isToday: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier,
) {
    val colors = LocalDayColors.current
    val scheme = MaterialTheme.colorScheme
    val isHoliday = holidays.any { !it.observed }
    val isObserved = !isHoliday && holidays.isNotEmpty()

    val background = when {
        isHoliday -> colors.holiday
        isObserved -> colors.observed
        isWeekend -> colors.weekendBg
        else -> Color.Transparent
    }
    val textColor = when {
        isHoliday || isObserved -> colors.onHoliday
        isWeekend -> colors.weekendText
        else -> scheme.onSurface
    }

    Box(
        modifier
            .background(background.copy(alpha = if (inMonth) background.alpha else background.alpha * 0.35f))
            .border(0.5.dp, colors.grid)
            .then(
                when {
                    isSelected -> Modifier.border(3.dp, scheme.primary)
                    isToday -> Modifier.border(2.dp, scheme.onSurface)
                    else -> Modifier
                },
            )
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        contentAlignment = Alignment.Center,
    ) {
        if (hasNote) {
            val ring = if (isHoliday || isObserved) colors.onHoliday else colors.note
            // today's notes blink so they are noticed when the app is opened
            val alpha = if (isToday) {
                val pulse by rememberInfiniteTransition(label = "blink").animateFloat(
                    initialValue = 1f,
                    targetValue = 0.15f,
                    animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
                    label = "alpha",
                )
                pulse
            } else {
                1f
            }
            Box(
                Modifier
                    .size(36.dp)
                    .graphicsLayer { this.alpha = alpha }
                    .then(
                        if (isToday) Modifier.background(ring.copy(alpha = 0.25f), CircleShape) else Modifier,
                    )
                    .border(2.dp, ring.copy(alpha = if (inMonth) 1f else 0.4f), CircleShape),
            )
        }
        Text(
            text = date.dayOfMonth.toString(),
            color = textColor.copy(alpha = if (inMonth) 1f else 0.4f),
            fontWeight = if (isToday || isHoliday) FontWeight.Bold else FontWeight.Normal,
            style = MaterialTheme.typography.titleMedium,
        )
        if (isToday) {
            // small square marker for today
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 5.dp)
                    .size(5.dp)
                    .background(textColor),
            )
        }
    }
}

@Composable
private fun Legend(language: AppLanguage) {
    val colors = LocalDayColors.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LegendItem(colors.holiday, null, Strings.get("holiday", language))
        LegendItem(colors.weekendBg, colors.weekendText, Strings.get("weekend", language))
        LegendItem(Color.Transparent, MaterialTheme.colorScheme.onSurface, Strings.get("today", language))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(14.dp).border(1.5.dp, colors.note, CircleShape))
            Spacer(Modifier.width(6.dp))
            Text(Strings.get("note", language), style = MaterialTheme.typography.bodySmall)
        }
    }
}

private fun gridStart(month: YearMonth, country: Country): LocalDate {
    val first = month.atDay(1)
    val offset = (first.dayOfWeek.value - country.weekStart.value + 7) % 7
    return first.minusDays(offset.toLong())
}

private fun noteDaysInGrid(notes: List<Note>, month: YearMonth, country: Country): Set<LocalDate> {
    if (notes.isEmpty()) return emptySet()
    val start = gridStart(month, country)
    return (0L until 42L).map { start.plusDays(it) }.filter { d -> notes.any { it.occursOn(d) } }.toSet()
}

@Composable
private fun DayNotes(notes: List<Note>, language: AppLanguage, onEdit: (Note) -> Unit, onAdd: () -> Unit) {
    val colors = LocalDayColors.current
    notes.forEach { n ->
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { onEdit(n) }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(10.dp).background(colors.note, CircleShape))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(n.text, style = MaterialTheme.typography.bodyLarge)
                val meta = listOfNotNull(
                    n.time?.toString(),
                    if (n.repeat != Repeat.NONE) {
                        "↻ ${Strings.get("interval", language)} ${n.interval} ${Strings.get(n.repeat.key, language).lowercase(language.locale)}" +
                            if (n.count > 0) " × ${n.count}" else ""
                    } else {
                        null
                    },
                ).joinToString(" · ")
                if (meta.isNotEmpty()) {
                    Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
    Text(
        "+ ${Strings.get("add_note", language)}",
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onAdd)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    )
}

@Composable
private fun LegendItem(fill: Color, borderColor: Color?, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(14.dp)
                .background(fill)
                .then(if (borderColor != null) Modifier.border(1.5.dp, borderColor) else Modifier),
        )
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SelectedDayInfo(date: LocalDate, country: Country, language: AppLanguage) {
    val holidays = remember(country, date) {
        Holidays.mapAround(country, YearMonth.from(date))[date].orEmpty()
    }
    val formatter = remember(language) {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(language.locale)
    }
    Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(
            date.format(formatter).replaceFirstChar { it.titlecase(language.locale) },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(4.dp))
        when {
            holidays.isNotEmpty() -> holidays.forEach {
                Text(holidayLabel(it, language), color = LocalDayColors.current.weekendText)
            }
            date.dayOfWeek in country.weekend -> Text(
                Strings.get("weekend", language),
                color = LocalDayColors.current.weekendText,
            )
            else -> Text(Strings.get("workday", language))
        }
    }
}

private fun holidayLabel(h: Holiday, language: AppLanguage): String {
    val name = Strings.holidayName(h.key, language)
    return if (h.observed) "$name (${Strings.get("observed", language)})" else name
}

@Composable
private fun MonthHolidayList(month: YearMonth, country: Country, language: AppLanguage) {
    val colors = LocalDayColors.current
    val list = remember(country, month) { Holidays.forMonth(country, month) }
    val locale = language.locale

    Text(
        Strings.get("holidays_month", language),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
    )
    if (list.isEmpty()) {
        Text(
            Strings.get("no_holidays", language),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
    list.forEach { h ->
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .background(if (h.observed) colors.observed else colors.holiday),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    h.date.dayOfMonth.toString(),
                    color = colors.onHoliday,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(holidayLabel(h, language), style = MaterialTheme.typography.bodyLarge)
                Text(
                    h.date.dayOfWeek.getDisplayName(TextStyle.FULL_STANDALONE, locale)
                        .replaceFirstChar { it.titlecase(locale) },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
    Spacer(Modifier.height(8.dp))
}

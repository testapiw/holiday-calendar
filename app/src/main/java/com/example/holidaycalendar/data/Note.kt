package com.example.holidaycalendar.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit

enum class Repeat(val key: String) {
    NONE("r_none"), DAILY("r_daily"), WEEKLY("r_weekly"), MONTHLY("r_monthly"), YEARLY("r_yearly");

    fun step(start: LocalDate, k: Long): LocalDate = when (this) {
        NONE, DAILY -> start.plusDays(k)
        WEEKLY -> start.plusWeeks(k)
        MONTHLY -> start.plusMonths(k)
        YEARLY -> start.plusYears(k)
    }

    /** Whole units between [from] and [to] (may be negative). */
    fun unitsBetween(from: LocalDate, to: LocalDate): Long = when (this) {
        NONE, DAILY -> ChronoUnit.DAYS.between(from, to)
        WEEKLY -> ChronoUnit.WEEKS.between(from, to)
        MONTHLY -> ChronoUnit.MONTHS.between(from, to)
        YEARLY -> ChronoUnit.YEARS.between(from, to)
    }
}

/**
 * A note on a date. With [time] set it is also a reminder.
 * Repeats every [interval] units; [count] occurrences in total, 0 = no limit.
 */
data class Note(
    val id: Int,
    val date: LocalDate,
    val text: String,
    val time: LocalTime? = null,
    val repeat: Repeat = Repeat.NONE,
    val interval: Int = 1,
    val count: Int = 0,
) {
    private val every: Long get() = interval.coerceAtLeast(1).toLong()

    private fun nth(k: Long): LocalDate = repeat.step(date, k * every)

    private fun inRange(k: Long): Boolean = k >= 0 && (count <= 0 || k < count)

    fun occursOn(day: LocalDate): Boolean {
        if (day < date) return false
        if (repeat == Repeat.NONE) return day == date
        val units = repeat.unitsBetween(date, day)
        if (units % every != 0L) return false
        val k = units / every
        return inRange(k) && nth(k) == day
    }

    /** Last occurrence, or null if the note repeats forever. */
    fun lastDate(): LocalDate? = when {
        repeat == Repeat.NONE -> date
        count > 0 -> nth(count - 1L)
        else -> null
    }

    fun isPast(today: LocalDate): Boolean = lastDate()?.let { it < today } ?: false

    /** First reminder moment strictly after [now], or null. */
    fun nextAlarm(now: LocalDateTime): LocalDateTime? {
        val t = time ?: return null
        if (repeat == Repeat.NONE) return date.atTime(t).takeIf { it > now }
        var k = (repeat.unitsBetween(date, now.toLocalDate()) / every - 1).coerceAtLeast(0)
        // the estimate is at most a couple of steps behind (month-end clamping)
        for (attempt in 0 until 4) {
            if (!inRange(k)) return null
            val at = nth(k).atTime(t)
            if (at > now) return at
            k++
        }
        return null
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("date", date.toString())
        put("text", text)
        time?.let { put("time", it.toString()) }
        put("repeat", repeat.name)
        put("interval", interval)
        put("count", count)
    }

    companion object {
        fun fromJson(o: JSONObject) = Note(
            id = o.getInt("id"),
            date = LocalDate.parse(o.getString("date")),
            text = o.optString("text"),
            time = o.optString("time").takeIf { it.isNotEmpty() }?.let(LocalTime::parse),
            repeat = runCatching { Repeat.valueOf(o.optString("repeat")) }.getOrDefault(Repeat.NONE),
            interval = o.optInt("interval", 1),
            count = o.optInt("count", 0),
        )
    }
}

/**
 * Notes are kept in a plain JSON file in the app's private storage. Not encrypted:
 * nothing leaves the device (no internet permission) and other apps cannot read it.
 */
object NoteStore {
    private const val FILE = "notes.json"

    private fun file(context: Context) = File(context.filesDir, FILE)

    @Synchronized
    fun load(context: Context): List<Note> = runCatching {
        val f = file(context)
        if (!f.exists()) return emptyList()
        val arr = JSONArray(f.readText())
        (0 until arr.length()).map { Note.fromJson(arr.getJSONObject(it)) }
    }.getOrDefault(emptyList())

    @Synchronized
    fun save(context: Context, notes: List<Note>) {
        val arr = JSONArray()
        notes.forEach { arr.put(it.toJson()) }
        val tmp = File(context.filesDir, "$FILE.tmp")
        tmp.writeText(arr.toString())
        tmp.renameTo(file(context))
    }

    fun nextId(notes: List<Note>): Int = (notes.maxOfOrNull { it.id } ?: 0) + 1
}

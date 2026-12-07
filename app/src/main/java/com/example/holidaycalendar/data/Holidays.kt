package com.example.holidaycalendar.data

import android.icu.util.Calendar
import android.icu.util.ChineseCalendar
import android.icu.util.IslamicCalendar
import android.icu.util.TimeZone
import android.icu.util.ULocale
import java.time.DayOfWeek
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SATURDAY
import java.time.DayOfWeek.SUNDAY
import java.time.DayOfWeek.THURSDAY
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters
import java.util.concurrent.ConcurrentHashMap

/**
 * A public holiday.
 * @param key translation key, see [Strings.holidayName]
 * @param observed true when this is a substitute day off (e.g. US holiday on a weekend)
 */
data class Holiday(val date: LocalDate, val key: String, val observed: Boolean = false)

object Holidays {

    private val cache = ConcurrentHashMap<String, List<Holiday>>()

    /** All holidays generated for [year] (observed days may spill into neighbouring years). */
    fun forYear(country: Country, year: Int): List<Holiday> =
        cache.getOrPut("${country.code}-$year") {
            buildList<Holiday> { generate(country, year) }.sortedBy { it.date }
        }

    /** Holidays grouped by date, covering the month and the days shown around it. */
    fun mapAround(country: Country, month: YearMonth): Map<LocalDate, List<Holiday>> =
        (month.year - 1..month.year + 1)
            .flatMap { forYear(country, it) }
            .groupBy { it.date }

    fun forMonth(country: Country, month: YearMonth): List<Holiday> =
        mapAround(country, month)
            .filterKeys { YearMonth.from(it) == month }
            .toSortedMap()
            .values
            .flatten()

    // ------------------------------------------------------------------

    private fun MutableList<Holiday>.generate(c: Country, y: Int) = when (c) {
        Country.UA -> ukraine(y)
        Country.CN -> china(y)
        Country.US -> usa(y)
        Country.IN -> india(y)
        Country.DE -> germany(y)
        Country.FR -> france(y)
    }

    private fun MutableList<Holiday>.h(date: LocalDate, key: String, observed: Boolean = false) {
        add(Holiday(date, key, observed))
    }

    private fun d(y: Int, m: Int, day: Int) = LocalDate.of(y, m, day)

    /** Labour Code of Ukraine, art. 73 (rules in force since 2023). */
    private fun MutableList<Holiday>.ukraine(y: Int) {
        val easter = orthodoxEaster(y)
        h(d(y, 1, 1), "new_year")
        h(d(y, 3, 8), "womens_day")
        h(easter, "orthodox_easter")
        h(easter.plusDays(49), "trinity")
        h(d(y, 5, 1), "labour_day")
        h(d(y, 5, 8), "remembrance_ua")
        h(d(y, 6, 28), "constitution_ua")
        h(d(y, 7, 15), "statehood_ua")
        h(d(y, 8, 24), "independence_ua")
        h(d(y, 10, 1), "defenders_ua")
        h(d(y, 12, 25), "christmas")
    }

    /** Official public holidays of the PRC (rules in force since 2025). */
    private fun MutableList<Holiday>.china(y: Int) {
        val lunar = Lunar.chineseDates(y, setOf(1 to 1, 5 to 5, 8 to 15))
        h(d(y, 1, 1), "new_year")
        lunar[1 to 1]?.let { newYear ->
            h(newYear.minusDays(1), "spring_festival_eve")
            for (i in 0L..2L) h(newYear.plusDays(i), "spring_festival")
        }
        h(qingming(y), "qingming")
        h(d(y, 5, 1), "labour_day")
        h(d(y, 5, 2), "labour_day")
        lunar[5 to 5]?.let { h(it, "dragon_boat") }
        lunar[8 to 15]?.let { h(it, "mid_autumn") }
        for (i in 1..3) h(d(y, 10, i), "national_day_cn")
    }

    /** US federal holidays, including observed days for weekend dates. */
    private fun MutableList<Holiday>.usa(y: Int) {
        fun fixed(date: LocalDate, key: String) {
            h(date, key)
            when (date.dayOfWeek) {
                SATURDAY -> h(date.minusDays(1), key, observed = true)
                SUNDAY -> h(date.plusDays(1), key, observed = true)
                else -> Unit
            }
        }
        fixed(d(y, 1, 1), "new_year")
        h(nth(y, 1, MONDAY, 3), "mlk")
        h(nth(y, 2, MONDAY, 3), "presidents")
        h(last(y, 5, MONDAY), "memorial")
        if (y >= 2021) fixed(d(y, 6, 19), "juneteenth")
        fixed(d(y, 7, 4), "independence_us")
        h(nth(y, 9, MONDAY, 1), "labor_us")
        h(nth(y, 10, MONDAY, 2), "columbus")
        fixed(d(y, 11, 11), "veterans")
        h(nth(y, 11, THURSDAY, 4), "thanksgiving")
        fixed(d(y, 12, 25), "christmas")
    }

    /** National holidays and the main gazetted holidays of India. */
    private fun MutableList<Holiday>.india(y: Int) {
        h(d(y, 1, 26), "republic_in")
        HOLI[y]?.let { h(it, "holi") }
        h(westernEaster(y).minusDays(2), "good_friday")
        // Eid is usually observed in India one day after Saudi Umm al-Qura.
        Lunar.shawwalFirst(y).forEach { h(it.plusDays(1), "eid_fitr") }
        h(d(y, 8, 15), "independence_in")
        h(d(y, 10, 2), "gandhi")
        DUSSEHRA[y]?.let { h(it, "dussehra") }
        DIWALI[y]?.let { h(it, "diwali") }
        h(d(y, 12, 25), "christmas")
    }

    /** Nationwide public holidays of Germany. */
    private fun MutableList<Holiday>.germany(y: Int) {
        val easter = westernEaster(y)
        h(d(y, 1, 1), "new_year")
        h(easter.minusDays(2), "good_friday")
        h(easter.plusDays(1), "easter_monday")
        h(d(y, 5, 1), "labour_day")
        h(easter.plusDays(39), "ascension")
        h(easter.plusDays(50), "whit_monday")
        h(d(y, 10, 3), "unity_de")
        h(d(y, 12, 25), "christmas")
        h(d(y, 12, 26), "christmas2")
    }

    /** Public holidays (jours fériés) of metropolitan France. */
    private fun MutableList<Holiday>.france(y: Int) {
        val easter = westernEaster(y)
        h(d(y, 1, 1), "new_year")
        h(easter.plusDays(1), "easter_monday")
        h(d(y, 5, 1), "labour_day")
        h(d(y, 5, 8), "victory_fr")
        h(easter.plusDays(39), "ascension")
        h(easter.plusDays(50), "whit_monday")
        h(d(y, 7, 14), "bastille")
        h(d(y, 8, 15), "assumption")
        h(d(y, 11, 1), "all_saints")
        h(d(y, 11, 11), "armistice")
        h(d(y, 12, 25), "christmas")
    }

    // ------------------------------------------------------------------

    private fun nth(y: Int, m: Int, dow: DayOfWeek, n: Int): LocalDate =
        d(y, m, 1).with(TemporalAdjusters.dayOfWeekInMonth(n, dow))

    private fun last(y: Int, m: Int, dow: DayOfWeek): LocalDate =
        d(y, m, 1).with(TemporalAdjusters.lastInMonth(dow))

    /** Gregorian (Western) Easter, Meeus/Jones/Butcher algorithm. */
    fun westernEaster(y: Int): LocalDate {
        val a = y % 19
        val b = y / 100
        val c = y % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val month = (h + l - 7 * m + 114) / 31
        val day = (h + l - 7 * m + 114) % 31 + 1
        return LocalDate.of(y, month, day)
    }

    /** Orthodox Easter: Julian computus converted to the Gregorian calendar (1900–2099). */
    fun orthodoxEaster(y: Int): LocalDate {
        val a = y % 4
        val b = y % 7
        val c = y % 19
        val d = (19 * c + 15) % 30
        val e = (2 * a + 4 * b - d + 34) % 7
        val month = (d + e + 114) / 31
        val day = (d + e + 114) % 31 + 1
        return LocalDate.of(y, month, day).plusDays(13)
    }

    /** Qingming (solar term), valid for 2001–2099. */
    private fun qingming(y: Int): LocalDate {
        val yy = y % 100
        val day = (yy * 0.2422 + 4.81).toInt() - yy / 4
        return LocalDate.of(y, 4, day)
    }

    // Hindu lunisolar festivals (central government gazetted dates).
    private val HOLI = mapOf(
        2024 to d(2024, 3, 25), 2025 to d(2025, 3, 14), 2026 to d(2026, 3, 4),
        2027 to d(2027, 3, 22), 2028 to d(2028, 3, 11), 2029 to d(2029, 3, 1),
        2030 to d(2030, 3, 20),
    )
    private val DUSSEHRA = mapOf(
        2024 to d(2024, 10, 12), 2025 to d(2025, 10, 2), 2026 to d(2026, 10, 20),
        2027 to d(2027, 10, 9),
    )
    private val DIWALI = mapOf(
        2024 to d(2024, 10, 31), 2025 to d(2025, 10, 20), 2026 to d(2026, 11, 8),
        2027 to d(2027, 10, 29), 2028 to d(2028, 10, 17), 2029 to d(2029, 11, 5),
        2030 to d(2030, 10, 26),
    )
}

/** Lunar calendar conversions backed by Android's built-in ICU. */
private object Lunar {
    private const val DAY_MS = 86_400_000L

    private inline fun forEachDay(year: Int, action: (LocalDate, Long) -> Unit) {
        var date = LocalDate.of(year, 1, 1)
        while (date.year == year) {
            action(date, date.toEpochDay() * DAY_MS + DAY_MS / 2) // noon UTC
            date = date.plusDays(1)
        }
    }

    /** Gregorian dates in [year] of the given (lunar month, lunar day) pairs (non-leap months). */
    fun chineseDates(year: Int, wanted: Set<Pair<Int, Int>>): Map<Pair<Int, Int>, LocalDate> {
        val cal = ChineseCalendar(TimeZone.getTimeZone("UTC"), ULocale.ROOT)
        val result = HashMap<Pair<Int, Int>, LocalDate>()
        forEachDay(year) { date, millis ->
            cal.timeInMillis = millis
            if (cal.get(Calendar.IS_LEAP_MONTH) == 0) {
                val key = (cal.get(Calendar.MONTH) + 1) to cal.get(Calendar.DAY_OF_MONTH)
                if (key in wanted && key !in result) result[key] = date
            }
        }
        return result
    }

    /** First day(s) of Shawwal (Eid al-Fitr) in [year], Umm al-Qura calendar. */
    fun shawwalFirst(year: Int): List<LocalDate> {
        val cal = IslamicCalendar(TimeZone.getTimeZone("UTC"), ULocale.ROOT)
        cal.setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA)
        val result = ArrayList<LocalDate>()
        forEachDay(year) { date, millis ->
            cal.timeInMillis = millis
            if (cal.get(Calendar.MONTH) == 9 && cal.get(Calendar.DAY_OF_MONTH) == 1) result += date
        }
        return result
    }
}

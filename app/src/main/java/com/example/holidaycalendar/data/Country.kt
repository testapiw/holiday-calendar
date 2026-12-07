package com.example.holidaycalendar.data

import android.content.Context
import android.telephony.TelephonyManager
import java.time.DayOfWeek
import java.util.Locale

enum class Country(val code: String, val weekStart: DayOfWeek) {
    UA("UA", DayOfWeek.MONDAY),
    CN("CN", DayOfWeek.MONDAY),
    US("US", DayOfWeek.SUNDAY),
    IN("IN", DayOfWeek.SUNDAY),
    DE("DE", DayOfWeek.MONDAY),
    FR("FR", DayOfWeek.MONDAY);

    /** Weekend days (Saturday and Sunday for every supported country). */
    val weekend: Set<DayOfWeek> = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)

    /** Flag emoji built from regional indicator symbols. */
    val flag: String
        get() = code.uppercase().map { Character.toChars(0x1F1E6 + (it - 'A')) }
            .joinToString("") { String(it) }

    fun displayName(locale: Locale): String =
        Locale("", code).getDisplayCountry(locale).replaceFirstChar { it.titlecase(locale) }

    companion object {
        fun fromCode(code: String?): Country? =
            entries.firstOrNull { it.code.equals(code?.trim(), ignoreCase = true) }

        /**
         * Detects the user's country: mobile network → SIM card → system locale.
         * Falls back to a country matching the system language, then to the USA.
         */
        fun detect(context: Context): Country {
            val tm = context.getSystemService(TelephonyManager::class.java)
            val candidates = listOf(
                runCatching { tm?.networkCountryIso }.getOrNull(),
                runCatching { tm?.simCountryIso }.getOrNull(),
                Locale.getDefault().country,
            )
            candidates.firstNotNullOfOrNull { fromCode(it) }?.let { return it }
            return when (Locale.getDefault().language) {
                "uk" -> UA
                "zh" -> CN
                "hi" -> IN
                "de" -> DE
                "fr" -> FR
                else -> US
            }
        }
    }
}

package com.example.holidaycalendar

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import com.example.holidaycalendar.data.AppLanguage
import com.example.holidaycalendar.data.Country
import com.example.holidaycalendar.ui.CalendarScreen
import com.example.holidaycalendar.ui.CalendarTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = getSharedPreferences("settings", Context.MODE_PRIVATE)
        val detectedCountry = Country.detect(this)

        setContent {
            // null = automatic
            var countryCode by remember { mutableStateOf(prefs.getString(KEY_COUNTRY, null)) }
            var languageCode by remember { mutableStateOf(prefs.getString(KEY_LANGUAGE, null)) }

            CalendarTheme {
                CalendarScreen(
                    country = Country.fromCode(countryCode) ?: detectedCountry,
                    language = AppLanguage.fromCode(languageCode) ?: AppLanguage.system(),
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
                )
            }
        }
    }

    private companion object {
        const val KEY_COUNTRY = "country"
        const val KEY_LANGUAGE = "language"
    }
}

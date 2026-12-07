# Holiday Calendar

Offline Android calendar that highlights weekends and public holidays for
🇺🇦 Ukraine, 🇨🇳 China, 🇺🇸 USA, 🇮🇳 India, 🇩🇪 Germany and 🇫🇷 France.

**Website:** https://halch.dev/calendar/ · **Privacy policy:** https://halch.dev/calendar/privacy.html

## Features

- Month grid with weekends marked and public holidays highlighted in red; observed days off (USA) in orange.
- Swipe or use the arrows to change months; tap the title to jump back to today.
- Tap a day to see its date and holiday name; the list below the grid shows all holidays of the month.
- Country is detected automatically (mobile network → SIM card → system locale), no permissions needed.
- Country and UI language can be changed in settings:
  English, Українська, Русский, 中文, हिन्दी, Deutsch, Français.
- Week starts on Monday (UA, CN, DE, FR) or Sunday (US, IN).
- Square-cornered UI: no rounded corners anywhere.
- Fully offline: no internet permission, no ads, no analytics.

## How holidays are calculated

All dates are computed on the device:

| Country | Source / rules |
|---|---|
| Ukraine | Labour Code, art. 73 (rules in force since 2023); Orthodox Easter and Trinity |
| China | Statutory holidays (rules in force since 2025); lunar dates via built-in ICU `ChineseCalendar` |
| USA | Federal holidays, including observed days for weekend dates |
| India | National holidays, Good Friday, Christmas, Eid al-Fitr (ICU Umm al-Qura + 1 day); Holi, Dussehra, Diwali from a table (2024–2030; Dussehra 2024–2027) |
| Germany | Nationwide holidays only (no state holidays) |
| France | Jours fériés of metropolitan France |

Limitations: China's official make-up working days and regional holidays are not shown;
lunar festival dates for India are approximate.

## Tech stack

Kotlin · Jetpack Compose · Material 3 · `java.time` · `android.icu`
minSdk 26 (Android 8.0) · targetSdk 36 (Android 16) · AGP 8.11 · Gradle 8.13

```
app/src/main/java/com/example/holidaycalendar/
├── MainActivity.kt          settings persistence, entry point
├── data/
│   ├── Country.kt           supported countries, auto-detection
│   ├── Holidays.kt          holiday rules, Easter / lunar calculations
│   └── Strings.kt           UI and holiday name translations
└── ui/
    ├── CalendarScreen.kt    month pager, grid, holiday list
    ├── SettingsDialog.kt    country and language selection
    └── Theme.kt             square shapes, colors
```

## Build

Requirements: JDK 17 and Android SDK with platform 36 (or Android Studio).

```bash
./gradlew assembleDebug      # app/build/outputs/apk/debug/app-debug.apk
```

### Release (Google Play)

Create `keystore.properties` in the project root (it is git-ignored):

```properties
storeFile=/path/to/upload-keystore.jks
storePassword=...
keyAlias=upload
keyPassword=...
```

Then build the signed bundle:

```bash
./gradlew bundleRelease      # app/build/outputs/bundle/release/app-release.aab
```

## Landing page

`site/calendar/` contains the static landing page and privacy policy served at https://halch.dev/calendar/.

## License

All rights reserved unless a license file is added.

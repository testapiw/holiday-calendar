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
- Notes and reminders: long-press a day (or "+ Add note" under it), optional time, repeat every
  N days / weeks / months / years, a fixed number of times or forever. Days with notes are circled;
  today's circle blinks.
- Reminder alerts are configurable: vibration, notification, text on lock screen, and a quiet
  status-bar dot (which also gives the launcher icon its badge) on days with notes. With all alerts
  off the app needs no permissions; the notification permission is requested only when turned on.
- Settings can delete past notes or all notes. Notes are stored only on the device.
- Square-cornered UI: no rounded corners anywhere.
- Fully offline: no internet permission, no ads, no analytics.

Optional permissions (reminders only): notifications, exact alarms, run at startup (to restore
alarms after reboot), vibration.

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

## Changes

### 1.1 — 2026-12-10 (versionCode 2)

- **Notes and reminders.** Long-press a day or tap "+ Add note" under the selected day. A note can
  have an optional time (then it is a reminder) and a repeat: every N days, weeks, months or years,
  a fixed number of times or forever. Tap a note to edit or delete it.
- **Calendar marks.** Days with notes are circled in green; today's circle blinks. New "Note" item in the legend.
- **Alert settings** (Settings → Reminders): vibration, notification, text on the lock screen
  (hidden by default), and a quiet status-bar dot on days with notes, which also shows the
  launcher icon badge. With all alerts off the app needs no permissions.
- **Permissions, all optional and used only for reminders:** notifications (asked only when turned
  on), exact alarms (a link in settings if Android has not granted them), start after reboot (to
  restore alarms), vibration. Reminders are re-scheduled after reboot, time or time-zone change and app update.
- **Data cleanup** (Settings → Data): delete past notes or all notes, with confirmation.
- Notes are stored only on the device, in the app's private storage (`notes.json`), without encryption:
  the app has no internet access and other apps cannot read it.
- Privacy policy, store listing and landing page updated.

### 1.0 — 2026-12-07 (versionCode 1)

- First release: holiday calendar for Ukraine, China, USA, India, Germany and France; 7 UI languages;
  automatic country detection; fully offline, no permissions.

## Landing page

`site/calendar/` contains the static landing page and privacy policy served at https://halch.dev/calendar/.

## License

All rights reserved unless a license file is added.

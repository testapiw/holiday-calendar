package com.example.holidaycalendar.data

import java.util.Locale

/** UI languages. Translation arrays below follow this exact order. */
enum class AppLanguage(val code: String) {
    EN("en"), UK("uk"), RU("ru"), ZH("zh"), HI("hi"), DE("de"), FR("fr");

    val locale: Locale get() = Locale.forLanguageTag(code)

    val nativeName: String
        get() = locale.getDisplayLanguage(locale).replaceFirstChar { it.titlecase(locale) }

    companion object {
        fun fromCode(code: String?): AppLanguage? =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) }

        fun system(): AppLanguage = fromCode(Locale.getDefault().language) ?: EN
    }
}

object Strings {

    //                         en, uk, ru, zh, hi, de, fr
    private val ui: Map<String, Array<String>> = mapOf(
        "settings" to arrayOf("Settings", "Налаштування", "Настройки", "设置", "सेटिंग्स", "Einstellungen", "Paramètres"),
        "country" to arrayOf("Country", "Країна", "Страна", "国家", "देश", "Land", "Pays"),
        "language" to arrayOf("Language", "Мова", "Язык", "语言", "भाषा", "Sprache", "Langue"),
        "auto" to arrayOf("Automatic", "Автоматично", "Автоматически", "自动", "स्वचालित", "Automatisch", "Automatique"),
        "holidays_month" to arrayOf("Holidays this month", "Свята цього місяця", "Праздники в этом месяце", "本月节假日", "इस महीने की छुट्टियाँ", "Feiertage in diesem Monat", "Jours fériés du mois"),
        "no_holidays" to arrayOf("No public holidays", "Немає державних свят", "Нет государственных праздников", "无法定节假日", "कोई सार्वजनिक अवकाश नहीं", "Keine gesetzlichen Feiertage", "Aucun jour férié"),
        "today" to arrayOf("Today", "Сьогодні", "Сегодня", "今天", "आज", "Heute", "Aujourd'hui"),
        "weekend" to arrayOf("Weekend", "Вихідний", "Выходной", "周末", "सप्ताहांत", "Wochenende", "Week-end"),
        "workday" to arrayOf("Working day", "Робочий день", "Рабочий день", "工作日", "कार्य दिवस", "Arbeitstag", "Jour ouvré"),
        "holiday" to arrayOf("Holiday", "Свято", "Праздник", "节假日", "अवकाश", "Feiertag", "Jour férié"),
        "observed" to arrayOf("day off in lieu", "перенесений вихідний", "перенесённый выходной", "补假", "स्थानांतरित अवकाश", "Ersatzfeiertag", "jour de congé reporté"),
        "close" to arrayOf("Close", "Закрити", "Закрыть", "关闭", "बंद करें", "Schließen", "Fermer"),
        "prev" to arrayOf("Previous month", "Попередній місяць", "Предыдущий месяц", "上个月", "पिछला महीना", "Vorheriger Monat", "Mois précédent"),
        "next" to arrayOf("Next month", "Наступний місяць", "Следующий месяц", "下个月", "अगला महीना", "Nächster Monat", "Mois suivant"),
        "notes" to arrayOf("Notes", "Нотатки", "Заметки", "笔记", "नोट्स", "Notizen", "Notes"),
        "note" to arrayOf("Note", "Нотатка", "Заметка", "笔记", "नोट", "Notiz", "Note"),
        "add_note" to arrayOf("Add note", "Додати нотатку", "Добавить заметку", "添加笔记", "नोट जोड़ें", "Notiz hinzufügen", "Ajouter une note"),
        "edit_note" to arrayOf("Edit note", "Редагувати нотатку", "Изменить заметку", "编辑笔记", "नोट संपादित करें", "Notiz bearbeiten", "Modifier la note"),
        "note_text" to arrayOf("Text", "Текст", "Текст", "内容", "पाठ", "Text", "Texte"),
        "remind_at" to arrayOf("Remind at", "Нагадати о", "Напомнить в", "提醒时间", "याद दिलाएँ", "Erinnern um", "Rappeler à"),
        "repeat" to arrayOf("Repeat", "Повтор", "Повтор", "重复", "दोहराएँ", "Wiederholen", "Répéter"),
        "r_none" to arrayOf("Once", "Один раз", "Один раз", "一次", "एक बार", "Einmal", "Une fois"),
        "r_daily" to arrayOf("Days", "Дні", "Дни", "天", "दिन", "Tage", "Jours"),
        "r_weekly" to arrayOf("Weeks", "Тижні", "Недели", "周", "सप्ताह", "Wochen", "Semaines"),
        "r_monthly" to arrayOf("Months", "Місяці", "Месяцы", "月", "महीने", "Monate", "Mois"),
        "r_yearly" to arrayOf("Years", "Роки", "Годы", "年", "वर्ष", "Jahre", "Années"),
        "interval" to arrayOf("Every", "Кожні", "Каждые", "每隔", "हर", "Alle", "Tous les"),
        "times" to arrayOf("Times (0 = no limit)", "Разів (0 = без обмежень)", "Раз (0 = без ограничений)", "次数（0 = 不限）", "बार (0 = असीमित)", "Mal (0 = unbegrenzt)", "Fois (0 = illimité)"),
        "save" to arrayOf("Save", "Зберегти", "Сохранить", "保存", "सहेजें", "Speichern", "Enregistrer"),
        "cancel" to arrayOf("Cancel", "Скасувати", "Отмена", "取消", "रद्द करें", "Abbrechen", "Annuler"),
        "delete" to arrayOf("Delete", "Видалити", "Удалить", "删除", "हटाएँ", "Löschen", "Supprimer"),
        "reminders" to arrayOf("Reminders", "Нагадування", "Напоминания", "提醒", "रिमाइंडर", "Erinnerungen", "Rappels"),
        "reminder" to arrayOf("Reminder", "Нагадування", "Напоминание", "提醒", "रिमाइंडर", "Erinnerung", "Rappel"),
        "alert_vibrate" to arrayOf("Vibration", "Вібрація", "Вибрация", "振动", "कंपन", "Vibration", "Vibration"),
        "alert_push" to arrayOf("Notification", "Сповіщення", "Уведомление", "通知", "सूचना", "Benachrichtigung", "Notification"),
        "alert_lockscreen" to arrayOf("Show text on lock screen", "Показувати текст на заблокованому екрані", "Показывать текст на экране блокировки", "在锁屏上显示内容", "लॉक स्क्रीन पर पाठ दिखाएँ", "Text auf dem Sperrbildschirm zeigen", "Afficher le texte sur l'écran verrouillé"),
        "alert_today_dot" to arrayOf("Dot in status bar on days with notes", "Точка в рядку стану в дні з нотатками", "Точка в строке состояния в дни с заметками", "有笔记的日子在状态栏显示圆点", "नोट वाले दिनों में स्टेटस बार में बिंदु", "Punkt in der Statusleiste an Tagen mit Notizen", "Point dans la barre d'état les jours avec notes"),
        "alert_hint" to arrayOf(
            "With everything off, notes are only marked in the calendar and the app needs no permissions.",
            "Якщо все вимкнено, нотатки лише позначаються в календарі, і застосунку не потрібні дозволи.",
            "Если всё выключено, заметки только отмечаются в календаре, и приложению не нужны разрешения.",
            "全部关闭时，笔记仅在日历中标记，应用无需任何权限。",
            "सब बंद होने पर नोट केवल कैलेंडर में दिखते हैं और ऐप को किसी अनुमति की ज़रूरत नहीं होती।",
            "Ist alles aus, werden Notizen nur im Kalender markiert und die App braucht keine Berechtigungen.",
            "Tout désactivé : les notes sont seulement marquées dans le calendrier et l'app n'a besoin d'aucune autorisation.",
        ),
        "notif_blocked" to arrayOf("Notifications are off for this app — open system settings", "Сповіщення вимкнено — відкрити налаштування системи", "Уведомления отключены — открыть настройки системы", "此应用的通知已关闭 — 打开系统设置", "सूचनाएँ बंद हैं — सिस्टम सेटिंग्स खोलें", "Benachrichtigungen sind aus — Systemeinstellungen öffnen", "Notifications désactivées — ouvrir les paramètres système"),
        "exact_off" to arrayOf("Reminders may be a few minutes late — allow exact alarms", "Нагадування можуть запізнюватися на кілька хвилин — дозволити точні будильники", "Напоминания могут опаздывать на несколько минут — разрешить точные будильники", "提醒可能延迟几分钟 — 允许精确闹钟", "रिमाइंडर कुछ मिनट देर से आ सकते हैं — सटीक अलार्म की अनुमति दें", "Erinnerungen können sich um Minuten verspäten — genaue Wecker erlauben", "Les rappels peuvent avoir quelques minutes de retard — autoriser les alarmes exactes"),
        "data" to arrayOf("Data", "Дані", "Данные", "数据", "डेटा", "Daten", "Données"),
        "clear_past" to arrayOf("Delete past notes", "Видалити минулі нотатки", "Удалить прошедшие заметки", "删除过去的笔记", "पुराने नोट हटाएँ", "Vergangene Notizen löschen", "Supprimer les notes passées"),
        "clear_all" to arrayOf("Delete all notes", "Видалити всі нотатки", "Удалить все заметки", "删除所有笔记", "सभी नोट हटाएँ", "Alle Notizen löschen", "Supprimer toutes les notes"),
        "confirm_delete" to arrayOf("Notes to delete", "Нотаток буде видалено", "Будет удалено заметок", "将删除的笔记数", "हटाए जाने वाले नोट", "Zu löschende Notizen", "Notes à supprimer"),
        "today_notes" to arrayOf("Notes today", "Нотатки на сьогодні", "Заметки на сегодня", "今日笔记", "आज के नोट", "Notizen heute", "Notes du jour"),
        "note_UA" to arrayOf(
            "Under martial law, public holidays are not days off.",
            "Під час воєнного стану святкові дні не є вихідними.",
            "Во время военного положения праздничные дни не являются выходными.",
            "战时状态期间，节日不放假。",
            "मार्शल लॉ के दौरान सार्वजनिक अवकाश छुट्टी के दिन नहीं होते।",
            "Während des Kriegsrechts sind Feiertage keine arbeitsfreien Tage.",
            "Pendant la loi martiale, les jours fériés ne sont pas chômés.",
        ),
        "note_CN" to arrayOf(
            "Official make-up working days are not shown.",
            "Офіційні перенесення робочих днів не показані.",
            "Официальные переносы рабочих дней не показаны.",
            "未显示官方调休上班日。",
            "आधिकारिक प्रतिपूरक कार्य दिवस नहीं दिखाए गए हैं।",
            "Offizielle Ersatzarbeitstage werden nicht angezeigt.",
            "Les jours ouvrés de compensation officiels ne sont pas affichés.",
        ),
        "note_US" to arrayOf(
            "Federal holidays.",
            "Федеральні свята.",
            "Федеральные праздники.",
            "联邦假日。",
            "संघीय अवकाश।",
            "Bundesfeiertage.",
            "Jours fériés fédéraux.",
        ),
        "note_IN" to arrayOf(
            "Dates of lunar festivals are approximate; regional holidays are not shown.",
            "Дати місячних свят приблизні; регіональні свята не показані.",
            "Даты лунных праздников приблизительны; региональные праздники не показаны.",
            "农历节日日期为近似值；未显示地区性假日。",
            "चंद्र त्योहारों की तिथियाँ अनुमानित हैं; क्षेत्रीय अवकाश नहीं दिखाए गए।",
            "Daten der Mondfeste sind ungefähr; regionale Feiertage werden nicht angezeigt.",
            "Les dates des fêtes lunaires sont approximatives ; les fêtes régionales ne sont pas affichées.",
        ),
        "note_DE" to arrayOf(
            "Nationwide holidays only; state holidays are not shown.",
            "Лише загальнонаціональні свята; свята федеральних земель не показані.",
            "Только общенациональные праздники; праздники земель не показаны.",
            "仅显示全国性节日；未显示各州节日。",
            "केवल राष्ट्रव्यापी अवकाश; राज्य अवकाश नहीं दिखाए गए।",
            "Nur bundesweite Feiertage; Landesfeiertage werden nicht angezeigt.",
            "Jours fériés nationaux uniquement ; fêtes des Länder non affichées.",
        ),
        "note_FR" to arrayOf(
            "Holidays of metropolitan France.",
            "Свята метрополії Франції.",
            "Праздники метрополии Франции.",
            "法国本土节假日。",
            "महानगरीय फ़्रांस के अवकाश।",
            "Feiertage im französischen Mutterland.",
            "Jours fériés de France métropolitaine.",
        ),
    )

    //                         en, uk, ru, zh, hi, de, fr
    private val holidays: Map<String, Array<String>> = mapOf(
        "new_year" to arrayOf("New Year's Day", "Новий рік", "Новый год", "元旦", "नव वर्ष", "Neujahr", "Jour de l'An"),
        "womens_day" to arrayOf("International Women's Day", "Міжнародний жіночий день", "Международный женский день", "国际妇女节", "अंतर्राष्ट्रीय महिला दिवस", "Internationaler Frauentag", "Journée internationale des femmes"),
        "orthodox_easter" to arrayOf("Easter (Orthodox)", "Великдень", "Пасха (православная)", "东正教复活节", "ईस्टर (ऑर्थोडॉक्स)", "Orthodoxes Osterfest", "Pâques orthodoxes"),
        "trinity" to arrayOf("Trinity Sunday (Orthodox Pentecost)", "Трійця", "Троица", "东正教圣灵降临节", "ट्रिनिटी (ऑर्थोडॉक्स पेंटेकोस्ट)", "Orthodoxes Pfingsten", "Pentecôte orthodoxe"),
        "labour_day" to arrayOf("Labour Day", "День праці", "День труда", "劳动节", "श्रमिक दिवस", "Tag der Arbeit", "Fête du Travail"),
        "remembrance_ua" to arrayOf("Day of Remembrance and Victory over Nazism", "День пам'яті та перемоги над нацизмом", "День памяти и победы над нацизмом", "纪念和战胜纳粹日", "स्मृति और नाज़ीवाद पर विजय दिवस", "Tag der Erinnerung und des Sieges über den Nazismus", "Jour du souvenir et de la victoire sur le nazisme"),
        "constitution_ua" to arrayOf("Constitution Day", "День Конституції України", "День Конституции Украины", "宪法日", "संविधान दिवस", "Tag der Verfassung", "Fête de la Constitution"),
        "statehood_ua" to arrayOf("Statehood Day", "День Української Державності", "День украинской государственности", "乌克兰国家地位日", "यूक्रेनी राज्यत्व दिवस", "Tag der ukrainischen Staatlichkeit", "Jour de l'État ukrainien"),
        "independence_ua" to arrayOf("Independence Day of Ukraine", "День Незалежності України", "День независимости Украины", "乌克兰独立日", "यूक्रेन स्वतंत्रता दिवस", "Unabhängigkeitstag der Ukraine", "Fête de l'Indépendance de l'Ukraine"),
        "defenders_ua" to arrayOf("Defenders Day", "День захисників і захисниць України", "День защитников и защитниц Украины", "保卫者日", "रक्षक दिवस", "Tag der Verteidiger", "Journée des défenseurs"),
        "christmas" to arrayOf("Christmas Day", "Різдво Христове", "Рождество Христово", "圣诞节", "क्रिसमस", "1. Weihnachtsfeiertag", "Noël"),
        "christmas2" to arrayOf("St. Stephen's Day", "Другий день Різдва", "Второй день Рождества", "圣诞节次日", "क्रिसमस का दूसरा दिन", "2. Weihnachtsfeiertag", "Lendemain de Noël"),
        "spring_festival_eve" to arrayOf("Chinese New Year's Eve", "Переддень Китайського Нового року", "Канун Китайского Нового года", "除夕", "चीनी नव वर्ष की पूर्व संध्या", "Chinesischer Silvester", "Veille du Nouvel An chinois"),
        "spring_festival" to arrayOf("Spring Festival (Chinese New Year)", "Свято Весни (Китайський Новий рік)", "Праздник Весны (Китайский Новый год)", "春节", "वसंत महोत्सव (चीनी नव वर्ष)", "Frühlingsfest (Chinesisches Neujahr)", "Fête du Printemps (Nouvel An chinois)"),
        "qingming" to arrayOf("Qingming Festival", "Свято Цінмін", "Праздник Цинмин", "清明节", "चिंगमिंग महोत्सव", "Qingming-Fest", "Fête de Qingming"),
        "dragon_boat" to arrayOf("Dragon Boat Festival", "Свято човнів-драконів", "Праздник драконьих лодок", "端午节", "ड्रैगन बोट महोत्सव", "Drachenbootfest", "Fête des bateaux-dragons"),
        "mid_autumn" to arrayOf("Mid-Autumn Festival", "Свято середини осені", "Праздник середины осени", "中秋节", "मध्य-शरद महोत्सव", "Mondfest", "Fête de la mi-automne"),
        "national_day_cn" to arrayOf("National Day", "День утворення КНР", "День образования КНР", "国庆节", "राष्ट्रीय दिवस", "Nationalfeiertag", "Fête nationale"),
        "mlk" to arrayOf("Martin Luther King Jr. Day", "День Мартіна Лютера Кінга", "День Мартина Лютера Кинга", "马丁·路德·金纪念日", "मार्टिन लूथर किंग जूनियर दिवस", "Martin-Luther-King-Tag", "Jour de Martin Luther King"),
        "presidents" to arrayOf("Washington's Birthday (Presidents' Day)", "День президентів", "День президентов", "总统日", "राष्ट्रपति दिवस", "Presidents' Day", "Jour des présidents"),
        "memorial" to arrayOf("Memorial Day", "День пам'яті загиблих", "День памяти павших", "阵亡将士纪念日", "स्मृति दिवस", "Memorial Day", "Memorial Day"),
        "juneteenth" to arrayOf("Juneteenth", "Джунтінс (День свободи)", "Джунтинс (День свободы)", "六月节", "जूनटीन्थ", "Juneteenth", "Juneteenth"),
        "independence_us" to arrayOf("Independence Day", "День незалежності США", "День независимости США", "美国独立日", "स्वतंत्रता दिवस (अमेरिका)", "Unabhängigkeitstag", "Fête de l'Indépendance"),
        "labor_us" to arrayOf("Labor Day", "День праці (США)", "День труда (США)", "劳工节", "श्रम दिवस", "Labor Day", "Fête du Travail (États-Unis)"),
        "columbus" to arrayOf("Columbus Day", "День Колумба", "День Колумба", "哥伦布日", "कोलंबस दिवस", "Columbus Day", "Jour de Christophe Colomb"),
        "veterans" to arrayOf("Veterans Day", "День ветеранів", "День ветеранов", "退伍军人节", "वयोवृद्ध दिवस", "Veterans Day", "Jour des anciens combattants"),
        "thanksgiving" to arrayOf("Thanksgiving Day", "День подяки", "День благодарения", "感恩节", "थैंक्सगिविंग", "Thanksgiving", "Thanksgiving"),
        "republic_in" to arrayOf("Republic Day", "День Республіки", "День Республики", "共和国日", "गणतंत्र दिवस", "Tag der Republik", "Fête de la République"),
        "holi" to arrayOf("Holi", "Голі", "Холи", "洒红节", "होली", "Holi", "Holi"),
        "good_friday" to arrayOf("Good Friday", "Страсна п'ятниця", "Страстная пятница", "耶稣受难日", "गुड फ्राइडे", "Karfreitag", "Vendredi saint"),
        "eid_fitr" to arrayOf("Eid al-Fitr", "Ід аль-Фітр", "Ураза-байрам (Ид аль-Фитр)", "开斋节", "ईद-उल-फ़ितर", "Zuckerfest (Eid al-Fitr)", "Aïd el-Fitr"),
        "independence_in" to arrayOf("Independence Day", "День незалежності Індії", "День независимости Индии", "印度独立日", "स्वतंत्रता दिवस", "Unabhängigkeitstag", "Fête de l'Indépendance"),
        "gandhi" to arrayOf("Gandhi Jayanti", "День народження Ганді", "День рождения Ганди", "甘地诞辰纪念日", "गांधी जयंती", "Gandhi Jayanti", "Gandhi Jayanti"),
        "dussehra" to arrayOf("Dussehra", "Дасара", "Дуссера", "十胜节", "दशहरा", "Dussehra", "Dussehra"),
        "diwali" to arrayOf("Diwali", "Дівалі", "Дивали", "排灯节", "दीपावली", "Diwali", "Diwali"),
        "easter_monday" to arrayOf("Easter Monday", "Великодній понеділок", "Пасхальный понедельник", "复活节星期一", "ईस्टर सोमवार", "Ostermontag", "Lundi de Pâques"),
        "ascension" to arrayOf("Ascension Day", "Вознесіння", "Вознесение", "耶稣升天节", "स्वर्गारोहण दिवस", "Christi Himmelfahrt", "Ascension"),
        "whit_monday" to arrayOf("Whit Monday", "Понеділок Святого Духа", "Духов день", "圣灵降临节星期一", "व्हिट सोमवार", "Pfingstmontag", "Lundi de Pentecôte"),
        "unity_de" to arrayOf("German Unity Day", "День німецької єдності", "День германского единства", "德国统一日", "जर्मन एकता दिवस", "Tag der Deutschen Einheit", "Jour de l'Unité allemande"),
        "victory_fr" to arrayOf("Victory in Europe Day", "День Перемоги 1945", "День Победы 1945", "欧洲胜利日", "यूरोप में विजय दिवस", "Tag des Sieges 1945", "Victoire 1945"),
        "bastille" to arrayOf("Bastille Day", "День взяття Бастилії", "День взятия Бастилии", "法国国庆日", "बैस्टिल दिवस", "Nationalfeiertag (Sturm auf die Bastille)", "Fête nationale"),
        "assumption" to arrayOf("Assumption Day", "Успіння Богородиці", "Успение Богородицы", "圣母升天节", "धारणा दिवस", "Mariä Himmelfahrt", "Assomption"),
        "all_saints" to arrayOf("All Saints' Day", "День усіх святих", "День всех святых", "诸圣节", "सर्व संत दिवस", "Allerheiligen", "Toussaint"),
        "armistice" to arrayOf("Armistice Day", "День перемир'я 1918 року", "День перемирия 1918 года", "停战纪念日", "युद्धविराम दिवस", "Waffenstillstand 1918", "Armistice 1918"),
    )

    fun get(key: String, lang: AppLanguage): String = ui[key]?.get(lang.ordinal) ?: key

    fun holidayName(key: String, lang: AppLanguage): String = holidays[key]?.get(lang.ordinal) ?: key

    fun note(country: Country, lang: AppLanguage): String? = ui["note_${country.code}"]?.get(lang.ordinal)
}

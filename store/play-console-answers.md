# Ответы для анкет Play Console — Holiday Calendar

Приложение: `dev.halch.calendar`, бесплатное, без рекламы, без покупок,
без доступа в интернет. Данные не собирает. С версии 1.1 (versionCode 2) — заметки/напоминания,
хранятся только на устройстве; необязательные разрешения: POST_NOTIFICATIONS (запрос только при
включении уведомлений), SCHEDULE_EXACT_ALARM, RECEIVE_BOOT_COMPLETED, VIBRATE. USE_EXACT_ALARM
намеренно не используется — для него нужна декларация в Play Console.

## Создание приложения
| Поле | Ответ |
|---|---|
| App name | Holiday Calendar |
| Default language | English (United States) – en-US |
| App or game | App |
| Free or paid | Free |

## Main store listing (Основная страница)
- Тексты на 7 языках — `listing.md`. Языки добавляются кнопкой «Manage translations» → «Add your own translations».
- App icon — `icon-512.png`
- Feature graphic — `feature-1024x500.png`
- Phone screenshots — `../site/calendar/screenshots/1.png`, `2.png`, `3.png`
- Category: **Productivity** (или Tools)
- Contact: email `support@halch.dev`, website `https://halch.dev/calendar/`

## App content (Содержимое приложения)

### Privacy policy
`https://halch.dev/calendar/privacy.html`

### App access
**All functionality is available without special access** (вход не нужен).

### Ads
**No, my app does not contain ads.**

### Content rating (анкета IARC)
- Email: support@halch.dev
- Category: **All other app types** (утилиты, продуктивность)
- На все вопросы о насилии, сексуальном контенте, языке, наркотиках, азартных играх — **No**
- Взаимодействие пользователей / обмен контентом / местоположение — **No**
- Покупка цифровых товаров — **No**
- Ожидаемый рейтинг: **Everyone / 3+ / PEGI 3**

### Target audience
- Возрастные группы: **18 and over** (можно добавить 13–15 и 16–17).
- Не выбирайте группы до 13 лет: тогда приложение попадёт под программу Families с дополнительными требованиями.
- Appeals to children: **No**

### News app
**No**

### Data safety (Безопасность данных)
- Does your app collect or share any of the required user data types? → **No**
- Пояснение для себя: код страны мобильной сети или SIM-карты читается только на устройстве и никуда не передаётся, поэтому это не считается сбором данных.
- Итог в Google Play: «No data collected · No data shared».

### Government app
**No**

### Financial features
**My app doesn't provide any financial features**

### Health
**My app does not have any health features**

### Advertising ID
**No** (приложение не использует рекламный идентификатор).

## Testing → Closed testing
1. Create track → название, например `Closed testing`.
2. Countries/regions: все или нужные страны.
3. Testers: **Create email list**, добавьте ≥ 12 адресов Google-аккаунтов.
4. Create release → загрузить `app/build/outputs/bundle/release/app-release.aab`.
5. Release name: `1.0 (1)`, Release notes (en-US): `First release.`
6. Google Play App Signing: оставить включённым (по умолчанию).
7. Review release → Start rollout.
8. Отправить тестировщикам ссылку «Join on the web» со страницы теста.
9. Через 14 дней с ≥ 12 активными тестировщиками: Dashboard → **Apply for production**.

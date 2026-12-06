# Expressive Dialer

Звонилка для Android 13+ (целевая версия: Android 16) на Jetpack Compose и Material 3 Expressive.

Что умеет:
- тема Material 3 Expressive с динамическими цветами и пружинной анимацией клавиш;
- флаг и название страны по номеру (`+7` показывает 🇷🇺 и 🇰🇿, `+1` показывает 🇺🇸 и т.д.); если номер без `+`, берётся страна SIM;
- выбор SIM: на экране набора две кнопки вызова, из «Недавних» и «Контактов» появляется диалог выбора;
- языки: русский, английский, украинский (переключатель в «Настройках»);
- вкладки: клавиши, недавние, контакты, настройки.

## Как собрать APK через GitHub (с телефона)

1. Создайте репозиторий на GitHub и загрузите в него все файлы проекта (включая папку `.github`).
2. Откройте вкладку **Actions**, workflow **Build APK** запустится сам (или нажмите **Run workflow**).
3. Когда сборка завершится, откройте её и скачайте артефакт **ExpressiveDialer-debug** (внутри `app-debug.apk`).
4. Установите APK, разрешив установку из неизвестных источников.

Gradle wrapper не нужен: GitHub Actions ставит Gradle 8.13 сам.

## Ограничения первой версии

Приложение набирает номера через системный `TelecomManager`, а экран разговора показывает система. Чтобы свой экран звонка и роль «Телефон по умолчанию» заработали, нужен `InCallService`, это следующий этап.


## Expressive Phone custom visual update (v1.1)

- Dial-pad number keys now use an irregular organic cookie/blob silhouette instead of standard rounded rectangles.
- Keys shrink slightly when pressed and use the expressive tertiary-container color for pressed feedback.
- Added a continuously rotating and gently pulsing decorative cookie avatar above the number display.
- Existing tabs, contacts/call-log data access, country flag logic, language resources, SIM selection and call launching code were retained.

## Important status

This update is a visual refinement of the supplied Claude project, not a completed replacement for Google Phone. The project README's original limitation still applies: it does not yet include an `InCallService`, so Android/system UI handles the actual in-call screen. No APK was built or device-tested in this environment.


## v1.2 — own in-call UI (implementation stage)

Added:
- Android `InCallService` declaration with the required binding permission and metadata.
- A Compose in-call screen for incoming and active calls.
- Answer, reject, hang up, mute, speaker and hold/unhold controls.
- A high-priority ongoing call notification with a full-screen activity intent and CallStyle on Android 12+.
- A request for the Android default-dialer role at launch.

Important:
- This code is a development implementation and has not been built or tested on a physical phone in this environment.
- Android version, OEM, lock-screen policy and default-dialer role affect whether the custom incoming-call activity is shown over the lock screen. The notification remains the fallback.
- The system may deny full-screen notification presentation; Android 14+ also applies user-controlled full-screen-intent access.
- The app should be manually tested with two devices/SIMs, incoming calls, outgoing calls, Bluetooth, speaker and lock-screen states before everyday use.

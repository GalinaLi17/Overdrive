# Overdrive

**Автор:** Ли Галина Олеговна, группа 11-403

Android-приложение о Формуле-1. Состоит из двух частей:

- **Сезон** — всё о текущем чемпионате: лидеры, календарь, таблицы пилотов и команд, результаты гонок;
- **История** — «Легенда дня», архив всех сезонов с 1950 года, поиск пилотов и команд с биографией и статистикой.

Понравившихся пилотов и команды можно добавить в «Избранное». Поддерживаются светлая и тёмная темы, планшеты и складные устройства.

Данные: Jolpica F1 API, Wikipedia REST API, OpenF1.

## Установка готового APK

- [Сборка этапа 11 в Firebase App Distribution](https://appdistribution.firebase.google.com/testerapps/1:353637951410:android:0a2de449100bf04b4ae6ab/releases/50uqibegj9078?utm_source=firebase-console)
- [Firebase App Tester — актуальные доступные сборки](https://appdistribution.firebase.google.com/)

Для установки необходимо принять приглашение в группу тестировщиков и войти
в Firebase App Tester с соответствующим Google-аккаунтом.
Открыть Overdrive, выбрать последний доступный релиз, скачать и установить APK.
После запуска можно зарегистрировать локальную учётную запись в приложении.
Android Studio для установки готовой сборки не требуется.

## Архитектура

- `app` — точка входа, тема, навигация между разделами.
- `core` — общая инфраструктура, данные, бизнес-логика и дизайн-система.
- `feature` — 6 функциональных модулей: auth, season, history, details, favorites, profile.
  Каждый разделён на `api` (навигационные ключи) и `impl` (реализация).

Стек: Kotlin, Jetpack Compose, MVI, Navigation 3, Hilt, Room, DataStore,
Retrofit, OkHttp, Kotlin Serialization, Coil 3, Firebase.

## Сборка и запуск

Открыть проект в Android Studio, выполнить Gradle Sync и запустить конфигурацию `app`
на устройстве Android 8.0 (API 26) или новее. Для локальной сборки нужен
`app/google-services.json` из настроек Firebase-проекта. В CI этот файл создаётся из секрета
GitHub Actions; добавлять его в репозиторий не нужно.

Сборка APK:

```bash
./gradlew :app:assembleDebug
```

## Проверка проекта

Юнит-тесты всех модулей и статический анализ:

```bash
./gradlew detekt unitTest
```

Отчёт Kover по бизнес-логике (use case'ам из `core:domain`):

```bash
./gradlew :core:domain:koverHtmlReport :core:domain:koverXmlReport
```

HTML-отчёт: `core/domain/build/reports/kover/html/index.html`.
В Windows из PowerShell используется `.\gradlew` вместо `./gradlew`.

GitHub Actions на каждый PR запускает detekt, юнит-тесты, формирует отчёт Kover, собирает APK
и публикует сборку в Firebase App Distribution. Отчёты доступны в артефакте `reports`
соответствующего запуска.

- [Успешный запуск CI/CD этапа 11 — detekt, unit-тесты, Kover, сборка и публикация](https://github.com/GalinaLi17/Overdrive/actions/runs/52007612298).
- [Все запуски CI/CD](https://github.com/GalinaLi17/Overdrive/actions).

## Мониторинг

- **Analytics** — событие `screen_view` при создании ViewModel экрана.
- **Crashlytics** — отчёты о сбоях; тестовая кнопка находится в профиле debug-сборки.
- **Performance** — сетевые метрики и длительность загрузки основных экранов
  (`season_load`, `season_refresh`, `history_load`, `season_history_load`,
  `race_results_load`, `driver_details_load`, `constructor_details_load`).

## Скриншоты Firebase Console

### Analytics

Firebase Analytics, DebugView: зарегистрированы события открытия экранов
`screen_view` (26 событий за 30 минут).

![Firebase Analytics — screen_view в DebugView](docs/screenshots/firebase-analytics.webp)

### Crashlytics

Firebase Crashlytics: зафиксирован намеренно вызванный тестовый сбой
`TestCrashException` из `ProfileViewModel`. Сбой использован для проверки интеграции
и не является ошибкой штатной работы приложения.

![Firebase Crashlytics — тестовый сбой](docs/screenshots/firebase-crashlytics.webp)

### Performance

Результаты проверки этапа 10: в консоли отображаются все семь пользовательских трейсов загрузки.

![Firebase Performance — пользовательские трейсы](docs/screenshots/firebase-performance.webp)

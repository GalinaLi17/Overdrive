# Overdrive

**Автор:** Ли Галина Олеговна, группа 11-403

Android-приложение о Формуле-1. Состоит из двух частей:

- **Сезон** — всё о текущем чемпионате: лидеры, календарь, таблицы пилотов и команд, результаты гонок;
- **История** — «Легенда дня», архив всех сезонов с 1950 года, поиск пилотов и команд с биографией и статистикой.

Понравившихся пилотов и команды можно добавить в «Избранное». Поддерживаются светлая и тёмная темы, планшеты и складные устройства.

Данные: Jolpica F1 API, Wikipedia REST API, OpenF1.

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

## Мониторинг

- **Analytics** — событие `screen_view` при создании ViewModel экрана.
- **Crashlytics** — отчёты о сбоях; тестовая кнопка находится в профиле debug-сборки.
- **Performance** — сетевые метрики и длительность загрузки основных экранов
  (`season_load`, `season_refresh`, `history_load`, `season_history_load`,
  `race_results_load`, `driver_details_load`, `constructor_details_load`).

# Overdrive 🏎️

**Автор:** Ли Галина Олеговна, группа 11-403

Android-приложение о Формуле-1. Состоит из двух частей:

- **Сезон** — всё о текущем чемпионате: лидеры, календарь, таблицы пилотов и команд, результаты гонок;
- **История** — «Легенда дня», архив всех сезонов с 1950 года, поиск пилотов и команд с биографией и статистикой.

Понравившихся пилотов и команды можно добавить в личный «Зал славы».
Поддерживаются светлая и тёмная темы, планшеты и складные устройства.

Данные: [Jolpica F1 API](https://github.com/jolpica/jolpica-f1), Wikipedia REST API, [OpenF1](https://openf1.org).

## Стек
Kotlin · Jetpack Compose · MVI · Navigation 3 · Hilt · Room · DataStore · Retrofit + OkHttp + Kotlin Serialization · Coil 3 · Firebase (Analytics, Crashlytics, Performance, App Distribution) · detekt · GitHub Actions

## Сборка и запуск
1. Скачайте `google-services.json` из Firebase Console (Project settings → Your apps) и положите в папку `app/`.
   Файл не хранится в репозитории, потому что содержит ключи проекта.
2. Откройте проект в актуальной версии Android Studio и дождитесь Gradle Sync.
3. Запустите конфигурацию `app`.

Проверки, которые выполняет CI, можно запустить локально:
```
./gradlew detekt unitTest
```

## Firebase Console
> Скриншоты будут добавлены на этапе сдачи.

- Analytics — события открытия экранов: _TODO_
- Crashlytics — краши: _TODO_
- Performance — данные производительности: _TODO_

## Юнит-тесты
> Ссылки будут добавлены на этапе сдачи.

- Последний успешный запуск CI с тестами: _TODO_

## Firebase App Distribution
- Последняя успешная сборка: _TODO_

# AGENTS.md — правила для ИИ-ассистентов в проекте Overdrive

Overdrive — Android-приложение о Формуле-1 (семестровая работа, Ли Г.О., 11-403).
Две части: «Сезон» (текущий чемпионат) и «История» (архив с 1950 года, легенды, поиск).
Пакет приложения: `ru.itis.overdrive`.

## Стек
- Kotlin, Jetpack Compose, Material 3
- MVI — собственная реализация (State / Intent / Effect)
- Navigation 3
- Hilt (DI)
- Room (пользователи, избранное, кэш), DataStore (сессия, тема)
- Retrofit + OkHttp + Kotlin Serialization
- Coil 3
- Firebase: Analytics, Crashlytics, Performance, App Distribution
- detekt (maxIssues: 0), JUnit 4, kotlinx-coroutines-test, Turbine

## Источники данныхы
- Jolpica (Ergast) — https://api.jolpi.ca/ergast/f1/ — календарь, результаты, таблицы, история.
  Лимиты: ~4 запроса/сек и ~200–500 в час → всё кэшируем в Room, на 429 — повтор с паузой
  (RateLimitInterceptor в core:network).
  ВАЖНО: standings-эндпоинты работают ТОЛЬКО с сезоном (`2025/driverStandings/1.json`).
  `driverStandings/1.json` без сезона возвращает ошибку → чемпионы грузятся по одному сезону
  (ChampionsSource) и кэшируются навсегда; фоновая предзагрузка — WarmUpHistoryCacheUseCase.
- Wikipedia REST — https://en.wikipedia.org/api/rest_v1/page/summary/{title} — биография и фото.
  Обязательно заголовок User-Agent (и для Retrofit, и для Coil).
- OpenF1 — https://api.openf1.org/v1/drivers?session_key=latest — фото текущих пилотов и цвет команды.

## Модули
```
app                      точка входа, DI-граф, навигация верхнего уровня
core:common     (JVM)    AppResult/AppError, общие утилиты
core:domain     (JVM)    модели и use case'ы (без Android!)
core:network             Retrofit, DTO трёх API
core:database            Room
core:datastore           DataStore (сессия, тема)
core:data                репозитории (сеть + кэш), маппинг DTO -> domain
core:designsystem        тема, цвета, типографика, общие компоненты
core:navigation          Navigator (back stack) и EntryProviderInstaller для Navigation 3
core:analytics           AnalyticsTracker и PerformanceTracker (обёртки над Firebase)
core:mvi                 база MVI: MviViewModel, UiState/UiIntent/UiEffect, CollectEffects
feature:<name>:api       публичные навигационные ключи фичи
feature:<name>:impl      экраны, ViewModel (MVI), DI фичи
```
Фичи: auth, season, history, details, favorites, profile.

## Жёсткие правила (требования преподавателя)
1. Версии зависимостей — ТОЛЬКО в `gradle/libs.versions.toml`. В build.gradle.kts версий нет.
2. `feature:*:impl` может зависеть от `feature:*:api` других фич, но НИКОГДА от чужого `impl`.
3. Каждая ViewModel в `init` вызывает `analytics.logScreenView("<screen_name>")`.
4. У каждого use case есть юнит-тест (`core/domain/src/test`). Новый use case без теста не мержим.
5. detekt: 0 замечаний. Перед коммитом: `./gradlew detekt unitTest`.
6. Время в логике берём через инжектируемый `Clock`, а не `System.currentTimeMillis()` — чтобы тестировать.
7. Строки интерфейса — только в `strings.xml` (русский язык).
8. Версии библиотек выбираем собранными под Kotlin НЕ новее версии проекта (сейчас 2.3.x):
   иначе Hilt падает с «Metadata version 2.4.0 … maximum supported 2.3.0» (так было с OkHttp 5.4 и Coil 3.6).
9. Секреты (`google-services.json`, ключи сервисного аккаунта) в репозиторий не коммитим.

## MVI-соглашения
- `XxxState` — data class, полностью описывает экран.
- `XxxIntent` — sealed interface, действия пользователя.
- `XxxEffect` — sealed interface, одноразовые события (навигация, snackbar).
- ViewModel наследует `MviViewModel<State, Intent, Effect>` из core:mvi: `state`, `effects`, `onIntent()`,
  внутри меняем состояние только через `setState { copy(...) }`, события — через `sendEffect()`.
- Экран = stateless Composable `XxxContent(state, onIntent)` + обёртка `XxxScreen`, которая берёт ViewModel.

## Навигация (Navigation 3)
- Ключ экрана (`@Serializable data object/class XxxKey : NavKey`) лежит в `feature:x:api`.
- `feature:x:impl` регистрирует экран через Hilt: `@IntoSet @Provides fun ...: EntryProviderInstaller = { entry<XxxKey> { XxxScreen() } }`
  в модуле с `@InstallIn(ActivityRetainedComponent::class)`.
- Переходы — через `Navigator` (core:navigation): `navigate(key)`, `goBack()`, `resetTo(key)`.

## Данные и кэш
- Ответы API хранятся в Room-таблице `cache` (ключ → JSON DTO + время) — `NetworkCache` в core:data.
  Стратегия: свежий кэш → сеть → при ошибке сети старый кэш (офлайн) → иначе ошибка.
- Ошибки между слоями — `AppResult<T>` / `AppError` (core:common), без исключений.
- Пароли — PBKDF2 с солью (`PasswordHasher`), сессия — id пользователя в DataStore.

## Команды
- `./gradlew detekt` — статический анализ
- `./gradlew unitTest` — все юнит-тесты всех модулей
- `./gradlew :core:domain:koverHtmlReport :core:domain:koverXmlReport` — покрытие use case'ов тестами
- `./gradlew :app:assembleDebug` — сборка APK

## Процесс
Каждый этап — отдельная ветка `stage-N-...` и pull request в `main`.
CI (`.github/workflows/pull-request.yml`) на каждый PR: detekt → тесты → Kover → сборка → App Distribution.

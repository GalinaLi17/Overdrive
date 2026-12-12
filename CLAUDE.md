# CLAUDE.md

Все правила проекта описаны в [AGENTS.md](AGENTS.md) — прочитай его перед любыми изменениями.

Кратко самое важное:
- версии зависимостей только в `gradle/libs.versions.toml`;
- `feature:*:impl` не зависит от чужих `impl`, только от `api`;
- `logScreenView` в `init` каждой ViewModel;
- каждый use case покрыт юнит-тестом;
- перед коммитом `./gradlew detekt unitTest` должен проходить без ошибок.

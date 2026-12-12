package ru.itis.overdrive.core.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey

/**
 * Способ, которым фича «регистрирует» свои экраны в общей навигации.
 *
 * Каждый feature:*:impl кладёт через Hilt (@IntoSet) функцию вида
 *   { entry<SeasonKey> { SeasonScreen() } }
 * а app собирает их все в один entryProvider. Поэтому app не знает
 * про экраны фич напрямую — только про их ключи из :api.
 */
typealias EntryProviderInstaller = EntryProviderScope<NavKey>.() -> Unit

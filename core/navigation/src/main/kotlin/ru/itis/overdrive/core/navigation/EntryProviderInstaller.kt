package ru.itis.overdrive.core.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey

// так фичи регистрируют свои экраны: каждый impl кладёт через hilt @IntoSet
// { entry<Key> { Screen() } }, а app собирает всё в один entryProvider
typealias EntryProviderInstaller = EntryProviderScope<NavKey>.() -> Unit

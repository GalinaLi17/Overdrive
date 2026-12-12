package ru.itis.overdrive.buildlogic

import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType

internal val JAVA_VERSION = JavaVersion.VERSION_17

/** Каталог версий gradle/libs.versions.toml. */
internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun VersionCatalog.versionOf(alias: String): String =
    findVersion(alias).get().requiredVersion

internal fun VersionCatalog.library(alias: String): Provider<MinimalExternalModuleDependency> =
    findLibrary(alias).get()

internal fun VersionCatalog.pluginId(alias: String): String =
    findPlugin(alias).get().get().pluginId

/**
 * Пакет модуля строится из его пути:
 * :feature:auth:impl -> ru.itis.overdrive.feature.auth.impl
 */
internal val Project.overdriveNamespace: String
    get() = "ru.itis.overdrive" + path.replace(':', '.').replace('-', '_')

package ru.itis.overdrive.buildlogic

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

/** Общие настройки для всех Android-модулей (и приложения, и библиотек). */
internal fun Project.configureAndroidCommon(commonExtension: CommonExtension) {
    commonExtension.apply {
        compileSdk {
            version = release(libs.versionOf("compileSdk").toInt())
        }
        defaultConfig.minSdk = libs.versionOf("minSdk").toInt()

        compileOptions.apply {
            sourceCompatibility = JAVA_VERSION
            targetCompatibility = JAVA_VERSION
        }
    }
    configureUniqueKotlinModuleName()
}

/**
 * У нас много модулей с одинаковыми именами (api, impl). Чтобы их служебные
 * Kotlin-файлы не конфликтовали при сборке APK, даём каждому уникальное имя.
 */
internal fun Project.configureUniqueKotlinModuleName() {
    val uniqueName = overdriveNamespace
    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions.moduleName.set(uniqueName)
    }
}

/** Зависимости для юнит-тестов, одинаковые во всех модулях. */
internal fun Project.addUnitTestDependencies() {
    dependencies {
        "testImplementation"(libs.library("junit"))
        "testImplementation"(libs.library("kotlinx-coroutines-test"))
        "testImplementation"(libs.library("turbine"))
    }
}

/**
 * Задача unitTest есть в каждом модуле, поэтому CI запускает все тесты
 * одной командой: ./gradlew unitTest
 */
internal fun Project.registerUnitTestTask(testTaskName: String) {
    tasks.register("unitTest") {
        group = "verification"
        description = "Запускает юнит-тесты модуля"
        dependsOn(testTaskName)
    }
}

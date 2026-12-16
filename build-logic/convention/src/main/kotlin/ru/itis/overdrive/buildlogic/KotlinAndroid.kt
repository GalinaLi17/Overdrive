package ru.itis.overdrive.buildlogic

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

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

// модулей с одинаковыми именами (api, impl) много — без уникального имени
// при сборке apk конфликтуют служебные .kotlin_module файлы
internal fun Project.configureUniqueKotlinModuleName() {
    val uniqueName = overdriveNamespace
    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions.moduleName.set(uniqueName)
    }
}

internal fun Project.addUnitTestDependencies() {
    dependencies {
        "testImplementation"(libs.library("junit"))
        "testImplementation"(libs.library("kotlinx-coroutines-test"))
        "testImplementation"(libs.library("turbine"))
    }
}

// unitTest есть в каждом модуле, поэтому CI запускает все тесты одной командой
internal fun Project.registerUnitTestTask(testTaskName: String) {
    tasks.register("unitTest") {
        group = "verification"
        description = "Запускает юнит-тесты модуля"
        dependsOn(testTaskName)
    }
}

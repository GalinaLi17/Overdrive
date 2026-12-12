import io.gitlab.arturbosch.detekt.Detekt

// Корневой файл сборки: объявляем плагины (apply false = "положить на полку, но не включать").
// Включают их модули — через наши convention-плагины.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.firebase.crashlytics) apply false
    alias(libs.plugins.detekt)
}

// detekt запускается один раз из корня и проверяет исходники всех модулей.
// Команда: ./gradlew detekt
detekt {
    buildUponDefaultConfig = true
    config.setFrom(files("$rootDir/config/detekt/detekt.yml"))
    source.setFrom(
        fileTree(rootDir) {
            include("**/src/**/*.kt")
            exclude("**/build/**", "build-logic/**")
        },
    )
    basePath = rootDir.absolutePath
    parallel = true
}

tasks.withType<Detekt>().configureEach {
    jvmTarget = "17"
    reports {
        html.required.set(true)
        xml.required.set(false)
        txt.required.set(false)
        sarif.required.set(false)
        md.required.set(false)
    }
}

// detekt 1.23.8 собран под Kotlin 2.0.21, а проект на Kotlin 2.3.
// Заставляем detekt использовать "свою" версию Kotlin, чтобы не было конфликта.
val detektKotlinVersion = libs.versions.detektKotlin.get()
configurations.matching { it.name == "detekt" }.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.jetbrains.kotlin") {
            useVersion(detektKotlinVersion)
        }
    }
}

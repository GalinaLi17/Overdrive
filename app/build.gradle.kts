plugins {
    alias(libs.plugins.overdrive.android.application)
    alias(libs.plugins.overdrive.android.compose)
    alias(libs.plugins.overdrive.hilt)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
}

// В CI номер сборки = номер запуска GitHub Actions, чтобы в App Distribution
// каждая сборка имела новую версию. Локально всегда 1.
val buildNumber = providers.environmentVariable("GITHUB_RUN_NUMBER").orNull?.toIntOrNull() ?: 1

android {
    namespace = "ru.itis.overdrive"

    defaultConfig {
        applicationId = "ru.itis.overdrive"
        versionCode = buildNumber
        versionName = "0.1.$buildNumber"
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.analytics)
    implementation(projects.core.designsystem)

    implementation(projects.feature.auth.impl)
    implementation(projects.feature.season.impl)
    implementation(projects.feature.history.impl)
    implementation(projects.feature.details.impl)
    implementation(projects.feature.favorites.impl)
    implementation(projects.feature.profile.impl)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.perf)
}

plugins {
    alias(libs.plugins.overdrive.android.application)
    alias(libs.plugins.overdrive.android.compose)
    alias(libs.plugins.overdrive.hilt)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
}

// в CI номер сборки = номер запуска GitHub Actions, чтобы в App Distribution версии росли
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
    implementation(libs.compose.material3.adaptive.navigation3)
    implementation(libs.compose.material3.adaptive.core)
    implementation(libs.compose.material3.adaptive.layout)
    implementation(libs.compose.material3.adaptive.pane.navigation)
    implementation(projects.core.common)
    implementation(projects.core.domain)
    implementation(projects.core.data)
    implementation(projects.core.analytics)
    implementation(projects.core.network)
    implementation(projects.core.designsystem)
    implementation(projects.core.navigation)

    // от фич app знает только api (ключи вкладок)
    implementation(projects.feature.auth.api)
    implementation(projects.feature.season.api)
    implementation(projects.feature.history.api)
    implementation(projects.feature.favorites.api)
    implementation(projects.feature.profile.api)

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
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.navigation3.runtime)
    implementation(libs.navigation3.ui)
    implementation(libs.compose.material3.adaptive.navigation.suite)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.perf)
}

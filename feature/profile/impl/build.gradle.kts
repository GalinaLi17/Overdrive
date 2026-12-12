plugins {
    alias(libs.plugins.overdrive.feature.impl)
}

android {
    buildFeatures {
        // Нужен BuildConfig.DEBUG, чтобы показывать кнопку тестового краша только в debug-сборке
        buildConfig = true
    }
}

dependencies {
    implementation(projects.feature.profile.api)
}

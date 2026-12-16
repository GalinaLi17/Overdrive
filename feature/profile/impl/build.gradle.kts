plugins {
    alias(libs.plugins.overdrive.feature.impl)
}

android {
    buildFeatures {
        // BuildConfig.DEBUG нужен для кнопки тестового краша
        buildConfig = true
    }
}

dependencies {
    implementation(projects.feature.profile.api)
}

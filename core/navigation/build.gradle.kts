plugins {
    alias(libs.plugins.overdrive.android.library)
    alias(libs.plugins.overdrive.hilt)
    alias(libs.plugins.overdrive.android.compose)
}

dependencies {
    api(libs.navigation3.runtime)
}

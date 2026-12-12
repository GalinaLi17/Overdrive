plugins {
    alias(libs.plugins.overdrive.android.library)
    alias(libs.plugins.overdrive.hilt)
}

dependencies {
    implementation(projects.core.common)
    // DataStore добавим на этапе 2
}

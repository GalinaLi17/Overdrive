plugins {
    alias(libs.plugins.overdrive.feature.impl)
}

dependencies {
    implementation(libs.compose.material3.adaptive.navigation3)
    implementation(libs.compose.material3.adaptive.core)
    implementation(projects.feature.history.api)
    implementation(projects.feature.details.api)
}

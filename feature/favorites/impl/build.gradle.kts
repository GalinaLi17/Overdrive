plugins {
    alias(libs.plugins.overdrive.feature.impl)
}

dependencies {
    implementation(projects.feature.favorites.api)
    implementation(projects.feature.details.api)
    implementation(projects.feature.history.api)
}

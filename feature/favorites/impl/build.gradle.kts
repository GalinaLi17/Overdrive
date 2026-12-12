plugins {
    alias(libs.plugins.overdrive.feature.impl)
}

dependencies {
    implementation(projects.feature.favorites.api)
}

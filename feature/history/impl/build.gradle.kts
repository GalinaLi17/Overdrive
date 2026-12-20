plugins {
    alias(libs.plugins.overdrive.feature.impl)
}

dependencies {
    implementation(projects.feature.history.api)
    implementation(projects.feature.details.api)
}

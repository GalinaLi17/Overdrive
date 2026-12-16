plugins {
    alias(libs.plugins.overdrive.feature.impl)
}

dependencies {
    implementation(projects.feature.season.api)
    implementation(projects.feature.details.api)
}

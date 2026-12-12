plugins {
    alias(libs.plugins.overdrive.jvm.library)
}

dependencies {
    api(projects.core.common)
    implementation(libs.javax.inject)
    implementation(libs.kotlinx.coroutines.core)
}

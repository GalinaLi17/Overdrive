plugins {
    alias(libs.plugins.overdrive.android.library)
    alias(libs.plugins.overdrive.hilt)
}

dependencies {
    implementation(projects.core.common)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    implementation(libs.kotlinx.coroutines.core)
}

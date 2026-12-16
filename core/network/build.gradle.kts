plugins {
    alias(libs.plugins.overdrive.android.library)
    alias(libs.plugins.overdrive.hilt)
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    implementation(projects.core.common)
    // okhttp нужен ещё и в app — для coil
    api(libs.okhttp)
    api(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    api(libs.kotlinx.serialization.json)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.perf)
}

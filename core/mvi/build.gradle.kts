plugins {
    alias(libs.plugins.overdrive.android.library)
    alias(libs.plugins.overdrive.android.compose)
}

dependencies {
    api(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.coroutines.android)
}

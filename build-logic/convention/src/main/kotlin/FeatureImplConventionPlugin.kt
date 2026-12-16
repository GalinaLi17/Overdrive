import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import ru.itis.overdrive.buildlogic.libs
import ru.itis.overdrive.buildlogic.library

// impl фичи: экраны, viewmodel, di.
// можно зависеть от чужих api, но не от чужих impl!
class FeatureImplConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("overdrive.android.library")
            pluginManager.apply("overdrive.android.compose")
            pluginManager.apply("overdrive.hilt")

            dependencies {
                "implementation"(project(":core:common"))
                "implementation"(project(":core:domain"))
                "implementation"(project(":core:designsystem"))
                "implementation"(project(":core:navigation"))
                "implementation"(project(":core:analytics"))
                "implementation"(project(":core:mvi"))

                "implementation"(libs.library("androidx-lifecycle-runtime-compose"))
                "implementation"(libs.library("androidx-lifecycle-viewmodel-compose"))
                "implementation"(libs.library("androidx-hilt-lifecycle-viewmodel-compose"))
                "implementation"(libs.library("kotlinx-coroutines-android"))
                "implementation"(libs.library("navigation3-runtime"))
            }
        }
    }
}

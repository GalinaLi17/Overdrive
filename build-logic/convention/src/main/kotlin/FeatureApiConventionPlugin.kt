import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import ru.itis.overdrive.buildlogic.libs
import ru.itis.overdrive.buildlogic.library
import ru.itis.overdrive.buildlogic.pluginId

// api фичи — только ключи навигации, никакого ui
class FeatureApiConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("overdrive.android.library")
            pluginManager.apply(libs.pluginId("kotlin-serialization"))

            dependencies {
                "api"(project(":core:navigation"))
                "implementation"(libs.library("kotlinx-serialization-json"))
            }
        }
    }
}

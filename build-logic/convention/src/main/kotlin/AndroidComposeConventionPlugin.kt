import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import ru.itis.overdrive.buildlogic.libs
import ru.itis.overdrive.buildlogic.library
import ru.itis.overdrive.buildlogic.pluginId

/** Включает Jetpack Compose в модуле. */
class AndroidComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(libs.pluginId("kotlin-compose"))

            extensions.configure<CommonExtension> {
                buildFeatures.compose = true
            }

            dependencies {
                val bom = platform(libs.library("compose-bom"))
                "implementation"(bom)
                "implementation"(libs.library("compose-ui"))
                "implementation"(libs.library("compose-ui-graphics"))
                "implementation"(libs.library("compose-ui-tooling-preview"))
                "implementation"(libs.library("compose-foundation"))
                "implementation"(libs.library("compose-material3"))
                "implementation"(libs.library("compose-material-icons-core"))
                "debugImplementation"(libs.library("compose-ui-tooling"))
            }
        }
    }
}

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import ru.itis.overdrive.buildlogic.libs
import ru.itis.overdrive.buildlogic.library
import ru.itis.overdrive.buildlogic.pluginId

/** Подключает Hilt (DI). Применять ПОСЛЕ Android-плагина. */
class HiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(libs.pluginId("ksp"))
            pluginManager.apply(libs.pluginId("hilt"))

            dependencies {
                "implementation"(libs.library("hilt-android"))
                "ksp"(libs.library("hilt-compiler"))
            }
        }
    }
}

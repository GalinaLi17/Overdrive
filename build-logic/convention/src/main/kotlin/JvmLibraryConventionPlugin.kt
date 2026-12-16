import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import ru.itis.overdrive.buildlogic.JAVA_VERSION
import ru.itis.overdrive.buildlogic.addUnitTestDependencies
import ru.itis.overdrive.buildlogic.configureUniqueKotlinModuleName
import ru.itis.overdrive.buildlogic.libs
import ru.itis.overdrive.buildlogic.pluginId
import ru.itis.overdrive.buildlogic.registerUnitTestTask

// для модулей без android (common, domain) — так их тесты гоняются быстрее
class JvmLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("java-library")
            pluginManager.apply(libs.pluginId("kotlin-jvm"))

            extensions.configure<JavaPluginExtension> {
                sourceCompatibility = JAVA_VERSION
                targetCompatibility = JAVA_VERSION
            }
            extensions.configure<KotlinJvmProjectExtension> {
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_17)
                }
            }

            configureUniqueKotlinModuleName()
            addUnitTestDependencies()
            registerUnitTestTask("test")
        }
    }
}

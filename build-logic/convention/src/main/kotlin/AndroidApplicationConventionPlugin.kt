import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import ru.itis.overdrive.buildlogic.addUnitTestDependencies
import ru.itis.overdrive.buildlogic.configureAndroidCommon
import ru.itis.overdrive.buildlogic.libs
import ru.itis.overdrive.buildlogic.pluginId
import ru.itis.overdrive.buildlogic.registerUnitTestTask
import ru.itis.overdrive.buildlogic.versionOf

/** Для модуля :app. */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(libs.pluginId("android-application"))

            extensions.configure<ApplicationExtension> {
                configureAndroidCommon(this)
                defaultConfig.targetSdk = libs.versionOf("targetSdk").toInt()
            }

            addUnitTestDependencies()
            registerUnitTestTask("testDebugUnitTest")
        }
    }
}

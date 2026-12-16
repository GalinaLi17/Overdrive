import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import ru.itis.overdrive.buildlogic.addUnitTestDependencies
import ru.itis.overdrive.buildlogic.configureAndroidCommon
import ru.itis.overdrive.buildlogic.libs
import ru.itis.overdrive.buildlogic.overdriveNamespace
import ru.itis.overdrive.buildlogic.pluginId
import ru.itis.overdrive.buildlogic.registerUnitTestTask

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(libs.pluginId("android-library"))

            extensions.configure<LibraryExtension> {
                configureAndroidCommon(this)
                namespace = overdriveNamespace
                defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                // чтобы вызовы android.* в юнит-тестах не падали
                testOptions.unitTests.isReturnDefaultValues = true
            }

            addUnitTestDependencies()
            registerUnitTestTask("testDebugUnitTest")
        }
    }
}

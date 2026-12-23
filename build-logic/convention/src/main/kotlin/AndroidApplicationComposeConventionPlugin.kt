import com.android.build.api.dsl.ApplicationExtension
import com.kiras.convention.configureAndroidCompose
import com.kiras.convention.configureKotlinAndroid
import com.kiras.convention.libs
import com.kiras.convention.versionInt
import com.kiras.convention.versionString
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidApplicationComposeConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.application")
            extensions.configure<ApplicationExtension> {
                configureKotlinAndroid(this)
                configureAndroidCompose(this)
                defaultConfig {
                    targetSdk = libs.versionInt("projectTargetSdk")
                    versionCode = libs.versionInt("projectVersionCode")
                    versionName = libs.versionString("projectVersionName")
                    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                }
            }
            pluginManager.apply("jobtracker.kover")
        }
    }
}

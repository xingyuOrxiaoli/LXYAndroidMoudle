import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.CommonExtension

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
}
apply(from = rootProject.file("app.gradle.kts"))
val isRelease = providers.gradleProperty("isRelease").get().toBoolean()
extensions.configure<CommonExtension<*, *, *, *, *, *>>("android") {
    namespace = "com.lxy.videobasedemo"
}

if (!isRelease) {
    extensions.configure<ApplicationExtension>("android") {
        defaultConfig {
            applicationId = "com.lxy.videobasedemo"
        }
    }
}
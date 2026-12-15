import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.CommonExtension

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
}

extra["isApp"] = true
apply(from = rootProject.file("app.gradle.kts"))

val isRelease = providers.gradleProperty("isRelease").get().toBoolean()

extensions.configure<CommonExtension<*, *, *, *, *, *>>("android") {
    namespace = "com.lxy.moduledemo"
}
extensions.configure<ApplicationExtension>("android") {
    buildFeatures {
        buildConfig = true
    }
    defaultConfig {
        applicationId = "com.lxy.moduledemo"
        buildConfigField("boolean", "IS_RELEASE", isRelease.toString())
    }
}

dependencies {
    if (isRelease) {
        "implementation"(project(":app-base"))
        "implementation"(project(":app-setting"))
        "implementation"(project(":app-home"))
        "implementation"(project(":app-video"))
    }
}
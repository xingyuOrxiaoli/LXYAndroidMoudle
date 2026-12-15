plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

apply(from = rootProject.file("app.gradle.kts"))

android {
    namespace = "com.lxy.moduledemo"
}
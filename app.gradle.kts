import groovy.lang.GroovyObject
import org.gradle.kotlin.dsl.withGroovyBuilder

val isRelease = providers.gradleProperty("isRelease").get().toBoolean()
val deps = rootProject.extra["deps"] as Map<String, String>

val android = extensions.getByName("android")
val optimize = (android as GroovyObject).invokeMethod(
    "getDefaultProguardFile",
    "proguard-android-optimize.txt"
)
android.withGroovyBuilder {
    setProperty("compileSdk", 36)
    "defaultConfig" {
        setProperty("minSdk", 24)
        setProperty("testInstrumentationRunner", "androidx.test.runner.AndroidJUnitRunner")
        if (isRelease) {
            setProperty("targetSdk", 36)
            setProperty("versionCode", 1)
            setProperty("versionName", "1.0")
        }
    }

    "buildTypes" {
        "debug" {
            setProperty("minifyEnabled", false)
        }
        "release" {
            setProperty("minifyEnabled", false)
            "proguardFiles"(optimize, "proguard-rules.pro")
        }
    }
    "compileOptions" {
        setProperty("sourceCompatibility", JavaVersion.VERSION_11)
        setProperty("targetCompatibility", JavaVersion.VERSION_11)
    }
    "kotlinOptions" {
        setProperty("jvmTarget", "11")
    }
}

dependencies {
    "implementation"(deps.getValue("coreKtx"))
    "implementation"(deps.getValue("appcompat"))
    "implementation"(deps.getValue("material"))
    "implementation"(deps.getValue("activity"))
    "implementation"(deps.getValue("constraintlayout"))
    "testImplementation"(deps.getValue("junit"))
    "androidTestImplementation"(deps.getValue("androidxJunit"))
    "androidTestImplementation"(deps.getValue("espresso"))
}

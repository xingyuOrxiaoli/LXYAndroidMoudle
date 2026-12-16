import groovy.lang.GroovyObject
import org.gradle.kotlin.dsl.withGroovyBuilder

val isRelease = providers.gradleProperty("isRelease").get().toBoolean()
val deps = rootProject.extra["deps"] as Map<String, String>

val keystoreProperties = rootProject.extra["keystoreProperties"] as java.util.Properties
fun isApplication(): Boolean {
    if (!isRelease) {
        return true;
    }
    val isApp = extra.has("isApp") && extra["isApp"] == true
    return isApp
}
if (!isApplication()) {
    apply(plugin = "com.android.library")
} else {
    apply(plugin = "com.android.application")
}
apply(plugin = "org.jetbrains.kotlin.android")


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

    var releaseSigning: Any? = null
    if (isApplication() && keystoreProperties != null) {
        "signingConfigs" {
            releaseSigning = "create"("release") {
                setProperty("storeFile", rootProject.file(keystoreProperties.getProperty("storeFile")))
                setProperty("storePassword", keystoreProperties.getProperty("storePassword"))
                setProperty("keyAlias", keystoreProperties.getProperty("keyAlias"))
                setProperty("keyPassword", keystoreProperties.getProperty("keyPassword"))
            }
        }
    }
    "buildTypes" {
        "debug" {
            setProperty("minifyEnabled", false)
        }
        "release" {
            setProperty("minifyEnabled", false)
            "proguardFiles"(optimize, "proguard-rules.pro")
            if (releaseSigning != null) {
                setProperty("signingConfig", releaseSigning)
            }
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

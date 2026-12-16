val versions = mapOf(
    "coreKtx" to "1.18.0",
    "appcompat" to "1.8.0",
    "material" to "1.14.0",
    "activity" to "1.13.0",
    "constraintlayout" to "2.2.2",
    "junit" to "4.13.2",
    "androidxJunit" to "1.3.0",
    "espresso" to "3.7.0",
)
extra["version"] = versions

fun version(alias: String) = versions.getValue(alias);

val deps = mapOf(
    "coreKtx" to "androidx.core:core-ktx:${version("coreKtx")}",
    "appcompat" to "androidx.appcompat:appcompat:${version("appcompat")}",
    "material" to "com.google.android.material:material:${version("material")}",
    "activity" to "androidx.activity:activity:${version("activity")}",
    "constraintlayout" to "androidx.constraintlayout:constraintlayout:${version("constraintlayout")}",
    "junit" to "junit:junit:${version("junit")}",
    "androidxJunit" to "androidx.test.ext:junit:${version("androidxJunit")}",
    "espresso" to "androidx.test.espresso:espresso-core:${version("espresso")}",
)

extra["deps"] = deps

//添加 keystore.properties
val keystorePropertiesFile = rootProject.file("keystore.properties")
var keystoreProperties : java.util.Properties? = null
val hasReleaseKeystore = keystorePropertiesFile.exists()
if (hasReleaseKeystore) {
    keystoreProperties = java.util.Properties()
    keystorePropertiesFile.inputStream().use {
        keystoreProperties?.load(it)
    }
}
extra["keystoreProperties"] = keystoreProperties

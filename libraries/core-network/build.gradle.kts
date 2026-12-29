plugins {
    alias(libs.plugins.android.library)
}

apply(from = "$rootDir/gradle/scripts/android-library.gradle")

android {
    namespace = "com.example.tradernetstocks.core.network"
}

dependencies {
    implementation(project(":libraries:core"))

    api(libs.okhttp)
    api(libs.retrofit)
    api(libs.gson)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.koin.core)
}

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}

apply(from = "$rootDir/gradle/scripts/android-library.gradle")
apply(from = "$rootDir/gradle/scripts/composable-android.gradle")

android {
    namespace = "com.example.tradernetstocks.core.ui"
}

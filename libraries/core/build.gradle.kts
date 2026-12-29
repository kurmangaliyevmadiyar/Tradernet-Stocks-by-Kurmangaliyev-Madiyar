plugins {
    alias(libs.plugins.android.library)
}

apply(from = "$rootDir/gradle/scripts/android-library.gradle")

android {
    namespace = "com.example.tradernetstocks.core"
}

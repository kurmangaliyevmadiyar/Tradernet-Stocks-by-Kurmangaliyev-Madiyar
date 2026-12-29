plugins {
    alias(libs.plugins.android.library)
}

apply(from = "$rootDir/gradle/scripts/android-library.gradle")

android {
    namespace = "com.example.tradernetstocks.core.stocks"

    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")
    }
}

dependencies {
    implementation(project(":libraries:core"))
    implementation(project(":libraries:core-network"))

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.koin.core)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
}

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}

apply(from = "$rootDir/gradle/scripts/android-library.gradle")
apply(from = "$rootDir/gradle/scripts/composable-android.gradle")

android {
    namespace = "com.example.tradernetstocks.stocks"
}

dependencies {
    implementation(project(":libraries:core"))
    implementation(project(":libraries:core-stocks"))
    implementation(project(":libraries:core-ui"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.compose.runtime.livedata)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.koin.android)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.arch.core.testing)
}

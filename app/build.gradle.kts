plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.tradernetstocks"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.tradernetstocks"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        buildConfigField("boolean", "USE_TOP_SECURITIES", "false")
    }

    buildTypes {
        release {
            optimization {
                enable = true
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(project(":features:stocks"))
    implementation(project(":libraries:core-network"))
    implementation(project(":libraries:core-stocks"))

    implementation(libs.koin.android)
}

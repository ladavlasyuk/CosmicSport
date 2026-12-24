plugins {
    id("org.jetbrains.kotlin.plugin.compose")
    alias(libs.plugins.android.application)
}

android {
    ndkVersion = "27.0.12077973"
    buildFeatures { compose = true }
    namespace = "com.CraterMakerGames.CosmicAdventure"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.CraterMakerGames.CosmicAdventure"
        minSdk = 26
        targetSdk = 37
        versionCode = 25
        versionName = "2.5"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
}

dependencies {
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("androidx.datastore:datastore-preferences:1.1.2")
    implementation(libs.coil.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.material3)
    implementation(libs.compose.foundation)
    implementation(libs.compose.icons)
    implementation(libs.lifecycle.compose)
    implementation(libs.coroutines.android)
    implementation(libs.androidx.core.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}

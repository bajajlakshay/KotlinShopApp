import java.util.Properties
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.google.gms.google-services")
    id("kotlin-kapt")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.example.myspecial.quoteapplication"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.myspecial.quoteapplication"
        minSdk = 29
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        val localProperties = Properties().apply {
            load(project.rootProject.file("local.properties").inputStream())
        }
        val googleIdClientId = localProperties.getProperty("google_server_client_id")
        buildConfigField("String", "google_server_client_id", googleIdClientId)

        val stripeSecretKey = localProperties.getProperty("stripe_secret_key")?:""
        buildConfigField("String","stripe_secret_key",stripeSecretKey)

        val stripePublishableKey = localProperties.getProperty("stripe_publishable_key")?:""
        buildConfigField("String","stripe_publishable_key",stripePublishableKey)
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }

}

dependencies {

    implementation(libs.kotlinx.serialization.json)

    implementation(libs.androidx.storage)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.material3)
    implementation (libs.gson)
    implementation(libs.firebase.auth.ktx)
    implementation(libs.androidx.runtime.livedata)
    implementation(libs.androidx.appcompat)
    implementation(libs.core)
    implementation(libs.androidx.media3.common.ktx)
    implementation(libs.firebase.storage.ktx)
    implementation(libs.play.services.location)
    implementation(libs.androidx.foundation.layout.android)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    implementation(libs.coil.compose)
    implementation(libs.androidx.ui.text.google.fonts)

    implementation(libs.coil.network.okhttp)
    implementation (libs.androidx.material.icons.extended)
    implementation (libs.androidx.credentials)
    implementation (libs.androidx.credentials.play.services.auth)
    implementation (libs.play.services.auth)
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")// do not change this version
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.database)
    implementation(libs.stripe.android)
    implementation( libs.retrofit)
    implementation (libs.stripe.java)
    implementation(libs.converter.gson)
    implementation (libs.fuel)
    implementation (libs.fuel.json)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.analytics)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // Java language implementation
    implementation (libs.androidx.sqlite)

    // Kotlin
    implementation (libs.androidx.sqlite.ktx)

    // Implementation of the AndroidX SQLite interfaces via the Android framework APIs.
    implementation( libs.androidx.sqlite.framework)



    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.room.ktx)
    implementation(libs.kotlin.url.gen)
    implementation (libs.accompanist.permissions)

    implementation(libs.ui) // Or latest
    implementation(libs.androidx.material) // Or latest
    implementation(libs.androidx.lifecycle.viewmodel.compose) // Or latest
    implementation(libs.androidx.lifecycle.runtime.ktx) // Or latest
    implementation ("com.google.accompanist:accompanist-permissions:0.25.0")

}
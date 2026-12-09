plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // Google Plug-ins
    id("com.google.gms.google-services")
    // Room Compiler Plug In
    id("com.google.devtools.ksp")

}

android {
    namespace = "edu.virginia.cs4720.finalproject"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "edu.virginia.cs4720.finalproject"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Google Firebase Dependencies
    // Firebase BOM
    implementation(platform("com.google.firebase:firebase-bom:35.2.0"))
    // Analytics (Might / Probably not used)
    implementation("com.google.firebase:firebase-analytics")
    // Firebase Authentication (Needed)
    implementation("com.google.firebase:firebase-auth")
    // Firebase Firestore (Needed)
    implementation("com.google.firebase:firebase-firestore")
    // Google Sign-In for Play Services Auth or Credential Manager (Not sure if needed)
    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")

    // ViewModel + Lifecycle Compose
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    // Preferences DataStore
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // Room Database
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Retrofit (For API)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // Navigation for Screen Transfers
    implementation("androidx.navigation:navigation-compose:2.8.5")
    // Icons?
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.material:material-icons-extended:1.7.4")

    // Google Places / Location
    implementation("com.google.android.gms:play-services-location:21.3.0")
//    implementation("com.google.android.libraries.places:places:4.0.0") <- Removed: Wanted $30 Prepayment, Switched to Overpass API.
//    implementation("com.google.maps.android:maps-compose:6.1.2")
    implementation("org.osmdroid:osmdroid-android:6.1.18")

    // Datastore
    implementation("androidx.datastore:datastore-preferences:1.1.1")
}
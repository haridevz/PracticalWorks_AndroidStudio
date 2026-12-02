plugins {
    id("com.android.library")
}

val apiBaseUrl = providers.gradleProperty("practiceApiBaseUrl")
    .getOrElse("http://10.0.2.2:8080/api/collections/")
    .trimEnd('/') + "/"

android {
    namespace = "com.example.practiceauth"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
    }

    buildFeatures {
        buildConfig = true
        viewBinding = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    api("androidx.activity:activity-ktx:1.10.1")
    api("androidx.lifecycle:lifecycle-runtime-ktx:2.9.2")
    api("androidx.cardview:cardview:1.0.0")
    api("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    api("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("androidx.datastore:datastore-preferences:1.1.7")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
}

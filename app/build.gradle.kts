plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.example.potd"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.potd"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    // AndroidX
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.constraintlayout)
    implementation(libs.lifecycle.livedata.ktx)
    implementation(libs.lifecycle.viewmodel.ktx)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)
    implementation(libs.activity)

    // Firebase BoM - מנהל הגרסאות האוטומטי
    implementation(platform("com.google.firebase:firebase-bom:33.1.0"))

    // הספריות עצמן (שים לב שאין להן מספר גרסה בסוף, ה-BoM קובע אותה אוטומטית!)
    implementation("com.google.firebase:firebase-database")
    implementation("com.google.firebase:firebase-firestore")

    // Networking (HTTP/3 capable)
    implementation(platform("com.squareup.okhttp3:okhttp-bom:5.0.0-alpha.14"))
    implementation("com.squareup.okhttp3:okhttp")
    implementation("com.squareup.okhttp3:logging-interceptor")

    // HTTP/3 / QUIC TLS
    implementation("org.conscrypt:conscrypt-android:2.5.2")

    // Retrofit (optional — still fine)
    implementation(libs.retrofit)
    implementation(libs.converter.gson)

    // Images
    implementation(libs.glide)

    // Tests
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}

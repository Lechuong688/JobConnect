plugins {
    alias(libs.plugins.android.application)   // Giữ cái alias của bạn
    id("com.google.gms.google-services")     // Firebase plugin
}

android {
    namespace = "com.example.jobconnect"
    compileSdk = 36   // Dùng version chuẩn, không dùng release()

    defaultConfig {
        applicationId = "com.example.jobconnect"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"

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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.lottie)
    implementation(libs.room.common.jvm)
    implementation(libs.room.runtime)
    implementation(libs.recyclerview)

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    annotationProcessor(libs.room.compiler)

    // --------------------------
    // Firebase (THỨ TỰ CHUẨN)
    // --------------------------
    implementation(platform("com.google.firebase:firebase-bom:33.1.0"))
    implementation("com.google.firebase:firebase-database")
    implementation("com.google.firebase:firebase-auth")

    // Core
    implementation("androidx.core:core-ktx:1.12.0")
}

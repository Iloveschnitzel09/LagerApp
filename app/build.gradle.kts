plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "de.schnitzel.lagerapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "de.schnitzel.lagerapp"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.2"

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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.recyclerview)
    implementation(libs.cardview)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    
    // ML Kit für Barcode-Scanning
    implementation(libs.barcode.scanning)
    
    // CameraX
    implementation(libs.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    
    // Guava für ListenableFuture
    implementation(libs.guava)
    
    // Test-Abhängigkeiten
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}



plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.campus.radarapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.campus.radarapp"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        // Adresse du backend Spring Boot.
        // 10.0.2.2 = le "localhost" de ton PC vu depuis l'émulateur Android.
        // Téléphone physique : remplace par l'IP de ton PC, ex. "http://192.168.1.20:8080/"
        // (et ajoute cette IP dans res/xml/network_security_config.xml).
        buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8080/\"")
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

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.google.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.swiperefreshlayout)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)
    implementation(libs.androidx.security.crypto)
}

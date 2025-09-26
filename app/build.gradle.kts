
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

// Carga las propiedades del archivo local.properties
val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localProperties.load(localPropertiesFile.inputStream())
}

android {
    namespace = "com.carlosvpinto.pagomovilmercantil"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.carlosvpinto.pagomovilmercantil"
        minSdk = 24
        targetSdk = 34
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
        all {
            // Nombres corregidos con guion bajo para seguir la convención
            buildConfigField("String", "MERCANTIL_MERCHANT_ID", "\"${localProperties.getProperty("MERCANTIL_MERCHANTID")}\"")
            buildConfigField("String", "MERCANTIL_CLIENT_ID", "\"${localProperties.getProperty("MERCANTIL_CLIENTID")}\"")
            buildConfigField("String", "MERCANTIL_SECRET_KEY", "\"${localProperties.getProperty("MERCANTIL_SECRETKEY")}\"")
            buildConfigField("String", "MERCANTIL_INTEGRATOR_ID", "\"${localProperties.getProperty("MERCANTIL_INTEGRATORID")}\"")
            buildConfigField("String", "MERCANTIL_TERMINAL_ID", "\"${localProperties.getProperty("MERCANTIL_TERMINALID")}\"")
            buildConfigField("String", "MERCANTIL_PHONE_NUMBER", "\"${localProperties.getProperty("MERCANTIL_PHONE_NUMBER")}\"")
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
        viewBinding = true
        buildConfig = true
    }


}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // RETROFIT2
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.9.3") // Actualizado a una versión más reciente
    implementation("com.jakewharton.retrofit:retrofit2-kotlinx-serialization-converter:1.0.0") // Actualizado
    implementation ("com.squareup.okhttp3:logging-interceptor:4.9.3") // Actualizado

    // Fragment KTX
    implementation ("androidx.fragment:fragment-ktx:1.6.2") // He corregido la anidación incorrecta

    // Para usar @SerializedName
    implementation("com.google.code.gson:gson:2.10.1") // Actualizado

    // Convertidor a JSON
    implementation("com.beust:klaxon:5.6")
}
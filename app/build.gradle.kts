import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val compose = "1.9.5"

// The key of the published app is kept out of the project: FACE_STUDIO_SIGNING says where its properties file is.
val signing = providers.environmentVariable("FACE_STUDIO_SIGNING").orNull?.let { path -> Properties().apply { file(path).inputStream().use { load(it) } } }

android {
    // The code keeps the package of Windch, which it comes from; the app is another one.
    namespace = "io.github.aidem12.caratulas"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.iamsuhaib.x5ifacestudio"
        minSdk = 28
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }

    // The same app with and without sending the phone's notifications to the watch.
    flavorDimensions += "avisos"
    productFlavors {
        create("completa") { dimension = "avisos"; buildConfigField("boolean", "NOTICES", "true") }
        create("sinAvisos") { dimension = "avisos"; buildConfigField("boolean", "NOTICES", "false") }
    }

    if (signing != null) signingConfigs.create("published") {
        storeFile = file(signing.getProperty("storeFile")); storePassword = signing.getProperty("storePassword")
        keyAlias = signing.getProperty("keyAlias"); keyPassword = signing.getProperty("keyPassword")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            // Without the published key, with the debug one, so that the APK installs as it is.
            signingConfig = signingConfigs.getByName(if (signing != null) "published" else "debug")
        }
        // As fast as the final one, but with the tools to try things on a real watch from the computer.
        create("ensayo") { initWith(getByName("release")); matchingFallbacks += "release" }
    }

    sourceSets.getByName("ensayo") { java.srcDir("src/debug/java"); assets.srcDir("src/debug/assets"); manifest.srcFile("src/debug/AndroidManifest.xml") }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures { compose = true; buildConfig = true }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.4")
    implementation("androidx.compose.ui:ui:$compose")
    implementation("androidx.compose.foundation:foundation:$compose")
    implementation("androidx.compose.animation:animation:$compose")
    implementation("androidx.compose.material3:material3:1.4.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("com.google.android.gms:play-services-mlkit-subject-segmentation:16.0.0-beta1")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20250517")
}

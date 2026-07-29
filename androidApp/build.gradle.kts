plugins {
    id("com.android.application")
    kotlin("android")
}

android {
    namespace = "io.github.junwang666.kuiklychart.demo"
    compileSdk = 34
    defaultConfig {
        applicationId = "io.github.junwang666.kuiklychart.demo"
        minSdk = 23
        targetSdk = 30
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    buildFeatures {
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    implementation(project(":shared"))

    implementation("androidx.appcompat:appcompat:1.3.1")
    implementation("androidx.core:core-ktx:1.6.0")
    implementation("com.github.bumptech.glide:glide:4.12.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.12.0")
}

val adbExecutable = androidComponents.sdkComponents.adb

tasks.register<Exec>("runDebug") {
    group = "application"
    description = "Builds, installs, and launches the chart demo on a connected Android device."
    dependsOn("installDebug")

    doFirst {
        commandLine(
            adbExecutable.get().asFile.absolutePath,
            "shell",
            "am",
            "start",
            "-n",
            "io.github.junwang666.kuiklychart.demo/.KuiklyRenderActivity"
        )
    }
}

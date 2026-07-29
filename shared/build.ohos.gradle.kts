plugins {
    kotlin("multiplatform")
    id("com.android.library")
    id("com.google.devtools.ksp")
}

val pageNameKey = "pageName"

kotlin {
    androidTarget {
        compilations.all {
            kotlinOptions {
                jvmTarget = "1.8"
            }
        }
    }
    iosX64()
    iosArm64()
    iosSimulatorArm64()
    ohosArm64()

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(project(":KuiklyChart"))
                implementation("com.tencent.kuikly-open:core-annotations:${Version.getKuiklyOhosVersion(project)}")
            }
        }
    }
}

ksp {
    arg(pageNameKey, providers.gradleProperty(pageNameKey).getOrElse(""))
}

dependencies {
    compileOnly("com.tencent.kuikly-open:core-ksp:${Version.getKuiklyOhosVersion(project)}") {
        add("kspAndroid", this)
        add("kspIosArm64", this)
        add("kspIosX64", this)
        add("kspIosSimulatorArm64", this)
        add("kspOhosArm64", this)
    }
}

android {
    namespace = "io.github.junwang666.kuiklychart.demo.shared"
    compileSdk = 34
    defaultConfig {
        minSdk = 21
    }
}

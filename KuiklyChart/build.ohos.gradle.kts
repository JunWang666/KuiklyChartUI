plugins {
    kotlin("multiplatform")
    id("com.android.library")
    `maven-publish`
}

val mavenVersion = providers.gradleProperty("mavenVersion")
    .orElse(providers.gradleProperty("MAVEN_VERSION"))
    .getOrElse("1.0.0")
val publicationGroup = providers.gradleProperty("groupId")
    .orElse(providers.gradleProperty("GROUP_ID"))
    .getOrElse("io.github.junwang666")

group = publicationGroup
version = mavenVersion

kotlin {
    androidTarget {
        compilations.all {
            kotlinOptions {
                jvmTarget = "1.8"
            }
        }
        publishLibraryVariants("release")
    }

    iosX64()
    iosArm64()
    iosSimulatorArm64()
    ohosArm64()

    sourceSets {
        val commonMain by getting {
            dependencies {
                api("com.tencent.kuikly-open:core:${Version.getKuiklyOhosVersion(project)}")
            }
        }
        val commonTest by getting {
            dependencies {
                implementation(kotlin("test"))
            }
        }
    }
}

android {
    namespace = "io.github.junwang666.kuiklychart"
    compileSdk = 34
    defaultConfig {
        minSdk = 21
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

publishing {
    repositories {
        mavenLocal()
    }
}

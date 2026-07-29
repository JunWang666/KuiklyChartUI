import org.gradle.api.publish.maven.MavenPublication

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
val mavenRepoUrl = providers.gradleProperty("mavenRepoUrl")
    .orElse(providers.gradleProperty("MAVEN_REPO_URL"))
    .getOrElse("")
val mavenUsername = providers.gradleProperty("mavenUsername")
    .orElse(providers.gradleProperty("MAVEN_USERNAME"))
    .getOrElse("")
val mavenPassword = providers.gradleProperty("mavenPassword")
    .orElse(providers.gradleProperty("MAVEN_PASSWORD"))
    .getOrElse("")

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

    js(IR) {
        browser()
    }

    iosX64()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        val commonMain by getting {
            dependencies {
                api("com.tencent.kuikly-open:core:${Version.getKuiklyVersion(project)}")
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
        if (mavenRepoUrl.isNotBlank()) {
            maven {
                url = uri(mavenRepoUrl)
                credentials {
                    username = mavenUsername
                    password = mavenPassword
                }
            }
        } else {
            mavenLocal()
        }
    }
}

afterEvaluate {
    publishing.publications.withType<MavenPublication>().configureEach {
        artifactId = artifactId.lowercase()
    }
}

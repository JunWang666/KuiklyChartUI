pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
        mavenLocal()
        maven {
            url = uri("https://mirrors.tencent.com/nexus/repository/maven-tencent/")
        }
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        mavenLocal()
        maven {
            url = uri("https://mirrors.tencent.com/nexus/repository/maven-tencent/")
        }
    }
}

rootProject.name = "KuiklyChart"
rootProject.buildFileName = "build.ohos.gradle.kts"

include(":KuiklyChart")
project(":KuiklyChart").buildFileName = "build.ohos.gradle.kts"
include(":shared")
project(":shared").buildFileName = "build.ohos.gradle.kts"


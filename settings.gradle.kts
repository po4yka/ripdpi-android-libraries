pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        if (providers.environmentVariable("GITHUB_ACTIONS").orNull == "true") {
            maven {
                name = "MavenCentralMirror"
                url = uri("https://maven-central.storage-download.googleapis.com/maven2/")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

apply(from = "gradle/repositories.settings.gradle.kts")
apply(from = "gradle/native-archives.settings.gradle.kts")

rootProject.name = "ripdpi-android-libraries"
include(":core:engine", ":core:engine-api", ":core:engine-model")
include(":core:data:model", ":core:data:settings", ":core:data:catalog", ":core:data:runtime-state")
include(":quality:detekt-rules")

pluginManagement {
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

includeBuild("..")
apply(from = "gradle/repositories.settings.gradle.kts")
apply(from = "gradle/native-archives.settings.gradle.kts")
rootProject.name = "engine-consumer"

pluginManagement {
    repositories {
        google()
        // Google's copy of Maven Central, asked first: Maven Central itself sometimes refuses the build
        // machines with "429 Too Many Requests" (Build APK #156 and #157).
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        // Google's copy of Maven Central, asked first: Maven Central itself sometimes refuses the build
        // machines with "429 Too Many Requests" (Build APK #156 and #157).
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
    }
}
rootProject.name = "Game"
include(":app")

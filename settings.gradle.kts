pluginManagement {
    repositories {
        // Google's Maven Central mirror first: repo.maven.apache.org rate-limits
        // shared GitHub runner IPs (HTTP 429), which failed run 47094202269.
        // Same artifacts, no rate limit. mavenCentral() stays as fallback.
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2") }
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2") }
        google()
        mavenCentral()
    }
}
rootProject.name = "applocker"
include(":app")

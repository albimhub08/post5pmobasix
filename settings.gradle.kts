pluginManagement {
    repositories {google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    // Repositories block might be here...
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
    // The versionCatalogs block is removed
}

rootProject.name = "postcapek"
include(":app")

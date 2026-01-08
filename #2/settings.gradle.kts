pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "AntiGravity"

// App Module
include(":app")

// Core Modules
include(":core:common")
include(":core:network")
include(":core:database")
include(":core:ui")
include(":core:clipboard")

// Domain Module
include(":domain")

// Data Module
include(":data")

// Feature Modules
include(":feature:feed")
include(":feature:discover")
include(":feature:browser")
include(":feature:player")
include(":feature:downloads")
include(":feature:library")
include(":feature:shorts")
include(":feature:profile")
include(":feature:onboarding")

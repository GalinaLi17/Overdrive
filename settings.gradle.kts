pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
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

rootProject.name = "Overdrive"

// Позволяет писать в зависимостях projects.core.common вместо project(":core:common")
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":app")

include(":core:common")
include(":core:domain")
include(":core:network")
include(":core:database")
include(":core:datastore")
include(":core:data")
include(":core:designsystem")
include(":core:navigation")
include(":core:analytics")
include(":core:mvi")

include(":feature:auth:api")
include(":feature:auth:impl")
include(":feature:season:api")
include(":feature:season:impl")
include(":feature:history:api")
include(":feature:history:impl")
include(":feature:details:api")
include(":feature:details:impl")
include(":feature:favorites:api")
include(":feature:favorites:impl")
include(":feature:profile:api")
include(":feature:profile:impl")

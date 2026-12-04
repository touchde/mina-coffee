pluginManagement {
    includeBuild("build-logic") // the convention plugins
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
rootProject.name = "MinaCounter"

// The app, one feature, and the core modules it is built from.
include(":app")
include(":benchmark") // performance tests, run on a device
include(":feature:orders")
include(":core:domain")
include(":core:data")
include(":core:network")
include(":core:database")
include(":core:datastore")
include(":core:model")

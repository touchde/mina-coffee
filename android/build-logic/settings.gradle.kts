// build-logic is a small build of its own: it holds the convention plugins that modules apply.
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
    versionCatalogs {
        create("libs") { from(files("../gradle/libs.versions.toml")) } // the same catalog
    }
}
rootProject.name = "build-logic"
include(":convention")

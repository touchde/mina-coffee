plugins {
    `kotlin-dsl`
}

dependencies {
    compileOnly(libs.android.gradle.plugin) // for the Android DSL types; the plugin itself comes from the app's build
}

// Each convention plugin gets an ID that modules use in their plugins { } block.
gradlePlugin {
    plugins {
        register("jvmLibrary") {
            id = "minacoffee.jvm.library"
            implementationClass = "JvmLibraryConventionPlugin"
        }
        register("androidLibrary") {
            id = "minacoffee.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidFeature") {
            id = "minacoffee.android.feature"
            implementationClass = "AndroidFeatureConventionPlugin"
        }
    }
}

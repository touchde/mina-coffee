import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

// A feature module: an Android library with Compose, Hilt, navigation, and the core modules.
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("minacoffee.android.library")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
        pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")
        pluginManager.apply("com.google.devtools.ksp")
        pluginManager.apply("com.google.dagger.hilt.android")
        extensions.configure<LibraryExtension> { buildFeatures.compose = true }

        val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
        fun lib(name: String) = libs.findLibrary(name).get()
        dependencies {
            // Every feature may use the domain layer and the models, never another feature.
            add("implementation", project(":core:domain"))
            add("implementation", project(":core:model"))
            add("implementation", platform(lib("compose-bom")))
            add("implementation", lib("compose-material3"))
            add("implementation", lib("navigation-compose"))
            add("implementation", lib("serialization-json"))
            add("implementation", lib("hilt-android"))
            add("implementation", lib("hilt-lifecycle-viewmodel-compose"))
            add("implementation", lib("lifecycle-runtime-compose"))
            add("ksp", lib("hilt-compiler"))
        }
    }
}

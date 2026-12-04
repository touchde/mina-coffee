import java.util.Properties

// The app module's build file: how to build the app, and the libraries it uses.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.serialization) // turns @Serializable routes into code
    alias(libs.plugins.ksp) // runs Hilt's code generator
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.minacoffee.counter"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.minacoffee.counter"
        minSdk = 24
        targetSdk = 36
        versionCode = 25
        versionName = "1.24"
    }

    // The release key, read from keystore.properties, which stays on the developer's computer
    // or in the build server's secret store.
    val keystoreFile = rootProject.file("keystore.properties")
    signingConfigs {
        if (keystoreFile.exists()) {
            val keys = Properties().apply { keystoreFile.inputStream().use { load(it) } }
            create("release") {
                storeFile = rootProject.file(keys.getProperty("storeFile"))
                storePassword = keys.getProperty("storePassword")
                keyAlias = keys.getProperty("keyAlias")
                keyPassword = keys.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug" // debug and release can be installed side by side
            versionNameSuffix = "-debug"
            resValue("string", "application_id", "com.minacoffee.counter.debug") // for shortcuts.xml
            buildConfigField("String", "SERVER_URL", "\"https://test.minacoffee.example\"")
        }
        release {
            isMinifyEnabled = true // shrink and obfuscate the code
            isShrinkResources = true // and remove resources nothing uses
            signingConfig = signingConfigs.findByName("release")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            resValue("string", "application_id", "com.minacoffee.counter")
            buildConfigField("String", "SERVER_URL", "\"https://api.minacoffee.example\"")
        }
        // Like release, optimized and not debuggable, but signed with the debug key: for benchmarks.
        create("benchmark") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        compose = true
        resValues = true // string resources made by the build, such as application_id
        buildConfig = true // generates BuildConfig with the fields above
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true // Robolectric needs the app's resources
    }
}

// The Compose compiler's reports: which classes are stable, and which composables can skip.
composeCompiler {
    reportsDestination = layout.buildDirectory.dir("compose_compiler")
    metricsDestination = layout.buildDirectory.dir("compose_compiler")
    stabilityConfigurationFiles.add(rootProject.layout.projectDirectory.file("stability_config.conf"))
}

dependencies {
    implementation(project(":feature:orders"))
    implementation(project(":core:data")) // the app wires every module together
    implementation(project(":core:domain"))
    implementation(project(":core:network"))
    implementation(project(":core:database"))
    implementation(libs.sqlite.bundled) // SQLite inside the app, the same on every device
    implementation(project(":core:datastore"))
    implementation(libs.hilt.android)
    implementation(libs.profileinstaller) // installs Baseline Profiles when the app is installed
    implementation(libs.work.runtime)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.hilt.work) // Hilt creates workers, with their dependencies
    ksp(libs.androidx.hilt.compiler)
    ksp(libs.hilt.compiler)
    implementation(platform(libs.compose.bom))
    implementation(libs.activity.compose)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.compose.runtime.livedata)
    implementation(libs.navigation.compose)
    implementation(libs.serialization.json)
    debugImplementation(libs.compose.ui.tooling)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.navigation.testing)
    testImplementation(libs.lifecycle.runtime.testing)
    testImplementation(libs.hilt.android.testing)
    testImplementation(libs.work.testing)
    kspTest(libs.hilt.compiler)
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(libs.turbine)
    testImplementation(libs.okhttp.mockwebserver)

    debugImplementation(libs.compose.ui.test.manifest)

}

// Macrobenchmarks: start and use the real app on a device, and measure it.
plugins {
    alias(libs.plugins.android.test)
}

android {
    namespace = "com.minacoffee.benchmark"
    compileSdk = 37
    defaultConfig {
        minSdk = 28
        targetSdk = 36
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // An emulator's numbers are only a rough guide; real measurements need a real device.
        testInstrumentationRunnerArguments["androidx.benchmark.suppressErrors"] = "EMULATOR"
    }
    buildTypes {
        create("benchmark") {
            isDebuggable = true
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
        }
    }
    targetProjectPath = ":app" // the app under test
    experimentalProperties["android.experimental.self-instrumenting"] = true
}

dependencies {
    implementation(libs.test.ext.junit)
    implementation(libs.espresso.core)
    implementation(libs.benchmark.macro.junit4)
}

// Only the benchmark build type is needed.
androidComponents {
    beforeVariants(selector().all()) { it.enable = it.buildType == "benchmark" }
}

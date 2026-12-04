// Small saved settings: DataStore, in plain Kotlin.
plugins {
    id("minacoffee.jvm.library")
    alias(libs.plugins.serialization)
}

dependencies {
    api(libs.datastore.preferences.core)
    implementation(libs.datastore.core.okio)
    implementation(libs.serialization.json)
    implementation(libs.coroutines.core)

    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
}

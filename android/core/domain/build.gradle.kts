// The domain layer: use cases, the app's business rules, in plain Kotlin.
plugins {
    id("minacoffee.jvm.library")
}

dependencies {
    api(project(":core:model"))
    implementation(project(":core:data")) // features that use this module cannot see the data layer
    implementation(libs.coroutines.core)
    implementation(libs.javax.inject)

    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
}

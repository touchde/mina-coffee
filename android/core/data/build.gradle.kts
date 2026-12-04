// The data layer: where orders come from, and the repository the app reads them through.
plugins {
    id("minacoffee.jvm.library")
    alias(libs.plugins.ksp)
}

dependencies {
    api(project(":core:model")) // callers of this module see Order too
    implementation(project(":core:network"))
    implementation(project(":core:database"))
    implementation(libs.coroutines.core)
    implementation(libs.hilt.core)
    ksp(libs.hilt.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
}

// The network layer: the shop's HTTP API, its JSON models, and the HTTP clients.
plugins {
    id("minacoffee.jvm.library")
    alias(libs.plugins.serialization)
    alias(libs.plugins.ksp)
}

dependencies {
    implementation(libs.serialization.json)
    api(libs.retrofit) // users of this module call the Retrofit interface
    implementation(libs.retrofit.kotlinx.serialization)
    api(libs.okhttp)
    api(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.hilt.core)
    ksp(libs.hilt.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.ktor.client.mock)
}

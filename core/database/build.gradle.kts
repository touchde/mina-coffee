// The local database: Room, in plain Kotlin, with SQLite bundled into the app.
plugins {
    id("minacoffee.jvm.library")
    alias(libs.plugins.ksp)
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas") // a JSON file per version, kept in Git
}

dependencies {
    api(libs.room.runtime)
    implementation(libs.sqlite.bundled)
    implementation(libs.coroutines.core)
    ksp(libs.room.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.room.testing)
}

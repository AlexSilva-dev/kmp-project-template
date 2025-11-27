plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.serialization)
}

group = "com.example.template.server.core"
version = "1.0.0"

dependencies {
    //

    // Project dependencies

    // Exposed ORM

    // Database Driver

    // Koin for DI
    implementation(libs.server.koin)
    implementation(libs.server.koin.logger)
}

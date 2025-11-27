plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.serialization)
}

group = "com.example.template.server.core"
version = "1.0.0"

dependencies {
    // Project dependencies
    implementation(projects.shared)

    // Exposed ORM
    implementation(libs.server.expose.core)
    implementation(libs.server.expose.dao)
    implementation(libs.server.expose.jdbc)
    implementation(libs.server.exposed.datetime)

    // Database Driver
    implementation(libs.server.postgres)
    
    // Koin for DI
    implementation(libs.server.koin)
    implementation(libs.server.koin.logger)
}

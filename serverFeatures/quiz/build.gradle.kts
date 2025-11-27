plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.serialization)
    alias(libs.plugins.ktor)
    application
}


group = "com.example.template.server.features"
version = "1.0.0"


dependencies {
    //
    implementation(libs.kotlin.koog)

    // Project dependencies
    implementation(projects.serverFeatures.ai)
    implementation(projects.serverCore.utils)
    implementation(projects.serverCore.database)
    implementation(projects.serverCore.settings)
    implementation(projects.shared)

    // Exposed ORM
    implementation(libs.server.expose.jdbc)
    implementation(libs.server.expose.core)
    implementation(libs.server.expose.dao)

    // Ktor
    implementation(libs.server.ktor.content.negotiation)
    implementation(libs.server.ktor.auth)

    // Koin for DI
    implementation(libs.server.koin)
    implementation(libs.server.koin.logger)
}
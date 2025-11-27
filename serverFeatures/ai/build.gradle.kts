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
    implementation(projects.shared)

    // Exposed ORM

    // Ktor

    // Koin for DI
    implementation(libs.server.koin)
    implementation(libs.server.koin.logger)
}

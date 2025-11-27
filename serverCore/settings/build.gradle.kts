import java.util.Properties

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.serialization)
}

group = "com.example.template.server.core"
version = "1.0.0"

dependencies {
    //
    implementation(libs.server.dotenv)

    // Project dependencies

    // Exposed ORM

    // Database Driver

    // Koin for DI
    implementation(libs.server.koin)
    implementation(libs.server.koin.logger)
}

/*
 * Carrega as propriedades do local.properties
 * e as define como propriedades de sistema para a tarefa 'run'.
 */
val localProperties = Properties()
val localPropertiesFile = rootProject.file("local-service.properties") // Ajuste o caminho se necessário

if (localPropertiesFile.exists()) {
    localPropertiesFile.inputStream().use { fis ->
        localProperties.load(fis)
    }
}


/*
 * Para cada propriedade carregada do local.properties,
 * define uma propriedade de sistema JVM.
 * Por exemplo, se local.properties tem MY_API_KEY=secret,
 * isso adicionará -DMY_API_KEY=secret aos argumentos da JVM.
 */
tasks.withType<JavaExec> {

    localProperties.forEach { key, value ->
        systemProperty(key.toString(), value.toString())
    }
}

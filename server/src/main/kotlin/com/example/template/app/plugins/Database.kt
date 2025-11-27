package com.example.template.app.plugins

import com.example.template.database.tables.AlternativesTable
import com.example.template.database.tables.QuizzesTable
import com.example.template.database.tables.TopicsTable
import com.example.template.settings.domain.entities.DatabaseConfig // New import for DatabaseConfig
import io.ktor.server.application.Application
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

fun Application.configureDatabasePlugin(databaseConfig: DatabaseConfig) { // Modified function signature
    val driver = databaseConfig.driver
    val url = databaseConfig.url
    val user = databaseConfig.user
    val password = databaseConfig.password

    if (
        driver.isNullOrEmpty()
        || url.isNullOrEmpty()
        || user.isNullOrEmpty()
        || password.isNullOrEmpty()
        || url.isEmpty()
    ) {
        throw IllegalAccessException("Ambient variables not set")
    }
    Database.connect(url, driver = driver, user = user, password = password)
    transaction {
        SchemaUtils.create(
            TopicsTable,
            AlternativesTable,
            QuizzesTable,
        )
    }
}
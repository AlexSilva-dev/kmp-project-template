package com.example.template.database.tables

import org.jetbrains.exposed.v1.core.dao.id.UUIDTable

object AlternativesTable: UUIDTable() {
    val answer = varchar(
        name = "answer",
        length = 300,
    )

    val isCorrect = bool(
        name = "isCorrect"
    )

    val quiz = reference(
        name = "quiz",
        refColumn = QuizzesTable.id,
    )
}

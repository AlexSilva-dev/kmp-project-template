package com.example.template.database.tables

import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.dao.id.UUIDTable

object QuizzesTable: UUIDTable() {
    val question = varchar(
        "question",
        length = 500,
    )

    val topic = reference(
        "topic",
        refColumn = TopicsTable.id,
        onDelete = ReferenceOption.CASCADE,
    )
}

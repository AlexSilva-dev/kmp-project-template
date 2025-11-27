package com.example.template.quiz.infrastructure.dataSources.local

import com.example.template.database.tables.AlternativesTable
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.UUIDEntity
import org.jetbrains.exposed.v1.dao.UUIDEntityClass
import java.util.UUID

class AlternativeDao(id: EntityID<UUID>): UUIDEntity(id) {
    companion object: UUIDEntityClass<AlternativeDao>(AlternativesTable)
    var answer: String by AlternativesTable.answer
    var isCorrect: Boolean by AlternativesTable.isCorrect
    var quiz: QuizDao by QuizDao referencedOn AlternativesTable.quiz
}
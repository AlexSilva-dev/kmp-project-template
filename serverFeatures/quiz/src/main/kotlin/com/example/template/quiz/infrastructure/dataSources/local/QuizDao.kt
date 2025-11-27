package com.example.template.quiz.infrastructure.dataSources.local

import com.example.template.database.tables.AlternativesTable
import com.example.template.database.tables.QuizzesTable
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.UUIDEntity
import org.jetbrains.exposed.v1.dao.UUIDEntityClass
import java.util.UUID

class QuizDao(id: EntityID<UUID>): UUIDEntity(id) {
    companion object: UUIDEntityClass<QuizDao>(table = QuizzesTable)
    var question: String by QuizzesTable.question
    var topic: TopicDao by TopicDao referencedOn QuizzesTable.topic
    val alternative by AlternativeDao referrersOn AlternativesTable.quiz

}
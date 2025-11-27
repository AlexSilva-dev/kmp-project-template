package com.example.template.quiz.infrastructure.dataSources.local

import com.example.template.database.tables.QuizzesTable
import com.example.template.database.tables.TopicsTable
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.UUIDEntity
import org.jetbrains.exposed.v1.dao.UUIDEntityClass
import java.time.OffsetDateTime
import java.util.UUID

class TopicDao(id: EntityID<UUID>): UUIDEntity(id) {
    companion object: UUIDEntityClass<TopicDao>(table = TopicsTable)
    var text: String by TopicsTable.text
    var createAt by TopicsTable.createAt
    var updateAt by TopicsTable.updateAt
    val quizzes by QuizDao referrersOn QuizzesTable.topic

}
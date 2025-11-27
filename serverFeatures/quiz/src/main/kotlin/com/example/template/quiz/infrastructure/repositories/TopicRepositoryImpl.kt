package com.example.template.quiz.infrastructure.repositories

import com.example.template.quiz.domain.entities.Topic
import com.example.template.quiz.domain.ports.TopicRepository
import com.example.template.quiz.infrastructure.dataSources.local.TopicDao
import com.example.template.quiz.infrastructure.dataSources.local.mappers.toDomain
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.time.ZoneOffset
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.toJavaInstant

class TopicRepositoryImpl: TopicRepository {
    @OptIn(ExperimentalTime::class)
    override fun save(topic: Topic): Topic {
        return transaction {
            val newTopicDao = TopicDao.new {
                text = topic.text!!
                createAt = Clock.System.now().toJavaInstant().atOffset(ZoneOffset.UTC)
                updateAt = Clock.System.now().toJavaInstant().atOffset(ZoneOffset.UTC)
            }
            newTopicDao.toDomain()
        }
    }

    override suspend fun all(): List<Topic> {
        val all: List<Topic> = transaction {
            TopicDao.all().map { topicDao ->
                topicDao.toDomain()
            }
        }
        println(all.toString())
        return all
    }

}
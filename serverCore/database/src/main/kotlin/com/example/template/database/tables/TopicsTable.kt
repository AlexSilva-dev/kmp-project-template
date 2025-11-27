package com.example.template.database.tables

import org.jetbrains.exposed.v1.core.dao.id.UUIDTable
import org.jetbrains.exposed.v1.datetime.datetime
import org.jetbrains.exposed.v1.datetime.timestamp
import org.jetbrains.exposed.v1.datetime.timestampWithTimeZone

object TopicsTable: UUIDTable() {
    val text = varchar(
        length = 200,
        name = "text"
    )

    val createAt = timestampWithTimeZone(
        "create_at"
    )
//        .clientDefault { System.now().toJavaInstant().atOffset(ZoneOffset.UTC) }

    val updateAt = timestampWithTimeZone(
        name = "update_at"
    )
//        .clientDefault { System.now().toJavaInstant().atOffset(ZoneOffset.UTC) }
}

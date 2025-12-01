package com.zenncognito.infrastructure.table

import org.jetbrains.exposed.v1.core.Table

object Users: Table("users") {
    val id = varchar( "id",255)
    val email = varchar("email", 255)
    val name = varchar("name", 255)
    override val primaryKey = PrimaryKey(id)
    val uniqueIndex = uniqueIndex(email)
}
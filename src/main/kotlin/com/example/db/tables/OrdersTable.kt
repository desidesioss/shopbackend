package com.example.db.tables

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

object OrdersTable : Table("orders") {
    val id = uuid("id")
    val userId = uuid("user_id").references(UsersTable.id).index()
    val status = varchar("status", 20).index()
    val totalAmount = decimal("total_amount", 10, 2)
    val createdAt = datetime("created_at")
    override val primaryKey = PrimaryKey(id)
}

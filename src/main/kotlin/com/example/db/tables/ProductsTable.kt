package com.example.db.tables

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

object ProductsTable : Table("products") {
    val id = uuid("id")
    val name = varchar("name", 255).index()
    val description = text("description")
    val price = decimal("price", 10, 2)
    val stock = integer("stock")
    val createdAt = datetime("created_at")
    override val primaryKey = PrimaryKey(id)
}

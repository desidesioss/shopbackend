package com.example.db.tables

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

object AuditLogsTable : Table("audit_logs") {
    val id = uuid("id")
    val userId = integer("user_id")
    val action = varchar("action", 100).index()
    val entityType = varchar("entity_type", 50)
    val entityId = varchar("entity_id", 64)
    val details = text("details")
    val createdAt = datetime("created_at")
    override val primaryKey = PrimaryKey(id)
}

package com.example.repository

import com.example.db.tables.AuditLogsTable
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime
import java.util.UUID
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.transactions.transaction


class AuditLogRepository {
    fun log(userId: Int, action: String, entityType: String, entityId: String, details: String) = transaction {
        AuditLogsTable.insert {
            it[AuditLogsTable.id] = UUID.randomUUID()
            it[AuditLogsTable.userId] = userId
            it[AuditLogsTable.action] = action
            it[AuditLogsTable.entityType] = entityType
            it[AuditLogsTable.entityId] = entityId
            it[AuditLogsTable.details] = details
            it[AuditLogsTable.createdAt] = LocalDateTime.now()
        }
    }
}

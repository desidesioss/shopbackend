package com.example.db

import com.example.config.AppConfig
import com.example.db.tables.UsersTable
import com.example.db.tables.ProductsTable
import com.example.utils.PasswordUtils
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.insertIgnore
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction

object SeedData {
    fun insertAdminIfMissing() {
        transaction {
            UsersTable.insertIgnore {
                it[UsersTable.id] = java.util.UUID.randomUUID()
                it[UsersTable.email] = AppConfig.adminEmail
                it[UsersTable.passwordHash] = PasswordUtils.hash(AppConfig.adminPassword)
                it[UsersTable.role] = "ADMIN"
            }

            if (ProductsTable.selectAll().empty()) {
                ProductsTable.insert {
                    it[ProductsTable.id] = java.util.UUID.randomUUID()
                    it[ProductsTable.name] = "Demo Product"
                    it[ProductsTable.description] = "Тестовый товар для быстрой проверки API"
                    it[ProductsTable.price] = java.math.BigDecimal("99.99")
                    it[ProductsTable.stock] = 10
                    it[ProductsTable.createdAt] = java.time.LocalDateTime.now()
                }
            }
        }
    }
}

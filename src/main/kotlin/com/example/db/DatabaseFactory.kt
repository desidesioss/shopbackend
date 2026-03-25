package com.example.db

import com.example.config.AppConfig
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.flywaydb.core.Flyway
import org.jetbrains.exposed.sql.Database

object DatabaseFactory {
    lateinit var dataSource: HikariDataSource
        private set

    fun init() {
        val config = HikariConfig().apply {
            driverClassName = "org.postgresql.Driver"
            jdbcUrl = AppConfig.jdbcUrl
            username = AppConfig.jdbcUser
            password = AppConfig.jdbcPassword
            maximumPoolSize = 10
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
            validate()
        }
        dataSource = HikariDataSource(config)
        Database.connect(dataSource)
        Flyway.configure()
            .dataSource(dataSource)
            .load()
            .migrate()
    }
}

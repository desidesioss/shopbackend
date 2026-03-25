package com.example

import com.example.cache.RedisCache
import com.example.config.AppConfig
import com.example.db.DatabaseFactory
import com.example.db.SeedData
import com.example.plugins.configureHTTP
import com.example.plugins.configureMonitoring
import com.example.plugins.configureRouting
import com.example.plugins.configureSecurity
import com.example.plugins.configureSerialization
import com.example.plugins.configureStatusPages
import com.example.queue.OrderEventConsumer
import com.example.queue.OrderEventPublisher
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import org.slf4j.LoggerFactory

private val logger = LoggerFactory.getLogger("Application")

fun main() {
    embeddedServer(Netty, port = AppConfig.serverPort, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    DatabaseFactory.init()
    SeedData.insertAdminIfMissing()

    runCatching { RedisCache.init() }
        .onFailure { logger.warn("Redis is unavailable, cache disabled: {}", it.message) }
    runCatching { OrderEventPublisher.init() }
        .onFailure { logger.warn("RabbitMQ publisher is unavailable: {}", it.message) }
    runCatching { OrderEventConsumer.start() }
        .onFailure { logger.warn("RabbitMQ consumer is unavailable: {}", it.message) }

    configureSerialization()
    configureMonitoring()
    configureHTTP()
    configureStatusPages()
    configureSecurity()
    configureRouting()

    environment.monitor.subscribe(ApplicationStopped) {
        runCatching { RedisCache.close() }
        runCatching { OrderEventPublisher.close() }
        runCatching { OrderEventConsumer.close() }
    }
}

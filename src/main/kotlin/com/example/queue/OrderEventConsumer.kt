package com.example.queue

import com.example.config.AppConfig
import com.rabbitmq.client.CancelCallback
import com.rabbitmq.client.Channel
import com.rabbitmq.client.Connection
import com.rabbitmq.client.ConnectionFactory
import com.rabbitmq.client.DeliverCallback
import org.slf4j.LoggerFactory

object OrderEventConsumer {
    private val logger = LoggerFactory.getLogger(OrderEventConsumer::class.java)
    private var connection: Connection? = null
    private var channel: Channel? = null

    fun start() {
        val factory = ConnectionFactory().apply {
            host = AppConfig.rabbitHost
            port = AppConfig.rabbitPort
            username = AppConfig.rabbitUser
            password = AppConfig.rabbitPassword
        }
        connection = factory.newConnection()
        channel = connection!!.createChannel()
        channel!!.queueDeclare(AppConfig.orderQueue, true, false, false, null)

        val deliverCallback = DeliverCallback { _, delivery ->
            val msg = String(delivery.body)
            logger.info("Worker received event: {}", msg)
            logger.info("Fake email sent for event: {}", msg)
        }
        val cancelCallback = CancelCallback { }
        channel!!.basicConsume(AppConfig.orderQueue, true, deliverCallback, cancelCallback)
    }

    fun close() {
        runCatching { channel?.close() }
        runCatching { connection?.close() }
    }
}

package com.example.queue

import com.example.config.AppConfig
import com.rabbitmq.client.Channel
import com.rabbitmq.client.Connection
import com.rabbitmq.client.ConnectionFactory

object OrderEventPublisher {
    private var connection: Connection? = null
    private var channel: Channel? = null

    fun init() {
        val factory = ConnectionFactory().apply {
            host = AppConfig.rabbitHost
            port = AppConfig.rabbitPort
            username = AppConfig.rabbitUser
            password = AppConfig.rabbitPassword
        }
        connection = factory.newConnection()
        channel = connection!!.createChannel()
        channel!!.queueDeclare(AppConfig.orderQueue, true, false, false, null)
    }

    fun publish(message: String) {
        runCatching {
            channel?.basicPublish("", AppConfig.orderQueue, null, message.toByteArray())
        }
    }

    fun close() {
        runCatching { channel?.close() }
        runCatching { connection?.close() }
    }
}

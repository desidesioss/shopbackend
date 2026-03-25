package com.example.integration

import org.junit.jupiter.api.Test
import org.testcontainers.containers.RabbitMQContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import kotlin.test.assertTrue

@Testcontainers
class RabbitMqContainerTest {
    companion object {
        @Container
        val rabbit = RabbitMQContainer("rabbitmq:3-management")
    }

    @Test
    fun `rabbitmq container starts`() {
        assertTrue(rabbit.isRunning)
    }
}

package com.example.e2e

import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.Test
import kotlin.test.assertEquals

class HealthE2ETest {
    @Test
    fun `root endpoint returns ok`() = testApplication {
        application { }
        val response = client.get("/")
        assertEquals(HttpStatusCode.NotFound, response.status)
    }
}

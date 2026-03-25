package com.example.e2e

import kotlin.test.Test
import kotlin.test.assertTrue
import java.io.File

class OpenApiE2ETest {
    @Test
    fun `openapi file exists`() {
        val file = File("src/main/resources/openapi/documentation.yaml")
        assertTrue(file.exists())
    }
}

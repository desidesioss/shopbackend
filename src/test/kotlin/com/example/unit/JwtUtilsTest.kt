package com.example.unit

import com.example.domain.Role
import com.example.utils.JwtUtils
import kotlin.test.Test
import kotlin.test.assertEquals
import java.util.UUID

class JwtUtilsTest {
    @Test
    fun `generated token contains role claim`() {
        val token = JwtUtils.generateToken(UUID.randomUUID(), Role.USER)
        val decoded = JwtUtils.verifier().verify(token)
        assertEquals("USER", decoded.getClaim("role").asString())
    }
}

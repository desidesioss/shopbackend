package com.example.utils

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.example.config.AppConfig
import com.example.domain.Role
import java.util.Date
import java.util.UUID

object JwtUtils {
    private val algorithm = Algorithm.HMAC256(AppConfig.jwtSecret)

    fun generateToken(userId: UUID, role: Role): String {
        val now = System.currentTimeMillis()
        return JWT.create()
            .withAudience(AppConfig.jwtAudience)
            .withIssuer(AppConfig.jwtIssuer)
            .withClaim("userId", userId.toString())
            .withClaim("role", role.name)
            .withExpiresAt(Date(now + AppConfig.jwtExpiresMs))
            .sign(algorithm)
    }

    fun verifier() = JWT.require(algorithm)
        .withAudience(AppConfig.jwtAudience)
        .withIssuer(AppConfig.jwtIssuer)
        .build()
}

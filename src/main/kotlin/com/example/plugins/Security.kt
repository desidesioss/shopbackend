package com.example.plugins

import com.example.config.AppConfig
import com.example.utils.JwtUtils
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*

fun Application.configureSecurity() {
    install(Authentication) {
        jwt("auth-jwt") {
            realm = AppConfig.jwtRealm
            verifier(JwtUtils.verifier())
            validate { credential ->
                if (credential.payload.getClaim("userId").asString().isNullOrBlank()) null else JWTPrincipal(credential.payload)
            }
        }
    }
}

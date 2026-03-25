package com.example.routes

import com.example.dto.LoginRequest
import com.example.dto.RegisterRequest
import com.example.service.AuthService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.authRoutes(authService: AuthService = AuthService()) {
    route("/auth") {
        post("/register") {
            val request = call.receive<RegisterRequest>()
            call.respond(HttpStatusCode.Created, authService.register(request.email, request.password))
        }
        post("/login") {
            val request = call.receive<LoginRequest>()
            call.respond(authService.login(request.email, request.password))
        }
    }
}

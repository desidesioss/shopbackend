package com.example.routes

import com.example.utils.ForbiddenException
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import java.util.UUID

fun ApplicationCall.currentUserId(): UUID = UUID.fromString(principal<JWTPrincipal>()!!.payload.getClaim("userId").asString())
fun ApplicationCall.currentUserRole(): String = principal<JWTPrincipal>()!!.payload.getClaim("role").asString()
fun ApplicationCall.requireAdmin() {
    if (currentUserRole() != "ADMIN") throw ForbiddenException("Admin access required")
}

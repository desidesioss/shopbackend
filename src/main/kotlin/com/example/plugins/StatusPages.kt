package com.example.plugins

import com.example.utils.AppException
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import org.slf4j.LoggerFactory

fun Application.configureStatusPages() {
    val logger = LoggerFactory.getLogger("StatusPages")
    install(StatusPages) {
        exception<AppException> { call, cause ->
            val code = when (cause) {
                is com.example.utils.NotFoundException -> HttpStatusCode.NotFound
                is com.example.utils.BadRequestException -> HttpStatusCode.BadRequest
                is com.example.utils.ForbiddenException -> HttpStatusCode.Forbidden
                is com.example.utils.UnauthorizedException -> HttpStatusCode.Unauthorized
                else -> HttpStatusCode.BadRequest
            }
            call.respond(code, mapOf("error" to cause.message))
        }
        exception<Throwable> { call, cause ->
            logger.error("Unhandled error", cause)
            call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Internal server error"))
        }
    }
}

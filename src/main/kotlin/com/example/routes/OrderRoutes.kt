package com.example.routes

import com.example.dto.CreateOrderRequest
import com.example.service.OrderService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.util.UUID

fun Route.orderRoutes(orderService: OrderService = OrderService()) {
    authenticate("auth-jwt") {
        post("/orders") {
            val userId = call.currentUserId()
            val request = call.receive<CreateOrderRequest>()
            call.respond(HttpStatusCode.Created, orderService.createOrder(userId, request))
        }
        get("/orders") {
            call.respond(orderService.getUserOrders(call.currentUserId()))
        }
        delete("/orders/{id}") {
            orderService.cancelOrder(UUID.fromString(requireNotNull(call.parameters["id"])), call.currentUserId())
            call.respond(HttpStatusCode.NoContent)
        }
        get("/stats/orders") {
            call.requireAdmin()
            call.respond(orderService.stats())
        }
    }
}

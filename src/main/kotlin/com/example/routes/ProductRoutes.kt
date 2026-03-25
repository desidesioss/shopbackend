package com.example.routes

import com.example.dto.ProductCreateRequest
import com.example.dto.ProductUpdateRequest
import com.example.service.ProductService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.util.UUID

fun Route.productRoutes(productService: ProductService = ProductService()) {
    get("/products") {
        call.respond(productService.getAll())
    }
    get("/products/{id}") {
        call.respond(productService.getById(UUID.fromString(requireNotNull(call.parameters["id"]))))
    }

    authenticate("auth-jwt") {
        route("/products") {
            post {
                call.requireAdmin()
                val request = call.receive<ProductCreateRequest>()
                call.respond(HttpStatusCode.Created, productService.create(request))
            }
            put("/{id}") {
                call.requireAdmin()
                val request = call.receive<ProductUpdateRequest>()
                call.respond(productService.update(UUID.fromString(requireNotNull(call.parameters["id"])), request))
            }
            delete("/{id}") {
                call.requireAdmin()
                productService.delete(UUID.fromString(requireNotNull(call.parameters["id"])))
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }
}

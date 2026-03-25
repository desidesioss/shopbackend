package com.example.plugins

import com.example.routes.authRoutes
import com.example.routes.orderRoutes
import com.example.routes.productRoutes
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respond(mapOf("message" to "Shop backend is running"))
        }

        get("/openapi") {
            call.respondRedirect("/openapi/documentation.yaml", permanent = false)
        }

        get("/openapi/documentation.yaml") {
            val yaml = this@configureRouting::class.java.classLoader
                .getResource("openapi/documentation.yaml")
                ?.readText()
                ?: "openapi file not found"
            call.respondText(yaml, ContentType.parse("application/yaml"))
        }

        get("/swagger") {
            val html = """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8">
                  <title>Swagger UI</title>
                  <link rel="stylesheet" href="https://unpkg.com/swagger-ui-dist@5/swagger-ui.css" />
                </head>
                <body>
                  <div id="swagger-ui"></div>
                  <script src="https://unpkg.com/swagger-ui-dist@5/swagger-ui-bundle.js"></script>
                  <script>
                    window.onload = () => {
                      window.ui = SwaggerUIBundle({
                        url: '/openapi/documentation.yaml',
                        dom_id: '#swagger-ui'
                      });
                    };
                  </script>
                </body>
                </html>
            """.trimIndent()
            call.respondText(html, ContentType.Text.Html)
        }

        authRoutes()
        productRoutes()
        orderRoutes()
    }
}

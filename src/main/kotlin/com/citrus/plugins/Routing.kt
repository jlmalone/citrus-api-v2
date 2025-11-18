package com.citrus.plugins

import com.citrus.routes.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.plugins.swagger.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    install(CORS) {
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
        allowMethod(HttpMethod.Patch)
        allowHeader(HttpHeaders.Authorization)
        allowHeader(HttpHeaders.ContentType)
        anyHost()
    }

    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respond(
                HttpStatusCode.InternalServerError,
                mapOf(
                    "success" to false,
                    "error" to "Internal Server Error",
                    "message" to (cause.message ?: "Unknown error occurred")
                )
            )
        }
    }

    routing {
        // Health check
        get("/") {
            call.respond(
                mapOf(
                    "service" to "Citrus API v2",
                    "version" to "2.0.0",
                    "status" to "healthy"
                )
            )
        }

        get("/health") {
            call.respond(
                mapOf(
                    "status" to "UP",
                    "timestamp" to System.currentTimeMillis()
                )
            )
        }

        // Swagger UI
        swaggerUI(path = "swagger", swaggerFile = "openapi/documentation.yaml")

        // API Routes
        authRoutes()
        productRoutes()
        webhookRoutes()
        graphQLRoutes()
    }
}

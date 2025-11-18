package com.citrus.routes

import com.citrus.models.*
import com.citrus.plugins.generateToken
import com.citrus.storage.ApiKeyStorage
import com.citrus.storage.UserStorage
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.plugins.ratelimit.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.authRoutes() {
    route("/api/v2/auth") {
        rateLimit(RateLimitName("auth")) {
            // Login endpoint (returns JWT token)
            post("/login") {
                val request = call.receive<LoginRequest>()

                if (UserStorage.authenticate(request.username, request.password)) {
                    val token = generateToken(request.username, call.application.environment.config)
                    call.respond(
                        TokenResponse(
                            accessToken = token,
                            expiresIn = 3600
                        )
                    )
                } else {
                    call.respond(
                        HttpStatusCode.Unauthorized,
                        ErrorResponse(error = "Authentication Failed", message = "Invalid username or password")
                    )
                }
            }
        }
    }

    route("/api/v2/api-keys") {
        authenticate("auth-jwt") {
            // List all API keys
            get {
                val keys = ApiKeyStorage.getAll()
                call.respond(ApiResponse(success = true, data = keys))
            }

            // Create new API key
            post {
                val request = call.receive<CreateApiKeyRequest>()
                val apiKey = ApiKeyStorage.create(request)
                call.respond(HttpStatusCode.Created, ApiResponse(success = true, data = apiKey))
            }

            // Delete API key
            delete("/{key}") {
                val key = call.parameters["key"] ?: return@delete call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse(error = "Missing Key", message = "API key is required")
                )

                val deleted = ApiKeyStorage.delete(key)
                if (deleted) {
                    call.respond(ApiResponse(success = true, message = "API key deleted successfully"))
                } else {
                    call.respond(
                        HttpStatusCode.NotFound,
                        ErrorResponse(error = "Not Found", message = "API key not found")
                    )
                }
            }
        }
    }
}

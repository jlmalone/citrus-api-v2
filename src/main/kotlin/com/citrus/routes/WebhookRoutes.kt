package com.citrus.routes

import com.citrus.models.*
import com.citrus.storage.WebhookStorage
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.webhookRoutes() {
    route("/api/v2/webhooks") {
        authenticate("auth-jwt", "auth-api-key", optional = false) {
            // List all webhooks
            get {
                val webhooks = WebhookStorage.getAll()
                call.respond(ApiResponse(success = true, data = webhooks))
            }

            // Get webhook by ID
            get("/{id}") {
                val id = call.parameters["id"] ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse(error = "Missing ID", message = "Webhook ID is required")
                )

                val webhook = WebhookStorage.getById(id)
                if (webhook != null) {
                    call.respond(ApiResponse(success = true, data = webhook))
                } else {
                    call.respond(
                        HttpStatusCode.NotFound,
                        ErrorResponse(error = "Not Found", message = "Webhook with ID $id not found")
                    )
                }
            }

            // Create webhook subscription
            post {
                val request = call.receive<CreateWebhookRequest>()
                val webhook = WebhookStorage.create(request)
                call.respond(HttpStatusCode.Created, ApiResponse(success = true, data = webhook))
            }

            // Delete webhook
            delete("/{id}") {
                val id = call.parameters["id"] ?: return@delete call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse(error = "Missing ID", message = "Webhook ID is required")
                )

                val deleted = WebhookStorage.delete(id)
                if (deleted) {
                    call.respond(ApiResponse(success = true, message = "Webhook deleted successfully"))
                } else {
                    call.respond(
                        HttpStatusCode.NotFound,
                        ErrorResponse(error = "Not Found", message = "Webhook with ID $id not found")
                    )
                }
            }
        }
    }
}

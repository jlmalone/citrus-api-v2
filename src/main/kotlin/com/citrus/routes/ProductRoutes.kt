package com.citrus.routes

import com.citrus.models.*
import com.citrus.services.WebhookService
import com.citrus.storage.ProductStorage
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.plugins.ratelimit.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.productRoutes() {
    route("/api/v2/products") {
        rateLimit(RateLimitName("api")) {
            authenticate("auth-jwt", "auth-api-key", optional = false) {
                // GET all products
                get {
                    val products = ProductStorage.getAll()
                    call.respond(ApiResponse(success = true, data = products))
                }

                // GET product by ID
                get("/{id}") {
                    val id = call.parameters["id"] ?: return@get call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorResponse(error = "Missing ID", message = "Product ID is required")
                    )

                    val product = ProductStorage.getById(id)
                    if (product != null) {
                        call.respond(ApiResponse(success = true, data = product))
                    } else {
                        call.respond(
                            HttpStatusCode.NotFound,
                            ErrorResponse(error = "Not Found", message = "Product with ID $id not found")
                        )
                    }
                }

                // POST create product
                post {
                    val request = call.receive<CreateProductRequest>()
                    val product = ProductStorage.create(request)

                    // Trigger webhook
                    WebhookService.triggerEvent("product.created", mapOf(
                        "id" to product.id,
                        "name" to product.name,
                        "category" to product.category
                    ))

                    call.respond(HttpStatusCode.Created, ApiResponse(success = true, data = product))
                }

                // PUT update product
                put("/{id}") {
                    val id = call.parameters["id"] ?: return@put call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorResponse(error = "Missing ID", message = "Product ID is required")
                    )

                    val request = call.receive<UpdateProductRequest>()
                    val updated = ProductStorage.update(id, request)

                    if (updated != null) {
                        // Trigger webhook
                        WebhookService.triggerEvent("product.updated", mapOf(
                            "id" to updated.id,
                            "name" to updated.name,
                            "category" to updated.category
                        ))

                        call.respond(ApiResponse(success = true, data = updated))
                    } else {
                        call.respond(
                            HttpStatusCode.NotFound,
                            ErrorResponse(error = "Not Found", message = "Product with ID $id not found")
                        )
                    }
                }

                // DELETE product
                delete("/{id}") {
                    val id = call.parameters["id"] ?: return@delete call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorResponse(error = "Missing ID", message = "Product ID is required")
                    )

                    val deleted = ProductStorage.delete(id)
                    if (deleted) {
                        // Trigger webhook
                        WebhookService.triggerEvent("product.deleted", mapOf("id" to id))

                        call.respond(ApiResponse(success = true, message = "Product deleted successfully"))
                    } else {
                        call.respond(
                            HttpStatusCode.NotFound,
                            ErrorResponse(error = "Not Found", message = "Product with ID $id not found")
                        )
                    }
                }
            }
        }
    }
}

package com.citrus.models

import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val category: String,
    val inStock: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
data class CreateProductRequest(
    val name: String,
    val description: String,
    val price: Double,
    val category: String,
    val inStock: Boolean = true
)

@Serializable
data class UpdateProductRequest(
    val name: String? = null,
    val description: String? = null,
    val price: Double? = null,
    val category: String? = null,
    val inStock: Boolean? = null
)

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val message: String? = null
)

@Serializable
data class ErrorResponse(
    val success: Boolean = false,
    val error: String,
    val message: String
)

@Serializable
data class WebhookSubscription(
    val id: String,
    val url: String,
    val events: List<String>,
    val secret: String,
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class CreateWebhookRequest(
    val url: String,
    val events: List<String>,
    val secret: String
)

@Serializable
data class WebhookEvent(
    val id: String,
    val event: String,
    val timestamp: Long,
    val data: Map<String, String>
)

@Serializable
data class ApiKey(
    val key: String,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val lastUsed: Long? = null,
    val active: Boolean = true
)

@Serializable
data class CreateApiKeyRequest(
    val name: String
)

@Serializable
data class TokenResponse(
    val accessToken: String,
    val tokenType: String = "Bearer",
    val expiresIn: Long
)

@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

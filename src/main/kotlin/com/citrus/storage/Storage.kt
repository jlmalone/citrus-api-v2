package com.citrus.storage

import com.citrus.models.*
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

object ProductStorage {
    private val products = ConcurrentHashMap<String, Product>()

    init {
        // Add sample data
        val sampleProducts = listOf(
            Product(
                id = UUID.randomUUID().toString(),
                name = "Orange Juice",
                description = "Fresh squeezed citrus juice",
                price = 4.99,
                category = "beverages"
            ),
            Product(
                id = UUID.randomUUID().toString(),
                name = "Lemon Tart",
                description = "Delicious lemon dessert",
                price = 6.99,
                category = "desserts"
            ),
            Product(
                id = UUID.randomUUID().toString(),
                name = "Lime Chips",
                description = "Tangy citrus flavored chips",
                price = 2.99,
                category = "snacks"
            )
        )
        sampleProducts.forEach { products[it.id] = it }
    }

    fun getAll(): List<Product> = products.values.toList()

    fun getById(id: String): Product? = products[id]

    fun create(request: CreateProductRequest): Product {
        val product = Product(
            id = UUID.randomUUID().toString(),
            name = request.name,
            description = request.description,
            price = request.price,
            category = request.category,
            inStock = request.inStock
        )
        products[product.id] = product
        return product
    }

    fun update(id: String, request: UpdateProductRequest): Product? {
        val existing = products[id] ?: return null
        val updated = existing.copy(
            name = request.name ?: existing.name,
            description = request.description ?: existing.description,
            price = request.price ?: existing.price,
            category = request.category ?: existing.category,
            inStock = request.inStock ?: existing.inStock,
            updatedAt = System.currentTimeMillis()
        )
        products[id] = updated
        return updated
    }

    fun delete(id: String): Boolean {
        return products.remove(id) != null
    }
}

object WebhookStorage {
    private val webhooks = ConcurrentHashMap<String, WebhookSubscription>()

    fun getAll(): List<WebhookSubscription> = webhooks.values.toList()

    fun getById(id: String): WebhookSubscription? = webhooks[id]

    fun create(request: CreateWebhookRequest): WebhookSubscription {
        val webhook = WebhookSubscription(
            id = UUID.randomUUID().toString(),
            url = request.url,
            events = request.events,
            secret = request.secret
        )
        webhooks[webhook.id] = webhook
        return webhook
    }

    fun delete(id: String): Boolean {
        return webhooks.remove(id) != null
    }
}

object ApiKeyStorage {
    private val apiKeys = ConcurrentHashMap<String, ApiKey>()

    init {
        // Create a default API key for testing
        val defaultKey = ApiKey(
            key = "citrus_" + UUID.randomUUID().toString().replace("-", ""),
            name = "Default Test Key"
        )
        apiKeys[defaultKey.key] = defaultKey
        println("Default API Key created: ${defaultKey.key}")
    }

    fun getAll(): List<ApiKey> = apiKeys.values.toList()

    fun getByKey(key: String): ApiKey? = apiKeys[key]

    fun create(request: CreateApiKeyRequest): ApiKey {
        val apiKey = ApiKey(
            key = "citrus_" + UUID.randomUUID().toString().replace("-", ""),
            name = request.name
        )
        apiKeys[apiKey.key] = apiKey
        return apiKey
    }

    fun updateLastUsed(key: String) {
        apiKeys[key]?.let {
            apiKeys[key] = it.copy(lastUsed = System.currentTimeMillis())
        }
    }

    fun delete(key: String): Boolean {
        return apiKeys.remove(key) != null
    }
}

object UserStorage {
    private val users = ConcurrentHashMap<String, String>()

    init {
        // Default test user
        users["admin"] = "admin123"
        users["demo"] = "demo123"
    }

    fun authenticate(username: String, password: String): Boolean {
        return users[username] == password
    }

    fun userExists(username: String): Boolean {
        return users.containsKey(username)
    }
}

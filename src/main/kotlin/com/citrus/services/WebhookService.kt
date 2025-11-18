package com.citrus.services

import com.citrus.models.WebhookEvent
import com.citrus.storage.WebhookStorage
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.request.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.http.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.util.UUID

object WebhookService {
    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
            })
        }
    }

    fun triggerEvent(eventType: String, data: Map<String, String>) {
        val webhooks = WebhookStorage.getAll()
            .filter { it.active && it.events.contains(eventType) }

        val event = WebhookEvent(
            id = UUID.randomUUID().toString(),
            event = eventType,
            timestamp = System.currentTimeMillis(),
            data = data
        )

        webhooks.forEach { webhook ->
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    client.post(webhook.url) {
                        contentType(ContentType.Application.Json)
                        header("X-Webhook-Secret", webhook.secret)
                        header("X-Webhook-Event", eventType)
                        setBody(event)
                    }
                    println("Webhook sent to ${webhook.url} for event $eventType")
                } catch (e: Exception) {
                    println("Failed to send webhook to ${webhook.url}: ${e.message}")
                }
            }
        }
    }
}

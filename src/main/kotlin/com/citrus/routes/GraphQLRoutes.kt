package com.citrus.routes

import com.citrus.graphql.ProductMutation
import com.citrus.graphql.ProductQuery
import com.expediagroup.graphql.generator.SchemaGeneratorConfig
import com.expediagroup.graphql.generator.TopLevelObject
import com.expediagroup.graphql.generator.toSchema
import graphql.ExecutionInput
import graphql.GraphQL
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

@Serializable
data class GraphQLRequest(
    val query: String,
    val operationName: String? = null,
    val variables: JsonObject? = null
)

fun Route.graphQLRoutes() {
    val config = SchemaGeneratorConfig(
        supportedPackages = listOf("com.citrus")
    )

    val schema = toSchema(
        config = config,
        queries = listOf(TopLevelObject(ProductQuery())),
        mutations = listOf(TopLevelObject(ProductMutation()))
    )

    val graphQL = GraphQL.newGraphQL(schema).build()

    route("/api/v2/graphql") {
        authenticate("auth-jwt", "auth-api-key", optional = false) {
            post {
                val request = call.receive<GraphQLRequest>()

                val executionInput = ExecutionInput.newExecutionInput()
                    .query(request.query)
                    .operationName(request.operationName)
                    .variables(request.variables?.toMap() ?: emptyMap())
                    .build()

                val result = graphQL.execute(executionInput)
                val response = buildJsonObject {
                    if (result.errors.isEmpty()) {
                        put("data", Json.parseToJsonElement(Json.encodeToString(
                            kotlinx.serialization.json.JsonElement.serializer(),
                            Json.parseToJsonElement(Json.encodeToString(
                                kotlinx.serialization.serialization.serializer(result.getData<Any>()::class.java),
                                result.getData()
                            ))
                        )))
                    } else {
                        putJsonArray("errors") {
                            result.errors.forEach { error ->
                                addJsonObject {
                                    put("message", error.message)
                                }
                            }
                        }
                    }
                }

                call.respond(HttpStatusCode.OK, response)
            }

            get {
                call.respondText(
                    """
                    GraphQL endpoint is active. Use POST requests with the following format:
                    {
                      "query": "{ products { id name price } }",
                      "variables": {}
                    }

                    Available queries:
                    - products: List[Product]
                    - product(id: String): Product
                    - productsByCategory(category: String): List[Product]

                    Available mutations:
                    - createProduct(input: CreateProductInput): Product
                    - updateProduct(id: String, input: UpdateProductInput): Product
                    - deleteProduct(id: String): Boolean
                    """.trimIndent(),
                    ContentType.Text.Plain
                )
            }
        }
    }
}

private fun JsonObject.toMap(): Map<String, Any> {
    return this.mapValues { (_, value) ->
        when (value) {
            is JsonPrimitive -> value.content
            is JsonObject -> value.toMap()
            is JsonArray -> value.map { it.toString() }
            else -> value.toString()
        }
    }
}

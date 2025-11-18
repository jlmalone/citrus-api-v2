package com.citrus.plugins

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.citrus.storage.ApiKeyStorage
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*

fun Application.configureSecurity() {
    val secret = environment.config.property("jwt.secret").getString()
    val issuer = environment.config.property("jwt.issuer").getString()
    val audience = environment.config.property("jwt.audience").getString()
    val myRealm = environment.config.property("jwt.realm").getString()

    install(Authentication) {
        // JWT Authentication
        jwt("auth-jwt") {
            realm = myRealm
            verifier(
                JWT
                    .require(Algorithm.HMAC256(secret))
                    .withAudience(audience)
                    .withIssuer(issuer)
                    .build()
            )
            validate { credential ->
                if (credential.payload.getClaim("username").asString() != "") {
                    JWTPrincipal(credential.payload)
                } else {
                    null
                }
            }
            challenge { _, _ ->
                call.respond(HttpStatusCode.Unauthorized, "Token is not valid or has expired")
            }
        }

        // API Key Authentication
        bearer("auth-api-key") {
            authenticate { tokenCredential ->
                val apiKey = ApiKeyStorage.getByKey(tokenCredential.token)
                if (apiKey != null && apiKey.active) {
                    ApiKeyStorage.updateLastUsed(tokenCredential.token)
                    UserIdPrincipal(apiKey.name)
                } else {
                    null
                }
            }
            challenge {
                call.respond(HttpStatusCode.Unauthorized, "Invalid or inactive API key")
            }
        }
    }
}

fun generateToken(username: String, config: ApplicationConfig): String {
    val secret = config.property("jwt.secret").getString()
    val issuer = config.property("jwt.issuer").getString()
    val audience = config.property("jwt.audience").getString()
    val expirationTime = System.currentTimeMillis() + 3600000 // 1 hour

    return JWT.create()
        .withAudience(audience)
        .withIssuer(issuer)
        .withClaim("username", username)
        .withExpiresAt(java.util.Date(expirationTime))
        .sign(Algorithm.HMAC256(secret))
}

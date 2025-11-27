package com.example.template.app.plugins

import aws.smithy.kotlin.runtime.InternalApi
import aws.smithy.kotlin.runtime.util.type
import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.interfaces.Payload
import com.example.template.shared.authentication.domain.entities.UserSession
import com.example.template.shared.user.domain.entities.Entitlement
import com.example.template.shared.user.domain.entities.Role
import com.example.template.settings.domain.entities.JwtConfig // New import for JwtConfig
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.jwt.jwt
import org.koin.ktor.ext.inject
import java.util.ArrayList

@OptIn(InternalApi::class)
fun Application.authenticationPlugin(jwtConfig: JwtConfig) { // Modified function signature

    install(Authentication) {
        jwt(
            name = "auth-jwt"
        ) {
            realm = "Access to authentication"
            verifier(
                JWT.require(Algorithm.HMAC256(jwtConfig.secret)) // Use jwtConfig.secret
                    .build()
            )
            validate { credential ->
                try {
                    val payload: Payload = credential.payload

                    // "sub" claim is mandatory for a valid principal
                    val userId = payload.subject ?: return@validate null

                    val email = payload.getClaim("email").asString()
                    val userMetadata = payload.getClaim("user_metadata").asMap()
                    val appMetadata = payload.getClaim("app_metadata").asMap()

                    val fullName: String? = (userMetadata["full_name"] ?: null) as String?

                    val roleStrings = (appMetadata["roles"] as? ArrayList<String> ?: arrayListOf()).toList()
                    val roleEnums = roleStrings.mapNotNull { roleString ->
                        try {
                            Role.valueOf(roleString.uppercase())
                        } catch (e: IllegalArgumentException) {
                            null // Ignore invalid roles
                        }
                    }

                    val entitlementStrings = (appMetadata["entitlements"] as? ArrayList<String> ?: arrayListOf()).toList()
                    val entitlementEnums = entitlementStrings.mapNotNull { entitlementString ->
                        try {
                            Entitlement.valueOf(entitlementString.uppercase())
                        } catch (e: IllegalArgumentException) {
                            null // Ignore invalid entitlements
                        }
                    }

                    val avatarUrl = userMetadata["avatar_url"] as String?
                    val picture = userMetadata["picture"] as String?
                    val provider = appMetadata["provider"] as String
                    val emailVerified = userMetadata["email_verified"].toString().toBoolean()


                    // Log the claims for debugging as in the original code
                    println("\n\n===================================================================")
                    println("   - ID (sub): $userId")
                    println("   - Email: $email")
                    println("   - Name (full_name/name): $fullName")
                    println("   - Roles: ${roleEnums.map { it.name }}")
                    println("   - Entitlements: ${entitlementEnums.map { it.name }}")
                    println("   - Avatar URL: $avatarUrl")
                    println("   - Email Verified: $emailVerified")
                    println("   - Picture: $picture")
                    println("   - Provider ID: $provider")
                    println("===================================================================\n\n")

                    // A user must have an ID, email, and a name to be a valid principal.
                    if (email == null || fullName == null) {
                        println("❌ JWT VALIDATION FAILED: email or full_name claim is missing.")
                        return@validate null
                    }


                    // Acessivel no router atraves do call.principal<UserSession>()
                    UserSession(
                        id = userId,
                        email = email,
                        name = fullName,
                        roles = roleEnums,
                        entitlements = entitlementEnums,
                        emailVerified = emailVerified,
                        avatarUrl = avatarUrl,
                        picture = picture,
                        provider = provider,
                    )
                } catch (e: Exception) {
                    println("❌ JWT VALIDATION ERROR: ${e.message}")
                    null
                }
            }
        }
    }
}

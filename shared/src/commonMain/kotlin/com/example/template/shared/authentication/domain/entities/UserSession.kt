package com.example.template.shared.authentication.domain.entities

import com.example.template.shared.user.domain.entities.Entitlement
import com.example.template.shared.user.domain.entities.Role

data class UserSession (
    val id: String,
    val email: String,
    val name: String? = null,
    val roles: List<Role> = listOf(),
    val entitlements: List<Entitlement> = listOf(),
    val emailVerified: Boolean,
    val avatarUrl: String? = null,
    val picture: String? = null,
    val provider: String
)
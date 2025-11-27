package com.example.template.authentication.domain.entities

data class EmailSignInData(
    val fullName: String? = null,
    val email: String,
    val password: String,
)
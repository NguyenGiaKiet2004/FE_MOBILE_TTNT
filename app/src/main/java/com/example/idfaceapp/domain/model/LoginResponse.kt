// File: domain/model/LoginResponse.kt
package com.example.idfaceapp.domain.model

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val token: String? = null,
    val user: User? = null
)

data class User(
    val id: String,
    val email: String,
    val name: String
)
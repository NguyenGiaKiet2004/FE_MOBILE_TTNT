// File: domain/model/RegisterRequest.kt
package com.example.idfaceapp.domain.model

data class RegisterRequest(
    val idStaff: String,
    val username: String,
    val email: String,
    val phone: String,
    val password: String,
    val diaChi: String,
    val imageBase64: String? = null
)

data class RegisterResponse(
    val success: Boolean,
    val message: String,
    val user: User? = null
)
// File: data/repository/AuthRepository.kt
package com.example.idfaceapp.data.repository

import com.example.idfaceapp.domain.model.LoginRequest
import com.example.idfaceapp.domain.model.LoginResponse
import com.example.idfaceapp.domain.serviceInterface.ApiService

class AuthRepository(
    private val apiService: ApiService
) {
    suspend fun login(loginRequest: LoginRequest): Result<LoginResponse> {
        return apiService.login(loginRequest)
    }
}
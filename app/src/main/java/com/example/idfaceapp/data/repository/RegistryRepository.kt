// File: data/repository/RegisterRepository.kt
package com.example.idfaceapp.data.repository

import com.example.idfaceapp.data.source.api.MockRegisterApiService
import com.example.idfaceapp.domain.model.RegisterRequest
import com.example.idfaceapp.domain.model.RegisterResponse

class RegisterRepository(
    private val apiService: MockRegisterApiService
) {
    suspend fun register(registerRequest: RegisterRequest): Result<RegisterResponse> {
        return apiService.register(registerRequest)
    }
}
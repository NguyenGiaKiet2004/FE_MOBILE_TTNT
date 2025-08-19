// File: domain/serviceInterface/ApiService.kt
package com.example.idfaceapp.domain.serviceInterface

import com.example.idfaceapp.domain.model.LoginRequest
import com.example.idfaceapp.domain.model.LoginResponse

interface ApiService {
    suspend fun login(loginRequest: LoginRequest): Result<LoginResponse>
}
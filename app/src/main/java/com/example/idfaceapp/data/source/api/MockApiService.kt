// File: data/source/api/MockApiService.kt
package com.example.idfaceapp.data.source.api

import com.example.idfaceapp.domain.model.LoginRequest
import com.example.idfaceapp.domain.model.LoginResponse
import com.example.idfaceapp.domain.model.User
import com.example.idfaceapp.domain.serviceInterface.ApiService
import kotlinx.coroutines.delay

class MockApiService : ApiService {

    private val mockUsers = listOf(
        User(id = "1", email = "admin@example.com", name = "Admin User"),
        User(id = "2", email = "user@example.com", name = "Regular User"),
        User(id = "3", email = "test@example.com", name = "Test User")
    )

    override suspend fun login(loginRequest: LoginRequest): Result<LoginResponse> {
        return try {
            // Mô phỏng network delay
            delay(2000)

            // Kiểm tra thông tin đăng nhập
            val user = mockUsers.find { it.email == loginRequest.email }

            when {
                user != null && loginRequest.password == "123456" -> {
                    Result.success(
                        LoginResponse(
                            success = true,
                            message = "Đăng nhập thành công",
                            token = "mock_token_${user.id}",
                            user = user
                        )
                    )
                }
                user != null -> {
                    Result.success(
                        LoginResponse(
                            success = false,
                            message = "Mật khẩu không chính xác"
                        )
                    )
                }
                else -> {
                    Result.success(
                        LoginResponse(
                            success = false,
                            message = "Email không tồn tại"
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
// File: data/source/api/MockRegisterApiService.kt
package com.example.idfaceapp.data.source.api

import com.example.idfaceapp.domain.model.RegisterRequest
import com.example.idfaceapp.domain.model.RegisterResponse
import com.example.idfaceapp.domain.model.User
import kotlinx.coroutines.delay

class MockRegisterApiService {

    suspend fun register(registerRequest: RegisterRequest): Result<RegisterResponse> {
        return try {
            // Mô phỏng network delay
            delay(3000)

            // Kiểm tra thông tin đăng ký
            when {
                registerRequest.email.isEmpty() -> {
                    Result.success(
                        RegisterResponse(
                            success = false,
                            message = "Email không được để trống"
                        )
                    )
                }
                registerRequest.username.isEmpty() -> {
                    Result.success(
                        RegisterResponse(
                            success = false,
                            message = "Tên người dùng không được để trống"
                        )
                    )
                }
                registerRequest.password.length < 6 -> {
                    Result.success(
                        RegisterResponse(
                            success = false,
                            message = "Mật khẩu phải có ít nhất 6 ký tự"
                        )
                    )
                }
                registerRequest.imageBase64.isNullOrEmpty() -> {
                    Result.success(
                        RegisterResponse(
                            success = false,
                            message = "Vui lòng chụp ảnh để hoàn tất đăng ký"
                        )
                    )
                }
                registerRequest.email == "existing@example.com" -> {
                    Result.success(
                        RegisterResponse(
                            success = false,
                            message = "Email này đã được sử dụng"
                        )
                    )
                }
                else -> {
                    // Đăng ký thành công
                    val newUser = User(
                        id = generateUserId(),
                        email = registerRequest.email,
                        name = registerRequest.username
                    )
                    Result.success(
                        RegisterResponse(
                            success = true,
                            message = "Đăng ký thành công! Bạn có thể đăng nhập ngay bây giờ.",
                            user = newUser
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun generateUserId(): String {
        return "user_${System.currentTimeMillis()}"
    }
}
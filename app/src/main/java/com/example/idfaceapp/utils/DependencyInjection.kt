// File: utils/DependencyInjection.kt (Updated)
package com.example.idfaceapp.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.idfaceapp.data.repository.AuthRepository
import com.example.idfaceapp.data.repository.RegisterRepository
import com.example.idfaceapp.data.source.api.MockApiService
import com.example.idfaceapp.data.source.api.MockRegisterApiService
import com.example.idfaceapp.presentation.viewmodels.AuthViewModel
import com.example.idfaceapp.presentation.viewmodels.RegisterViewModel

object DependencyInjection {

    // API Services
    private val mockApiService = MockApiService()
    private val mockRegisterApiService = MockRegisterApiService()

    // Repositories
    private val authRepository = AuthRepository(mockApiService)
    private val registerRepository = RegisterRepository(mockRegisterApiService)

    fun provideAuthViewModelFactory(): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                    return AuthViewModel(authRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }

    fun provideRegisterViewModelFactory(): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(RegisterViewModel::class.java)) {
                    return RegisterViewModel(registerRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }
}
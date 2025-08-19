// File: presentation/viewmodels/AuthViewModel.kt
package com.example.idfaceapp.presentation.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.idfaceapp.data.repository.AuthRepository
import com.example.idfaceapp.domain.model.LoginRequest
import com.example.idfaceapp.domain.model.User
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginStatus = MutableLiveData<Boolean>()
    val loginStatus: LiveData<Boolean> = _loginStatus

    private val _loginMessage = MutableLiveData<String>()
    val loginMessage: LiveData<String> = _loginMessage

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _currentUser = MutableLiveData<User?>()
    val currentUser: LiveData<User?> = _currentUser

    private val _authToken = MutableLiveData<String?>()
    val authToken: LiveData<String?> = _authToken

    fun loginUser(loginRequest: LoginRequest) {
        viewModelScope.launch {
            _isLoading.value = true

            try {
                val result = authRepository.login(loginRequest)

                result.onSuccess { response ->
                    _loginStatus.value = response.success
                    _loginMessage.value = response.message

                    if (response.success) {
                        _currentUser.value = response.user
                        _authToken.value = response.token
                    } else {
                        _currentUser.value = null
                        _authToken.value = null
                    }
                }.onFailure { exception ->
                    _loginStatus.value = false
                    _loginMessage.value = "Lỗi kết nối: ${exception.message}"
                    _currentUser.value = null
                    _authToken.value = null
                }
            } catch (e: Exception) {
                _loginStatus.value = false
                _loginMessage.value = "Có lỗi xảy ra: ${e.message}"
                _currentUser.value = null
                _authToken.value = null
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearAuthState() {
        _loginStatus.value = false
        _loginMessage.value = ""
        _currentUser.value = null
        _authToken.value = null
    }

    fun logout() {
        clearAuthState()
    }
}
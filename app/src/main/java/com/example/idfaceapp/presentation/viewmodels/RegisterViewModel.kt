// File: presentation/viewmodels/RegisterViewModel.kt
package com.example.idfaceapp.presentation.viewmodels

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.idfaceapp.data.repository.RegisterRepository
import com.example.idfaceapp.domain.model.RegisterRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

class RegisterViewModel(
    private val registerRepository: RegisterRepository
) : ViewModel() {

    // Register form data
    private val _registerFormData = mutableStateOf(RegisterFormData())
    val registerFormData: State<RegisterFormData> = _registerFormData

    // Photo capture states
    private val _showCamera = mutableStateOf(false)
    val showCamera: State<Boolean> = _showCamera

    private val _isProcessing = mutableStateOf(false)
    val isProcessing: State<Boolean> = _isProcessing

    private val _cameraPermissionGranted = mutableStateOf(false)
    val cameraPermissionGranted: State<Boolean> = _cameraPermissionGranted

    private val _waitingForPermission = mutableStateOf(true)
    val waitingForPermission: State<Boolean> = _waitingForPermission

    private val _selectedImageUri = mutableStateOf<Uri?>(null)
    val selectedImageUri: State<Uri?> = _selectedImageUri

    private val _capturedImageBase64 = mutableStateOf<String?>(null)
    val capturedImageBase64: State<String?> = _capturedImageBase64

    // Register status
    private val _registerStatus = MutableLiveData<RegisterResult?>()
    val registerStatus: LiveData<RegisterResult?> = _registerStatus

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    // Update form data
    fun updateFormData(formData: RegisterFormData) {
        _registerFormData.value = formData
    }

    // Photo functions
    fun startCamera() {
        _waitingForPermission.value = true
        _showCamera.value = true
    }

    fun onCameraPermissionResult(isGranted: Boolean) {
        _waitingForPermission.value = false
        if (isGranted) {
            _cameraPermissionGranted.value = true
        } else {
            showErrorMessage("Quyền camera bị từ chối.")
            closeCamera()
        }
    }

    fun onImageCaptured(base64Image: String) {
        _capturedImageBase64.value = base64Image
        _selectedImageUri.value = null
        closeCamera()
    }

    fun selectImageFromGallery(uri: Uri?) {
        _selectedImageUri.value = uri
        _capturedImageBase64.value = null
    }

    fun closeCamera() {
        _showCamera.value = false
    }

    fun showErrorMessage(message: String) {
        _errorMessage.value = message
        viewModelScope.launch {
            delay(3000)
            _errorMessage.value = ""
        }
    }

    // Convert URI to Base64
    fun uriToBase64(context: android.content.Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes()
            inputStream?.close()
            bytes?.let { Base64.encodeToString(it, Base64.DEFAULT) }
        } catch (e: Exception) {
            Log.e("RegisterViewModel", "Failed to convert URI to Base64", e)
            null
        }
    }

    // Validate form data
    private fun validateFormData(formData: RegisterFormData, imageBase64: String?): String? {
        return when {
            formData.idStaff.isBlank() -> "Vui lòng nhập mã nhân viên"
            formData.username.isBlank() -> "Vui lòng nhập tên người dùng"
            formData.email.isBlank() -> "Vui lòng nhập email"
            formData.phone.isBlank() -> "Vui lòng nhập số điện thoại"
            formData.password.isBlank() -> "Vui lòng nhập mật khẩu"
            formData.password != formData.confirmPassword -> "Mật khẩu xác nhận không khớp"
            formData.password.length < 6 -> "Mật khẩu phải có ít nhất 6 ký tự"
            formData.diaChi.isBlank() -> "Vui lòng nhập địa chỉ"
            imageBase64.isNullOrBlank() -> "Vui lòng chọn hoặc chụp ảnh"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(formData.email).matches() -> "Email không hợp lệ"
            formData.phone.length < 10 -> "Số điện thoại phải có ít nhất 10 số"
            else -> null
        }
    }

    // Register user
    fun registerUser(context: android.content.Context, confirmPassword: String) {
        val formData = _registerFormData.value

        // Get image base64
        val imageBase64 = _capturedImageBase64.value ?: _selectedImageUri.value?.let { uri ->
            uriToBase64(context, uri)
        }

        // Create updated form data with confirm password
        val updatedFormData = formData.copy(confirmPassword = confirmPassword)

        // Validate data
        val validationError = validateFormData(updatedFormData, imageBase64)
        if (validationError != null) {
            _errorMessage.value = validationError
            return
        }

        // Create register request
        val registerRequest = RegisterRequest(
            idStaff = formData.idStaff,
            username = formData.username,
            email = formData.email,
            phone = formData.phone,
            password = formData.password,
            diaChi = formData.diaChi,
            imageBase64 = imageBase64
        )

        // Send register request
        viewModelScope.launch {
            _isProcessing.value = true

            try {
                val result = registerRepository.register(registerRequest)

                result.onSuccess { response ->
                    _registerStatus.value = RegisterResult(
                        success = response.success,
                        message = response.message,
                        user = response.user
                    )
                }.onFailure { exception ->
                    _registerStatus.value = RegisterResult(
                        success = false,
                        message = "Lỗi kết nối: ${exception.message}",
                        user = null
                    )
                }
            } catch (e: Exception) {
                _registerStatus.value = RegisterResult(
                    success = false,
                    message = "Có lỗi xảy ra: ${e.message}",
                    user = null
                )
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun clearRegisterStatus() {
        _registerStatus.value = null
        _errorMessage.value = ""
    }

    fun resetForm() {
        _registerFormData.value = RegisterFormData()
        _selectedImageUri.value = null
        _capturedImageBase64.value = null
        clearRegisterStatus()
    }
}

data class RegisterFormData(
    val idStaff: String = "",
    val username: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val diaChi: String = ""
)

data class RegisterResult(
    val success: Boolean,
    val message: String,
    val user: com.example.idfaceapp.domain.model.User?
)
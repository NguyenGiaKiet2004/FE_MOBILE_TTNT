// File: presentation/screens/RegisterScreen.kt (Updated)
package com.example.idfaceapp.presentation.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.idfaceapp.R
import com.example.idfaceapp.presentation.viewmodels.RegisterFormData
import com.example.idfaceapp.presentation.viewmodels.RegisterViewModel
import com.example.idfaceapp.utils.DependencyInjection

@Composable
fun RegisterScreen(navController: NavController) {
    val context = LocalContext.current
    val registerViewModel: RegisterViewModel = viewModel(factory = DependencyInjection.provideRegisterViewModelFactory())
    val colorScheme = MaterialTheme.colorScheme

    var idStaff by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var diaChi by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color(0xFFEFEFF0))
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo",
            modifier = Modifier.size(150.dp)
        )
        Text(
            text = stringResource(id = R.string.register),
            fontSize = 16.sp,
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(20.dp),
            textAlign = TextAlign.Center
        )

        // ID Staff
        OutlinedTextField(
            value = idStaff,
            onValueChange = { idStaff = it },
            label = { Text(stringResource(id = R.string.idStaff), color = Color.Black) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

        // Username
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text(stringResource(id = R.string.username), color = Color.Black) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

        // Email
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(id = R.string.Email), color = Color.Black) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

        // Phone
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text(stringResource(id = R.string.phone), color = Color.Black) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

        // Password
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(id = R.string.passowrd), color = Color.Black) },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = Color.Black
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

        // Confirm Password
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text(stringResource(id = R.string.comfirm_passowrd), color = Color.Black) },
            singleLine = true,
            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                    Icon(
                        imageVector = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = Color.Black
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

        // Dia chi
        OutlinedTextField(
            value = diaChi,
            onValueChange = { diaChi = it },
            label = { Text(stringResource(id = R.string.diaChi), color = Color.Black) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

        Button(
            onClick = {
                // Kiểm tra validation cơ bản trước khi chuyển màn hình
                when {
                    idStaff.isBlank() -> {
                        Toast.makeText(context, "Vui lòng nhập mã nhân viên", Toast.LENGTH_SHORT).show()
                    }
                    username.isBlank() -> {
                        Toast.makeText(context, "Vui lòng nhập tên người dùng", Toast.LENGTH_SHORT).show()
                    }
                    email.isBlank() -> {
                        Toast.makeText(context, "Vui lòng nhập email", Toast.LENGTH_SHORT).show()
                    }
                    phone.isBlank() -> {
                        Toast.makeText(context, "Vui lòng nhập số điện thoại", Toast.LENGTH_SHORT).show()
                    }
                    password.isBlank() -> {
                        Toast.makeText(context, "Vui lòng nhập mật khẩu", Toast.LENGTH_SHORT).show()
                    }
                    confirmPassword.isBlank() -> {
                        Toast.makeText(context, "Vui lòng xác nhận mật khẩu", Toast.LENGTH_SHORT).show()
                    }
                    password != confirmPassword -> {
                        Toast.makeText(context, "Mật khẩu xác nhận không khớp", Toast.LENGTH_SHORT).show()
                    }
                    diaChi.isBlank() -> {
                        Toast.makeText(context, "Vui lòng nhập địa chỉ", Toast.LENGTH_SHORT).show()
                    }
                    else -> {
                        // Lưu dữ liệu vào ViewModel
                        val formData = RegisterFormData(
                            idStaff = idStaff,
                            username = username,
                            email = email,
                            phone = phone,
                            password = password,
                            confirmPassword = confirmPassword,
                            diaChi = diaChi
                        )
                        registerViewModel.updateFormData(formData)

                        // Chuyển sang màn hình chụp ảnh
                        navController.navigate("PhotoInput")
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF18191A),
                contentColor = colorScheme.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .height(50.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = stringResource(id = R.string.Continue),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(25.dp))

        // Already have account? Login
        Row(
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(id = R.string.dont_have_account),
                fontSize = 16.sp,
                color = Color.Black
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(id = R.string.login),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.clickable {
                    navController.navigate("login") {
                        popUpTo("register") { inclusive = true }
                    }
                }
            )
        }
    }
}

/*// File: presentation/screens/RegisterScreen.kt
package com.example.idfaceapp.presentation.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.idfaceapp.R
import com.example.idfaceapp.presentation.viewmodels.RegisterFormData
import com.example.idfaceapp.presentation.viewmodels.RegisterViewModel
import com.example.idfaceapp.utils.DependencyInjection

@Composable
fun RegisterScreen(
    navController: NavController,
    // QUAN TRỌNG: Sử dụng cùng một instance ViewModel
    viewModel: RegisterViewModel = viewModel(factory = DependencyInjection.provideRegisterViewModelFactory())
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    var idStaff by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var diaChi by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color(0xFFEFEFF0))
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo",
            modifier = Modifier.size(150.dp)
        )
        Text(
            text = stringResource(id = R.string.register),
            fontSize = 16.sp,
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(20.dp),
            textAlign = TextAlign.Center
        )

        // ID Staff
        OutlinedTextField(
            value = idStaff,
            onValueChange = { idStaff = it },
            label = { Text(stringResource(id = R.string.idStaff), color = Color.Black) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

        // Username
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text(stringResource(id = R.string.username), color = Color.Black) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

        // Email
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(id = R.string.Email), color = Color.Black) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

        // Phone
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text(stringResource(id = R.string.phone), color = Color.Black) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

        // Password
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(id = R.string.passowrd), color = Color.Black) },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = Color.Black
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

        // Confirm Password
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text(stringResource(id = R.string.comfirm_passowrd), color = Color.Black) },
            singleLine = true,
            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                    Icon(
                        imageVector = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = Color.Black
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

        // Dia chi
        OutlinedTextField(
            value = diaChi,
            onValueChange = { diaChi = it },
            label = { Text(stringResource(id = R.string.diaChi), color = Color.Black) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

        Button(
            onClick = {
                // Kiểm tra validation cơ bản trước khi chuyển màn hình
                when {
                    idStaff.isBlank() -> {
                        Toast.makeText(context, "Vui lòng nhập mã nhân viên", Toast.LENGTH_SHORT).show()
                    }
                    username.isBlank() -> {
                        Toast.makeText(context, "Vui lòng nhập tên người dùng", Toast.LENGTH_SHORT).show()
                    }
                    email.isBlank() -> {
                        Toast.makeText(context, "Vui lòng nhập email", Toast.LENGTH_SHORT).show()
                    }
                    phone.isBlank() -> {
                        Toast.makeText(context, "Vui lòng nhập số điện thoại", Toast.LENGTH_SHORT).show()
                    }
                    password.isBlank() -> {
                        Toast.makeText(context, "Vui lòng nhập mật khẩu", Toast.LENGTH_SHORT).show()
                    }
                    confirmPassword.isBlank() -> {
                        Toast.makeText(context, "Vui lòng xác nhận mật khẩu", Toast.LENGTH_SHORT).show()
                    }
                    password != confirmPassword -> {
                        Toast.makeText(context, "Mật khẩu xác nhận không khớp", Toast.LENGTH_SHORT).show()
                    }
                    diaChi.isBlank() -> {
                        Toast.makeText(context, "Vui lòng nhập địa chỉ", Toast.LENGTH_SHORT).show()
                    }
                    else -> {
                        // QUAN TRỌNG: Lưu dữ liệu vào ViewModel trước khi navigate
                        val formData = RegisterFormData(
                            idStaff = idStaff,
                            username = username,
                            email = email,
                            phone = phone,
                            password = password,
                            confirmPassword = confirmPassword,
                            diaChi = diaChi
                        )
                        viewModel.updateFormData(formData)

                        // Chuyển sang màn hình chụp ảnh
                        navController.navigate("PhotoInput")
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF18191A),
                contentColor = colorScheme.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .height(50.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = stringResource(id = R.string.Continue),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(25.dp))

        // Already have account? Login
        Row(
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(id = R.string.dont_have_account),
                fontSize = 16.sp,
                color = Color.Black
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(id = R.string.login),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.clickable {
                    navController.navigate("login") {
                        popUpTo("register") { inclusive = true }
                    }
                }
            )
        }
    }
}*/
/*
package com.example.idfaceapp.presentation.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.idfaceapp.R

@Composable
fun RegisterScreen(navController: NavController) {
    val context = LocalContext.current
    */
/*val authViewModel: AuthViewModel = viewModel()
    val registerStatus by authViewModel.registerStatus.observeAsState()*//*


    val colorScheme = MaterialTheme.colorScheme
    var isLoading by remember { mutableStateOf(false) }


    var idStaff by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var diaChi by remember { mutableStateOf("")}

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color(0xFFEFEFF0))
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo",
            modifier = Modifier.size(150.dp)
        )
Text(
            text = stringResource(id = R.string.register),
            fontSize = 16.sp,
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(20.dp),
            textAlign = TextAlign.Center
        )


        // ID Staff
        OutlinedTextField(
            value = idStaff,
            onValueChange = { idStaff = it },
            label = { Text(stringResource(id = R.string.idStaff), color = Color.Black) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )
        

        // Username
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text(stringResource(id = R.string.username), color = Color.Black) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )


        // Email
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(id = R.string.Email), color = Color.Black) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )


        
        // Username
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text(stringResource(id = R.string.phone), color = Color.Black) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )
        
        
        // Password
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(id = R.string.passowrd), color = Color.Black) },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = Color.Black
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )


        // Confirm Password
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text(stringResource(id = R.string.comfirm_passowrd), color = Color.Black) },
            singleLine = true,
            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                    Icon(
                        imageVector = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = Color.Black
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

        // Dia chi
        OutlinedTextField(
            value = diaChi,
            onValueChange = { diaChi = it },
            label = { Text(stringResource(id = R.string.diaChi), color = Color.Black) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

*/
/*        // Register Button
        if (isLoading) {
            androidx.compose.material3.CircularProgressIndicator(
                color = colorScheme.primary,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
        else Button(
            onClick = {
                isLoading = true
                val request = RegisterRequest(
                    username = username,
                    email = email,
                    password = password,
                    role_id = 2
                )
                authViewModel.register(request)
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF18191A),
                contentColor = colorScheme.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .height(50.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = stringResource(id = R.string.Continue),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Khi đăng ký thành công → quay về login
        LaunchedEffect(registerStatus) {
            registerStatus?.let { response ->
                isLoading = false
                if (response.success) {
                    Toast.makeText(context, "Đăng ký thành công", Toast.LENGTH_SHORT).show()
                    navController.navigate("login") {
                        popUpTo("register") { inclusive = true }
                    }
                } else {
                    Toast.makeText(context, "Đăng ký thất bại", Toast.LENGTH_SHORT).show()
                }
            }
        }
        *//*



        Button(
            onClick = {
                navController.navigate("PhotoInput")
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF18191A),
                contentColor = colorScheme.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .height(50.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = stringResource(id = R.string.Continue),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(25.dp))

        // Already have account? Login
        Row(
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(id = R.string.dont_have_account),
                fontSize = 16.sp,
                color = Color.Black
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(id = R.string.login),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.clickable {
                    navController.navigate("login") {
                        popUpTo("register") { inclusive = true }
                    }
                }
            )
        }



    }
}
*/

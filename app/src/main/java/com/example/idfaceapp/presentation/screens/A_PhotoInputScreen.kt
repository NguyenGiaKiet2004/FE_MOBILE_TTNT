// File: presentation/screens/PhotoInputScreen.kt (Updated)
package com.example.idfaceapp.presentation.screens

import android.Manifest
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.idfaceapp.presentation.viewmodels.RegisterViewModel
import com.example.idfaceapp.utils.DependencyInjection
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.compose.runtime.LaunchedEffect
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.Executor
import android.graphics.*
import android.content.ContentValues
import android.os.Build
import android.provider.MediaStore
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PhotoInputScreen(
    navController: NavController,
    viewModel: RegisterViewModel = viewModel(factory = DependencyInjection.provideRegisterViewModelFactory())
) {
    val context = LocalContext.current

    // Observe ViewModel states
    val registerFormData by viewModel.registerFormData
    val isProcessing by viewModel.isProcessing
    val registerStatus by viewModel.registerStatus.observeAsState()
    val errorMessage by viewModel.errorMessage.observeAsState()
    val selectedImageUri by viewModel.selectedImageUri
    val capturedImageBase64 by viewModel.capturedImageBase64
    val showCamera by viewModel.showCamera

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        viewModel.selectImageFromGallery(uri)
    }

    // Handle register result
    LaunchedEffect(registerStatus) {
        registerStatus?.let { result ->
            if (result.success) {
                Toast.makeText(context, result.message, Toast.LENGTH_LONG).show()
                navController.navigate("login") {
                    popUpTo("register") { inclusive = true }
                }
            } else {
                Toast.makeText(context, result.message, Toast.LENGTH_LONG).show()
            }
            viewModel.clearRegisterStatus()
        }
    }

    // Handle error messages
    LaunchedEffect(errorMessage) {
        errorMessage?.let { message ->
            if (message.isNotBlank()) {
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header with back button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = Color.Black
                )
            }
            Text(
                text = "Chụp ảnh đăng ký",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.width(48.dp)) // Balance the back button
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Display user info summary
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Thông tin đăng ký:",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Mã NV: ${registerFormData.idStaff}", fontSize = 14.sp, color = Color.Gray)
                Text("Tên: ${registerFormData.username}", fontSize = 14.sp, color = Color.Gray)
                Text("Email: ${registerFormData.email}", fontSize = 14.sp, color = Color.Gray)
                Text("SĐT: ${registerFormData.phone}", fontSize = 14.sp, color = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Photo preview box
        Box(
            modifier = Modifier
                .size(250.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.LightGray),
            contentAlignment = Alignment.Center
        ) {
            when {
                selectedImageUri != null -> {
                    Image(
                        painter = rememberAsyncImagePainter(selectedImageUri),
                        contentDescription = "Selected Image",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                capturedImageBase64 != null -> {
                    val decodedBitmap = remember(capturedImageBase64) {
                        try {
                            val imageBytes = Base64.decode(capturedImageBase64, Base64.DEFAULT)
                            BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                        } catch (e: Exception) {
                            Log.e("PhotoInputScreen", "Failed to decode captured image", e)
                            null
                        }
                    }
                    decodedBitmap?.let {
                        Image(
                            bitmap = it.asImageBitmap(),
                            contentDescription = "Captured Image",
                            modifier = Modifier.fillMaxSize()
                        )
                    } ?: run {
                        Text("Lỗi hiển thị ảnh", color = Color.Red)
                    }
                }
                else -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Image Placeholder",
                            modifier = Modifier.size(80.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Chưa có ảnh",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Camera and Gallery buttons
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = { viewModel.startCamera() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF18191A))
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = "Camera", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Chụp ảnh", color = Color.White)
            }

            Button(
                onClick = { galleryLauncher.launch("image/*") },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF18191A))
            ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = "Gallery", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Thư viện", color = Color.White)
            }
        }

        // Camera Dialog
        if (showCamera) {
            Dialog(
                onDismissRequest = { viewModel.closeCamera() },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                CameraScreen(viewModel = viewModel)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Register button
        Button(
            onClick = {
                viewModel.registerUser(context, registerFormData.confirmPassword)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            enabled = !isProcessing,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF18191A))
        ) {
            if (isProcessing) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Đang đăng ký...",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            } else {
                Text(
                    text = "Hoàn tất đăng ký",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun CameraScreen(viewModel: RegisterViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }
    val imageCapture = remember { ImageCapture.Builder().build() }
    var isCapturing by remember { mutableStateOf(false) }
    var isCameraReady by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.onCameraPermissionResult(isGranted)
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (viewModel.cameraPermissionGranted.value) {
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }
                        val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageCapture)
                            isCameraReady = true
                        } catch (exc: Exception) {
                            Log.e("CameraScreen", "Use case binding failed", exc)
                            isCameraReady = false
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        CameraOverlayUI(
            viewModel = viewModel,
            isCapturing = isCapturing,
            isCameraReady = isCameraReady,
            onCaptureClick = {
                isCapturing = true
                captureImage(
                    imageCapture = imageCapture,
                    executor = cameraExecutor,
                    onImageCaptured = { base64 ->
                        viewModel.onImageCaptured(base64)
                        isCapturing = false
                    },
                    onError = {
                        viewModel.showErrorMessage("Chụp ảnh thất bại: ${it.message}")
                        isCapturing = false
                    }
                )
            }
        )
    }

    DisposableEffect(Unit) {
        onDispose { cameraExecutor.shutdown() }
    }
}

@Composable
private fun CameraOverlayUI(
    viewModel: RegisterViewModel,
    isCapturing: Boolean,
    isCameraReady: Boolean,
    onCaptureClick: () -> Unit
) {
    val waitingForPermission by viewModel.waitingForPermission

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.closeCamera() }) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Đóng", tint = Color.White)
            }
            Text("Đăng ký khuôn mặt", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.size(48.dp))
        }

        Box(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(300.dp)) {
                drawCircle(color = Color.White.copy(alpha = 0.7f), style = Stroke(width = 5.dp.toPx()))
            }
            if (waitingForPermission) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color.White)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Đang chờ quyền camera...", color = Color.White)
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 32.dp)
        ) {
            Text(
                text = "Căn chỉnh khuôn mặt trong khung tròn",
                color = Color.White,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Box(
                modifier = Modifier.size(80.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isCapturing) {
                    CircularProgressIndicator(modifier = Modifier.fillMaxSize(), color = Color.White)
                } else {
                    IconButton(
                        onClick = onCaptureClick,
                        enabled = isCameraReady && !isCapturing,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val buttonColor = if (isCameraReady) Color.White else Color.Gray
                            drawCircle(color = buttonColor, radius = 38.dp.toPx())
                            drawCircle(
                                color = Color.Black.copy(alpha = 0.5f),
                                radius = 35.dp.toPx(),
                                style = Stroke(width = 3.dp.toPx())
                            )
                        }
                    }
                }
            }
        }
    }
}

// Helper function for capturing image
private fun captureImage(
    imageCapture: ImageCapture,
    executor: Executor,
    onImageCaptured: (String) -> Unit,
    onError: (ImageCaptureException) -> Unit
) {
    imageCapture.takePicture(executor, object : ImageCapture.OnImageCapturedCallback() {
        override fun onCaptureSuccess(image: ImageProxy) {
            try {
                val base64String = imageProxyToBase64(image)
                if (base64String != null) {
                    onImageCaptured(base64String)
                } else {
                    val exception = ImageCaptureException(
                        ImageCapture.ERROR_UNKNOWN, "Image conversion resulted in null.", null
                    )
                    onError(exception)
                }
            } catch (e: Exception) {
                Log.e("captureImage", "Failed to process image", e)
                val exception = ImageCaptureException(
                    ImageCapture.ERROR_UNKNOWN, "Failed to process image: ${e.message}", e
                )
                onError(exception)
            } finally {
                image.close()
            }
        }

        override fun onError(exception: ImageCaptureException) {
            Log.e("CameraCapture", "Photo capture failed: ${exception.message}", exception)
            onError(exception)
        }
    })
}

// Helper function to convert ImageProxy to Base64
private fun imageProxyToBase64(image: ImageProxy): String? {
    if (image.format != ImageFormat.YUV_420_888) {
        Log.e("ImageConverter", "Unsupported image format: ${image.format}")
        return null
    }

    val yBuffer = image.planes[0].buffer
    val uBuffer = image.planes[1].buffer
    val vBuffer = image.planes[2].buffer

    val ySize = yBuffer.remaining()
    val uSize = uBuffer.remaining()
    val vSize = vBuffer.remaining()

    val nv21 = ByteArray(ySize + uSize + vSize)

    yBuffer.get(nv21, 0, ySize)
    vBuffer.get(nv21, ySize, vSize)
    uBuffer.get(nv21, ySize + vSize, uSize)

    val yuvImage = YuvImage(nv21, ImageFormat.NV21, image.width, image.height, null)
    val out = ByteArrayOutputStream()
    yuvImage.compressToJpeg(Rect(0, 0, yuvImage.width, yuvImage.height), 100, out)
    val imageBytes = out.toByteArray()
    val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)

    val matrix = Matrix().apply {
        postRotate(image.imageInfo.rotationDegrees.toFloat())
        postScale(-1f, 1f, bitmap.width / 2f, bitmap.height / 2f) // Flip for front camera
    }
    val rotatedBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)

    val outputStream = ByteArrayOutputStream()
    rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
    val compressedBytes = outputStream.toByteArray()
    return Base64.encodeToString(compressedBytes, Base64.DEFAULT)
}
/*
// File: presentation/screens/PhotoInputScreen.kt
package com.example.idfaceapp.presentation.screens

import android.Manifest
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.idfaceapp.presentation.viewmodels.RegisterViewModel
import com.example.idfaceapp.utils.DependencyInjection
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.compose.runtime.LaunchedEffect
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.Executor
import android.graphics.*
import java.io.ByteArrayOutputStream

@Composable
fun PhotoInputScreen(
    navController: NavController,
    // QUAN TRỌNG: Sử dụng cùng một instance ViewModel để có thể nhận dữ liệu từ RegisterScreen
    viewModel: RegisterViewModel = viewModel(factory = DependencyInjection.provideRegisterViewModelFactory())
) {
    val context = LocalContext.current

    // Observe ViewModel states - QUAN TRỌNG: Đây là nơi nhận dữ liệu từ màn hình trước
    val registerFormData by viewModel.registerFormData
    val isProcessing by viewModel.isProcessing
    val registerStatus by viewModel.registerStatus.observeAsState()
    val errorMessage by viewModel.errorMessage.observeAsState()
    val selectedImageUri by viewModel.selectedImageUri
    val capturedImageBase64 by viewModel.capturedImageBase64
    val showCamera by viewModel.showCamera

    // Debug: Log để kiểm tra dữ liệu đã được truyền
    LaunchedEffect(registerFormData) {
        Log.d("PhotoInputScreen", "Received form data: $registerFormData")
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        viewModel.selectImageFromGallery(uri)
    }

    // Handle register result
    LaunchedEffect(registerStatus) {
        registerStatus?.let { result ->
            if (result.success) {
                Toast.makeText(context, result.message, Toast.LENGTH_LONG).show()
                navController.navigate("login") {
                    popUpTo("register") { inclusive = true }
                }
            } else {
                Toast.makeText(context, result.message, Toast.LENGTH_LONG).show()
            }
            viewModel.clearRegisterStatus()
        }
    }

    // Handle error messages
    LaunchedEffect(errorMessage) {
        errorMessage?.let { message ->
            if (message.isNotBlank()) {
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header with back button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = Color.Black
                )
            }
            Text(
                text = "Chụp ảnh đăng ký",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.width(48.dp)) // Balance the back button
        }

        Spacer(modifier = Modifier.height(32.dp))

        // QUAN TRỌNG: Display user info summary - Hiển thị thông tin đã nhập từ màn hình trước
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Thông tin đăng ký:",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Mã NV: ${registerFormData.idStaff}", fontSize = 14.sp, color = Color.Gray)
                Text("Tên: ${registerFormData.username}", fontSize = 14.sp, color = Color.Gray)
                Text("Email: ${registerFormData.email}", fontSize = 14.sp, color = Color.Gray)
                Text("SĐT: ${registerFormData.phone}", fontSize = 14.sp, color = Color.Gray)
                Text("Địa chỉ: ${registerFormData.diaChi}", fontSize = 14.sp, color = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Photo preview box
        Box(
            modifier = Modifier
                .size(250.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.LightGray),
            contentAlignment = Alignment.Center
        ) {
            when {
                selectedImageUri != null -> {
                    Image(
                        painter = rememberAsyncImagePainter(selectedImageUri),
                        contentDescription = "Selected Image",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                capturedImageBase64 != null -> {
                    val decodedBitmap = remember(capturedImageBase64) {
                        try {
                            val imageBytes = Base64.decode(capturedImageBase64, Base64.DEFAULT)
                            BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                        } catch (e: Exception) {
                            Log.e("PhotoInputScreen", "Failed to decode captured image", e)
                            null
                        }
                    }
                    decodedBitmap?.let {
                        Image(
                            bitmap = it.asImageBitmap(),
                            contentDescription = "Captured Image",
                            modifier = Modifier.fillMaxSize()
                        )
                    } ?: run {
                        Text("Lỗi hiển thị ảnh", color = Color.Red)
                    }
                }
                else -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Image Placeholder",
                            modifier = Modifier.size(80.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Chưa có ảnh",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Camera and Gallery buttons
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = { viewModel.startCamera() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF18191A))
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = "Camera", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Chụp ảnh", color = Color.White)
            }

            Button(
                onClick = { galleryLauncher.launch("image/*") },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF18191A))
            ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = "Gallery", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Thư viện", color = Color.White)
            }
        }

        // Camera Dialog
        if (showCamera) {
            Dialog(
                onDismissRequest = { viewModel.closeCamera() },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                CameraScreen(viewModel = viewModel)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Register button
        Button(
            onClick = {
                // QUAN TRỌNG: Gọi registerUser với confirmPassword từ formData
                viewModel.registerUser(context, registerFormData.confirmPassword)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            enabled = !isProcessing && (selectedImageUri != null || capturedImageBase64 != null),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF18191A))
        ) {
            if (isProcessing) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Đang đăng ký...",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            } else {
                Text(
                    text = "Hoàn tất đăng ký",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
@Composable
fun CameraScreen(viewModel: RegisterViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }
    val imageCapture = remember { ImageCapture.Builder().build() }
    var isCapturing by remember { mutableStateOf(false) }
    var isCameraReady by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.onCameraPermissionResult(isGranted)
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (viewModel.cameraPermissionGranted.value) {
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }
                        val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageCapture)
                            isCameraReady = true
                        } catch (exc: Exception) {
                            Log.e("CameraScreen", "Use case binding failed", exc)
                            isCameraReady = false
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        CameraOverlayUI(
            viewModel = viewModel,
            isCapturing = isCapturing,
            isCameraReady = isCameraReady,
            onCaptureClick = {
                isCapturing = true
                captureImage(
                    imageCapture = imageCapture,
                    executor = cameraExecutor,
                    onImageCaptured = { base64 ->
                        viewModel.onImageCaptured(base64)
                        isCapturing = false
                    },
                    onError = {
                        viewModel.showErrorMessage("Chụp ảnh thất bại: ${it.message}")
                        isCapturing = false
                    }
                )
            }
        )
    }

    DisposableEffect(Unit) {
        onDispose { cameraExecutor.shutdown() }
    }
}

@Composable
private fun CameraOverlayUI(
    viewModel: RegisterViewModel,
    isCapturing: Boolean,
    isCameraReady: Boolean,
    onCaptureClick: () -> Unit
) {
    val waitingForPermission by viewModel.waitingForPermission

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.closeCamera() }) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Đóng", tint = Color.White)
            }
            Text("Đăng ký khuôn mặt", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.size(48.dp))
        }

        Box(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(300.dp)) {
                drawCircle(color = Color.White.copy(alpha = 0.7f), style = Stroke(width = 5.dp.toPx()))
            }
            if (waitingForPermission) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color.White)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Đang chờ quyền camera...", color = Color.White)
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 32.dp)
        ) {
            Text(
                text = "Căn chỉnh khuôn mặt trong khung tròn",
                color = Color.White,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Box(
                modifier = Modifier.size(80.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isCapturing) {
                    CircularProgressIndicator(modifier = Modifier.fillMaxSize(), color = Color.White)
                } else {
                    IconButton(
                        onClick = onCaptureClick,
                        enabled = isCameraReady && !isCapturing,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val buttonColor = if (isCameraReady) Color.White else Color.Gray
                            drawCircle(color = buttonColor, radius = 38.dp.toPx())
                            drawCircle(
                                color = Color.Black.copy(alpha = 0.5f),
                                radius = 35.dp.toPx(),
                                style = Stroke(width = 3.dp.toPx())
                            )
                        }
                    }
                }
            }
        }
    }
}

// Helper function for capturing image
private fun captureImage(
    imageCapture: ImageCapture,
    executor: Executor,
    onImageCaptured: (String) -> Unit,
    onError: (ImageCaptureException) -> Unit
) {
    imageCapture.takePicture(executor, object : ImageCapture.OnImageCapturedCallback() {
        override fun onCaptureSuccess(image: ImageProxy) {
            try {
                val base64String = imageProxyToBase64(image)
                if (base64String != null) {
                    onImageCaptured(base64String)
                } else {
                    val exception = ImageCaptureException(
                        ImageCapture.ERROR_UNKNOWN, "Image conversion resulted in null.", null
                    )
                    onError(exception)
                }
            } catch (e: Exception) {
                Log.e("captureImage", "Failed to process image", e)
                val exception = ImageCaptureException(
                    ImageCapture.ERROR_UNKNOWN, "Failed to process image: ${e.message}", e
                )
                onError(exception)
            } finally {
                image.close()
            }
        }

        override fun onError(exception: ImageCaptureException) {
            Log.e("CameraCapture", "Photo capture failed: ${exception.message}", exception)
            onError(exception)
        }
    })
}

// Helper function to convert ImageProxy to Base64
private fun imageProxyToBase64(image: ImageProxy): String? {
    if (image.format != ImageFormat.YUV_420_888) {
        Log.e("ImageConverter", "Unsupported image format: ${image.format}")
        return null
    }

    val yBuffer = image.planes[0].buffer
    val uBuffer = image.planes[1].buffer
    val vBuffer = image.planes[2].buffer

    val ySize = yBuffer.remaining()
    val uSize = uBuffer.remaining()
    val vSize = vBuffer.remaining()

    val nv21 = ByteArray(ySize + uSize + vSize)

    yBuffer.get(nv21, 0, ySize)
    vBuffer.get(nv21, ySize, vSize)
    uBuffer.get(nv21, ySize + vSize, uSize)

    val yuvImage = YuvImage(nv21, ImageFormat.NV21, image.width, image.height, null)
    val out = ByteArrayOutputStream()
    yuvImage.compressToJpeg(Rect(0, 0, yuvImage.width, yuvImage.height), 100, out)
    val imageBytes = out.toByteArray()
    val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)

    val matrix = Matrix().apply {
        postRotate(image.imageInfo.rotationDegrees.toFloat())
        postScale(-1f, 1f, bitmap.width / 2f, bitmap.height / 2f) // Flip for front camera
    }
    val rotatedBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)

    val outputStream = ByteArrayOutputStream()
    rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
    val compressedBytes = outputStream.toByteArray()
    return Base64.encodeToString(compressedBytes, Base64.DEFAULT)
}
*/
*/

/*
package com.example.idfaceapp.presentation.screens

import android.Manifest
import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.YuvImage
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.Executor
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

// --- 1. API Interface & Data Classes ---
interface FaceRegistrationApi {
    @POST("api/register")
    fun registerFace(@Body request: RegisterRequest): Call<RegisterResponse>
}

data class RegisterRequest(
    val employeeId: String,
    val imageBase64: String
)

data class RegisterResponse(
    val success: Boolean,
    val message: String
)

// --- 2. ViewModel ---
class RegisterViewModel : ViewModel() {
    // STATE
    private val _showCamera = mutableStateOf(false)
    val showCamera: State<Boolean> = _showCamera

    private val _isProcessing = mutableStateOf(false)
    val isProcessing: State<Boolean> = _isProcessing

    private val _cameraPermissionGranted = mutableStateOf(false)
    val cameraPermissionGranted: State<Boolean> = _cameraPermissionGranted

    private val _waitingForPermission = mutableStateOf(true)
    val waitingForPermission: State<Boolean> = _waitingForPermission

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: State<String?> = _errorMessage

    private val _selectedImageUri = mutableStateOf<Uri?>(null)
    val selectedImageUri: State<Uri?> = _selectedImageUri

    private val _capturedImageBase64 = mutableStateOf<String?>(null)
    val capturedImageBase64: State<String?> = _capturedImageBase64

    private val retrofit = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:5000/") // THAY ĐỔI URL backend của bạn.
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    private val apiService = retrofit.create(FaceRegistrationApi::class.java)

    // FUNCTIONS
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
        closeCamera() // Đóng camera sau khi chụp ảnh
    }

    fun selectImageFromGallery(uri: Uri?) {
        _selectedImageUri.value = uri
        _capturedImageBase64.value = null
    }

    fun registerFace(employeeId: String, imageBase64: String, onResult: (Boolean, String?) -> Unit) {
        _isProcessing.value = true
        val request = RegisterRequest(employeeId = employeeId, imageBase64 = imageBase64)
        apiService.registerFace(request).enqueue(object : Callback<RegisterResponse> {
            override fun onResponse(call: Call<RegisterResponse>, response: Response<RegisterResponse>) {
                _isProcessing.value = false
                if (response.isSuccessful && response.body()?.success == true) {
                    onResult(true, null)
                } else {
                    val errorMsg = response.body()?.message ?: "Đăng ký thất bại. Vui lòng thử lại."
                    onResult(false, errorMsg)
                }
            }

            override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                _isProcessing.value = false
                val errorMsg = "Lỗi mạng: ${t.message}"
                Log.e("RegisterViewModel", "API call failed", t)
                onResult(false, errorMsg)
            }
        })
    }

    fun showErrorMessage(message: String) {
        _errorMessage.value = message
        viewModelScope.launch {
            delay(3000)
            _errorMessage.value = null
        }
    }

    fun closeCamera() {
        _showCamera.value = false
    }

    // Optional: Save image to gallery
    fun saveImageToGallery(context: android.content.Context, base64Image: String) {
        val imageBytes = Base64.decode(base64Image, Base64.DEFAULT)
        val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "IMG_$timeStamp.jpg"

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/IDFaceApp")
            }
        }

        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        uri?.let {
            resolver.openOutputStream(it)?.use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
                outputStream.flush()
            }
            Log.d("SaveImage", "Image saved to gallery: $uri")
        } ?: run {
            Log.e("SaveImage", "Failed to save image")
            showErrorMessage("Không thể lưu ảnh vào thư viện.")
        }
    }
}

// --- 3. Composable Screens ---

@Composable
fun PhotoInputScreen(viewModel: RegisterViewModel = viewModel(), navController: NavController) {
    val context = LocalContext.current
    var employeeId by remember { mutableStateOf("") }
    val isProcessing by viewModel.isProcessing

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        viewModel.selectImageFromGallery(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = employeeId,
            onValueChange = { employeeId = it },
            label = { Text("Mã nhân viên") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .size(200.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.LightGray),
            contentAlignment = Alignment.Center
        ) {
            val selectedUri by viewModel.selectedImageUri
            val capturedBase64 by viewModel.capturedImageBase64

            if (selectedUri != null) {
                Image(
                    painter = rememberAsyncImagePainter(selectedUri),
                    contentDescription = "Selected Image",
                    modifier = Modifier.fillMaxSize()
                )
            } else if (capturedBase64 != null) {
                val decodedBitmap = remember(capturedBase64) {
                    try {
                        val imageBytes = Base64.decode(capturedBase64, Base64.DEFAULT)
                        BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                    } catch (e: Exception) {
                        Log.e("PhotoInputScreen", "Failed to decode captured image: ${e.message}", e)
                        null
                    }
                }
                decodedBitmap?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "Captured Image",
                        modifier = Modifier.fillMaxSize()
                    )
                } ?: run {
                    Text("Lỗi hiển thị ảnh", color = Color.Red)
                }
            } else {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Image Placeholder",
                    modifier = Modifier.size(80.dp),
                    tint = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(onClick = { viewModel.startCamera() }) {
                Icon(Icons.Default.CameraAlt, contentDescription = "Camera")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Chụp ảnh")
            }
            Button(onClick = { galleryLauncher.launch("image/*") }) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = "Gallery")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Chọn từ thư viện")
            }
        }

        val showCamera by viewModel.showCamera
        if (showCamera) {
            Dialog(
                onDismissRequest = { viewModel.closeCamera() },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                CameraScreen(viewModel = viewModel)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                val imageBase64 = viewModel.capturedImageBase64.value ?: viewModel.selectedImageUri.value?.let { uri ->
                    try {
                        val inputStream = context.contentResolver.openInputStream(uri)
                        val bytes = inputStream?.readBytes()
                        inputStream?.close()
                        bytes?.let { Base64.encodeToString(it, Base64.DEFAULT) }
                    } catch (e: Exception) {
                        viewModel.showErrorMessage("Không thể xử lý ảnh từ thư viện.")
                        null
                    }
                }

                if (employeeId.isBlank()) {
                    viewModel.showErrorMessage("Vui lòng nhập mã nhân viên.")
                } else if (imageBase64 == null) {
                    viewModel.showErrorMessage("Vui lòng chọn hoặc chụp ảnh.")
                } else {
                    viewModel.registerFace(employeeId, imageBase64) { success, message ->
                        if (success) {
                            navController.navigate("login") {
                                popUpTo("register") { inclusive = true }
                            }
                        } else {
                            viewModel.showErrorMessage(message ?: "Đăng ký thất bại.")
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(28.dp),
            enabled = !isProcessing
        ) {
            if (isProcessing) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text(text = "Đăng ký", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        val errorMessage by viewModel.errorMessage
        errorMessage?.let {
            Snackbar(modifier = Modifier.padding(16.dp)) { Text(it) }
        }
    }
}

@Composable
fun CameraScreen(viewModel: RegisterViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }
    val imageCapture = remember { ImageCapture.Builder().build() }
    var isCapturing by remember { mutableStateOf(false) }
    var isCameraReady by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.onCameraPermissionResult(isGranted)
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (viewModel.cameraPermissionGranted.value) {
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }
                        val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageCapture)
                            isCameraReady = true
                        } catch (exc: Exception) {
                            Log.e("CameraScreen", "Use case binding failed", exc)
                            isCameraReady = false
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        CameraOverlayUI(
            viewModel = viewModel,
            isCapturing = isCapturing,
            isCameraReady = isCameraReady,
            onCaptureClick = {
                isCapturing = true
                captureImage(
                    imageCapture = imageCapture,
                    executor = cameraExecutor,
                    onImageCaptured = { base64 ->
                        viewModel.onImageCaptured(base64)
                        // Optional: Save to gallery
                        viewModel.saveImageToGallery(context, base64)
                        isCapturing = false
                    },
                    onError = {
                        viewModel.showErrorMessage("Chụp ảnh thất bại: ${it.message}")
                        isCapturing = false
                    }
                )
            }
        )
    }

    DisposableEffect(Unit) {
        onDispose { cameraExecutor.shutdown() }
    }
}

@Composable
private fun CameraOverlayUI(
    viewModel: RegisterViewModel,
    isCapturing: Boolean,
    isCameraReady: Boolean,
    onCaptureClick: () -> Unit
) {
    val waitingForPermission by viewModel.waitingForPermission

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.closeCamera() }) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Đóng", tint = Color.White)
            }
            Text("Đăng ký khuôn mặt", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.size(48.dp))
        }

        Box(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(300.dp)) {
                drawCircle(color = Color.White.copy(alpha = 0.7f), style = Stroke(width = 5.dp.toPx()))
            }
            if (waitingForPermission) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color.White)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Đang chờ quyền camera...", color = Color.White)
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 32.dp)
        ) {
            Text(
                text = "Căn chỉnh khuôn mặt trong khung tròn",
                color = Color.White,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Box(
                modifier = Modifier.size(80.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isCapturing) {
                    CircularProgressIndicator(modifier = Modifier.fillMaxSize(), color = Color.White)
                } else {
                    IconButton(
                        onClick = onCaptureClick,
                        enabled = isCameraReady && !isCapturing,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val buttonColor = if (isCameraReady) Color.White else Color.Gray
                            drawCircle(color = buttonColor, radius = 38.dp.toPx())
                            drawCircle(
                                color = Color.Black.copy(alpha = 0.5f),
                                radius = 35.dp.toPx(),
                                style = Stroke(width = 3.dp.toPx())
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- 4. Helper Functions ---
private fun captureImage(
    imageCapture: ImageCapture,
    executor: Executor,
    onImageCaptured: (String) -> Unit,
    onError: (ImageCaptureException) -> Unit
) {
    imageCapture.takePicture(executor, object : ImageCapture.OnImageCapturedCallback() {
        override fun onCaptureSuccess(image: ImageProxy) {
            try {
                val base64String = imageProxyToBase64(image)
                if (base64String != null) {
                    onImageCaptured(base64String)
                } else {
                    val exception = ImageCaptureException(
                        ImageCapture.ERROR_UNKNOWN, "Image conversion resulted in null.", null
                    )
                    onError(exception)
                }
            } catch (e: Exception) {
                Log.e("captureImage", "Failed to process image", e)
                val exception = ImageCaptureException(
                    ImageCapture.ERROR_UNKNOWN, "Failed to process image: ${e.message}", e
                )
                onError(exception)
            } finally {
                image.close()
            }
        }

        override fun onError(exception: ImageCaptureException) {
            Log.e("CameraCapture", "Photo capture failed: ${exception.message}", exception)
            onError(exception)
        }
    })
}

private fun imageProxyToBase64(image: ImageProxy): String? {
    if (image.format != ImageFormat.YUV_420_888) {
        Log.e("ImageConverter", "Unsupported image format: ${image.format}")
        return null
    }

    val yBuffer = image.planes[0].buffer
    val uBuffer = image.planes[1].buffer
    val vBuffer = image.planes[2].buffer

    val ySize = yBuffer.remaining()
    val uSize = uBuffer.remaining()
    val vSize = vBuffer.remaining()

    val nv21 = ByteArray(ySize + uSize + vSize)

    yBuffer.get(nv21, 0, ySize)
    vBuffer.get(nv21, ySize, vSize)
    uBuffer.get(nv21, ySize + vSize, uSize)

    val yuvImage = YuvImage(nv21, ImageFormat.NV21, image.width, image.height, null)
    val out = ByteArrayOutputStream()
    yuvImage.compressToJpeg(Rect(0, 0, yuvImage.width, yuvImage.height), 100, out)
    val imageBytes = out.toByteArray()
    val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)

    val matrix = Matrix().apply {
        postRotate(image.imageInfo.rotationDegrees.toFloat())
        postScale(-1f, 1f, bitmap.width / 2f, bitmap.height / 2f) // Flip for front camera
    }
    val rotatedBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)

    val outputStream = ByteArrayOutputStream()
    rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
    val compressedBytes = outputStream.toByteArray()
    return Base64.encodeToString(compressedBytes, Base64.DEFAULT)
}

// --- 5. Activity (Để chạy thử) ---
class RegisterActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                PhotoInputScreen(navController = rememberNavController())
            }
        }
    }

}
*/
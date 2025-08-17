// MainActivity.kt
package com.example.checkinapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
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
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors



// API Interface
interface FaceRecognitionApi {
    @POST("api/face-recognition")
    fun recognizeFace(@Body request: FaceRecognitionRequest): Call<FaceRecognitionResponse>
}

data class FaceRecognitionRequest(
    val imageBase64: String,
    val employeeId: String
)

data class FaceRecognitionResponse(
    val success: Boolean,
    val message: String,
    val confidence: Float?
)

// ViewModel để quản lý state
class CheckInViewModel : ViewModel() {
    private val _checkInTime = mutableStateOf<Date?>(null)
    val checkInTime: State<Date?> = _checkInTime

    private val _checkOutTime = mutableStateOf<Date?>(null)
    val checkOutTime: State<Date?> = _checkOutTime

    private val _currentTime = mutableStateOf(Date())
    val currentTime: State<Date> = _currentTime

    private val _isWorking = mutableStateOf(false)
    val isWorking: State<Boolean> = _isWorking

    private val _hasCheckedIn = mutableStateOf(false)
    val hasCheckedIn: State<Boolean> = _hasCheckedIn

    private val _hasCheckedOut = mutableStateOf(false)
    val hasCheckedOut: State<Boolean> = _hasCheckedOut

    private val _showCamera = mutableStateOf(false)
    val showCamera: State<Boolean> = _showCamera

    private val _isProcessing = mutableStateOf(false)
    val isProcessing: State<Boolean> = _isProcessing

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: State<String?> = _errorMessage

    private val _isCheckingOut = mutableStateOf(false)
    val isCheckingOut: State<Boolean> = _isCheckingOut

    // API setup
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://your-backend-url.com/") // Thay đổi URL backend của bạn
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val apiService = retrofit.create(FaceRecognitionApi::class.java)

    fun startCheckIn() {
        _showCamera.value = true
        _isCheckingOut.value = false
        _errorMessage.value = null
    }

    fun startCheckOut() {
        _showCamera.value = true
        _isCheckingOut.value = true
        _errorMessage.value = null
    }

    fun closeCamera() {
        _showCamera.value = false
        _isProcessing.value = false
        _errorMessage.value = null
    }

    fun processImage(imageBase64: String) {
        _isProcessing.value = true
        _errorMessage.value = null

        val request = FaceRecognitionRequest(
            imageBase64 = imageBase64,
            employeeId = "katya_blinda_putri" // ID nhân viên
        )

        apiService.recognizeFace(request).enqueue(object : Callback<FaceRecognitionResponse> {
            override fun onResponse(call: Call<FaceRecognitionResponse>, response: Response<FaceRecognitionResponse>) {
                _isProcessing.value = false

                if (response.isSuccessful && response.body()?.success == true) {
                    // Thành công
                    _showCamera.value = false
                    if (_isCheckingOut.value) {
                        performCheckOut()
                    } else {
                        performCheckIn()
                    }
                } else {
                    // Thất bại
                    val errorMsg = response.body()?.message ?: "Face recognition failed"
                    showErrorMessage(errorMsg)
                }
            }

            override fun onFailure(call: Call<FaceRecognitionResponse>, t: Throwable) {
                _isProcessing.value = false
                showErrorMessage("Network error: ${t.message}")
                Log.e("FaceRecognition", "API call failed", t)
            }
        })
    }

    private fun showErrorMessage(message: String) {
        _errorMessage.value = message
        // Tự động ẩn thông báo sau 2 giây
        kotlinx.coroutines.GlobalScope.launch {
            delay(2000)
            _errorMessage.value = null
        }
    }

    private fun performCheckIn() {
        _checkInTime.value = Date()
        _isWorking.value = true
        _hasCheckedIn.value = true
    }

    private fun performCheckOut() {
        _checkOutTime.value = Date()
        _isWorking.value = false
        _hasCheckedOut.value = true
    }

    fun updateCurrentTime() {
        _currentTime.value = Date()
    }

    fun getWorkingTime(): WorkingTime {
        val checkIn = _checkInTime.value ?: return WorkingTime(0, 0, 0, 0)
        val current = if (_isWorking.value) _currentTime.value else (_checkOutTime.value ?: _currentTime.value)

        val diff = current.time - checkIn.time
        val hours = (diff / (1000 * 60 * 60)).toInt()
        val minutes = ((diff % (1000 * 60 * 60)) / (1000 * 60)).toInt()
        val seconds = ((diff % (1000 * 60)) / 1000).toInt()
        val totalMinutes = (diff / (1000 * 60)).toInt()

        return WorkingTime(hours, minutes, seconds, totalMinutes)
    }
}

data class WorkingTime(
    val hours: Int,
    val minutes: Int,
    val seconds: Int,
    val totalMinutes: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckInApp1(viewModel: CheckInViewModel = viewModel()) {
    val context = LocalContext.current

    // Camera permission
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Permission granted, camera will show
        } else {
            // Permission denied
            // Handle this case
        }
    }

    // Check camera permission when showing camera
    LaunchedEffect(viewModel.showCamera.value) {
        if (viewModel.showCamera.value) {
            val permissionState = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
            if (permissionState != PackageManager.PERMISSION_GRANTED) {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    // Cập nhật thời gian mỗi giây
    LaunchedEffect(Unit) {
        while (true) {
            viewModel.updateCurrentTime()
            delay(1000)
        }
    }

    val showCamera by viewModel.showCamera

    if (showCamera) {
        CameraScreen(
            viewModel = viewModel,
            onClose = { viewModel.closeCamera() }
        )
    } else {
        MainScreen(viewModel = viewModel)
    }
}

@Composable
fun MainScreen(viewModel: CheckInViewModel) {
    val checkInTime by viewModel.checkInTime
    val checkOutTime by viewModel.checkOutTime
    val currentTime by viewModel.currentTime
    val isWorking by viewModel.isWorking
    val hasCheckedIn by viewModel.hasCheckedIn
    val hasCheckedOut by viewModel.hasCheckedOut
    val workingTime = viewModel.getWorkingTime()

    // Tính phần trăm tiến trình (8 giờ = 480 phút = 100%)
    val standardWorkMinutes = 480
    val progressPercentage = (workingTime.totalMinutes.toFloat() / standardWorkMinutes * 100f).coerceAtMost(100f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp)
    ) {
        // Header với thời gian và thông tin user
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(currentTime),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )

            // Signal và battery icons (giả lập)
            Row {
                Icon(
                    imageVector = Icons.Default.SignalCellularAlt,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color.Black
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.Wifi,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color.Black
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.BatteryFull,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // User greeting section
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar placeholder
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE0E0E0)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = "Good Morning,",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Text(
                    text = "Katya Blinda Putri",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "UI - UI/UX Designer",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Main card với vòng tiến trình
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Vòng tiến trình
                CircularProgressIndicator(
                    progress = progressPercentage,
                    workingTime = workingTime,
                    modifier = Modifier.padding(vertical = 16.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Thời gian check-in và check-out
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (hasCheckedIn && checkInTime != null)
                                SimpleDateFormat("HH:mm", Locale.getDefault()).format(checkInTime)
                            else "--:--",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = "Online",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (hasCheckedOut && checkOutTime != null)
                                SimpleDateFormat("HH:mm", Locale.getDefault()).format(checkOutTime)
                            else "--:--",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = "Offline",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Check-in/Check-out buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = {
                            if (!hasCheckedIn) {
                                viewModel.startCheckIn()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasCheckedIn) Color(0xFFBDBDBD) else Color(0xFF424242)
                        )
                    ) {
                        Text(
                            text = "Check-In",
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = {
                            if (hasCheckedIn && !hasCheckedOut) {
                                viewModel.startCheckOut()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasCheckedOut) Color(0xFFBDBDBD) else Color(0xFF424242)
                        )
                    ) {
                        Text(
                            text = "Check-Out",
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Menu options
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MenuOption(
                        icon = Icons.Default.History,
                        title = "Presence History",
                        onClick = { /* TODO */ }
                    )

                    MenuOption(
                        icon = Icons.Default.BarChart,
                        title = "Average Working Hours",
                        onClick = { /* TODO */ }
                    )

                    MenuOption(
                        icon = Icons.Default.Schedule,
                        title = "Late",
                        onClick = { /* TODO */ }
                    )
                }
            }
        }
    }
}

@Composable
fun CameraScreen(
    viewModel: CheckInViewModel,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isProcessing by viewModel.isProcessing
    val errorMessage by viewModel.errorMessage
    val isCheckingOut by viewModel.isCheckingOut

    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }

    Box(modifier = Modifier.fillMaxSize()) {
        // Camera Preview
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build()
                    imageCapture = ImageCapture.Builder().build()
                    val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

                    preview.setSurfaceProvider(previewView.surfaceProvider)

                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview,
                            imageCapture
                        )
                    } catch (exc: Exception) {
                        Log.e("CameraScreen", "Use case binding failed", exc)
                    }
                }, ContextCompat.getMainExecutor(ctx))

                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        // Overlay UI
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.3f)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Text(
                    text = if (isCheckingOut) "Check-Out Verification" else "Check-In Verification",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.width(48.dp)) // Balance the close button
            }

            Spacer(modifier = Modifier.weight(1f))

            // Face detection frame
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .background(
                        Color.Transparent,
                        RoundedCornerShape(125.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(250.dp)) {
                    drawCircle(
                        color = Color.White,
                        radius = 125.dp.toPx(),
                        style = Stroke(width = 4.dp.toPx())
                    )
                }

                if (isProcessing) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(50.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Instructions
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 32.dp)
            ) {
                Text(
                    text = "Position your face within the circle",
                    color = Color.White,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.Red),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = errorMessage!!,
                            color = Color.White,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(12.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Capture button
            if (!isProcessing) {
                Button(
                    onClick = {
                        captureImage(imageCapture, cameraExecutor) { base64Image ->
                            viewModel.processImage(base64Image)
                        }
                    },
                    modifier = Modifier
                        .size(80.dp)
                        .padding(bottom = 32.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                ) {
                    Icon(
                        imageVector = Icons.Default.Camera,
                        contentDescription = "Capture",
                        tint = Color.Black,
                        modifier = Modifier.size(32.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(112.dp))
            }
        }
    }
}

// Helper function để chụp ảnh và convert sang base64
fun captureImage(
    imageCapture: ImageCapture?,
    executor: ExecutorService,
    onImageCaptured: (String) -> Unit
) {
    imageCapture?.let { capture ->
        val outputStream = ByteArrayOutputStream()
        val outputFileOptions = ImageCapture.OutputFileOptions.Builder(outputStream).build()

        capture.takePicture(
            outputFileOptions,
            executor,
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    val imageBytes = outputStream.toByteArray()
                    val base64Image = android.util.Base64.encodeToString(imageBytes, android.util.Base64.DEFAULT)
                    onImageCaptured(base64Image)
                }

                override fun onError(exception: ImageCaptureException) {
                    Log.e("CameraCapture", "Photo capture failed", exception)
                }
            }
        )
    }
}

@Composable
fun MenuOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = Color(0xFF424242)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = title,
            fontSize = 14.sp,
            color = Color(0xFF424242),
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun CircularProgressIndicator(
    progress: Float,
    workingTime: WorkingTime,
    modifier: Modifier = Modifier,
    size: Int = 180,
    strokeWidth: Float = 8f
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress / 100f,
        animationSpec = tween(durationMillis = 1000, easing = EaseInOutCubic),
        label = "progress"
    )

    Box(
        modifier = modifier.size(size.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = this.center
            val radius = size.dp.toPx() / 2 - strokeWidth / 2

            // Background circle
            drawCircle(
                color = Color(0xFFE5E7EB),
                radius = radius,
                center = center,
                style = Stroke(width = strokeWidth)
            )

            // Progress arc
            val sweepAngle = animatedProgress * 360f
            val progressColor = Color(0xFF424242)

            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        // Center content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "working hours",
                fontSize = 12.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = String.format("%02d : %02d", workingTime.hours, workingTime.minutes),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${String.format("%.0f", progress)}%",
                fontSize = 14.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun CheckInTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF424242),
            primaryContainer = Color(0xFFF5F5F5),
            secondary = Color(0xFF757575),
            background = Color(0xFFF5F5F5),
            surface = Color.White,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = Color.Black,
            onSurface = Color.Black,
        ),
        content = content
    )
}

// build.gradle.kts (Module: app) - Thêm dependencies
/*
dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation(platform("androidx.compose:compose-bom:2023.10.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.compose.material:material-icons-extended")

    // Camera X
    implementation("androidx.camera:camera-core:1.3.1")
    implementation("androidx.camera:camera-camera2:1.3.1")
    implementation("androidx.camera:camera-lifecycle:1.3.1")
    implementation("androidx.camera:camera-video:1.3.1")
    implementation("androidx.camera:camera-view:1.3.1")
    implementation("androidx.camera:camera-extensions:1.3.1")

    // Retrofit for API calls
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // Permissions
    implementation("androidx.activity:activity-compose:1.8.2")
}
*/

// AndroidManifest.xml - Thêm permissions
/*
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.INTERNET" />
*/
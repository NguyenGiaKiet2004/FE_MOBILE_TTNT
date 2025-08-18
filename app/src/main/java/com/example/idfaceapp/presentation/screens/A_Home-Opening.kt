
package com.example.idfaceapp.presentation.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

// Updated ViewModel with new logic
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

    private val _showSuccessAnimation = mutableStateOf(false)
    val showSuccessAnimation: State<Boolean> = _showSuccessAnimation

    private val _showFailureAnimation = mutableStateOf(false)
    val showFailureAnimation: State<Boolean> = _showFailureAnimation

    private val _isCheckingOut = mutableStateOf(false)
    val isCheckingOut: State<Boolean> = _isCheckingOut

    private val _countdownTime = mutableStateOf(5)
    val countdownTime: State<Int> = _countdownTime

    private val _countdownInProgress = mutableStateOf(false)
    val countdownInProgress: State<Boolean> = _countdownInProgress

    private val _cameraPermissionGranted = mutableStateOf(false)
    val cameraPermissionGranted: State<Boolean> = _cameraPermissionGranted

    private val _waitingForPermission = mutableStateOf(false)
    val waitingForPermission: State<Boolean> = _waitingForPermission

    fun startCheckIn() {
        _showCamera.value = true
        _isCheckingOut.value = false
        _waitingForPermission.value = true
        _countdownInProgress.value = false
        _countdownTime.value = 5
        resetAnimations()
    }

    fun startCheckOut() {
        _showCamera.value = true
        _isCheckingOut.value = true
        _waitingForPermission.value = true
        _countdownInProgress.value = false
        _countdownTime.value = 5
        resetAnimations()
    }

    fun onCameraPermissionGranted() {
        _cameraPermissionGranted.value = true
        _waitingForPermission.value = false

        // Bắt đầu đếm ngược 5 giây sau khi có quyền camera
        kotlinx.coroutines.GlobalScope.launch {
            _countdownInProgress.value = true

            // Đếm ngược 5 giây (không hiển thị số)
            for (i in 5 downTo 1) {
                _countdownTime.value = i
                delay(1000)
            }

            // Chụp ảnh và gửi lên server
            captureAndProcessImage()
        }
    }

    private fun captureAndProcessImage() {
        kotlinx.coroutines.GlobalScope.launch {
            _isProcessing.value = true
            _countdownInProgress.value = false

            // Giả lập việc gửi ảnh lên server và xử lý
            delay(2000) // Giả lập thời gian xử lý

            // Giả lập kết quả từ server (80% thành công, 20% thất bại)
            val isSuccess = (0..100).random() > 20

            _isProcessing.value = false

            if (isSuccess) {
                _showSuccessAnimation.value = true
                delay(2000) // Hiển thị animation thành công 2 giây

                // Thực hiện check-in/check-out
                if (_isCheckingOut.value) {
                    checkOut()
                } else {
                    checkIn()
                }

                // Đóng camera và quay về màn hình chính
                closeCamera()
            } else {
                _showFailureAnimation.value = true
                delay(3000) // Hiển thị animation thất bại 3 giây

                // Reset để thử lại
                resetForRetry()
            }
        }
    }

    private fun resetForRetry() {
        _showFailureAnimation.value = false
        _waitingForPermission.value = false
        _countdownTime.value = 5

        // Tự động bắt đầu đếm ngược lại
        kotlinx.coroutines.GlobalScope.launch {
            _countdownInProgress.value = true

            for (i in 5 downTo 1) {
                _countdownTime.value = i
                delay(1000)
            }

            captureAndProcessImage()
        }
    }

    private fun resetAnimations() {
        _showSuccessAnimation.value = false
        _showFailureAnimation.value = false
        _isProcessing.value = false
        _cameraPermissionGranted.value = false
    }

    fun closeCamera() {
        _showCamera.value = false
        resetAnimations()
        _countdownInProgress.value = false
        _waitingForPermission.value = false
        _countdownTime.value = 5
    }

    fun checkIn() {
        _checkInTime.value = Date()
        _isWorking.value = true
        _hasCheckedIn.value = true
    }

    fun checkOut() {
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
fun CheckInApp(viewModel: CheckInViewModel = viewModel(), navController: NavController) {
    val context = LocalContext.current

    // Camera permission launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.onCameraPermissionGranted()
        } else {
            // Permission denied - close camera
            viewModel.closeCamera()
        }
    }

    // Check camera permission when showing camera
    LaunchedEffect(viewModel.showCamera.value) {
        if (viewModel.showCamera.value) {
            val permissionState =
                ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
            if (permissionState != PackageManager.PERMISSION_GRANTED) {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            } else {
                viewModel.onCameraPermissionGranted()
            }
        }
    }

    // Update time every second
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
        MainScreen(viewModel = viewModel, navController)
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
    val showSuccessAnimation by viewModel.showSuccessAnimation
    val showFailureAnimation by viewModel.showFailureAnimation
    val isCheckingOut by viewModel.isCheckingOut
    val countdownInProgress by viewModel.countdownInProgress
    val waitingForPermission by viewModel.waitingForPermission
    val cameraPermissionGranted by viewModel.cameraPermissionGranted

    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }

    Box(modifier = Modifier.fillMaxSize()) {
        // Camera Preview - chỉ hiển thị khi đã có quyền
        if (cameraPermissionGranted) {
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
        }

        // Overlay UI
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.4f)),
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

                Spacer(modifier = Modifier.width(48.dp))
            }

            Spacer(modifier = Modifier.weight(1f))

            // Face detection frame with animations
            Box(
                modifier = Modifier.size(250.dp),
                contentAlignment = Alignment.Center
            ) {
                // Face detection circle
                Canvas(modifier = Modifier.size(250.dp)) {
                    val strokeColor = when {
                        showSuccessAnimation -> Color.Green
                        showFailureAnimation -> Color.Red
                        isProcessing -> Color.Yellow
                        countdownInProgress -> Color.White
                        waitingForPermission -> Color.Gray
                        else -> Color.White
                    }

                    drawCircle(
                        color = strokeColor,
                        radius = 125.dp.toPx(),
                        style = Stroke(width = 4.dp.toPx())
                    )
                }

                when {
                    showSuccessAnimation -> {
                        SuccessCheckmark()
                    }
                    showFailureAnimation -> {
                        FailureX()
                    }
                    isProcessing -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(50.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Đang xử lý...",
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }
                    }
                    waitingForPermission -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Camera",
                                tint = Color.White,
                                modifier = Modifier.size(50.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Đang chờ quyền camera...",
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Instructions
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 32.dp)
            ) {
                val instructionText = when {
                    showSuccessAnimation -> if (isCheckingOut) "Check-out thành công!" else "Check-in thành công!"
                    showFailureAnimation -> "Nhận diện thất bại! Đang thử lại..."
                    isProcessing -> "Đang xác thực danh tính..."
                    waitingForPermission -> "Vui lòng cấp quyền sử dụng camera"
                    countdownInProgress -> "Hãy giữ khuôn mặt trong khung hình"
                    else -> "Định vị khuôn mặt trong khung tròn"
                }

                Text(
                    text = instructionText,
                    color = Color.White,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium
                )

                if (!waitingForPermission && !showSuccessAnimation && !showFailureAnimation) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "• Giữ khuôn mặt thẳng và nhìn vào camera\n• Đảm bảo ánh sáng đầy đủ\n• Không di chuyển trong quá trình chụp",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(112.dp))
        }
    }
}

@Composable
fun SuccessCheckmark() {
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "success_scale"
    )

    Box(
        modifier = Modifier
            .size(120.dp)
            .scale(scale)
            .background(Color.Green, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = "Success",
            tint = Color.White,
            modifier = Modifier.size(60.dp)
        )
    }
}

@Composable
fun FailureX() {
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "failure_scale"
    )

    Box(
        modifier = Modifier
            .size(120.dp)
            .scale(scale)
            .background(Color.Red, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Failure",
            tint = Color.White,
            modifier = Modifier.size(60.dp)
        )
    }
}

@Composable
fun MainScreen(viewModel: CheckInViewModel, navController: NavController) {
    val checkInTime by viewModel.checkInTime
    val checkOutTime by viewModel.checkOutTime
    val currentTime by viewModel.currentTime
    val isWorking by viewModel.isWorking
    val hasCheckedIn by viewModel.hasCheckedIn
    val hasCheckedOut by viewModel.hasCheckedOut
    val workingTime = viewModel.getWorkingTime()

    // Calculate progress percentage (8 hours = 480 minutes = 100%)
    val standardWorkMinutes = 480
    val progressPercentage = (workingTime.totalMinutes.toFloat() / standardWorkMinutes * 100f).coerceAtMost(100f)

    var selectedIndex by remember { mutableStateOf(-1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // User greeting section
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar placeholder
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE0E0E0))
                    .clickable { navController.navigate("account") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(35.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = "Good Morning,",
                    fontSize = 16.sp,
                    color = Color.Gray
                )
                Text(
                    text = "Nguyễn Kiệt",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "IT - UI/UX Designer",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            IconButton(onClick = { navController.navigate("login") }) {
                Icon(
                    imageVector = Icons.Default.Start,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Main card with progress indicator
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(670.dp)
                .padding(horizontal = 8.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE0E0E0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Progress indicator
                CircularProgressIndicator(
                    progress = progressPercentage,
                    workingTime = workingTime,
                    modifier = Modifier.padding(vertical = 16.dp),
                    viewModel = viewModel
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Check-in and check-out times
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(start = 40.dp)) {
                        Text(
                            text = if (hasCheckedIn && checkInTime != null)
                                SimpleDateFormat("HH:mm", Locale.getDefault()).format(checkInTime)
                            else "--:--",
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = if (hasCheckedIn && checkInTime != null)
                                "Online"
                            else "--",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(end = 40.dp)) {
                        Text(
                            text = if (hasCheckedOut && checkOutTime != null)
                                SimpleDateFormat("HH:mm", Locale.getDefault()).format(checkOutTime)
                            else "--:--",
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = if (hasCheckedIn && checkOutTime != null)
                                "Offline"
                            else "--",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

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
                            .height(45.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasCheckedIn) Color(0xFF808080) else Color(0xFF000000)
                        ),
                        enabled = !hasCheckedIn
                    ) {
                        Text(
                            text = "Check-In",
                            fontSize = 18.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.width(40.dp))

                    Button(
                        onClick = {
                            if (hasCheckedIn && !hasCheckedOut) {
                                viewModel.startCheckOut()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(45.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasCheckedOut || !hasCheckedIn) Color(0xFF808080) else Color(0xFF000000)
                        ),
                        enabled = hasCheckedIn && !hasCheckedOut
                    ) {
                        Text(
                            text = "Check-Out",
                            fontSize = 18.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(34.dp))

                // Menu options
                Column(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    MenuOption(
                        icon = Icons.Default.History,
                        title = "Presence History",
                        isSelected = selectedIndex == 0,
                        onClick = {
                            selectedIndex = 0
                            navController.navigate("History")
                        }
                    )

                    MenuOption(
                        icon = Icons.Default.AreaChart,
                        title = "Average Working Hours",
                        isSelected = selectedIndex == 1,
                        onClick = {
                            selectedIndex = 1
                            navController.navigate("AverageWorkingHours")
                        }
                    )

                    MenuOption(
                        icon = Icons.Default.Schedule,
                        title = "Late",
                        isSelected = selectedIndex == 2,
                        onClick = {
                            selectedIndex = 2
                            navController.navigate("LateWorkingHours")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MenuOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(vertical = 8.dp)
            .background(color = Color(0xFFBDBDBD), shape = RoundedCornerShape(3.dp))
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isSelected) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(Color.Black)
            )
        } else {
            Spacer(modifier = Modifier.width(2.dp))
        }

        Spacer(modifier = Modifier.width(2.dp))

        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(35.dp).padding(start = 10.dp),
            tint = Color(0xFF000000)
        )

        Spacer(modifier = Modifier.width(6.dp))

        Text(
            text = title,
            fontSize = 18.sp,
            color = Color(0xFF000000),
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun CircularProgressIndicator(
    progress: Float,
    workingTime: WorkingTime,
    modifier: Modifier = Modifier,
    size: Int = 240,
    strokeWidth: Float = 7f,
    strokeWidthForeground: Float = 28f,
    viewModel: CheckInViewModel = viewModel()
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress / 100f,
        animationSpec = tween(durationMillis = 1000, easing = EaseInOutCubic),
        label = "progress"
    )
    val hasCheckedIn by viewModel.hasCheckedIn
    val currentTime by viewModel.currentTime

    Box(
        modifier = modifier.size(size.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = this.center
            val radius = size.dp.toPx() / 2 - strokeWidth / 2

            // Background circle
            drawCircle(
                color = Color(0xFFAFB1B6),
                radius = radius,
                center = center,
                style = Stroke(width = strokeWidth)
            )

            // Progress arc
            val sweepAngle = animatedProgress * 360f
            val progressColor = Color(0xFF000000)

            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = strokeWidthForeground, cap = StrokeCap.Round)
            )
        }

        // Center content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if(hasCheckedIn) {
                    "Working hours"
                } else {
                    "Time shows"
                },
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF000000),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text = if (hasCheckedIn)
                    String.format("%02d : %02d", workingTime.hours, workingTime.minutes)
                else SimpleDateFormat("HH:mm", Locale.getDefault()).format(currentTime),
                fontSize = 52.sp,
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


/*
package com.example.idfaceapp.presentation.screens


import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.modifier.modifierLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.transform.CircleCropTransformation
import com.example.checkinapp.CameraScreen
import com.google.android.material.progressindicator.CircularProgressIndicator
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import retrofit2.http.Body
import retrofit2.http.POST
import java.io.ByteArrayOutputStream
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
//==================================|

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


    //===============================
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
                        checkOut()
                    } else {
                        checkIn()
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
    //==========================|
    fun checkIn() {
        _checkInTime.value = Date()
        _isWorking.value = true
        _hasCheckedIn.value = true
    }

    fun checkOut() {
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
fun CheckInApp(viewModel: CheckInViewModel = viewModel(), navController: NavController) {

    //============================================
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
            val permissionState =
                ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
            if (permissionState != PackageManager.PERMISSION_GRANTED) {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    //==============================================|

    // Cập nhật thời gian mỗi giây
    LaunchedEffect(Unit) {
        while (true) {
            viewModel.updateCurrentTime()
            delay(1000)
        }
    }

    //===============================================
    val showCamera by viewModel.showCamera

    if (showCamera) {
        CameraScreen(
            viewModel = viewModel,
            onClose = { viewModel.closeCamera() }
        )
    } else {
        MainScreen(viewModel = viewModel, navController)
    }
}


@Composable
fun MainScreen(viewModel: CheckInViewModel, navController: NavController) {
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

    var selectedIndex by remember { mutableStateOf(-1) }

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
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar placeholder
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE0E0E0))
                    .clickable { navController.navigate("Profile") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(35.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = "Good Morning,",
                    fontSize = 16.sp,
                    color = Color.Gray
                )
                Text(
                    text = "Nguyễn Kiệt",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "IT - UI/UX Designer",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            IconButton(onClick = { navController.navigate("Home_Opening") }) {
                Icon(
                    imageVector = Icons.Default.Start,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Main card với vòng tiến trình
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(670.dp)
                .padding(horizontal = 8.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE0E0E0)),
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

                Spacer(modifier = Modifier.height(10.dp))

                // Thời gian check-in và check-out
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(start = 40.dp)) {
                        Text(
                            text = if (hasCheckedIn && checkInTime != null)
                                SimpleDateFormat("HH:mm", Locale.getDefault()).format(checkInTime)
                            else "--:--",
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = if (hasCheckedIn && checkInTime != null)
                                "Online"
                            else "--",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(end = 40.dp)) {
                        Text(
                            text = if (hasCheckedOut && checkOutTime != null)
                                SimpleDateFormat("HH:mm", Locale.getDefault()).format(checkOutTime)
                            else "--:--",
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = if (hasCheckedIn && checkOutTime != null)
                                "Online"
                            else "--",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Check-in/Check-out buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = {
                            if (!hasCheckedIn) {
                                //viewModel.checkIn()
                                viewModel.startCheckIn()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(45.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasCheckedIn) Color(0xFF808080) else Color(0xFF000000)
                        )
                    ) {
                        Text(
                            text = "Check-In",
                            fontSize = 18.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.width(40.dp))

                    Button(
                        onClick = {
                            if (hasCheckedIn && !hasCheckedOut) {
                                //viewModel.checkOut()
                                viewModel.startCheckOut()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(45.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasCheckedOut) Color(0xFF808080) else Color(0xFF000000)
                        )
                    ) {
                        Text(
                            text = "Check-Out",
                            fontSize = 18.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(34.dp))

                // Menu options
                Column(
                    modifier = Modifier.fillMaxWidth(),

                ) {
                    MenuOption(
                        icon = Icons.Default.History,
                        title = "Presence History",
                        isSelected = selectedIndex == 0,
                        onClick = {
                            selectedIndex = 0
                            navController.navigate("History")
                        }
                    )

                    MenuOption(
                        icon = Icons.Default.AreaChart,
                        //icon = Icons.Default.BarChart,
                        title = "Average Working Hours",
                        isSelected = selectedIndex == 1,
                        onClick = {
                            selectedIndex = 1
                            navController.navigate("AverageWorkingHours")
                        }
                    )

                    MenuOption(
                        icon = Icons.Default.Schedule,
                        title = "Late",
                        isSelected = selectedIndex == 2,
                        onClick = {
                            selectedIndex = 2
                            navController.navigate("LateWorkingHours")
                        }
                    )
                }
            }
        }
    }
}

//==================================================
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


//======================|


@Composable
fun MenuOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    isSelected: Boolean, // Nếu true thì viền trái hiện
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(vertical = 8.dp)
            .background(color = Color(0xFFBDBDBD), shape = RoundedCornerShape(3.dp))
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Viền trái đen đậm nếu được chọn
        if (isSelected) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(Color.Black)
            )
        } else {
            Spacer(modifier = Modifier.width(2.dp)) // giữ chỗ cho border
        }

        Spacer(modifier = Modifier.width(2.dp))

        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(35.dp).padding(start = 10.dp),
            tint = Color(0xFF000000)
        )

        Spacer(modifier = Modifier.width(6.dp))

        Text(
            text = title,
            fontSize = 18.sp,
            color = Color(0xFF000000),
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun CicurlarCropTransformation(viewModel: CircularProgressIndicator = viewModel()){
    // Trạng thái để vô hiệu hóa nút trong 2 giây
    var isButtonEnabled by remember { mutableStateOf(true) }

    // Đếm thời gian và vô hiệu hóa nút
    LaunchedEffect(Unit) {
        isButtonEnabled = false // Vô hiệu hóa nút ngay khi vào màn hình
        delay(2000) // Đợi 2 giây
        //viewModel.
    }
}

@Composable
fun CircularProgressIndicator(
    progress: Float,
    workingTime: WorkingTime,
    modifier: Modifier = Modifier,
    size: Int = 240,
    strokeWidth: Float = 7f,
    strokeWidthForeground: Float = 28f,
    viewModel: CheckInViewModel = viewModel()
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress / 100f,
        animationSpec = tween(durationMillis = 1000, easing = EaseInOutCubic),
        label = "progress"
    )
    val hasCheckedIn by viewModel.hasCheckedIn
    val currentTime by viewModel.currentTime



    Box(
        modifier = modifier.size(size.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = this.center
            val radius = size.dp.toPx() / 2 - strokeWidth / 2

            // Background circle
            drawCircle(
                color = Color(0xFFAFB1B6),
                radius = radius,
                center = center,
                style = Stroke(width = strokeWidth)
            )

            // Progress arc
            val sweepAngle = animatedProgress * 360f
            val progressColor = Color(0xFF000000)

            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = strokeWidthForeground, cap = StrokeCap.Round)
            )
        }

        // Center content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text =if(hasCheckedIn){
                    "Working hours"
                }else{
                    "Time shows"
                },
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF000000),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text = if (hasCheckedIn)
                    String.format("%02d : %02d", workingTime.hours, workingTime.minutes)
                else SimpleDateFormat("HH:mm", Locale.getDefault()).format(currentTime),
                fontSize = 52.sp,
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
*/

/*
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.cos
import kotlin.math.sin

// ViewModel để quản lý state
class CheckInViewModel : ViewModel() {
    private val _checkInTime = mutableStateOf<Date?>(null)
    val checkInTime: State<Date?> = _checkInTime

    private val _currentTime = mutableStateOf(Date())
    val currentTime: State<Date> = _currentTime

    private val _isWorking = mutableStateOf(false)
    val isWorking: State<Boolean> = _isWorking

    init {
        // Cập nhật thời gian mỗi giây
        startTimeUpdater()
    }

    private fun startTimeUpdater() {
        // Trong thực tế, bạn nên sử dụng coroutine scope phù hợp
        // Đây chỉ là ví dụ đơn giản
    }

    fun checkIn() {
        _checkInTime.value = Date()
        _isWorking.value = true
    }

    fun checkOut() {
        _isWorking.value = false
        _checkInTime.value = null
    }

    fun updateCurrentTime() {
        _currentTime.value = Date()
    }

    fun getWorkingTime(): WorkingTime {
        val checkIn = _checkInTime.value ?: return WorkingTime(0, 0, 0, 0)
        val current = _currentTime.value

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
fun CheckInApp(viewModel: CheckInViewModel = viewModel()) {
    // Cập nhật thời gian mỗi giây
    LaunchedEffect(Unit) {
        while (true) {
            viewModel.updateCurrentTime()
            delay(1000)
        }
    }

    val checkInTime by viewModel.checkInTime
    val currentTime by viewModel.currentTime
    val isWorking by viewModel.isWorking
    val workingTime = viewModel.getWorkingTime()

    // Tính phần trăm tiến trình (8 giờ = 480 phút = 100%)
    val standardWorkMinutes = 480
    val progressPercentage = (workingTime.totalMinutes.toFloat() / standardWorkMinutes * 100f).coerceAtMost(100f)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Check-in App",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // Vòng tiến trình
            CircularProgressIndicator(
                progress = progressPercentage,
                workingTime = workingTime,
                modifier = Modifier.padding(32.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Thông tin thời gian
            if (checkInTime != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Thông tin ca làm việc",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Check-in",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(checkInTime),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Hiện tại",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(currentTime),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Tiến trình: ${String.format("%.1f", progressPercentage)}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (progressPercentage >= 100f) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Thống kê chi tiết
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Thống kê chi tiết",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatItem("Giờ", workingTime.hours.toString())
                            StatItem("Phút", workingTime.minutes.toString())
                            StatItem("Giây", workingTime.seconds.toString())
                            StatItem("Tổng phút", workingTime.totalMinutes.toString())
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Nút Check-in/Check-out
            if (!isWorking) {
                Button(
                    onClick = { viewModel.checkIn() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 32.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = "CHECK IN",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Button(
                    onClick = { viewModel.checkOut() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 32.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF44336)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = "CHECK OUT",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun CircularProgressIndicator(
    progress: Float,
    workingTime: WorkingTime,
    modifier: Modifier = Modifier,
    size: Int = 200,
    strokeWidth: Float = 12f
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
            val progressColor = if (progress >= 100f) Color(0xFF4CAF50) else Color(0xFF2196F3)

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
                text = String.format("%02d:%02d", workingTime.hours, workingTime.minutes),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "working hours",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${String.format("%.0f", progress)}%",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = if (progress >= 100f) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun CheckInTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF2196F3),
            primaryContainer = Color(0xFFE3F2FD),
            secondary = Color(0xFF03DAC6),
            background = Color(0xFFFAFAFA),
            surface = Color.White,
            onPrimary = Color.White,
            onSecondary = Color.Black,
            onBackground = Color.Black,
            onSurface = Color.Black,
        ),
        content = content
    )
}*/

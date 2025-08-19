package com.example.idfaceapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.idfaceapp.presentation.screens.AccountScreen2
import com.example.idfaceapp.presentation.screens.AverangeWokingHours
import com.example.idfaceapp.presentation.screens.CameraScreen
import com.example.idfaceapp.presentation.screens.CheckInApp
import com.example.idfaceapp.presentation.screens.HistoryScreen
import com.example.idfaceapp.presentation.screens.LateWorkingHours
import com.example.idfaceapp.presentation.screens.LoginScreen
import com.example.idfaceapp.presentation.screens.PhotoInputScreen
import com.example.idfaceapp.presentation.screens.RegisterScreen
import com.example.idfaceapp.presentation.screens.SplashScreen
//import com.example.idfaceapp.presentation.viewmodels.RegisterViewModel


@Composable
fun AppNavigation(navController: NavHostController) {
    //val viewModel: MovieViewModel = viewModel()
    // QUAN TRỌNG: Tạo một instance ViewModel duy nhất cho toàn bộ navigation graph
//    val registerViewModel: RegisterViewModel = viewModel(
//        factory = DependencyInjection.provideRegisterViewModelFactory()
//    )
    NavHost(navController = navController, startDestination = "splash") {//splash
        composable("splash") { SplashScreen(navController = navController) }
        composable("login") { LoginScreen(navController = navController) }
        composable("account") { AccountScreen2(navController = navController) }
        composable("Home_Opening"){CheckInApp(navController = navController) }
        composable("History"){HistoryScreen(navController = navController) }
        composable("AverageWorkingHours"){AverangeWokingHours(navController = navController) }
        composable("LateWorkingHours"){LateWorkingHours(navController = navController) }

        composable("register") {
            // Truyền cùng một instance ViewModel
            RegisterScreen(
                navController = navController,
//                viewModel = registerViewModel
            )
        }

        composable("PhotoInput") {
            // Truyền cùng một instance ViewModel để có thể nhận dữ liệu
            PhotoInputScreen(
                navController = navController,
//                viewModel = registerViewModel
            )
        }
    }
}
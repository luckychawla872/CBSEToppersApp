package com.cbsetoppers

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cbsetoppers.ui.screens.HomeScreen
import com.cbsetoppers.ui.screens.PdfViewerScreen
import com.cbsetoppers.ui.screens.VideoPlayerScreen
import com.cbsetoppers.ui.theme.CBSEToppersTheme

import com.cbsetoppers.data.HistoryTracker
import com.cbsetoppers.ui.screens.OnboardingScreen
import androidx.compose.ui.platform.LocalContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CBSEToppersTheme {
                val navController = rememberNavController()
                val context = LocalContext.current
                val startDest = if (HistoryTracker.isOnboardingComplete(context)) "home" else "onboarding"

                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = startDest
                    ) {
                        composable("onboarding") {
                            OnboardingScreen(navController)
                        }
                        composable("home") {
                            HomeScreen(navController)
                        }
                        composable(
                            route = "pdf_viewer/{materialId}",
                            arguments = listOf(navArgument("materialId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val materialId = backStackEntry.arguments?.getString("materialId")
                            PdfViewerScreen(navController, materialId)
                        }
                        composable(
                            route = "video_player/{videoId}",
                            arguments = listOf(navArgument("videoId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val videoId = backStackEntry.arguments?.getString("videoId")
                            VideoPlayerScreen(navController, videoId)
                        }
                    }
                }
            }
        }
    }
}

package com.aknooniran.app.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.aknooniran.app.ui.WelcomeScreen
import com.aknooniran.app.ui.VideoPlayerScreen
import com.aknooniran.app.ui.LogoEditorScreen
import com.aknooniran.app.ui.CompressionScreen
import com.aknooniran.app.data.DataStoreManager

@Composable
fun AppNavigation(dataStoreManager: DataStoreManager) {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = "welcome"
    ) {
        composable("welcome") {
            WelcomeScreen(
                onVideoSelected = { uri ->
                    navController.navigate("player/${Uri.encode(uri.toString())}")
                }
            )
        }
        
        composable(
            route = "player/{videoUri}",
            arguments = listOf(
                navArgument("videoUri") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val videoUriString = backStackEntry.arguments?.getString("videoUri") ?: return@composable
            val videoUri = Uri.parse(Uri.decode(videoUriString))
            
            VideoPlayerScreen(
                videoUri = videoUri,
                onNavigateToLogoEditor = {
                    navController.navigate("logo_editor/${Uri.encode(videoUriString)}")
                },
                onNavigateToCompression = {
                    navController.navigate("compression/${Uri.encode(videoUriString)}")
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = "logo_editor/{videoUri}",
            arguments = listOf(
                navArgument("videoUri") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val videoUriString = backStackEntry.arguments?.getString("videoUri") ?: return@composable
            val videoUri = Uri.parse(Uri.decode(videoUriString))
            
            LogoEditorScreen(
                videoUri = videoUri,
                dataStoreManager = dataStoreManager,
                onConfirm = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = "compression/{videoUri}",
            arguments = listOf(
                navArgument("videoUri") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val videoUriString = backStackEntry.arguments?.getString("videoUri") ?: return@composable
            val videoUri = Uri.parse(Uri.decode(videoUriString))
            
            CompressionScreen(
                videoUri = videoUri,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

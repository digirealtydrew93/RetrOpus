package com.arklite.emulator.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.arklite.emulator.ui.screens.about.AboutScreen
import com.arklite.emulator.ui.screens.emulator.EmulatorScreen
import com.arklite.emulator.ui.screens.library.GameDetailScreen
import com.arklite.emulator.ui.screens.library.LibraryScreen
import com.arklite.emulator.ui.screens.onboarding.OnboardingScreen
import com.arklite.emulator.ui.screens.settings.SettingsScreen
import com.arklite.emulator.ui.screens.splash.SplashScreen

@Composable
fun ArkLiteNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Splash.route,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Splash Screen
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToOnboarding = {
                    navController.navigate(Screen.Onboarding.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToLibrary = {
                    navController.navigate(Screen.Library.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        
        // Onboarding Flow
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onComplete = {
                    navController.navigate(Screen.Library.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }
        
        // Main Screens
        composable(Screen.Library.route) {
            LibraryScreen(
                onGameSelected = { gameId ->
                    navController.navigate(Screen.GameDetail.createRoute(gameId))
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }
        
        composable(
            route = Screen.GameDetail.route,
            arguments = listOf(navArgument("gameId") { type = NavType.StringType })
        ) { backStackEntry ->
            val gameId = backStackEntry.arguments?.getString("gameId") ?: return@composable
            GameDetailScreen(
                gameId = gameId,
                onPlayClick = { 
                    navController.navigate(Screen.Emulator.createRoute(gameId))
                },
                onBackClick = { navController.navigateUp() }
            )
        }
        
        composable(
            route = Screen.Emulator.route,
            arguments = listOf(navArgument("gameId") { type = NavType.StringType })
        ) { backStackEntry ->
            val gameId = backStackEntry.arguments?.getString("gameId") ?: return@composable
            EmulatorScreen(
                gameId = gameId,
                onBackClick = { navController.navigateUp() }
            )
        }
        
        composable(Screen.Settings.route) {
            SettingsScreen(
                onBackClick = { navController.navigateUp() },
                onAboutClick = {
                    navController.navigate(Screen.About.route)
                }
            )
        }
        
        composable(Screen.About.route) {
            AboutScreen(
                onBackClick = { navController.navigateUp() }
            )
        }
    }
}

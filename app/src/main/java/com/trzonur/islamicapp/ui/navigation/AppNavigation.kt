package com.trzonur.islamicapp.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.trzonur.islamicapp.ui.home.HomeScreen
import com.trzonur.islamicapp.ui.onboarding.OnboardingScreen
import com.trzonur.islamicapp.ui.onboarding.OnboardingViewModel
import com.trzonur.islamicapp.ui.quran.JuzDetailScreen
import com.trzonur.islamicapp.ui.quran.SurahDetailScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument

private const val ROUTE_HOME = "home"
private const val ROUTE_ONBOARDING = "onboarding"

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    onboardingViewModel: OnboardingViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val startDestination by onboardingViewModel.startDestination.collectAsState()
    val isLoading by onboardingViewModel.isLoading.collectAsState()

    if (isLoading) {
        // Show blank screen or splash while determining start destination
        Surface(modifier = Modifier.fillMaxSize()) {}
        return
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(ROUTE_ONBOARDING) {
            OnboardingScreen(
                onNavigateToHome = {
                    navController.navigate(ROUTE_HOME) {
                        popUpTo(ROUTE_ONBOARDING) { inclusive = true }
                    }
                }
            )
        }
        composable(ROUTE_HOME) {
            HomeScreen(
                onNavigateToSurah = { surahNumber, surahName ->
                    navController.navigate("surah_detail/$surahNumber/$surahName")
                },
                onNavigateToJuz = { juzNumber ->
                    navController.navigate("juz_detail/$juzNumber")
                }
            )
        }
        composable(
            route = "surah_detail/{surahNumber}/{surahName}",
            arguments = listOf(
                navArgument("surahNumber") { type = NavType.IntType },
                navArgument("surahName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val surahNumber = backStackEntry.arguments?.getInt("surahNumber") ?: 1
            val surahName = backStackEntry.arguments?.getString("surahName") ?: ""
            SurahDetailScreen(
                surahNumber = surahNumber,
                surahName = surahName,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "juz_detail/{juzNumber}",
            arguments = listOf(
                navArgument("juzNumber") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val juzNumber = backStackEntry.arguments?.getInt("juzNumber") ?: 1
            JuzDetailScreen(
                juzNumber = juzNumber,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

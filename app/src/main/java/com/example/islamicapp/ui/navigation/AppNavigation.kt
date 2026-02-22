package com.example.islamicapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.islamicapp.IslamicApplication
import com.example.islamicapp.data.OnboardingPreferences
import com.example.islamicapp.ui.home.HomeScreen
import com.example.islamicapp.ui.onboarding.OnboardingScreen

private const val ROUTE_ONBOARDING = "onboarding"
private const val ROUTE_HOME = "home"

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val application = context.applicationContext as IslamicApplication
    val repository = application.repository
    val onboardingPreferences = OnboardingPreferences(context)
    val navController = rememberNavController()
    val startDestination: String = if (onboardingPreferences.isOnboardingCompleted()) {
        ROUTE_HOME
    } else {
        ROUTE_ONBOARDING
    }
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(ROUTE_ONBOARDING) {
            OnboardingScreen(
                onCompleted = {
                    onboardingPreferences.markOnboardingCompleted()
                    navController.navigate(ROUTE_HOME) {
                        popUpTo(ROUTE_ONBOARDING) { inclusive = true }
                    }
                }
            )
        }
        composable(ROUTE_HOME) {
            HomeScreen()
        }
    }
}

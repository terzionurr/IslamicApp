package com.example.islamicapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.islamicapp.ui.navigation.AppNavigation
import com.example.islamicapp.ui.theme.IslamicAppTheme
import com.example.islamicapp.notification.NotificationHelper
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Notification Channels
        NotificationHelper(this)

        enableEdgeToEdge()
        setContent {
            IslamicAppTheme {
                AppNavigation()
            }
        }
    }
}
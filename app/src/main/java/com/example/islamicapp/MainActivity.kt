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

import androidx.lifecycle.lifecycleScope
import com.example.islamicapp.data.repository.DuaRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var notificationHelper: NotificationHelper

    @Inject
    lateinit var duaRepository: DuaRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Notification channels are created in NotificationHelper.init
        // When Hilt injects it, the unit block runs.
        
        // TEK SEFERLİK VERİ YÜKLEME (Migration)
        lifecycleScope.launch {
            duaRepository.seedFirestore()
        }

        enableEdgeToEdge()
        setContent {
            IslamicAppTheme {
                AppNavigation()
            }
        }
    }
}
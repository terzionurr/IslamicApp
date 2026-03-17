package com.trzonur.islamicapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.trzonur.islamicapp.ui.navigation.AppNavigation
import com.trzonur.islamicapp.ui.theme.IslamicAppTheme
import com.trzonur.islamicapp.notification.NotificationHelper

import androidx.lifecycle.lifecycleScope
import com.trzonur.islamicapp.data.repository.DuaRepository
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
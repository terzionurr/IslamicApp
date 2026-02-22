package com.example.islamicapp

import android.app.Application
import com.example.islamicapp.data.local.database.IslamicDatabase
import com.example.islamicapp.repository.ReligiousEventRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class IslamicApplication : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}

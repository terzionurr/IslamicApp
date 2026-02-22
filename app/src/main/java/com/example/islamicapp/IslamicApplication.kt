package com.example.islamicapp

import android.app.Application
import com.example.islamicapp.data.local.database.IslamicDatabase
import com.example.islamicapp.repository.ReligiousEventRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class IslamicApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob())

    val database by lazy { IslamicDatabase.getDatabase(this, applicationScope) }
    val repository by lazy { ReligiousEventRepository(database.religiousEventDao()) }
}

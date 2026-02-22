package com.example.islamicapp.repository

import com.example.islamicapp.data.local.dao.ReligiousEventDao
import com.example.islamicapp.data.local.entity.ReligiousEvent
import kotlinx.coroutines.flow.Flow

class ReligiousEventRepository(private val religiousEventDao: ReligiousEventDao) {
    val allEvents: Flow<List<ReligiousEvent>> = religiousEventDao.getAllEvents()

    // No insert needed as data is pre-populated, but included as per plan/pattern
    // suspend fun insert(event: ReligiousEvent) {
    //     religiousEventDao.insertAll(listOf(event))
    // }
}

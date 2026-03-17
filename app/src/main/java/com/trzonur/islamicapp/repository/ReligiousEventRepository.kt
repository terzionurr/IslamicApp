package com.trzonur.islamicapp.repository

import com.trzonur.islamicapp.data.local.dao.ReligiousEventDao
import com.trzonur.islamicapp.data.local.entity.ReligiousEvent
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReligiousEventRepository @Inject constructor(
    private val religiousEventDao: ReligiousEventDao
) {
    val allEvents: Flow<List<ReligiousEvent>> = religiousEventDao.getAllEvents()

    suspend fun insert(event: ReligiousEvent) {
        religiousEventDao.insert(event)
    }

    suspend fun deleteAll() {
        religiousEventDao.deleteAll()
    }
}

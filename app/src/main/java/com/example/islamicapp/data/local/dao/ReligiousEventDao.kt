package com.example.islamicapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.islamicapp.data.local.entity.ReligiousEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface ReligiousEventDao {
    @Query("SELECT * FROM religious_events ORDER BY id ASC")
    fun getAllEvents(): Flow<List<ReligiousEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<ReligiousEvent>)
}

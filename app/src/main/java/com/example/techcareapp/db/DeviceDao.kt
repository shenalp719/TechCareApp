package com.example.techcareapp.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {
    @Insert
    suspend fun insert(device: Device)

    @Query("SELECT * FROM device")
    fun getAll(): Flow<List<Device>>
}
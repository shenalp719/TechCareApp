package com.example.techcareapp.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceDao {
    @Insert
    suspend fun insert(service: Service)

    @Query("SELECT * FROM service")
    fun getAll(): Flow<List<Service>>
}
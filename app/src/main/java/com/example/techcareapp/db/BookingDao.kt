package com.example.techcareapp.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingDao {

    @Insert
    suspend fun insert(booking: Booking): Long

    @Query("SELECT * FROM booking WHERE userId = :userId")
    fun getByUser(userId: Int): Flow<List<Booking>>

    @Query("SELECT * FROM booking")
    fun getAll(): Flow<List<Booking>>

    @Update
    suspend fun update(booking: Booking)

    @Query("DELETE FROM booking WHERE userId = :userId")
    suspend fun deleteByUserId(userId: Int)

    @Query("DELETE FROM booking WHERE id = :bookingId")
    suspend fun deleteById(bookingId: Int)
}
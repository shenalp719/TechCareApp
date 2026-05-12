package com.example.techcareapp.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert
    suspend fun insert(user: User)

    @Query("SELECT * FROM user WHERE email = :email LIMIT 1")
    suspend fun getByEmail(email: String): User?

    @Query("SELECT * FROM user WHERE email = :email AND password = :password LIMIT 1")
    suspend fun getByEmailAndPassword(email: String, password: String): User?

    @Query("SELECT * FROM user WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): User?

    @Update
    suspend fun update(user: User)

    @Query("SELECT * FROM user")
    fun getAllUsers(): Flow<List<User>>

    @Delete
    suspend fun delete(user: User)

    @Query("DELETE FROM user WHERE id = :userId")
    suspend fun deleteById(userId: Int)
}
package com.example.techcareapp.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val email: String,
    val phone: String,
    val name: String,
    val password: String,
    val address: String = "",
    val profilePhotoUri: String? = null,
    val role: String = "user"
)
package com.example.techcareapp.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "booking")
data class Booking(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val deviceType: String,
    val issue: String,
    val photoUri: String? = null,
    val method: String,
    val date: String,
    val status: String = "Pending",
    val branch: String? = null,
    val rating: Int = 0,
    val feedback: String = ""
)
package com.example.techcareapp.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [User::class, Device::class, Booking::class, Service::class],
    version = 3,  // Changed from 2 to 3
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun deviceDao(): DeviceDao
    abstract fun bookingDao(): BookingDao
    abstract fun serviceDao(): ServiceDao
}
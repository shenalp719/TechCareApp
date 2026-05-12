package com.example.techcareapp

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import java.util.Calendar

object NotificationUtils {

    fun scheduleReminder(context: Context, date: String, bookingId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Create the PendingIntent
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("booking_id", bookingId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            bookingId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            val parts = date.split("-")
            if (parts.size != 3) {
                Toast.makeText(context, "Invalid date format", Toast.LENGTH_SHORT).show()
                return
            }
            try {
                set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt(), 9, 0, 0)
                add(Calendar.DAY_OF_YEAR, -1) // Reminder 1 day before
                set(Calendar.MILLISECOND, 0) // Clean milliseconds
            } catch (e: Exception) {
                Toast.makeText(context, "Error parsing date", Toast.LENGTH_SHORT).show()
                return
            }
        }

        val reminderTime = calendar.timeInMillis

        // Check if the reminder time is in the future
        if (reminderTime <= System.currentTimeMillis()) {
            return
        }

        // Handle exact alarm permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                // Permission granted — safe to use setExact
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, reminderTime, pendingIntent)
                showToast(context, "Reminder scheduled for 9 AM, 1 day before appointment")
            } else {
                // Permission NOT granted — ask user to enable it
                showToast(context, "Please allow 'Alarms & reminders' permission for exact timing")
                try {
                    val settingsIntent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    context.startActivity(settingsIntent)
                } catch (e: Exception) {

                    showToast(context, "Go to Settings > Apps > Special access > Alarms & reminders")
                }
                alarmManager.set(AlarmManager.RTC_WAKEUP, reminderTime, pendingIntent)
            }
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, reminderTime, pendingIntent)
            showToast(context, "Reminder scheduled")
        }
    }

    // Helper function to show toast safely
    private fun showToast(context: Context, message: String) {
        try {
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            // Ignore if context is invalid
        }
    }
}
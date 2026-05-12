package com.example.techcareapp

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.asLiveData
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.techcareapp.db.DatabaseProvider
import com.example.techcareapp.db.User
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AdminActivity : AppCompatActivity() {

    private lateinit var db: com.example.techcareapp.db.AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        db = DatabaseProvider.getDatabase(this)
        val bookingDao = db.bookingDao()  // ← Get DAO once

        // Bookings RecyclerView
        val bookingsRecycler = findViewById<RecyclerView>(R.id.admin_bookings_recycler)
        bookingsRecycler.layoutManager = LinearLayoutManager(this)

        db.bookingDao().getAll().asLiveData().observe(this) { bookings ->
            val adapter = BookingAdapter(bookings, { booking ->
                CoroutineScope(Dispatchers.IO).launch {
                    db.bookingDao().update(booking.copy(status = "Completed"))
                    runOnUiThread {
                        Toast.makeText(this@AdminActivity, "Booking marked as Completed", Toast.LENGTH_SHORT).show()
                    }
                }
            }, bookingDao)

            bookingsRecycler.adapter = adapter
        }

        // Users RecyclerView
        val usersRecycler = findViewById<RecyclerView>(R.id.admin_users_recycler)
        usersRecycler.layoutManager = LinearLayoutManager(this)

        db.userDao().getAllUsers().asLiveData().observe(this) { users ->
            val adapter = UserAdapter(users,
                onClick = { user ->
                    Toast.makeText(this, "Selected user: ${user.name} (${user.role})", Toast.LENGTH_SHORT).show()
                },
                onLongClick = { user ->
                    AlertDialog.Builder(this)
                        .setTitle("Delete User")
                        .setMessage("Are you sure you want to delete ${user.name}? This cannot be undone.")
                        .setPositiveButton("Delete") { _, _ ->
                            CoroutineScope(Dispatchers.IO).launch {
                                // Prevent self-delete (admin)
                                if (user.role == "admin" && user.email == "admin@techcare.com") {
                                    runOnUiThread {
                                        Toast.makeText(this@AdminActivity, "Cannot delete main admin account!", Toast.LENGTH_SHORT).show()
                                    }
                                    return@launch
                                }

                                // Delete user and all their bookings
                                db.userDao().delete(user)
                                db.bookingDao().deleteByUserId(user.id)

                                runOnUiThread {
                                    Toast.makeText(this@AdminActivity, "User ${user.name} deleted", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                }
            )
            usersRecycler.adapter = adapter
        }

        // Add User Button
        findViewById<Button>(R.id.btn_add_user)?.setOnClickListener {
            showAddUserDialog()
        }

        // Logout button
        findViewById<Button>(R.id.btn_logout)?.setOnClickListener {
            val intent = Intent(this, AuthActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun showAddUserDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_user, null)
        val editName = dialogView.findViewById<TextInputEditText>(R.id.edit_name)
        val editEmail = dialogView.findViewById<TextInputEditText>(R.id.edit_email)
        val editPhone = dialogView.findViewById<TextInputEditText>(R.id.edit_phone)
        val editPassword = dialogView.findViewById<TextInputEditText>(R.id.edit_password)
        val spinnerRole = dialogView.findViewById<AutoCompleteTextView>(R.id.spinner_role)

        // Setup role dropdown
        val roles = arrayOf("user", "admin")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, roles)
        spinnerRole.setAdapter(adapter)
        spinnerRole.setText("user", false)  // Default to user

        AlertDialog.Builder(this)
            .setTitle("Add New User")
            .setView(dialogView)
            .setPositiveButton("Add User") { _, _ ->
                val name = editName.text.toString().trim()
                val email = editEmail.text.toString().trim()
                val phone = editPhone.text.toString().trim()
                val password = editPassword.text.toString().trim()
                val role = spinnerRole.text.toString().trim()

                if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty() || role.isEmpty()) {
                    Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                CoroutineScope(Dispatchers.IO).launch {
                    // Check if email exists
                    val existing = db.userDao().getByEmail(email)
                    if (existing != null) {
                        runOnUiThread {
                            Toast.makeText(this@AdminActivity, "Email already exists!", Toast.LENGTH_SHORT).show()
                        }
                        return@launch
                    }

                    // Create new user
                    val newUser = User(
                        email = email,
                        phone = phone,
                        name = name,
                        password = password,
                        role = role
                    )
                    db.userDao().insert(newUser)

                    runOnUiThread {
                        Toast.makeText(this@AdminActivity, "User $name added successfully!", Toast.LENGTH_LONG).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
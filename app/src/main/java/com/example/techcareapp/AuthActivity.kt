package com.example.techcareapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.techcareapp.db.DatabaseProvider
import com.example.techcareapp.db.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AuthActivity : AppCompatActivity() {

    private lateinit var db: com.example.techcareapp.db.AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)

        db = DatabaseProvider.getDatabase(this)

        // Auto-create admin if not exists (runs once)
        CoroutineScope(Dispatchers.IO).launch {
            val adminEmail = "admin@techcare.com"
            val admin = db.userDao().getByEmail(adminEmail)
            if (admin == null) {
                val newAdmin = User(
                    email = adminEmail,
                    phone = "0000000000",
                    name = "Admin",
                    password = "admin",
                    role = "admin"
                )
                db.userDao().insert(newAdmin)
                withContext(Dispatchers.Main) {
                    // Toast.makeText(this@AuthActivity, "Admin created", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
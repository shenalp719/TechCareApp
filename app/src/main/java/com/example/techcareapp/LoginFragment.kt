package com.example.techcareapp

import androidx.appcompat.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.techcareapp.db.DatabaseProvider
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginFragment : Fragment() {

    private lateinit var db: com.example.techcareapp.db.AppDatabase

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.fragment_login, container, false)

        db = DatabaseProvider.getDatabase(requireContext())

        val emailInput = view.findViewById<TextInputEditText>(R.id.email)
        val passwordInput = view.findViewById<TextInputEditText>(R.id.password)
        val loginBtn = view.findViewById<Button>(R.id.login_btn)
        val registerLink = view.findViewById<TextView>(R.id.register_link)
        val forgotPassword = view.findViewById<TextView>(R.id.forgot_password)

        loginBtn.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            CoroutineScope(Dispatchers.IO).launch {
                val user = db.userDao().getByEmailAndPassword(email, password)
                if (user != null) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(requireContext(), "Login successful!", Toast.LENGTH_SHORT).show()

                        // Check role and redirect
                        val intent = if (user.role == "admin") {
                            Intent(requireContext(), AdminActivity::class.java)
                        } else {
                            Intent(requireContext(), MainActivity::class.java)
                        }
                        intent.putExtra("user_id", user.id)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(requireContext(), "Invalid email or password", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        registerLink.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }

        forgotPassword.setOnClickListener {
            val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_forgot_password, null)
            val emailEdit = dialogView.findViewById<TextInputEditText>(R.id.forgot_email)
            val newPassEdit = dialogView.findViewById<TextInputEditText>(R.id.forgot_new_password)

            AlertDialog.Builder(requireContext())
                .setTitle("Reset Password")
                .setView(dialogView)
                .setPositiveButton("Reset") { _, _ ->
                    val email = emailEdit.text.toString().trim()
                    val newPass = newPassEdit.text.toString().trim()
                    if (email.isEmpty() || newPass.isEmpty()) {
                        Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
                    } else {
                        CoroutineScope(Dispatchers.IO).launch {
                            val user = db.userDao().getByEmail(email)
                            if (user != null) {
                                db.userDao().update(user.copy(password = newPass))
                                withContext(Dispatchers.Main) {
                                    Toast.makeText(requireContext(), "Password reset successfully!", Toast.LENGTH_LONG).show()
                                }
                            } else {
                                withContext(Dispatchers.Main) {
                                    Toast.makeText(requireContext(), "Email not found", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        return view
    }
}
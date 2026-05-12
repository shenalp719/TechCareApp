package com.example.techcareapp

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
import com.example.techcareapp.db.User
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterFragment : Fragment() {

    private lateinit var db: com.example.techcareapp.db.AppDatabase

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_register, container, false)

        db = DatabaseProvider.getDatabase(requireContext())

        val nameInput = view.findViewById<TextInputEditText>(R.id.name)
        val emailInput = view.findViewById<TextInputEditText>(R.id.email)
        val phoneInput = view.findViewById<TextInputEditText>(R.id.phone)
        val passwordInput = view.findViewById<TextInputEditText>(R.id.password)
        val confirmPasswordInput = view.findViewById<TextInputEditText>(R.id.confirm_password)
        val registerBtn = view.findViewById<Button>(R.id.register_btn)
        val loginLink = view.findViewById<TextView>(R.id.login_link)

        registerBtn.setOnClickListener {
            val name = nameInput.text.toString().trim()
            val email = emailInput.text.toString().trim()
            val phone = phoneInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()
            val confirmPassword = confirmPasswordInput.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(requireContext(), "Passwords do not match!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            CoroutineScope(Dispatchers.IO).launch {
                val existingUser = db.userDao().getByEmail(email)
                if (existingUser != null) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(requireContext(), "Email already registered!", Toast.LENGTH_SHORT).show()
                    }
                    return@launch
                }

                val newUser = User(email = email, phone = phone, name = name, password = password, role = "user")
                db.userDao().insert(newUser)

                val registeredUser = db.userDao().getByEmail(email)

                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Account created successfully!\nNow please login.", Toast.LENGTH_LONG).show()

                    // Clear all fields
                    nameInput.text?.clear()
                    emailInput.text?.clear()
                    phoneInput.text?.clear()
                    passwordInput.text?.clear()
                    confirmPasswordInput.text?.clear()

                    // Back to Login screen
                    findNavController().popBackStack()
                }
            }
        }

        loginLink.setOnClickListener {
            requireActivity().onBackPressed()
        }

        return view
    }
}
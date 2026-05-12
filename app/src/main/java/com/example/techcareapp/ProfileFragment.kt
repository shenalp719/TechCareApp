package com.example.techcareapp

import com.google.android.material.switchmaterial.SwitchMaterial
import android.widget.Switch
import androidx.appcompat.app.AppCompatDelegate
import android.content.Context
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.example.techcareapp.db.DatabaseProvider
import com.squareup.picasso.Picasso
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileFragment : Fragment() {

    private lateinit var db: com.example.techcareapp.db.AppDatabase
    private var profilePhotoUri: Uri? = null
    private lateinit var pickImageLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                profilePhotoUri = result.data?.data
                Toast.makeText(requireContext(), "Photo selected", Toast.LENGTH_SHORT).show()
                view?.findViewById<ImageView>(R.id.profile_photo)?.setImageURI(profilePhotoUri)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        db = DatabaseProvider.getDatabase(requireContext())

        val nameEdit = view.findViewById<TextInputEditText>(R.id.profile_name)
        val emailEdit = view.findViewById<TextInputEditText>(R.id.profile_email)
        val phoneEdit = view.findViewById<TextInputEditText>(R.id.profile_phone)
        val addressEdit = view.findViewById<TextInputEditText>(R.id.profile_address)
        val updateBtn = view.findViewById<Button>(R.id.update_profile_btn)
        val uploadPhotoBtn = view.findViewById<Button>(R.id.upload_profile_photo)
        val profilePhoto = view.findViewById<ImageView>(R.id.profile_photo)

        val userId = requireActivity().intent.getIntExtra("user_id", 1)

        // Load user data
        CoroutineScope(Dispatchers.IO).launch {
            val user = db.userDao().getById(userId)
            withContext(Dispatchers.Main) {
                if (user != null) {
                    nameEdit.setText(user.name)
                    emailEdit.setText(user.email)
                    phoneEdit.setText(user.phone)
                    addressEdit.setText(user.address)
                    if (user.profilePhotoUri != null) {
                        Picasso.get().load(Uri.parse(user.profilePhotoUri)).into(profilePhoto)
                    }
                } else {
                    Toast.makeText(requireContext(), "User not found", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Upload photo
        uploadPhotoBtn.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            pickImageLauncher.launch(intent)
        }

        // Update button
        updateBtn.setOnClickListener {
            val newName = nameEdit.text.toString().trim()
            val newPhone = phoneEdit.text.toString().trim()
            val newAddress = addressEdit.text.toString().trim()

            if (newName.isEmpty() || newPhone.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill name and phone", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            CoroutineScope(Dispatchers.IO).launch {
                val user = db.userDao().getById(userId)
                if (user != null) {
                    val updatedUser = user.copy(
                        name = newName,
                        phone = newPhone,
                        address = newAddress,
                        profilePhotoUri = profilePhotoUri?.toString()
                    )
                    db.userDao().update(updatedUser)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(requireContext(), "Profile updated!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        val themeSwitch = view.findViewById<com.google.android.material.switchmaterial.SwitchMaterial>(R.id.theme_switch)

        val sharedPrefs = requireActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val isDark = sharedPrefs.getBoolean("dark_mode", false)
        themeSwitch.isChecked = isDark
        if (isDark) AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        else AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        themeSwitch.setOnCheckedChangeListener { _, isChecked ->
            with(sharedPrefs.edit()) {
                putBoolean("dark_mode", isChecked)
                apply()
            }
            if (isChecked) AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            else AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }

        return view
    }
}
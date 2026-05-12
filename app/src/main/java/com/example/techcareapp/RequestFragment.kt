package com.example.techcareapp

import androidx.appcompat.app.AlertDialog
import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.techcareapp.db.DatabaseProvider
import com.example.techcareapp.db.Booking
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import com.example.techcareapp.NotificationUtils

class RequestFragment : Fragment() {

    private lateinit var db: com.example.techcareapp.db.AppDatabase
    private var photoUri: Uri? = null
    private lateinit var pickImageLauncher: ActivityResultLauncher<Intent>

    private lateinit var deviceTypeEdit: TextInputEditText
    private lateinit var issueEdit: TextInputEditText
    private lateinit var uploadPhotoBtn: Button
    private lateinit var methodGroup: RadioGroup
    private lateinit var addressLayout: TextInputLayout
    private lateinit var emailLayout: TextInputLayout
    private lateinit var phoneLayout: TextInputLayout
    private lateinit var branchLayout: TextInputLayout
    private lateinit var dateLayout: TextInputLayout
    private lateinit var dateEdit: TextInputEditText
    private lateinit var submitFab: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                photoUri = result.data?.data
                Toast.makeText(requireContext(), "Photo selected", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_request, container, false)

        db = DatabaseProvider.getDatabase(requireContext())

        // Find views
        deviceTypeEdit = view.findViewById(R.id.device_type_edit)
        issueEdit = view.findViewById(R.id.issue_edit)
        uploadPhotoBtn = view.findViewById(R.id.upload_photo)
        methodGroup = view.findViewById(R.id.method_group)
        addressLayout = view.findViewById(R.id.address_layout)
        emailLayout = view.findViewById(R.id.email_layout)
        phoneLayout = view.findViewById(R.id.phone_layout)
        branchLayout = view.findViewById(R.id.branch_layout)
        dateLayout = view.findViewById(R.id.date_layout)
        dateEdit = view.findViewById(R.id.date_edit)
        submitFab = view.findViewById(R.id.submit_fab)


        val userId = requireActivity().intent.getIntExtra("user_id", 1)
        CoroutineScope(Dispatchers.IO).launch {
            val user = db.userDao().getById(userId)
            withContext(Dispatchers.Main) {
                view.findViewById<TextInputEditText>(R.id.address_edit).setText(user?.address ?: "")
                view.findViewById<TextInputEditText>(R.id.email_edit).setText(user?.email ?: "")
                view.findViewById<TextInputEditText>(R.id.phone_edit).setText(user?.phone ?: "")
            }
        }

        // Branch dropdown
        val branches = listOf("Branch 1 - City Center", "Branch 2 - Suburb", "Branch 3 - Downtown")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, branches)
        view.findViewById<AutoCompleteTextView>(R.id.branch_dropdown).setAdapter(adapter)

        // Method selection - show/hide fields
        methodGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.radio_pickup -> {
                    addressLayout.visibility = View.VISIBLE
                    emailLayout.visibility = View.VISIBLE
                    phoneLayout.visibility = View.VISIBLE
                    branchLayout.visibility = View.GONE

                    updateDateLayoutConstraints(R.id.phone_layout)
                }
                R.id.radio_dropoff -> {
                    addressLayout.visibility = View.GONE
                    emailLayout.visibility = View.GONE
                    phoneLayout.visibility = View.GONE
                    branchLayout.visibility = View.VISIBLE

                    updateDateLayoutConstraints(R.id.branch_layout)
                }
            }
        }

        // Date picker
        dateEdit.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            DatePickerDialog(requireContext(), { _, selectedYear, selectedMonth, selectedDay ->
                val selectedDate = String.format("%d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay)
                dateEdit.setText(selectedDate)
            }, year, month, day).show()
        }

        // Upload photo
        uploadPhotoBtn.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            pickImageLauncher.launch(intent)
        }

        // Submit booking
        submitFab.setOnClickListener {
            val deviceType = deviceTypeEdit.text.toString().trim()
            val issue = issueEdit.text.toString().trim()
            val method = if (methodGroup.checkedRadioButtonId == R.id.radio_pickup) "Pickup" else "Drop-off"
            val date = dateEdit.text.toString().trim()
            val selectedBranch = if (method == "Drop-off") {
                view.findViewById<AutoCompleteTextView>(R.id.branch_dropdown).text.toString().takeIf { it.isNotEmpty() }
            } else null

            if (deviceType.isEmpty() || issue.isEmpty() || date.isEmpty() ||
                (method == "Drop-off" && selectedBranch == null)) {
                Toast.makeText(requireContext(), "Please fill all required fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Disable button to prevent double submission
            submitFab.isEnabled = false

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val userId = requireActivity().intent.getIntExtra("user_id", 1)

                    val booking = Booking(
                        userId = userId,
                        deviceType = deviceType,
                        issue = issue,
                        photoUri = photoUri?.toString(),
                        method = method,
                        date = date,
                        branch = selectedBranch,
                        status = "Pending" // optional, if you have this field
                    )

                    // Insert and get the generated ID
                    val bookingId = db.bookingDao().insert(booking)

                    // Schedule reminder using the actual booking ID
                    withContext(Dispatchers.Main) {
                        NotificationUtils.scheduleReminder(requireContext(), date, bookingId.toInt())
                    }

                    withContext(Dispatchers.Main) {
                        Toast.makeText(requireContext(), "Booking submitted successfully!", Toast.LENGTH_LONG).show()

                        // Show payment dialog
                        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_payment, null)
                        AlertDialog.Builder(requireContext())
                            .setTitle("Payment")
                            .setView(dialogView)
                            .setPositiveButton("Pay Now") { _, _ ->
                                Toast.makeText(requireContext(), "Payment successful! Thank you.", Toast.LENGTH_LONG).show()
                                findNavController().popBackStack()
                            }
                            .setNegativeButton("Cancel") { _, _ ->
                                findNavController().popBackStack()
                            }
                            .setCancelable(false)
                            .show()
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(requireContext(), "Error submitting booking: ${e.message}", Toast.LENGTH_LONG).show()
                        submitFab.isEnabled = true
                    }
                }
            }
        }

        return view
    }

    // Helper to update date layout constraints
    private fun updateDateLayoutConstraints(anchorId: Int) {
        val params = dateLayout.layoutParams as ConstraintLayout.LayoutParams
        params.topToBottom = anchorId
        params.topMargin = dpToPx(16)
        dateLayout.layoutParams = params
        dateLayout.requestLayout()
    }

    // Helper function to convert dp to px
    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }
}
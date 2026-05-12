package com.example.techcareapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.techcareapp.db.Booking
import com.example.techcareapp.R
import com.google.android.material.chip.Chip
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.widget.RatingBar
import android.widget.TextView

class BookingAdapter(
    private val bookings: List<Booking>,
    private val onClick: (Booking) -> Unit,
    private val bookingDao: com.example.techcareapp.db.BookingDao
) : RecyclerView.Adapter<BookingAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val device: TextView = view.findViewById(R.id.booking_device)
        val issue: TextView = view.findViewById(R.id.booking_issue)
        val date: TextView = view.findViewById(R.id.booking_date)
        val status: Chip = view.findViewById(R.id.booking_status)
        val ratingBar: RatingBar = view.findViewById(R.id.booking_rating)
        val feedbackLayout: TextInputLayout = view.findViewById(R.id.feedback_layout)
        val feedbackEdit: TextInputEditText = view.findViewById(R.id.feedback_edit)
        val submitBtn: Button = view.findViewById(R.id.submit_rating_btn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_booking, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val booking = bookings[position]

        holder.device.text = booking.deviceType
        holder.issue.text = "Issue: ${booking.issue}"
        holder.date.text = "Date: ${booking.date}"
        holder.status.text = booking.status

        // Status color
        val colorRes = when (booking.status) {
            "Completed" -> android.R.color.holo_green_dark
            "Pending" -> android.R.color.holo_orange_dark
            "Cancelled" -> android.R.color.holo_red_dark
            else -> android.R.color.darker_gray
        }
        holder.status.chipBackgroundColor = ContextCompat.getColorStateList(holder.itemView.context, colorRes)

        holder.itemView.setOnClickListener { onClick(booking) }

        // RATING & FEEDBACK LOGIC
        if (booking.status == "Completed") {
            if (booking.rating > 0) {
                // Already rated → use setters
                holder.ratingBar.setRating(booking.rating.toFloat())
                holder.ratingBar.setIsIndicator(true)
                holder.ratingBar.visibility = View.VISIBLE

                if (booking.feedback.isNotEmpty()) {
                    holder.feedbackEdit.setText(booking.feedback)
                    holder.feedbackEdit.setEnabled(false)
                    holder.feedbackLayout.visibility = View.VISIBLE
                } else {
                    holder.feedbackLayout.visibility = View.GONE
                }
                holder.submitBtn.visibility = View.GONE

            } else {
                // Allow rating → use setters
                holder.ratingBar.setRating(0f)
                holder.ratingBar.setIsIndicator(false)
                holder.ratingBar.visibility = View.VISIBLE
                holder.feedbackLayout.visibility = View.VISIBLE
                holder.feedbackEdit.text?.clear()
                holder.submitBtn.visibility = View.VISIBLE

                holder.submitBtn.setOnClickListener {
                    val selectedRating = holder.ratingBar.rating.toInt()  // Get is fine
                    if (selectedRating == 0) {
                        Toast.makeText(holder.itemView.context, "Please select at least 1 star", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }

                    val feedbackText = holder.feedbackEdit.text.toString().trim()

                    val updatedBooking = booking.copy(rating = selectedRating, feedback = feedbackText)

                    CoroutineScope(Dispatchers.IO).launch {
                        bookingDao.update(updatedBooking)
                        withContext(Dispatchers.Main) {
                            Toast.makeText(holder.itemView.context, "Thank you for your rating! ⭐", Toast.LENGTH_LONG).show()
                            holder.ratingBar.setIsIndicator(true)
                            holder.feedbackEdit.setEnabled(false)
                            holder.submitBtn.visibility = View.GONE
                        }
                    }
                }
            }
        } else {
            holder.ratingBar.visibility = View.GONE
            holder.feedbackLayout.visibility = View.GONE
            holder.submitBtn.visibility = View.GONE
        }
    }

    override fun getItemCount() = bookings.size
}
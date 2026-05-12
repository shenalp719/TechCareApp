package com.example.techcareapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.asLiveData
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.techcareapp.db.AppDatabase
import com.example.techcareapp.db.DatabaseProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BookingsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_bookings, container, false)

        val db = DatabaseProvider.getDatabase(requireContext())
        val bookingDao = db.bookingDao()

        val recycler = view.findViewById<RecyclerView>(R.id.bookings_recycler)
        recycler.layoutManager = LinearLayoutManager(context)

        val userId = activity?.intent?.getIntExtra("user_id", 1) ?: 1

        db.bookingDao().getByUser(userId).asLiveData().observe(viewLifecycleOwner) { bookings ->
            val adapter = BookingAdapter(bookings, { booking ->
            }, bookingDao)

            recycler.adapter = adapter
        }

        CoroutineScope(Dispatchers.IO).launch {
        }

        return view
    }
}
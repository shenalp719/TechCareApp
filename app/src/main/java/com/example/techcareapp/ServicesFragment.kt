package com.example.techcareapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.asLiveData
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.room.Room
import com.example.techcareapp.db.AppDatabase
import com.example.techcareapp.db.DatabaseProvider
import com.example.techcareapp.db.Service
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ServicesFragment : Fragment() {

    private lateinit var db: AppDatabase

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_services, container, false)

        db = DatabaseProvider.getDatabase(requireContext())

        val recycler = view.findViewById<RecyclerView>(R.id.services_recycler)
        recycler.layoutManager = LinearLayoutManager(context)

        // Observe services from DB
        db.serviceDao().getAll().asLiveData().observe(viewLifecycleOwner) { services ->
            if (services.isEmpty()) {

                CoroutineScope(Dispatchers.IO).launch {
                    if (services.isEmpty()) {
                        db.serviceDao().insert(Service(name = "Phone Repair", description = "Screen replacement, battery fix"))
                        db.serviceDao().insert(Service(name = "Laptop Service", description = "Cleaning, OS reinstall"))
                        db.serviceDao().insert(Service(name = "Tablet Repair", description = "Touch screen fix, charging port"))
                        db.serviceDao().insert(Service(name = "Desktop PC Maintenance", description = "Hardware upgrade, virus removal"))
                        db.serviceDao().insert(Service(name = "Smartwatch Repair", description = "Battery replacement, strap fix"))
                        db.serviceDao().insert(Service(name = "Headphone Service", description = "Wire fix, sound issue"))
                        db.serviceDao().insert(Service(name = "Printer Repair", description = "Jam clearance, ink replacement"))
                        db.serviceDao().insert(Service(name = "Camera Service", description = "Lens clean, sensor fix"))
                        db.serviceDao().insert(Service(name = "Drone Repair", description = "Propeller replacement, camera calibration"))
                        db.serviceDao().insert(Service(name = "Gaming Console Fix", description = "Overheating, controller repair"))
                    }
                }
            }

            val adapter = ServiceAdapter(services) {
                findNavController().navigate(R.id.action_servicesFragment_to_requestFragment)
            }
            recycler.adapter = adapter
        }

        return view
    }
}
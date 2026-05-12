package com.example.techcareapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.techcareapp.R
import com.example.techcareapp.db.Service
import android.widget.ImageView
import android.widget.TextView

class ServiceAdapter(
    private val services: List<Service>,
    private val onClick: (Service) -> Unit
) : RecyclerView.Adapter<ServiceAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.service_icon)
        val name: TextView = view.findViewById(R.id.service_name)
        val desc: TextView = view.findViewById(R.id.service_desc)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_service, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val service = services[position]
        holder.name.text = service.name
        holder.desc.text = service.description

        val serviceNameLower = service.name.lowercase()

        val iconRes = when {
            serviceNameLower.contains("phone") || serviceNameLower.contains("smartphone") -> R.drawable.ic_smartphone_repair
            serviceNameLower.contains("laptop") -> R.drawable.ic_laptop_repair
            serviceNameLower.contains("tablet") -> R.drawable.ic_tablet_repair
            serviceNameLower.contains("desktop") || serviceNameLower.contains("pc") -> R.drawable.ic_desktop_maintenance
            serviceNameLower.contains("smartwatch") -> R.drawable.ic_smartwatch_repair
            serviceNameLower.contains("headphone") -> R.drawable.ic_headphone_service
            serviceNameLower.contains("printer") -> R.drawable.ic_printer_repair
            serviceNameLower.contains("camera") -> R.drawable.ic_camera_service
            serviceNameLower.contains("drone") -> R.drawable.ic_drone_repair
            serviceNameLower.contains("gaming") || serviceNameLower.contains("console") -> R.drawable.ic_gaming_console_fix
            else -> R.drawable.ic_logo
        }

        holder.icon.setImageResource(iconRes)

        holder.itemView.setOnClickListener { onClick(service) }
    }

    override fun getItemCount() = services.size
}
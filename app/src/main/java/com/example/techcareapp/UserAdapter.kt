package com.example.techcareapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.example.techcareapp.db.User
import android.widget.TextView
import android.widget.Toast
import com.example.techcareapp.db.DatabaseProvider

class UserAdapter(
    private val users: List<User>,
    private val onClick: (User) -> Unit,
    private val onLongClick: (User) -> Unit  // New: for delete
) : RecyclerView.Adapter<UserAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.user_name)
        val email: TextView = view.findViewById(R.id.user_email)
        val role: TextView = view.findViewById(R.id.user_role)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = users[position]
        holder.name.text = user.name
        holder.email.text = user.email
        holder.role.text = "Role: ${user.role.uppercase()}"

        // Optional: Color coding for admin
        if (user.role == "admin") {
            holder.role.setTextColor(android.graphics.Color.parseColor("#D32F2F"))
        }

        // Click listener
        holder.itemView.setOnClickListener { onClick(user) }

        // Long press for delete
        holder.itemView.setOnLongClickListener {
            onLongClick(user)
            true
        }
    }

    override fun getItemCount() = users.size
}
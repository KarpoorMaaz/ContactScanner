package com.example.contactscanner

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ContactAdapter(private val contacts: List<SavedContact>) :
    RecyclerView.Adapter<ContactAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.txtName)
        val org: TextView = view.findViewById(R.id.txtOrg)
        val email: TextView = view.findViewById(R.id.txtEmail)
        val phone: TextView = view.findViewById(R.id.txtPhone)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contact, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val c = contacts[position]
        holder.name.text = "Name: ${c.name}"
        holder.org.text = "Org: ${c.organization}"
        holder.email.text = "Email: ${c.email}"
        holder.phone.text = "Phone: ${c.phone}"
    }

    override fun getItemCount(): Int = contacts.size
}
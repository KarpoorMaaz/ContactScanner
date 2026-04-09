package com.example.contactscanner

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ExtractedAdapter(
    private val contacts: MutableList<ExtractedContact>,
    private val onValidateRequested: (contact: ExtractedContact, position: Int) -> Unit
) : RecyclerView.Adapter<ExtractedAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.txtName)
        val email: TextView = view.findViewById(R.id.txtEmail)
        val phone: TextView = view.findViewById(R.id.txtPhone)
        val btnSave: Button = view.findViewById(R.id.btnSave)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_extracted_contact, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val c = contacts[position]

        holder.name.text = c.name ?: "-"
        holder.email.text = c.email ?: "-"
        holder.phone.text = c.phone ?: "-"

        // compute stable key and check store
        val key = ContactKeyUtil.keyFor(c.name, c.email, c.phone)
        val alreadySaved = SavedStateStore.isSaved(holder.itemView.context, key) || c.saved

        if (alreadySaved) {
            holder.btnSave.text = "Saved ✅"
            holder.btnSave.isEnabled = false
        } else {
            holder.btnSave.text = "💾  Save Contact"
            holder.btnSave.isEnabled = true
        }

        holder.btnSave.setOnClickListener {
            // disable immediately and delegate to Activity to validate + save
            holder.btnSave.isEnabled = false
            holder.btnSave.text = "Opening..."
            onValidateRequested(c, position)
        }
    }

    override fun getItemCount(): Int = contacts.size

    fun update(newData: List<ExtractedContact>) {
        contacts.clear()
        contacts.addAll(newData)
        notifyDataSetChanged()
    }

    fun markSavedAt(position: Int) {
        if (position in 0 until contacts.size) {
            contacts[position].saved = true
            notifyItemChanged(position)
        }
    }
}
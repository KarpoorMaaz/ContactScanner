package com.example.contactscanner

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SavedContactAdapter(
    private val contacts: MutableList<SavedContact>,
    private val api: ApiService,
    private val onListChanged: ((Int) -> Unit)? = null
) : RecyclerView.Adapter<SavedContactAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtInfo: TextView = view.findViewById(R.id.txtInfo)
        val btnDelete: Button = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater
            .from(parent.context)
            .inflate(R.layout.item_saved_contact, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val contact = contacts[position]

        holder.txtInfo.text =
            "Name: ${contact.name ?: "-"}\nEmail: ${contact.email ?: "-"}\nPhone: ${contact.phone ?: "-"}"

        holder.btnDelete.setOnClickListener {
            // confirmation dialog
            AlertDialog.Builder(holder.itemView.context)
                .setTitle("Delete Contact")
                .setMessage("Are you sure you want to delete this contact?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete") { _, _ ->
                    val currentPos = holder.adapterPosition
                    if (currentPos != RecyclerView.NO_POSITION) {
                        val currentContact = contacts[currentPos]
                        holder.btnDelete.isEnabled = false
                        api.deleteContact(currentContact.id)
                            .enqueue(object : Callback<Map<String, String>> {
                                override fun onResponse(call: Call<Map<String, String>>, response: Response<Map<String, String>>) {
                                    contacts.removeAt(currentPos)
                                    notifyItemRemoved(currentPos)
                                    onListChanged?.invoke(contacts.size)

                                    // unmark saved state by key
                                    val key = ContactKeyUtil.keyFor(currentContact.name, currentContact.email, currentContact.phone)
                                    SavedStateStore.unmarkSaved(holder.itemView.context, key)
                                }

                                override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {
                                    // restore button on failure
                                    holder.btnDelete.isEnabled = true
                                }
                            })
                    }
                }.show()
        }
    }

    override fun getItemCount(): Int = contacts.size
}
package com.example.contactscanner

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
    private val api: ApiService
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
            "Name: ${contact.name}\nEmail: ${contact.email}\nPhone: ${contact.phone}"


        holder.btnDelete.setOnClickListener {
            val currentPos = holder.adapterPosition

            if (currentPos != RecyclerView.NO_POSITION) {
                val currentContact = contacts[currentPos]

                api.deleteContact(currentContact.id)
                    .enqueue(object : Callback<Map<String, String>> {
                        override fun onResponse(
                            call: Call<Map<String, String>>,
                            response: Response<Map<String, String>>
                        ) {
                            contacts.removeAt(currentPos)
                            notifyItemRemoved(currentPos)
                        }

                        override fun onFailure(
                            call: Call<Map<String, String>>,
                            t: Throwable
                        ) { }
                    })
            }
        }
    }

    override fun getItemCount(): Int = contacts.size
}
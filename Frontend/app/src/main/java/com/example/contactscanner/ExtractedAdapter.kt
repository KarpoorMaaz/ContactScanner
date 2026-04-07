package com.example.contactscanner

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ExtractedAdapter(
    private val contacts: MutableList<ExtractedContact>,
    private val api: ApiService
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

        holder.name.text = c.name
        holder.email.text = c.email
        holder.phone.text = c.phone

        holder.btnSave.setOnClickListener {
            api.saveContact(
                SavedContact(
                    name = c.name,
                    organization = c.designation,
                    email = c.email,
                    phone = c.phone
                )
            ).enqueue(object : Callback<Map<String, String>> {
                override fun onResponse(
                    call: Call<Map<String, String>>,
                    response: Response<Map<String, String>>
                ) {
                    Toast.makeText(
                        holder.itemView.context,
                        "Contact saved!",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {
                    Toast.makeText(
                        holder.itemView.context,
                        "Save failed: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
        }
    }

    override fun getItemCount(): Int = contacts.size

    fun update(newData: List<ExtractedContact>) {
        contacts.clear()
        contacts.addAll(newData)
        notifyDataSetChanged()
    }
}

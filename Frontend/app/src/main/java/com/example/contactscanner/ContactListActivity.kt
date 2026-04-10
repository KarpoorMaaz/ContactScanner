package com.example.contactscanner

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ContactListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var txtEmpty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contact_list)

        // Initialize views
        recyclerView = findViewById(R.id.recyclerSaved)
        txtEmpty = findViewById(R.id.txtEmpty)

        recyclerView.layoutManager = LinearLayoutManager(this)

        // Retrofit setup
        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:5000/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(ApiService::class.java)

        // Fetch saved contacts
        api.getContacts().enqueue(object : Callback<List<SavedContact>> {

            override fun onResponse(
                call: Call<List<SavedContact>>,
                response: Response<List<SavedContact>>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    val savedList = response.body()!!.toMutableList()

                    // Adapter with empty-state callback
                    val adapter = SavedContactAdapter(savedList, api) { newSize ->
                        txtEmpty.visibility = if (newSize == 0) View.VISIBLE else View.GONE
                    }

                    recyclerView.adapter = adapter

                    // Initial empty-state update
                    txtEmpty.visibility = if (savedList.isEmpty()) View.VISIBLE else View.GONE
                } else {
                    txtEmpty.visibility = View.VISIBLE
                }
            }

            override fun onFailure(
                call: Call<List<SavedContact>>,
                t: Throwable
            ) {
                // Show empty state on failure
                txtEmpty.visibility = View.VISIBLE
            }
        })
    }
}
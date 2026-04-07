package com.example.contactscanner

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ContactListActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contact_list)

        // ✅ FIX 1: Explicitly find RecyclerView from XML
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerSaved)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:5000/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(ApiService::class.java)

        // ✅ FIX 2 & 3: Correct callback + correct model type
        api.getContacts().enqueue(object : Callback<List<SavedContact>> {

            override fun onResponse(
                call: Call<List<SavedContact>>,
                response: Response<List<SavedContact>>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    recyclerView.adapter =
                        SavedContactAdapter(
                            response.body()!!.toMutableList(),
                            api
                        )
                }
            }

            override fun onFailure(
                call: Call<List<SavedContact>>,
                t: Throwable
            ) {
                // Optional: log or toast
            }
        })
    }
}
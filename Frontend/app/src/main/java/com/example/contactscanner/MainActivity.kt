package com.example.contactscanner

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.content.Intent
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerExtracted: RecyclerView
    private lateinit var btnUpload: Button
    private lateinit var btnViewSaved: Button
    private lateinit var api: ApiService
    private lateinit var adapter: ExtractedAdapter

    // Modern file picker (replaces deprecated startActivityForResult)
    private val filePicker = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { upload(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerExtracted = findViewById(R.id.recyclerExtracted)
        btnUpload = findViewById(R.id.btnUpload)
        btnViewSaved = findViewById(R.id.btnViewSaved)

        recyclerExtracted.layoutManager = LinearLayoutManager(this)

        api = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:5000/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)

        adapter = ExtractedAdapter(mutableListOf(), api)
        recyclerExtracted.adapter = adapter

        btnUpload.setOnClickListener { pickFile() }

        btnViewSaved.setOnClickListener {
            startActivity(Intent(this, ContactListActivity::class.java))
        }
    }

    private fun pickFile() {
        filePicker.launch("*/*")
    }

    private fun upload(uri: Uri) {
        val file = FileUtil.uriToFile(this, uri)

        val part = MultipartBody.Part.createFormData(
            "file",
            file.name,
            file.asRequestBody("application/octet-stream".toMediaType())
        )

        api.uploadFile(part).enqueue(object : Callback<UploadResponse> {
            override fun onResponse(
                call: Call<UploadResponse>,
                response: Response<UploadResponse>
            ) {
                val contacts = response.body()?.contacts
                if (contacts != null) {
                    // Convert single ExtractedContacts object into list of ExtractedContact rows
                    // One row per email found
                    val extracted = contacts.emails?.map { email ->
                        ExtractedContact(
                            name = contacts.name,
                            designation = contacts.organization,
                            email = email,
                            phone = contacts.phones?.firstOrNull()
                        )
                    } ?: emptyList()
                    adapter.update(extracted)
                } else {
                    Toast.makeText(this@MainActivity, "No contacts extracted", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<UploadResponse>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Upload failed: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}

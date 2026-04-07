package com.example.contactscanner

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // ✅ bind XML views explicitly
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
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "*/*"
        startActivityForResult(intent, 101)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 101 && resultCode == Activity.RESULT_OK) {
            data?.data?.let { upload(it) }
        }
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
                adapter.update(response.body()?.contacts ?: emptyList())
            }

            override fun onFailure(call: Call<UploadResponse>, t: Throwable) {}
        })
    }
}
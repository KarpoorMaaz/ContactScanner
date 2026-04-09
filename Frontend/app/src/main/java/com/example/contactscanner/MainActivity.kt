package com.example.contactscanner

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerExtracted: RecyclerView
    private lateinit var btnUpload: Button
    private lateinit var btnViewSaved: Button
    private lateinit var txtEmptyExtracted: TextView

    private lateinit var overlayLoading: FrameLayout
    private lateinit var overlayProgress: ProgressBar
    private lateinit var overlayMessage: TextView

    private lateinit var api: ApiService
    private lateinit var adapter: ExtractedAdapter

    private val REQUEST_PICK_FILE = 101
    private val REQUEST_VALIDATE_CONTACT = 201

    private var lastPickedUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerExtracted = findViewById(R.id.recyclerExtracted)
        btnUpload = findViewById(R.id.btnUpload)
        btnViewSaved = findViewById(R.id.btnViewSaved)
        txtEmptyExtracted = findViewById(R.id.txtEmptyExtracted)

        overlayLoading = findViewById(R.id.overlayLoading)
        overlayProgress = findViewById(R.id.overlayProgress)
        overlayMessage = findViewById(R.id.overlayMessage)

        recyclerExtracted.layoutManager = LinearLayoutManager(this)

        api = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:5000/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)

        adapter = ExtractedAdapter(mutableListOf()) { contact, position ->
            val intent = Intent(this, ValidateContactActivity::class.java)
            intent.putExtra(ValidateContactActivity.EXTRA_NAME, contact.name)
            intent.putExtra(ValidateContactActivity.EXTRA_EMAIL, contact.email)
            intent.putExtra(ValidateContactActivity.EXTRA_PHONE, contact.phone)
            intent.putExtra(ValidateContactActivity.EXTRA_ORG, contact.designation)
            intent.putExtra("position", position)
            startActivityForResult(intent, REQUEST_VALIDATE_CONTACT)
        }

        recyclerExtracted.adapter = adapter

        btnUpload.setOnClickListener { pickFile() }
        btnViewSaved.setOnClickListener {
            startActivity(Intent(this, ContactListActivity::class.java))
        }

        updateEmptyStateExtracted()
    }

    private fun updateEmptyStateExtracted() {
        txtEmptyExtracted.visibility =
            if (adapter.itemCount == 0 && overlayLoading.visibility != View.VISIBLE)
                View.VISIBLE else View.GONE
    }

    private fun showOverlay(message: String) {
        overlayMessage.text = message
        overlayLoading.visibility = View.VISIBLE
    }

    private fun hideOverlay() {
        overlayLoading.visibility = View.GONE
    }

    private fun showErrorSnackbar(message: String) {
        val root = findViewById<View>(android.R.id.content)
        Snackbar.make(root, message, Snackbar.LENGTH_LONG)
            .setAction("Retry") {
                lastPickedUri?.let { upload(it) }
            }
            .show()
    }

    private fun pickFile() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "*/*"
        startActivityForResult(intent, REQUEST_PICK_FILE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        when (requestCode) {

            REQUEST_PICK_FILE -> {
                if (resultCode == Activity.RESULT_OK && data?.data != null) {
                    val uri = data.data!!
                    lastPickedUri = uri
                    upload(uri)
                }
            }

            REQUEST_VALIDATE_CONTACT -> {
                if (resultCode == Activity.RESULT_OK && data != null) {

                    val name = data.getStringExtra(ValidateContactActivity.EXTRA_NAME)
                    val email = data.getStringExtra(ValidateContactActivity.EXTRA_EMAIL)
                    val phone = data.getStringExtra(ValidateContactActivity.EXTRA_PHONE)
                    val org = data.getStringExtra(ValidateContactActivity.EXTRA_ORG)
                    val pos = data.getIntExtra("position", -1)

                    val toSave = SavedContact(
                        id = 0,
                        name = name,
                        organization = org,
                        email = email,
                        phone = phone
                    )

                    showOverlay("Saving contact...")

                    api.saveContact(toSave).enqueue(object : Callback<Map<String, String>> {

                        override fun onResponse(
                            call: Call<Map<String, String>>,
                            response: Response<Map<String, String>>
                        ) {
                            hideOverlay()

                            if (response.isSuccessful) {
                                if (pos >= 0) adapter.markSavedAt(pos)

                                val key = ContactKeyUtil.keyFor(toSave.name, toSave.email, toSave.phone)
                                SavedStateStore.markSaved(this@MainActivity, key)

                                Toast.makeText(this@MainActivity, "Contact saved", Toast.LENGTH_SHORT).show()

                            } else if (response.code() == 409) {
                                // duplicate on server → treat as success
                                if (pos >= 0) adapter.markSavedAt(pos)

                                val key = ContactKeyUtil.keyFor(toSave.name, toSave.email, toSave.phone)
                                SavedStateStore.markSaved(this@MainActivity, key)

                                Toast.makeText(this@MainActivity, "Contact already exists on server", Toast.LENGTH_SHORT).show()

                            } else {
                                showErrorSnackbar("Save failed: ${response.code()}")
                            }
                        }

                        override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {
                            hideOverlay()
                            showErrorSnackbar("Save failed: ${t.message ?: "network error"}")
                        }
                    })
                }
            }
        }
    }

    private fun upload(uri: Uri) {
        val file = FileUtil.uriToFile(this, uri)
        if (file == null || !file.exists()) {
            showErrorSnackbar("Selected file is invalid.")
            return
        }

        showOverlay("Processing file...")

        val part = MultipartBody.Part.createFormData(
            "file",
            file.name,
            file.asRequestBody("application/octet-stream".toMediaType())
        )

        api.uploadFile(part).enqueue(object : Callback<UploadResponse> {

            override fun onResponse(call: Call<UploadResponse>, response: Response<UploadResponse>) {
                hideOverlay()

                if (!response.isSuccessful) {
                    showErrorSnackbar("Server returned error: ${response.code()}")
                    return
                }

                val extractedContacts = response.body()?.contacts
                val list = mutableListOf<ExtractedContact>()

                if (extractedContacts != null) {
                    when (extractedContacts) {

                        is ExtractedContacts -> {
                            val emails = extractedContacts.emails ?: emptyList()
                            val phones = extractedContacts.phones ?: emptyList()

                            if (emails.isNotEmpty()) {
                                for (e in emails) {
                                    list.add(ExtractedContact(
                                        extractedContacts.name,
                                        extractedContacts.organization,
                                        e,
                                        phones.firstOrNull()
                                    ))
                                }
                            } else if (phones.isNotEmpty()) {
                                for (p in phones) {
                                    list.add(ExtractedContact(
                                        extractedContacts.name,
                                        extractedContacts.organization,
                                        null,
                                        p
                                    ))
                                }
                            } else {
                                list.add(ExtractedContact(
                                    extractedContacts.name,
                                    extractedContacts.organization,
                                    null,
                                    null
                                ))
                            }
                        }

                        is List<*> -> {
                            for (item in extractedContacts) {
                                when (item) {
                                    is ExtractedContact -> list.add(item)
                                    is Map<*, *> -> {
                                        val name = item["name"] as? String
                                        val org = item["organization"] as? String ?: item["designation"] as? String
                                        val email = item["email"] as? String
                                        val phone = item["phone"] as? String
                                        list.add(ExtractedContact(name, org, email, phone))
                                    }
                                }
                            }
                        }

                        is Map<*, *> -> {
                            val name = extractedContacts["name"] as? String
                            val org = extractedContacts["organization"] as? String

                            val emails = (extractedContacts["emails"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                            val phones = (extractedContacts["phones"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()

                            if (emails.isNotEmpty()) {
                                for (e in emails) list.add(ExtractedContact(name, org, e, phones.firstOrNull()))
                            } else if (phones.isNotEmpty()) {
                                for (p in phones) list.add(ExtractedContact(name, org, null, p))
                            } else {
                                list.add(ExtractedContact(name, org, null, null))
                            }
                        }
                    }
                }

                adapter.update(list)
                updateEmptyStateExtracted()
            }

            override fun onFailure(call: Call<UploadResponse>, t: Throwable) {
                hideOverlay()
                showErrorSnackbar("Upload failed: ${t.message ?: "network error"}")
            }
        })
    }
}
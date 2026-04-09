package com.example.contactscanner

import android.app.Activity
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ValidateContactActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_NAME = "extra_name"
        const val EXTRA_EMAIL = "extra_email"
        const val EXTRA_PHONE = "extra_phone"
        const val EXTRA_ORG = "extra_org"
    }

    private lateinit var edtName: EditText
    private lateinit var edtEmail: EditText
    private lateinit var edtPhone: EditText
    private lateinit var edtOrg: EditText
    private lateinit var btnSave: Button
    private lateinit var btnCancel: Button
    private lateinit var validateOverlay: FrameLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_validate_contact)

        edtName = findViewById(R.id.edtName)
        edtEmail = findViewById(R.id.edtEmail)
        edtPhone = findViewById(R.id.edtPhone)
        edtOrg = findViewById(R.id.edtOrg)
        btnSave = findViewById(R.id.btnSave)
        btnCancel = findViewById(R.id.btnCancel)
        validateOverlay = findViewById(R.id.validateOverlay)

        // Pre-fill from intent
        edtName.setText(intent.getStringExtra(EXTRA_NAME) ?: "")
        edtEmail.setText(intent.getStringExtra(EXTRA_EMAIL) ?: "")
        edtPhone.setText(intent.getStringExtra(EXTRA_PHONE) ?: "")
        edtOrg.setText(intent.getStringExtra(EXTRA_ORG) ?: "")

        btnCancel.setOnClickListener {
            setResult(Activity.RESULT_CANCELED)
            finish()
        }

        btnSave.setOnClickListener {
            // disable UI & show overlay
            setUiEnabled(false)
            validateOverlay.visibility = View.VISIBLE

            val name = edtName.text.toString().trim()
            val email = edtEmail.text.toString().trim()
            val phone = edtPhone.text.toString().trim()
            val org = edtOrg.text.toString().trim()

            // Simple validation (quick local checks)
            var validationFailed = false
            if (name.isEmpty()) {
                Toast.makeText(this, "Please enter a name", Toast.LENGTH_SHORT).show()
                validationFailed = true
            } else if (email.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Please enter a valid email", Toast.LENGTH_SHORT).show()
                validationFailed = true
            } else if (phone.isNotEmpty() && phone.length < 6) {
                Toast.makeText(this, "Please enter a valid phone", Toast.LENGTH_SHORT).show()
                validationFailed = true
            }

            if (validationFailed) {
                // hide overlay and re-enable quickly
                validateOverlay.visibility = View.GONE
                setUiEnabled(true)
                return@setOnClickListener
            }

            // Return validated contact to caller
            val result = intent
            result.putExtra(EXTRA_NAME, name)
            result.putExtra(EXTRA_EMAIL, email)
            result.putExtra(EXTRA_PHONE, phone)
            result.putExtra(EXTRA_ORG, org)
            setResult(Activity.RESULT_OK, result)
            finish()
        }
    }

    private fun setUiEnabled(enabled: Boolean) {
        edtName.isEnabled = enabled
        edtEmail.isEnabled = enabled
        edtPhone.isEnabled = enabled
        edtOrg.isEnabled = enabled
        btnSave.isEnabled = enabled
        btnCancel.isEnabled = enabled
    }
}
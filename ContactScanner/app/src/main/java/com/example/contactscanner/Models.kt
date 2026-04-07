package com.example.contactscanner

data class UploadResponse(
    val contacts: List<ExtractedContact>
)

data class ExtractedContact(
    val name: String?,
    val designation: String?,
    val email: String?,
    val phone: String?
)

data class SavedContact(
    val id: Int = 0,
    val name: String?,
    val organization: String?,
    val email: String?,
    val phone: String?
)
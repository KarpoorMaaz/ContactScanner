package com.example.contactscanner

// Matches backend /upload JSON response:
// { "message": "...", "contacts": { "name": "...", "organization": "...", "emails": [...], "phones": [...] } }
data class UploadResponse(
    val message: String?,
    val contacts: List<ExtractedContact>?
)

// Matches the backend contacts object structure
data class ExtractedContacts(
    val name: String?,
    val organization: String?,
    val emails: List<String>?,
    val phones: List<String>?
)

// Used by ExtractedAdapter to display individual rows
data class ExtractedContact(
    val name: String?,
    val designation: String?,
    val email: String?,
    val phone: String?,
    var saved: Boolean = false   // <- persist UI saved state across scrolls
)

// Used by SavedContactAdapter and API calls
data class SavedContact(
    val id: Int = 0,
    val name: String?,
    val organization: String?,
    val email: String?,
    val phone: String?
)

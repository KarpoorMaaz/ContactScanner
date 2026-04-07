package com.example.contactscanner

data class ApiResponse(
    val contacts: Contacts?,
    val extracted_text: String?,
    val filename: String?
)

data class Contacts(
    val name: String?,
    val organization: String?,
    val emails: List<String>?,
    val phones: List<String>?
)
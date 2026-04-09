package com.example.contactscanner

/**
 * Generate a stable key for a contact to be used by the SavedStateStore.
 * Prefer email (lowercased). If email missing, use phone (digits only).
 * Fallback to name.
 */
object ContactKeyUtil {
    fun keyFor(name: String?, email: String?, phone: String?): String {
        val e = email?.trim()?.lowercase()
        if (!e.isNullOrBlank()) return "email:${e}"

        val p = phone?.filter { it.isDigit() || it == '+' }?.trim()
        if (!p.isNullOrBlank()) return "phone:${p}"

        val n = name?.trim()?.lowercase()
        if (!n.isNullOrBlank()) return "name:${n}"

        // last fallback: random-ish empty placeholder (shouldn't happen)
        return "unknown:${System.identityHashCode(name).toString()}"
    }
}
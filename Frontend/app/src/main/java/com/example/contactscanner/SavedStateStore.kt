package com.example.contactscanner

import android.content.Context
import androidx.core.content.edit

/**
 * Lightweight saved-contact store using SharedPreferences.
 * Stores a Set<String> of keys (one key per saved contact).
 */
object SavedStateStore {
    private const val PREFS_NAME = "contactscanner_prefs"
    private const val KEY_SAVED_SET = "saved_contacts_set"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isSaved(ctx: Context, key: String): Boolean {
        val set = prefs(ctx).getStringSet(KEY_SAVED_SET, emptySet()) ?: emptySet()
        return set.contains(key)
    }

    fun markSaved(ctx: Context, key: String) {
        prefs(ctx).edit {
            val set = (prefs(ctx).getStringSet(KEY_SAVED_SET, emptySet()) ?: emptySet()).toMutableSet()
            set.add(key)
            putStringSet(KEY_SAVED_SET, set)
        }
    }

    fun unmarkSaved(ctx: Context, key: String) {
        prefs(ctx).edit {
            val set = (prefs(ctx).getStringSet(KEY_SAVED_SET, emptySet()) ?: emptySet()).toMutableSet()
            if (set.remove(key)) putStringSet(KEY_SAVED_SET, set)
        }
    }
}
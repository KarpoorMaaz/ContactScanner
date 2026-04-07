package com.example.contactscanner

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream

object FileUtil {

    fun uriToFile(context: Context, uri: Uri): File {
        val name = context.contentResolver.query(uri, null, null, null, null)
            ?.use {
                it.moveToFirst()
                it.getString(it.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
            } ?: "temp.jpg"

        val file = File(context.cacheDir, name)
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(file).use { output ->
                input.copyTo(output)
            }
        }
        return file
    }
}
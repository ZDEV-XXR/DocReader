package com.zdev.docreader.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns

object FileUtils {
    fun getFileName(context: Context, uri: Uri): String {
        var fileName = "Unknown"
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1) {
                        fileName = cursor.getString(nameIndex)
                    }
                }
            }
        } catch (e: Exception) {
            // Fallback: Try to get name from URI path
            uri.path?.let { path ->
                val lastSlash = path.lastIndexOf('/')
                if (lastSlash != -1) {
                    fileName = path.substring(lastSlash + 1)
                }
            }
        }
        return if (fileName.isEmpty() || fileName == "Unknown") "document" else fileName
    }

    fun getMimeTypeFromName(fileName: String): String = when {
        fileName.endsWith(".pdf", ignoreCase = true) -> "application/pdf"
        fileName.endsWith(".txt", ignoreCase = true) -> "text/plain"
        fileName.endsWith(".jpg", ignoreCase = true) || fileName.endsWith(".jpeg", ignoreCase = true) -> "image/jpeg"
        fileName.endsWith(".png", ignoreCase = true) -> "image/png"
        fileName.endsWith(".docx", ignoreCase = true) -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        fileName.endsWith(".doc", ignoreCase = true) -> "application/msword"
        else -> "application/octet-stream"
    }
}

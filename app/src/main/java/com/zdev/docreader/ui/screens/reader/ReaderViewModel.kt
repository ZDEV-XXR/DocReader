package com.zdev.docreader.ui.screens.reader

import android.net.Uri
import androidx.lifecycle.ViewModel
import org.apache.poi.hwpf.HWPFDocument
import org.apache.poi.hwpf.extractor.HWPFWordExtractor
import org.apache.poi.xwpf.usermodel.XWPFDocument
import java.io.File
import java.io.FileInputStream

class ReaderViewModel : ViewModel() {

    fun getFileName(uri: Uri): String = File(uri.path ?: "").name

    fun getFileType(uri: Uri): String {
        val fileName = getFileName(uri)
        return when {
            fileName.endsWith(".pdf", ignoreCase = true) -> "application/pdf"
            fileName.endsWith(".txt", ignoreCase = true) -> "text/plain"
            fileName.endsWith(".jpg", ignoreCase = true) || fileName.endsWith(".jpeg", ignoreCase = true) -> "image/jpeg"
            fileName.endsWith(".png", ignoreCase = true) -> "image/png"
            fileName.endsWith(".webp", ignoreCase = true) -> "image/webp"
            fileName.endsWith(".gif", ignoreCase = true) -> "image/gif"
            fileName.endsWith(".bmp", ignoreCase = true) -> "image/bmp"
            fileName.endsWith(".docx", ignoreCase = true) -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            fileName.endsWith(".doc", ignoreCase = true) -> "application/msword"
            else -> "application/octet-stream"
        }
    }

    fun loadTextFile(uri: Uri): String {
        val file = File(uri.path ?: "")
        return if (file.exists()) file.readText() else "File not found"
    }

    fun loadDocxFile(uri: Uri): String {
        val file = File(uri.path ?: return "Invalid file path")
        if (!file.exists()) return "File not found"

        return try {
            when {
                file.extension.equals("docx", ignoreCase = true) -> {
                    XWPFDocument(FileInputStream(file)).use { doc ->
                        val text = StringBuilder()
                        doc.paragraphs.forEach { paragraph ->
                            text.append(paragraph.text).append("\n")
                        }
                        text.toString()
                    }
                }
                file.extension.equals("doc", ignoreCase = true) -> {
                    HWPFDocument(FileInputStream(file)).use { doc ->
                        HWPFWordExtractor(doc).text
                    }
                }
                else -> "Unsupported Word format"
            }
        } catch (e: Exception) {
            "Error reading document: ${e.localizedMessage}"
        }
    }
}
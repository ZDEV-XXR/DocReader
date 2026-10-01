package com.zdev.docreader.utils

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

object PdfCreator {

    fun createPdfFromImages(context: Context, imageUris: List<Uri>): Uri? {
        if (imageUris.isEmpty()) return null

        val document = PDDocument()
        val fileName = "Scanned_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.pdf"

        try {
            imageUris.forEach { uri ->
                val inputStream = context.contentResolver.openInputStream(uri) ?: return@forEach
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream.close()

                // Create a page with the same size as the image
                val page = PDPage(PDRectangle(bitmap.width.toFloat(), bitmap.height.toFloat()))
                document.addPage(page)

                // Convert image to PDFBox PDImageXObject
                // We need a file path; easiest is to write bitmap to a temp file
                val tempFile = File(context.cacheDir, "temp_img_${System.currentTimeMillis()}.jpg")
                val outStream = tempFile.outputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outStream)
                outStream.close()

                val pdImage = PDImageXObject.createFromFile(tempFile.absolutePath, document)
                val contentStream = PDPageContentStream(document, page)
                contentStream.drawImage(pdImage, 0f, 0f, bitmap.width.toFloat(), bitmap.height.toFloat())
                contentStream.close()

                tempFile.delete()
            }

            // Save to Downloads folder via MediaStore
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
            }

            val downloadUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            if (downloadUri != null) {
                resolver.openOutputStream(downloadUri)?.use { output ->
                    document.save(output)
                }
            } else {
                // Fallback: save to cache and return file URI
                val fallbackFile = File(context.cacheDir, fileName)
                document.save(fallbackFile)
                document.close()
                return Uri.fromFile(fallbackFile)
            }
            document.close()
            return downloadUri
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
}
package com.zdev.docreader.ui.screens.reader.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.zdev.docreader.ui.components.ZoomablePdfPage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun PdfRendererComponent(
    uri: Uri,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isDarkMode = configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

    var pages by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(uri, isDarkMode) {
        withContext(Dispatchers.IO) {
            var pfd: ParcelFileDescriptor? = null
            try {
                pfd = if (uri.scheme == "file") {
                    ParcelFileDescriptor.open(File(uri.path!!), ParcelFileDescriptor.MODE_READ_ONLY)
                } else {
                    context.contentResolver.openFileDescriptor(uri, "r")
                }
                if (pfd == null) {
                    error = "Cannot open file"
                    isLoading = false
                    return@withContext
                }
                val renderer = PdfRenderer(pfd)
                val pageBitmaps = mutableListOf<Bitmap>()
                for (i in 0 until renderer.pageCount) {
                    val page = renderer.openPage(i)
                    // Render PDF onto a temporary bitmap
                    val pageBitmap = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
                    page.render(pageBitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

                    // If dark mode, create a white background version
                    val finalBitmap = if (isDarkMode) {
                        val whiteBackground = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
                        val canvas = Canvas(whiteBackground)
                        canvas.drawColor(Color.WHITE)
                        canvas.drawBitmap(pageBitmap, 0f, 0f, null)
                        whiteBackground
                    } else {
                        pageBitmap
                    }
                    pageBitmaps.add(finalBitmap)
                    page.close()
                }
                renderer.close()
                withContext(Dispatchers.Main) {
                    pages = pageBitmaps
                    isLoading = false
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    error = e.localizedMessage ?: "Failed to render PDF"
                    isLoading = false
                }
            } finally {
                pfd?.close()
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        when {
            isLoading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            error != null -> {
                Text(
                    text = "Error: $error",
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            pages.isNotEmpty() -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(pages) { bitmap ->
                        Box(
                            modifier = Modifier
                                .fillParentMaxSize() // This ensures each item takes full screen height
                        ) {
                            ZoomablePdfPage(
                                bitmap = bitmap.asImageBitmap(),
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
            else -> {
                Text("No pages", modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}

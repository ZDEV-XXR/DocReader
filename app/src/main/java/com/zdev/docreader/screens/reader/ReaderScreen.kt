package com.zdev.docreader.screens.reader

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.zdev.docreader.components.ui.ZoomableImage
import com.zdev.docreader.screens.reader.components.PdfRendererComponent
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    uri: String,
    navController: NavHostController,
    viewModel: ReaderViewModel = viewModel()
) {
    val fileUri = uri.toUri()
    val fileType = viewModel.getFileType(fileUri) // relies on extension only

    // For PDF, we already have a local temp file (from HomeScreen)
    // So we can directly use it.
    val pdfFile = if (fileType == "application/pdf") {
        File(fileUri.path ?: "").takeIf { it.exists() }
    } else null


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(viewModel.getFileName(fileUri)) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when {
                fileType == "application/pdf" && pdfFile != null -> {
                    PdfRendererComponent(
                        uri = Uri.fromFile(pdfFile),
                        modifier = Modifier.fillMaxSize()
                    )
                }
                fileType == "text/plain" -> {
                    val text = viewModel.loadTextFile(fileUri)
                    Text(text = text, modifier = Modifier.padding(16.dp))
                }
                fileType == "application/msword" || fileType == "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> {
                    val docText = viewModel.loadDocxFile(fileUri)
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Text(
                                text = docText,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
                fileType.startsWith("image/") -> {
                    ZoomableImage(
                        uri = fileUri,
                        modifier = Modifier.fillMaxSize(),
                        contentDescription = "Image"
                    )
                }
                else -> {
                    Text("Unsupported file type: $fileType")
                }
            }
        }
    }
}

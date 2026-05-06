package com.zdev.docreader.ui.screens.home

import android.app.Application
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.zdev.docreader.data.models.Document
import com.zdev.docreader.ui.components.DocumentListItem
import com.zdev.docreader.ui.navigation.Screen
import com.zdev.docreader.utils.FileUtils
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(LocalContext.current.applicationContext as Application)
    )
) {
    val recentDocuments by viewModel.recentDocuments.collectAsState()
    val context = LocalContext.current
    var showMenu by remember { mutableStateOf(false) }

    // File picker launcher
    // Replace the filePickerLauncher with this robust version
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            try {
                // 1. Get original display name
                val originalName = FileUtils.getFileName(context, it)

                // 2. Copy to a temp file (must succeed)
                val inputStream = context.contentResolver.openInputStream(it)
                    ?: throw Exception("Cannot open input stream for selected file")

                val tempFile = File(context.cacheDir, "doc_${System.currentTimeMillis()}_$originalName")
                inputStream.use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                // 3. Verify the temp file exists and is readable
                if (!tempFile.exists() || tempFile.length() == 0L) {
                    throw Exception("Failed to copy file or file is empty")
                }

                // 4. Create Document with the local file URI
                val doc = Document(
                    uri = Uri.fromFile(tempFile).toString(),
                    name = originalName,
                    mimeType = FileUtils.getMimeTypeFromName(originalName), // helper below
                    lastOpened = System.currentTimeMillis()
                )
                viewModel.addToRecent(doc)
                navController.navigate(Screen.Reader.passUri(doc.uri))
            } catch (e: Exception) {
                // Show error to the user (you can use a Snackbar or Dialog)
                Log.e("HomeScreen", "Failed to open file", e)
                // For simplicity, we'll show a toast – implement a proper UI alert
                Toast.makeText(context, "Failed to open file: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("DocReader") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showMenu = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (recentDocuments.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No recent documents.\nTap + to open or scan.")
                }
            } else {
                LazyColumn {
                    item {
                        Text(
                            text = "Recent Documents",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    items(recentDocuments) { doc ->
                        DocumentListItem(
                            document = doc,
                            onClick = {
                                navController.navigate(Screen.Reader.passUri(doc.uri))
                            }
                        )
                    }
                }
            }
        }
    }

    // Menu dialog for FAB actions
    if (showMenu) {
        Dialog(onDismissRequest = { showMenu = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Choose an action",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Button(
                        onClick = {
                            showMenu = false
                            filePickerLauncher.launch(arrayOf("*/*"))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("📄 Open File")
                    }
                    Button(
                        onClick = {
                            showMenu = false
                            navController.navigate(Screen.DocumentScan.route)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("📷 Scan Document")
                    }
                    Button(
                        onClick = {
                            showMenu = false
                            navController.navigate(Screen.QrScan.route)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("📱 Scan QR / Barcode")
                    }
                    TextButton(
                        onClick = { showMenu = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}
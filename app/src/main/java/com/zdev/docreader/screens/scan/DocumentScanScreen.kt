package com.zdev.docreader.screens.scan

import android.app.Activity
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import com.zdev.docreader.screens.navigation.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DocumentScanScreen(
    navController: NavHostController,
    viewModel: ScanViewModel = viewModel()
) {
    val context = LocalContext.current
    val activity = context as Activity
    val scope = rememberCoroutineScope()
    var showSaveDialog by remember { mutableStateOf(false) }
    var scannedUris by remember { mutableStateOf<List<Uri>>(emptyList()) }

    val scannerOptions = GmsDocumentScannerOptions.Builder()
        .setGalleryImportAllowed(true)
        .setPageLimit(10)
        .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
        .build()

    val scannerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val scanResult = GmsDocumentScanningResult.fromActivityResultIntent(result.data)
            scanResult?.let {
                val uris = it.pages?.map { page -> page.imageUri } ?: emptyList()
                if (uris.isNotEmpty()) {
                    scannedUris = uris
                    showSaveDialog = true
                } else {
                    navController.popBackStack()
                }
            }
        } else {
            navController.popBackStack()
        }
    }

    // Auto-start scanner
    LaunchedEffect(Unit) {
        try {
            val intentSender = withContext(Dispatchers.IO) {
                Tasks.await(GmsDocumentScanning.getClient(scannerOptions).getStartScanIntent(activity))
            }
            scannerLauncher.launch(IntentSenderRequest.Builder(intentSender).build())
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to start scanner", Toast.LENGTH_SHORT).show()
            navController.popBackStack()
        }
    }

    // Save dialog
    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Document") },
            text = { Text("Save scanned pages as a PDF?") },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        // 1. Create PDF from scanned images
                        val savedPdfUri = viewModel.saveToPdfAndAddToRecent(context, scannedUris)
                        if (savedPdfUri != null) {
                            // 2. Copy to a temp file (to have full read access)
                            val tempFile = try {
                                val inputStream = context.contentResolver.openInputStream(savedPdfUri)
                                val originalName = "Scanned_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.pdf"
                                val tempFile = File(context.cacheDir, "temp_${System.currentTimeMillis()}_$originalName")
                                inputStream?.use { input ->
                                    FileOutputStream(tempFile).use { output ->
                                        input.copyTo(output)
                                    }
                                }
                                tempFile
                            } catch (e: Exception) {
                                null
                            }

                            if (tempFile != null && tempFile.exists()) {
                                val pdfUri = Uri.fromFile(tempFile)
                                // 3. Add to recent documents (you can also add via repository)
                                // For now, we open directly
                                navController.navigate(Screen.Reader.passUri(pdfUri.toString())) {
                                    popUpTo(Screen.DocumentScan.route) { inclusive = true }
                                }
                            } else {
                                Toast.makeText(context, "Failed to open PDF", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            }
                        } else {
                            Toast.makeText(context, "Failed to save PDF", Toast.LENGTH_SHORT).show()
                            navController.popBackStack()
                        }
                        showSaveDialog = false
                    }
                }) {
                    Text("Save & Open")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showSaveDialog = false
                    navController.popBackStack()
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}
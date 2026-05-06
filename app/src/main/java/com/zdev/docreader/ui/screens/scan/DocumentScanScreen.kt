package com.zdev.docreader.ui.screens.scan

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun DocumentScanScreen(
    navController: NavHostController,
    viewModel: ScanViewModel = viewModel()
) {
    val context = LocalContext.current
    val activity = context as Activity
    val scope = rememberCoroutineScope()
    var isLaunching by remember { mutableStateOf(true) }  // Start launching immediately
    var error by remember { mutableStateOf<String?>(null) }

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
                viewModel.saveScannedDocument(uris)
            }
        }
        // Navigate back to home after scanner closes (success or cancel)
        navController.popBackStack()
    }

    // Auto-start the scanner when this screen is first composed
    LaunchedEffect(Unit) {
        try {
            val intentSender = withContext(Dispatchers.IO) {
                Tasks.await(GmsDocumentScanning.getClient(scannerOptions).getStartScanIntent(activity))
            }
            scannerLauncher.launch(IntentSenderRequest.Builder(intentSender).build())
        } catch (e: Exception) {
            error = e.localizedMessage ?: "Failed to start scanner"
        } finally {
            isLaunching = false
        }
    }

    // Show a progress indicator while launching or if an error occurs
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when {
            error != null -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Error: $error")
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { navController.popBackStack() }) {
                        Text("Go Back")
                    }
                }
            }
            isLaunching -> {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(16.dp))
                Text("Starting document scanner...")
            }
            // No need for a button – the scanner has already launched or finished
        }
    }
}
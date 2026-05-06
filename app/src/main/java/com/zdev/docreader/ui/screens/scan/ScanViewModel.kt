package com.zdev.docreader.ui.screens.scan

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ScanViewModel : ViewModel() {
    private val _scannedDocumentUri = MutableStateFlow<List<Uri>?>(null)
    val scannedDocumentUri: StateFlow<List<Uri>?> = _scannedDocumentUri

    private val _qrResult = MutableStateFlow<String?>(null)
    val qrResult: StateFlow<String?> = _qrResult

    fun saveScannedDocument(uris: List<Uri>) {
        viewModelScope.launch {
            _scannedDocumentUri.value = uris
            // Here you would save to repository and optionally open in reader
        }
    }

    fun setQrResult(result: String) {
        viewModelScope.launch {
            _qrResult.value = result
        }
    }
}
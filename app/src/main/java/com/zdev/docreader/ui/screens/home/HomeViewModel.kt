package com.zdev.docreader.ui.screens.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zdev.docreader.data.models.Document
import com.zdev.docreader.data.repository.DocumentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DocumentRepository(application)
    private val _recentDocuments = MutableStateFlow<List<Document>>(emptyList())
    val recentDocuments: StateFlow<List<Document>> = _recentDocuments.asStateFlow()

    init {
        loadRecentDocuments()
    }

    private fun loadRecentDocuments() {
        viewModelScope.launch {
            repository.getRecentDocuments().collect { documents ->
                _recentDocuments.value = documents
            }
        }
    }

    fun addToRecent(document: Document) {
        viewModelScope.launch {
            repository.addOrUpdateDocument(document)
            // The flow will automatically update _recentDocuments
        }
    }
}
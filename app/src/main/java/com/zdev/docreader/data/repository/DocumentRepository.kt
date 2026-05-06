package com.zdev.docreader.data.repository

import android.content.Context
import com.zdev.docreader.data.database.AppDatabase
import com.zdev.docreader.data.database.DocumentEntity
import com.zdev.docreader.data.models.Document
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DocumentRepository(private val context: Context) {

    private val database = AppDatabase.getInstance(context)
    private val documentDao = database.documentDao()

    // Convert Flow<List<DocumentEntity>> to Flow<List<Document>>
    fun getRecentDocuments(): Flow<List<Document>> {
        return documentDao.getRecentDocuments().map { entities ->
            entities.map { entity ->
                Document(
                    uri = entity.uri,
                    name = entity.name,
                    mimeType = entity.mimeType,
                    lastOpened = entity.lastOpened
                )
            }
        }
    }

    suspend fun addOrUpdateDocument(document: Document) {
        val entity = DocumentEntity(
            uri = document.uri,
            name = document.name,
            mimeType = document.mimeType,
            lastOpened = document.lastOpened
        )
        documentDao.insertOrUpdate(entity)
    }

    suspend fun deleteDocument(uri: String) {
        documentDao.deleteByUri(uri)
    }

    suspend fun clearAll() {
        documentDao.clearAll()
    }
}
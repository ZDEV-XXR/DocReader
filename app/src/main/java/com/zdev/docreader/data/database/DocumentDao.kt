package com.zdev.docreader.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents ORDER BY lastOpened DESC LIMIT 20")
    fun getRecentDocuments(): Flow<List<DocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(document: DocumentEntity)

    @Query("DELETE FROM documents WHERE uri = :uri")
    suspend fun deleteByUri(uri: String)

    @Query("DELETE FROM documents")
    suspend fun clearAll()
}
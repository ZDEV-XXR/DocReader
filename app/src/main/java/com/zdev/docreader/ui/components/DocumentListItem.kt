package com.zdev.docreader.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zdev.docreader.data.models.Document
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DocumentListItem(document: Document, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = document.name, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${document.mimeType} • ${SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(document.lastOpened))}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
package com.zdev.docreader.data.models

data class Document(
    val uri: String,
    val name: String,
    val mimeType: String,
    val lastOpened: Long = System.currentTimeMillis()
)
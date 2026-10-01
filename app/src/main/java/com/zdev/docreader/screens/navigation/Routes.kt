package com.zdev.docreader.screens.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Reader : Screen("reader/{documentUri}") {
        fun passUri(uri: String): String {
            val encoded = Uri.encode(uri)  // encode special chars like /, :, etc.
            return "reader/$encoded"
        }
    }
    object ScanOptions : Screen("scan_options")
    object DocumentScan : Screen("document_scan")
    object QrScan : Screen("qr_scan")
}
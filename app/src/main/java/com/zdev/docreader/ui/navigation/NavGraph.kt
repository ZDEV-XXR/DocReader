package com.zdev.docreader.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.zdev.docreader.ui.screens.home.HomeScreen
import com.zdev.docreader.ui.screens.reader.ReaderScreen
import com.zdev.docreader.ui.screens.scan.DocumentScanScreen
import com.zdev.docreader.ui.screens.scan.QrScanScreen

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    NavHost(navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) { HomeScreen(navController) }
        composable(
            route = Screen.Reader.route,
            arguments = listOf(navArgument("documentUri") { type = NavType.StringType })
        ) { backStackEntry ->
            val encodedUri = backStackEntry.arguments?.getString("documentUri") ?: ""
            val decodedUri = Uri.decode(encodedUri)  // decode back to original URI
            ReaderScreen(decodedUri, navController)
        }
        composable(Screen.DocumentScan.route) { DocumentScanScreen(navController) }
        composable(Screen.QrScan.route) { QrScanScreen(navController) }
    }
}
package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.gemini.AppViewModel
import com.example.ui.screens.CustomPromptScreen
import com.example.ui.screens.ImageToTextScreen
import com.example.ui.screens.TextWizardScreen

fun copyToClipboard(context: Context, text: String) {
    val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("Copied Text", text)
    clipboardManager.setPrimaryClip(clip)
    Toast.makeText(context, "Kopyalandı", Toast.LENGTH_SHORT).show()
}

@Composable
fun AppNavigation(viewModel: AppViewModel) {
    val navController = rememberNavController()
    
    val items = listOf("wizard", "image", "custom")
    val icons = listOf(Icons.Filled.EditNote, Icons.Filled.ImageSearch, Icons.Filled.AutoFixHigh)
    val labels = listOf("Metin Sihirbazı", "Görsel Analiz", "Özel Mod")

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: "wizard"
                
                items.forEachIndexed { index, route ->
                    NavigationBarItem(
                        icon = { Icon(icons[index], contentDescription = labels[index]) },
                        label = { Text(labels[index]) },
                        selected = currentRoute == route,
                        onClick = {
                            navController.navigate(route) {
                                popUpTo("wizard") {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "wizard",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("wizard") {
                TextWizardScreen(viewModel = viewModel)
            }
            composable("image") {
                ImageToTextScreen(viewModel = viewModel)
            }
            composable("custom") {
                CustomPromptScreen(viewModel = viewModel)
            }
        }
    }
}

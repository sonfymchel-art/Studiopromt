package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gemini.AppViewModel
import com.example.gemini.UiState
import com.example.ui.components.copyToClipboard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomPromptScreen(viewModel: AppViewModel) {
    val context = LocalContext.current
    val uiState by viewModel.customPromptState.collectAsStateWithLifecycle()
    var originalText by remember { mutableStateOf("") }
    var instruction by remember { mutableStateOf("") }
    
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Özel Mod",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        
        OutlinedTextField(
            value = originalText,
            onValueChange = { originalText = it },
            label = { Text("Senin Yazın (Değiştirilecek Metin)") },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp)
                .testTag("original_text_input"),
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = instruction,
            onValueChange = { instruction = it },
            label = { Text("İsteğin/Talimatın (Örn: Korku hikayesi tonunda yaz)") },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 80.dp)
                .testTag("instruction_input"),
            shape = RoundedCornerShape(12.dp)
        )
        
        Button(
            onClick = { viewModel.processCustomPrompt(originalText, instruction) },
            modifier = Modifier.fillMaxWidth().height(56.dp).testTag("transform_button"),
            enabled = originalText.isNotBlank() && instruction.isNotBlank() && uiState !is UiState.Loading
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
            Text("Dönüştür", style = MaterialTheme.typography.labelLarge)
        }
        
        when (val state = uiState) {
            is UiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }
            is UiState.Success -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Çıktı", 
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            IconButton(onClick = { copyToClipboard(context, state.result) }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Kopyala")
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = state.result, 
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
            is UiState.Error -> {
                Text(
                    text = state.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            else -> {}
        }
    }
}

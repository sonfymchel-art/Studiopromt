package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
fun TextWizardScreen(viewModel: AppViewModel) {
    val context = LocalContext.current
    val uiState by viewModel.textWizardState.collectAsStateWithLifecycle()
    var inputText by remember { mutableStateOf("") }
    
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Metin Sihirbazı",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        
        OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            label = { Text("Metnini yaz veya yapıştır") },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 150.dp)
                .testTag("text_input"),
            shape = RoundedCornerShape(12.dp)
        )
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = { viewModel.processTextWizard(inputText, "extend") },
                modifier = Modifier.weight(1f).testTag("extend_button"),
                enabled = inputText.isNotBlank() && uiState !is UiState.Loading
            ) {
                Text("Uzat")
            }
            Button(
                onClick = { viewModel.processTextWizard(inputText, "improve") },
                modifier = Modifier.weight(1f).testTag("improve_button"),
                enabled = inputText.isNotBlank() && uiState !is UiState.Loading
            ) {
                Text("İyileştir")
            }
            Button(
                onClick = { viewModel.processTextWizard(inputText, "summarize") },
                modifier = Modifier.weight(1f).testTag("summarize_button"),
                enabled = inputText.isNotBlank() && uiState !is UiState.Loading
            ) {
                Text("Kısalt")
            }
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
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Sonuç", 
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            IconButton(onClick = { copyToClipboard(context, state.result) }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Kopyala")
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = state.result, style = MaterialTheme.typography.bodyLarge)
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

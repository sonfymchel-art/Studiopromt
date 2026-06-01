package com.example.gemini

import android.graphics.Bitmap
import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

sealed class UiState {
    object Idle : UiState()
    object Loading : UiState()
    data class Success(val result: String) : UiState()
    data class Error(val message: String) : UiState()
}

class AppViewModel : ViewModel() {

    private val _textWizardState = MutableStateFlow<UiState>(UiState.Idle)
    val textWizardState: StateFlow<UiState> = _textWizardState.asStateFlow()

    private val _imageToTextState = MutableStateFlow<UiState>(UiState.Idle)
    val imageToTextState: StateFlow<UiState> = _imageToTextState.asStateFlow()

    private val _customPromptState = MutableStateFlow<UiState>(UiState.Idle)
    val customPromptState: StateFlow<UiState> = _customPromptState.asStateFlow()

    fun processTextWizard(text: String, action: String) {
        _textWizardState.value = UiState.Loading
        viewModelScope.launch {
            val prompt = when(action) {
                "extend" -> "Aşağıdaki metnin ana fikrini bozmadan, daha detaylı ve uzun hale getir:\n\n$text"
                "improve" -> "Aşağıdaki metnin yazım hatalarını düzelt, kelime seçimlerini daha profesyonel ve akıcı yap:\n\n$text"
                "summarize" -> "Aşağıdaki uzun yazıyı, anlamını kaybetmeden özetle ve kompakt hale getir:\n\n$text"
                else -> text
            }
            val result = generateTextContent(prompt)
            if (result.startsWith("Error")) {
                _textWizardState.value = UiState.Error(result)
            } else {
                _textWizardState.value = UiState.Success(result)
            }
        }
    }

    fun processImage(bitmap: Bitmap, prompt: String = "Resmin detaylı bir özetini ver. İçindeki yazıları veya resmin ne anlama geldiğini analiz et.") {
        _imageToTextState.value = UiState.Loading
        viewModelScope.launch {
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
            val base64 = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
            
            val result = generateMultimodalContent(prompt, "image/jpeg", base64)
            if (result.startsWith("Error")) {
                _imageToTextState.value = UiState.Error(result)
            } else {
                _imageToTextState.value = UiState.Success(result)
            }
        }
    }

    fun processCustomPrompt(text: String, instruction: String) {
        _customPromptState.value = UiState.Loading
        viewModelScope.launch {
            val prompt = "Aşağıdaki metin için şu talimatı uygula:\nTalimat: $instruction\n\nMetin: $text"
            val result = generateTextContent(prompt)
            if (result.startsWith("Error")) {
                _customPromptState.value = UiState.Error(result)
            } else {
                _customPromptState.value = UiState.Success(result)
            }
        }
    }
    
    fun resetStates() {
        _textWizardState.value = UiState.Idle
        _imageToTextState.value = UiState.Idle
        _customPromptState.value = UiState.Idle
    }
}

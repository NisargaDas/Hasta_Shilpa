package com.example.hasta_shilpa.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hasta_shilpa.model.UiState
import com.example.hasta_shilpa.repository.AiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DesignViewModel : ViewModel() {
    private val repository: AiRepository = AiRepository()

    private val _designResult = MutableStateFlow<UiState<String>>(UiState.Empty)
    val designResult: StateFlow<UiState<String>> = _designResult.asStateFlow()

    fun generateDesign(prompt: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            _designResult.value = UiState.Loading
            val result = repository.generateDesign(prompt)
            _designResult.value = UiState.Success(result)
        }
    }
}

package com.example.hasta_shilpa.ui

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hasta_shilpa.model.Blueprint
import com.example.hasta_shilpa.model.UiState
import com.example.hasta_shilpa.repository.AiRepository
import com.example.hasta_shilpa.repository.BlueprintRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import org.json.JSONObject

class BlueprintViewModel : ViewModel() {
    private val repository = BlueprintRepository()
    private val aiRepository = AiRepository()

    private val _blueprints = MutableStateFlow<UiState<List<Blueprint>>>(UiState.Loading)
    val blueprints: StateFlow<UiState<List<Blueprint>>> = _blueprints.asStateFlow()

    private val _saveStatus = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val saveStatus: StateFlow<UiState<Unit>> = _saveStatus.asStateFlow()

    private val _aiSuggestion = MutableStateFlow<UiState<Blueprint>>(UiState.Idle)
    val aiSuggestion: StateFlow<UiState<Blueprint>> = _aiSuggestion.asStateFlow()

    init {
        fetchBlueprints()
    }

    fun fetchBlueprints() {
        viewModelScope.launch {
            _blueprints.value = UiState.Loading
            repository.getBlueprints()
                .catch { _blueprints.value = UiState.Error(it.message ?: "Unknown error") }
                .collect { list ->
                    _blueprints.value = if (list.isEmpty()) UiState.Empty else UiState.Success(list)
                }
        }
    }

    fun addBlueprint(blueprint: Blueprint, imageUri: Uri?) {
        viewModelScope.launch {
            _saveStatus.value = UiState.Loading
            try {
                var finalBlueprint = blueprint
                if (imageUri != null) {
                    val imageUrl = repository.uploadImage(imageUri)
                    finalBlueprint = blueprint.copy(imageUrl = imageUrl)
                }
                val result = repository.addBlueprint(finalBlueprint)
                if (result.isSuccess) {
                    _saveStatus.value = UiState.Success(Unit)
                } else {
                    _saveStatus.value = UiState.Error(result.exceptionOrNull()?.message ?: "Failed to save blueprint")
                }
            } catch (e: Exception) {
                _saveStatus.value = UiState.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun getAiSuggestion(productName: String) {
        if (productName.isBlank()) return
        viewModelScope.launch {
            _aiSuggestion.value = UiState.Loading
            val rawResponse = aiRepository.suggestBlueprintData(productName)
            
            // Check if it's an error message from the repository
            if (rawResponse.startsWith("ERROR_MSG:")) {
                _aiSuggestion.value = UiState.Error(rawResponse.removePrefix("ERROR_MSG:"))
                return@launch
            }

            // Clean up the string to remove markdown code blocks
            val jsonString = rawResponse.replace("```json", "").replace("```", "").trim()
            
            try {
                if (jsonString.isNotEmpty()) {
                    val json = JSONObject(jsonString)
                    val suggestion = Blueprint(
                        productName = productName,
                        height = json.optDouble("height", 0.0),
                        width = json.optDouble("width", 0.0),
                        depth = json.optDouble("depth", 0.0),
                        materialQuantity = json.optString("materialQuantity", "N/A"),
                        workHours = json.optDouble("workHours", 0.0),
                        notes = json.optString("notes", "")
                    )
                    _aiSuggestion.value = UiState.Success(suggestion)
                } else {
                    _aiSuggestion.value = UiState.Error("AI returned empty data. Check your Firebase App Check settings.")
                }
            } catch (e: Exception) {
                Log.e("BlueprintViewModel", "JSON Parsing Error: ${e.message}")
                _aiSuggestion.value = UiState.Error("Could not understand AI format. Please try again.")
            }
        }
    }

    fun resetSaveStatus() {
        _saveStatus.value = UiState.Idle
    }

    fun resetAiSuggestion() {
        _aiSuggestion.value = UiState.Idle
    }
}

package com.example.hasta_shilpa.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hasta_shilpa.model.Material
import com.example.hasta_shilpa.model.Product
import com.example.hasta_shilpa.model.UiState
import com.example.hasta_shilpa.repository.AiRepository
import com.example.hasta_shilpa.repository.MaterialRepository
import com.example.hasta_shilpa.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class MarketplaceViewModel : ViewModel() {
    private val productRepository = ProductRepository()
    private val materialRepository = MaterialRepository()
    private val aiRepository = AiRepository()

    private val _products = MutableStateFlow<UiState<List<Product>>>(UiState.Loading)
    val products: StateFlow<UiState<List<Product>>> = _products.asStateFlow()

    private val _materials = MutableStateFlow<UiState<List<Material>>>(UiState.Loading)
    val materials: StateFlow<UiState<List<Material>>> = _materials.asStateFlow()

    private val _aiDescription = MutableStateFlow("")
    val aiDescription: StateFlow<String> = _aiDescription.asStateFlow()

    private val _operationStatus = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val operationStatus: StateFlow<UiState<Unit>> = _operationStatus.asStateFlow()

    init {
        fetchProducts()
        fetchMaterials()
    }

    fun fetchProducts() {
        viewModelScope.launch {
            _products.value = UiState.Loading
            productRepository.getAllMarketplaceProducts()
                .catch { _products.value = UiState.Error(it.message ?: "Unknown error") }
                .collect { list ->
                    _products.value = if (list.isEmpty()) UiState.Empty else UiState.Success(list)
                }
        }
    }

    fun fetchMaterials() {
        viewModelScope.launch {
            _materials.value = UiState.Loading
            materialRepository.getMaterials()
                .catch { _materials.value = UiState.Error(it.message ?: "Unknown error") }
                .collect { list ->
                    _materials.value = if (list.isEmpty()) UiState.Empty else UiState.Success(list)
                }
        }
    }

    fun generateDescription(productName: String) {
        viewModelScope.launch {
            try {
                _aiDescription.value = aiRepository.generateDescription(productName)
            } catch (e: Exception) {
                _aiDescription.value = "Handcrafted with precision and care."
            }
        }
    }

    fun addProduct(product: Product, imageUri: Uri?, onComplete: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            _operationStatus.value = UiState.Loading
            try {
                var finalProduct = product
                if (imageUri != null && imageUri.toString().startsWith("content")) {
                    val downloadUrl = productRepository.uploadImage(imageUri)
                    finalProduct = product.copy(imageUrl = downloadUrl)
                }
                val result = productRepository.addProduct(finalProduct)
                if (result.isSuccess) {
                    _operationStatus.value = UiState.Success(Unit)
                    fetchProducts()
                } else {
                    _operationStatus.value = UiState.Error(result.exceptionOrNull()?.message ?: "Failed to add product")
                }
                onComplete(result)
            } catch (e: Exception) {
                _operationStatus.value = UiState.Error(e.message ?: "An error occurred")
                onComplete(Result.failure(e))
            }
        }
    }

    fun updateProduct(product: Product, imageUri: Uri?, onComplete: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            _operationStatus.value = UiState.Loading
            try {
                var finalProduct = product
                if (imageUri != null && imageUri.toString().startsWith("content")) {
                    val downloadUrl = productRepository.uploadImage(imageUri)
                    finalProduct = product.copy(imageUrl = downloadUrl)
                }
                val result = productRepository.updateProduct(finalProduct)
                if (result.isSuccess) {
                    _operationStatus.value = UiState.Success(Unit)
                    fetchProducts()
                } else {
                    _operationStatus.value = UiState.Error(result.exceptionOrNull()?.message ?: "Failed to update product")
                }
                onComplete(result)
            } catch (e: Exception) {
                _operationStatus.value = UiState.Error(e.message ?: "An error occurred")
                onComplete(Result.failure(e))
            }
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            productRepository.deleteProduct(productId)
            fetchProducts()
        }
    }

    fun addMaterial(name: String, cost: Double, quantity: Double) {
        viewModelScope.launch {
            _operationStatus.value = UiState.Loading
            val result = materialRepository.addMaterial(Material(name = name, cost = cost, quantity = quantity))
            if (result.isSuccess) {
                _operationStatus.value = UiState.Success(Unit)
                fetchMaterials()
            } else {
                _operationStatus.value = UiState.Error(result.exceptionOrNull()?.message ?: "Failed to add material")
            }
        }
    }

    fun updateMaterial(material: Material) {
        viewModelScope.launch {
            _operationStatus.value = UiState.Loading
            val result = materialRepository.updateMaterial(material)
            if (result.isSuccess) {
                _operationStatus.value = UiState.Success(Unit)
                fetchMaterials()
            } else {
                _operationStatus.value = UiState.Error(result.exceptionOrNull()?.message ?: "Failed to update material")
            }
        }
    }

    fun deleteMaterial(materialId: String) {
        viewModelScope.launch {
            materialRepository.deleteMaterial(materialId)
            fetchMaterials()
        }
    }

    fun resetOperationStatus() {
        _operationStatus.value = UiState.Idle
    }

    fun calculatePrice(materialCost: Double, laborCost: Double): Double {
        return materialCost + (materialCost * 0.3) + laborCost
    }
}

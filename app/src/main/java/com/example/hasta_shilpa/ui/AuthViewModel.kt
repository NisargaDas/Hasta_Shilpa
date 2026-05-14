package com.example.hasta_shilpa.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hasta_shilpa.model.UiState
import com.example.hasta_shilpa.model.User
import com.example.hasta_shilpa.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val repository: AuthRepository = AuthRepository()

    private val _authState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val authState: StateFlow<UiState<Unit>> = _authState.asStateFlow()

    private val _userProfile = MutableStateFlow<User?>(null)
    val userProfile: StateFlow<User?> = _userProfile.asStateFlow()

    private val _isUserLoggedIn = MutableStateFlow(repository.currentUser != null)
    val isUserLoggedIn: StateFlow<Boolean> = _isUserLoggedIn.asStateFlow()

    init {
        if (repository.currentUser != null) {
            fetchUserProfile()
        }
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            _authState.value = UiState.Loading
            repository.login(email, pass).onSuccess {
                _isUserLoggedIn.value = true
                fetchUserProfile()
                _authState.value = UiState.Success(Unit)
            }.onFailure {
                _authState.value = UiState.Error(it.message ?: "Login failed")
            }
        }
    }

    fun register(name: String, email: String, pass: String) {
        viewModelScope.launch {
            _authState.value = UiState.Loading
            repository.register(name, email, pass).onSuccess {
                _isUserLoggedIn.value = true
                fetchUserProfile()
                _authState.value = UiState.Success(Unit)
            }.onFailure {
                _authState.value = UiState.Error(it.message ?: "Registration failed")
            }
        }
    }

    fun logout() {
        repository.logout()
        _userProfile.value = null
        _isUserLoggedIn.value = false
        _authState.value = UiState.Idle
    }

    fun deleteAccount(onComplete: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            repository.deleteAccount().onSuccess {
                _userProfile.value = null
                _isUserLoggedIn.value = false
                _authState.value = UiState.Idle
                onComplete(Result.success(Unit))
            }.onFailure {
                onComplete(Result.failure(it))
            }
        }
    }

    fun fetchUserProfile() {
        viewModelScope.launch {
            val profile = repository.getUserProfile()
            _userProfile.value = profile
        }
    }
}

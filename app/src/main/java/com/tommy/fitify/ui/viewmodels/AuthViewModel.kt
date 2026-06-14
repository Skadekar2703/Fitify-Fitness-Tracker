package com.tommy.fitify.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tommy.fitify.data.local.entities.UserEntity
import com.tommy.fitify.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    val currentUser = authRepository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _error = MutableSharedFlow<String>()
    val error = _error.asSharedFlow()

    private val _authSuccess = MutableSharedFlow<Unit>()
    val authSuccess = _authSuccess.asSharedFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loading.value = true
            val result = authRepository.login(email, password)
            _loading.value = false
            result.onSuccess {
                _authSuccess.emit(Unit)
            }.onFailure {
                _error.emit(it.localizedMessage ?: "Unknown Login Error")
            }
        }
    }

    fun loginWithGoogle(idToken: String) {
        viewModelScope.launch {
            _loading.value = true
            val result = authRepository.loginWithGoogle(idToken)
            _loading.value = false
            result.onSuccess {
                _authSuccess.emit(Unit)
            }.onFailure {
                _error.emit(it.localizedMessage ?: "Google Sign-In Authentication Failed")
            }
        }
    }

    fun register(
        email: String,
        password: String,
        name: String,
        age: Int,
        weight: Float,
        height: Float,
        gender: String
    ) {
        viewModelScope.launch {
            _loading.value = true
            val result = authRepository.register(email, password, name, age, weight, height, gender)
            _loading.value = false
            result.onSuccess {
                _authSuccess.emit(Unit)
            }.onFailure {
                _error.emit(it.localizedMessage ?: "Unknown Registration Error")
            }
        }
    }

    fun updateProfile(
        name: String,
        age: Int,
        weight: Float,
        height: Float,
        gender: String
    ) {
        viewModelScope.launch {
            _loading.value = true
            val result = authRepository.updateProfile(name, age, weight, height, gender)
            _loading.value = false
            result.onFailure {
                _error.emit(it.localizedMessage ?: "Failed to update profile")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}

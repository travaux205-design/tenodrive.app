package com.example.features.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.data.Za2zo2aRepository
import com.example.core.l10n.AppLocale
import com.example.core.model.UserModel
import com.example.core.model.UserRole
import com.example.core.model.VehicleInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Authenticated(val user: UserModel) : AuthUiState
    data class OtpRequired(val userId: String, val email: String, val isDriver: Boolean) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel(private val repo: Za2zo2aRepository) : ViewModel() {
    private val _authState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val _currentUser = MutableStateFlow<UserModel?>(null)
    val currentUser: StateFlow<UserModel?> = _currentUser.asStateFlow()

    private val _selectedRole = MutableStateFlow(UserRole.RIDER)
    val selectedRole: StateFlow<UserRole> = _selectedRole.asStateFlow()

    val darkMode: StateFlow<Boolean> = repo.sessionManager.darkModeFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val locale: StateFlow<AppLocale> = repo.sessionManager.localeFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppLocale.EN)

    val baseUrl: StateFlow<String> = repo.sessionManager.baseUrlFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")

    suspend fun bootstrapSession(): UserModel? {
        repo.sessionManager.bootstrap()
        repo.ensureDemoSeededOnBootstrap()
        val cached = repo.sessionManager.cachedUser
        _currentUser.value = cached
        if (cached != null) {
            _authState.value = AuthUiState.Authenticated(cached)
        }
        return cached
    }

    fun enterDemoMode(role: UserRole, onAuthenticated: (UserModel) -> Unit = {}) {
        viewModelScope.launch {
            _authState.value = AuthUiState.Loading
            val user = repo.enterDemoMode(role)
            _selectedRole.value = role
            _currentUser.value = user
            _authState.value = AuthUiState.Authenticated(user)
            onAuthenticated(user)
        }
    }

    fun selectRole(role: UserRole) {
        _selectedRole.value = role
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthUiState.Loading
            repo.login(email, password)
                .onSuccess { user ->
                    _currentUser.value = user
                    _authState.value = AuthUiState.Authenticated(user)
                }
                .onFailure { e ->
                    _authState.value = AuthUiState.Error(e.message ?: "Login failed")
                }
        }
    }

    fun registerRider(name: String, phone: String, email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthUiState.Loading
            repo.registerRider(name, phone, email, password)
                .onSuccess { userId ->
                    _authState.value = AuthUiState.OtpRequired(userId, email, isDriver = false)
                }
                .onFailure { e ->
                    _authState.value = AuthUiState.Error(e.message ?: "Signup failed")
                }
        }
    }

    fun registerDriver(
        name: String,
        phone: String,
        email: String,
        password: String,
        licenseNumber: String,
        vehicleInfo: VehicleInfo
    ) {
        viewModelScope.launch {
            _authState.value = AuthUiState.Loading
            repo.registerDriver(name, phone, email, password, licenseNumber, vehicleInfo)
                .onSuccess { userId ->
                    _authState.value = AuthUiState.OtpRequired(userId, email, isDriver = true)
                }
                .onFailure { e ->
                    _authState.value = AuthUiState.Error(e.message ?: "Driver signup failed")
                }
        }
    }

    fun verifyOtp(userId: String, otp: String) {
        viewModelScope.launch {
            _authState.value = AuthUiState.Loading
            repo.verifyOtp(userId, otp)
                .onSuccess { user ->
                    _currentUser.value = user
                    _authState.value = AuthUiState.Authenticated(user)
                }
                .onFailure { e ->
                    _authState.value = AuthUiState.Error(e.message ?: "Verification failed")
                }
        }
    }

    fun resendOtp(userId: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            repo.resendOtp(userId)
            onComplete()
        }
    }

    fun updateProfile(name: String, phone: String, email: String, photoUrl: String? = null, onDone: () -> Unit) {
        viewModelScope.launch {
            val updated = repo.updateProfile(name, phone, email, photoUrl)
            if (updated != null) {
                _currentUser.value = updated
            }
            onDone()
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { repo.sessionManager.setDarkMode(enabled) }
    }

    fun setLocale(locale: AppLocale) {
        viewModelScope.launch { repo.sessionManager.setLocale(locale) }
    }

    fun setBaseUrl(url: String) {
        viewModelScope.launch { repo.sessionManager.setBaseUrl(url) }
    }

    fun swapToRider(onSuccess: () -> Unit, onNeedLogin: () -> Unit) {
        viewModelScope.launch {
            val user = repo.sessionManager.swapToRider()
            if (user != null) {
                _currentUser.value = user
                _authState.value = AuthUiState.Authenticated(user)
                onSuccess()
            } else {
                onNeedLogin()
            }
        }
    }

    fun swapToDriver(onSuccess: () -> Unit, onNeedSignup: () -> Unit) {
        viewModelScope.launch {
            val user = repo.sessionManager.swapToDriver()
            if (user != null) {
                _currentUser.value = user
                _authState.value = AuthUiState.Authenticated(user)
                onSuccess()
            } else {
                onNeedSignup()
            }
        }
    }

    fun deleteAccount(password: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.deleteAccount(password)
            _currentUser.value = null
            _authState.value = AuthUiState.Idle
            onDone()
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.logout()
            _currentUser.value = null
            _authState.value = AuthUiState.Idle
            onDone()
        }
    }

    fun clearError() {
        if (_authState.value is AuthUiState.Error || _authState.value is AuthUiState.OtpRequired) {
            _authState.value = AuthUiState.Idle
        }
    }
}

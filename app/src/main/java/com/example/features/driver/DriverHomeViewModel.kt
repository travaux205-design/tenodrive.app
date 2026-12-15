package com.example.features.driver

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.data.Za2zo2aRepository
import com.example.core.location.LocationHelper
import com.example.core.model.DriverAvailableTrip
import com.example.core.model.DriverBalance
import com.example.core.model.DriverBonus
import com.example.core.model.DriverSafetyCheckState
import com.example.core.model.DriverStats
import com.example.core.model.GeoPoint
import com.example.core.model.VerificationDocumentType
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class DriverHomeUiState(
    val isOnline: Boolean = false,
    val driverLocation: GeoPoint = LocationHelper.defaultCasablanca,
    val stats: DriverStats = DriverStats(),
    val bonus: DriverBonus = DriverBonus(),
    val balance: DriverBalance = DriverBalance(),
    val availableTrips: List<DriverAvailableTrip> = emptyList(),
    val onlineSecondsToday: Int = 0,
    val safetyCheck: DriverSafetyCheckState = DriverSafetyCheckState(),
    val isAcceptingTripId: String? = null,
    val isTogglingStatus: Boolean = false,
    val errorMessage: String? = null
)

class DriverHomeViewModel(private val repo: Za2zo2aRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(DriverHomeUiState())
    val uiState: StateFlow<DriverHomeUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        loadOverview()
        viewModelScope.launch {
            repo.driverBalanceFlow.collect { bal ->
                _uiState.update { it.copy(balance = bal) }
            }
        }
        viewModelScope.launch {
            repo.sessionManager.isDriverOnlineFlow.collect { online ->
                _uiState.update { it.copy(isOnline = online) }
                if (online) {
                    startTimerAndPoll()
                } else {
                    timerJob?.cancel()
                }
            }
        }
    }

    fun refreshLocation(context: Context) {
        viewModelScope.launch {
            val loc = LocationHelper.getCurrentLocationOrDefault(context)
            _uiState.update { it.copy(driverLocation = loc) }
            if (_uiState.value.isOnline) {
                loadAvailableTrips()
            }
        }
    }

    fun loadOverview() {
        viewModelScope.launch {
            val stats = repo.getDriverStats()
            val bonus = repo.getDriverBonus()
            val balance = repo.getDriverBalance()
            val safety = repo.checkDriverSafetyStatus()
            _uiState.update { it.copy(stats = stats, bonus = bonus, balance = balance, safetyCheck = safety) }
            if (_uiState.value.isOnline) {
                loadAvailableTrips()
            }
        }
    }

    private fun startTimerAndPoll() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            loadAvailableTrips()
            while (isActive) {
                delay(1000)
                _uiState.update { it.copy(onlineSecondsToday = it.onlineSecondsToday + 1) }
            }
        }
    }

    private suspend fun loadAvailableTrips() {
        val trips = repo.getDriverAvailableTrips(_uiState.value.driverLocation)
        _uiState.update { it.copy(availableTrips = trips) }
    }

    fun toggleOnline() {
        val next = !_uiState.value.isOnline
        viewModelScope.launch {
            _uiState.update { it.copy(isTogglingStatus = true, errorMessage = null) }
            repo.setDriverOnline(next)
                .onSuccess { online ->
                    if (online) {
                        loadAvailableTrips()
                    } else {
                        _uiState.update { it.copy(availableTrips = emptyList()) }
                    }
                    _uiState.update { it.copy(isTogglingStatus = false, isOnline = online) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isTogglingStatus = false, errorMessage = err.message) }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun skipTrip(id: String) {
        _uiState.update { state ->
            state.copy(availableTrips = state.availableTrips.filterNot { it.id == id })
        }
    }

    fun acceptTrip(trip: DriverAvailableTrip, onAccepted: (String) -> Unit) {
        if (_uiState.value.isAcceptingTripId != null) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAcceptingTripId = trip.id) }
            repo.acceptDriverTrip(trip)
                .onSuccess { created ->
                    _uiState.update { it.copy(isAcceptingTripId = null) }
                    onAccepted(created.id)
                }
                .onFailure {
                    _uiState.update { it.copy(isAcceptingTripId = null) }
                }
        }
    }

    fun submitSafetySelfie(uri: String) {
        viewModelScope.launch {
            repo.uploadDriverDocument(VerificationDocumentType.PROFILE_PHOTO, uri)
            _uiState.update { it.copy(safetyCheck = DriverSafetyCheckState(required = false, submitted = true)) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    class Factory(private val repo: Za2zo2aRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = DriverHomeViewModel(repo) as T
    }
}

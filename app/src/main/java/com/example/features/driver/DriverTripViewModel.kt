package com.example.features.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.data.Za2zo2aRepository
import com.example.core.location.LocationHelper
import com.example.core.model.GeoPoint
import com.example.core.model.TripModel
import com.example.core.model.TripStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class DriverTripUiState(
    val trip: TripModel? = null,
    val driverLocation: GeoPoint = LocationHelper.defaultCasablanca,
    val isNearPickup: Boolean = true,
    val waitRemainingSeconds: Int = 180,
    val pinInput: String = "",
    val pinError: String? = null,
    val ratingStars: Int = 5,
    val ratingComment: String = "",
    val ratingSubmitted: Boolean = false,
    val isBusy: Boolean = false
)

class DriverTripViewModel(
    private val tripId: String,
    private val repo: Za2zo2aRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(DriverTripUiState())
    val uiState: StateFlow<DriverTripUiState> = _uiState.asStateFlow()

    private var waitJob: Job? = null

    init {
        loadTrip()
    }

    private fun loadTrip() {
        viewModelScope.launch {
            val t = repo.getTrip(tripId)
            _uiState.update {
                it.copy(
                    trip = t,
                    driverLocation = t?.origin ?: LocationHelper.defaultCasablanca,
                    isNearPickup = true
                )
            }
        }
    }

    fun markArrived() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val updated = repo.markDriverArrived(tripId)
            _uiState.update { it.copy(trip = updated, isBusy = false) }
            startNoShowCountdown()
        }
    }

    private fun startNoShowCountdown() {
        waitJob?.cancel()
        waitJob = viewModelScope.launch {
            var remaining = 180
            while (isActive && remaining > 0) {
                _uiState.update { it.copy(waitRemainingSeconds = remaining) }
                delay(1000)
                remaining--
            }
            _uiState.update { it.copy(waitRemainingSeconds = 0) }
        }
    }

    fun onPinChanged(value: String) {
        if (value.length <= 4 && value.all { it.isDigit() }) {
            _uiState.update { it.copy(pinInput = value, pinError = null) }
        }
    }

    fun startTrip() {
        val pin = _uiState.value.pinInput
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, pinError = null) }
            val res = repo.startDriverTrip(tripId, pin)
            res.onSuccess { updated ->
                waitJob?.cancel()
                _uiState.update { it.copy(trip = updated, isBusy = false) }
            }.onFailure { err ->
                _uiState.update { it.copy(isBusy = false, pinError = err.message ?: "Invalid PIN") }
            }
        }
    }

    fun completeTrip() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val updated = repo.completeDriverTrip(tripId)
            _uiState.update { it.copy(trip = updated, isBusy = false) }
        }
    }

    fun setRatingStars(stars: Int) {
        _uiState.update { it.copy(ratingStars = stars) }
    }

    fun setRatingComment(comment: String) {
        _uiState.update { it.copy(ratingComment = comment) }
    }

    fun submitRiderRating(onDone: () -> Unit) {
        viewModelScope.launch {
            runCatching {
                repo.rateTrip(tripId, _uiState.value.ratingStars, _uiState.value.ratingComment.takeIf { it.isNotBlank() })
            }.onSuccess {
                _uiState.update { it.copy(ratingSubmitted = true) }
                onDone()
            }
        }
    }

    fun cancelWithReason(reasonCode: String, reasonLabel: String, onDone: (Double?) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val comp = runCatching { repo.cancelTrip(tripId, reasonLabel, reasonCode) }.getOrNull()
            _uiState.update { it.copy(isBusy = false) }
            onDone(comp)
        }
    }

    override fun onCleared() {
        super.onCleared()
        waitJob?.cancel()
    }

    class Factory(
        private val tripId: String,
        private val repo: Za2zo2aRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            DriverTripViewModel(tripId, repo) as T
    }
}
